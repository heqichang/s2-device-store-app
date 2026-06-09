package io.github.heqichang.devciestore.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import io.github.heqichang.devciestore.data.db.DatabaseManager
import io.github.heqichang.devciestore.data.entity.Device
import io.github.heqichang.devciestore.data.repository.DeviceRepository
import io.github.heqichang.devciestore.util.ImagePicker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * 设备编辑表单状态
 */
data class DeviceEditUiState(
    val deviceId: Long? = null,
    val name: String = "",
    val code: String = "",
    val purchaseDate: Long? = null,
    val scrapYears: Int? = null,
    val user: String? = null,
    val inDate: Long? = null,
    val outDate: Long? = null,
    val status: String = "正常",
    val imagePath: String? = null,
    val remark: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val saveSuccess: Boolean = false,
    val nameError: String? = null,
    val scrapYearsError: String? = null
)

/**
 * 设备编辑 ViewModel
 * 管理设备新增和编辑页面的状态和业务逻辑
 */
class DeviceEditViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: DeviceRepository

    private val _uiState = MutableStateFlow(DeviceEditUiState())
    val uiState: StateFlow<DeviceEditUiState> = _uiState.asStateFlow()

    private var isEditMode: Boolean = false

    init {
        val db = DatabaseManager.getDatabase(application.applicationContext)
        repository = DeviceRepository(db.deviceDao())
    }

    /**
     * 加载现有设备数据（编辑模式）
     *
     * @param id 设备 ID
     */
    fun loadDevice(id: Long) {
        isEditMode = true
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null
            )
            try {
                val device = repository.getDeviceById(id)
                if (device != null) {
                    _uiState.value = _uiState.value.copy(
                        deviceId = device.id,
                        name = device.name,
                        code = device.code,
                        purchaseDate = device.purchaseDate,
                        scrapYears = device.scrapYears,
                        user = device.user,
                        inDate = device.inDate,
                        outDate = device.outDate,
                        status = device.status,
                        imagePath = device.imagePath,
                        remark = device.remark,
                        isLoading = false
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = "设备不存在"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = e.message ?: "加载设备数据失败"
                )
            }
        }
    }

    /**
     * 生成新识别码
     */
    fun generateNewCode() {
        viewModelScope.launch {
            try {
                val code = repository.generateUniqueCode()
                _uiState.value = _uiState.value.copy(code = code)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = e.message ?: "生成识别码失败"
                )
            }
        }
    }

    /**
     * 更新设备名称
     *
     * @param name 设备名称
     */
    fun updateName(name: String) {
        _uiState.value = _uiState.value.copy(
            name = name,
            nameError = if (name.isBlank()) "设备名称不能为空" else null
        )
    }

    /**
     * 更新识别码
     *
     * @param code 识别码
     */
    fun updateCode(code: String) {
        _uiState.value = _uiState.value.copy(code = code)
    }

    /**
     * 更新购入日期
     *
     * @param timestamp 购入日期时间戳
     */
    fun updatePurchaseDate(timestamp: Long?) {
        _uiState.value = _uiState.value.copy(purchaseDate = timestamp)
    }

    /**
     * 更新报废年限
     *
     * @param years 报废年限
     */
    fun updateScrapYears(years: Int?) {
        val error = if (years != null && years > 20) {
            "报废年限不能超过20年"
        } else {
            null
        }
        _uiState.value = _uiState.value.copy(
            scrapYears = years,
            scrapYearsError = error
        )
    }

    /**
     * 更新使用人
     *
     * @param user 使用人
     */
    fun updateUser(user: String?) {
        _uiState.value = _uiState.value.copy(user = user)
    }

    /**
     * 更新入库日期
     *
     * @param timestamp 入库日期时间戳
     */
    fun updateInDate(timestamp: Long?) {
        _uiState.value = _uiState.value.copy(inDate = timestamp)
    }

    /**
     * 更新出库日期
     *
     * @param timestamp 出库日期时间戳
     */
    fun updateOutDate(timestamp: Long?) {
        _uiState.value = _uiState.value.copy(outDate = timestamp)
    }

    fun updateStatus(status: String) {
        _uiState.value = _uiState.value.copy(status = status)
    }

    /**
     * 更新图片路径
     *
     * @param path 图片路径
     * @param deleteOld 是否删除旧图片
     */
    fun updateImagePath(path: String?, deleteOld: Boolean = true) {
        val oldPath = _uiState.value.imagePath
        _uiState.value = _uiState.value.copy(imagePath = path)
        if (deleteOld && oldPath != null && oldPath != path) {
            deleteImageFile(oldPath)
        }
    }

    /**
     * 删除图片文件
     *
     * @param path 图片文件路径
     */
    private fun deleteImageFile(path: String) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                ImagePicker.deleteImageFile(path)
            }
        }
    }

    /**
     * 清除图片（不删除文件）
     */
    fun clearImage() {
        _uiState.value = _uiState.value.copy(imagePath = null)
    }

    /**
     * 更新备注
     *
     * @param remark 备注
     */
    fun updateRemark(remark: String?) {
        _uiState.value = _uiState.value.copy(remark = remark)
    }

    /**
     * 表单校验
     * 名称必填，报废年限不超过20年
     *
     * @return 校验通过返回 true，否则返回 false
     */
    fun validateForm(): Boolean {
        val state = _uiState.value
        var isValid = true
        var nameError: String? = null
        var scrapYearsError: String? = null

        if (state.name.isBlank()) {
            nameError = "设备名称不能为空"
            isValid = false
        }

        if (state.scrapYears != null && state.scrapYears!! > 20) {
            scrapYearsError = "报废年限不能超过20年"
            isValid = false
        }

        _uiState.value = _uiState.value.copy(
            nameError = nameError,
            scrapYearsError = scrapYearsError
        )

        return isValid
    }

    /**
     * 保存设备（新增或更新）
     *
     * @return 保存成功返回 true，失败返回 false
     */
    fun saveDevice(): Boolean {
        if (!validateForm()) {
            return false
        }

        val state = _uiState.value
        val now = System.currentTimeMillis()

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null,
                saveSuccess = false
            )
            try {
                if (isEditMode && state.deviceId != null) {
                    val existingDevice = repository.getDeviceById(state.deviceId!!)
                    if (existingDevice != null) {
                        val updatedDevice = existingDevice.copy(
                            name = state.name,
                            code = state.code,
                            purchaseDate = state.purchaseDate,
                            scrapYears = state.scrapYears,
                            user = state.user,
                            inDate = state.inDate,
                            outDate = state.outDate,
                            status = state.status,
                            imagePath = state.imagePath,
                            remark = state.remark,
                            updatedAt = now
                        )
                        repository.updateDevice(updatedDevice)
                    }
                } else {
                    val device = Device(
                        name = state.name,
                        code = state.code,
                        purchaseDate = state.purchaseDate,
                        scrapYears = state.scrapYears,
                        user = state.user,
                        inDate = state.inDate,
                        outDate = state.outDate,
                        status = state.status,
                        imagePath = state.imagePath,
                        remark = state.remark,
                        createdAt = now,
                        updatedAt = now
                    )
                    val newId = repository.insertDeviceWithGeneratedCode(device)
                    _uiState.value = _uiState.value.copy(deviceId = newId)
                }
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    saveSuccess = true
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = e.message ?: "保存设备失败"
                )
            }
        }

        return true
    }

    /**
     * 清除错误信息
     */
    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    /**
     * 清除保存成功状态
     */
    fun clearSaveSuccess() {
        _uiState.value = _uiState.value.copy(saveSuccess = false)
    }

    /**
     * 是否为编辑模式
     */
    fun isEditMode(): Boolean = isEditMode
}
