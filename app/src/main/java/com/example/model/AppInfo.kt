package com.example.model

import android.graphics.Bitmap

data class AppInfo(
    val packageName: String,
    val appName: String,
    val bitmapIcon: Bitmap?,
    val isSystemApp: Boolean = false
)
