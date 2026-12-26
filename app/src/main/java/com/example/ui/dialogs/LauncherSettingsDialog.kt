package com.example.ui.dialogs

import android.app.role.RoleManager
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import com.example.utils.BiometricHelper

@Composable
fun LauncherSettingsDialog(onDismiss: () -> Unit, onOpenRunningTasks: () -> Unit) {
    val context = LocalContext.current
    val activity = context as? FragmentActivity
    val canDrawOverlays = Settings.canDrawOverlays(context)
    val canWriteSettings = Settings.System.canWrite(context)
    var securityStatus by remember { mutableStateOf("Not Verified") }

    fun checkIsDefaultHome(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = context.getSystemService(RoleManager::class.java)
            roleManager?.isRoleHeld(RoleManager.ROLE_HOME) == true
        } else {
            val homeIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
            val resolved = context.packageManager.resolveActivity(homeIntent, 0)
            resolved?.activityInfo?.packageName == context.packageName
        }
    }

    var isDefaultLauncher by remember { mutableStateOf(checkIsDefaultHome()) }

    val roleHomeLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        isDefaultLauncher = checkIsDefaultHome()
        if (isDefaultLauncher) {
            Toast.makeText(context, "PC Launcher is now your Default Launcher!", Toast.LENGTH_SHORT).show()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Settings, contentDescription = null, tint = Color(0xFF0078D7))
                Spacer(modifier = Modifier.width(8.dp))
                Text("PC Launcher Settings", fontSize = 16.sp)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Default Home Launcher Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF2D2D33))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Home, contentDescription = null, tint = Color(0xFF00B0FF))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Default Home Launcher",
                                fontSize = 13.sp,
                                color = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (isDefaultLauncher) "Status: Default Launcher Active ✓" else "Status: Not set as default",
                            fontSize = 11.sp,
                            color = if (isDefaultLauncher) Color(0xFF00E676) else Color(0xFFFFD54F)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                                    val roleManager = context.getSystemService(RoleManager::class.java)
                                    if (roleManager != null && !roleManager.isRoleHeld(RoleManager.ROLE_HOME)) {
                                        val intent = roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME)
                                        roleHomeLauncher.launch(intent)
                                    } else {
                                        Toast.makeText(context, "Already set as Default Launcher!", Toast.LENGTH_SHORT).show()
                                    }
                                } else {
                                    try {
                                        context.startActivity(Intent(Settings.ACTION_HOME_SETTINGS))
                                    } catch (_: Exception) {
                                        try {
                                            context.startActivity(Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS))
                                        } catch (_: Exception) {
                                            context.startActivity(Intent(Settings.ACTION_SETTINGS))
                                        }
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0078D7)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("set_default_launcher_button")
                        ) {
                            Text("Set as Default Launcher")
                        }
                    }
                }

                // Modify System Settings Card (real Quick Panel controls)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF2D2D33))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Tune, contentDescription = null, tint = Color(0xFFFFD54F))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Quick Panel System Control",
                                fontSize = 13.sp,
                                color = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (canWriteSettings) {
                                "Brightness & auto-rotate control: Allowed ✓"
                            } else {
                                "Grant Modify System Settings for real brightness & rotation control"
                            },
                            fontSize = 11.sp,
                            color = if (canWriteSettings) Color(0xFF00E676) else Color(0xFFFFD54F)
                        )
                        if (!canWriteSettings) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = {
                                    try {
                                        val intent = Intent(
                                            Settings.ACTION_MANAGE_WRITE_SETTINGS,
                                            Uri.parse("package:${context.packageName}")
                                        )
                                        context.startActivity(intent)
                                    } catch (_: Exception) {
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFA000)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Grant System Control", color = Color.Black)
                            }
                        }
                    }
                }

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
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.Memory, contentDescription = null, tint = Color(0xFF00E676))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Running Tasks", fontSize = 13.sp, color = Color.White)
                        }
                        Button(
                            onClick = onOpenRunningTasks,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0078D7))
                        ) {
                            Text("View", fontSize = 12.sp)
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
                                text = "Lock Screen & Biometrics",
                                fontSize = 13.sp,
                                color = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Status: $securityStatus",
                            fontSize = 11.sp,
                            color = Color(0xFF00E676)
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
                                            onSuccess = { securityStatus = "Verified ✓" },
                                            onError = { err -> Toast.makeText(context, err, Toast.LENGTH_SHORT).show() }
                                        )
                                    } else {
                                        Toast.makeText(context, "Biometric prompt unavailable here", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E676)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Verify", color = Color.Black, fontSize = 12.sp)
                            }

                            OutlinedButton(
                                onClick = {
                                    try {
                                        context.startActivity(Intent(Settings.ACTION_SECURITY_SETTINGS))
                                    } catch (_: Exception) {}
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Security", color = Color.White, fontSize = 12.sp)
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
                            text = "Appear on Top (Overlay)",
                            fontSize = 13.sp,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (canDrawOverlays) "Status: Allowed ✓" else "Status: Not Allowed",
                            fontSize = 11.sp,
                            color = if (canDrawOverlays) Color(0xFF00E676) else Color(0xFFFFD54F)
                        )
                        if (!canDrawOverlays) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = {
                                    val intent = Intent(
                                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                        Uri.parse("package:${context.packageName}")
                                    )
                                    context.startActivity(intent)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0078D7)),
                                modifier = Modifier.fillMaxWidth()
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
