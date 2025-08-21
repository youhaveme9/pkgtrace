package com.example.permissionpoc.util

import android.content.pm.ApplicationInfo

fun getInstallLocationInfo(packageInfo: android.content.pm.PackageInfo): String {
    val appInfo = packageInfo.applicationInfo ?: return "Unknown"
    return when {
        (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0 -> "System Partition"
        (appInfo.flags and ApplicationInfo.FLAG_EXTERNAL_STORAGE) != 0 -> "External Storage"
        else -> "Internal Storage"
    }
}

fun isUpdatedSystemApp(packageInfo: android.content.pm.PackageInfo): Boolean {
    val appInfo = packageInfo.applicationInfo ?: return false
    return (appInfo.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0
}


