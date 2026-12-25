package com.example

import android.app.KeyguardManager
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.ui.desktop.DesktopScreen
import com.example.ui.security.PasswordLockScreen
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Appear on lock screen and control screen activities
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
            val keyguardManager = getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
            keyguardManager?.requestDismissKeyguard(this, null)
        } else {
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                        WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                        WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
                        WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD
            )
        }

        setContent {
            MyApplicationTheme {
                val prefs = getSharedPreferences("pc_launcher_prefs", Context.MODE_PRIVATE)
                var isUnlocked by remember { mutableStateOf(prefs.getBoolean("is_unlocked", false)) }

                Surface(modifier = Modifier.fillMaxSize()) {
                    if (!isUnlocked) {
                        PasswordLockScreen(
                            onUnlocked = {
                                prefs.edit().putBoolean("is_unlocked", true).apply()
                                isUnlocked = true
                            }
                        )
                    } else {
                        DesktopScreen()
                    }
                }
            }
        }
    }
}
