package com.example.arogyaai.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.arogyaai.data.local.dao.ExerciseLogDao
import com.example.arogyaai.data.local.dao.FoodLogDao
import com.example.arogyaai.data.local.dao.StepLogDao
import com.example.arogyaai.data.local.dao.WaterLogDao
import com.example.arogyaai.data.local.entity.ExerciseLog
import com.example.arogyaai.data.local.entity.FoodLog
import com.example.arogyaai.data.local.entity.StepLog
import com.example.arogyaai.data.local.entity.WaterLog

@Database(entities = [FoodLog::class, WaterLog::class, ExerciseLog::class, StepLog::class], version = 3, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun foodLogDao(): FoodLogDao
    abstract fun waterLogDao(): WaterLogDao
    abstract fun exerciseLogDao(): ExerciseLogDao
    abstract fun stepLogDao(): StepLogDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "arogya_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
