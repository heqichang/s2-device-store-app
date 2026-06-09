package io.github.heqichang.devciestore.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import io.github.heqichang.devciestore.data.entity.Device

@Dao
interface DeviceDao {

    @Insert
    suspend fun insert(device: Device): Long

    @Insert
    suspend fun insertAll(devices: List<Device>): List<Long>

    @Update
    suspend fun update(device: Device): Int

    @Delete
    suspend fun delete(device: Device): Int

    @Query("DELETE FROM devices WHERE id = :id")
    suspend fun deleteById(id: Long): Int

    @Query("SELECT * FROM devices WHERE id = :id")
    suspend fun findById(id: Long): Device?

    @Query("SELECT * FROM devices WHERE code = :code")
    suspend fun findByCode(code: String): Device?

    @Query("SELECT * FROM devices ORDER BY created_at DESC")
    suspend fun getAll(): List<Device>

    @Query("SELECT * FROM devices ORDER BY created_at DESC LIMIT :limit OFFSET :offset")
    suspend fun getAllPaged(limit: Int, offset: Int): List<Device>

    @Query("SELECT COUNT(*) FROM devices")
    suspend fun getCount(): Int

    @Query("SELECT * FROM devices WHERE name LIKE '%' || :query || '%' ORDER BY created_at DESC")
    suspend fun searchByName(query: String): List<Device>

    @Query("SELECT EXISTS(SELECT 1 FROM devices WHERE code = :code)")
    suspend fun isCodeExists(code: String): Boolean
}
