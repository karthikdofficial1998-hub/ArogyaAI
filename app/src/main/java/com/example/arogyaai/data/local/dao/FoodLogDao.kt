package com.example.arogyaai.data.local.dao

import androidx.room.*
import com.example.arogyaai.data.local.entity.FoodLog
import kotlinx.coroutines.flow.Flow

@Dao
interface FoodLogDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFoodLog(foodLog: FoodLog)

    @Query("SELECT * FROM food_logs ORDER BY timestamp DESC")
    fun getAllFoodLogs(): Flow<List<FoodLog>>

    @Query("SELECT * FROM food_logs WHERE timestamp >= :startTime AND timestamp <= :endTime ORDER BY CASE mealType WHEN 'Breakfast' THEN 1 WHEN 'Lunch' THEN 2 WHEN 'Dinner' THEN 3 ELSE 4 END ASC, timestamp DESC")
    fun getFoodLogsForRange(startTime: Long, endTime: Long): Flow<List<FoodLog>>

    @Delete
    suspend fun deleteFoodLog(foodLog: FoodLog)
}
