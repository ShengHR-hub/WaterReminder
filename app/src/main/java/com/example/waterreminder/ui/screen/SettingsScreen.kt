package com.example.waterreminder.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.waterreminder.data.repository.WaterRepository
import com.example.waterreminder.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(repository: WaterRepository) {
    val scope = rememberCoroutineScope()
    val currentUser by repository.currentUser.collectAsState(initial = "")
    val dailyGoal by repository.dailyGoal.collectAsState(initial = 2000)
    var goalInput by remember(dailyGoal) { mutableStateOf(dailyGoal.toString()) }

    // Reminder Settings
    val reminderEnabled by repository.isReminderEnabled(currentUser).collectAsState(initial = true)
    val reminderInterval by repository.getReminderInterval(currentUser).collectAsState(initial = 60)
    val reminderStart by repository.getReminderStart(currentUser).collectAsState(initial = 8)
    val reminderEnd by repository.getReminderEnd(currentUser).collectAsState(initial = 22)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "⚙️ 设置",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = WaterDark
        )

        Spacer(modifier = Modifier.height(24.dp))

        // 饮水目标卡片
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("饮水目标", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text("当前用户: $currentUser", color = WaterBlue, fontWeight = FontWeight.Medium)
                Text("当前目标: ${dailyGoal}ml / 天", color = Color.Gray)
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = goalInput,
                    onValueChange = { goalInput = it.filter { c -> c.isDigit() } },
                    label = { Text("每日目标 (ml)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = {
                        val newGoal = goalInput.toIntOrNull()
                        if (newGoal != null && newGoal in 500..5000) {
                            scope.launch { repository.setDailyGoal(currentUser, newGoal) }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) { Text("保存目标") }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 提醒设置卡片
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("饮水提醒", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("启用提醒")
                    Switch(
                        checked = reminderEnabled,
                        onCheckedChange = { 
                            scope.launch { repository.updateReminderSettings(currentUser, it, reminderInterval, reminderStart, reminderEnd) }
                        }
                    )
                }

                if (reminderEnabled) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("提醒间隔: ${reminderInterval} 分钟", fontSize = 14.sp, color = Color.Gray)
                    Slider(
                        value = reminderInterval.toFloat(),
                        onValueChange = { 
                            scope.launch { repository.updateReminderSettings(currentUser, reminderEnabled, it.toInt(), reminderStart, reminderEnd) }
                        },
                        valueRange = 15f..240f,
                        steps = 14
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("开始时间: ${reminderStart}:00", fontSize = 14.sp, color = Color.Gray)
                            Slider(
                                value = reminderStart.toFloat(),
                                onValueChange = { 
                                    scope.launch { repository.updateReminderSettings(currentUser, reminderEnabled, reminderInterval, it.toInt(), reminderEnd) }
                                },
                                valueRange = 0f..23f
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("结束时间: ${reminderEnd}:00", fontSize = 14.sp, color = Color.Gray)
                            Slider(
                                value = reminderEnd.toFloat(),
                                onValueChange = { 
                                    scope.launch { repository.updateReminderSettings(currentUser, reminderEnabled, reminderInterval, reminderStart, it.toInt()) }
                                },
                                valueRange = 0f..23f
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = WaterLight)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("关于", fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Text("💧 饮水提醒助手 v1.1", color = Color.Gray)
                Text("功能：定时提醒、真实历史记录、每日重置", color = Color.Gray)
            }
        }
    }
}
