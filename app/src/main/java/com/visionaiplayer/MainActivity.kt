package com.visionaiplayer

import android.app.Activity
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.content.ComponentName
import android.content.Intent
import android.provider.OpenableColumns
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import androidx.media3.ui.PlayerView
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.delay
import java.util.concurrent.Executor

private val Void = Color(0xFF07090E)
private val Graphite = Color(0xFF101B2D)
private val Signal = Color(0xFF2768FF)
private val Ice = Color(0xFFDCEAFF)
private val Muted = Color(0xFF8292AA)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { VisionPlayerApp() }
    }
}

@androidx.annotation.OptIn(UnstableApi::class)
@Composable
private fun VisionPlayerApp() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val preferences = remember(context) { context.getSharedPreferences("vision_player_settings", android.content.Context.MODE_PRIVATE) }
    var controller by remember { mutableStateOf<MediaController?>(null) }
    var connectionError by remember { mutableStateOf(false) }
    var selectedUri by remember { mutableStateOf<Uri?>(null) }
    var isPlaying by remember { mutableStateOf(false) }
    var mediaTitle by remember { mutableStateOf("NO MEDIA SELECTED") }
    var currentPositionMs by remember { mutableLongStateOf(0L) }
    var durationMs by remember { mutableLongStateOf(0L) }
    var seekPositionMs by remember { mutableFloatStateOf(0f) }
    var isSeeking by remember { mutableStateOf(false) }
    var scaleMode by rememberSaveable { mutableStateOf(PlayerDisplaySettings.normalizeScaleMode(preferences.getString("scale_mode", "FIT"))) }
    var orientationMode by rememberSaveable { mutableStateOf(PlayerDisplaySettings.normalizeOrientationMode(preferences.getString("orientation_mode", "AUTO"))) }
    var isFullscreen by rememberSaveable { mutableStateOf(false) }
    val configuration = androidx.compose.ui.platform.LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val isCompactLandscape = isLandscape && configuration.screenHeightDp < 500

    BackHandler(enabled = isFullscreen) { isFullscreen = false }

    LaunchedEffect(scaleMode) {
        preferences.edit().putString("scale_mode", scaleMode).apply()
    }

    LaunchedEffect(orientationMode) {
        preferences.edit().putString("orientation_mode", orientationMode).apply()
    }

    DisposableEffect(isFullscreen, context) {
        val activity = context as? Activity
        val bars = activity?.let { WindowInsetsControllerCompat(it.window, it.window.decorView) }
        if (isFullscreen) {
            bars?.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            bars?.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            bars?.show(WindowInsetsCompat.Type.systemBars())
        }
        onDispose {
            if (isFullscreen) bars?.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    LaunchedEffect(orientationMode) {
        val activity = context as? Activity ?: return@LaunchedEffect
        activity.requestedOrientation = when (orientationMode) {
            "PORTRAIT" -> ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            "LANDSCAPE" -> ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
            else -> ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    DisposableEffect(context) {
        var active = true
        val mainExecutor = Executor { command ->
            Handler(Looper.getMainLooper()).post(command)
        }
        val token = SessionToken(
            context,
            ComponentName(context, PlaybackService::class.java)
        )
        val controllerFuture: ListenableFuture<MediaController> =
            MediaController.Builder(context, token).buildAsync()

        controllerFuture.addListener({
            if (active) {
                try {
                    controller = controllerFuture.get()
                    connectionError = false
                } catch (_: Exception) {
                    connectionError = true
                }
            }
        }, mainExecutor)

        onDispose {
            active = false
            MediaController.releaseFuture(controllerFuture)
            controller = null
        }
    }

    DisposableEffect(controller) {
        val activeController = controller
        if (activeController == null) {
            onDispose { }
        } else {
            val listener = object : Player.Listener {
                override fun onIsPlayingChanged(playing: Boolean) {
                    isPlaying = playing
                }

                override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                    mediaTitle = mediaItem?.mediaMetadata?.title?.toString() ?: "LOCAL MEDIA"
                    selectedUri = mediaItem?.localConfiguration?.uri
                    currentPositionMs = 0L
                    seekPositionMs = 0f
                    isSeeking = false
                    durationMs = 0L
                }

                override fun onPlaybackStateChanged(playbackState: Int) {
                    if (playbackState == Player.STATE_ENDED) {
                        isPlaying = false
                        currentPositionMs = durationMs
                    }
                }

                override fun onPlayerError(error: PlaybackException) {
                    isPlaying = false
                    mediaTitle = "PLAYBACK ERROR: " + error.errorCodeName
                }
            }
            activeController.addListener(listener)
            isPlaying = activeController.isPlaying
            mediaTitle = activeController.mediaMetadata.title?.toString() ?: "NO MEDIA SELECTED"
            selectedUri = activeController.currentMediaItem?.localConfiguration?.uri
            currentPositionMs = activeController.currentPosition.coerceAtLeast(0L)
            seekPositionMs = currentPositionMs.toFloat()
            durationMs = activeController.duration.takeIf { it > 0L } ?: 0L
            onDispose { activeController.removeListener(listener) }
        }
    }

    LaunchedEffect(controller) {
        val activeController = controller ?: return@LaunchedEffect
        while (true) {
            if (!isSeeking) {
                currentPositionMs = activeController.currentPosition.coerceAtLeast(0L)
                seekPositionMs = currentPositionMs.toFloat()
            }
            durationMs = activeController.duration.takeIf { it > 0L } ?: 0L
            delay(500)
        }
    }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) {
                // Some document providers do not offer persistable permissions.
            }
            selectedUri = uri
            mediaTitle = resolveDisplayName(context, uri)
            currentPositionMs = 0L
            seekPositionMs = 0f
            durationMs = 0L

            controller?.let { player ->
                val mediaItem = MediaItem.Builder()
                    .setUri(uri)
                    .setMediaMetadata(
                        MediaMetadata.Builder()
                            .setTitle(mediaTitle)
                            .build()
                    )
                    .build()
                player.setMediaItem(mediaItem)
                player.prepare()
                player.play()
            }
        }
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Signal,
            background = Void,
            surface = Graphite,
            onBackground = Ice,
            onSurface = Ice
        )
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .background(Void)
                .then(if (isFullscreen) Modifier else Modifier.windowInsetsPadding(WindowInsets.safeDrawing))
                .padding(
                    horizontal = if (isFullscreen) 0.dp else if (isLandscape) 12.dp else 22.dp,
                    vertical = if (isFullscreen) 0.dp else if (isLandscape) 6.dp else 16.dp
                )
                .then(if (isCompactLandscape && !isFullscreen) Modifier.verticalScroll(rememberScrollState()) else Modifier),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (!isFullscreen && !isCompactLandscape) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("VISION", color = Ice, fontSize = 25.sp, letterSpacing = 5.sp)
                        Text("AI PLAYER  /  SIGNAL SYSTEM", color = Signal, fontSize = 10.sp, letterSpacing = 2.sp)
                    }
                    Surface(color = Graphite, shape = RoundedCornerShape(50)) {
                        Text(
                            "BETA  0.2",
                            color = Muted,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            fontSize = 10.sp
                        )
                    }
                }
                Spacer(Modifier.height(if (isLandscape) 8.dp else 26.dp))
            }

            Box(
                (if (isCompactLandscape && !isFullscreen) Modifier.fillMaxWidth().height(170.dp) else Modifier.fillMaxWidth().weight(1f))
                    .clip(if (isFullscreen) RoundedCornerShape(0.dp) else RoundedCornerShape(18.dp))
                    .background(Graphite)
                    .semantics {
                        contentDescription = if (selectedUri == null) "Media preview" else "Video playback surface"
                    },
                contentAlignment = Alignment.Center
            ) {
                if (selectedUri != null && controller != null) {
                    AndroidView(
                        factory = { viewContext ->
                            PlayerView(viewContext).apply {
                                player = controller
                                useController = false
                                applyVideoScale(this, scaleMode)
                            }
                        },
                        modifier = Modifier.fillMaxSize(),
                        update = { playerView ->
                            playerView.player = controller
                            applyVideoScale(playerView, scaleMode)
                        }
                    )
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("SIGNAL", color = Signal, fontSize = 12.sp, letterSpacing = 5.sp)
                        Spacer(Modifier.height(12.dp))
                        Text(
                            if (connectionError) "SESSION CONNECTION ERROR"
                            else if (controller == null) "CONNECTING PLAYER"
                            else "SELECT A FILE",
                            color = Ice,
                            fontSize = 18.sp,
                            letterSpacing = 2.sp
                        )
                        Text("AUDIO  /  VIDEO  /  LOCAL LIBRARY", color = Muted, fontSize = 9.sp)
                    }
                }
            }

            if (!isFullscreen) {
                Spacer(Modifier.height(if (isLandscape) 6.dp else 18.dp))
    
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(selected = scaleMode == "FIT", onClick = { scaleMode = "FIT" }, label = { Text("FIT") })
                    FilterChip(selected = scaleMode == "FILL", onClick = { scaleMode = "FILL" }, label = { Text("FILL") })
                    FilterChip(selected = scaleMode == "ZOOM", onClick = { scaleMode = "ZOOM" }, label = { Text("ZOOM") })
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = { isFullscreen = !isFullscreen }) {
                        Text(if (isFullscreen) "SALIR FULL" else "FULL")
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("ORIENTACIÓN", color = Muted, fontSize = 9.sp)
                    FilterChip(selected = orientationMode == "AUTO", onClick = { orientationMode = "AUTO" }, label = { Text("AUTO") })
                    FilterChip(selected = orientationMode == "PORTRAIT", onClick = { orientationMode = "PORTRAIT" }, label = { Text("VERTICAL") })
                    FilterChip(selected = orientationMode == "LANDSCAPE", onClick = { orientationMode = "LANDSCAPE" }, label = { Text("HORIZONTAL") })
                }
    
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(mediaTitle.uppercase(), color = Ice, fontSize = 11.sp, maxLines = 1)
                        Text(
                            if (controller == null) "CONNECTING TO MEDIA SESSION"
                            else "LOCAL PLAYBACK  /  BACKGROUND READY",
                            color = Muted,
                            fontSize = 9.sp
                        )
                    }
                    IconButton(
                        onClick = { picker.launch(arrayOf("audio/*", "video/*")) },
                        enabled = controller != null
                    ) {
                        Icon(Icons.Default.FolderOpen, contentDescription = "Choose audio or video file", tint = Signal)
                    }
                }
    
                Slider(
                    modifier = Modifier.fillMaxWidth().semantics { contentDescription = "Playback position" },
                    value = if (durationMs > 0L) {
                        (if (isSeeking) seekPositionMs else currentPositionMs.toFloat()).coerceIn(0f, durationMs.toFloat())
                    } else {
                        0f
                    },
                    onValueChange = { seekPositionMs = it; isSeeking = true },
                    onValueChangeFinished = { controller?.seekTo(seekPositionMs.toLong()); isSeeking = false },
                    enabled = selectedUri != null && controller != null && durationMs > 0L,
                    valueRange = 0f..(durationMs.takeIf { it > 0L }?.toFloat() ?: 1f),
                    colors = SliderDefaults.colors(
                        thumbColor = Signal,
                        activeTrackColor = Signal,
                        inactiveTrackColor = Muted
                    )
                )
    
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(formatPlaybackTime(currentPositionMs), color = Muted, fontSize = 10.sp)
                    Text(formatPlaybackTime(durationMs), color = Muted, fontSize = 10.sp)
                }
    
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { controller?.pause(); controller?.seekTo(0L) },
                        enabled = selectedUri != null && controller != null
                    ) {
                        Icon(Icons.Default.Stop, contentDescription = "Stop", tint = Muted)
                    }
                    FilledIconButton(
                        onClick = {
                            controller?.let { player ->
                                if (player.isPlaying) {
                                    player.pause()
                                } else {
                                    if (player.playbackState == Player.STATE_ENDED) {
                                        player.seekTo(0L)
                                    }
                                    player.play()
                                }
                            }
                        },
                        enabled = selectedUri != null && controller != null,
                        colors = IconButtonDefaults.filledIconButtonColors(containerColor = Signal)
                    ) {
                        Icon(
                            if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (isPlaying) "Pause" else "Play"
                        )
                    }
                }
    
                Spacer(Modifier.height(14.dp))
                Text(
                    "MEDIA SESSION  •  LOCK SCREEN  •  BLUETOOTH",
                    color = Muted,
                    fontSize = 9.sp,
                    letterSpacing = 1.sp
                )
            } else {
                TextButton(
                    onClick = { isFullscreen = false },
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("SALIR DE PANTALLA COMPLETA")
                }
            }
        }
    }
}


@androidx.annotation.OptIn(UnstableApi::class)
private fun applyVideoScale(playerView: PlayerView, mode: String) {
    // FILL crops while preserving aspect ratio; it never stretches the source.
    // ZOOM adds a modest additional magnification on top of the aspect-preserving crop.
    playerView.resizeMode = when (mode) {
        "FILL", "ZOOM" -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
        else -> AspectRatioFrameLayout.RESIZE_MODE_FIT
    }
    val zoom = PlayerDisplaySettings.scaleFactor(mode)
    playerView.scaleX = zoom
    playerView.scaleY = zoom
}
