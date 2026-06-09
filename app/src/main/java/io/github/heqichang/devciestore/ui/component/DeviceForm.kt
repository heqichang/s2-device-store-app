package io.github.heqichang.devciestore.ui.component

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Surface
import androidx.compose.ui.graphics.Color
import io.github.heqichang.devciestore.data.entity.DeviceStatus
import io.github.heqichang.devciestore.ui.theme.DevcieStoreTheme

/**
 * 设备表单数据
 */
data class DeviceFormData(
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
    val nameError: String? = null,
    val scrapYearsError: String? = null
)

/**
 * 设备表单组件
 * 包含设备新增和编辑的所有表单字段
 *
 * @param formData 表单数据
 * @param onNameChange 名称变化回调
 * @param onPurchaseDateChange 购入日期变化回调
 * @param onScrapYearsChange 报废年限变化回调
 * @param onUserChange 使用人变化回调
 * @param onInDateChange 入库日期变化回调
 * @param onOutDateChange 出库日期变化回调
 * @param onRemarkChange 备注变化回调
 * @param onSaveClick 保存按钮点击回调
 * @param isSaving 是否正在保存
 * @param modifier 修饰符
 * @param isCodeReadOnly 识别码是否只读
 * @param onTakePhotoClick 拍照按钮点击回调
 * @param onPickFromGalleryClick 从相册选择按钮点击回调
 * @param onDeleteImageClick 删除图片按钮点击回调
 */
@Composable
fun DeviceForm(
    formData: DeviceFormData,
    onNameChange: (String) -> Unit,
    onPurchaseDateChange: (Long?) -> Unit,
    onScrapYearsChange: (Int?) -> Unit,
    onUserChange: (String?) -> Unit,
    onInDateChange: (Long?) -> Unit,
    onOutDateChange: (Long?) -> Unit,
    onStatusChange: (String) -> Unit = {},
    onRemarkChange: (String?) -> Unit,
    onSaveClick: () -> Unit,
    isSaving: Boolean,
    modifier: Modifier = Modifier,
    isCodeReadOnly: Boolean = true,
    onTakePhotoClick: () -> Unit = {},
    onPickFromGalleryClick: () -> Unit = {},
    onDeleteImageClick: () -> Unit = {}
) {
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        FormField(
            label = "设备名称",
            value = formData.name,
            onValueChange = onNameChange,
            placeholder = "请输入设备名称",
            error = formData.nameError
        )

        CodeField(
            code = formData.code,
            isReadOnly = isCodeReadOnly,
            onCopyClick = { code ->
                copyToClipboard(context, code)
                Toast.makeText(context, "识别码已复制", Toast.LENGTH_SHORT).show()
            }
        )

        DatePickerField(
            label = "购入日期",
            selectedDate = formData.purchaseDate,
            onDateSelected = onPurchaseDateChange
        )

        FormField(
            label = "报废年限",
            value = formData.scrapYears?.toString() ?: "",
            onValueChange = { value ->
                val years = value.toIntOrNull()
                if (value.isBlank()) {
                    onScrapYearsChange(null)
                } else if (years != null && years in 1..20) {
                    onScrapYearsChange(years)
                } else if (years != null) {
                    onScrapYearsChange(years)
                }
            },
            placeholder = "请输入1-20年",
            error = formData.scrapYearsError,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        FormField(
            label = "使用人",
            value = formData.user ?: "",
            onValueChange = { onUserChange(it.ifBlank { null }) },
            placeholder = "请输入使用人"
        )

        DatePickerField(
            label = "入库日期",
            selectedDate = formData.inDate,
            onDateSelected = onInDateChange
        )

        DatePickerField(
            label = "出库日期",
            selectedDate = formData.outDate,
            onDateSelected = onOutDateChange
        )

        StatusField(
            selectedStatus = formData.status,
            onStatusChange = onStatusChange
        )

        ImagePickerField(
            imagePath = formData.imagePath,
            onTakePhotoClick = onTakePhotoClick,
            onPickFromGalleryClick = onPickFromGalleryClick,
            onDeleteImageClick = onDeleteImageClick
        )

        RemarkField(
            remark = formData.remark,
            onRemarkChange = onRemarkChange
        )

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = onSaveClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            enabled = !isSaving
        ) {
            if (isSaving) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.dp
                )
            } else {
                Text(text = "保存")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

/**
 * 识别码字段组件
 */
@Composable
private fun CodeField(
    code: String,
    isReadOnly: Boolean,
    onCopyClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = "识别码",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = code,
            onValueChange = {},
            modifier = Modifier.fillMaxWidth(),
            readOnly = true,
            textStyle = androidx.compose.ui.text.TextStyle(
                fontFamily = FontFamily.Monospace
            ),
            trailingIcon = {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { onCopyClick(code) }) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "复制"
                        )
                    }
                }
            }
        )
    }
}

/**
 * 备注字段组件
 */
@Composable
private fun RemarkField(
    remark: String?,
    onRemarkChange: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = "备注",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = remark ?: "",
            onValueChange = { onRemarkChange(it.ifBlank { null }) },
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp),
            placeholder = {
                Text(text = "请输入备注信息")
            },
            maxLines = 5,
            singleLine = false
        )
    }
}

/**
 * 复制到剪贴板
 */
private fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val clip = ClipData.newPlainText("设备识别码", text)
    clipboard.setPrimaryClip(clip)
}

@Composable
private fun StatusField(
    selectedStatus: String,
    onStatusChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "设备状态",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DeviceStatus.ALL.forEach { status ->
                val isSelected = selectedStatus == status
                val bgColor: Color
                val contentColor: Color
                when (status) {
                    DeviceStatus.SCRAPPED -> {
                        if (isSelected) {
                            bgColor = Color(0xFFFFEBEE)
                            contentColor = Color(0xFFC62828)
                        } else {
                            bgColor = MaterialTheme.colorScheme.surfaceVariant
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    }
                    else -> {
                        if (isSelected) {
                            bgColor = Color(0xFFE8F5E9)
                            contentColor = Color(0xFF2E7D32)
                        } else {
                            bgColor = MaterialTheme.colorScheme.surfaceVariant
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    }
                }

                Surface(
                    onClick = { onStatusChange(status) },
                    shape = RoundedCornerShape(8.dp),
                    color = bgColor,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = status,
                        style = MaterialTheme.typography.bodyMedium,
                        color = contentColor,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp, horizontal = 16.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DeviceFormPreview() {
    DevcieStoreTheme {
        DeviceForm(
            formData = DeviceFormData(
                name = "MacBook Pro 14",
                code = "TSG12345678",
                scrapYears = 5,
                user = "张三"
            ),
            onNameChange = {},
            onPurchaseDateChange = {},
            onScrapYearsChange = {},
            onUserChange = {},
            onInDateChange = {},
            onOutDateChange = {},
            onRemarkChange = {},
            onSaveClick = {},
            isSaving = false
        )
    }
}
