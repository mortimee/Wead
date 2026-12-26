package com.example.ui.apps

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.utils.SoundEngine
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class DrumPad(
    val id: String,
    val label: String,
    val sub: String,
    val color: Color
)

private val DRUM_PADS = listOf(
    DrumPad("crash", "CRASH", "Cymbal", Color(0xFFFFD54F)),
    DrumPad("hihat_open", "OH HAT", "Open", Color(0xFFFFAB40)),
    DrumPad("ride", "RIDE", "Bell", Color(0xFFFF7043)),
    DrumPad("tom_mid", "MID TOM", "High", Color(0xFF4FC3F7)),
    DrumPad("tom_low", "LOW TOM", "Floor", Color(0xFF29B6F6)),
    DrumPad("clap", "CLAP", "Hand", Color(0xFFCE93D8)),
    DrumPad("hihat_closed", "HI-HAT", "Closed", Color(0xFF00E5FF)),
    DrumPad("snare", "SNARE", "Punch", Color(0xFFFF4081)),
    DrumPad("kick", "KICK", "Bass", Color(0xFF00E676))
)

@Composable
fun DrumSetApp(
    accentColor: Color,
    onClose: () -> Unit
) {
    BackHandler { onClose() }

    val scope = rememberCoroutineScope()
    var activePad by remember { mutableStateOf<String?>(null) }
    var lastHit by remember { mutableStateOf("Tap pads to play the kit") }
    var volume by remember { mutableFloatStateOf(0.9f) }
    var isBeatPlaying by remember { mutableStateOf(false) }

    fun hitPad(pad: DrumPad) {
        activePad = pad.id
        lastHit = pad.label
        SoundEngine.playDrum(pad.id, volume)
        scope.launch {
            delay(120)
            if (activePad == pad.id) activePad = null
        }
    }

    // Simple 8-step rock groove loop
    LaunchedEffect(isBeatPlaying, volume) {
        if (!isBeatPlaying) return@LaunchedEffect
        val padMap = DRUM_PADS.associateBy { it.id }
        val pattern = listOf(
            listOf("kick", "hihat_closed"),
            listOf("hihat_closed"),
            listOf("snare", "hihat_closed"),
            listOf("hihat_closed"),
            listOf("kick", "hihat_closed"),
            listOf("kick", "hihat_closed"),
            listOf("snare", "hihat_closed"),
            listOf("hihat_open")
        )
        var step = 0
        while (isBeatPlaying) {
            pattern[step].forEach { id ->
                padMap[id]?.let { pad ->
                    activePad = pad.id
                    lastHit = "Beat: ${pad.label}"
                    SoundEngine.playDrum(pad.id, volume * 0.85f)
                }
            }
            step = (step + 1) % pattern.size
            delay(230)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0E0F14), Color(0xFF1E1310), Color(0xFF0A0A0E))
                )
            )
            .statusBarsPadding()
            .padding(12.dp)
            .testTag("drum_set_app_screen")
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFF1C1C24),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.MusicNote, contentDescription = null, tint = Color(0xFFFF6D00))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("Drum Set Studio", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text(lastHit, color = Color(0xFFFFAB40), fontSize = 11.sp)
                        }
                    }

                    IconButton(
                        onClick = {
                            isBeatPlaying = false
                            onClose()
                        },
                        modifier = Modifier.testTag("drums_close_button")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close Drum Set", tint = Color.White)
                    }
                }
            }

            // Beat Loop & Volume Controls
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF181820),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = { isBeatPlaying = !isBeatPlaying },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isBeatPlaying) Color(0xFFD32F2F) else accentColor
                        ),
                        modifier = Modifier.testTag("drums_beat_toggle")
                    ) {
                        Icon(
                            imageVector = if (isBeatPlaying) Icons.Default.Stop else Icons.Default.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isBeatPlaying) "Stop Beat" else "Auto Beat", fontSize = 12.sp)
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text("Kit Volume ${(volume * 100).toInt()}%", color = Color.White, fontSize = 11.sp)
                        Slider(
                            value = volume,
                            onValueChange = { volume = it },
                            colors = SliderDefaults.colors(
                                thumbColor = Color(0xFFFF6D00),
                                activeTrackColor = Color(0xFFFF6D00)
                            )
                        )
                    }
                }
            }

            // 3x3 Interactive Drum Pad Grid
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(DRUM_PADS, key = { it.id }) { pad ->
                    val isHit = activePad == pad.id
                    Box(
                        modifier = Modifier
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                if (isHit) pad.color.copy(alpha = 0.85f)
                                else Color(0xFF1F1F28)
                            )
                            .border(
                                width = if (isHit) 3.dp else 1.5.dp,
                                color = if (isHit) Color.White else pad.color.copy(alpha = 0.7f),
                                shape = RoundedCornerShape(20.dp)
                            )
                            .clickable { hitPad(pad) }
                            .testTag("drum_pad_${pad.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = pad.label,
                                color = if (isHit) Color.Black else pad.color,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = pad.sub,
                                color = if (isHit) Color.Black.copy(alpha = 0.75f) else Color.White.copy(alpha = 0.65f),
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
