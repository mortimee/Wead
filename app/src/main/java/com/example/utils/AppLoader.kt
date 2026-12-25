package com.example.utils

import android.content.Context
import android.content.Intent
import androidx.core.graphics.drawable.toBitmap
import com.example.model.AppInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object AppLoader {
    suspend fun getInstalledApps(context: Context): List<AppInfo> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveInfos = pm.queryIntentActivities(intent, 0)
        
        val apps = mutableMapOf<String, AppInfo>()
        for (resolveInfo in resolveInfos) {
            val pkgName = resolveInfo.activityInfo.packageName
            if (!apps.containsKey(pkgName)) {
                try {
                    val appName = resolveInfo.loadLabel(pm).toString()
                    val drawable = resolveInfo.loadIcon(pm)
                    val bitmap = try {
                        drawable.toBitmap(96, 96)
                    } catch (e: Exception) {
                        null
                    }
                    val isSystem = (resolveInfo.activityInfo.applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_SYSTEM) != 0
                    apps[pkgName] = AppInfo(
                        packageName = pkgName,
                        appName = appName,
                        bitmapIcon = bitmap,
                        isSystemApp = isSystem
                    )
                } catch (e: Exception) {
                    // Ignore failing apps
                }
            }
        }
        apps.values.sortedBy { it.appName.lowercase() }
    }
}
