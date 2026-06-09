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
import io.github.heqichang.devciestore.data.entity.DeviceStatus
import io.github.heqichang.devciestore.data.entity.getDisplayStatus
import io.github.heqichang.devciestore.data.entity.isOverdueForScrapping
import io.github.heqichang.devciestore.ui.theme.DevcieStoreTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeviceListItem(
    device: Device,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isOut = device.outDate != null
    val displayStatus = device.getDisplayStatus()
    val isOverdue = device.isOverdueForScrapping()

    Card(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = if (isOverdue) {
            CardDefaults.cardColors(
                containerColor = Color(0xFFFFF8E1)
            )
        } else {
            CardDefaults.cardColors()
        }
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

                DeviceStatusTag(
                    status = displayStatus,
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

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "使用人：${device.user ?: "未分配"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )

                if (isOut) {
                    Spacer(modifier = Modifier.width(8.dp))

                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = Color(0xFFFFF3E0)
                    ) {
                        Text(
                            text = "出库",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFE65100),
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            if (isOverdue) {
                Spacer(modifier = Modifier.height(8.dp))

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color(0xFFFFEBEE)
                ) {
                    Text(
                        text = "⚠ 已超过报废年限，请及时处理",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFC62828),
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DeviceStatusTag(
    status: String,
    isOut: Boolean,
    modifier: Modifier = Modifier
) {
    val (backgroundColor, contentColor) = when (status) {
        DeviceStatus.SCRAPPED -> Color(0xFFFFEBEE) to Color(0xFFC62828)
        "待报废" -> Color(0xFFFFF3E0) to Color(0xFFE65100)
        else -> Color(0xFFE8F5E9) to Color(0xFF2E7D32)
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(4.dp),
        color = backgroundColor
    ) {
        Text(
            text = status,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun DeviceListItemNormalPreview() {
    DevcieStoreTheme {
        DeviceListItem(
            device = Device(
                id = 1,
                name = "MacBook Pro 14",
                code = "TSG12345678",
                user = "张三",
                outDate = null,
                status = DeviceStatus.NORMAL
            ),
            onClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun DeviceListItemScrappedPreview() {
    DevcieStoreTheme {
        DeviceListItem(
            device = Device(
                id = 2,
                name = "iPhone 15 Pro",
                code = "TSG87654321",
                user = "李四",
                outDate = null,
                status = DeviceStatus.SCRAPPED
            ),
            onClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun DeviceListItemOverduePreview() {
    DevcieStoreTheme {
        DeviceListItem(
            device = Device(
                id = 3,
                name = "旧打印机",
                code = "TSG11111111",
                user = "王五",
                purchaseDate = System.currentTimeMillis() - 6L * 365 * 24 * 60 * 60 * 1000,
                scrapYears = 5,
                status = DeviceStatus.NORMAL
            ),
            onClick = {}
        )
    }
}
