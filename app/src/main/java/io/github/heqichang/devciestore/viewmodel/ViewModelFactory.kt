package io.github.heqichang.devciestore.viewmodel

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras

/**
 * 自定义 ViewModel 工厂
 * 用于创建需要 Application Context 参数的 ViewModel
 */
class ViewModelFactory(private val application: Application) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        return when {
            modelClass.isAssignableFrom(DeviceListViewModel::class.java) -> {
                DeviceListViewModel(application) as T
            }

            modelClass.isAssignableFrom(DeviceDetailViewModel::class.java) -> {
                DeviceDetailViewModel(application) as T
            }

            modelClass.isAssignableFrom(DeviceEditViewModel::class.java) -> {
                DeviceEditViewModel(application) as T
            }

            else -> {
                throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
            }
        }
    }
}
