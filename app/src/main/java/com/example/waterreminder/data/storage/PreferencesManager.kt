package com.example.waterreminder.data.storage

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "water_prefs")

class PreferencesManager(private val context: Context) {

    companion object {
        private val CURRENT_USER = stringPreferencesKey("current_user")
        private val THEME_COLOR = longPreferencesKey("app_theme_color")

        private fun goalKey(username: String) = intPreferencesKey("${username}_daily_goal")
        private fun intakeKey(username: String) = intPreferencesKey("${username}_current_intake")
        private fun lastDateKey(username: String) = stringPreferencesKey("${username}_last_date")
        private fun passwordKey(username: String) = stringPreferencesKey("${username}_password")
        private fun avatarKey(username: String) = stringPreferencesKey("${username}_avatar")
        private fun nicknameKey(username: String) = stringPreferencesKey("${username}_nickname")

        // Reminder Settings
        private fun reminderEnabledKey(username: String) = booleanPreferencesKey("${username}_reminder_enabled")
        private fun reminderIntervalKey(username: String) = intPreferencesKey("${username}_reminder_interval")
        private fun reminderStartKey(username: String) = intPreferencesKey("${username}_reminder_start")
        private fun reminderEndKey(username: String) = intPreferencesKey("${username}_reminder_end")
    }

    val currentUser: Flow<String> = context.dataStore.data.map { it[CURRENT_USER] ?: "" }

    suspend fun setCurrentUser(username: String) {
        context.dataStore.edit { it[CURRENT_USER] = username }
    }

    suspend fun register(username: String, password: String): Boolean {
        val prefs = context.dataStore.data.first()
        if (prefs[passwordKey(username)] != null) return false
        context.dataStore.edit {
            it[passwordKey(username)] = password
            it[goalKey(username)] = 2000
            it[intakeKey(username)] = 0
            it[reminderEnabledKey(username)] = true
            it[reminderIntervalKey(username)] = 60
            it[reminderStartKey(username)] = 8
            it[reminderEndKey(username)] = 22
        }
        return true
    }

    suspend fun login(username: String, password: String): Boolean {
        val prefs = context.dataStore.data.first()
        if (prefs[passwordKey(username)] == password) {
            setCurrentUser(username)
            return true
        }
        return false
    }

    suspend fun logout() {
        context.dataStore.edit { it.remove(CURRENT_USER) }
    }

    // Avatar
    fun getAvatar(username: String): Flow<String> = context.dataStore.data.map { it[avatarKey(username)] ?: "👤" }
    suspend fun setAvatar(username: String, avatar: String) {
        context.dataStore.edit { it[avatarKey(username)] = avatar }
    }

    // Nickname
    fun getNickname(username: String): Flow<String> = context.dataStore.data.map { it[nicknameKey(username)] ?: username }
    suspend fun setNickname(username: String, nickname: String) {
        context.dataStore.edit { it[nicknameKey(username)] = nickname }
    }

    // Theme color (global)
    fun getThemeColor(): Flow<Long> = context.dataStore.data.map { it[THEME_COLOR] ?: 0xFF2196F3 }
    suspend fun setThemeColor(color: Long) {
        context.dataStore.edit { it[THEME_COLOR] = color }
    }

    fun getDailyGoal(username: String): Flow<Int> = context.dataStore.data.map { it[goalKey(username)] ?: 2000 }
    fun getCurrentIntake(username: String): Flow<Int> = context.dataStore.data.map { it[intakeKey(username)] ?: 0 }
    fun getLastDate(username: String): Flow<String> = context.dataStore.data.map { it[lastDateKey(username)] ?: "" }

    // Reminder Settings
    fun isReminderEnabled(username: String): Flow<Boolean> = context.dataStore.data.map { it[reminderEnabledKey(username)] ?: true }
    fun getReminderInterval(username: String): Flow<Int> = context.dataStore.data.map { it[reminderIntervalKey(username)] ?: 60 }
    fun getReminderStart(username: String): Flow<Int> = context.dataStore.data.map { it[reminderStartKey(username)] ?: 8 }
    fun getReminderEnd(username: String): Flow<Int> = context.dataStore.data.map { it[reminderEndKey(username)] ?: 22 }

    suspend fun updateReminderSettings(username: String, enabled: Boolean, interval: Int, start: Int, end: Int) {
        context.dataStore.edit { prefs ->
            prefs[reminderEnabledKey(username)] = enabled
            prefs[reminderIntervalKey(username)] = interval
            prefs[reminderStartKey(username)] = start
            prefs[reminderEndKey(username)] = end
        }
    }

    suspend fun addWater(username: String, ml: Int) {
        context.dataStore.edit { prefs ->
            val current = prefs[intakeKey(username)] ?: 0
            prefs[intakeKey(username)] = current + ml
        }
    }

    suspend fun resetDailyIntake(username: String) {
        context.dataStore.edit { prefs ->
            prefs[intakeKey(username)] = 0
        }
    }

    suspend fun setDailyGoal(username: String, goal: Int) {
        context.dataStore.edit { prefs ->
            prefs[goalKey(username)] = goal
        }
    }

    suspend fun setLastDate(username: String, date: String) {
        context.dataStore.edit { prefs ->
            prefs[lastDateKey(username)] = date
        }
    }
}
