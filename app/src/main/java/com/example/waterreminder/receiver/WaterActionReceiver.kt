package com.example.waterreminder.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.waterreminder.data.network.WeatherApi
import com.example.waterreminder.data.repository.WaterRepository
import com.example.waterreminder.data.storage.AppDatabase
import com.example.waterreminder.data.storage.PreferencesManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class WaterActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val amount = intent.getIntOfExtra("amount", 0)
        if (amount <= 0) return

        val prefsManager = PreferencesManager(context)
        val database = AppDatabase.getDatabase(context)
        val weatherApi = WeatherApi.create()
        val repository = WaterRepository(prefsManager, database.waterDao(), weatherApi)

        CoroutineScope(Dispatchers.IO).launch {
            val user = repository.currentUser.first()
            if (user.isNotEmpty()) {
                repository.addWater(amount, user)
            }
        }
    }

    private fun Intent.getIntOfExtra(name: String, defaultValue: Int): Int {
        return getIntExtra(name, defaultValue)
    }
}
