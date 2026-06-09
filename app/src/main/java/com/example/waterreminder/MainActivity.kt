package com.example.waterreminder

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.work.*
import com.example.waterreminder.data.network.WeatherApi
import com.example.waterreminder.data.repository.WaterRepository
import com.example.waterreminder.data.storage.AppDatabase
import com.example.waterreminder.data.storage.PreferencesManager
import com.example.waterreminder.navigation.AppNavGraph
import com.example.waterreminder.ui.theme.WaterReminderTheme
import com.example.waterreminder.worker.ReminderWorker
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

class MainActivity : ComponentActivity() {

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ -> }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Request notification permission for Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        val prefsManager = PreferencesManager(applicationContext)
        val database = AppDatabase.getDatabase(applicationContext)
        val weatherApi = WeatherApi.create()
        val repository = WaterRepository(prefsManager, database.waterDao(), weatherApi)

        setContent {
            val themeColorValue by prefsManager.getThemeColor().collectAsState(initial = 0xFF2196F3)
            WaterReminderTheme(primaryColor = Color(themeColorValue)) {
                val currentUser by repository.currentUser.collectAsState(initial = "")
                
                LaunchedEffect(currentUser) {
                    if (currentUser.isNotEmpty()) {
                        // 1. Check and reset daily intake if date changed
                        repository.checkAndResetDailyIntake(currentUser)
                        
                        // 2. Schedule reminders
                        scheduleReminders(currentUser)
                    } else {
                        cancelReminders()
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavGraph(repository)
                }
            }
        }
    }

    private suspend fun scheduleReminders(username: String) {
        val prefs = PreferencesManager(applicationContext)
        val isEnabled = prefs.isReminderEnabled(username).first()
        if (!isEnabled) {
            cancelReminders()
            return
        }

        val interval = prefs.getReminderInterval(username).first()
        val startHour = prefs.getReminderStart(username).first()
        val endHour = prefs.getReminderEnd(username).first()

        val inputData = Data.Builder()
            .putInt("startHour", startHour)
            .putInt("endHour", endHour)
            .build()

        val workManager = WorkManager.getInstance(applicationContext)
        val reminderRequest = PeriodicWorkRequestBuilder<ReminderWorker>(
            interval.toLong(), TimeUnit.MINUTES
        )
            .setInputData(inputData)
            .setConstraints(Constraints.Builder()
                .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
                .build())
            .build()

        workManager.enqueueUniquePeriodicWork(
            "water_reminder_$username",
            ExistingPeriodicWorkPolicy.UPDATE,
            reminderRequest
        )
    }

    private fun cancelReminders() {
        WorkManager.getInstance(applicationContext).cancelAllWork()
    }
}
