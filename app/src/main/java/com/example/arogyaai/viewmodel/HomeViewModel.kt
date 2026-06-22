package com.example.arogyaai.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.arogyaai.data.NutritionData
import com.example.arogyaai.data.UserPreferences
import com.example.arogyaai.data.repository.FoodRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class HomeViewModel(
    private val repository: FoodRepository,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _selectedDate = MutableStateFlow(System.currentTimeMillis())
    val selectedDate: StateFlow<Long> = _selectedDate.asStateFlow()

    private val _dailyNutrition = MutableStateFlow(NutritionData())
    val dailyNutrition: StateFlow<NutritionData> = _dailyNutrition.asStateFlow()

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val foodLogs = _selectedDate
        .flatMapLatest { date -> repository.getLogsForDay(date) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val totalWater = _selectedDate
        .flatMapLatest { date -> repository.getWaterForDay(date) }
        .map { it ?: 0 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val caloriesBurned = _selectedDate
        .flatMapLatest { date -> repository.getCaloriesBurnedForDay(date) }
        .map { it ?: 0 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val totalSteps = _selectedDate
        .flatMapLatest { date -> repository.getStepsForDay(date) }
        .map { it ?: 0 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    init {
        viewModelScope.launch {
            foodLogs.collect { logs ->
                val total = logs.fold(NutritionData()) { acc, log ->
                    acc.copy(
                        calories = acc.calories + log.calories,
                        protein = acc.protein + log.protein,
                        carbs = acc.carbs + log.carbs,
                        fat = acc.fat + log.fat,
                        fiber = acc.fiber + log.fiber,
                        iron = acc.iron + log.iron
                    )
                }
                _dailyNutrition.value = total
            }
        }
    }

    fun setSelectedDate(timestamp: Long) {
        _selectedDate.value = timestamp
    }

    val calorieGoal = userPreferences.calorieGoal
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 2000)

    val proteinGoal = userPreferences.proteinGoal
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 150)

    val carbsGoal = userPreferences.carbsGoal
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 250)

    val fatGoal = userPreferences.fatGoal
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 70)

    val stepGoal = userPreferences.stepGoal
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 6000)

    fun addNutrition(data: NutritionData) {
        viewModelScope.launch {
            repository.insert(data, _selectedDate.value)
        }
    }
    
    fun deleteLog(foodLog: com.example.arogyaai.data.local.entity.FoodLog) {
        viewModelScope.launch {
            repository.delete(foodLog)
        }
    }

    fun addWater(amountMl: Int) {
        viewModelScope.launch {
            repository.addWater(amountMl, _selectedDate.value)
        }
    }

    fun addExercise(name: String, calories: Int, duration: Int) {
        viewModelScope.launch {
            repository.addExercise(name, calories, duration, _selectedDate.value)
        }
    }
}
