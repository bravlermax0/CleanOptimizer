package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CleanRepository(private val cleanDao: CleanDao) {

    val allReports: Flow<List<ReportEntity>> = cleanDao.getAllReports()

    val config: Flow<ConfigEntity> = cleanDao.getConfig().map { it ?: ConfigEntity() }

    suspend fun insertReport(report: ReportEntity) {
        cleanDao.insertReport(report)
    }

    suspend fun clearAllReports() {
        cleanDao.clearAllReports()
    }

    suspend fun getConfigDirect(): ConfigEntity {
        return cleanDao.getConfigDirect() ?: ConfigEntity()
    }

    suspend fun saveConfig(config: ConfigEntity) {
        cleanDao.insertConfig(config)
    }
}
