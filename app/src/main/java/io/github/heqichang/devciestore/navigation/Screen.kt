package io.github.heqichang.devciestore.navigation

import io.github.heqichang.devciestore.R

/**
 * 应用路由密封类
 * 定义所有页面的路由和标题
 */
sealed class Screen(val route: String, val titleResId: Int) {

    /**
     * 设备列表页（首页）
     */
    data object DeviceList : Screen("device_list", R.string.device_list)

    /**
     * 设备详情页
     * 参数：deviceId - 设备ID
     */
    data object DeviceDetail : Screen("device_detail/{deviceId}", R.string.device_detail) {
        const val ARG_DEVICE_ID = "deviceId"

        /**
         * 构建带参数的路由
         * @param deviceId 设备ID
         * @return 完整的路由字符串
         */
        fun createRoute(deviceId: Long): String {
            return "device_detail/$deviceId"
        }
    }

    /**
     * 新增设备页
     */
    data object DeviceAdd : Screen("device_add", R.string.device_add)

    /**
     * 编辑设备页
     * 参数：deviceId - 设备ID
     */
    data object DeviceEdit : Screen("device_edit/{deviceId}", R.string.device_edit) {
        const val ARG_DEVICE_ID = "deviceId"

        /**
         * 构建带参数的路由
         * @param deviceId 设备ID
         * @return 完整的路由字符串
         */
        fun createRoute(deviceId: Long): String {
            return "device_edit/$deviceId"
        }
    }
}
