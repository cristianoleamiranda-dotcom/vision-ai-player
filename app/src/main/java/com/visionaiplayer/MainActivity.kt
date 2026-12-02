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
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Void
        ) {
            if (isFullscreen) {
                Box(Modifier.fillMaxSize().background(Color.Black)) {
                    PlayerStage(
                        selectedUri = selectedUri,
                        controller = controller,
                        scaleMode = scaleMode,
                        connectionError = connectionError,
                        modifier = Modifier.fillMaxSize(),
                        fullscreen = true
                    )
                    TextButton(
                        onClick = { isFullscreen = false },
                        modifier = Modifier.align(Alignment.TopEnd).padding(12.dp)
                    ) {
                        Text("CERRAR  ×", color = Ice)
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                        .padding(horizontal = if (isLandscape) 14.dp else 18.dp, vertical = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("VISION", color = Ice, fontSize = 24.sp, letterSpacing = 5.sp)
                            Text("AI PLAYER  /  SIGNAL SYSTEM", color = Signal, fontSize = 9.sp, letterSpacing = 2.sp)
                        }
                        Surface(color = Graphite, shape = RoundedCornerShape(50)) {
                            Text(
                                "BETA  0.3",
                                color = Muted,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                fontSize = 10.sp,
                                letterSpacing = 1.sp
                            )
                        }
                    }
                    Spacer(Modifier.height(if (isLandscape) 8.dp else 14.dp))

                    if (isLandscape) {
                        Row(
                            modifier = Modifier.fillMaxWidth().weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PlayerStage(
                                selectedUri = selectedUri,
                                controller = controller,
                                scaleMode = scaleMode,
                                connectionError = connectionError,
                                modifier = Modifier.weight(1.45f).fillMaxHeight(),
                                fullscreen = false,
                                onFullscreen = { isFullscreen = true }
                            )
                            PlayerControlPanel(
                                modifier = Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState()),
                                mediaTitle = mediaTitle,
                                controller = controller,
                                selectedUri = selectedUri,
                                isPlaying = isPlaying,
                                currentPositionMs = currentPositionMs,
                                durationMs = durationMs,
                                seekPositionMs = seekPositionMs,
                                isSeeking = isSeeking,
                                scaleMode = scaleMode,
                                orientationMode = orientationMode,
                                onPick = { picker.launch(arrayOf("audio/*", "video/*")) },
                                onSeekChange = { seekPositionMs = it; isSeeking = true },
                                onSeekFinished = { controller?.seekTo(seekPositionMs.toLong()); isSeeking = false },
                                onStop = { controller?.pause(); controller?.seekTo(0L) },
                                onPlayPause = {
                                    controller?.let { player ->
                                        if (player.isPlaying) player.pause()
                                        else {
                                            if (player.playbackState == Player.STATE_ENDED) player.seekTo(0L)
                                            player.play()
                                        }
                                    }
                                },
                                onScaleChange = { scaleMode = it },
                                onOrientationChange = { orientationMode = it },
                                onFullscreen = { isFullscreen = true }
                            )
                        }
                    } else {
                        PlayerStage(
                            selectedUri = selectedUri,
                            controller = controller,
                            scaleMode = scaleMode,
                            connectionError = connectionError,
                            modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f),
                            fullscreen = false,
                            onFullscreen = { isFullscreen = true }
                        )
                        Spacer(Modifier.height(12.dp))
                        PlayerControlPanel(
                            modifier = Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()),
                            mediaTitle = mediaTitle,
                            controller = controller,
                            selectedUri = selectedUri,
                            isPlaying = isPlaying,
                            currentPositionMs = currentPositionMs,
                            durationMs = durationMs,
                            seekPositionMs = seekPositionMs,
                            isSeeking = isSeeking,
                            scaleMode = scaleMode,
                            orientationMode = orientationMode,
                            onPick = { picker.launch(arrayOf("audio/*", "video/*")) },
                            onSeekChange = { seekPositionMs = it; isSeeking = true },
                            onSeekFinished = { controller?.seekTo(seekPositionMs.toLong()); isSeeking = false },
                            onStop = { controller?.pause(); controller?.seekTo(0L) },
                            onPlayPause = {
                                controller?.let { player ->
                                    if (player.isPlaying) player.pause()
                                    else {
                                        if (player.playbackState == Player.STATE_ENDED) player.seekTo(0L)
                                        player.play()
                                    }
                                }
                            },
                            onScaleChange = { scaleMode = it },
                            onOrientationChange = { orientationMode = it },
                            onFullscreen = { isFullscreen = true }
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "LOCAL MEDIA  •  PRIVATE BY DESIGN  •  MEDIA SESSION READY",
                        modifier = Modifier.fillMaxWidth(),
                        color = Muted,
                        fontSize = 8.sp,
                        letterSpacing = 1.sp
                    )
                }
            }
        }
    }
}


