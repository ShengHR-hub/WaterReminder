package com.example.waterreminder.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.waterreminder.data.repository.WaterRepository
import com.example.waterreminder.data.storage.entity.WaterRecord
import com.example.waterreminder.ui.theme.WaterBlue
import com.example.waterreminder.ui.theme.WaterDark
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HistoryScreen(repository: WaterRepository, onDayClick: (String) -> Unit = {}) {
    val dailyGoal by repository.dailyGoal.collectAsState(initial = 2000)
    val currentIntake by repository.currentIntake.collectAsState(initial = 0)
    val historyRecords by repository.allHistory.collectAsState(initial = emptyList())
    val dateFormat = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "📅 饮水记录",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = WaterDark
        )

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = WaterBlue)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("今日饮水统计", color = Color.White, style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        "${currentIntake}ml",
                        color = Color.White,
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("/ ${dailyGoal}ml", color = Color.White.copy(alpha = 0.7f))
                }
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { (currentIntake.toFloat() / dailyGoal).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp),
                    color = Color.White,
                    trackColor = Color.White.copy(alpha = 0.3f)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            "饮水历史详情",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (historyRecords.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("暂无记录，快去喝水吧！", color = Color.Gray)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(historyRecords) { record ->
                    val dayStr = dateFormat.format(Date(record.timestamp))
                    HistoryItem(record, onClick = { onDayClick(dayStr) })
                }
            }
        }
    }
}

@Composable
fun HistoryItem(record: WaterRecord, onClick: () -> Unit = {}) {
    val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
    val dateString = sdf.format(Date(record.timestamp))

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.WaterDrop, contentDescription = null, tint = WaterBlue)
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text("${record.amount}ml", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text(dateString, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                }
            }
            Text("点击查看", color = Color(0xFF4CAF50), fontSize = 12.sp)
        }
    }
}
