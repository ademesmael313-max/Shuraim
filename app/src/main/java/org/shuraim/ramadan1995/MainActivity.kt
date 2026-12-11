package org.shuraim.ramadan1995

import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Forest = Color(0xFF123B32)
private val Gold = Color(0xFFC6A66A)
private val Paper = Color(0xFFF6F4EE)
private data class Session(val night: Int, val uri: Uri? = null, val title: String? = null)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ShuraimApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ShuraimApp() {
    val context = LocalContext.current
    val player = remember { MediaPlayer() }
    var sessions by remember { mutableStateOf((1..30).map { Session(it) }) }
    var selected by remember { mutableIntStateOf(0) }
    var playing by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching { context.contentResolver.takePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            sessions = sessions.toMutableList().also { it[selected] = it[selected].copy(uri = uri, title = uri.lastPathSegment?.substringAfterLast('/') ?: "Audio recording") }
            message = "Audio added to Night ${selected + 1}"
        }
    }

    MaterialTheme(colorScheme = lightColorScheme(primary = Forest, secondary = Gold, background = Paper, surface = Color.White)) {
        Scaffold(containerColor = Paper, bottomBar = {
            NowPlaying(sessions[selected], playing, onPlay = {
                val uri = sessions[selected].uri
                if (uri == null) message = "Add a recording for this night to play it"
                else runCatching {
                    player.reset(); player.setDataSource(context, uri); player.prepare(); player.start(); playing = true
                }.onFailure { message = "Could not play this audio file" }
            }, onPause = { if (player.isPlaying) player.pause(); playing = false })
        }) { padding ->
            Column(Modifier.fillMaxSize().padding(padding)) {
                Column(Modifier.fillMaxWidth().background(Forest).padding(start = 24.dp, end = 24.dp, top = 30.dp, bottom = 26.dp)) {
                    Text("SHURAIM  ·  1995", color = Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                    Spacer(Modifier.height(10.dp))
                    Text("Ramadan nights", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(5.dp))
                    Text("Sheikh Shuraim · Taraweeh collection", color = Color(0xFFD6E1DC), fontSize = 14.sp)
                    Spacer(Modifier.height(20.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("YOUR COLLECTION", color = Gold, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                            Text("${sessions.count { it.uri != null }} of 30 recordings added", color = Color.White, fontSize = 14.sp)
                        }
                        Text("1415 AH  ·  1995", color = Color.White, fontSize = 12.sp)
                    }
                }
                Row(Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("RECITATIONS", modifier = Modifier.weight(1f), color = Forest, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 1.5.sp)
                    Text("Add audio", color = Forest, fontWeight = FontWeight.SemiBold, modifier = Modifier.clickable { picker.launch(arrayOf("audio/*")) }.padding(8.dp))
                }
                LazyColumn(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(sessions) { session ->
                        val active = selected == session.night - 1
                        Row(Modifier.fillMaxWidth().background(if (active) Color(0xFFE9EEE9) else Color.White, RoundedCornerShape(16.dp)).clickable { selected = session.night - 1; playing = false }.padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(42.dp).background(if (active) Forest else Paper, CircleShape), contentAlignment = Alignment.Center) {
                                Text(session.night.toString().padStart(2, '0'), color = if (active) Color.White else Forest, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                            Column(Modifier.weight(1f).padding(start = 13.dp)) {
                                Text("Night ${session.night}", color = Forest, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                                Text(session.title ?: "Recording not added", color = Color(0xFF777B75), fontSize = 12.sp, maxLines = 1)
                            }
                            if (session.uri == null) {
                                IconButton(onClick = { selected = session.night - 1; picker.launch(arrayOf("audio/*")) }) {
                                    Icon(Icons.Default.Add, contentDescription = "Add recording", tint = Forest)
                                }
                            } else IconButton(onClick = { selected = session.night - 1; runCatching { player.reset(); player.setDataSource(context, session.uri); player.prepare(); player.start(); playing = true }.onFailure { message = "Could not play audio" } }) {
                                Icon(Icons.Default.PlayArrow, contentDescription = "Play Night ${session.night}", tint = Forest)
                            }
                        }
                    }
                }
            }
            message?.let { text -> AlertDialog(onDismissRequest = { message = null }, confirmButton = { TextButton(onClick = { message = null }) { Text("OK") } }, title = { Text("Shuraim 1995") }, text = { Text(text) }) }
        }
    }
}

@Composable
private fun NowPlaying(session: Session, playing: Boolean, onPlay: () -> Unit, onPause: () -> Unit) {
    Surface(shadowElevation = 12.dp, color = Color.White) {
        Row(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 18.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(if (session.uri != null) "NOW SELECTED" else "READY TO LISTEN", color = Gold, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Text("Night ${session.night} · Sheikh Shuraim", color = Forest, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            }
            IconButton(onClick = onPlay) { Icon(Icons.Default.SkipPrevious, contentDescription = "Previous night", tint = Forest) }
            FilledIconButton(onClick = if (playing) onPause else onPlay, colors = IconButtonDefaults.filledIconButtonColors(containerColor = Forest)) {
                Icon(if (playing) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = if (playing) "Pause" else "Play", tint = Color.White)
            }
            IconButton(onClick = onPlay) { Icon(Icons.Default.SkipNext, contentDescription = "Next night", tint = Forest) }
        }
    }
}
