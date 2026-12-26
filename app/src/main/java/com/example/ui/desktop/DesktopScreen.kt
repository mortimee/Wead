package com.example.ui.desktop

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.camera2.CameraManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.model.AppInfo
import com.example.ui.dialogs.*
import com.example.ui.quickpanel.QuickPanelPopup
import com.example.ui.startmenu.StartMenu
import com.example.ui.taskbar.AppsTrayPopup
import com.example.ui.taskbar.Taskbar
import com.example.ui.widgets.WidgetsStack
import com.example.utils.AppLoader

data class DesktopShortcut(
    val title: String,
    val icon: ImageVector,
    val actionType: String,
    val packageName: String? = null
)

private const val PREFS_NAME = "pc_launcher_prefs"
private const val KEY_PINNED_APPS = "pinned_desktop_apps"

@Composable
fun DesktopScreen() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE) }
    var apps by remember { mutableStateOf<List<AppInfo>>(emptyList()) }
    var pinnedPackages by remember {
        mutableStateOf(prefs.getStringSet(KEY_PINNED_APPS, emptySet())?.toSet() ?: emptySet())
    }
    var isStartMenuOpen by remember { mutableStateOf(false) }
    var isAppsTrayOpen by remember { mutableStateOf(false) }
    var isQuickPanelOpen by remember { mutableStateOf(false) }
    var activeDialog by remember { mutableStateOf<String?>(null) }
    var isFlashlightOn by remember { mutableStateOf(false) }
    var currentTheme by remember { mutableStateOf("default") }

    fun savePinnedPackages(updated: Set<String>) {
        pinnedPackages = updated
        prefs.edit().putStringSet(KEY_PINNED_APPS, updated).apply()
    }

    fun launchApp(app: AppInfo) {
        try {
            val intent = context.packageManager.getLaunchIntentForPackage(app.packageName)
            if (intent != null) {
                context.startActivity(intent)
            } else {
                Toast.makeText(context, "Cannot launch ${app.appName}", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            Toast.makeText(context, "Error launching app", Toast.LENGTH_SHORT).show()
        }
    }

    // Load installed apps & device service apps
    LaunchedEffect(Unit) {
        apps = AppLoader.getInstalledApps(context)
    }

    val pinnedApps = remember(apps, pinnedPackages) {
        apps.filter { pinnedPackages.contains(it.packageName) }
    }

    // Flashlight permission & toggle
    val cameraManager = remember { context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager }
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            try {
                val cameraId = cameraManager?.cameraIdList?.get(0)
                if (cameraId != null) {
                    isFlashlightOn = !isFlashlightOn
                    cameraManager.setTorchMode(cameraId, isFlashlightOn)
                    Toast.makeText(context, "Flashlight ${if (isFlashlightOn) "ON" else "OFF"}", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Flashlight error", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Default desktop shortcuts matching user screenshot style
    val desktopShortcuts = listOf(
        DesktopShortcut("User", Icons.Default.Person, "user"),
        DesktopShortcut("Locked A..", Icons.Default.Lock, "locked"),
        DesktopShortcut("This PC", Icons.Default.Computer, "this_pc"),
        DesktopShortcut("Flash", Icons.Default.FlashlightOn, "flash"),
        DesktopShortcut("Theme", Icons.Default.Palette, "theme"),
        DesktopShortcut("Recycle..", Icons.Default.Delete, "recycle"),
        DesktopShortcut("call", Icons.Default.Phone, "call"),
        DesktopShortcut("WhatsApp", Icons.Default.Chat, "whatsapp", "com.whatsapp"),
        DesktopShortcut("Wallpape..", Icons.Default.Wallpaper, "wallpaper"),
        DesktopShortcut("YouTube", Icons.Default.PlayArrow, "youtube", "com.google.android.youtube"),
        DesktopShortcut("Google", Icons.Default.Search, "google", "com.google.android.googlequicksearchbox"),
        DesktopShortcut("Network", Icons.Default.NetworkWifi, "network"),
        DesktopShortcut("Launcher..", Icons.Default.Settings, "settings")
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = when (currentTheme) {
                    "dark" -> Brush.verticalGradient(listOf(Color(0xFF0F0F12), Color(0xFF1E1E24)))
                    "cyberpunk" -> Brush.verticalGradient(listOf(Color(0xFF1A0033), Color(0xFF330066)))
                    "emerald" -> Brush.verticalGradient(listOf(Color(0xFF0A2E12), Color(0xFF14532D)))
                    else -> Brush.verticalGradient(listOf(Color(0xFF8B0000), Color(0xFF121218), Color(0xFF00008B)))
                }
            )
    ) {
        // Futuristic abstract wallpaper lines overlay
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 3f
            drawLine(
                color = Color.Red.copy(alpha = 0.25f),
                start = Offset(0f, 0f),
                end = Offset(size.width, size.height),
                strokeWidth = strokeWidth * 8
            )
            drawLine(
                color = Color.Blue.copy(alpha = 0.25f),
                start = Offset(0f, size.height * 0.3f),
                end = Offset(size.width, size.height * 0.9f),
                strokeWidth = strokeWidth * 8
            )
        }

        // Main Desktop Layout: Scrollable icons on left, Widgets on right
        Row(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(bottom = 54.dp, top = 8.dp, start = 6.dp, end = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Desktop Shortcuts & Pinned Phone Apps Grid (scrollable)
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .fillMaxHeight()
                    .width(156.dp)
                    .testTag("desktop_icons_grid"),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(desktopShortcuts, key = { "shortcut_${it.actionType}" }) { shortcut ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                when (shortcut.actionType) {
                                    "user" -> activeDialog = "user"
                                    "locked" -> activeDialog = "locked"
                                    "this_pc" -> activeDialog = "this_pc"
                                    "flash" -> {
                                        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                                            try {
                                                val cameraId = cameraManager?.cameraIdList?.get(0)
                                                if (cameraId != null) {
                                                    isFlashlightOn = !isFlashlightOn
                                                    cameraManager.setTorchMode(cameraId, isFlashlightOn)
                                                }
                                            } catch (e: Exception) {}
                                        } else {
                                            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                        }
                                    }
                                    "theme" -> activeDialog = "theme"
                                    "recycle" -> activeDialog = "recycle"
                                    "call" -> {
                                        try {
                                            val intent = Intent(Intent.ACTION_DIAL)
                                            context.startActivity(intent)
                                        } catch (e: Exception) {
                                            Toast.makeText(context, "Cannot open dialer", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                    "whatsapp", "youtube", "google" -> {
                                        val pkg = shortcut.packageName
                                        if (pkg != null) {
                                            val intent = context.packageManager.getLaunchIntentForPackage(pkg)
                                            if (intent != null) {
                                                context.startActivity(intent)
                                            } else {
                                                val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com"))
                                                context.startActivity(webIntent)
                                            }
                                        }
                                    }
                                    "network" -> {
                                        try {
                                            context.startActivity(Intent(android.provider.Settings.ACTION_WIFI_SETTINGS))
                                        } catch (e: Exception) {}
                                    }
                                    "settings" -> activeDialog = "settings"
                                }
                            }
                            .padding(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.Black.copy(alpha = 0.4f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = shortcut.icon,
                                contentDescription = shortcut.title,
                                tint = when (shortcut.actionType) {
                                    "user" -> Color(0xFF00E676)
                                    "locked" -> Color(0xFFFFC107)
                                    "this_pc" -> Color(0xFF00B0FF)
                                    "flash" -> Color(0xFFFFEE58)
                                    "theme" -> Color(0xFFCE93D8)
                                    "call" -> Color(0xFF00BCD4)
                                    "whatsapp" -> Color(0xFF25D366)
                                    "youtube" -> Color(0xFFFF0000)
                                    "google" -> Color(0xFF4285F4)
                                    else -> Color.White
                                },
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = shortcut.title,
                            color = Color.Red,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // Pinned phone apps added from the taskbar up-arrow Apps Tray
                items(pinnedApps, key = { "app_${it.packageName}" }) { app ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { launchApp(app) }
                            .padding(4.dp)
                            .testTag("desktop_app_${app.packageName}")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.Black.copy(alpha = 0.4f)),
                            contentAlignment = Alignment.Center
                        ) {
                            val bitmap = app.bitmapIcon
                            if (bitmap != null) {
                                Image(
                                    bitmap = bitmap.asImageBitmap(),
                                    contentDescription = app.appName,
                                    modifier = Modifier.size(34.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Android,
                                    contentDescription = app.appName,
                                    tint = Color(0xFF00E676),
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = app.appName,
                            color = Color.Red,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // Right-side Widgets Stack
            WidgetsStack(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                onOpenSearch = {
                    try {
                        val intent = Intent(Intent.ACTION_WEB_SEARCH)
                        context.startActivity(intent)
                    } catch (e: Exception) {}
                }
            )
        }

        // Bottom Taskbar
        Taskbar(
            onToggleStartMenu = {
                isAppsTrayOpen = false
                isQuickPanelOpen = false
                isStartMenuOpen = !isStartMenuOpen
            },
            onOpenBrowser = {
                try {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com"))
                    context.startActivity(intent)
                } catch (e: Exception) {}
            },
            onOpenChat = {
                try {
                    val intent = Intent(Intent.ACTION_MAIN).apply { addCategory(Intent.CATEGORY_APP_MESSAGING) }
                    context.startActivity(intent)
                } catch (e: Exception) {
                    Toast.makeText(context, "Opening browser chat", Toast.LENGTH_SHORT).show()
                }
            },
            onOpenCall = {
                try {
                    context.startActivity(Intent(Intent.ACTION_DIAL))
                } catch (e: Exception) {}
            },
            onToggleAppsTray = {
                isStartMenuOpen = false
                isQuickPanelOpen = false
                isAppsTrayOpen = !isAppsTrayOpen
            },
            onOpenQuickPanel = {
                isStartMenuOpen = false
                isAppsTrayOpen = false
                isQuickPanelOpen = !isQuickPanelOpen
            },
            isAppsTrayOpen = isAppsTrayOpen,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
        )

        // Start Menu Drawer Overlay
        if (isStartMenuOpen) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable { isStartMenuOpen = false }
            ) {
                StartMenu(
                    apps = apps,
                    onAppClick = { app ->
                        isStartMenuOpen = false
                        launchApp(app)
                    },
                    onOpenSettings = {
                        isStartMenuOpen = false
                        activeDialog = "settings"
                    },
                    onDismiss = { isStartMenuOpen = false },
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .navigationBarsPadding()
                        .padding(start = 8.dp, bottom = 60.dp)
                )
            }
        }

        // Scrollable Phone Apps Tray Popup (Taskbar Up Arrow Button)
        if (isAppsTrayOpen) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable { isAppsTrayOpen = false }
            ) {
                AppsTrayPopup(
                    apps = apps,
                    pinnedPackages = pinnedPackages,
                    onAppClick = { app ->
                        isAppsTrayOpen = false
                        launchApp(app)
                    },
                    onTogglePin = { app ->
                        val updated = if (pinnedPackages.contains(app.packageName)) {
                            pinnedPackages - app.packageName
                        } else {
                            pinnedPackages + app.packageName
                        }
                        savePinnedPackages(updated)
                    },
                    onPinAll = {
                        savePinnedPackages(apps.map { it.packageName }.toSet())
                        Toast.makeText(context, "All phone apps added to launcher screen", Toast.LENGTH_SHORT).show()
                    },
                    onClearPinned = {
                        savePinnedPackages(emptySet())
                    },
                    onDismiss = { isAppsTrayOpen = false },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .navigationBarsPadding()
                        .padding(end = 10.dp, bottom = 60.dp)
                )
            }
        }

        // Quick Panel Popup (Bottom Right Message Button)
        if (isQuickPanelOpen) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable { isQuickPanelOpen = false }
            ) {
                QuickPanelPopup(
                    onDismiss = { isQuickPanelOpen = false },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .navigationBarsPadding()
                        .padding(end = 12.dp, bottom = 60.dp)
                )
            }
        }

        // Dialogs
        when (activeDialog) {
            "this_pc" -> ThisPcDialog(onDismiss = { activeDialog = null })
            "locked" -> LockedAppsDialog(onDismiss = { activeDialog = null })
            "theme" -> ThemeDialog(
                onThemeSelected = { currentTheme = it },
                onDismiss = { activeDialog = null }
            )
            "recycle" -> RecycleBinDialog(onDismiss = { activeDialog = null })
            "settings" -> LauncherSettingsDialog(
                onDismiss = { activeDialog = null },
                onOpenRunningTasks = { activeDialog = "running_tasks" }
            )
            "running_tasks" -> RunningTasksDialog(onDismiss = { activeDialog = null })
            "user" -> AlertDialog(
                onDismissRequest = { activeDialog = null },
                title = { Text("User Profile") },
                text = { Text("Logged in as: PC Launcher Administrator\nDevice: Android Streaming Emulator") },
                confirmButton = { TextButton(onClick = { activeDialog = null }) { Text("OK") } }
            )
        }
    }
}
