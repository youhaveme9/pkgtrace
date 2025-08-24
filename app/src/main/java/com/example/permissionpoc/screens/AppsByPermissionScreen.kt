package com.example.permissionpoc.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import com.example.permissionpoc.model.AppInfo
import com.example.permissionpoc.model.PermissionInfo
import com.example.permissionpoc.util.SYSTEM_LEVEL_PERMISSIONS
import com.example.permissionpoc.util.drawableToBitmap
import com.example.permissionpoc.util.formatDate
import com.example.permissionpoc.util.InstallChannel
import com.example.permissionpoc.util.getRiskLevelColor
import com.example.permissionpoc.util.getRiskLevelDescription
import androidx.compose.foundation.lazy.LazyColumn as LazyColumnPermissions
import androidx.compose.foundation.lazy.items as itemsPermissions

@Composable
fun AppsByPermissionScreen(
    modifier: Modifier = Modifier,
    permission: PermissionInfo?
) {
    if (permission == null) {
        Column(
            modifier = modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("No permission selected")
        }
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(all = 8.dp)
    ) {
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = permission.displayName,
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = permission.category,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    val riskLevelColor = Color(getRiskLevelColor(permission.riskLevel))
                    Text(
                        text = "${permission.apps.size} apps have this permission",
                        style = MaterialTheme.typography.bodyMedium,
                        color = riskLevelColor,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                    Text(
                        text = getRiskLevelDescription(permission.riskLevel),
                        style = MaterialTheme.typography.bodySmall,
                        color = riskLevelColor,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }

        items(permission.apps) { app ->
            AppListItemWithPermissions(app = app)
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
        }
    }
}

@Composable
fun AppListItemWithPermissions(app: AppInfo, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp, horizontal = 8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            val context = androidx.compose.ui.platform.LocalContext.current
            val iconBitmap = remember(app.packageName) {
                runCatching {
                    val drawable = context.packageManager.getApplicationIcon(app.packageName)
                    drawableToBitmap(drawable, desiredSizePx = 128)
                }.getOrNull()
            }
            if (iconBitmap != null) {
                Image(
                    bitmap = iconBitmap.asImageBitmap(),
                    contentDescription = "${app.appName} icon",
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                )
                Spacer(modifier = Modifier.width(12.dp))
            }
            Text(
                text = app.appName,
                style = MaterialTheme.typography.titleLarge
            )
        }

        Text(
            text = "Package: ${app.packageName}",
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            text = "Version: ${app.versionName}",
            style = MaterialTheme.typography.bodyMedium
        )
        // Install source
        val channelLabel = when (app.installChannel) {
            InstallChannel.ADB -> " (ADB)"
            InstallChannel.MANUAL_APK -> " (Package Installer)"
            InstallChannel.PLAY_STORE -> " (Play Store)"
            InstallChannel.OEM_STORE -> " (OEM Store)"
            InstallChannel.PREINSTALLED_UPDATED -> " (Pre-installed • Updated)"
            InstallChannel.PREINSTALLED -> " (Pre-installed)"
            else -> ""
        }
        Text(
            text = "Installed from: ${app.installerDisplayName}$channelLabel",
            style = MaterialTheme.typography.bodyMedium,
            color = when {
                app.installerDisplayName.contains("Google Play Store") -> Color(0xFF4CAF50)
                app.installerDisplayName.contains("Updated System App") -> Color(0xFF2196F3)
                app.installerDisplayName.contains("Sideloaded/Unknown") -> Color(0xFFFF9800)
                app.installerDisplayName.contains("Xiaomi") || app.installerDisplayName.contains("MIUI") -> Color(0xFFFF6D00)
                app.installerDisplayName.contains("Samsung") -> Color(0xFF1565C0)
                app.installerDisplayName.contains("Huawei") || app.installerDisplayName.contains("Honor") -> Color(0xFFE53935)
                app.installerDisplayName.contains("OPPO") || app.installerDisplayName.contains("Realme") -> Color(0xFF43A047)
                app.installerDisplayName.contains("Vivo") -> Color(0xFF8E24AA)
                app.installerDisplayName.contains("OnePlus") -> Color(0xFFE53935)
                app.installerDisplayName.contains("ColorOS") -> Color(0xFF00BCD4)
                app.installerDisplayName.contains("LG") -> Color(0xFFAD1457)
                app.installerDisplayName.contains("Sony") -> Color(0xFF1976D2)
                app.installerDisplayName.contains("Motorola") -> Color(0xFF388E3C)
                app.installerDisplayName.contains("ASUS") -> Color(0xFF7B1FA2)
                app.installerDisplayName.contains("Lenovo") -> Color(0xFFE53935)
                else -> MaterialTheme.colorScheme.primary
            }
        )

        // Dates
        Text(
            text = "Install Date: ${formatDate(app.installTime)}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (app.updateTime != app.installTime) {
            Text(
                text = "Last Update: ${formatDate(app.updateTime)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (app.declaredPermissions.isNotEmpty()) {
            val systemLevelCount = app.declaredPermissions.count { it in SYSTEM_LEVEL_PERMISSIONS }
            Text(
                text = "System-Level Permissions (${app.declaredPermissions.size})" +
                    if (systemLevelCount > 0) " - $systemLevelCount System Access" else "",
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.padding(top = 4.dp, bottom = 4.dp)
            )
            // Show permissions list with highlighting for system-level perms
            LazyColumnPermissions(
                modifier = Modifier
                    .height(120.dp)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
            ) {
                itemsPermissions(app.declaredPermissions.sorted()) { permission ->
                    val isSystem = permission in SYSTEM_LEVEL_PERMISSIONS
                    val name = permission.substringAfterLast('.')
                    Text(
                        text = if (isSystem) " ⚠️ $name" else " • $name",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isSystem) Color(0xFFE53935) else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 1.dp)
                    )
                }
            }
        }
    }
}


