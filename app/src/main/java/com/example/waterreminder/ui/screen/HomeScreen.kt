package com.example.waterreminder.ui.screen

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.waterreminder.data.repository.DailySummary
import com.example.waterreminder.data.repository.WaterRepository
import com.example.waterreminder.ui.theme.WaterBlue
import com.example.waterreminder.ui.theme.WaterDark
import com.example.waterreminder.ui.theme.WaterLight
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(repository: WaterRepository, onDayClick: (String) -> Unit = {}) {
    val currentUser by repository.currentUser.collectAsState(initial = "")
    val dailyGoal by repository.dailyGoal.collectAsState(initial = 2000)
    val currentIntake by repository.currentIntake.collectAsState(initial = 0)
    val weeklySummary by repository.weeklySummary.collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()

    val progress = if (dailyGoal > 0) (currentIntake.toFloat() / dailyGoal).coerceIn(0f, 1f) else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 800),
        label = "progress"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "💧 饮水助手",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = WaterDark
        )

        val streak = remember(weeklySummary, dailyGoal) {
            var c = 0
            for (i in weeklySummary.indices.reversed()) {
                if (weeklySummary[i].total >= dailyGoal && dailyGoal > 0) c++ else break
            }
            c
        }
        if (streak > 1) {
            Spacer(modifier = Modifier.height(8.dp))
            Surface(shape = RoundedCornerShape(20.dp), color = Color(0xFFFFF3E0)) {
                Text(
                    "🔥 连续达标 $streak 天",
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFFE65100)
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(220.dp)) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidth = 16.dp.toPx()
                val diameter = size.minDimension - strokeWidth
                val topLeft = Offset(strokeWidth / 2, strokeWidth / 2)
                val arcSize = Size(diameter, diameter)

                drawArc(
                    color = WaterLight,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )

                drawArc(
                    color = WaterBlue,
                    startAngle = -90f,
                    sweepAngle = animatedProgress * 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "${currentIntake}ml",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = WaterDark
                )
                Text(
                    text = "/ ${dailyGoal}ml",
                    fontSize = 14.sp,
                    color = Color.Gray
                )
                Text(
                    text = "${(progress * 100).toInt()}%",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium,
                    color = WaterBlue
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        val remaining = (dailyGoal - currentIntake).coerceAtLeast(0)
        val statusText = when {
            progress >= 1f -> "🎉 今日目标已达成！太棒了！"
            progress >= 0.75f -> "还差 ${remaining}ml，近在咫尺！💪"
            progress >= 0.5f -> "已完成一半，还差 ${remaining}ml"
            progress >= 0.25f -> "还需 ${remaining}ml，循序渐进"
            else -> "今天开始记录吧，目标 ${dailyGoal}ml"
        }
        Text(
            text = statusText,
            fontSize = 15.sp,
            color = if (progress >= 1f) Color(0xFF4CAF50) else Color.Gray,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text("快速记录饮水", fontSize = 13.sp, color = Color.Gray)
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            listOf(
                Triple(150, "小杯", Icons.Default.LocalDrink),
                Triple(250, "中杯", Icons.Default.LocalDrink),
                Triple(350, "大杯", Icons.Default.LocalDrink),
                Triple(500, "超大杯", Icons.Default.LocalDrink)
            ).forEach { (ml, label, icon) ->
                EnhancedWaterButton(
                    ml = ml, label = label, icon = icon,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        scope.launch {
                            repository.addWater(ml, currentUser)
                            repository.checkAndResetDailyIntake(currentUser)
                        }
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        val tips = listOf(
            "💡 少量多次饮水更有利于身体吸收",
            "💡 运动前30分钟喝水可提高运动表现",
            "💡 起床后一杯温水有助于唤醒身体",
            "💡 饭后半小时再喝水有助于消化",
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = WaterLight.copy(alpha = 0.3f))
        ) {
            Text(
                tips[currentIntake / 250 % tips.size],
                modifier = Modifier.padding(12.dp),
                fontSize = 12.sp,
                color = WaterDark
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        WeeklyBarChart(
            data = weeklySummary,
            goal = dailyGoal,
            modifier = Modifier.fillMaxWidth(),
            onDayClick = onDayClick
        )

        // Java HydrationStats 统计摘要
        val statsResult = remember(weeklySummary, dailyGoal) {
            if (weeklySummary.isEmpty()) null
            else {
                val records = ArrayList<com.example.waterreminder.util.HydrationStats.DailyRecord>()
                for (s in weeklySummary) {
                    records.add(com.example.waterreminder.util.HydrationStats.DailyRecord(s.date, s.total))
                }
                com.example.waterreminder.util.HydrationStats.analyze(records, dailyGoal)
            }
        }
        if (statsResult != null && statsResult.totalWeekly > 0) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatChip("周总量", "${statsResult.totalWeekly}ml", Modifier.weight(1f))
                StatChip("日均", "${statsResult.weeklyAvg.toInt()}ml", Modifier.weight(1f))
                StatChip("达标率", "${statsResult.completionRate.toInt()}%", Modifier.weight(1f))
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (progress >= 1f) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.LocalDrink, contentDescription = null, tint = Color(0xFF4CAF50))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("🎉 恭喜！今日饮水目标已达成！", color = Color(0xFF2E7D32))
                }
            }
        }
    }
}

