package com.example.waterreminder.data.storage.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "water_records")
data class WaterRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val username: String,
    val amount: Int,
    val timestamp: Long = System.currentTimeMillis()
)
