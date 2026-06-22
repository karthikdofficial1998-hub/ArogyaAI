package com.example.arogyaai

import android.app.Application
import com.example.arogyaai.data.UserPreferences
import com.example.arogyaai.data.local.AppDatabase
import com.example.arogyaai.data.repository.FoodRepository

class ArogyaApplication : Application() {
    val database by lazy { AppDatabase.getDatabase(this) }
    val userPreferences by lazy { UserPreferences(this) }
    val repository by lazy { 
        FoodRepository(
            database.foodLogDao(),
            database.waterLogDao(),
            database.exerciseLogDao(),
            database.stepLogDao()
        ) 
    }
}
