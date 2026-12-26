package com.example.ui.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BuiltInApps
import com.example.model.DesktopCustomization
import com.example.model.LauncherColors
import com.example.model.LauncherThemes

private data class MenuActionItem(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val tint: Color
)

@Composable
fun HomeCustomizationSheet(
    customization: DesktopCustomization,
    onUpdate: (DesktopCustomization) -> Unit,
    onOpenMenu: (String) -> Unit,
    onLaunchBuiltIn: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val activeTheme = LauncherThemes.findById(customization.themeId)
    val accent = LauncherColors.resolveAccentColor(customization.accentColorId, activeTheme)
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Themes", "Widgets", "Colors", "Menus")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.55f))
            .clickable { onDismiss() }
            .testTag("home_customization_overlay"),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            color = Color(0xFF16161E).copy(alpha = 0.98f),
            shadowElevation = 24.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .heightIn(max = 560.dp)
                .clickable(enabled = false) {}
                .testTag("home_customization_sheet")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Tune, contentDescription = null, tint = accent)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Home Screen Customization",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "Themes, widgets, colors & direct launcher menus",
                                color = Color.White.copy(alpha = 0.65f),
                                fontSize = 11.sp
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("customization_close_button")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Tabs
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    tabs.forEachIndexed { index, label ->
                        val selected = selectedTab == index
                        Surface(
                            onClick = { selectedTab = index },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) accent else Color(0xFF252530),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("customization_tab_${label.lowercase()}")
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    color = if (selected) Color.White else Color.LightGray,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Content
                when (selectedTab) {
                    0 -> PremiumThemesTab(
                        selectedThemeId = customization.themeId,
                        accent = accent,
                        onSelectTheme = { themeId ->
                            onUpdate(customization.copy(themeId = themeId))
                        }
                    )
                    1 -> WidgetsCustomizeTab(
                        customization = customization,
                        accent = accent,
                        onUpdate = onUpdate
                    )
                    2 -> ColorsAndLayoutTab(
                        customization = customization,
                        accent = accent,
                        onUpdate = onUpdate
                    )
                    3 -> AllMenusTab(
                        accent = accent,
                        onOpenMenu = { id ->
                            onDismiss()
                            onOpenMenu(id)
                        },
                        onLaunchBuiltIn = { id ->
                            onDismiss()
                            onLaunchBuiltIn(id)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun PremiumThemesTab(
    selectedThemeId: String,
    accent: Color,
    onSelectTheme: (String) -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth().height(340.dp)
    ) {
        items(LauncherThemes.all, key = { it.id }) { theme ->
            val isSelected = theme.id == selectedThemeId
            Box(
                modifier = Modifier
                    .height(104.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.linearGradient(theme.backgroundColors))
                    .border(
                        width = if (isSelected) 2.5.dp else 1.dp,
                        color = if (isSelected) accent else Color.White.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(16.dp)
                    )
                    .clickable { onSelectTheme(theme.id) }
                    .padding(12.dp)
                    .testTag("theme_card_${theme.id}")
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (theme.badge == "Premium") Color(0xFFFFC107) else Color.White.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = theme.badge,
                                color = if (theme.badge == "Premium") Color.Black else Color.White,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        if (isSelected) {
                            Icon(Icons.Default.CheckCircle, contentDescription = "Selected", tint = accent, modifier = Modifier.size(18.dp))
                        }
                    }

                    Column {
                        Text(
                            text = theme.name,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(theme.lineColorA))
                            Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(theme.lineColorB))
                            Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(theme.accentColor))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WidgetsCustomizeTab(
    customization: DesktopCustomization,
    accent: Color,
    onUpdate: (DesktopCustomization) -> Unit
) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth().height(340.dp)
    ) {
        item {
            ToggleSettingRow(
                title = "Google Search Bar",
                subtitle = "Show search & voice widget on desktop",
                icon = Icons.Default.Search,
                checked = customization.showSearchWidget,
                accent = accent,
                onCheckedChange = { onUpdate(customization.copy(showSearchWidget = it)) }
            )
        }
        item {
            ToggleSettingRow(
                title = "Clock, Battery & RAM Widget",
                subtitle = "Live time, charging status, and memory stats",
                icon = Icons.Default.AccessTime,
                checked = customization.showClockWidget,
                accent = accent,
                onCheckedChange = { onUpdate(customization.copy(showClockWidget = it)) }
            )
        }
        item {
            ToggleSettingRow(
                title = "Media Player Widget",
                subtitle = "Playback controls card on the right panel",
                icon = Icons.Default.Audiotrack,
                checked = customization.showMediaWidget,
                accent = accent,
                onCheckedChange = { onUpdate(customization.copy(showMediaWidget = it)) }
            )
        }
        item {
            ToggleSettingRow(
                title = "Dynamic Wallpaper Lines",
                subtitle = "Glowing diagonal accent streaks over theme",
                icon = Icons.Default.Wallpaper,
                checked = customization.showWallpaperLines,
                accent = accent,
                onCheckedChange = { onUpdate(customization.copy(showWallpaperLines = it)) }
            )
        }
        item {
            ToggleSettingRow(
                title = "Transparent Taskbar",
                subtitle = "Blend bottom taskbar softly with wallpaper",
                icon = Icons.Default.BlurOn,
                checked = customization.taskbarTransparent,
                accent = accent,
                onCheckedChange = { onUpdate(customization.copy(taskbarTransparent = it)) }
            )
        }
    }
}

@Composable
private fun ToggleSettingRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    checked: Boolean,
    accent: Color,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFF23232D),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text(subtitle, color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp)
                }
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(checkedTrackColor = accent)
            )
        }
    }
}

