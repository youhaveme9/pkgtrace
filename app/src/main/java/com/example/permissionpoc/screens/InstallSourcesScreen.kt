package com.example.permissionpoc.screens

import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.permissionpoc.model.AppInfo
import com.example.permissionpoc.util.detectInstallChannel
import com.example.permissionpoc.util.getEnhancedInstallerDisplayName
import com.example.permissionpoc.util.getInstallLocationInfo
import com.example.permissionpoc.util.isUpdatedSystemApp
import com.example.permissionpoc.util.drawableToBitmap

@Composable
fun InstallSourcesScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var apps by remember { mutableStateOf<List<AppInfo>>(emptyList()) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        try {
            val pm = context.packageManager
            val packages = pm.getInstalledPackages(PackageManager.GET_PERMISSIONS)
            apps = packages
                .filter { pkg ->
                    val appInfo = pkg.applicationInfo ?: return@filter false
                    val isSystemApp = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                    val isUpdatedSystemApp = (appInfo.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0
                    !isSystemApp || isUpdatedSystemApp
                }
                .mapNotNull { pkg ->
                val appName = pkg.applicationInfo?.loadLabel(pm)?.toString() ?: return@mapNotNull null
                val isUpdated = isUpdatedSystemApp(pkg)
                val flags = pkg.applicationInfo?.flags ?: 0
                val installer = pm.getInstallerPackageName(pkg.packageName)
                val display = getEnhancedInstallerDisplayName(installer, isUpdated, flags, pkg.packageName)
                val channel = detectInstallChannel(pm, pkg)
                AppInfo(
                    appName = appName,
                    packageName = pkg.packageName,
                    versionName = pkg.versionName ?: "N/A",
                    declaredPermissions = pkg.requestedPermissions?.toList() ?: emptyList(),
                    installerPackageName = installer,
                    installerDisplayName = display,
                    isUpdatedSystemApp = isUpdated,
                    installTime = pkg.firstInstallTime,
                    updateTime = pkg.lastUpdateTime,
                    appFlags = flags,
                    installLocation = getInstallLocationInfo(pkg),
                    installChannel = channel
                )
            }.sortedBy { it.appName.lowercase() }
        } catch (e: SecurityException) {
            error = "Permission denied to read apps"
        } catch (e: Exception) {
            error = e.localizedMessage
        }
    }

    if (error != null) {
        Text(text = error!!, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(16.dp))
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(8.dp)
    ) {
        items(apps) { app ->
            Row {
                val context = LocalContext.current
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
                            .size(40.dp)
                            .clip(CircleShape)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                }
                Text(text = app.appName, style = MaterialTheme.typography.titleMedium)
            }
            Text(text = "${app.packageName}", style = MaterialTheme.typography.bodySmall)
            Text(
                text = "Installed from: ${app.installerDisplayName} (${app.installChannel})",
                style = MaterialTheme.typography.bodyMedium
            )
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
        }
    }
}


