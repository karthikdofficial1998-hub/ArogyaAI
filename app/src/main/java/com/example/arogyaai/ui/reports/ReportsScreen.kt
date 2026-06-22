package com.example.arogyaai.ui.reports

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.arogyaai.viewmodel.ReportsViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(
    onBackClick: () -> Unit,
    viewModel: ReportsViewModel
) {
    val weeklyStats by viewModel.weeklyStats.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Weekly Progress", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = Color(0xFFF8F9FA)
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            Text(
                "Calories vs Steps",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            Spacer(modifier = Modifier.height(16.dp))

            if (weeklyStats.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        weeklyStats.forEach { day ->
                            DailyRow(day)
                            Divider(modifier = Modifier.padding(vertical = 8.dp), thickness = 0.5.dp, color = Color.LightGray)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DailyRow(summary: com.example.arogyaai.viewmodel.DailySummary) {
    val dayFormat = SimpleDateFormat("EEE", Locale.getDefault())
    val dayName = dayFormat.format(Date(summary.timestamp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(dayName, fontWeight = FontWeight.Medium, color = Color.Gray, modifier = Modifier.width(40.dp))
        
        Column(modifier = Modifier.weight(1f).padding(horizontal = 16.dp)) {
            LinearProgressIndicator(
                progress = (summary.calories / 2500f).coerceIn(0f, 1f),
                modifier = Modifier.fillMaxWidth().height(8.dp),
                color = Color(0xFF4CAF50),
                trackColor = Color(0xFFE8F5E9)
            )
            Spacer(modifier = Modifier.height(4.dp))
            LinearProgressIndicator(
                progress = (summary.steps / 6000f).coerceIn(0f, 1f),
                modifier = Modifier.fillMaxWidth().height(8.dp),
                color = Color(0xFF2196F3),
                trackColor = Color(0xFFE3F2FD)
            )
        }

        Column(horizontalAlignment = Alignment.End) {
            Text("${summary.calories} kcal", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text("${summary.steps} steps", fontSize = 12.sp, color = Color.Gray)
        }
    }
}
