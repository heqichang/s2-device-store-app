package io.github.heqichang.devciestore.data.repository

import io.github.heqichang.devciestore.data.dao.DeviceDao
import io.github.heqichang.devciestore.data.entity.Device
import io.github.heqichang.devciestore.util.CodeGenerator

/**
 * 设备仓库类
 * 封装设备数据的所有操作，提供业务逻辑接口
 */
class DeviceRepository(private val deviceDao: DeviceDao) {

    /**
     * 获取所有设备
     *
     * @return 设备列表，按创建时间倒序排列
     */
    suspend fun getAllDevices(): List<Device> {
        return deviceDao.getAll()
    }

    /**
     * 根据 ID 获取设备
     *
     * @param id 设备 ID
     * @return 找到的设备，未找到返回 null
     */
    suspend fun getDeviceById(id: Long): Device? {
        return deviceDao.findById(id)
    }

    /**
     * 根据识别码获取设备
     *
     * @param code 设备识别码
     * @return 找到的设备，未找到返回 null
     */
    suspend fun getDeviceByCode(code: String): Device? {
        return deviceDao.findByCode(code)
    }

    /**
     * 插入设备
     *
     * @param device 要插入的设备
     * @return 新插入设备的 ID
     */
    suspend fun insertDevice(device: Device): Long {
        return deviceDao.insert(device)
    }

    /**
     * 插入设备并自动生成识别码
     *
     * @param device 要插入的设备（识别码字段会被覆盖）
     * @return 新插入设备的 ID
     */
    suspend fun insertDeviceWithGeneratedCode(device: Device): Long {
        val uniqueCode = generateUniqueCode()
        val deviceWithCode = device.copy(code = uniqueCode)
        return deviceDao.insert(deviceWithCode)
    }

    /**
     * 更新设备
     *
     * @param device 要更新的设备
     * @return 更新的行数
     */
    suspend fun updateDevice(device: Device): Int {
        return deviceDao.update(device)
    }

    /**
     * 删除设备
     *
     * @param device 要删除的设备
     * @return 删除的行数
     */
    suspend fun deleteDevice(device: Device): Int {
        return deviceDao.delete(device)
    }

    /**
     * 根据 ID 删除设备
     *
     * @param id 设备 ID
     * @return 删除的行数
     */
    suspend fun deleteDeviceById(id: Long): Int {
        return deviceDao.deleteById(id)
    }

    /**
     * 按名称搜索设备
     *
     * @param query 搜索关键词
     * @return 匹配的设备列表
     */
    suspend fun searchDevicesByName(query: String): List<Device> {
        return deviceDao.searchByName(query)
    }

    /**
     * 检查识别码是否存在
     *
     * @param code 设备识别码
     * @return 存在返回 true，不存在返回 false
     */
    suspend fun isCodeExists(code: String): Boolean {
        return deviceDao.isCodeExists(code)
    }

    /**
     * 生成唯一识别码
     * 调用 CodeGenerator 生成识别码，循环直到找到唯一的识别码
     * 最多尝试 10 次，避免无限循环
     *
     * @return 唯一的设备识别码
     * @throws IllegalStateException 尝试 10 次后仍无法生成唯一识别码
     */
    suspend fun generateUniqueCode(): String {
        val maxAttempts = 10
        repeat(maxAttempts) {
            val code = CodeGenerator.generateDeviceCode()
            if (!isCodeExists(code)) {
                return code
            }
        }
        throw IllegalStateException("Failed to generate unique code after $maxAttempts attempts")
    }
}
