package com.example.arogyaai.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "food_logs")
data class FoodLog(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val foodName: String,
    val calories: Int,
    val protein: Int,
    val carbs: Int,
    val fat: Int,
    val fiber: Int,
    val iron: Int,
    val calcium: Int = 0,
    val sugars: Int = 0,
    val servingSize: String = "1 plate",
    val mealType: String = "Snack",
    val timestamp: Long = System.currentTimeMillis()
)
