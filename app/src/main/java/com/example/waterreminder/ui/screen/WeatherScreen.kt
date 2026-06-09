package com.example.waterreminder.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.waterreminder.data.network.District
import com.example.waterreminder.data.network.LiveWeather
import com.example.waterreminder.data.network.WeatherResponse
import com.example.waterreminder.data.repository.WaterRepository
import com.example.waterreminder.ui.theme.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDate

data class City(val name: String, val code: String)

fun calculateFeelsLike(temp: Int, humidity: Int): Int = when {
    temp >= 28 -> temp + ((humidity - 40) / 8).coerceAtLeast(0)
    temp <= 5  -> temp - ((40 - humidity).coerceAtLeast(0) / 10)
    else -> temp
}

fun estimateUV(weather: String, temp: Int): Pair<String, Color> {
    val now = LocalDate.now()
    val isSummer = now.monthValue in 5..9
    val isSunny = weather.contains("晴")
    val isCloudy = weather.contains("云") || weather.contains("阴")
    return when {
        isSunny && isSummer && temp >= 30 -> "极强" to Color(0xFFD32F2F)
        isSunny && (isSummer || temp >= 25) -> "强" to Color(0xFFF57C00)
        isCloudy || isSunny -> "中等" to WarningOrange
        else -> "弱" to Color(0xFF4CAF50)
    }
}

