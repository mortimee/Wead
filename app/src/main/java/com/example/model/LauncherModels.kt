package com.example.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Grid3x3
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Piano
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

data class PremiumTheme(
    val id: String,
    val name: String,
    val badge: String,
    val backgroundColors: List<Color>,
    val lineColorA: Color,
    val lineColorB: Color,
    val accentColor: Color,
    val widgetColor: Color,
    val taskbarColor: Color,
    val labelColor: Color
)

object LauncherThemes {
    val all: List<PremiumTheme> = listOf(
        PremiumTheme(
            id = "default",
            name = "Crimson Carbon",
            badge = "Default",
            backgroundColors = listOf(Color(0xFF5D0008), Color(0xFF0E0F14), Color(0xFF042254)),
            lineColorA = Color(0xFFFF1E38),
            lineColorB = Color(0xFF2176FF),
            accentColor = Color(0xFF0078D7),
            widgetColor = Color(0xFF1E4620),
            taskbarColor = Color(0xFF15381A),
            labelColor = Color(0xFFFF3B3B)
        ),
        PremiumTheme(
            id = "obsidian_gold",
            name = "Obsidian Gold",
            badge = "Premium",
            backgroundColors = listOf(Color(0xFF0A0A0D), Color(0xFF171410), Color(0xFF2E2208)),
            lineColorA = Color(0xFFFFD54F),
            lineColorB = Color(0xFFFFA000),
            accentColor = Color(0xFFFFC107),
            widgetColor = Color(0xFF241D0C),
            taskbarColor = Color(0xFF12100B),
            labelColor = Color(0xFFFFDF73)
        ),
        PremiumTheme(
            id = "cyberpunk",
            name = "Cyberpunk Neon",
            badge = "Premium",
            backgroundColors = listOf(Color(0xFF120028), Color(0xFF21004B), Color(0xFF00243D)),
            lineColorA = Color(0xFFFF2BD6),
            lineColorB = Color(0xFF00F0FF),
            accentColor = Color(0xFF00F0FF),
            widgetColor = Color(0xFF270B45),
            taskbarColor = Color(0xFF120624),
            labelColor = Color(0xFF00F0FF)
        ),
        PremiumTheme(
            id = "aurora_glass",
            name = "Aurora Glass",
            badge = "Premium",
            backgroundColors = listOf(Color(0xFF041C24), Color(0xFF0B2F3A), Color(0xFF19123B)),
            lineColorA = Color(0xFF00E5A0),
            lineColorB = Color(0xFF7C4DFF),
            accentColor = Color(0xFF00E5A0),
            widgetColor = Color(0xFF0F2F36),
            taskbarColor = Color(0xFF091B20),
            labelColor = Color(0xFF8CFFDA)
        ),
        PremiumTheme(
            id = "sapphire_pro",
            name = "Sapphire Pro",
            badge = "Premium",
            backgroundColors = listOf(Color(0xFF040D21), Color(0xFF0B1F4D), Color(0xFF06132E)),
            lineColorA = Color(0xFF448AFF),
            lineColorB = Color(0xFF00E5FF),
            accentColor = Color(0xFF2979FF),
            widgetColor = Color(0xFF102A5C),
            taskbarColor = Color(0xFF08142C),
            labelColor = Color(0xFF82B1FF)
        ),
        PremiumTheme(
            id = "emerald_matrix",
            name = "Emerald Matrix",
            badge = "Premium",
            backgroundColors = listOf(Color(0xFF021107), Color(0xFF082D14), Color(0xFF041A0C)),
            lineColorA = Color(0xFF00E676),
            lineColorB = Color(0xFF1DE9B6),
            accentColor = Color(0xFF00E676),
            widgetColor = Color(0xFF0C381B),
            taskbarColor = Color(0xFF061C0E),
            labelColor = Color(0xFF69F0AE)
        ),
        PremiumTheme(
            id = "sunset_titanium",
            name = "Sunset Titanium",
            badge = "Premium",
            backgroundColors = listOf(Color(0xFF230A18), Color(0xFF4A1812), Color(0xFF14131A)),
            lineColorA = Color(0xFFFF6D00),
            lineColorB = Color(0xFFFF4081),
            accentColor = Color(0xFFFF7043),
            widgetColor = Color(0xFF331819),
            taskbarColor = Color(0xFF1B1014),
            labelColor = Color(0xFFFFAB91)
        ),
        PremiumTheme(
            id = "dark",
            name = "Stealth Dark",
            badge = "Classic",
            backgroundColors = listOf(Color(0xFF0B0B0E), Color(0xFF16161C), Color(0xFF1F1F27)),
            lineColorA = Color(0xFF5C6BC0),
            lineColorB = Color(0xFF42A5F5),
            accentColor = Color(0xFF64B5F6),
            widgetColor = Color(0xFF1D1F28),
            taskbarColor = Color(0xFF121218),
            labelColor = Color(0xFFFFFFFF)
        )
    )

