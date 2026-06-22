package com.example.arogyaai.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "step_logs")
data class StepLog(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val steps: Int,
    val timestamp: Long = System.currentTimeMillis()
)
