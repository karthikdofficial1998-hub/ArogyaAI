package com.example.arogyaai.data.local.dao

import androidx.room.*
import com.example.arogyaai.data.local.entity.WaterLog
import kotlinx.coroutines.flow.Flow

@Dao
interface WaterLogDao {
    @Query("SELECT * FROM water_logs ORDER BY timestamp DESC")
    fun getAllLogs(): Flow<List<WaterLog>>

    @Query("SELECT SUM(amountMl) FROM water_logs WHERE timestamp >= :startTime AND timestamp <= :endTime")
    fun getTotalWaterForRange(startTime: Long, endTime: Long): Flow<Int?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: WaterLog)

    @Delete
    suspend fun delete(log: WaterLog)
}
