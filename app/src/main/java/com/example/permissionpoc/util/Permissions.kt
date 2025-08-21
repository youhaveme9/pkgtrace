package com.example.permissionpoc.util

val SYSTEM_LEVEL_PERMISSIONS = setOf(
    // System settings / globals
    "android.permission.WRITE_SETTINGS",
    "android.permission.WRITE_SECURE_SETTINGS",
    "android.permission.WRITE_GLOBAL_SETTINGS",
    "android.permission.MODIFY_PHONE_STATE",
    "android.permission.WRITE_APN_SETTINGS",
    "android.permission.WRITE_DEVICE_CONFIG",
    "android.permission.WRITE_DREAM_STATE",
    "android.permission.WRITE_GSERVICES",
    "android.permission.WRITE_BLOCKED_NUMBERS",
    
    // File system / storage
    "android.permission.MANAGE_EXTERNAL_STORAGE",
    "android.permission.MOUNT_UNMOUNT_FILESYSTEMS",
    "android.permission.MOUNT_FORMAT_FILESYSTEMS",
    
    // System UI / overlay
    "android.permission.SYSTEM_ALERT_WINDOW",
    "android.permission.INTERNAL_SYSTEM_WINDOW",
    
    // Usage and task stats
    "android.permission.PACKAGE_USAGE_STATS",
    "android.permission.GET_TASKS",
    "android.permission.REAL_GET_TASKS",
    "android.permission.GET_RUNNING_TASKS",
    "android.permission.GET_RUNNING_SERVICES",
    
    // Special binds
    "android.permission.BIND_ACCESSIBILITY_SERVICE",
    "android.permission.BIND_INPUT_METHOD",
    "android.permission.BIND_VPN_SERVICE",
    "android.permission.BIND_NOTIFICATION_LISTENER_SERVICE",
    "android.permission.BIND_DEVICE_ADMIN",
    "android.permission.BIND_APPWIDGET",
    "android.permission.BIND_NFC_SERVICE",
    "android.permission.BIND_CONDITION_PROVIDER_SERVICE",
    "android.permission.BIND_DREAM_SERVICE",
    "android.permission.BIND_INCALL_SERVICE",
    "android.permission.BIND_SCREENING_SERVICE",
    "android.permission.BIND_TELECOM_CONNECTION_SERVICE",
    "android.permission.BIND_VISUAL_VOICEMAIL_SERVICE",
    "android.permission.BIND_VOICE_INTERACTION",
    "android.permission.BIND_WALLPAPER",
    "android.permission.BIND_QUICK_SETTINGS_TILE",
    
    // Package management
    "android.permission.REQUEST_INSTALL_PACKAGES",
    "android.permission.REQUEST_DELETE_PACKAGES",
    "android.permission.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS",
    
    // System info
    "android.permission.READ_LOGS",
    "android.permission.READ_PRIVILEGED_PHONE_STATE",
    "android.permission.READ_PRECISE_PHONE_STATE",
    "android.permission.READ_FRAME_BUFFER",
    "android.permission.READ_INPUT_STATE",
    
    // Network control
    "android.permission.CHANGE_NETWORK_STATE",
    "android.permission.CHANGE_WIFI_STATE",
    "android.permission.CHANGE_WIFI_MULTICAST_STATE",
    "android.permission.CHANGE_COMPONENT_ENABLED_STATE",
    "android.permission.CHANGE_CONFIGURATION",
    
    // Biometrics
    "android.permission.USE_BIOMETRIC",
    "android.permission.USE_FINGERPRINT"
)

fun getPermissionCategory(permission: String): String {
    return when {
        permission.contains("WRITE_SETTINGS") || permission.contains("WRITE_SECURE") || permission.contains("WRITE_GLOBAL") -> "System Settings"
        permission.contains("SYSTEM_ALERT_WINDOW") || permission.contains("INTERNAL_SYSTEM_WINDOW") -> "System UI"
        permission.contains("PACKAGE_USAGE_STATS") || permission.contains("GET_TASKS") || permission.contains("GET_RUNNING") -> "Usage Monitoring"
        permission.contains("BIND_ACCESSIBILITY") || permission.contains("BIND_INPUT_METHOD") || permission.contains("BIND_VPN") -> "Accessibility & Services"
        permission.contains("REQUEST_INSTALL") || permission.contains("REQUEST_DELETE") -> "Package Management"
        permission.contains("MANAGE_EXTERNAL") || permission.contains("MANAGE_") -> "System Management"
        permission.contains("CHANGE_NETWORK") || permission.contains("CHANGE_WIFI") -> "Network Control"
        permission.contains("READ_LOGS") || permission.contains("READ_PRIVILEGED") -> "System Information"
        permission.contains("USE_BIOMETRIC") || permission.contains("USE_FINGERPRINT") -> "Biometric Access"
        permission.contains("CAPTURE_") -> "Hardware Capture"
        permission.contains("BIND_") -> "System Services"
        else -> "Other System"
    }
}


