package com.visionaiplayer

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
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
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

private val Void = Color(0xFF07090E)
private val Graphite = Color(0xFF101B2D)
private val Signal = Color(0xFF2768FF)
private val Ice = Color(0xFFDCEAFF)
private val Muted = Color(0xFF8292AA)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(7, 9, 14)
        window.navigationBarColor = android.graphics.Color.rgb(7, 9, 14)
        setContent { VisionPlayerApp() }
    }
}

@Composable
private fun VisionPlayerApp() {
    val context = androidx.compose.ui.platform.LocalContext.current
    var selectedUri by remember { mutableStateOf<Uri?>(null) }
    var isPlaying by remember { mutableStateOf(false) }
    var mediaTitle by remember { mutableStateOf("NO MEDIA SELECTED") }

    val player = remember {
        ExoPlayer.Builder(context).build().apply {
            addListener(object : Player.Listener {
                override fun onIsPlayingChanged(playing: Boolean) { isPlaying = playing }
                override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                    mediaTitle = mediaItem?.mediaMetadata?.title?.toString() ?: "LOCAL MEDIA"
                }
            })
        }
    }
    DisposableEffect(Unit) { onDispose { player.release() } }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            try { context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            catch (_: Exception) { }
            selectedUri = uri
            mediaTitle = uri.lastPathSegment?.substringAfterLast('/') ?: "LOCAL MEDIA"
            player.setMediaItem(MediaItem.fromUri(uri))
            player.prepare()
            player.playWhenReady = true
        }
    }

    MaterialTheme(colorScheme = darkColorScheme(primary = Signal, background = Void, surface = Graphite, onBackground = Ice, onSurface = Ice)) {
        Column(Modifier.fillMaxSize().background(Void).padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("VISION", color = Ice, fontSize = 25.sp, letterSpacing = 5.sp)
                    Text("AI PLAYER  /  SIGNAL SYSTEM", color = Signal, fontSize = 10.sp, letterSpacing = 2.sp)
                }
                Surface(color = Graphite, shape = RoundedCornerShape(50)) {
                    Text("BETA  0.1", color = Muted, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp), fontSize = 10.sp)
                }
            }
            Spacer(Modifier.height(26.dp))
            Box(Modifier.fillMaxWidth().weight(1f).background(Graphite, RoundedCornerShape(18.dp)), contentAlignment = Alignment.Center) {
                if (selectedUri != null) {
                    AndroidView(Modifier.fillMaxSize(), factory = { ctx -> PlayerView(ctx).apply { player = player; useController = false } }, update = { it.player = player })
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
                value = if (player.duration > 0) player.currentPosition.toFloat().coerceIn(0f, player.duration.toFloat()) else 0f,
                onValueChange = { player.seekTo(it.toLong()) },
                valueRange = 0f..(player.duration.takeIf { it > 0 }?.toFloat() ?: 1f),
                colors = SliderDefaults.colors(thumbColor = Signal, activeTrackColor = Signal, inactiveTrackColor = Muted)
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { player.pause(); player.seekTo(0) }) { Icon(Icons.Default.Stop, contentDescription = "Stop", tint = Muted) }
                FilledIconButton(onClick = { if (player.isPlaying) player.pause() else player.play() }, enabled = selectedUri != null,
                    colors = IconButtonDefaults.filledIconButtonColors(containerColor = Signal)) {
                    Icon(if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = "Play or pause")
                }
            }
            Spacer(Modifier.height(14.dp))
            Text("PRIVATE BY DESIGN  •  ON-DEVICE MEDIA", color = Muted, fontSize = 9.sp, letterSpacing = 1.sp)
        }
    }
}
