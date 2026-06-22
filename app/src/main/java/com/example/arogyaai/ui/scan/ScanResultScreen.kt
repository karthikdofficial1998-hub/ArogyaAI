package com.example.arogyaai.ui.scan

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import com.example.arogyaai.ui.theme.ArogyaAITheme
import com.example.arogyaai.data.NutritionData
import com.example.arogyaai.viewmodel.ScanUiState
import com.example.arogyaai.viewmodel.ScanViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScanResultScreen(
    bitmap: Bitmap?,
    viewModel: ScanViewModel,
    onAddClick: (NutritionData) -> Unit,
    onBackClick: () -> Unit
) {

    val uiState by viewModel.uiState.collectAsState()
    var selectedMealType by remember { mutableStateOf("Breakfast") }

    LaunchedEffect(bitmap) {
        if (bitmap != null) {
            viewModel.analyzeFood(bitmap)
        }
    }

    ScanResultScreenContent(
        bitmap = bitmap,
        uiState = uiState,
        selectedMealType = selectedMealType,
        onMealTypeChange = { selectedMealType = it },
        onAddClick = { data ->
            onAddClick(data.copy(mealType = selectedMealType))
        },
        onBackClick = onBackClick,
        onRetryClick = {
            if (bitmap != null) {
                viewModel.analyzeFood(bitmap)
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ScanResultScreenContent(
    bitmap: Bitmap?,
    uiState: ScanUiState,
    selectedMealType: String = "Breakfast",
    onMealTypeChange: (String) -> Unit = {},
    onAddClick: (NutritionData) -> Unit,
    onBackClick: () -> Unit,
    onRetryClick: () -> Unit
) {
    var internalMealType by remember(selectedMealType) { mutableStateOf(selectedMealType) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text("Nutrition Details", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    Spacer(modifier = Modifier.width(48.dp)) // To balance the back button
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        bottomBar = {
            if (uiState is ScanUiState.Success) {
                Box(modifier = Modifier.padding(24.dp).navigationBarsPadding()) {
                    Button(
                        onClick = { onAddClick(uiState.nutritionData) },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("Add To Today", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        },
        containerColor = Color.White
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (bitmap != null) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = "Food Image",
                        modifier = Modifier
                            .size(100.dp)
                            .clip(RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.Crop
                    )
                    
                    Spacer(modifier = Modifier.width(16.dp))
                    
                    if (uiState is ScanUiState.Success) {
                        Column {
                            Text(
                                text = uiState.nutritionData.foodName,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )
                            Text(
                                text = uiState.nutritionData.servingSize,
                                fontSize = 14.sp,
                                color = Color.Gray
                            )
                        }
                    }
                }

                if (uiState is ScanUiState.Success) {
                    Text(
                        text = "Meal Type",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                    )
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val mealTypes = listOf("Breakfast", "Lunch", "Dinner", "Snack")
                        mealTypes.forEach { type ->
                            FilterChip(
                                selected = internalMealType == type,
                                onClick = { 
                                    internalMealType = type
                                    onMealTypeChange(type) 
                                },
                                label = { Text(type) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(0xFF4CAF50),
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                when (val state = uiState) {
                    is ScanUiState.Loading -> {
                        Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = Color(0xFF4CAF50))
                        }
                    }

                    is ScanUiState.Success -> {
                        val n = state.nutritionData
                        NutritionRow(Icons.Default.Whatshot, "Calories", "${n.calories} kcal", Color(0xFFFF7043))
                        NutritionRow(Icons.Default.Opacity, "Protein", "${n.protein} g", Color(0xFF42A5F5))
                        NutritionRow(Icons.Default.BakeryDining, "Carbs", "${n.carbs} g", Color(0xFFFFA726))
                        NutritionRow(Icons.Default.WaterDrop, "Fat", "${n.fat} g", Color(0xFFFFD54F))
                        NutritionRow(Icons.Default.Eco, "Fiber", "${n.fiber} g", Color(0xFF66BB6A))
                        NutritionRow(Icons.Default.Science, "Iron", "${n.iron} mg", Color(0xFF26A69A))
                        NutritionRow(Icons.Default.Egg, "Calcium", "${n.calcium} mg", Color(0xFF7986CB))
                        NutritionRow(Icons.Default.Icecream, "Sugars", "${n.sugars} g", Color(0xFFF06292))
                    }

                    is ScanUiState.Error -> {
                        Text(state.message, color = Color.Red)
                        Button(onClick = onRetryClick) { Text("Retry") }
                    }
                    else -> {}
                }
            }
        }
    }
}

@Composable
fun NutritionRow(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String, iconColor: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Text(text = label, fontSize = 16.sp, color = Color.Black, modifier = Modifier.weight(1f))
        Text(text = value, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.Black)
    }
    HorizontalDivider(color = Color(0xFFF5F5F5))
}

@Preview(showBackground = true)
@Composable
fun ScanResultScreenPreview() {
    val dummyBitmap = Bitmap.createBitmap(100, 100, Bitmap.Config.ARGB_8888)
    ArogyaAITheme {
        ScanResultScreenContent(
            bitmap = dummyBitmap,
            uiState = ScanUiState.Success(
                NutritionData(
                    foodName = "Healthy Salad",
                    calories = 250,
                    protein = 10,
                    carbs = 20,
                    fat = 15,
                    fiber = 5,
                    iron = 2
                )
            ),
            onAddClick = {},
            onBackClick = {},
            onRetryClick = {}
        )
    }
}
