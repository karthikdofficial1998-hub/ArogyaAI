package com.example.arogyaai.data.local.dao

import androidx.room.*
import com.example.arogyaai.data.local.entity.ExerciseLog
import kotlinx.coroutines.flow.Flow

@Dao
interface ExerciseLogDao {
    @Query("SELECT * FROM exercise_logs ORDER BY timestamp DESC")
    fun getAllLogs(): Flow<List<ExerciseLog>>

    @Query("SELECT SUM(caloriesBurned) FROM exercise_logs WHERE timestamp >= :startTime AND timestamp <= :endTime")
    fun getCaloriesBurnedForRange(startTime: Long, endTime: Long): Flow<Int?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: ExerciseLog)

    @Delete
    suspend fun delete(log: ExerciseLog)
}
