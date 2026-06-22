package com.example.arogyaai.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_prefs")

class UserPreferences(private val context: Context) {
    companion object {
        val IS_ONBOARDING_COMPLETED = booleanPreferencesKey("is_onboarding_completed")
        val CALORIE_GOAL = intPreferencesKey("calorie_goal")
        val PROTEIN_GOAL = intPreferencesKey("protein_goal")
        val CARBS_GOAL = intPreferencesKey("carbs_goal")
        val FAT_GOAL = intPreferencesKey("fat_goal")
        val STEP_GOAL = intPreferencesKey("step_goal")
    }

    val calorieGoal: Flow<Int> = context.dataStore.data.map { it[CALORIE_GOAL] ?: 2000 }
    val proteinGoal: Flow<Int> = context.dataStore.data.map { it[PROTEIN_GOAL] ?: 150 }
    val carbsGoal: Flow<Int> = context.dataStore.data.map { it[CARBS_GOAL] ?: 250 }
    val fatGoal: Flow<Int> = context.dataStore.data.map { it[FAT_GOAL] ?: 70 }
    val stepGoal: Flow<Int> = context.dataStore.data.map { it[STEP_GOAL] ?: 6000 }

    suspend fun setGoals(calories: Int, protein: Int, carbs: Int, fat: Int, steps: Int = 6000) {
        context.dataStore.edit { prefs ->
            prefs[CALORIE_GOAL] = calories
            prefs[PROTEIN_GOAL] = protein
            prefs[CARBS_GOAL] = carbs
            prefs[FAT_GOAL] = fat
            prefs[STEP_GOAL] = steps
        }
    }

    val isOnboardingCompleted: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[IS_ONBOARDING_COMPLETED] ?: false
        }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[IS_ONBOARDING_COMPLETED] = completed
        }
    }
}
