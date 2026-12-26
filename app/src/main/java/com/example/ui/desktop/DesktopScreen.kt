package com.example.ui.desktop

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.camera2.CameraManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.model.AppInfo
import com.example.model.BuiltInApps
import com.example.model.DesktopCustomization
import com.example.model.LauncherColors
import com.example.model.LauncherThemes
import com.example.ui.apps.DrumSetApp
import com.example.ui.apps.FileManagerApp
import com.example.ui.apps.MemoryGameApp
import com.example.ui.apps.PianoApp
import com.example.ui.apps.SnakeGameApp
import com.example.ui.apps.TicTacToeApp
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

    var customization by remember {
        mutableStateOf(
            DesktopCustomization(
                themeId = prefs.getString("theme_id", "default") ?: "default",
                labelColorId = prefs.getString("label_color_id", "theme") ?: "theme",
                accentColorId = prefs.getString("accent_color_id", "theme") ?: "theme",
                iconSizeDp = prefs.getInt("icon_size_dp", 48),
                gridColumns = prefs.getInt("grid_columns", 2),
                showSearchWidget = prefs.getBoolean("show_search_widget", true),
                showClockWidget = prefs.getBoolean("show_clock_widget", true),
                showMediaWidget = prefs.getBoolean("show_media_widget", true),
                showWallpaperLines = prefs.getBoolean("show_wallpaper_lines", true),
                taskbarTransparent = prefs.getBoolean("taskbar_transparent", false)
            )
        )
    }

    fun updateCustomization(updated: DesktopCustomization) {
        customization = updated
        prefs.edit()
            .putString("theme_id", updated.themeId)
            .putString("label_color_id", updated.labelColorId)
            .putString("accent_color_id", updated.accentColorId)
            .putInt("icon_size_dp", updated.iconSizeDp)
            .putInt("grid_columns", updated.gridColumns)
            .putBoolean("show_search_widget", updated.showSearchWidget)
            .putBoolean("show_clock_widget", updated.showClockWidget)
            .putBoolean("show_media_widget", updated.showMediaWidget)
            .putBoolean("show_wallpaper_lines", updated.showWallpaperLines)
            .putBoolean("taskbar_transparent", updated.taskbarTransparent)
            .apply()
    }

    val activeTheme = remember(customization.themeId) { LauncherThemes.findById(customization.themeId) }
    val activeAccent = remember(customization.accentColorId, activeTheme) {
        LauncherColors.resolveAccentColor(customization.accentColorId, activeTheme)
    }
    val activeLabelColor = remember(customization.labelColorId, activeTheme) {
        LauncherColors.resolveLabelColor(customization.labelColorId, activeTheme)
    }

    var apps by remember { mutableStateOf<List<AppInfo>>(emptyList()) }
    var pinnedPackages by remember {
        mutableStateOf(prefs.getStringSet(KEY_PINNED_APPS, emptySet())?.toSet() ?: emptySet())
    }
    var isStartMenuOpen by remember { mutableStateOf(false) }
    var isAppsTrayOpen by remember { mutableStateOf(false) }
    var isQuickPanelOpen by remember { mutableStateOf(false) }
    var isCustomizationOpen by remember { mutableStateOf(false) }
    var activeDialog by remember { mutableStateOf<String?>(null) }
    var activeBuiltInApp by remember { mutableStateOf<String?>(null) }
    var isFlashlightOn by remember { mutableStateOf(false) }

    fun closePopups() {
        isStartMenuOpen = false
        isAppsTrayOpen = false
        isQuickPanelOpen = false
    }

    fun savePinnedPackages(updated: Set<String>) {
        pinnedPackages = updated
        prefs.edit().putStringSet(KEY_PINNED_APPS, updated).apply()
    }

    fun launchApp(app: AppInfo) {
        try {
            val intent = context.packageManager.getLaunchIntentForPackage(app.packageName)?.apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (intent != null) {
                context.startActivity(intent)
            } else {
                Toast.makeText(context, "Cannot launch ${app.appName}", Toast.LENGTH_SHORT).show()
            }
        } catch (_: Exception) {
            Toast.makeText(context, "Error launching app", Toast.LENGTH_SHORT).show()
        }
    }

    // Real launcher behavior: pressing Back on the home screen closes any overlay or does nothing
    BackHandler(enabled = true) {
        when {
            activeBuiltInApp != null -> activeBuiltInApp = null
            activeDialog != null -> activeDialog = null
            isCustomizationOpen -> isCustomizationOpen = false
            isQuickPanelOpen -> isQuickPanelOpen = false
            isAppsTrayOpen -> isAppsTrayOpen = false
            isStartMenuOpen -> isStartMenuOpen = false
            // Otherwise stay on home screen (do nothing)
        }
    }

    LaunchedEffect(Unit) {
        apps = AppLoader.getInstalledApps(context)
    }

    val pinnedApps = remember(apps, pinnedPackages) {
        apps.filter { pinnedPackages.contains(it.packageName) }
    }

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
            } catch (_: Exception) {
                Toast.makeText(context, "Flashlight error", Toast.LENGTH_SHORT).show()
            }
        }
    }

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

    // Full-screen built-in File Manager, Music & Game apps run directly on the launcher screen
    when (activeBuiltInApp) {
        "files" -> {
            FileManagerApp(accentColor = activeAccent, initialTab = 0, onClose = { activeBuiltInApp = null })
            return
        }
        "piano" -> {
            PianoApp(accentColor = activeAccent, onClose = { activeBuiltInApp = null })
            return
        }
        "drums" -> {
            DrumSetApp(accentColor = activeAccent, onClose = { activeBuiltInApp = null })
            return
        }
        "tictactoe" -> {
            TicTacToeApp(accentColor = activeAccent, onClose = { activeBuiltInApp = null })
            return
        }
        "memory" -> {
            MemoryGameApp(accentColor = activeAccent, onClose = { activeBuiltInApp = null })
            return
        }
        "snake" -> {
            SnakeGameApp(accentColor = activeAccent, onClose = { activeBuiltInApp = null })
            return
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(activeTheme.backgroundColors))
            .pointerInput(Unit) {
                detectTapGestures(
                    onLongPress = {
                        closePopups()
                        isCustomizationOpen = true
                    }
                )
            }
            .testTag("launcher_desktop_root")
    ) {
        // Futuristic diagonal accent stripes matching active theme
        if (customization.showWallpaperLines) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawLine(
                    color = activeTheme.lineColorA.copy(alpha = 0.28f),
                    start = Offset(0f, size.height * 0.08f),
                    end = Offset(size.width, size.height * 0.62f),
                    strokeWidth = 34f
                )
                drawLine(
                    color = activeTheme.lineColorB.copy(alpha = 0.28f),
                    start = Offset(0f, size.height * 0.28f),
                    end = Offset(size.width, size.height * 0.86f),
                    strokeWidth = 34f
                )
                drawLine(
                    color = activeTheme.accentColor.copy(alpha = 0.14f),
                    start = Offset(0f, size.height * 0.45f),
                    end = Offset(size.width, size.height * 0.98f),
                    strokeWidth = 18f
                )
            }
        }

        // Main Desktop Layout: scrollable icon grid on left, scrollable widgets on right
        Row(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(bottom = 56.dp, top = 8.dp, start = 6.dp, end = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val iconColumnWidth = if (customization.gridColumns == 3) 204.dp else 156.dp

            LazyVerticalGrid(
                columns = GridCells.Fixed(customization.gridColumns),
                modifier = Modifier
                    .fillMaxHeight()
                    .width(iconColumnWidth)
                    .testTag("desktop_icons_grid"),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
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
                                    "this_pc" -> activeBuiltInApp = "files"
                                    "flash" -> {
                                        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                                            try {
                                                val cameraId = cameraManager?.cameraIdList?.get(0)
                                                if (cameraId != null) {
                                                    isFlashlightOn = !isFlashlightOn
                                                    cameraManager.setTorchMode(cameraId, isFlashlightOn)
                                                }
                                            } catch (_: Exception) {}
                                        } else {
                                            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                        }
                                    }
                                    "theme", "wallpaper" -> isCustomizationOpen = true
                                    "recycle" -> activeDialog = "recycle"
                                    "call" -> {
                                        try {
                                            context.startActivity(Intent(Intent.ACTION_DIAL))
                                        } catch (_: Exception) {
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
                                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com")))
                                            }
                                        }
                                    }
                                    "network" -> {
                                        try {
                                            context.startActivity(Intent(android.provider.Settings.ACTION_WIFI_SETTINGS))
                                        } catch (_: Exception) {}
                                    }
                                    "settings" -> activeDialog = "settings"
                                }
                            }
                            .padding(3.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(customization.iconSizeDp.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.Black.copy(alpha = 0.42f)),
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
                                    "theme", "wallpaper" -> Color(0xFFCE93D8)
                                    "call" -> Color(0xFF00BCD4)
                                    "whatsapp" -> Color(0xFF25D366)
                                    "youtube" -> Color(0xFFFF0000)
                                    "google" -> Color(0xFF4285F4)
                                    else -> Color.White
                                },
                                modifier = Modifier.size((customization.iconSizeDp * 0.58f).dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = shortcut.title,
                            color = activeLabelColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // Built-in launcher apps (Piano, Drum Set, Tic-Tac-Toe, Memory, Snake)
                items(BuiltInApps.all, key = { "builtin_${it.id}" }) { app ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { activeBuiltInApp = app.id }
                            .padding(3.dp)
                            .testTag("desktop_builtin_${app.id}")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(customization.iconSizeDp.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(app.tint.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = app.icon,
                                contentDescription = app.name,
                                tint = app.tint,
                                modifier = Modifier.size((customization.iconSizeDp * 0.58f).dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = app.name,
                            color = activeLabelColor,
                            fontSize = 10.sp,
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
                            .padding(3.dp)
                            .testTag("desktop_app_${app.packageName}")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(customization.iconSizeDp.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.Black.copy(alpha = 0.42f)),
                            contentAlignment = Alignment.Center
                        ) {
                            val bitmap = app.bitmapIcon
                            if (bitmap != null) {
                                Image(
                                    bitmap = bitmap.asImageBitmap(),
                                    contentDescription = app.appName,
                                    modifier = Modifier.size((customization.iconSizeDp * 0.7f).dp)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Android,
                                    contentDescription = app.appName,
                                    tint = Color(0xFF00E676),
                                    modifier = Modifier.size((customization.iconSizeDp * 0.58f).dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = app.appName,
                            color = activeLabelColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // Right-side scrollable Widgets Stack + subtle long-press tip
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WidgetsStack(
                    modifier = Modifier.fillMaxWidth(),
                    widgetColor = activeTheme.widgetColor,
                    accentColor = activeAccent,
                    showSearch = customization.showSearchWidget,
                    showClock = customization.showClockWidget,
                    showMedia = customization.showMediaWidget,
                    onOpenSearch = {
                        try {
                            context.startActivity(Intent(Intent.ACTION_WEB_SEARCH).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                        } catch (_: Exception) {}
                    },
                    onOpenMusic = {
                        closePopups()
                        activeBuiltInApp = "files"
                    }
                )

                // Quick button to also open customization with one tap
                Surface(
                    onClick = {
                        closePopups()
                        isCustomizationOpen = true
                    },
                    shape = RoundedCornerShape(14.dp),
                    color = Color.Black.copy(alpha = 0.35f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp)
                        .testTag("desktop_customize_chip")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Default.Tune, contentDescription = null, tint = activeAccent, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Hold home screen to customize",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Bottom Taskbar (navigation keys minimized via immersive sticky mode)
        Taskbar(
            onToggleStartMenu = {
                isAppsTrayOpen = false
                isQuickPanelOpen = false
                isStartMenuOpen = !isStartMenuOpen
            },
            onOpenBrowser = {
                try {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com")))
                } catch (_: Exception) {}
            },
            onOpenChat = {
                try {
                    val intent = Intent(Intent.ACTION_MAIN).apply { addCategory(Intent.CATEGORY_APP_MESSAGING) }
                    context.startActivity(intent)
                } catch (_: Exception) {
                    Toast.makeText(context, "Opening browser chat", Toast.LENGTH_SHORT).show()
                }
            },
            onOpenCall = {
                try {
                    context.startActivity(Intent(Intent.ACTION_DIAL))
                } catch (_: Exception) {}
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
            taskbarColor = activeTheme.taskbarColor,
            accentColor = activeAccent,
            transparent = customization.taskbarTransparent,
            modifier = Modifier.align(Alignment.BottomCenter)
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
                    accentColor = activeAccent,
                    onAppClick = { app ->
                        isStartMenuOpen = false
                        launchApp(app)
                    },
                    onBuiltInClick = { id ->
                        isStartMenuOpen = false
                        activeBuiltInApp = id
                    },
                    onOpenSettings = {
                        isStartMenuOpen = false
                        activeDialog = "settings"
                    },
                    onDismiss = { isStartMenuOpen = false },
                    modifier = Modifier
                        .align(Alignment.BottomStart)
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
                        .padding(end = 12.dp, bottom = 60.dp)
                )
            }
        }

        // Long-Press Home Screen Customization Menu
        if (isCustomizationOpen) {
            HomeCustomizationSheet(
                customization = customization,
                onUpdate = { updateCustomization(it) },
                onOpenMenu = { menuId ->
                    when (menuId) {
                        "quick_panel" -> isQuickPanelOpen = true
                        "apps_tray" -> isAppsTrayOpen = true
                        "start_menu" -> isStartMenuOpen = true
                        "this_pc" -> activeBuiltInApp = "files"
                        else -> activeDialog = menuId
                    }
                },
                onLaunchBuiltIn = { id -> activeBuiltInApp = id },
                onDismiss = { isCustomizationOpen = false }
            )
        }

        // Dialogs
        when (activeDialog) {
            "this_pc" -> ThisPcDialog(onDismiss = { activeDialog = null })
            "locked" -> LockedAppsDialog(onDismiss = { activeDialog = null })
            "theme" -> ThemeDialog(
                onThemeSelected = { updateCustomization(customization.copy(themeId = it)) },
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
                text = { Text("Logged in as: PC Launcher Administrator") },
                confirmButton = { TextButton(onClick = { activeDialog = null }) { Text("OK") } }
            )
        }
    }
}
