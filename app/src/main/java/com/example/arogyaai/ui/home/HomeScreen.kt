package com.example.arogyaai.ui.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.arogyaai.ui.theme.ArogyaAITheme
import com.example.arogyaai.data.NutritionData
import com.example.arogyaai.viewmodel.HomeViewModel

@Composable
fun HomeScreen(
    onScanClick: () -> Unit,
    onReportsClick: () -> Unit,
    onProfileClick: () -> Unit,
    viewModel: HomeViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
) {
    val nutrition by viewModel.dailyNutrition.collectAsState()
    val calorieGoal by viewModel.calorieGoal.collectAsState()
    val proteinGoal by viewModel.proteinGoal.collectAsState()
    val carbsGoal by viewModel.carbsGoal.collectAsState()
    val fatGoal by viewModel.fatGoal.collectAsState()
    val stepGoal by viewModel.stepGoal.collectAsState()
    val foodLogs by viewModel.foodLogs.collectAsState()
    val totalWater by viewModel.totalWater.collectAsState()
    val totalSteps by viewModel.totalSteps.collectAsState()
    val caloriesBurned by viewModel.caloriesBurned.collectAsState()
    val selectedDate by viewModel.selectedDate.collectAsState()

    HomeScreenContent(
        nutrition = nutrition,
        goals = mapOf(
            "calories" to calorieGoal,
            "protein" to proteinGoal,
            "carbs" to carbsGoal,
            "fat" to fatGoal,
            "steps" to stepGoal
        ),
        foodLogs = foodLogs,
        totalWater = totalWater,
        totalSteps = totalSteps,
        caloriesBurned = caloriesBurned,
        selectedDate = selectedDate,
        onDateSelected = { viewModel.setSelectedDate(it) },
        onScanClick = onScanClick,
        onReportsClick = onReportsClick,
        onProfileClick = onProfileClick,
        onDeleteLog = { viewModel.deleteLog(it) },
        onAddWater = { viewModel.addWater(250) },
        onAddExercise = { viewModel.addExercise("Quick Exercise", 100, 15) },
        onAddSteps = { viewModel.addExercise("Walking", 50, 15) } // For now using exercise to simulate steps addition if needed, or we can just leave it as onAddExercise
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreenContent(
    nutrition: NutritionData,
    goals: Map<String, Int>,
    foodLogs: List<com.example.arogyaai.data.local.entity.FoodLog>,
    totalWater: Int,
    totalSteps: Int,
    caloriesBurned: Int,
    selectedDate: Long,
    onDateSelected: (Long) -> Unit,
    onScanClick: () -> Unit,
    onReportsClick: () -> Unit,
    onProfileClick: () -> Unit,
    onDeleteLog: (com.example.arogyaai.data.local.entity.FoodLog) -> Unit,
    onAddWater: () -> Unit,
    onAddExercise: () -> Unit,
    onAddSteps: () -> Unit
) {
    var showDatePicker by remember { mutableStateOf(false) }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = selectedDate
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let {
                        onDateSelected(it)
                    }
                    showDatePicker = false
                }) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Scaffold(
        containerColor = Color.White,
        bottomBar = {
            BottomNavigationBar(
                onScanClick = onScanClick,
                onReportsClick = onReportsClick,
                onProfileClick = onProfileClick,
                onHistoryClick = { showDatePicker = true }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onScanClick,
                containerColor = Color(0xFF4CAF50),
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add")
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 24.dp),
            contentPadding = PaddingValues(top = 24.dp, bottom = 24.dp)
        ) {
            item { HomeHeader(selectedDate, onCalendarClick = { showDatePicker = true }) }
            item { Spacer(modifier = Modifier.height(24.dp)) }
            
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    SummaryCircle(
                        label = "Calories",
                        value = nutrition.calories.toString(),
                        target = "/ ${goals["calories"]} kcal",
                        progress = (nutrition.calories.toFloat() / (goals["calories"] ?: 2000)).coerceIn(0f, 1f),
                        color = Color(0xFF4CAF50)
                    )
                    SummaryCircle(
                        label = "Steps",
                        value = "$totalSteps",
                        target = "/ ${goals["steps"]}",
                        progress = (totalSteps.toFloat() / (goals["steps"] ?: 6000)).coerceIn(0f, 1f),
                        color = Color(0xFFFF9800),
                        onAddClick = onAddSteps
                    )
                    SummaryCircle(
                        label = "Water",
                        value = "${(totalWater / 1000f)}",
                        target = "/ 4 L",
                        progress = (totalWater.toFloat() / 4000f).coerceIn(0f, 1f),
                        color = Color(0xFF03A9F4),
                        onAddClick = onAddWater
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }

            item {
                QuickActionsRow(
                    onScanClick = onScanClick,
                    onWaterClick = onAddWater,
                    onExerciseClick = onAddExercise
                )
            }
            
            item { Spacer(modifier = Modifier.height(32.dp)) }
            
            item {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    MacroProgressBar("Carbs", nutrition.carbs, goals["carbs"] ?: 250, "g", Color(0xFF8BC34A))
                    MacroProgressBar("Fat", nutrition.fat, goals["fat"] ?: 70, "g", Color(0xFFCDDC39))
                    MacroProgressBar("Fiber", nutrition.fiber, goals["fiber"] ?: 30, "g", Color(0xFF4CAF50))
                    MacroProgressBar("Iron", nutrition.iron, goals["iron"] ?: 12, "mg", Color(0xFF8BC34A))
                }
            }

            item { Spacer(modifier = Modifier.height(32.dp)) }
            
            item {
                Text(
                    text = "Meals",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }

            if (foodLogs.isEmpty()) {
                item {
                    Text("No logs yet", color = Color.Gray, modifier = Modifier.padding(vertical = 16.dp))
                }
            } else {
                items(foodLogs.size) { index ->
                    FoodLogItem(
                        log = foodLogs[index],
                        onDelete = { onDeleteLog(foodLogs[index]) }
                    )
                    if (index < foodLogs.size - 1) {
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun SummaryCircle(label: String, value: String, target: String, progress: Float, color: Color, onAddClick: (() -> Unit)? = null) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(80.dp).let { 
            if (onAddClick != null) it.clickable { onAddClick() } else it 
        }) {
            Canvas(modifier = Modifier.size(80.dp)) {
                drawArc(
                    color = Color(0xFFF0F0F0),
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                )
                drawArc(
                    color = color,
                    startAngle = -90f,
                    sweepAngle = progress * 360f,
                    useCenter = false,
                    style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                if (target.isNotEmpty()) {
                    Text(text = target, fontSize = 10.sp, color = Color.Gray)
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = label, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color.Gray)
    }
}

@Composable
fun MacroProgressBar(label: String, value: Int, goal: Int, unit: String, color: Color) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = label, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Color.Black)
            Text(text = "$value / $goal $unit", fontSize = 14.sp, color = Color.Black)
        }
        Spacer(modifier = Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = (value.toFloat() / goal).coerceIn(0f, 1f),
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = color,
            trackColor = Color(0xFFF0F0F0)
        )
    }
}

@Composable
fun MealItem(log: com.example.arogyaai.data.local.entity.FoodLog) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFFFFF9C4)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Restaurant, contentDescription = null, tint = Color(0xFFFBC02D), modifier = Modifier.size(24.dp))
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = log.mealType, fontSize = 12.sp, color = Color.Gray)
            Text(text = log.foodName, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.Black)
        }
        Text(text = "${log.calories} kcal", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Color.Black)
    }
}

