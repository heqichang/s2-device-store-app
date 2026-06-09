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

    @ColumnInfo(name = "image_path")
    val imagePath: String? = null,

    @ColumnInfo(name = "remark")
    val remark: String? = null,

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis()
)
