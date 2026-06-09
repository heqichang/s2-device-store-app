package io.github.heqichang.devciestore.ui.component

import android.app.DatePickerDialog
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.heqichang.devciestore.ui.theme.DevcieStoreTheme
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * 日期选择器组件
 * 点击弹出日期选择对话框，显示已选日期或"请选择"，支持清除日期
 *
 * @param label 标签文本
 * @param selectedDate 选中的日期时间戳
 * @param onDateSelected 日期选中回调
 * @param modifier 修饰符
 */
@Composable
fun DatePickerField(
    label: String,
    selectedDate: Long?,
    onDateSelected: (Long?) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val dateFormat = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()) }

    val calendar = remember { Calendar.getInstance() }

    val showDatePicker = {
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        if (selectedDate != null) {
            calendar.timeInMillis = selectedDate
        }

        val datePickerDialog = DatePickerDialog(
            context,
            { _, selectedYear, selectedMonth, selectedDayOfMonth ->
                val selectedCalendar = Calendar.getInstance().apply {
                    set(Calendar.YEAR, selectedYear)
                    set(Calendar.MONTH, selectedMonth)
                    set(Calendar.DAY_OF_MONTH, selectedDayOfMonth)
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                onDateSelected(selectedCalendar.timeInMillis)
            },
            if (selectedDate != null) {
                Calendar.getInstance().apply { timeInMillis = selectedDate }.get(Calendar.YEAR)
            } else {
                year
            },
            if (selectedDate != null) {
                Calendar.getInstance().apply { timeInMillis = selectedDate }.get(Calendar.MONTH)
            } else {
                month
            },
            if (selectedDate != null) {
                Calendar.getInstance().apply { timeInMillis = selectedDate }.get(Calendar.DAY_OF_MONTH)
            } else {
                day
            }
        )

        datePickerDialog.show()
    }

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
            value = selectedDate?.let { dateFormat.format(Date(it)) } ?: "",
            onValueChange = {},
            modifier = Modifier
                .fillMaxWidth()
                .clickable { showDatePicker() },
            placeholder = {
                Text(text = "请选择")
            },
            readOnly = true,
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.CalendarToday,
                    contentDescription = null
                )
            },
            trailingIcon = {
                if (selectedDate != null) {
                    IconButton(onClick = { onDateSelected(null) }) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = "清除日期"
                        )
                    }
                }
            },
            enabled = false
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun DatePickerFieldEmptyPreview() {
    DevcieStoreTheme {
        DatePickerField(
            label = "购入日期",
            selectedDate = null,
            onDateSelected = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun DatePickerFieldWithDatePreview() {
    DevcieStoreTheme {
        DatePickerField(
            label = "购入日期",
            selectedDate = System.currentTimeMillis(),
            onDateSelected = {}
        )
    }
}