@Composable
private fun ColorsAndLayoutTab(
    customization: DesktopCustomization,
    accent: Color,
    onUpdate: (DesktopCustomization) -> Unit
) {
    val activeTheme = LauncherThemes.findById(customization.themeId)

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxWidth().height(340.dp)
    ) {
        item {
            Text("Icon Label Color", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LauncherColors.labelColors.forEach { opt ->
                    val swatch = if (opt.id == "theme") activeTheme.labelColor else opt.color
                    val selected = customization.labelColorId == opt.id
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(swatch)
                            .border(if (selected) 3.dp else 1.dp, if (selected) Color.White else Color.DarkGray, CircleShape)
                            .clickable { onUpdate(customization.copy(labelColorId = opt.id)) }
                    )
                }
            }
        }

        item {
            Text("Accent Color", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LauncherColors.accentColors.forEach { opt ->
                    val swatch = if (opt.id == "theme") activeTheme.accentColor else opt.color
                    val selected = customization.accentColorId == opt.id
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(swatch)
                            .border(if (selected) 3.dp else 1.dp, if (selected) Color.White else Color.DarkGray, CircleShape)
                            .clickable { onUpdate(customization.copy(accentColorId = opt.id)) }
                    )
                }
            }
        }

        item {
            Text("Desktop Icon Size (${customization.iconSizeDp} dp)", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Slider(
                value = customization.iconSizeDp.toFloat(),
                onValueChange = { onUpdate(customization.copy(iconSizeDp = it.toInt())) },
                valueRange = 40f..64f,
                colors = SliderDefaults.colors(thumbColor = accent, activeTrackColor = accent)
            )
        }

        item {
            Text("Desktop Icon Columns", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf(2, 3).forEach { cols ->
                    FilterChip(
                        selected = customization.gridColumns == cols,
                        onClick = { onUpdate(customization.copy(gridColumns = cols)) },
                        label = { Text("$cols Columns") }
                    )
                }
            }
        }
    }
}

@Composable
private fun AllMenusTab(
    accent: Color,
    onOpenMenu: (String) -> Unit,
    onLaunchBuiltIn: (String) -> Unit
) {
    val menus = listOf(
        MenuActionItem("quick_panel", "Quick Panel", Icons.Default.Tune, Color(0xFF00E676)),
        MenuActionItem("apps_tray", "All Phone Apps", Icons.Default.Apps, Color(0xFF00B0FF)),
        MenuActionItem("start_menu", "Start Menu", Icons.Default.Window, accent),
        MenuActionItem("running_tasks", "Task Manager", Icons.Default.Memory, Color(0xFFFFD54F)),
        MenuActionItem("this_pc", "This PC Files", Icons.Default.Computer, Color(0xFF4FC3F7)),
        MenuActionItem("locked", "Locked Apps", Icons.Default.Lock, Color(0xFFFFC107)),
        MenuActionItem("recycle", "Recycle Bin", Icons.Default.Delete, Color(0xFFEF5350)),
        MenuActionItem("settings", "Security & Settings", Icons.Default.Settings, Color(0xFFCE93D8)),
        MenuActionItem("user", "User Profile", Icons.Default.Person, Color(0xFF81C784))
    )

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth().height(340.dp)
    ) {
        item {
            Text("Built-In Apps & Games", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BuiltInApps.all.forEach { builtIn ->
                    Surface(
                        onClick = { onLaunchBuiltIn(builtIn.id) },
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFF23232D),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 2.dp)
                        ) {
                            Icon(builtIn.icon, contentDescription = builtIn.name, tint = builtIn.tint, modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = builtIn.name,
                                color = Color.White,
                                fontSize = 9.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        item {
            Text("Launcher Menus", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(6.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                menus.chunked(3).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEach { item ->
                            Surface(
                                onClick = { onOpenMenu(item.id) },
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFF23232D),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("menu_launch_${item.id}")
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp)
                                ) {
                                    Icon(item.icon, contentDescription = item.label, tint = item.tint, modifier = Modifier.size(24.dp))
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = item.label,
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
