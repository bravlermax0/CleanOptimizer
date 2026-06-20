package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CleanDao {
    @Query("SELECT * FROM cleaning_reports ORDER BY timestamp DESC")
    fun getAllReports(): Flow<List<ReportEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReport(report: ReportEntity)

    @Query("DELETE FROM cleaning_reports")
    suspend fun clearAllReports()

    @Query("SELECT * FROM autopilot_config WHERE id = 1 LIMIT 1")
    fun getConfig(): Flow<ConfigEntity?>

    @Query("SELECT * FROM autopilot_config WHERE id = 1 LIMIT 1")
    suspend fun getConfigDirect(): ConfigEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConfig(config: ConfigEntity)
}
