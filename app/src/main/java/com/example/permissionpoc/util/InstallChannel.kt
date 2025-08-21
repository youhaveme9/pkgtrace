package com.example.permissionpoc.util

import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build

enum class InstallChannel {
    PLAY_STORE,
    OEM_STORE,
    ADB,
    MANUAL_APK,
    PREINSTALLED,
    PREINSTALLED_UPDATED,
    UNKNOWN
}

private val OEM_STORES = setOf(
    "com.sec.android.app.samsungapps",
    "com.huawei.appmarket",
    "com.xiaomi.mipicks",
    "com.oppo.market",
    "com.bbk.appstore",
    "com.oneplus.oplusstore",
    "com.realme.store",
    "com.lge.smartworld",
    "com.sonymobile.playanywhere"
)

private val PKG_INSTALLERS = setOf(
    "com.android.packageinstaller",
    "com.google.android.packageinstaller",
    "com.samsung.android.packageinstaller",
    "com.miui.packageinstaller"
)

fun detectInstallChannel(pm: PackageManager, packageInfo: PackageInfo): InstallChannel {
    val appInfo = packageInfo.applicationInfo
    val isSystem = appInfo != null && (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
    val isUpdatedSystem = appInfo != null && (appInfo.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        val result = runCatching {
            val src = pm.getInstallSourceInfo(packageInfo.packageName)
            val installing = src.installingPackageName
            val initiating = src.initiatingPackageName

            when {
                initiating == "com.android.shell" -> InstallChannel.ADB
                installing == "com.android.vending" -> if (isSystem && isUpdatedSystem) InstallChannel.PREINSTALLED_UPDATED else InstallChannel.PLAY_STORE
                installing in OEM_STORES -> if (isSystem && isUpdatedSystem) InstallChannel.PREINSTALLED_UPDATED else InstallChannel.OEM_STORE
                installing in PKG_INSTALLERS -> InstallChannel.MANUAL_APK
                isSystem && isUpdatedSystem -> InstallChannel.PREINSTALLED_UPDATED
                isSystem && !isUpdatedSystem -> InstallChannel.PREINSTALLED
                else -> InstallChannel.UNKNOWN
            }
        }.getOrNull()
        if (result != null) return result
    }

    // Legacy fallback
    val installer = pm.getInstallerPackageName(packageInfo.packageName)
    return when {
        installer == "com.android.vending" -> if (isSystem && isUpdatedSystem) InstallChannel.PREINSTALLED_UPDATED else InstallChannel.PLAY_STORE
        installer in OEM_STORES -> if (isSystem && isUpdatedSystem) InstallChannel.PREINSTALLED_UPDATED else InstallChannel.OEM_STORE
        installer in PKG_INSTALLERS -> InstallChannel.MANUAL_APK
        installer == null && isSystem && isUpdatedSystem -> InstallChannel.PREINSTALLED_UPDATED
        installer == null && isSystem && !isUpdatedSystem -> InstallChannel.PREINSTALLED
        installer == null -> InstallChannel.UNKNOWN // could be adb or manual on older versions
        else -> InstallChannel.UNKNOWN
    }
}


