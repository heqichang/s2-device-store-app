package io.github.heqichang.devciestore.ui.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.heqichang.devciestore.ui.theme.DevcieStoreTheme

/**
 * 表单项组件
 * 包含标签和输入框的统一布局，支持错误提示显示
 *
 * @param label 标签文本
 * @param value 输入框值
 * @param onValueChange 值变化回调
 * @param modifier 修饰符
 * @param placeholder 占位符文本
 * @param error 错误提示文本
 * @param singleLine 是否单行
 * @param readOnly 是否只读
 * @param keyboardOptions 键盘选项
 * @param trailingIcon 尾部图标
 */
@Composable
fun FormField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    error: String? = null,
    singleLine: Boolean = true,
    readOnly: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    trailingIcon: @Composable (() -> Unit)? = null
) {
    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = placeholder?.let {
                { Text(text = it) }
            },
            isError = error != null,
            singleLine = singleLine,
            readOnly = readOnly,
            keyboardOptions = keyboardOptions,
            trailingIcon = trailingIcon
        )

        if (error != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = error,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun FormFieldPreview() {
    DevcieStoreTheme {
        FormField(
            label = "设备名称",
            value = "MacBook Pro",
            onValueChange = {},
            placeholder = "请输入设备名称"
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun FormFieldWithErrorPreview() {
    DevcieStoreTheme {
        FormField(
            label = "设备名称",
            value = "",
            onValueChange = {},
            placeholder = "请输入设备名称",
            error = "设备名称不能为空"
        )
    }
}
