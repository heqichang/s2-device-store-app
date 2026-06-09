package io.github.heqichang.devciestore.data.db

import android.content.Context
import androidx.room.Room

object DatabaseManager {

    @Volatile
    private var INSTANCE: AppDatabase? = null

    fun getDatabase(context: Context): AppDatabase {
        return INSTANCE ?: synchronized(this) {
            val instance = Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "device_store.db"
            )
                .addMigrations(AppDatabase.MIGRATION_1_2)
                .build()
            INSTANCE = instance
            instance
        }
    }
}
