package com.example.permissionpoc.util

enum class RiskLevel {
    LOW,
    MEDIUM,
    HIGH,
    CRITICAL
}

// Filtered to keep only critical system-level permissions
val SYSTEM_LEVEL_PERMISSIONS = setOf(
    // Critical system settings / globals
    "android.permission.WRITE_SECURE_SETTINGS",      // CRITICAL - Can modify secure system settings
    "android.permission.WRITE_GLOBAL_SETTINGS",      // CRITICAL - Can modify global system settings
    "android.permission.MODIFY_PHONE_STATE",         // CRITICAL - Can modify phone state
    
    // Critical file system / storage
    "android.permission.MANAGE_EXTERNAL_STORAGE",    // CRITICAL - Full file system access
    "android.permission.MOUNT_FORMAT_FILESYSTEMS",   // CRITICAL - Can format storage
    
    // Critical system UI / overlay
    "android.permission.SYSTEM_ALERT_WINDOW",        // HIGH - Can draw over other apps
    "android.permission.INTERNAL_SYSTEM_WINDOW",     // CRITICAL - Can create system windows
    
    // Critical usage and task stats
    "android.permission.PACKAGE_USAGE_STATS",        // HIGH - Can monitor app usage
    "android.permission.GET_TASKS",                  // HIGH - Can see running tasks
    
    // Critical special binds
    "android.permission.BIND_ACCESSIBILITY_SERVICE", // CRITICAL - Can monitor user interactions
    "android.permission.BIND_INPUT_METHOD",          // HIGH - Can intercept input
    "android.permission.BIND_VPN_SERVICE",           // CRITICAL - Can intercept network traffic
    "android.permission.BIND_NOTIFICATION_LISTENER_SERVICE", // HIGH - Can read all notifications
    "android.permission.BIND_DEVICE_ADMIN",          // CRITICAL - Device administrator privileges
    
    // Critical package management
    "android.permission.REQUEST_INSTALL_PACKAGES",   // HIGH - Can install apps
    "android.permission.REQUEST_DELETE_PACKAGES",    // HIGH - Can uninstall apps
    
    // Critical system info
    "android.permission.READ_LOGS",                  // CRITICAL - Can read system logs
    "android.permission.READ_PRIVILEGED_PHONE_STATE", // CRITICAL - Can read sensitive phone info
    "android.permission.READ_FRAME_BUFFER",          // CRITICAL - Can capture screen
    
    // Critical network control
    "android.permission.CHANGE_NETWORK_STATE",       // HIGH - Can modify network settings
    "android.permission.CHANGE_WIFI_STATE",          // HIGH - Can modify WiFi settings
    "android.permission.CHANGE_COMPONENT_ENABLED_STATE", // HIGH - Can enable/disable system components
)

// Risk level mapping for each permission
val PERMISSION_RISK_LEVELS = mapOf(
    // CRITICAL permissions
    "android.permission.WRITE_SECURE_SETTINGS" to RiskLevel.CRITICAL,
    "android.permission.WRITE_GLOBAL_SETTINGS" to RiskLevel.CRITICAL,
    "android.permission.MODIFY_PHONE_STATE" to RiskLevel.CRITICAL,
    "android.permission.MANAGE_EXTERNAL_STORAGE" to RiskLevel.CRITICAL,
    "android.permission.MOUNT_FORMAT_FILESYSTEMS" to RiskLevel.CRITICAL,
    "android.permission.INTERNAL_SYSTEM_WINDOW" to RiskLevel.CRITICAL,
    "android.permission.BIND_ACCESSIBILITY_SERVICE" to RiskLevel.CRITICAL,
    "android.permission.BIND_VPN_SERVICE" to RiskLevel.CRITICAL,
    "android.permission.BIND_DEVICE_ADMIN" to RiskLevel.CRITICAL,
    "android.permission.READ_LOGS" to RiskLevel.CRITICAL,
    "android.permission.READ_PRIVILEGED_PHONE_STATE" to RiskLevel.CRITICAL,
    "android.permission.READ_FRAME_BUFFER" to RiskLevel.CRITICAL,
    
    // HIGH permissions
    "android.permission.SYSTEM_ALERT_WINDOW" to RiskLevel.HIGH,
    "android.permission.PACKAGE_USAGE_STATS" to RiskLevel.HIGH,
    "android.permission.GET_TASKS" to RiskLevel.HIGH,
    "android.permission.BIND_INPUT_METHOD" to RiskLevel.HIGH,
    "android.permission.BIND_NOTIFICATION_LISTENER_SERVICE" to RiskLevel.HIGH,
    "android.permission.REQUEST_INSTALL_PACKAGES" to RiskLevel.HIGH,
    "android.permission.REQUEST_DELETE_PACKAGES" to RiskLevel.HIGH,
    "android.permission.CHANGE_NETWORK_STATE" to RiskLevel.HIGH,
    "android.permission.CHANGE_WIFI_STATE" to RiskLevel.HIGH,
    "android.permission.CHANGE_COMPONENT_ENABLED_STATE" to RiskLevel.HIGH,
)

fun getPermissionCategory(permission: String): String {
    return when {
        permission.contains("WRITE_SECURE") || permission.contains("WRITE_GLOBAL") -> "Critical System Settings"
        permission.contains("SYSTEM_ALERT_WINDOW") || permission.contains("INTERNAL_SYSTEM_WINDOW") -> "System UI Control"
        permission.contains("PACKAGE_USAGE_STATS") || permission.contains("GET_TASKS") -> "Usage Monitoring"
        permission.contains("BIND_ACCESSIBILITY") || permission.contains("BIND_INPUT_METHOD") || permission.contains("BIND_VPN") -> "System Services"
        permission.contains("REQUEST_INSTALL") || permission.contains("REQUEST_DELETE") -> "Package Management"
        permission.contains("MANAGE_EXTERNAL") || permission.contains("MOUNT_FORMAT") -> "Storage Control"
        permission.contains("CHANGE_NETWORK") || permission.contains("CHANGE_WIFI") -> "Network Control"
        permission.contains("READ_LOGS") || permission.contains("READ_PRIVILEGED") -> "System Information"
        permission.contains("BIND_") -> "System Services"
        else -> "Other Critical"
    }
}

fun getPermissionRiskLevel(permission: String): RiskLevel {
    return PERMISSION_RISK_LEVELS[permission] ?: RiskLevel.LOW
}

fun getRiskLevelDescription(riskLevel: RiskLevel): String {
    return when (riskLevel) {
        RiskLevel.LOW -> "Low risk - Minimal system impact"
        RiskLevel.MEDIUM -> "Medium risk - Moderate system access"
        RiskLevel.HIGH -> "High risk - Significant system access"
        RiskLevel.CRITICAL -> "Critical risk - Full system control"
    }
}

fun getRiskLevelColor(riskLevel: RiskLevel): Long {
    return when (riskLevel) {
        RiskLevel.LOW -> 0xFF4CAF50L      // Green
        RiskLevel.MEDIUM -> 0xFFFF9800L   // Orange
        RiskLevel.HIGH -> 0xFFF44336L     // Red
        RiskLevel.CRITICAL -> 0xFF9C27B0L // Purple
    }
}


