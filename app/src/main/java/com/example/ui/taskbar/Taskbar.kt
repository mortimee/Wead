package com.example.ui.taskbar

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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun Taskbar(
    onToggleStartMenu: () -> Unit,
    onOpenBrowser: () -> Unit,
    onOpenChat: () -> Unit,
    onOpenCall: () -> Unit,
    onToggleAppsTray: () -> Unit,
    onOpenQuickPanel: () -> Unit,
    isAppsTrayOpen: Boolean = false,
    taskbarColor: Color = Color(0xFF1E1E24),
    accentColor: Color = Color(0xFF0078D7),
    transparent: Boolean = false,
    modifier: Modifier = Modifier
) {
    var timeStr by remember { mutableStateOf("") }
    var dateStr by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        while (true) {
            val now = Calendar.getInstance().time
            timeStr = SimpleDateFormat("h:mm a", Locale.getDefault()).format(now).lowercase()
            dateStr = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(now)
            delay(1000)
        }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp),
        color = taskbarColor.copy(alpha = if (transparent) 0.58f else 0.94f),
        shadowElevation = if (transparent) 0.dp else 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left Taskbar Icons (Start, Edge, Chat, Phone)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                IconButton(
                    onClick = onToggleStartMenu,
                    modifier = Modifier.testTag("taskbar_start_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .background(Color(0xFF0078D7), RoundedCornerShape(4.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Apps,
                            contentDescription = "Start Menu",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onOpenBrowser,
                    modifier = Modifier.testTag("taskbar_browser_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Language,
                        contentDescription = "Browser",
                        tint = Color(0xFF00B0FF),
                        modifier = Modifier.size(24.dp)
                    )
                }

                IconButton(
                    onClick = onOpenChat,
                    modifier = Modifier.testTag("taskbar_chat_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Chat,
                        contentDescription = "Chat",
                        tint = Color(0xFF00E676),
                        modifier = Modifier.size(24.dp)
                    )
                }

                IconButton(
                    onClick = onOpenCall,
                    modifier = Modifier.testTag("taskbar_call_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .background(Color(0xFF00BCD4), RoundedCornerShape(15.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Phone,
                            contentDescription = "Phone",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Right Taskbar Icons (Apps Tray Up Arrow, Clock & Date, Quick Panel Button)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                IconButton(
                    onClick = onToggleAppsTray,
                    modifier = Modifier.testTag("taskbar_apps_tray_button")
                ) {
                    Icon(
                        imageVector = if (isAppsTrayOpen) Icons.Default.KeyboardArrowDown else Icons.Default.KeyboardArrowUp,
                        contentDescription = if (isAppsTrayOpen) "Close phone apps tray" else "Open phone apps tray",
                        tint = if (isAppsTrayOpen) Color(0xFF00B0FF) else Color.White.copy(alpha = 0.9f),
                        modifier = Modifier.size(22.dp)
                    )
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .clickable { onOpenQuickPanel() }
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = timeStr.ifEmpty { "10:17 pm" },
                        color = Color.White,
                        fontSize = 11.sp
                    )
                    Text(
                        text = dateStr.ifEmpty { "25/12/2026" },
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 10.sp
                    )
                }

                IconButton(
                    onClick = onOpenQuickPanel,
                    modifier = Modifier.testTag("taskbar_quick_panel_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.ModeComment,
                        contentDescription = "Quick Panel",
                        tint = Color(0xFF00E676),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