    fun findById(id: String): PremiumTheme = all.firstOrNull { it.id == id } ?: all.first()
}

data class ColorOption(
    val id: String,
    val name: String,
    val color: Color
)

object LauncherColors {
    val labelColors = listOf(
        ColorOption("theme", "Theme", Color.Unspecified),
        ColorOption("red", "Crimson", Color(0xFFFF3B3B)),
        ColorOption("white", "Pure White", Color(0xFFFFFFFF)),
        ColorOption("gold", "Gold", Color(0xFFFFD54F)),
        ColorOption("cyan", "Neon Cyan", Color(0xFF00E5FF)),
        ColorOption("emerald", "Emerald", Color(0xFF00E676)),
        ColorOption("pink", "Rose", Color(0xFFFF66B2))
    )

    val accentColors = listOf(
        ColorOption("theme", "Theme", Color.Unspecified),
        ColorOption("blue", "Windows Blue", Color(0xFF0078D7)),
        ColorOption("gold", "Gold", Color(0xFFFFC107)),
        ColorOption("cyan", "Cyan", Color(0xFF00E5FF)),
        ColorOption("emerald", "Green", Color(0xFF00E676)),
        ColorOption("purple", "Violet", Color(0xFF7C4DFF)),
        ColorOption("orange", "Sunset", Color(0xFFFF6D00))
    )

    fun resolveLabelColor(id: String, theme: PremiumTheme): Color =
        labelColors.firstOrNull { it.id == id && it.id != "theme" }?.color ?: theme.labelColor

    fun resolveAccentColor(id: String, theme: PremiumTheme): Color =
        accentColors.firstOrNull { it.id == id && it.id != "theme" }?.color ?: theme.accentColor
}

data class BuiltInApp(
    val id: String,
    val name: String,
    val category: String,
    val icon: ImageVector,
    val tint: Color
)

object BuiltInApps {
    val all: List<BuiltInApp> = listOf(
        BuiltInApp("files", "Files", "Media", Icons.Default.FolderOpen, Color(0xFF4FC3F7)),
        BuiltInApp("piano", "Piano", "Music", Icons.Default.Piano, Color(0xFFFFD54F)),
        BuiltInApp("drums", "Drum Set", "Music", Icons.Default.MusicNote, Color(0xFFFF6D00)),
        BuiltInApp("tictactoe", "Tic-Tac-Toe", "Game", Icons.Default.Grid3x3, Color(0xFF00E5FF)),
        BuiltInApp("memory", "Memory", "Game", Icons.Default.Casino, Color(0xFFCE93D8)),
        BuiltInApp("snake", "Snake", "Game", Icons.Default.SportsEsports, Color(0xFF00E676))
    )
}

data class DesktopCustomization(
    val themeId: String = "default",
    val labelColorId: String = "theme",
    val accentColorId: String = "theme",
    val iconSizeDp: Int = 48,
    val gridColumns: Int = 2,
    val showSearchWidget: Boolean = true,
    val showClockWidget: Boolean = true,
    val showMediaWidget: Boolean = true,
    val showWallpaperLines: Boolean = true,
    val taskbarTransparent: Boolean = false
)
