package com.example.permissionpoc.model

import com.example.permissionpoc.util.RiskLevel

data class AppInfo(
    val appName: String,
    val packageName: String,
    val versionName: String,
    val declaredPermissions: List<String>,
    val installerPackageName: String?,
    val installerDisplayName: String,
    val isUpdatedSystemApp: Boolean,
    val installTime: Long,
    val updateTime: Long,
    val appFlags: Int,
    val installLocation: String,
    val installChannel: com.example.permissionpoc.util.InstallChannel? = null
)

data class PermissionInfo(
    val permissionName: String,
    val displayName: String,
    val apps: List<AppInfo>,
    val category: String,
    val riskLevel: RiskLevel
)

enum class Screen {
    PERMISSIONS_LIST,
    APPS_BY_PERMISSION,
    INSTALL_SOURCES,
    VULNERABILITY_SCAN
}


