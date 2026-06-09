package com.example.waterreminder.data.repository

import com.example.waterreminder.data.network.ChatMessage
import com.example.waterreminder.data.network.ChatRequest
import com.example.waterreminder.data.network.District
import com.example.waterreminder.data.network.DistrictResponse
import com.example.waterreminder.data.network.ForecastResponse
import com.example.waterreminder.data.network.MiMoApi
import com.example.waterreminder.data.network.WeatherApi
import com.example.waterreminder.data.network.WeatherResponse
import com.example.waterreminder.data.storage.PreferencesManager
import com.example.waterreminder.data.storage.dao.WaterDao
import com.example.waterreminder.data.storage.entity.WaterRecord
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.ZoneId
import java.util.Date
import java.util.Locale

data class DailySummary(val date: String, val total: Int)

class WaterRepository(
    private val prefsManager: PreferencesManager,
    private val waterDao: WaterDao,
    private val weatherApi: WeatherApi
) {
    val currentUser: Flow<String> = prefsManager.currentUser

    @OptIn(ExperimentalCoroutinesApi::class)
    val dailyGoal: Flow<Int> = currentUser.flatMapLatest { user ->
        if (user.isEmpty()) flowOf(2000) else prefsManager.getDailyGoal(user)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val currentIntake: Flow<Int> = currentUser.flatMapLatest { user ->
        if (user.isEmpty()) flowOf(0) else prefsManager.getCurrentIntake(user)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val allHistory: Flow<List<WaterRecord>> = currentUser.flatMapLatest { user ->
        if (user.isEmpty()) flowOf(emptyList()) else waterDao.getAllRecords(user)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val weeklySummary: Flow<List<DailySummary>> = currentUser.flatMapLatest { user ->
        if (user.isEmpty()) flowOf(emptyList())
        else {
            val sevenDaysAgo = System.currentTimeMillis() - 7 * 24 * 60 * 60 * 1000L
            waterDao.getRecordsSince(user, sevenDaysAgo).map { records ->
                val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                val grouped = records.groupBy { sdf.format(Date(it.timestamp)) }
                val now = System.currentTimeMillis()
                (6 downTo 0).map { offset ->
                    val date = sdf.format(Date(now - offset * 24L * 60 * 60 * 1000))
                    val total = grouped[date]?.sumOf { it.amount } ?: 0
                    DailySummary(date, total)
                }
            }
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    fun getDayRecords(dateStr: String): Flow<List<WaterRecord>> = currentUser.flatMapLatest { user ->
        if (user.isEmpty()) flowOf(emptyList())
        else {
            val date = LocalDate.parse(dateStr)
            val zone = ZoneId.systemDefault()
            val dayStart = date.atStartOfDay(zone).toInstant().toEpochMilli()
            val dayEnd = date.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
            waterDao.getRecordsForDay(user, dayStart, dayEnd)
        }
    }

    suspend fun register(username: String, password: String) = prefsManager.register(username, password)
    suspend fun login(username: String, password: String) = prefsManager.login(username, password)
    suspend fun logout() = prefsManager.logout()

    suspend fun addWater(ml: Int, username: String) {
        prefsManager.addWater(username, ml)
        waterDao.insertRecord(WaterRecord(username = username, amount = ml))
    }

    suspend fun setDailyGoal(username: String, goal: Int) = prefsManager.setDailyGoal(username, goal)
    suspend fun setLastDate(username: String, date: String) = prefsManager.setLastDate(username, date)
    suspend fun resetDailyIntake(username: String) = prefsManager.resetDailyIntake(username)

    // Avatar
    fun getAvatar(username: String) = prefsManager.getAvatar(username)
    suspend fun setAvatar(username: String, avatar: String) = prefsManager.setAvatar(username, avatar)

    // Nickname
    fun getNickname(username: String) = prefsManager.getNickname(username)
    suspend fun setNickname(username: String, nickname: String) = prefsManager.setNickname(username, nickname)

    // Theme color
    fun getThemeColor() = prefsManager.getThemeColor()
    suspend fun setThemeColor(color: Long) = prefsManager.setThemeColor(color)

    suspend fun checkAndResetDailyIntake(username: String) {
        val lastDate = prefsManager.getLastDate(username).first()
        val today = LocalDate.now().toString()
        if (lastDate != today) {
            prefsManager.resetDailyIntake(username)
            prefsManager.setLastDate(username, today)
        }
    }

    // Reminder Settings
    fun isReminderEnabled(username: String) = prefsManager.isReminderEnabled(username)
    fun getReminderInterval(username: String) = prefsManager.getReminderInterval(username)
    fun getReminderStart(username: String) = prefsManager.getReminderStart(username)
    fun getReminderEnd(username: String) = prefsManager.getReminderEnd(username)

    suspend fun updateReminderSettings(username: String, enabled: Boolean, interval: Int, start: Int, end: Int) =
        prefsManager.updateReminderSettings(username, enabled, interval, start, end)

    suspend fun fetchWeather(cityCode: String): Result<WeatherResponse> {
        return try {
            val response = weatherApi.getWeather(city = cityCode)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun fetchForecast(cityCode: String): Result<ForecastResponse> {
        return try {
            val response = weatherApi.getForecast(city = cityCode)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun searchCities(keyword: String): Result<List<District>> {
        return try {
            val response = weatherApi.searchDistricts(keywords = keyword)
            if (response.status == "1" && !response.districts.isNullOrEmpty()) {
                Result.success(response.districts)
            } else {
                Result.success(emptyList())
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getDrinkRecommendation(temp: Int, humidity: Int, weather: String): String {
        return try {
            val api = MiMoApi.create()
            val prompt = buildString {
                append("当前天气：${weather}，温度${temp}°C，湿度${humidity}%。")
                append("请用一句诙谐幽默的中文（20字以内）推荐适合这个天气喝的饮品，")
                append("可以是具体品牌或类型，比如冰可乐、喜茶果茶、热拿铁等。")
                append("语气要年轻有趣，像朋友在聊天。不要加引号。")
            }
            val request = ChatRequest(
                model = "mimo",
                messages = listOf(ChatMessage("user", prompt))
            )
            val response = api.chat("Bearer ${MiMoApi.API_KEY}", request)
            response.choices?.firstOrNull()?.message?.content?.trim() ?: getFallbackAdvice(temp)
        } catch (e: Exception) {
            getFallbackAdvice(temp)
        }
    }

    private fun getFallbackAdvice(temp: Int): String = when {
        temp >= 35 -> "热化了！冰镇西瓜汁配空调，绝绝子～🧊"
        temp >= 30 -> "夏天标配：冰可乐加冰，双倍快乐！🥤"
        temp >= 25 -> "微热天气，来杯冰果茶刚刚好～🍹"
        temp >= 15 -> "温度刚好，泡杯花茶享受时光吧～🍵"
        temp >= 5  -> "天凉了，热拿铁安排上！☕"
        else -> "冷飕飕！热可可暖手又暖心～🍫"
    }

    fun calculateSuggestedGoal(tempC: Int, humidity: Int, baseGoal: Int = 2000): Int {
        var goal = baseGoal
        when {
            tempC >= 35 -> goal += 600
            tempC >= 30 -> goal += 400
            tempC >= 25 -> goal += 200
        }
        when {
            humidity < 20 -> goal += 400
            humidity < 30 -> goal += 200
        }
        return goal
    }
}
