package com.example.waterreminder.data.storage.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.waterreminder.data.storage.entity.WaterRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface WaterDao {
    @Insert
    suspend fun insertRecord(record: WaterRecord)

    @Query("SELECT * FROM water_records WHERE username = :username ORDER BY timestamp DESC")
    fun getAllRecords(username: String): Flow<List<WaterRecord>>

    @Query("SELECT * FROM water_records WHERE username = :username AND timestamp >= :startOfDay ORDER BY timestamp DESC")
    fun getTodayRecords(username: String, startOfDay: Long): Flow<List<WaterRecord>>

    @Query("SELECT * FROM water_records WHERE username = :username AND timestamp >= :since ORDER BY timestamp ASC")
    fun getRecordsSince(username: String, since: Long): Flow<List<WaterRecord>>

    @Query("SELECT * FROM water_records WHERE username = :username AND timestamp >= :dayStart AND timestamp < :dayEnd ORDER BY timestamp DESC")
    fun getRecordsForDay(username: String, dayStart: Long, dayEnd: Long): Flow<List<WaterRecord>>

    @Query("DELETE FROM water_records WHERE username = :username")
    suspend fun deleteAllRecords(username: String)
}
