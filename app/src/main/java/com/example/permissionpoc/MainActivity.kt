package com.example.permissionpoc

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.permissionpoc.model.PermissionInfo
import com.example.permissionpoc.model.Screen
import com.example.permissionpoc.util.RiskLevel
import com.example.permissionpoc.screens.AppsByPermissionScreen
import com.example.permissionpoc.screens.PermissionsListScreen
import com.example.permissionpoc.screens.InstallSourcesScreen
import com.example.permissionpoc.screens.VulnerabilityScanScreen
import com.example.permissionpoc.ui.theme.PermissionpocTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PermissionpocTheme {
                MainScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    var currentScreen by remember { mutableStateOf(Screen.PERMISSIONS_LIST) }
    var selectedPermission by remember { mutableStateOf<PermissionInfo?>(null) }
    var selectedRiskLevel by remember { mutableStateOf<RiskLevel?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = when (currentScreen) {
                            Screen.PERMISSIONS_LIST -> "System Permissions"
                            Screen.APPS_BY_PERMISSION -> selectedPermission?.displayName ?: "Apps"
                            Screen.INSTALL_SOURCES -> "Install Sources"
                            Screen.VULNERABILITY_SCAN -> "Vulnerability Scanner"
                        },
                        fontSize = 18.sp
                    )
                },
                navigationIcon = {
                    if (currentScreen == Screen.APPS_BY_PERMISSION) {
                        androidx.compose.material3.Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            modifier = Modifier
                                .clickable {
                                    currentScreen = Screen.PERMISSIONS_LIST
                                    selectedPermission = null
                                }
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        androidx.compose.foundation.layout.Column(modifier = Modifier.padding(innerPadding)) {
            TabRow(selectedTabIndex = when (currentScreen) {
                Screen.PERMISSIONS_LIST, Screen.APPS_BY_PERMISSION -> 0
                Screen.INSTALL_SOURCES -> 1
                Screen.VULNERABILITY_SCAN -> 2
            }) {
                Tab(
                    selected = currentScreen == Screen.PERMISSIONS_LIST || currentScreen == Screen.APPS_BY_PERMISSION,
                    onClick = { currentScreen = Screen.PERMISSIONS_LIST },
                    text = { Text("Permissions") }
                )
                Tab(
                    selected = currentScreen == Screen.INSTALL_SOURCES,
                    onClick = { currentScreen = Screen.INSTALL_SOURCES },
                    text = { Text("Install Sources") }
                )
                Tab(
                    selected = currentScreen == Screen.VULNERABILITY_SCAN,
                    onClick = { currentScreen = Screen.VULNERABILITY_SCAN },
                    text = { Text("Vulnerabilities") }
                )
            }

            when (currentScreen) {
                Screen.PERMISSIONS_LIST -> {
                    PermissionsListScreen(
                        onPermissionClick = { permission ->
                            selectedPermission = permission
                            currentScreen = Screen.APPS_BY_PERMISSION
                        },
                        selectedRiskLevel = selectedRiskLevel,
                        onRiskLevelFilterChange = { riskLevel ->
                            selectedRiskLevel = riskLevel
                        }
                    )
                }
                Screen.APPS_BY_PERMISSION -> {
                    AppsByPermissionScreen(
                        permission = selectedPermission
                    )
                }
                Screen.INSTALL_SOURCES -> {
                    InstallSourcesScreen()
                }
                Screen.VULNERABILITY_SCAN -> {
                    VulnerabilityScanScreen()
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MainPreview() {
    PermissionpocTheme {
        MainScreen()
    }
}