package com.example.ui.dialogs

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun LockedAppsDialog(onDismiss: () -> Unit) {
    var pin by remember { mutableStateOf("") }
    var unlocked by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Lock, contentDescription = null, tint = Color(0xFFD32F2F))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Locked Apps Vault", fontSize = 16.sp)
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                if (!unlocked) {
                    Text("Enter PIN (Default: 1234) to access secure apps:", fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = pin,
                        onValueChange = { pin = it },
                        label = { Text("PIN") },
                        singleLine = true
                    )
                } else {
                    Text("Vault Unlocked! Protected apps: Banking, Vault, Private Notes.", fontSize = 14.sp, color = Color(0xFF2E7D32))
                }
            }
        },
        confirmButton = {
            if (!unlocked) {
                Button(onClick = {
                    if (pin == "1234") {
                        unlocked = true
                    }
                }) {
                    Text("Unlock")
                }
            } else {
                Button(onClick = onDismiss) {
                    Text("Done")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}
