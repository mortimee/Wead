package com.example.ui.dialogs

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import com.example.utils.BiometricHelper

@Composable
fun LauncherSettingsDialog(onDismiss: () -> Unit, onOpenRunningTasks: () -> Unit) {
    val context = LocalContext.current
    val activity = context as? FragmentActivity
    val canDrawOverlays = Settings.canDrawOverlays(context)
    var securityStatus by remember { mutableStateOf("Not Verified") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Settings, contentDescription = null, tint = Color(0xFF0078D7))
                Spacer(modifier = Modifier.width(8.dp))
                Text("PC Launcher Settings & Security", fontSize = 16.sp)
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Configure permissions, lock screen security, and running tasks:", fontSize = 13.sp)

                // Task Manager Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF2D2D33))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Memory, contentDescription = null, tint = Color(0xFF00E676))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Running Activities & Tasks", fontSize = 13.sp, color = Color.White)
                        }
                        Button(
                            onClick = onOpenRunningTasks,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0078D7))
                        ) {
                            Text("View & Stop", fontSize = 12.sp)
                        }
                    }
                }

                // Biometric / Lock Screen Security Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF2D2D33))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Fingerprint, contentDescription = null, tint = Color(0xFF00E676))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Lock Screen Credential & Biometrics",
                                fontSize = 13.sp,
                                color = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Status: $securityStatus",
                            fontSize = 11.sp,
                            color = Color.Green
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    if (activity != null) {
                                        BiometricHelper.authenticate(
                                            activity = activity,
                                            title = "Verify Lock Screen Security",
                                            subtitle = "Use fingerprint, face, or device PIN/pattern",
                                            onSuccess = { securityStatus = "Verified & Secured ✓" },
                                            onError = { err -> Toast.makeText(context, err, Toast.LENGTH_SHORT).show() }
                                        )
                                    } else {
                                        Toast.makeText(context, "Activity context required", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E676))
                            ) {
                                Text("Test Biometric / PIN", color = Color.Black)
                            }

                            OutlinedButton(
                                onClick = {
                                    try {
                                        context.startActivity(Intent(Settings.ACTION_SECURITY_SETTINGS))
                                    } catch (e: Exception) {}
                                }
                            ) {
                                Text("System Security", color = Color.White)
                            }
                        }
                    }
                }

                // Overlay permission card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF2D2D33))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Appear on Top (Display Over Other Apps)",
                            fontSize = 13.sp,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (canDrawOverlays) "Status: Allowed ✓" else "Status: Not Allowed",
                            fontSize = 11.sp,
                            color = if (canDrawOverlays) Color.Green else Color.Yellow
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        if (!canDrawOverlays) {
                            Button(
                                onClick = {
                                    val intent = Intent(
                                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                        Uri.parse("package:${context.packageName}")
                                    )
                                    context.startActivity(intent)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0078D7))
                            ) {
                                Text("Grant Overlay Permission")
                            }
                        }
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