@Composable
fun HomeHeader(selectedDate: Long, onCalendarClick: () -> Unit) {
    val calendar = java.util.Calendar.getInstance()
    calendar.timeInMillis = selectedDate
    
    val dateText = java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.getDefault()).format(selectedDate)
    val dayText = if (android.text.format.DateUtils.isToday(selectedDate)) "Today" else java.text.SimpleDateFormat("EEEE", java.util.Locale.getDefault()).format(selectedDate)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Column {
            Text(
                text = dayText,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            Text(
                text = dateText,
                fontSize = 16.sp,
                color = Color.Gray
            )
        }
        IconButton(onClick = onCalendarClick) {
            Icon(Icons.Default.CalendarToday, contentDescription = "Calendar", tint = Color.Black)
        }
    }
}



@Composable
fun CaloriesCard(nutrition: NutritionData, goals: Map<String, Int>) {
    val calorieGoal = goals["calories"] ?: 2000
    val caloriesRemaining = (calorieGoal - nutrition.calories).coerceAtLeast(0)
    val progress = (nutrition.calories.toFloat() / calorieGoal).coerceIn(0f, 1f)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(24.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(100.dp)) {
                Canvas(modifier = Modifier.size(100.dp)) {
                    drawArc(
                        color = Color(0xFFF0F0F0),
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = Color(0xFF4CAF50),
                        startAngle = -90f,
                        sweepAngle = progress * 360f,
                        useCenter = false,
                        style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = caloriesRemaining.toString(),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                    Text(
                        text = "Left",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
            }

            Spacer(modifier = Modifier.width(32.dp))

            Column(modifier = Modifier.weight(1f)) {
                MacroProgress("Carbs", nutrition.carbs, goals["carbs"] ?: 250, Color(0xFFFFC107))
                Spacer(modifier = Modifier.height(12.dp))
                MacroProgress("Protein", nutrition.protein, goals["protein"] ?: 150, Color(0xFF2196F3))
                Spacer(modifier = Modifier.height(12.dp))
                MacroProgress("Fat", nutrition.fat, goals["fat"] ?: 70, Color(0xFFE91E63))
            }
        }
    }
}

@Composable
fun MacroProgress(label: String, value: Int, goal: Int, color: Color) {
    val progress = (value.toFloat() / goal).coerceIn(0f, 1f)
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color.Gray)
            Text(text = "${value}g / ${goal}g", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Black)
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = progress,
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = color,
            trackColor = color.copy(alpha = 0.1f)
        )
    }
}

