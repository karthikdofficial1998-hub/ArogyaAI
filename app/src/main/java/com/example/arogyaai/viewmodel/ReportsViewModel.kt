package com.example.arogyaai.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.arogyaai.data.repository.FoodRepository
import kotlinx.coroutines.flow.*
import java.util.*

class ReportsViewModel(private val repository: FoodRepository) : ViewModel() {

    private val _weeklyStats = MutableStateFlow<List<DailySummary>>(emptyList())
    val weeklyStats: StateFlow<List<DailySummary>> = _weeklyStats.asStateFlow()

    init {
        loadWeeklyData()
    }

    private fun loadWeeklyData() {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        
        // Move to Monday of current week
        calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        
        val days = mutableListOf<Long>()
        for (i in 0 until 7) {
            days.add(calendar.timeInMillis)
            calendar.add(Calendar.DAY_OF_YEAR, 1)
        }

        val dailyFlows = days.map { timestamp ->
            combine(
                repository.getLogsForDay(timestamp),
                repository.getStepsForDay(timestamp).map { it ?: 0 }
            ) { logs, steps ->
                DailySummary(
                    timestamp = timestamp,
                    calories = logs.sumOf { it.calories },
                    steps = steps
                )
            }
        }

        combine(dailyFlows) { it.toList() }
            .onEach { _weeklyStats.value = it }
            .launchIn(viewModelScope)
    }
}

data class DailySummary(
    val timestamp: Long,
    val calories: Int,
    val steps: Int
)
