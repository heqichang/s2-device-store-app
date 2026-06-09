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
 * 设备详情 UI 状态
 */
data class DeviceDetailUiState(
    val device: Device? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isDeleted: Boolean = false
)

/**
 * 设备详情 ViewModel
 * 管理设备详情页面的状态和业务逻辑
 */
class DeviceDetailViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: DeviceRepository

    private val _uiState = MutableStateFlow(DeviceDetailUiState())
    val uiState: StateFlow<DeviceDetailUiState> = _uiState.asStateFlow()

    private var currentDeviceId: Long? = null

    init {
        val db = DatabaseManager.getDatabase(application.applicationContext)
        repository = DeviceRepository(db.deviceDao())
    }

    /**
     * 加载设备详情
     *
     * @param id 设备 ID
     */
    fun loadDevice(id: Long) {
        currentDeviceId = id
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null,
                isDeleted = false
            )
            try {
                val device = repository.getDeviceById(id)
                _uiState.value = _uiState.value.copy(
                    device = device,
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = e.message ?: "加载设备详情失败"
                )
            }
        }
    }

    /**
     * 删除当前设备
     */
    fun deleteDevice() {
        val deviceId = currentDeviceId ?: return
        val currentDevice = _uiState.value.device
        viewModelScope.launch {
            try {
                repository.deleteDeviceById(deviceId)
                currentDevice?.imagePath?.let { path ->
                    withContext(Dispatchers.IO) {
                        ImagePicker.deleteImageFile(path)
                    }
                }
                _uiState.value = _uiState.value.copy(isDeleted = true)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = e.message ?: "删除设备失败"
                )
            }
        }
    }

    /**
     * 清除错误信息
     */
    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    /**
     * 清除删除状态
     */
    fun clearDeletedState() {
        _uiState.value = _uiState.value.copy(isDeleted = false)
    }
}