@Composable
fun WeatherScreen(repository: WaterRepository) {
    val scope = rememberCoroutineScope()
    var weather by remember { mutableStateOf<WeatherResponse?>(null) }
    var live by remember { mutableStateOf<LiveWeather?>(null) }
    var highTemp by remember { mutableStateOf<String?>(null) }
    var lowTemp by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var suggestedGoal by remember { mutableStateOf(2000) }
    var drinkAdvice by remember { mutableStateOf<String?>(null) }
    var adviceLoading by remember { mutableStateOf(false) }

    // Search state
    var searchQuery by remember { mutableStateOf("") }
    var searchResults by remember { mutableStateOf<List<District>>(emptyList()) }
    var isSearching by remember { mutableStateOf(false) }
    var showResults by remember { mutableStateOf(false) }
    var searchJob by remember { mutableStateOf<Job?>(null) }

    val presetCities = listOf(
        City("北京", "110000"),
        City("上海", "310000"),
        City("广州", "440100"),
        City("深圳", "440300"),
        City("杭州", "330100"),
        City("成都", "510100")
    )
    var selectedCity by remember { mutableStateOf(presetCities[0]) }
    var customCities by remember { mutableStateOf<List<City>>(emptyList()) }

    fun loadWeather(city: City) {
        scope.launch {
            isLoading = true
            errorMessage = null
            drinkAdvice = null

            // Fetch live weather
            repository.fetchWeather(city.code)
                .onSuccess { resp ->
                    if (resp.status == "1" && !resp.lives.isNullOrEmpty()) {
                        weather = resp
                        live = resp.lives[0]
                        val temp = live!!.temperature.toIntOrNull() ?: 25
                        val hum = live!!.humidity.toIntOrNull() ?: 50
                        suggestedGoal = repository.calculateSuggestedGoal(temp, hum)
                    } else {
                        errorMessage = "获取天气失败: ${resp.info}"
                    }
                }
                .onFailure { errorMessage = it.message }

            // Fetch forecast for high/low
            if (live != null) {
                repository.fetchForecast(city.code)
                    .onSuccess { resp ->
                        if (resp.status == "1" && !resp.forecasts.isNullOrEmpty()) {
                            val today = resp.forecasts[0].casts?.firstOrNull()
                            highTemp = today?.dayTemp
                            lowTemp = today?.nightTemp
                        }
                    }
            }

            isLoading = false

            // Fetch AI recommendation
            if (live != null) {
                adviceLoading = true
                val temp = live!!.temperature.toIntOrNull() ?: 25
                val hum = live!!.humidity.toIntOrNull() ?: 50
                val w = live!!.weather
                drinkAdvice = repository.getDrinkRecommendation(temp, hum, w)
                adviceLoading = false
            }
        }
    }

    fun performSearch(query: String) {
        if (query.trim().length < 1) {
            searchResults = emptyList()
            showResults = false
            return
        }
        searchJob?.cancel()
        searchJob = scope.launch {
            delay(300) // debounce
            isSearching = true
            repository.searchCities(query.trim())
                .onSuccess { districts ->
                    searchResults = districts.filter {
                        it.adcode.isNotEmpty() && (it.level == "city" || it.level == "district")
                    }
                    showResults = searchResults.isNotEmpty()
                }
                .onFailure { searchResults = emptyList() }
            isSearching = false
        }
    }

    LaunchedEffect(selectedCity) {
        loadWeather(selectedCity)
    }

    // All displayable cities: presets + custom
    val allCities = presetCities + customCities.filter { c -> c !in presetCities }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "🌤️ 天气与饮水建议",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = WaterDark
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Search field
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { query ->
                searchQuery = query
                performSearch(query)
            },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("搜索城市...", fontSize = 14.sp) },
            leadingIcon = {
                Icon(
                    Icons.Default.Search,
                    contentDescription = null,
                    tint = WaterBlue
                )
            },
            trailingIcon = {
                if (isSearching) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = WaterBlue
                    )
                } else if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = {
                        searchQuery = ""
                        searchResults = emptyList()
                        showResults = false
                    }) {
                        Icon(Icons.Default.Clear, contentDescription = "清除")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = WaterBlue,
                unfocusedBorderColor = Color.Gray.copy(alpha = 0.3f)
            )
        )

        // Search results dropdown
        if (showResults) {
            Spacer(modifier = Modifier.height(8.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(4.dp)) {
                    searchResults.take(6).forEach { district ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    val newCity = City(district.name, district.adcode)
                                    if (newCity !in presetCities && newCity !in customCities) {
                                        customCities = customCities + newCity
                                    }
                                    selectedCity = newCity
                                    searchQuery = ""
                                    searchResults = emptyList()
                                    showResults = false
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = WaterBlue,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(district.name, fontSize = 15.sp)
                            Spacer(modifier = Modifier.weight(1f))
                            Text(
                                district.adcode,
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // City chips: presets + custom
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(allCities) { city ->
                FilterChip(
                    selected = selectedCity == city,
                    onClick = { selectedCity = city },
                    label = { Text(city.name) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = WaterBlue.copy(alpha = 0.15f),
                        selectedLabelColor = WaterBlue
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        when {
            isLoading -> {
                Box(
                    modifier = Modifier.fillMaxWidth().height(300.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = WaterBlue)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("加载天气中...", color = Color.Gray, fontSize = 13.sp)
                    }
                }
            }
            errorMessage != null -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0))
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = WarningOrange)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("请求失败", fontWeight = FontWeight.Bold)
                        Text(errorMessage ?: "未知错误", color = Color.Gray)
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(onClick = { loadWeather(selectedCity) }) { Text("重试") }
                    }
                }
            }
            live != null -> {
                val temp = live!!.temperature
                val humidity = live!!.humidity
                val desc = live!!.weather
                val wind = "${live!!.windDirection}风 ${live!!.windPower}级"
                val tempInt = temp.toIntOrNull() ?: 25
                val humInt = humidity.toIntOrNull() ?: 50
                val feelsLike = calculateFeelsLike(tempInt, humInt)
                val (uvLabel, uvColor) = estimateUV(desc, tempInt)

                // ===== Enhanced Weather Card =====
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = WaterBlue)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            live!!.city,
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 16.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Text(
                                "${temp}°",
                                color = Color.White,
                                fontSize = 56.sp,
                                fontWeight = FontWeight.Bold
                            )
                            if (highTemp != null && lowTemp != null) {
                                Text(
                                    "  ↑${highTemp}° ↓${lowTemp}°",
                                    color = Color.White.copy(alpha = 0.7f),
                                    fontSize = 14.sp,
                                    modifier = Modifier.padding(bottom = 12.dp)
                                )
                            }
                        }
                        Text(
                            desc,
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 18.sp
                        )

                        Spacer(modifier = Modifier.height(20.dp))
                        HorizontalDivider(color = Color.White.copy(alpha = 0.2f))
                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            WeatherInfoItem(
                                Icons.Default.Thermostat,
                                "体感温度",
                                "${feelsLike}°C"
                            )
                            WeatherInfoItem(
                                Icons.Default.WaterDrop,
                                "湿度",
                                "${humidity}%"
                            )
                            WeatherInfoItem(
                                Icons.Default.Air,
                                "风力",
                                wind
                            )
                            WeatherInfoItem(
                                Icons.Default.WbSunny,
                                "紫外线",
                                uvLabel,
                                uvColor
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // ===== AI Recommendation Card =====
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFDF2F8)
                    )
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🤖", fontSize = 22.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "AI 饮水推荐",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = Color(0xFF9C27B0)
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))

                        if (adviceLoading) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = Color(0xFF9C27B0)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    "AI 正在为你推荐...",
                                    color = Color.Gray,
                                    fontSize = 13.sp
                                )
                            }
                        } else if (drinkAdvice != null) {
                            Text(
                                drinkAdvice!!,
                                fontSize = 15.sp,
                                color = Color(0xFF4A148C),
                                lineHeight = 22.sp
                            )
                        }
                    }
                }

                // Local Java DrinkScorer recommendations
                val hourNow = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
                val localTop = remember(tempInt, humInt, desc, hourNow) {
                    com.example.waterreminder.util.DrinkScorer.topN(3, tempInt, humInt, desc, hourNow)
                }
                if (localTop.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FFF4))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                "📋 本地推荐引擎 (Java)",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                color = Color(0xFF2E7D32)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            localTop.forEach { scored ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 3.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        scored.drink.name,
                                        fontSize = 13.sp,
                                        color = WaterDark,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        "${scored.totalScore}分 ${scored.reason}",
                                        fontSize = 10.sp,
                                        color = Color.Gray
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // ===== Suggested Goal Card =====
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                "今日建议饮水",
                                color = Color.Gray,
                                fontSize = 14.sp
                            )
                            Text(
                                "${suggestedGoal}ml",
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Bold,
                                color = WaterBlue
                            )
                        }
                        Icon(
                            Icons.Default.LocalDrink,
                            contentDescription = null,
                            tint = WaterBlue.copy(alpha = 0.3f),
                            modifier = Modifier.size(48.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun WeatherInfoItem(
    icon: ImageVector,
    label: String,
    value: String,
    valueColor: Color = Color.White
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            icon,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.8f),
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(value, color = valueColor, fontWeight = FontWeight.Medium, fontSize = 12.sp)
        Text(label, color = Color.White.copy(alpha = 0.6f), fontSize = 10.sp)
    }
}
