package com.clearly.cleaner

import android.app.ActivityManager
import android.app.AppOpsManager
import android.app.usage.StorageStatsManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import android.os.Process
import android.os.StatFs
import android.os.storage.StorageManager
import android.provider.Settings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object SystemInfo {
    fun storage(): StorageInfo {
        val stat = StatFs(Environment.getExternalStorageDirectory().path)
        return StorageInfo(stat.totalBytes, stat.availableBytes)
    }

    fun ram(context: Context): RamInfo {
        val am = context.getSystemService(ActivityManager::class.java)
        val info = ActivityManager.MemoryInfo()
        am.getMemoryInfo(info)
        return RamInfo(info.totalMem, info.availMem)
    }
}

object AppCacheReader {
    fun hasUsageAccess(context: Context): Boolean {
        val ops = context.getSystemService(AppOpsManager::class.java)
        val mode = ops.unsafeCheckOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            Process.myUid(),
            context.packageName,
        )
        return mode == AppOpsManager.MODE_ALLOWED
    }

    suspend fun load(context: Context): List<AppCacheInfo> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val ssm = context.getSystemService(StorageStatsManager::class.java)
        val user = Process.myUserHandle()
        pm.getInstalledApplications(0)
            .filter { it.packageName != context.packageName }
            .mapNotNull { info ->
                try {
                    val stats = ssm.queryStatsForPackage(StorageManager.UUID_DEFAULT, info.packageName, user)
                    AppCacheInfo(
                        packageName = info.packageName,
                        label = pm.getApplicationLabel(info).toString(),
                        cacheBytes = stats.cacheBytes,
                        totalBytes = stats.appBytes + stats.dataBytes,
                    )
                } catch (e: Exception) {
                    null
                }
            }
            .filter { it.cacheBytes > 0 }
            .sortedByDescending { it.cacheBytes }
    }
}

object SystemSettings {
    fun openFilesAccess(context: Context) {
        try {
            context.startActivity(
                Intent(
                    Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                    Uri.parse("package:${context.packageName}"),
                ),
            )
        } catch (e: Exception) {
            runCatching {
                context.startActivity(Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION))
            }
        }
    }

    fun openUsageAccess(context: Context) {
        runCatching { context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)) }
    }

    fun openAppDetails(context: Context, packageName: String) {
        runCatching {
            context.startActivity(
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")),
            )
        }
    }
}
