package io.github.heqichang.devciestore

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import io.github.heqichang.devciestore.navigation.AppNavHost
import io.github.heqichang.devciestore.navigation.Screen
import io.github.heqichang.devciestore.ui.theme.DevcieStoreTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DevcieStoreTheme {
                DeviceStoreApp()
            }
        }
    }
}

/**
 * 应用根组件
 * 包含导航控制器、Scaffold 布局和 TopAppBar
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeviceStoreApp() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val currentScreen = when {
        currentRoute == Screen.DeviceList.route -> Screen.DeviceList
        currentRoute?.startsWith(Screen.DeviceDetail.route.substringBefore("/{")) == true -> Screen.DeviceDetail
        currentRoute == Screen.DeviceAdd.route -> Screen.DeviceAdd
        currentRoute?.startsWith(Screen.DeviceEdit.route.substringBefore("/{")) == true -> Screen.DeviceEdit
        else -> Screen.DeviceList
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(text = stringResource(id = currentScreen.titleResId))
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { innerPadding ->
        AppNavHost(
            navController = navController,
            modifier = Modifier.padding(innerPadding)
        )
    }
}