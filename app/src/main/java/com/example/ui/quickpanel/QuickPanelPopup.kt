package com.example.ui.quickpanel

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.NotificationManager
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.camera2.CameraManager
import android.location.LocationManager
import android.media.AudioManager
import android.net.Uri
import android.net.wifi.WifiManager
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat

private data class SamsungQuickTile(
    val title: String,
    val icon: ImageVector,
    val isActive: Boolean,
    val actionKey: String
)

@SuppressLint("MissingPermission")
@Composable
fun QuickPanelPopup(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val audioManager = remember { context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager }
    val wifiManager = remember { context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager }
    val bluetoothManager = remember { context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager }
    val cameraManager = remember { context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager }
    val locationManager = remember { context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager }
    val powerManager = remember { context.getSystemService(Context.POWER_SERVICE) as? PowerManager }
    val notificationManager = remember { context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager }

    var isFlashOn by remember { mutableStateOf(false) }
    var darkModeActive by remember { mutableStateOf(true) }
    var canWriteSettings by remember { mutableStateOf(Settings.System.canWrite(context)) }

    fun readBrightness(): Float {
        return try {
            val raw = Settings.System.getInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS, 180)
            (raw / 255f).coerceIn(0.05f, 1f)
        } catch (_: Exception) {
            0.7f
        }
    }

    fun readVolume(): Float {
        return try {
            val maxVol = audioManager?.getStreamMaxVolume(AudioManager.STREAM_MUSIC) ?: 15
            val curVol = audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: 7
            (curVol.toFloat() / maxVol.coerceAtLeast(1)).coerceIn(0f, 1f)
        } catch (_: Exception) {
            0.5f
        }
    }

    fun readWifiEnabled(): Boolean = try {
        wifiManager?.isWifiEnabled == true
    } catch (_: Exception) {
        false
    }

    fun readBluetoothEnabled(): Boolean = try {
        bluetoothManager?.adapter?.isEnabled == true
    } catch (_: Exception) {
        false
    }

    fun readAutoRotate(): Boolean = try {
        Settings.System.getInt(context.contentResolver, Settings.System.ACCELEROMETER_ROTATION, 0) == 1
    } catch (_: Exception) {
        false
    }

    fun readLocationEnabled(): Boolean = try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            locationManager?.isLocationEnabled == true
        } else {
            @Suppress("DEPRECATION")
            locationManager?.isProviderEnabled(LocationManager.GPS_PROVIDER) == true
        }
    } catch (_: Exception) {
        false
    }

    fun readAirplaneMode(): Boolean = try {
        Settings.Global.getInt(context.contentResolver, Settings.Global.AIRPLANE_MODE_ON, 0) == 1
    } catch (_: Exception) {
        false
    }

    fun readSoundOn(): Boolean = try {
        audioManager?.ringerMode == AudioManager.RINGER_MODE_NORMAL
    } catch (_: Exception) {
        true
    }

    fun readPowerSaver(): Boolean = try {
        powerManager?.isPowerSaveMode == true
    } catch (_: Exception) {
        false
    }

    var brightness by remember { mutableFloatStateOf(readBrightness()) }
    var volume by remember { mutableFloatStateOf(readVolume()) }

    fun buildTiles(): List<SamsungQuickTile> = listOf(
        SamsungQuickTile("Wi-Fi", if (readWifiEnabled()) Icons.Default.Wifi else Icons.Default.WifiOff, readWifiEnabled(), "wifi"),
        SamsungQuickTile("Bluetooth", if (readBluetoothEnabled()) Icons.Default.Bluetooth else Icons.Default.BluetoothDisabled, readBluetoothEnabled(), "bluetooth"),
        SamsungQuickTile("Sound", if (readSoundOn()) Icons.Default.VolumeUp else Icons.Default.VolumeOff, readSoundOn(), "sound"),
        SamsungQuickTile("Auto Rotate", Icons.Default.ScreenRotation, readAutoRotate(), "rotate"),
        SamsungQuickTile("Flashlight", if (isFlashOn) Icons.Default.FlashlightOn else Icons.Default.FlashlightOff, isFlashOn, "flashlight"),
        SamsungQuickTile("Location", Icons.Default.LocationOn, readLocationEnabled(), "location"),
        SamsungQuickTile("Mobile Data", Icons.Default.SignalCellularAlt, true, "data"),
        SamsungQuickTile("Power Save", Icons.Default.BatterySaver, readPowerSaver(), "power"),
        SamsungQuickTile("Airplane", Icons.Default.AirplanemodeActive, readAirplaneMode(), "airplane"),
        SamsungQuickTile("Dark Mode", Icons.Default.DarkMode, darkModeActive, "dark")
    )

    var tiles by remember { mutableStateOf(buildTiles()) }

    fun openWriteSettingsGrant() {
        try {
            val intent = Intent(
                Settings.ACTION_MANAGE_WRITE_SETTINGS,
                Uri.parse("package:${context.packageName}")
            )
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "Unable to open system settings permission", Toast.LENGTH_SHORT).show()
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            try {
                val cameraId = cameraManager?.cameraIdList?.firstOrNull()
                if (cameraId != null) {
                    isFlashOn = !isFlashOn
                    cameraManager.setTorchMode(cameraId, isFlashOn)
                    tiles = buildTiles()
                }
            } catch (_: Exception) {
                Toast.makeText(context, "Flashlight unavailable", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val btPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            tiles = buildTiles()
            try {
                context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
            } catch (_: Exception) {
            }
        }
    }

    fun handleTileClick(tile: SamsungQuickTile) {
        when (tile.actionKey) {
            "wifi" -> {
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
                    try {
                        @Suppress("DEPRECATION")
                        wifiManager?.isWifiEnabled = !readWifiEnabled()
                        tiles = buildTiles()
                    } catch (_: Exception) {
                        context.startActivity(Intent(Settings.ACTION_WIFI_SETTINGS))
                    }
                } else {
                    try {
                        // Opens in-place floating Android Wi-Fi panel without leaving the launcher
                        context.startActivity(Intent(Settings.Panel.ACTION_WIFI))
                    } catch (_: Exception) {
                        context.startActivity(Intent(Settings.ACTION_WIFI_SETTINGS))
                    }
                }
            }
            "bluetooth" -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                    ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED
                ) {
                    btPermissionLauncher.launch(Manifest.permission.BLUETOOTH_CONNECT)
                    return
                }
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
                    try {
                        val adapter = bluetoothManager?.adapter
                        if (adapter != null) {
                            @Suppress("DEPRECATION")
                            if (adapter.isEnabled) adapter.disable() else adapter.enable()
                            tiles = buildTiles()
                            return
                        }
                    } catch (_: Exception) {
                    }
                }
                try {
                    context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
                } catch (_: Exception) {
                }
            }
            "sound" -> {
                try {
                    val am = audioManager
                    if (am != null) {
                        val nextMode = when (am.ringerMode) {
                            AudioManager.RINGER_MODE_NORMAL -> AudioManager.RINGER_MODE_VIBRATE
                            AudioManager.RINGER_MODE_VIBRATE -> AudioManager.RINGER_MODE_SILENT
                            else -> AudioManager.RINGER_MODE_NORMAL
                        }
                        if (nextMode == AudioManager.RINGER_MODE_SILENT &&
                            notificationManager?.isNotificationPolicyAccessGranted == false
                        ) {
                            context.startActivity(Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS))
                            Toast.makeText(context, "Allow Do Not Disturb access for Silent mode", Toast.LENGTH_SHORT).show()
                        } else {
                            am.ringerMode = nextMode
                            val label = when (nextMode) {
                                AudioManager.RINGER_MODE_NORMAL -> "Sound ON"
                                AudioManager.RINGER_MODE_VIBRATE -> "Vibrate"
                                else -> "Silent"
                            }
                            Toast.makeText(context, label, Toast.LENGTH_SHORT).show()
                        }
                    }
                } catch (_: Exception) {
                    try {
                        context.startActivity(Intent(Settings.Panel.ACTION_VOLUME))
                    } catch (_: Exception) {
                    }
                }
                tiles = buildTiles()
            }
            "rotate" -> {
                canWriteSettings = Settings.System.canWrite(context)
                if (canWriteSettings) {
                    try {
                        val next = if (readAutoRotate()) 0 else 1
                        Settings.System.putInt(context.contentResolver, Settings.System.ACCELEROMETER_ROTATION, next)
                        Toast.makeText(context, if (next == 1) "Auto Rotate ON" else "Auto Rotate OFF", Toast.LENGTH_SHORT).show()
                    } catch (_: Exception) {
                    }
                    tiles = buildTiles()
                } else {
                    Toast.makeText(context, "Grant Modify System Settings to control rotation", Toast.LENGTH_SHORT).show()
                    openWriteSettingsGrant()
                }
            }
            "flashlight" -> {
                if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                    try {
                        val cameraId = cameraManager?.cameraIdList?.firstOrNull()
                        if (cameraId != null) {
                            isFlashOn = !isFlashOn
                            cameraManager.setTorchMode(cameraId, isFlashOn)
                        }
                    } catch (_: Exception) {
                        Toast.makeText(context, "Flashlight error", Toast.LENGTH_SHORT).show()
                    }
                    tiles = buildTiles()
                } else {
                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                }
            }
            "location" -> {
                try {
                    context.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
                } catch (_: Exception) {
                }
            }
            "data" -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    try {
                        context.startActivity(Intent(Settings.Panel.ACTION_INTERNET_CONNECTIVITY))
                    } catch (_: Exception) {
                        context.startActivity(Intent(Settings.ACTION_DATA_ROAMING_SETTINGS))
                    }
                } else {
                    try {
                        context.startActivity(Intent(Settings.ACTION_DATA_ROAMING_SETTINGS))
                    } catch (_: Exception) {
                    }
                }
            }
            "power" -> {
                try {
                    context.startActivity(Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS))
                } catch (_: Exception) {
                }
            }
            "airplane" -> {
                try {
                    context.startActivity(Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS))
                } catch (_: Exception) {
                }
            }
            "dark" -> {
                darkModeActive = !darkModeActive
                tiles = buildTiles()
                Toast.makeText(context, if (darkModeActive) "Dark Mode ON" else "Dark Mode OFF", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Surface(
        modifier = modifier
            .widthIn(max = 340.dp)
            .fillMaxWidth(0.92f)
            .clip(RoundedCornerShape(24.dp))
            .testTag("quick_panel_popup"),
        color = Color(0xFF16161A).copy(alpha = 0.96f),
        shadowElevation = 20.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Quick Control Panel",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Text(
                        text = if (canWriteSettings) "Full phone control active" else "Tap below to grant full system control",
                        color = if (canWriteSettings) Color(0xFF00E676) else Color(0xFFFFD54F),
                        fontSize = 10.sp
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                }
            }

            if (!canWriteSettings) {
                FilledTonalButton(
                    onClick = { openWriteSettingsGrant() },
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = Color(0xFF0078D7),
                        contentColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Enable Full System Control", fontSize = 12.sp)
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(5),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(162.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(tiles, key = { it.actionKey }) { tile ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { handleTileClick(tile) }
                            .padding(2.dp)
                            .testTag("quick_tile_${tile.actionKey}")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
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
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = tile.title,
                            color = Color.White,
                            fontSize = 9.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            HorizontalDivider(color = Color.DarkGray)

            // Real Brightness Slider (writes system brightness if allowed + instant window preview)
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
                    onValueChange = { value ->
                        brightness = value
                        activity?.window?.let { win ->
                            val lp = win.attributes
                            lp.screenBrightness = value.coerceIn(0.05f, 1f)
                            win.attributes = lp
                        }
                        if (Settings.System.canWrite(context)) {
                            try {
                                Settings.System.putInt(
                                    context.contentResolver,
                                    Settings.System.SCREEN_BRIGHTNESS_MODE,
                                    Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL
                                )
                                Settings.System.putInt(
                                    context.contentResolver,
                                    Settings.System.SCREEN_BRIGHTNESS,
                                    (value * 255).toInt().coerceIn(10, 255)
                                )
                            } catch (_: Exception) {
                            }
                        }
                    },
                    colors = SliderDefaults.colors(
                        thumbColor = Color(0xFF0078D7),
                        activeTrackColor = Color(0xFF0078D7)
                    )
                )
            }

            // Real Volume Slider
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.VolumeUp, contentDescription = null, tint = Color(0xFF00E676), modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Media Volume", color = Color.White, fontSize = 12.sp)
                    }
                    Text("${(volume * 100).toInt()}%", color = Color.Gray, fontSize = 12.sp)
                }
                Slider(
                    value = volume,
                    onValueChange = { value ->
                        volume = value
                        try {
                            val maxVol = audioManager?.getStreamMaxVolume(AudioManager.STREAM_MUSIC) ?: 15
                            audioManager?.setStreamVolume(AudioManager.STREAM_MUSIC, (value * maxVol).toInt(), 0)
                        } catch (_: Exception) {
                        }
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
