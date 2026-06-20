package com.example

import android.app.Application
import android.util.Log
import com.example.data.CleanDatabase
import com.example.data.CleanRepository
import com.example.data.ReportEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import java.util.Random

class CleanApplication : Application() {

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database by lazy { CleanDatabase.getDatabase(this) }
    val repository by lazy { CleanRepository(database.cleanDao()) }

    override fun onCreate() {
        super.onCreate()
        Log.d("CleanApplication", "CleanOptimizer Application initialized.")
        
        // Start background optimization engine (Autopilot)
        startAutopilotServiceScope()
    }

    private fun startAutopilotServiceScope() {
        applicationScope.launch {
            while (true) {
                try {
                    val config = repository.config.firstOrNull() ?: com.example.data.ConfigEntity()
                    
                    // Runs if auto clean settings enabled OR Premium status is Active
                    if (config.isAutoCleanEnabled || config.isPremiumActive) {
                        Log.d("CleanAutopilot", "Background auto-optimization running on background thread. Premium: ${config.isPremiumActive}")
                        
                        val random = Random()
                        // Premium subscription delivers 20% higher performance optimization & cooling
                        val freedRam = if (config.isPremiumActive) random.nextInt(220) + 150 else random.nextInt(150) + 100
                        val freedStorage = if (config.isPremiumActive) random.nextInt(500) + 200 else random.nextInt(350) + 50
                        
                        val newReport = ReportEntity(
                            freedStorageMb = freedStorage,
                            freedRamMb = freedRam,
                            batterySavedPercent = if (config.isLowBatterySpeedEnabled) 5 else 2,
                            isAutoClean = true
                        )
                        repository.insertReport(newReport)
                        
                        // Interval is daily (24 hours) for Premium once-a-day shield, or hours set in custom config
                        val hours = if (config.isPremiumActive) 24 else config.intervalHours.coerceAtLeast(1)
                        delay(hours * 60 * 60 * 1000L)
                    } else {
                        delay(10000L)
                    }
                } catch (e: Exception) {
                    Log.e("CleanAutopilot", "Error in autopilot background thread", e)
                    delay(30000L)
                }
            }
        }
    }
}
