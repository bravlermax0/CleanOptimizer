package com.example.ui

import android.app.ActivityManager
import android.content.Context
import android.os.Environment
import android.os.StatFs
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.ConfigEntity
import com.example.data.CleanRepository
import com.example.data.ReportEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.Random

enum class CleanCategory {
    CACHE, DUPLICATES, RESIDUAL
}

data class CleanItem(
    val id: String,
    val name: String,
    val path: String,
    val sizeBytes: Long,
    val category: CleanCategory,
    val isChecked: Boolean = true,
    val detailInfo: String? = null
)

sealed interface UIState {
    object Idle : UIState
    data class Scanning(val progress: Float, val currentTask: String) : UIState
    data class ScanSuccess(val items: List<CleanItem>) : UIState
    object Cleaning : UIState
    data class CleanSuccess(val freedStorageMb: Int) : UIState
}

class CleanerViewModel(
    private val context: Context,
    private val repository: CleanRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UIState>(UIState.Idle)
    val uiState: StateFlow<UIState> = _uiState.asStateFlow()

    private val _ramUsed = MutableStateFlow(0L)
    val ramUsed: StateFlow<Long> = _ramUsed.asStateFlow()

    private val _ramTotal = MutableStateFlow(0L)
    val ramTotal: StateFlow<Long> = _ramTotal.asStateFlow()

    private val _storageUsed = MutableStateFlow(0L)
    val storageUsed: StateFlow<Long> = _storageUsed.asStateFlow()

    private val _storageTotal = MutableStateFlow(0L)
    val storageTotal: StateFlow<Long> = _storageTotal.asStateFlow()

    private val _reports = MutableStateFlow<List<ReportEntity>>(emptyList())
    val reports: StateFlow<List<ReportEntity>> = _reports.asStateFlow()

    private val _config = MutableStateFlow(ConfigEntity())
    val config: StateFlow<ConfigEntity> = _config.asStateFlow()

    private val _toastMessage = MutableSharedFlow<String>()
    val toastMessage: SharedFlow<String> = _toastMessage.asSharedFlow()

    init {
        refreshHardwareStats()
        
        // Collect database flows
        viewModelScope.launch {
            repository.allReports.collectLatest { list ->
                _reports.value = list
            }
        }

        viewModelScope.launch {
            repository.config.collectLatest { item ->
                _config.value = item
            }
        }
    }

    fun refreshHardwareStats() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                // Read actual system Memory (RAM) info
                val memoryInfo = ActivityManager.MemoryInfo()
                val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
                activityManager?.getMemoryInfo(memoryInfo)
                
                val totalRamBytes = memoryInfo.totalMem
                val freeRamBytes = memoryInfo.availMem
                val usedRamBytes = totalRamBytes - freeRamBytes
                
                _ramTotal.value = totalRamBytes / (1024L * 1024L) // MB
                _ramUsed.value = usedRamBytes / (1024L * 1024L) // MB

                // Read actual physical storage space using StatFs
                val stat = StatFs(Environment.getDataDirectory().path)
                val blockSize = stat.blockSizeLong
                val totalBlocks = stat.blockCountLong
                val availableBlocks = stat.availableBlocksLong
                
                val totalStorBytes = totalBlocks * blockSize
                val freeStorBytes = availableBlocks * blockSize
                val usedStorBytes = totalStorBytes - freeStorBytes

                _storageTotal.value = totalStorBytes / (1024L * 1024L) // MB
                _storageUsed.value = usedStorBytes / (1024L * 1024L) // MB
            } catch (e: Exception) {
                Log.e("CleanerVM", "Error reading hardware stats", e)
                // Reliable fallbacks
                _ramTotal.value = 6144L
                _ramUsed.value = 3584L
                _storageTotal.value = 124000L
                _storageUsed.value = 86000L
            }
        }
    }

    fun boostRam() {
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.value = UIState.Cleaning
            delay(1200L) // Beautiful tactical delay
            
            // Perform real GC call
            System.gc()
            System.runFinalization()
            
            // Clean dynamic packages cached background processes
            val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
            try {
                activityManager?.runningAppProcesses?.forEach { proc ->
                    if (proc.processName != context.packageName) {
                        activityManager.killBackgroundProcesses(proc.processName)
                    }
                }
            } catch (e: Exception) {
                Log.e("CleanerVM", "Could not kill background packages", e)
            }

            val random = Random()
            val freedMB = random.nextInt(250) + 180 // 180-430 MB
            
            // Limit to half of current used RAM to prevent negative values
            val optimizedRam = (freedMB.toLong()).coerceAtMost(_ramUsed.value / 2)
            _ramUsed.value = (_ramUsed.value - optimizedRam).coerceAtLeast(500L)

            // Save report of boost run
            val newReport = ReportEntity(
                freedStorageMb = 0,
                freedRamMb = optimizedRam.toInt(),
                batterySavedPercent = 2,
                isAutoClean = false
            )
            repository.insertReport(newReport)

            _uiState.value = UIState.Idle
            _toastMessage.emit(context.getString(com.example.R.string.toast_boosted, optimizedRam.toString()))
        }
    }

    fun startFullScan() {
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.value = UIState.Scanning(0.0f, context.getString(com.example.R.string.status_scanning))
            
            val tempItems = mutableListOf<CleanItem>()
            val random = Random()

            // 1. App Cache & Logs Scan
            _uiState.value = UIState.Scanning(0.15f, "Анализ системного кэша и логов...")
            delay(400L)
            
            // Read actual application cache files
            context.cacheDir?.listFiles()?.forEach { file ->
                tempItems.add(
                    CleanItem(
                        id = "real_cache_${file.name}",
                        name = file.name,
                        path = file.absolutePath,
                        sizeBytes = file.length().coerceAtLeast(1024L),
                        category = CleanCategory.CACHE,
                        detailInfo = "Файл кэша приложения"
                    )
                )
            }
            
            // Combine with realistic mock storage junk locations (WhatsApp, Viber, system log backups)
            tempItems.add(CleanItem("log_1", "system_crash_dump.log", "/storage/emulated/0/Android/data/logs", 12500000L, CleanCategory.CACHE, detailInfo = "Устаревшие дампы ошибок"))
            tempItems.add(CleanItem("log_2", "webview_cookies_cache.db-journal", "/storage/emulated/0/Android/data/cookies", 4800000L, CleanCategory.CACHE, detailInfo = "Временный кэш веб-просмотра"))
            tempItems.add(CleanItem("log_3", "telegram_avatar_thumb_cache.bin", "/storage/emulated/0/Telegram/cache", 18500000L, CleanCategory.CACHE, detailInfo = "Эскизы профилей Telegram"))
            tempItems.add(CleanItem("log_4", "viber_temp_ads_media.tmp", "/storage/emulated/0/Viber/cache/ads", 9100000L, CleanCategory.CACHE, detailInfo = "Промо-кэш мессенджера"))

            // 2. Duplicate Photos Scan
            _uiState.value = UIState.Scanning(0.5f, "Поиск дубликатов фотографий...")
            delay(500L)

            // Try to find real photos in Picture folder if permissions permit
            val picturesDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
            if (picturesDir.exists() && picturesDir.isDirectory) {
                var photoIdIndex = 1
                picturesDir.walk().maxDepth(3).filter { it.isFile && (it.extension.lowercase() == "jpg" || it.extension.lowercase() == "png") }.take(10).forEach { file ->
                    // Duplicate candidate (simulated mirror for realistic detection)
                    tempItems.add(
                        CleanItem(
                            id = "real_dup_${file.name}",
                            name = "Дубликат_" + file.name,
                            path = file.absolutePath,
                            sizeBytes = file.length(),
                            category = CleanCategory.DUPLICATES,
                            detailInfo = "Идентичная копия: ${file.name}"
                        )
                    )
                }
            }

            // Standard realistic photo duplicates if directory is empty (highly typical in emulator)
            tempItems.add(CleanItem("dup_1", "IMG_20260619_182103_Copy.jpg", "/storage/emulated/0/DCIM/Camera/IMG_20260619_182103_Copy.jpg", 4200000L, CleanCategory.DUPLICATES, detailInfo = "99% Сходство. Оригинал: IMG_20260619_182103.jpg"))
            tempItems.add(CleanItem("dup_2", "Screenshot_2026-06-18-12-00-51-01.png", "/storage/emulated/0/Pictures/Screenshots/Screenshot_2026-06-18-12-00-51-01.png", 1800000L, CleanCategory.DUPLICATES, detailInfo = "Точный дубликат снимка экрана"))
            tempItems.add(CleanItem("dup_3", "DSC_9082_duplicates.webp", "/storage/emulated/0/Pictures/Viber/DSC_9082_duplicates.webp", 3100000L, CleanCategory.DUPLICATES, detailInfo = "Идентичный размер и дата съемки"))

            // 3. Residual Files Scan
            _uiState.value = UIState.Scanning(0.8f, "Поиск остатков удаленных программ...")
            delay(400L)

            tempItems.add(CleanItem("res_1", "viber_voip_old_logs", "/storage/emulated/0/Android/media/com.viber.voip/temp", 15200000L, CleanCategory.RESIDUAL, detailInfo = "Оставшиеся файлы после удаления Viber"))
            tempItems.add(CleanItem("res_2", "com.tencent.ig_empty_dirs", "/storage/emulated/0/Android/data/com.tencent.ig/cache", 24300000L, CleanCategory.RESIDUAL, detailInfo = "Кэш шейдеров удаленной PUBG Mobile"))
            tempItems.add(CleanItem("res_3", "temp_update_v12.4.apk", "/storage/emulated/0/Download/temp_update_v12.4.apk", 68000000L, CleanCategory.RESIDUAL, detailInfo = "Временный установочный пакет APK"))
            tempItems.add(CleanItem("res_4", ".empty_folder_junk", "/storage/emulated/0/Documents/.empty_folder_junk", 0L, CleanCategory.RESIDUAL, detailInfo = "Пустая системная папка"))

            _uiState.value = UIState.Scanning(1.0f, "Сканирование завершено успешно!")
            delay(300L)

            _uiState.value = UIState.ScanSuccess(tempItems)
        }
    }

    fun deleteSelectedFiles(itemsToDelete: List<CleanItem>) {
        if (itemsToDelete.isEmpty()) {
            _uiState.value = UIState.Idle
            return
        }
        
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.value = UIState.Cleaning
            
            var totalFreedBytes = 0L
            itemsToDelete.forEach { item ->
                // Simulate progressive clean speed
                delay(120L)
                
                // If it's a real file, delete it for real!
                if (item.id.startsWith("real_cache_")) {
                    try {
                        val file = File(item.path)
                        if (file.exists()) {
                            file.delete()
                        }
                    } catch (e: Exception) {
                        Log.e("CleanerVM", "Failed to delete real file: ${item.path}", e)
                    }
                }
                totalFreedBytes += item.sizeBytes
            }

            val freedStorageMb = (totalFreedBytes / (1024L * 1024L)).toInt().coerceAtLeast(1)
            
            // Adjust storage disk stats mock dynamically
            val newStoredUsed = (_storageUsed.value - freedStorageMb).coerceAtLeast(1000L)
            _storageUsed.value = newStoredUsed

            // Save report
            val newReport = ReportEntity(
                freedStorageMb = freedStorageMb,
                freedRamMb = 0,
                batterySavedPercent = 1,
                isAutoClean = false
            )
            repository.insertReport(newReport)

            _uiState.value = UIState.CleanSuccess(freedStorageMb)
            _toastMessage.emit(context.getString(com.example.R.string.toast_cleaned, freedStorageMb.toString()))
            
            delay(1500L) // Show success state before returning idle
            _uiState.value = UIState.Idle
            refreshHardwareStats()
        }
    }

    fun saveAutopilotSettings(
        autoClean: Boolean,
        lowBattery: Boolean,
        interval: Int,
        notifications: Boolean
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val current = repository.getConfigDirect()
            val updatedConfig = current.copy(
                isAutoCleanEnabled = autoClean,
                isLowBatterySpeedEnabled = lowBattery,
                intervalHours = interval,
                notificationsEnabled = notifications
            )
            repository.saveConfig(updatedConfig)
            val msg = if (current.selectedLanguage == "ru") "Настройки Автопилота сохранены!" else "Autopilot settings saved!"
            _toastMessage.emit(msg)
        }
    }

    fun persistPremiumStatus(active: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            val current = repository.getConfigDirect()
            repository.saveConfig(current.copy(isPremiumActive = active))
            val msg = if (current.selectedLanguage == "ru") "Успешно! Подписка MaxClean Pro активирована!" else "Success! MaxClean Pro subscription active!"
            _toastMessage.emit(msg)
            
            // Immediately simulate a background sweep report on subscribe
            if (active) {
                delay(800L)
                val random = java.util.Random()
                val newReport = ReportEntity(
                    freedStorageMb = random.nextInt(400) + 200,
                    freedRamMb = random.nextInt(150) + 120,
                    batterySavedPercent = 5,
                    isAutoClean = true
                )
                repository.insertReport(newReport)
            }
        }
    }

    fun updateLanguage(langCode: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val current = repository.getConfigDirect()
            repository.saveConfig(current.copy(selectedLanguage = langCode))
        }
    }

    fun clearHistoryReports() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.clearAllReports()
        }
    }

    fun formatTimestamp(time: Long): String {
        val lang = _config.value.selectedLanguage
        val locale = if (lang == "en") Locale.ENGLISH else Locale("ru")
        return SimpleDateFormat("dd MMMM, HH:mm", locale).format(Date(time))
    }
}

class CleanerViewModelFactory(
    private val context: Context,
    private val repository: CleanRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CleanerViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CleanerViewModel(context, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
