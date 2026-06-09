package io.github.heqichang.devciestore.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "devices",
    indices = [
        Index(value = ["code"], unique = true)
    ]
)
data class Device(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0,

    @ColumnInfo(name = "name")
    val name: String,

    @ColumnInfo(name = "code")
    val code: String,

    @ColumnInfo(name = "purchase_date")
    val purchaseDate: Long? = null,

    @ColumnInfo(name = "scrap_years")
    val scrapYears: Int? = null,

    @ColumnInfo(name = "user")
    val user: String? = null,

    @ColumnInfo(name = "in_date")
    val inDate: Long? = null,

    @ColumnInfo(name = "out_date")
    val outDate: Long? = null,

    @ColumnInfo(name = "status")
    val status: String = DeviceStatus.NORMAL,

    @ColumnInfo(name = "image_path")
    val imagePath: String? = null,

    @ColumnInfo(name = "remark")
    val remark: String? = null,

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis()
)

object DeviceStatus {
    const val NORMAL = "正常"
    const val SCRAPPED = "报废"

    val ALL = listOf(NORMAL, SCRAPPED)
}

fun Device.isOverdueForScrapping(): Boolean {
    if (status == DeviceStatus.SCRAPPED) return false
    val purchaseDate = this.purchaseDate ?: return false
    val scrapYears = this.scrapYears ?: return false
    val scrapDeadline = purchaseDate + scrapYears.toLong() * 365 * 24 * 60 * 60 * 1000L
    return System.currentTimeMillis() > scrapDeadline
}

fun Device.getDisplayStatus(): String {
    return when {
        status == DeviceStatus.SCRAPPED -> DeviceStatus.SCRAPPED
        isOverdueForScrapping() -> "待报废"
        else -> DeviceStatus.NORMAL
    }
}
