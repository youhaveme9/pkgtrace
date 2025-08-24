package com.example.permissionpoc.screens

import android.annotation.SuppressLint
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.permissionpoc.model.AppInfo
import com.example.permissionpoc.model.PermissionInfo
import com.example.permissionpoc.util.SYSTEM_LEVEL_PERMISSIONS
import com.example.permissionpoc.util.InstallChannel
import com.example.permissionpoc.util.detectInstallChannel
import com.example.permissionpoc.util.getEnhancedInstallerDisplayName
import com.example.permissionpoc.util.getInstallLocationInfo
import com.example.permissionpoc.util.getPermissionCategory
import com.example.permissionpoc.util.isUpdatedSystemApp
import com.example.permissionpoc.util.getPermissionRiskLevel
import com.example.permissionpoc.util.getRiskLevelColor
import com.example.permissionpoc.util.getRiskLevelDescription

@SuppressLint("QueryPermissionsNeeded")
@Composable
fun PermissionsListScreen(
    modifier: Modifier = Modifier,
    onPermissionClick: (PermissionInfo) -> Unit,
    selectedRiskLevel: com.example.permissionpoc.util.RiskLevel? = null,
    onRiskLevelFilterChange: (com.example.permissionpoc.util.RiskLevel?) -> Unit = {}
) {
    val context = LocalContext.current
    var installedApps by remember { mutableStateOf<List<AppInfo>>(emptyList()) }
    var permissionsList by remember { mutableStateOf<List<PermissionInfo>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        isLoading = true
        errorMessage = null
        try {
            val packageManager = context.packageManager
            val packages = packageManager.getInstalledPackages(PackageManager.GET_PERMISSIONS)
            installedApps = packages
                .filter { packageInfo ->
                    val appInfo = packageInfo.applicationInfo ?: return@filter false
                    val isSystemApp = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                    val isUpdatedSystemApp = (appInfo.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0
                    !isSystemApp || isUpdatedSystemApp
                }
                .mapNotNull { packageInfo ->
                    val appName = packageInfo.applicationInfo?.loadLabel(packageManager)?.toString() ?: "Unknown"
                    val declaredPermissionsList = packageInfo.requestedPermissions?.toList() ?: emptyList()
                    val installerPackageName = packageManager.getInstallerPackageName(packageInfo.packageName)
                    val isUpdatedSysApp = isUpdatedSystemApp(packageInfo)
                    val appFlags = packageInfo.applicationInfo?.flags ?: 0
                    val installLocation = getInstallLocationInfo(packageInfo)
                    val installerDisplayName = getEnhancedInstallerDisplayName(
                        installerPackageName,
                        isUpdatedSysApp,
                        appFlags,
                        packageInfo.packageName
                    )
                    val channel = detectInstallChannel(packageManager, packageInfo)

                    AppInfo(
                        appName = appName,
                        packageName = packageInfo.packageName,
                        versionName = packageInfo.versionName ?: "N/A",
                        declaredPermissions = declaredPermissionsList,
                        installerPackageName = installerPackageName,
                        installerDisplayName = installerDisplayName,
                        isUpdatedSystemApp = isUpdatedSysApp,
                        installTime = packageInfo.firstInstallTime,
                        updateTime = packageInfo.lastUpdateTime,
                        appFlags = appFlags,
                        installLocation = installLocation,
                        installChannel = channel
                    )
                }.sortedBy { it.appName.lowercase() }

            val permissionMap = mutableMapOf<String, MutableList<AppInfo>>()
            installedApps.forEach { app ->
                app.declaredPermissions.forEach { permission ->
                    if (permission in SYSTEM_LEVEL_PERMISSIONS) {
                        permissionMap.getOrPut(permission) { mutableListOf() }.add(app)
                    }
                }
            }

            permissionsList = permissionMap.map { (permission, apps) ->
                PermissionInfo(
                    permissionName = permission,
                    displayName = permission.substringAfterLast('.'),
                    apps = apps.sortedBy { it.appName.lowercase() },
                    category = getPermissionCategory(permission),
                    riskLevel = getPermissionRiskLevel(permission)
                )
            }.sortedBy { it.displayName }
        } catch (e: SecurityException) {
            Log.e("PackageList", "Permission denied", e)
            errorMessage = "Permission denied"
        } catch (e: Exception) {
            Log.e("PackageList", "Error getting installed packages", e)
            errorMessage = "Error loading apps: ${e.localizedMessage}"
        } finally {
            isLoading = false
        }
    }

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (isLoading) {
            CircularProgressIndicator(modifier = Modifier.padding(16.dp))
        } else if (errorMessage != null) {
            Text(
                text = errorMessage!!,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(16.dp)
            )
        } else if (permissionsList.isEmpty()) {
            Text("No system-level permissions found in installed apps.", modifier = Modifier.padding(16.dp))
        } else {
            // Risk level filter
            RiskLevelFilter(
                selectedRiskLevel = selectedRiskLevel,
                onRiskLevelFilterChange = onRiskLevelFilterChange,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
            
            // Filter permissions based on selected risk level
            val filteredPermissions = if (selectedRiskLevel != null) {
                permissionsList.filter { it.riskLevel == selectedRiskLevel }
            } else {
                permissionsList
            }
            
            if (filteredPermissions.isEmpty()) {
                Text(
                    "No permissions found for selected risk level: ${selectedRiskLevel?.name}",
                    modifier = Modifier.padding(16.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                PermissionsList(
                    permissions = filteredPermissions,
                    onPermissionClick = onPermissionClick,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
fun PermissionsList(permissions: List<PermissionInfo>, onPermissionClick: (PermissionInfo) -> Unit, modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(all = 8.dp)
    ) {
        items(permissions) { permission ->
            PermissionCard(permission = permission, onPermissionClick = onPermissionClick)
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
        }
    }
}

@Composable
fun PermissionCard(permission: PermissionInfo, onPermissionClick: (PermissionInfo) -> Unit, modifier: Modifier = Modifier) {
    val riskLevelColor = Color(getRiskLevelColor(permission.riskLevel))
    
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onPermissionClick(permission) }
            .padding(vertical = 4.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            androidx.compose.foundation.layout.Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Permission",
                    tint = riskLevelColor,
                    modifier = Modifier.size(24.dp)
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 12.dp)
                ) {
                    Text(
                        text = permission.displayName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = permission.category,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = getRiskLevelDescription(permission.riskLevel),
                        style = MaterialTheme.typography.bodySmall,
                        color = riskLevelColor,
                        fontWeight = FontWeight.Medium
                    )
                }
                Column(
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "${permission.apps.size} apps",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = riskLevelColor
                    )
                    Text(
                        text = permission.riskLevel.name,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = riskLevelColor
                    )
                }
            }
        }
    }
}

@Composable
fun RiskLevelFilter(
    selectedRiskLevel: com.example.permissionpoc.util.RiskLevel?,
    onRiskLevelFilterChange: (com.example.permissionpoc.util.RiskLevel?) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)
    ) {
        FilterChip(
            selected = selectedRiskLevel == null,
            onClick = { onRiskLevelFilterChange(null) },
            label = { Text("All") },
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
        )
        
        com.example.permissionpoc.util.RiskLevel.values().forEach { riskLevel ->
            val riskLevelColor = Color(getRiskLevelColor(riskLevel))
            FilterChip(
                selected = selectedRiskLevel == riskLevel,
                onClick = { onRiskLevelFilterChange(riskLevel) },
                label = { Text(riskLevel.name) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = riskLevelColor.copy(alpha = 0.2f),
                    selectedLabelColor = riskLevelColor,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            )
        }
    }
}


