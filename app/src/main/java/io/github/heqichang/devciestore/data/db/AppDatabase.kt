package io.github.heqichang.devciestore.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import io.github.heqichang.devciestore.data.converter.Converters
import io.github.heqichang.devciestore.data.dao.DeviceDao
import io.github.heqichang.devciestore.data.entity.Device

@Database(entities = [Device::class], version = 1)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun deviceDao(): DeviceDao
}
