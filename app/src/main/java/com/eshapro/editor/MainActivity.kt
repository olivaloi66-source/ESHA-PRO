package com.eshapro.editor

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

private val Bg = Color(0xFF080B14)
private val Panel = Color(0xFF141A29)
private val Neon = Color(0xFF42E8FF)
private val Purple = Color(0xFF9B78FF)
private val Muted = Color(0xFF8B96AA)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { EshaProApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EshaProApp() {
    val context = LocalContext.current
    var videoUri by remember { mutableStateOf<Uri?>(null) }
    var selectedTool by remember { mutableStateOf("Edit") }
    var startTrim by remember { mutableFloatStateOf(0f) }
    var endTrim by remember { mutableFloatStateOf(100f) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching { context.contentResolver.takePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            videoUri = uri
        }
    }
    val player = remember { ExoPlayer.Builder(context).build() }
    DisposableEffect(player) { onDispose { player.release() } }
    LaunchedEffect(videoUri) {
        player.stop()
        videoUri?.let { player.setMediaItem(MediaItem.fromUri(it)); player.prepare() }
    }

    MaterialTheme(colorScheme = darkColorScheme(
        background = Bg, surface = Panel, primary = Neon, secondary = Purple,
        onBackground = Color.White, onSurface = Color.White
    )) {
        Scaffold(containerColor = Bg, bottomBar = {
            NavigationBar(containerColor = Color(0xFF101625)) {
                listOf("Projects", "Edit", "Export").forEachIndexed { index, item ->
                    NavigationBarItem(
                        selected = item == "Edit",
                        onClick = { if (item == "Projects") videoUri = null },
                        icon = { Icon(when(index) { 0 -> Icons.Default.VideoLibrary; 1 -> Icons.Default.Tune; else -> Icons.Default.FileUpload }, null) },
                        label = { Text(item) },
                        colors = NavigationBarItemDefaults.colors(selectedIconColor = Neon, selectedTextColor = Neon, indicatorColor = Color(0xFF1B3444), unselectedIconColor = Muted, unselectedTextColor = Muted)
                    )
                }
            }
        }) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).background(Bg).padding(horizontal = 16.dp)) {
                Row(Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("ESHA PRO", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp)
                        Text("CREATE  •  EDIT  •  INSPIRE", color = Neon, fontSize = 9.sp, letterSpacing = 2.sp)
                    }
                    Surface(color = Panel, shape = RoundedCornerShape(14.dp)) {
                        IconButton(onClick = { picker.launch(arrayOf("video/*")) }) { Icon(Icons.Default.Add, "Import video", tint = Neon) }
                    }
                }

                Box(Modifier.fillMaxWidth().weight(1f).background(Color(0xFF05070D), RoundedCornerShape(22.dp)), contentAlignment = Alignment.Center) {
                    if (videoUri == null) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Icon(Icons.Default.Movie, null, tint = Neon, modifier = Modifier.size(54.dp))
                            Text("Your next masterpiece starts here", color = Color.White, fontWeight = FontWeight.SemiBold)
                            Text("Import a video to begin editing", color = Muted, fontSize = 12.sp)
                            Button(onClick = { picker.launch(arrayOf("video/*")) }, colors = ButtonDefaults.buttonColors(containerColor = Neon, contentColor = Bg)) {
                                Icon(Icons.Default.Add, null); Spacer(Modifier.width(6.dp)); Text("Import video", fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        AndroidView(
                            factory = { ctx -> PlayerView(ctx).apply { this.player = player; useController = true } },
                            update = { it.player = player },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(if (videoUri == null) "TIMELINE" else "CLIP TIMELINE", color = Color.White, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Spacer(Modifier.weight(1f))
                    Text(if (videoUri == null) "No clips yet" else "1 clip", color = Muted, fontSize = 11.sp)
                }
                Spacer(Modifier.height(10.dp))
                Surface(color = Panel, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Movie, null, tint = Neon)
                            Spacer(Modifier.width(8.dp))
                            Text(if (videoUri == null) "Import media to populate timeline" else "Video track 01", color = Color.White, fontSize = 12.sp)
                        }
                        Spacer(Modifier.height(12.dp))
                        Box(Modifier.fillMaxWidth().height(7.dp).background(Color(0xFF273247), RoundedCornerShape(8.dp))) {
                            Box(Modifier.fillMaxWidth(if (videoUri == null) 0f else 1f).fillMaxHeight().background(Neon, RoundedCornerShape(8.dp)))
                        }
                        if (videoUri != null) {
                            Spacer(Modifier.height(8.dp))
                            Text("Trim range (visual control)", color = Muted, fontSize = 10.sp)
                            RangeSlider(value = startTrim..endTrim, onValueChange = { startTrim = it.start; endTrim = it.endInclusive }, valueRange = 0f..100f)
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    items(listOf("Edit", "Audio", "Text", "Stickers", "Effects", "Filters", "Adjust", "Animation")) { tool ->
                        val active = selectedTool == tool
                        Surface(color = if (active) Color(0xFF153544) else Panel, shape = RoundedCornerShape(12.dp), modifier = Modifier.clickable { selectedTool = tool }) {
                            Text(tool, color = if (active) Neon else Muted, modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp), fontSize = 12.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Selected: $selectedTool", color = Muted, fontSize = 11.sp)
                    Text("1080p • 30 FPS", color = Purple, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(10.dp))
            }
        }
    }
}
