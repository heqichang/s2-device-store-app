package io.github.heqichang.devciestore.ui.screen

import android.Manifest
import android.app.Application
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import io.github.heqichang.devciestore.R
import io.github.heqichang.devciestore.ui.component.DeviceForm
import io.github.heqichang.devciestore.ui.component.DeviceFormData
import io.github.heqichang.devciestore.ui.theme.DevcieStoreTheme
import io.github.heqichang.devciestore.util.ImagePicker
import io.github.heqichang.devciestore.viewmodel.DeviceEditViewModel
import io.github.heqichang.devciestore.viewmodel.ViewModelFactory
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeviceEditScreen(
    deviceId: Long,
    navController: NavController,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val application = context.applicationContext as Application

    val viewModel: DeviceEditViewModel = viewModel(
        factory = ViewModelFactory(application)
    )

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var photoUri by remember { mutableStateOf<Uri?>(null) }
    var photoFile by remember { mutableStateOf<File?>(null) }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && photoFile != null) {
            val compressedFile = ImagePicker.compressImage(photoFile!!)
            val imagePath = compressedFile?.absolutePath ?: photoFile!!.absolutePath
            viewModel.updateImagePath(imagePath)
        } else {
            photoFile?.let {
                if (it.exists()) {
                    it.delete()
                }
            }
        }
    }

    val pickImageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        uri?.let {
            val imagePath = ImagePicker.copyImageToPrivateDir(context, it)
            if (imagePath != null) {
                viewModel.updateImagePath(imagePath)
            } else {
                Toast.makeText(context, "图片选择失败", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun launchCamera(file: File?, uri: Uri?) {
        if (file != null && uri != null) {
            takePictureLauncher.launch(uri)
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            launchCamera(photoFile, photoUri)
        } else {
            Toast.makeText(context, "需要相机权限才能拍照", Toast.LENGTH_SHORT).show()
        }
    }

    fun onTakePhotoClick() {
        val file = ImagePicker.createImageFile(context)
        val uri = ImagePicker.getImageUri(context, file)
        photoFile = file
        photoUri = uri

        val permission = Manifest.permission.CAMERA
        val permissionCheck = ContextCompat.checkSelfPermission(context, permission)
        if (permissionCheck == android.content.pm.PackageManager.PERMISSION_GRANTED) {
            launchCamera(file, uri)
        } else {
            cameraPermissionLauncher.launch(permission)
        }
    }

    fun onPickFromGalleryClick() {
        pickImageLauncher.launch(
            androidx.activity.result.PickVisualMediaRequest(
                ActivityResultContracts.PickVisualMedia.ImageOnly
            )
        )
    }

    fun onDeleteImageClick() {
        viewModel.updateImagePath(null)
    }

    LaunchedEffect(deviceId) {
        viewModel.loadDevice(deviceId)
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.clearError()
        }
    }

    LaunchedEffect(uiState.saveSuccess) {
        if (uiState.saveSuccess) {
            Toast.makeText(context, "保存成功", Toast.LENGTH_SHORT).show()
            navController.popBackStack()
            viewModel.clearSaveSuccess()
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(text = stringResource(R.string.device_edit))
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "返回"
                        )
                    }
                }
            )
        },
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                uiState.isLoading && uiState.name.isEmpty() -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                uiState.errorMessage != null && uiState.name.isEmpty() -> {
                    ErrorState(
                        message = uiState.errorMessage ?: "加载失败",
                        onRetry = { viewModel.loadDevice(deviceId) },
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                else -> {
                    DeviceForm(
                        formData = DeviceFormData(
                            name = uiState.name,
                            code = uiState.code,
                            purchaseDate = uiState.purchaseDate,
                            scrapYears = uiState.scrapYears,
                            user = uiState.user,
                            inDate = uiState.inDate,
                            outDate = uiState.outDate,
                            imagePath = uiState.imagePath,
                            remark = uiState.remark,
                            nameError = uiState.nameError,
                            scrapYearsError = uiState.scrapYearsError
                        ),
                        onNameChange = viewModel::updateName,
                        onPurchaseDateChange = viewModel::updatePurchaseDate,
                        onScrapYearsChange = viewModel::updateScrapYears,
                        onUserChange = viewModel::updateUser,
                        onInDateChange = viewModel::updateInDate,
                        onOutDateChange = viewModel::updateOutDate,
                        onRemarkChange = viewModel::updateRemark,
                        onSaveClick = { viewModel.saveDevice() },
                        isSaving = uiState.isLoading,
                        isCodeReadOnly = true,
                        onTakePhotoClick = ::onTakePhotoClick,
                        onPickFromGalleryClick = ::onPickFromGalleryClick,
                        onDeleteImageClick = ::onDeleteImageClick
                    )
                }
            }
        }
    }
}

@Composable
private fun ErrorState(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.error
        )
        TextButton(onClick = onRetry) {
            Text(text = "重试")
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DeviceEditScreenPreview() {
    DevcieStoreTheme {
        DeviceEditScreen(
            deviceId = 1L,
            navController = rememberNavController()
        )
    }
}
