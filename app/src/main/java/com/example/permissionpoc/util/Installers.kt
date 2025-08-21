package com.example.permissionpoc.util

import android.content.pm.ApplicationInfo

fun getBasicInstallerName(installerPackageName: String): String {
    return installerPackageName.substringAfterLast('.')
}

fun getPopularAppSource(installerPackageName: String?, isUpdatedSystemApp: Boolean): String {
    return when {
        isUpdatedSystemApp -> "Pre-installed, Updated via Store"
        installerPackageName == "com.android.vending" -> "Google Play Store"
        installerPackageName == null -> "Pre-installed or Sideloaded"
        else -> getBasicInstallerName(installerPackageName)
    }
}

fun getEnhancedInstallerDisplayName(
    installerPackageName: String?,
    isUpdatedSystemApp: Boolean,
    appFlags: Int,
    packageName: String = ""
): String {
    when {
        packageName.startsWith("com.miui.") -> return "Xiaomi MIUI App (Pre-installed)"
        packageName.startsWith("com.xiaomi.") -> return "Xiaomi App (Pre-installed)"
        packageName.startsWith("com.mi.") -> return "Xiaomi Mi App (Pre-installed)"
        packageName.startsWith("com.samsung.") -> return "Samsung App (Pre-installed)"
        packageName.startsWith("com.sec.") -> return "Samsung Security App (Pre-installed)"
        packageName.startsWith("com.huawei.") -> return "Huawei App (Pre-installed)"
        packageName.startsWith("com.hihonor.") -> return "Honor App (Pre-installed)"
        packageName.startsWith("com.oppo.") -> return "OPPO App (Pre-installed)"
        packageName.startsWith("com.oneplus.") -> return "OnePlus App (Pre-installed)"
        packageName.startsWith("com.coloros.") -> return "ColorOS App (Pre-installed)"
        packageName.startsWith("com.realme.") -> return "Realme App (Pre-installed)"
        packageName.startsWith("com.oplus.") -> return "OnePlus/OPPO App (Pre-installed)"
        packageName.startsWith("com.vivo.") -> return "Vivo App (Pre-installed)"
        packageName.startsWith("com.bbk.") -> return "Vivo/BBK App (Pre-installed)"
        packageName.startsWith("com.lge.") -> return "LG App (Pre-installed)"
        packageName.startsWith("com.sony.") -> return "Sony App (Pre-installed)"
        packageName.startsWith("com.motorola.") -> return "Motorola App (Pre-installed)"
        packageName.startsWith("com.htc.") -> return "HTC App (Pre-installed)"
        packageName.startsWith("com.asus.") -> return "ASUS App (Pre-installed)"
        packageName.startsWith("com.lenovo.") -> return "Lenovo App (Pre-installed)"
        packageName.startsWith("com.google.android.") -> return "Google System App (Pre-installed)"
        packageName.startsWith("com.android.") -> return "Android System App (Pre-installed)"
        packageName == "com.whatsapp" -> return "WhatsApp (${getPopularAppSource(installerPackageName, isUpdatedSystemApp)})"
        packageName == "com.facebook.katana" -> return "Facebook (${getPopularAppSource(installerPackageName, isUpdatedSystemApp)})"
        packageName == "com.instagram.android" -> return "Instagram (${getPopularAppSource(installerPackageName, isUpdatedSystemApp)})"
        packageName == "com.twitter.android" -> return "Twitter (${getPopularAppSource(installerPackageName, isUpdatedSystemApp)})"
        packageName == "com.spotify.music" -> return "Spotify (${getPopularAppSource(installerPackageName, isUpdatedSystemApp)})"
        packageName == "com.netflix.mediaclient" -> return "Netflix (${getPopularAppSource(installerPackageName, isUpdatedSystemApp)})"
    }

    if (isUpdatedSystemApp) {
        val baseInstaller = when (installerPackageName) {
            "com.android.vending" -> "Google Play Store (Updated System App)"
            null -> "Updated System App (Pre-installed)"
            else -> "Updated System App via ${getBasicInstallerName(installerPackageName)}"
        }
        return baseInstaller
    }

    return when (installerPackageName) {
        "com.android.vending" -> "Google Play Store"
        "com.amazon.venezia" -> "Amazon Appstore"
        "com.sec.android.app.samsungapps" -> "Samsung Galaxy Store"
        "com.huawei.appmarket" -> "Huawei AppGallery"
        "com.xiaomi.mipicks" -> "Xiaomi GetApps"
        "com.oppo.market" -> "OPPO App Market"
        "com.bbk.appstore" -> "Vivo App Store"
        "com.oneplus.oplusstore" -> "OnePlus Store"
        "com.realme.store" -> "Realme Store"
        "com.lge.smartworld" -> "LG SmartWorld"
        "com.sonymobile.playanywhere" -> "Sony Select"
        "com.android.packageinstaller" -> "Package Installer (ADB/Manual)"
        "com.google.android.packageinstaller" -> "Google Package Installer"
        "com.samsung.android.packageinstaller" -> "Samsung Package Installer"
        "com.miui.packageinstaller" -> "MIUI Package Installer"
        "adb" -> "ADB Install"
        null -> {
            if ((appFlags and ApplicationInfo.FLAG_SYSTEM) != 0) {
                "Pre-installed System App"
            } else {
                "Sideloaded/Unknown Source"
            }
        }
        else -> "Other: ${getBasicInstallerName(installerPackageName)}"
    }
}


