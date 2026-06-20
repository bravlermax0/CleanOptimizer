package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cleaning_reports")
data class ReportEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val freedStorageMb: Int,
    val freedRamMb: Int,
    val batterySavedPercent: Int,
    val isAutoClean: Boolean
)

@Entity(tableName = "autopilot_config")
data class ConfigEntity(
    @PrimaryKey val id: Int = 1,
    val isAutoCleanEnabled: Boolean = false,
    val isLowBatterySpeedEnabled: Boolean = true,
    val intervalHours: Int = 6,
    val notificationsEnabled: Boolean = true,
    val selectedLanguage: String = "ru",
    val isPremiumActive: Boolean = false
)
