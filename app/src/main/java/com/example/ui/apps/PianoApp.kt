package com.example.ui.apps

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.utils.SoundEngine
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class PianoKey(
    val note: String,
    val baseFreq: Double,
    val isBlack: Boolean = false
)

private val WHITE_KEYS = listOf(
    PianoKey("C", 261.63),
    PianoKey("D", 293.66),
    PianoKey("E", 329.63),
    PianoKey("F", 349.23),
    PianoKey("G", 392.00),
    PianoKey("A", 440.00),
    PianoKey("B", 493.88),
    PianoKey("C+", 523.25)
)

// Position index (relative to white key boundaries)
private val BLACK_KEY_DEFS = listOf(
    Triple(0, "C#", 277.18),
    Triple(1, "D#", 311.13),
    Triple(3, "F#", 369.99),
    Triple(4, "G#", 415.30),
    Triple(5, "A#", 466.16)
)

@Composable
fun PianoApp(
    accentColor: Color,
    onClose: () -> Unit
) {
    BackHandler { onClose() }

    val scope = rememberCoroutineScope()
    var octaveShift by remember { mutableIntStateOf(0) } // -1, 0, +1
    var sustainMs by remember { mutableIntStateOf(520) }
    var showLabels by remember { mutableStateOf(true) }
    var lastNote by remember { mutableStateOf("Tap any key to play") }
    var activeKey by remember { mutableStateOf<String?>(null) }

    fun multiplier(): Double = when (octaveShift) {
        -1 -> 0.5
        1 -> 2.0
        else -> 1.0
    }

    fun triggerNote(label: String, baseFreq: Double) {
        val freq = baseFreq * multiplier()
        val octaveNum = 4 + octaveShift + if (label == "C+") 1 else 0
        val displayLabel = label.replace("+", "") + octaveNum
        lastNote = "$displayLabel  (${freq.toInt()} Hz)"
        activeKey = label
        SoundEngine.playPianoNote(freq, sustainMs)
        scope.launch {
            delay(160)
            if (activeKey == label) activeKey = null
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0E0F14), Color(0xFF1A1610), Color(0xFF0B0B0F))
                )
            )
            .statusBarsPadding()
            .padding(12.dp)
            .testTag("piano_app_screen")
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Window Bar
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
                        Icon(Icons.Default.Piano, contentDescription = null, tint = Color(0xFFFFD54F))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("Grand Piano", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text(lastNote, color = Color(0xFFFFD54F), fontSize = 11.sp)
                        }
                    }

                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("piano_close_button")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close Piano", tint = Color.White)
                    }
                }
            }

            // Controls Row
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
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Octave ${4 + octaveShift}", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        FilledTonalIconButton(
                            onClick = { octaveShift = (octaveShift - 1).coerceAtLeast(-1) },
                            modifier = Modifier.testTag("piano_octave_down")
                        ) {
                            Icon(Icons.Default.Remove, contentDescription = "Lower octave")
                        }
                        FilledTonalIconButton(
                            onClick = { octaveShift = (octaveShift + 1).coerceAtMost(1) },
                            modifier = Modifier.testTag("piano_octave_up")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Higher octave")
                        }
                    }

                    FilterChip(
                        selected = showLabels,
                        onClick = { showLabels = !showLabels },
                        label = { Text("Notes", fontSize = 11.sp) }
                    )

                    FilterChip(
                        selected = sustainMs > 700,
                        onClick = { sustainMs = if (sustainMs > 700) 520 else 980 },
                        label = { Text("Sustain", fontSize = 11.sp) }
                    )
                }
            }

            // Quick Melody Pad Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("C" to 261.63, "E" to 329.63, "G" to 392.00).forEach { (note, freq) ->
                    Button(
                        onClick = { triggerNote(note, freq) },
                        colors = ButtonDefaults.buttonColors(containerColor = accentColor.copy(alpha = 0.25f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Chord $note", color = Color.White, fontSize = 11.sp)
                    }
                }
                Button(
                    onClick = {
                        scope.launch {
                            val melody = listOf(
                                "C" to 261.63,
                                "E" to 329.63,
                                "G" to 392.00,
                                "C+" to 523.25
                            )
                            melody.forEach { (n, f) ->
                                triggerNote(n, f)
                                delay(240)
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD54F)),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Demo", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            }

            // Interactive Piano Keyboard
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF0A0A0D))
                    .border(2.dp, Color(0xFF3A3020), RoundedCornerShape(16.dp))
                    .padding(6.dp)
            ) {
                val whiteKeyWidth = maxWidth / WHITE_KEYS.size
                val blackKeyWidth = whiteKeyWidth * 0.62f
                val blackKeyHeight = maxHeight * 0.58f

                // White Keys
                Row(modifier = Modifier.fillMaxSize()) {
                    WHITE_KEYS.forEach { key ->
                        val isPressed = activeKey == key.note
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .padding(horizontal = 1.5.dp)
                                .clip(RoundedCornerShape(bottomStart = 10.dp, bottomEnd = 10.dp))
                                .background(
                                    if (isPressed) Color(0xFFFFE082)
                                    else Color(0xFFF7F5EE)
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (isPressed) accentColor else Color(0xFFBDB8AB),
                                    shape = RoundedCornerShape(bottomStart = 10.dp, bottomEnd = 10.dp)
                                )
                                .clickable { triggerNote(key.note, key.baseFreq) }
                                .testTag("piano_key_${key.note}"),
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            if (showLabels) {
                                Text(
                                    text = key.note.replace("+", ""),
                                    color = Color(0xFF2B2B30),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    modifier = Modifier.padding(bottom = 16.dp)
                                )
                            }
                        }
                    }
                }

                // Black Keys Overlay
                BLACK_KEY_DEFS.forEach { (boundaryIndex, label, freq) ->
                    val isPressed = activeKey == label
                    val leftOffset = whiteKeyWidth * (boundaryIndex + 1) - (blackKeyWidth / 2f)
                    Box(
                        modifier = Modifier
                            .offset(x = leftOffset)
                            .width(blackKeyWidth)
                            .height(blackKeyHeight)
                            .clip(RoundedCornerShape(bottomStart = 8.dp, bottomEnd = 8.dp))
                            .background(
                                if (isPressed) Color(0xFF424250)
                                else Color(0xFF141418)
                            )
                            .border(
                                width = 1.dp,
                                color = if (isPressed) accentColor else Color(0xFF2E2E38),
                                shape = RoundedCornerShape(bottomStart = 8.dp, bottomEnd = 8.dp)
                            )
                            .clickable { triggerNote(label, freq) }
                            .testTag("piano_key_$label"),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        if (showLabels) {
                            Text(
                                text = label,
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(bottom = 10.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
