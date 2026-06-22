package com.example.arogyaai.data.local.dao

import androidx.room.*
import com.example.arogyaai.data.local.entity.StepLog
import kotlinx.coroutines.flow.Flow

@Dao
interface StepLogDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(stepLog: StepLog)

    @Query("SELECT SUM(steps) FROM step_logs WHERE timestamp >= :startTime AND timestamp <= :endTime")
    fun getTotalStepsForRange(startTime: Long, endTime: Long): Flow<Int?>

    @Query("DELETE FROM step_logs WHERE timestamp >= :startTime AND timestamp <= :endTime")
    suspend fun deleteStepsForRange(startTime: Long, endTime: Long)
}