@Composable
fun EnhancedWaterButton(
    ml: Int,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val isLarge = ml >= 350
    if (isLarge) {
        Button(
            onClick = onClick,
            modifier = modifier.height(62.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = WaterBlue)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("${ml}ml", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(label, fontSize = 10.sp)
            }
        }
    } else {
        OutlinedButton(
            onClick = onClick,
            modifier = modifier.height(62.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = WaterBlue)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(14.dp), tint = WaterBlue)
                Text("${ml}ml", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = WaterBlue)
            }
        }
    }
}

@Composable
fun StatChip(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = WaterLight.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = WaterDark)
            Text(label, fontSize = 11.sp, color = Color.Gray)
        }
    }
}

@Composable
fun WeeklyBarChart(
    data: List<DailySummary>,
    goal: Int,
    modifier: Modifier = Modifier,
    onDayClick: (String) -> Unit = {}
) {
    val maxVal = maxOf(data.maxOfOrNull { it.total } ?: 0, goal).toFloat()
    val barMaxHeight = 120

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("📊 本周饮水统计", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("目标 ${goal}ml/天", fontSize = 11.sp, color = Color.Gray)
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (data.isEmpty() || maxVal <= 0f) {
                Box(
                    modifier = Modifier.fillMaxWidth().height(140.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("暂无数据", color = Color.Gray)
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth().height(160.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Bottom
                ) {
                    data.forEach { day ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { if (day.total > 0) onDayClick(day.date) }
                        ) {
                            if (day.total > 0) {
                                Text(
                                    "${day.total}",
                                    fontSize = 9.sp,
                                    color = WaterDark
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .width(24.dp)
                                    .height(
                                        (day.total / maxVal * barMaxHeight)
                                            .coerceAtLeast(2f)
                                            .dp
                                    )
                                    .background(
                                        color = if (day.total >= goal && goal > 0)
                                            Color(0xFF4CAF50)
                                        else
                                            WaterBlue,
                                        shape = RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)
                                    )
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                day.date.takeLast(5),
                                fontSize = 10.sp,
                                color = Color.Gray
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .background(WaterBlue, RoundedCornerShape(2.dp))
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("饮水量", fontSize = 10.sp, color = Color.Gray)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .background(Color(0xFF4CAF50), RoundedCornerShape(2.dp))
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("达标", fontSize = 10.sp, color = Color.Gray)
                    }
                }
            }
        }
    }
}
