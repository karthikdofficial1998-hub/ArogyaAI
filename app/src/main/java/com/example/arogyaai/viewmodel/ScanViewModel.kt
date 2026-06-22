package com.example.arogyaai.viewmodel

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.arogyaai.data.NutritionData
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject

class ScanViewModel : ViewModel() {

    private val _uiState = MutableStateFlow<ScanUiState>(ScanUiState.Idle)
    val uiState: StateFlow<ScanUiState> = _uiState

    // Using "gemini-2.5-flash" as it is the most stable and widely supported identifier
    private val generativeModel = GenerativeModel(
        modelName = "gemini-1.5-flash",
        apiKey = "" // ADD_YOUR_API_KEY_HERE
    )

    fun analyzeFood(bitmap: Bitmap) {
        if (_uiState.value is ScanUiState.Loading) return
        
        _uiState.value = ScanUiState.Loading
        
        viewModelScope.launch {
            try {
                Log.d("ScanViewModel", "Starting food analysis request...")
                val prompt = """
                    Identify the food in this image.
                    Return the nutritional information in JSON format with the following keys:
                    "foodName", "servingSize", "calories", "protein", "carbs", "fat", "fiber", "iron", "calcium", "sugars".
                    "foodName" should be the name of the food.
                    "servingSize" should be a string like "1 plate (350 g)" or "1 serving".
                    All other values should be integers representing approximate values per serving.
                    Return ONLY the JSON.
                """.trimIndent()

                val inputContent = content {
                    image(bitmap)
                    text(prompt)
                }

                val response = generativeModel.generateContent(inputContent)
                val responseText = response.text ?: ""
                Log.d("ScanViewModel", "AI Response Received: $responseText")
                
                // Robust JSON extraction: handles markdown blocks or raw JSON
                val jsonString = if (responseText.contains("```json")) {
                    responseText.substringAfter("```json").substringBefore("```").trim()
                } else if (responseText.contains("```")) {
                    responseText.substringAfter("```").substringBefore("```").trim()
                } else {
                    responseText.trim()
                }

                try {
                    val json = JSONObject(jsonString)
                    val nutritionData = NutritionData(
                        foodName = json.optString("foodName", "Unknown Food"),
                        servingSize = json.optString("servingSize", "1 serving"),
                        calories = json.optInt("calories", 0),
                        protein = json.optInt("protein", 0),
                        carbs = json.optInt("carbs", 0),
                        fat = json.optInt("fat", 0),
                        fiber = json.optInt("fiber", 0),
                        iron = json.optInt("iron", 0),
                        calcium = json.optInt("calcium", 0),
                        sugars = json.optInt("sugars", 0)
                    )
                    Log.i("ScanViewModel", "Successfully parsed nutrition for: ${nutritionData.foodName}")
                    _uiState.value = ScanUiState.Success(nutritionData)
                } catch (e: Exception) {
                    Log.e("ScanViewModel", "JSON Parsing Error. Raw string: $jsonString", e)
                    _uiState.value = ScanUiState.Error("Failed to interpret nutritional data. Please try again.")
                }
            } catch (e: Exception) {
                // Log the full exception. 404s often appear as ServerException or ResponseException
                Log.e("ScanViewModel", "Gemini API Request Failed: ${e.message}", e)
                val errorMessage = when {
                    e.message?.contains("404") == true -> "Model not found (404). Checking API configuration..."
                    e.message?.contains("403") == true -> "API Key error (403). Please verify your credentials."
                    else -> e.localizedMessage ?: "Network error occurred. Please check your connection."
                }
                _uiState.value = ScanUiState.Error(errorMessage)
            }
        }
    }
    
    fun resetState() {
        _uiState.value = ScanUiState.Idle
    }
}

sealed class ScanUiState {
    object Idle : ScanUiState()
    object Loading : ScanUiState()
    data class Success(val nutritionData: NutritionData) : ScanUiState()
    data class Error(val message: String) : ScanUiState()
}
