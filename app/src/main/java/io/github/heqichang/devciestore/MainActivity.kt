package io.github.heqichang.devciestore

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavHostController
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeviceStoreApp() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val showTopBar = currentRoute != Screen.BarcodeScanner.route
    val showBackButton = currentRoute != null && currentRoute != Screen.DeviceList.route

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            if (showTopBar) {
                TopAppBar(
                    title = {
                        val titleResId = when {
                            currentRoute == Screen.DeviceList.route -> Screen.DeviceList.titleResId
                            currentRoute?.startsWith(Screen.DeviceDetail.route.substringBefore("/{")) == true -> Screen.DeviceDetail.titleResId
                            currentRoute == Screen.DeviceAdd.route -> Screen.DeviceAdd.titleResId
                            currentRoute?.startsWith(Screen.DeviceEdit.route.substringBefore("/{")) == true -> Screen.DeviceEdit.titleResId
                            else -> Screen.DeviceList.titleResId
                        }
                        Text(text = stringResource(id = titleResId))
                    },
                    navigationIcon = {
                        if (showBackButton) {
                            IconButton(onClick = { navController.popBackStack() }) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "返回"
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            }
        }
    ) { innerPadding ->
        AppNavHost(
            navController = navController,
            modifier = if (showTopBar) Modifier.padding(innerPadding) else Modifier
        )
    }
}
