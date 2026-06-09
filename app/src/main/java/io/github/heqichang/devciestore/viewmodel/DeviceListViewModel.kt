package io.github.heqichang.devciestore.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import io.github.heqichang.devciestore.data.db.DatabaseManager
import io.github.heqichang.devciestore.data.entity.Device
import io.github.heqichang.devciestore.data.repository.DeviceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * 设备列表 UI 状态
 */
data class DeviceListUiState(
    val devices: List<Device> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val scannedDeviceId: Long? = null
)

/**
 * 设备列表 ViewModel
 * 管理设备列表页面的状态和业务逻辑
 */
class DeviceListViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: DeviceRepository

    private val _uiState = MutableStateFlow(DeviceListUiState())
    val uiState: StateFlow<DeviceListUiState> = _uiState.asStateFlow()

    init {
        val db = DatabaseManager.getDatabase(application.applicationContext)
        repository = DeviceRepository(db.deviceDao())
        loadDevices()
    }

    /**
     * 加载所有设备
     */
    fun loadDevices() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val devices = repository.getAllDevices()
                _uiState.value = _uiState.value.copy(
                    devices = devices,
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = e.message ?: "加载设备列表失败"
                )
            }
        }
    }

    /**
     * 删除设备
     *
     * @param id 设备 ID
     */
    fun deleteDevice(id: Long) {
        viewModelScope.launch {
            try {
                repository.deleteDeviceById(id)
                loadDevices()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = e.message ?: "删除设备失败"
                )
            }
        }
    }

    /**
     * 搜索设备
     *
     * @param query 搜索关键词
     */
    fun searchDevices(query: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val devices = if (query.isBlank()) {
                    repository.getAllDevices()
                } else {
                    repository.searchDevicesByName(query)
                }
                _uiState.value = _uiState.value.copy(
                    devices = devices,
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = e.message ?: "搜索设备失败"
                )
            }
        }
    }

    /**
     * 刷新列表
     */
    fun refresh() {
        loadDevices()
    }

    /**
     * 清除错误信息
     */
    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    fun searchByCode(code: String) {
        viewModelScope.launch {
            try {
                val device = repository.getDeviceByCode(code)
                if (device != null) {
                    _uiState.value = _uiState.value.copy(scannedDeviceId = device.id)
                } else {
                    _uiState.value = _uiState.value.copy(
                        errorMessage = "未找到识别码为 $code 的设备"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = e.message ?: "搜索设备失败"
                )
            }
        }
    }

    fun clearScannedDevice() {
        _uiState.value = _uiState.value.copy(scannedDeviceId = null)
    }
}
