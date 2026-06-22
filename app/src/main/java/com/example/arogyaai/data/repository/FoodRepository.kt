package com.example.arogyaai.data.repository

import com.example.arogyaai.data.NutritionData
import com.example.arogyaai.data.local.dao.ExerciseLogDao
import com.example.arogyaai.data.local.dao.FoodLogDao
import com.example.arogyaai.data.local.dao.StepLogDao
import com.example.arogyaai.data.local.dao.WaterLogDao
import com.example.arogyaai.data.local.entity.ExerciseLog
import com.example.arogyaai.data.local.entity.FoodLog
import com.example.arogyaai.data.local.entity.StepLog
import com.example.arogyaai.data.local.entity.WaterLog
import kotlinx.coroutines.flow.Flow
import java.util.*

class FoodRepository(
    private val foodLogDao: FoodLogDao,
    private val waterLogDao: WaterLogDao,
    private val exerciseLogDao: ExerciseLogDao,
    private val stepLogDao: StepLogDao
) {

    val allFoodLogs: Flow<List<FoodLog>> = foodLogDao.getAllFoodLogs()

    suspend fun insert(nutritionData: NutritionData, timestamp: Long = System.currentTimeMillis()) {
        val foodLog = FoodLog(
            foodName = nutritionData.foodName,
            calories = nutritionData.calories,
            protein = nutritionData.protein,
            carbs = nutritionData.carbs,
            fat = nutritionData.fat,
            fiber = nutritionData.fiber,
            iron = nutritionData.iron,
            calcium = nutritionData.calcium,
            sugars = nutritionData.sugars,
            servingSize = nutritionData.servingSize,
            mealType = nutritionData.mealType,
            timestamp = timestamp
        )
        foodLogDao.insertFoodLog(foodLog)
    }

    fun getLogsForDay(timestamp: Long): Flow<List<FoodLog>> {
        val calendar = Calendar.getInstance().apply {
            timeInMillis = timestamp
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val startTime = calendar.timeInMillis
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        calendar.set(Calendar.MILLISECOND, 999)
        val endTime = calendar.timeInMillis
        return foodLogDao.getFoodLogsForRange(startTime, endTime)
    }

    suspend fun delete(foodLog: FoodLog) {
        foodLogDao.deleteFoodLog(foodLog)
    }

    // Water methods
    fun getWaterForDay(timestamp: Long): Flow<Int?> {
        val calendar = Calendar.getInstance().apply {
            timeInMillis = timestamp
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val startTime = calendar.timeInMillis
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        calendar.set(Calendar.MILLISECOND, 999)
        val endTime = calendar.timeInMillis
        return waterLogDao.getTotalWaterForRange(startTime, endTime)
    }

    suspend fun addWater(amountMl: Int, timestamp: Long = System.currentTimeMillis()) {
        waterLogDao.insert(WaterLog(amountMl = amountMl, timestamp = timestamp))
    }

    // Exercise methods
    fun getCaloriesBurnedForDay(timestamp: Long): Flow<Int?> {
        val calendar = Calendar.getInstance().apply {
            timeInMillis = timestamp
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val startTime = calendar.timeInMillis
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        calendar.set(Calendar.MILLISECOND, 999)
        val endTime = calendar.timeInMillis
        return exerciseLogDao.getCaloriesBurnedForRange(startTime, endTime)
    }

    suspend fun addExercise(name: String, calories: Int, duration: Int, timestamp: Long = System.currentTimeMillis()) {
        exerciseLogDao.insert(ExerciseLog(exerciseName = name, caloriesBurned = calories, durationMinutes = duration, timestamp = timestamp))
    }

    // Step methods
    fun getStepsForDay(timestamp: Long): Flow<Int?> {
        val calendar = Calendar.getInstance().apply {
            timeInMillis = timestamp
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val startTime = calendar.timeInMillis
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        calendar.set(Calendar.MILLISECOND, 999)
        val endTime = calendar.timeInMillis
        return stepLogDao.getTotalStepsForRange(startTime, endTime)
    }

    suspend fun addSteps(steps: Int, timestamp: Long = System.currentTimeMillis()) {
        stepLogDao.insert(StepLog(steps = steps, timestamp = timestamp))
    }
}
