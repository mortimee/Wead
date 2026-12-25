package com.example.ui.quickpanel

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat

data class SamsungQuickTile(
    val title: String,
    val icon: ImageVector,
    var isActive: Boolean,
    val actionKey: String
)

@Composable
fun QuickPanelPopup(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var brightness by remember { mutableStateOf(0.7f) }
    var volume by remember { mutableStateOf(0.5f) }
    val audioManager = remember { context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager }
    val cameraManager = remember { context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager }
    var isFlashOn by remember { mutableStateOf(false) }

    // Samsung One UI style quick toggle tiles
    var tiles by remember {
        mutableStateOf(
            listOf(
                SamsungQuickTile("Wi-Fi", Icons.Default.Wifi, true, "wifi"),
                SamsungQuickTile("Bluetooth", Icons.Default.Bluetooth, true, "bluetooth"),
                SamsungQuickTile("Sound", Icons.Default.VolumeUp, true, "sound"),
                SamsungQuickTile("Auto Rotate", Icons.Default.ScreenRotation, false, "rotate"),
                SamsungQuickTile("Flashlight", Icons.Default.FlashlightOn, false, "flashlight"),
                SamsungQuickTile("Location", Icons.Default.LocationOn, true, "location"),
                SamsungQuickTile("Mobile Data", Icons.Default.SignalCellularAlt, true, "data"),
                SamsungQuickTile("Power Saving", Icons.Default.BatterySaver, false, "power"),
                SamsungQuickTile("Airplane", Icons.Default.AirplanemodeActive, false, "airplane"),
                SamsungQuickTile("Dark Mode", Icons.Default.DarkMode, true, "dark")
            )
        )
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            try {
                val cameraId = cameraManager?.cameraIdList?.get(0)
                if (cameraId != null) {
                    isFlashOn = !isFlashOn
                    cameraManager.setTorchMode(cameraId, isFlashOn)
                    tiles = tiles.map { if (it.actionKey == "flashlight") it.copy(isActive = isFlashOn) else it }
                }
            } catch (e: Exception) {}
        }
    }

    Surface(
        modifier = modifier
            .width(340.dp)
            .clip(RoundedCornerShape(24.dp)),
        color = Color(0xFF16161A).copy(alpha = 0.95f),
        shadowElevation = 20.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Samsung One UI Quick Panel",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White, modifier = Modifier.size(18.dp))
                }
            }

            // Quick Toggle Grid (Samsung Style: 5 columns x 2 rows = 10 tiles)
            LazyVerticalGrid(
                columns = GridCells.Fixed(5),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(tiles) { tile ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                when (tile.actionKey) {
                                    "flashlight" -> {
                                        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                                            try {
                                                val cameraId = cameraManager?.cameraIdList?.get(0)
                                                if (cameraId != null) {
                                                    isFlashOn = !isFlashOn
                                                    cameraManager.setTorchMode(cameraId, isFlashOn)
                                                    tiles = tiles.map { if (it.actionKey == "flashlight") it.copy(isActive = isFlashOn) else it }
                                                }
                                            } catch (e: Exception) {}
                                        } else {
                                            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                        }
                                    }
                                    else -> {
                                        tiles = tiles.map {
                                            if (it.actionKey == tile.actionKey) it.copy(isActive = !it.isActive) else it
                                        }
                                        Toast.makeText(context, "${tile.title} ${if (!tile.isActive) "Enabled" else "Disabled"}", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }
                            .padding(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(
                                    color = if (tile.isActive) Color(0xFF0078D7) else Color(0xFF2C2C35),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = tile.icon,
                                contentDescription = tile.title,
                                tint = if (tile.isActive) Color.White else Color.LightGray,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = tile.title,
                            color = Color.White,
                            fontSize = 10.sp,
                            maxLines = 1,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Divider(color = Color.DarkGray)

            // Brightness Slider
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.BrightnessMedium, contentDescription = null, tint = Color.Yellow, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Brightness", color = Color.White, fontSize = 12.sp)
                    }
                    Text("${(brightness * 100).toInt()}%", color = Color.Gray, fontSize = 12.sp)
                }
                Slider(
                    value = brightness,
                    onValueChange = { brightness = it },
                    colors = SliderDefaults.colors(
                        thumbColor = Color(0xFF0078D7),
                        activeTrackColor = Color(0xFF0078D7)
                    )
                )
            }

            // Volume Slider
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.VolumeUp, contentDescription = null, tint = Color(0xFF00E676), modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Volume", color = Color.White, fontSize = 12.sp)
                    }
                    Text("${(volume * 100).toInt()}%", color = Color.Gray, fontSize = 12.sp)
                }
                Slider(
                    value = volume,
                    onValueChange = {
                        volume = it
                        try {
                            val maxVol = audioManager?.getStreamMaxVolume(AudioManager.STREAM_MUSIC) ?: 100
                            audioManager?.setStreamVolume(AudioManager.STREAM_MUSIC, (it * maxVol).toInt(), 0)
                        } catch (e: Exception) {}
                    },
                    colors = SliderDefaults.colors(
                        thumbColor = Color(0xFF00E676),
                        activeTrackColor = Color(0xFF00E676)
                    )
                )
            }
        }
    }
}