@Composable
fun StatCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    target: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconColor: Color
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = title, fontSize = 14.sp, color = Color.Gray)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(text = value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = target, fontSize = 12.sp, color = Color.Gray, modifier = Modifier.padding(bottom = 2.dp))
            }
        }
    }
}

@Composable
fun FoodLogItem(log: com.example.arogyaai.data.local.entity.FoodLog, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE8F5E9)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Restaurant,
                    contentDescription = null,
                    tint = Color(0xFF2E7D32),
                    modifier = Modifier.size(20.dp)
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = log.foodName,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Text(
                    text = "${log.calories} kcal • P: ${log.protein}g C: ${log.carbs}g F: ${log.fat}g",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
            
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Delete",
                    tint = Color.LightGray,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun QuickActionsRow(
    onScanClick: () -> Unit,
    onWaterClick: () -> Unit,
    onExerciseClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        QuickActionItem(
            modifier = Modifier.weight(1f),
            label = "Scan",
            icon = Icons.Default.CameraAlt,
            containerColor = Color(0xFFE8F5E9),
            contentColor = Color(0xFF2E7D32),
            onClick = onScanClick
        )
        QuickActionItem(
            modifier = Modifier.weight(1f),
            label = "Water",
            icon = Icons.Default.LocalDrink,
            containerColor = Color(0xFFE3F2FD),
            contentColor = Color(0xFF1565C0),
            onClick = onWaterClick
        )
        QuickActionItem(
            modifier = Modifier.weight(1f),
            label = "Exercise",
            icon = Icons.Default.DirectionsRun,
            containerColor = Color(0xFFFFF3E0),
            contentColor = Color(0xFFE65100),
            onClick = onExerciseClick
        )
    }
}

@Composable
fun QuickActionItem(
    modifier: Modifier = Modifier,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(containerColor)
            .clickable { onClick() }
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = label, tint = contentColor)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = label, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = contentColor)
    }
}

@Composable
fun BottomNavigationBar(
    onScanClick: () -> Unit,
    onReportsClick: () -> Unit,
    onProfileClick: () -> Unit,
    onHistoryClick: () -> Unit
) {
    NavigationBar(
        containerColor = Color.White,
        tonalElevation = 8.dp
    ) {
        NavigationBarItem(
            selected = true,
            onClick = { },
            icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
            label = { Text("Home") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color(0xFF4CAF50),
                selectedTextColor = Color(0xFF4CAF50),
                indicatorColor = Color(0xFFE8F5E9)
            )
        )

        NavigationBarItem(
            selected = false,
            onClick = onReportsClick,
            icon = { Icon(Icons.Default.BarChart, contentDescription = "Reports") },
            label = { Text("Reports") }
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .clickable { onScanClick() },
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = CircleShape,
                color = Color(0xFF4CAF50),
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = "Scan",
                    tint = Color.White,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        NavigationBarItem(
            selected = false,
            onClick = onHistoryClick,
            icon = { Icon(Icons.Default.History, contentDescription = "History") },
            label = { Text("History") }
        )

        NavigationBarItem(
            selected = false,
            onClick = onProfileClick,
            icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
            label = { Text("Profile") }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    ArogyaAITheme {
        HomeScreenContent(
            nutrition = NutritionData(calories = 1200, protein = 50, carbs = 150, fat = 30),
            goals = mapOf("calories" to 2000, "protein" to 100, "carbs" to 250, "fat" to 70, "steps" to 6000),
            foodLogs = listOf(
                com.example.arogyaai.data.local.entity.FoodLog(foodName = "Apple", calories = 95, protein = 0, carbs = 25, fat = 0, fiber = 4, iron = 0),
                com.example.arogyaai.data.local.entity.FoodLog(foodName = "Chicken Salad", calories = 350, protein = 30, carbs = 10, fat = 15, fiber = 5, iron = 2)
            ),
            totalWater = 1500,
            totalSteps = 3450,
            caloriesBurned = 450,
            selectedDate = System.currentTimeMillis(),
            onDateSelected = {},
            onScanClick = {},
            onReportsClick = {},
            onProfileClick = {},
            onDeleteLog = {},
            onAddWater = {},
            onAddExercise = {},
            onAddSteps = {}
        )
    }
}
