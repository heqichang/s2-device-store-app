package io.github.heqichang.devciestore.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import io.github.heqichang.devciestore.data.converter.Converters
import io.github.heqichang.devciestore.data.dao.DeviceDao
import io.github.heqichang.devciestore.data.entity.Device

@Database(entities = [Device::class], version = 2)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun deviceDao(): DeviceDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE devices ADD COLUMN status TEXT NOT NULL DEFAULT '正常'")
            }
        }
    }
}