@androidx.annotation.OptIn(UnstableApi::class)
@Composable
private fun PlayerStage(
    selectedUri: Uri?,
    controller: MediaController?,
    scaleMode: String,
    connectionError: Boolean,
    modifier: Modifier = Modifier,
    fullscreen: Boolean,
    onFullscreen: (() -> Unit)? = null
) {
    Box(
        modifier
            .clip(if (fullscreen) RoundedCornerShape(0.dp) else RoundedCornerShape(22.dp))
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
                update = { view ->
                    view.player = controller
                    applyVideoScale(view, scaleMode)
                }
            )
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("SIGNAL", color = Signal, fontSize = 11.sp, letterSpacing = 5.sp)
                Spacer(Modifier.height(10.dp))
                Text(
                    if (connectionError) "SESSION OFFLINE"
                    else if (controller == null) "INITIALIZING PLAYER"
                    else "READY FOR YOUR MEDIA",
                    color = Ice,
                    fontSize = 16.sp,
                    letterSpacing = 1.5.sp
                )
                Spacer(Modifier.height(5.dp))
                Text("AUDIO  /  VIDEO  /  LOCAL LIBRARY", color = Muted, fontSize = 9.sp)
            }
        }
        if (!fullscreen && onFullscreen != null) {
            Surface(
                modifier = Modifier.align(Alignment.TopEnd).padding(10.dp),
                color = Color(0x9907090E),
                shape = RoundedCornerShape(12.dp)
            ) {
                TextButton(onClick = onFullscreen, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)) {
                    Text("FULLSCREEN  ↗", color = Ice, fontSize = 9.sp, letterSpacing = 1.sp)
                }
            }
        }
        if (selectedUri != null) {
            Surface(
                modifier = Modifier.align(Alignment.BottomStart).padding(10.dp),
                color = Color(0x9907090E),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    "SIGNAL  /  ${scaleMode}",
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                    color = Ice,
                    fontSize = 9.sp,
                    letterSpacing = 1.sp
                )
            }
        }
    }
}

@Composable
private fun PlayerControlPanel(
    modifier: Modifier,
    mediaTitle: String,
    controller: MediaController?,
    selectedUri: Uri?,
    isPlaying: Boolean,
    currentPositionMs: Long,
    durationMs: Long,
    seekPositionMs: Float,
    isSeeking: Boolean,
    scaleMode: String,
    orientationMode: String,
    onPick: () -> Unit,
    onSeekChange: (Float) -> Unit,
    onSeekFinished: () -> Unit,
    onStop: () -> Unit,
    onPlayPause: () -> Unit,
    onScaleChange: (String) -> Unit,
    onOrientationChange: (String) -> Unit,
    onFullscreen: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(Graphite)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("NOW PLAYING", color = Signal, fontSize = 9.sp, letterSpacing = 2.sp)
                Spacer(Modifier.height(3.dp))
                Text(
                    mediaTitle.uppercase(),
                    color = Ice,
                    fontSize = 12.sp,
                    maxLines = 1
                )
                Text(
                    if (controller == null) "CONNECTING TO MEDIA SESSION" else "LOCAL PLAYBACK",
                    color = Muted,
                    fontSize = 9.sp
                )
            }
            FilledTonalIconButton(
                onClick = onPick,
                enabled = controller != null,
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = Signal.copy(alpha = 0.18f),
                    contentColor = Ice
                )
            ) {
                Icon(Icons.Default.FolderOpen, contentDescription = "Choose local audio or video")
            }
        }

        Slider(
            modifier = Modifier.fillMaxWidth().semantics { contentDescription = "Playback position" },
            value = if (durationMs > 0L) {
                (if (isSeeking) seekPositionMs else currentPositionMs.toFloat()).coerceIn(0f, durationMs.toFloat())
            } else 0f,
            onValueChange = onSeekChange,
            onValueChangeFinished = onSeekFinished,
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
            IconButton(onClick = onStop, enabled = selectedUri != null && controller != null) {
                Icon(Icons.Default.Stop, contentDescription = "Stop", tint = Muted)
            }
            FilledIconButton(
                onClick = onPlayPause,
                enabled = selectedUri != null && controller != null,
                modifier = Modifier.size(58.dp),
                colors = IconButtonDefaults.filledIconButtonColors(containerColor = Signal)
            ) {
                Icon(
                    if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    modifier = Modifier.size(30.dp)
                )
            }
            IconButton(onClick = onFullscreen, enabled = selectedUri != null) {
                Text("⛶", color = Muted, fontSize = 22.sp)
            }
        }
        HorizontalDivider(color = Muted.copy(alpha = 0.22f))
        Text("DISPLAY MODE", color = Muted, fontSize = 9.sp, letterSpacing = 1.5.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            listOf("FIT", "FILL", "ZOOM").forEach { mode ->
                FilterChip(
                    selected = scaleMode == mode,
                    onClick = { onScaleChange(mode) },
                    label = { Text(mode, fontSize = 10.sp) }
                )
            }
        }
        Text("ORIENTATION", color = Muted, fontSize = 9.sp, letterSpacing = 1.5.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            listOf("AUTO", "PORTRAIT", "LANDSCAPE").forEach { mode ->
                FilterChip(
                    selected = orientationMode == mode,
                    onClick = { onOrientationChange(mode) },
                    label = {
                        Text(
                            when (mode) {
                                "PORTRAIT" -> "VERTICAL"
                                "LANDSCAPE" -> "HORIZONTAL"
                                else -> "AUTO"
                            },
                            fontSize = 9.sp
                        )
                    }
                )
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
