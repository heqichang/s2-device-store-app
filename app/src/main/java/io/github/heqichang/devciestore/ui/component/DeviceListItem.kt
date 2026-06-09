package io.github.heqichang.devciestore.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.heqichang.devciestore.data.entity.Device
import io.github.heqichang.devciestore.ui.theme.DevcieStoreTheme

/**
 * 设备列表项组件
 *
 * @param device 设备数据
 * @param onClick 点击事件回调
 * @param modifier 修饰符
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeviceListItem(
    device: Device,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isOut = device.outDate != null

    Card(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = device.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(8.dp))

                StatusTag(
                    text = if (isOut) "出库" else "在库",
                    isOut = isOut
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = device.code,
                style = MaterialTheme.typography.bodyMedium,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "使用人：${device.user ?: "未分配"}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * 状态标签组件
 *
 * @param text 标签文本
 * @param isOut 是否为出库状态
 * @param modifier 修饰符
 */
@Composable
private fun StatusTag(
    text: String,
    isOut: Boolean,
    modifier: Modifier = Modifier
) {
    val backgroundColor = if (isOut) {
        Color(0xFFFFF3E0)
    } else {
        Color(0xFFE8F5E9)
    }

    val contentColor = if (isOut) {
        Color(0xFFE65100)
    } else {
        Color(0xFF2E7D32)
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(4.dp),
        color = backgroundColor
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun DeviceListItemInStockPreview() {
    DevcieStoreTheme {
        DeviceListItem(
            device = Device(
                id = 1,
                name = "MacBook Pro 14",
                code = "DEV-2024-0001",
                user = "张三",
                outDate = null
            ),
            onClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun DeviceListItemOutStockPreview() {
    DevcieStoreTheme {
        DeviceListItem(
            device = Device(
                id = 2,
                name = "iPhone 15 Pro",
                code = "DEV-2024-0002",
                user = "李四",
                outDate = System.currentTimeMillis()
            ),
            onClick = {}
        )
    }
}
