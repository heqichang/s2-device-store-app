package io.github.heqichang.devciestore.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import io.github.heqichang.devciestore.ui.screen.BarcodeScannerScreen
import io.github.heqichang.devciestore.ui.screen.DeviceAddScreen
import io.github.heqichang.devciestore.ui.screen.DeviceDetailScreen
import io.github.heqichang.devciestore.ui.screen.DeviceEditScreen
import io.github.heqichang.devciestore.ui.screen.DeviceListScreen

/**
 * 应用导航主机
 * 配置所有页面的路由映射
 *
 * @param navController 导航控制器
 * @param modifier 修饰符
 * @param startDestination 起始目标路由
 */
@Composable
fun AppNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    startDestination: String = Screen.DeviceList.route
) {
    NavHost(
        navController = navController,
        modifier = modifier,
        startDestination = startDestination
    ) {
        // 设备列表页
        composable(Screen.DeviceList.route) {
            DeviceListScreen(navController = navController)
        }

        // 设备详情页
        composable(
            route = Screen.DeviceDetail.route,
            arguments = listOf(
                navArgument(Screen.DeviceDetail.ARG_DEVICE_ID) {
                    type = NavType.LongType
                }
            )
        ) { backStackEntry ->
            val deviceId = backStackEntry.arguments?.getLong(Screen.DeviceDetail.ARG_DEVICE_ID) ?: 0L
            DeviceDetailScreen(deviceId = deviceId, navController = navController)
        }

        // 新增设备页
        composable(Screen.DeviceAdd.route) {
            DeviceAddScreen(navController = navController)
        }

        // 编辑设备页
        composable(
            route = Screen.DeviceEdit.route,
            arguments = listOf(
                navArgument(Screen.DeviceEdit.ARG_DEVICE_ID) {
                    type = NavType.LongType
                }
            )
        ) { backStackEntry ->
            val deviceId = backStackEntry.arguments?.getLong(Screen.DeviceEdit.ARG_DEVICE_ID) ?: 0L
            DeviceEditScreen(deviceId = deviceId, navController = navController)
        }

        composable(Screen.BarcodeScanner.route) {
            BarcodeScannerScreen(
                onBarcodeScanned = { code ->
                    navController.previousBackStackEntry?.savedStateHandle?.set("scanned_code", code)
                    navController.popBackStack()
                },
                onBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
