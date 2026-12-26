package com.example.utils

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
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
        val resolveInfos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0L))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(intent, 0)
        }

        val myPkg = context.packageName
        val apps = mutableMapOf<String, AppInfo>()
        for (resolveInfo in resolveInfos) {
            val pkgName = resolveInfo.activityInfo.packageName
            if (pkgName == myPkg || apps.containsKey(pkgName)) continue
            try {
                val appName = resolveInfo.loadLabel(pm).toString()
                val drawable = resolveInfo.loadIcon(pm)
                val bitmap = try {
                    drawable.toBitmap(96, 96)
                } catch (_: Exception) {
                    null
                }
                val isSystem = (resolveInfo.activityInfo.applicationInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                apps[pkgName] = AppInfo(
                    packageName = pkgName,
                    appName = appName,
                    bitmapIcon = bitmap,
                    isSystemApp = isSystem
                )
            } catch (_: Exception) {
                // Ignore failing apps
            }
        }
        apps.values.sortedBy { it.appName.lowercase() }
    }
}
