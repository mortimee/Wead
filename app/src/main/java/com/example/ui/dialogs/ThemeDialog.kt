package com.example.ui.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ThemeDialog(onThemeSelected: (String) -> Unit, onDismiss: () -> Unit) {
    val themes = listOf(
        "Futuristic Red/Blue (Default)" to "default",
        "Classic Windows Dark" to "dark",
        "Cyberpunk Neon" to "cyberpunk",
        "Emerald Clean" to "emerald"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Palette, contentDescription = null, tint = Color(0xFF9C27B0))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Select Desktop Theme", fontSize = 16.sp)
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                themes.forEach { (name, key) ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                onThemeSelected(key)
                                onDismiss()
                            },
                        color = Color(0xFF2D2D33)
                    ) {
                        Text(
                            text = name,
                            modifier = Modifier.padding(16.dp),
                            color = Color.White,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}
