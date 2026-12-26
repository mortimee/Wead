package com.example.ui.widgets

import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.utils.AudioPlayerController
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun WidgetsStack(
    modifier: Modifier = Modifier,
    widgetColor: Color = Color(0xFF1E4620),
    accentColor: Color = Color(0xFF0078D7),
    showSearch: Boolean = true,
    showClock: Boolean = true,
    showMedia: Boolean = true,
    onOpenSearch: () -> Unit = {},
    onOpenMusic: () -> Unit = {}
) {
    val context = LocalContext.current
    val playbackState by AudioPlayerController.state.collectAsStateWithLifecycle()
    var currentTime by remember { mutableStateOf("") }
    var currentDate by remember { mutableStateOf("") }
    var batteryLevel by remember { mutableStateOf(50) }
    var isCharging by remember { mutableStateOf(false) }

    // Live clock & battery ticker
    LaunchedEffect(Unit) {
        while (true) {
            val now = Calendar.getInstance().time
            currentTime = SimpleDateFormat("h:mm a", Locale.getDefault()).format(now).lowercase()
            currentDate = SimpleDateFormat("EEEE, MMMM d, yyyy", Locale.getDefault()).format(now)

            try {
                val batteryStatus: Intent? = IntentFilter(Intent.ACTION_BATTERY_CHANGED).let { filter ->
                    context.registerReceiver(null, filter)
                }
                batteryLevel = batteryStatus?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: 50
                val status = batteryStatus?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
                isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
            } catch (_: Exception) {
            }
            delay(1000)
        }
    }

    val runtime = Runtime.getRuntime()
    val maxMemoryMb = runtime.maxMemory() / (1024 * 1024)
    val totalMemoryMb = runtime.totalMemory() / (1024 * 1024)
    val freeMemoryMb = runtime.freeMemory() / (1024 * 1024)
    val usedMemoryMb = totalMemoryMb - freeMemoryMb
    val ramUsedStr = String.format(Locale.US, "%.2f GB", usedMemoryMb / 1024.0)
    val ramTotalStr = String.format(Locale.US, "%.2f GB", maxMemoryMb / 1024.0)

    Column(
        modifier = modifier
            .widthIn(max = 280.dp)
            .padding(4.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // 1. Google Search Bar Widget
        if (showSearch) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .clickable { onOpenSearch() },
                color = Color.White.copy(alpha = 0.92f),
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageIcons.Search,
                        contentDescription = "Search",
                        tint = accentColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Say \"OK Google\"",
                        color = Color.Gray,
                        fontSize = 13.sp,
                        maxLines = 1,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageIcons.Mic,
                        contentDescription = "Voice Search",
                        tint = Color(0xFFEA4335),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // 2. Clock, Battery & RAM Widget
        if (showClock) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp)),
                color = widgetColor.copy(alpha = 0.88f),
                shadowElevation = 4.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp)
                ) {
                    Text(
                        text = currentTime.ifEmpty { "10:17 pm" },
                        color = Color.White,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = currentDate.ifEmpty { "Friday, December 25, 2026" },
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 12.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = Color.White.copy(alpha = 0.2f), thickness = 1.dp)
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageIcons.Battery,
                            contentDescription = "Battery",
                            tint = Color(0xFF00E676),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "$batteryLevel% ${if (isCharging) "Charging" else ""}",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageIcons.Memory,
                            contentDescription = "RAM",
                            tint = accentColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "RAM  $ramUsedStr / $ramTotalStr",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // 3. Media Player Widget (connected to real AudioPlayerController)
        if (showMedia) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onOpenMusic() },
                color = widgetColor.copy(alpha = 0.72f),
                shadowElevation = 4.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.Black.copy(alpha = 0.45f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageIcons.MusicNote,
                                contentDescription = "Music",
                                tint = accentColor,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = playbackState.currentTrack?.title ?: "Phone Music & Audio",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                            Text(
                                text = playbackState.currentTrack?.artist
                                    ?: "Tap to browse & play audio",
                                color = Color.White.copy(alpha = 0.7f),
                                fontSize = 10.sp,
                                maxLines = 1
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { AudioPlayerController.playPrevious(context) }) {
                            Icon(
                                imageIcons.SkipPrevious,
                                contentDescription = "Previous",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        IconButton(onClick = {
                            if (playbackState.currentTrack != null) {
                                AudioPlayerController.togglePlayPause()
                            } else {
                                onOpenMusic()
                            }
                        }) {
                            Icon(
                                if (playbackState.isPlaying) imageIcons.Pause else imageIcons.Play,
                                contentDescription = "Play/Pause",
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        IconButton(onClick = { AudioPlayerController.playNext(context) }) {
                            Icon(
                                imageIcons.SkipNext,
                                contentDescription = "Next",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

private object imageIcons {
    val Search = Icons.Default.Search
    val Mic = Icons.Default.Mic
    val Battery = Icons.Default.BatteryChargingFull
    val Memory = Icons.Default.Memory
    val MusicNote = Icons.Default.Audiotrack
    val SkipPrevious = Icons.Default.SkipPrevious
    val SkipNext = Icons.Default.SkipNext
    val Play = Icons.Default.PlayArrow
    val Pause = Icons.Default.Pause
}
