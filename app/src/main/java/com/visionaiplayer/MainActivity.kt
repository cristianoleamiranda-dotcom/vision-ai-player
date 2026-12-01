package com.visionaiplayer

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.PlaybackException
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import kotlinx.coroutines.delay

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

@Composable
private fun VisionPlayerApp() {
    val context = androidx.compose.ui.platform.LocalContext.current
    var selectedUri by remember { mutableStateOf<Uri?>(null) }
    var isPlaying by remember { mutableStateOf(false) }
    var mediaTitle by remember { mutableStateOf("NO MEDIA SELECTED") }
    var currentPositionMs by remember { mutableLongStateOf(0L) }
    var durationMs by remember { mutableLongStateOf(0L) }

    val exoPlayer = remember {
        ExoPlayer.Builder(context)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(C.USAGE_MEDIA)
                    .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
                    .build(),
                true
            )
            .build()
            .apply {
            addListener(object : Player.Listener {
                override fun onIsPlayingChanged(playing: Boolean) {
                    isPlaying = playing
                }

                override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                    mediaTitle = mediaItem?.mediaMetadata?.title?.toString() ?: mediaTitle
                    currentPositionMs = 0L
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
            })
        }
    }

    DisposableEffect(exoPlayer) {
        onDispose { exoPlayer.release() }
    }

    val lifecycleOwner = context as? LifecycleOwner
    DisposableEffect(lifecycleOwner, exoPlayer) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) exoPlayer.pause()
        }
        lifecycleOwner?.lifecycle?.addObserver(observer)
        onDispose { lifecycleOwner?.lifecycle?.removeObserver(observer) }
    }

    LaunchedEffect(exoPlayer) {
        while (true) {
            currentPositionMs = exoPlayer.currentPosition.coerceAtLeast(0L)
            durationMs = exoPlayer.duration.takeIf { it > 0L } ?: 0L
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
            mediaTitle = uri.lastPathSegment?.substringAfterLast('/') ?: "LOCAL MEDIA"
            currentPositionMs = 0L
            exoPlayer.setMediaItem(MediaItem.fromUri(uri))
            exoPlayer.prepare()
            exoPlayer.playWhenReady = true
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
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 22.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("VISION", color = Ice, fontSize = 25.sp, letterSpacing = 5.sp)
                    Text("AI PLAYER  /  SIGNAL SYSTEM", color = Signal, fontSize = 10.sp, letterSpacing = 2.sp)
                }
                Surface(color = Graphite, shape = RoundedCornerShape(50)) {
                    Text(
                        "BETA  0.1",
                        color = Muted,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        fontSize = 10.sp
                    )
                }
            }

            Spacer(Modifier.height(26.dp))

            Box(
                Modifier.fillMaxWidth().weight(1f).background(Graphite, RoundedCornerShape(18.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (selectedUri != null) {
                    AndroidView(
                        factory = { viewContext ->
                            PlayerView(viewContext).apply {
                                player = exoPlayer
                                useController = false
                            }
                        },
                        modifier = Modifier.fillMaxSize(),
                        update = { playerView -> playerView.player = exoPlayer }
                    )
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("SIGNAL", color = Signal, fontSize = 12.sp, letterSpacing = 5.sp)
                        Spacer(Modifier.height(12.dp))
                        Text("SELECT A FILE", color = Ice, fontSize = 18.sp, letterSpacing = 2.sp)
                        Text("AUDIO  /  VIDEO  /  LOCAL LIBRARY", color = Muted, fontSize = 9.sp)
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(mediaTitle.uppercase(), color = Ice, fontSize = 11.sp, maxLines = 1)
                    Text("LOCAL PLAYBACK", color = Muted, fontSize = 9.sp)
                }
                IconButton(onClick = { picker.launch(arrayOf("audio/*", "video/*")) }) {
                    Icon(Icons.Default.FolderOpen, contentDescription = "Choose media", tint = Signal)
                }
            }

            Slider(
                value = if (durationMs > 0L) {
                    currentPositionMs.toFloat().coerceIn(0f, durationMs.toFloat())
                } else {
                    0f
                },
                onValueChange = { exoPlayer.seekTo(it.toLong()) },
                enabled = selectedUri != null && durationMs > 0L,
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
                IconButton(onClick = { exoPlayer.pause(); exoPlayer.seekTo(0L) }, enabled = selectedUri != null) {
                    Icon(Icons.Default.Stop, contentDescription = "Stop", tint = Muted)
                }
                FilledIconButton(
                    onClick = {
                        if (exoPlayer.isPlaying) {
                            exoPlayer.pause()
                        } else {
                            if (exoPlayer.playbackState == Player.STATE_ENDED) {
                                exoPlayer.seekTo(0L)
                            }
                            exoPlayer.play()
                        }
                    },
                    enabled = selectedUri != null,
                    colors = IconButtonDefaults.filledIconButtonColors(containerColor = Signal)
                ) {
                    Icon(
                        if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play"
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            Text("PRIVATE BY DESIGN  •  ON-DEVICE MEDIA", color = Muted, fontSize = 9.sp, letterSpacing = 1.sp)
        }
    }
}
