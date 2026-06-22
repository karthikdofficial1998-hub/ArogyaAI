package com.example.arogyaai.data

data class NutritionData(
    val foodName: String = "",
    val calories: Int = 0,
    val protein: Int = 0,
    val carbs: Int = 0,
    val fat: Int = 0,
    val fiber: Int = 0,
    val iron: Int = 0,
    val calcium: Int = 0,
    val sugars: Int = 0,
    val servingSize: String = "1 serving",
    val mealType: String = "Snack"
)
