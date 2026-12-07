package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface LockedAppDao {
  @Query("SELECT * FROM locked_apps ORDER BY appName ASC")
  fun observeAllApps(): Flow<List<LockedAppEntity>>

  @Query("SELECT * FROM locked_apps")
  suspend fun getAllApps(): List<LockedAppEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertApps(apps: List<LockedAppEntity>)

  @Update
  suspend fun updateApp(app: LockedAppEntity)

  @Query("SELECT * FROM locked_apps WHERE packageName = :pkg")
  suspend fun getApp(pkg: String): LockedAppEntity?
}

@Dao
interface IntruderLogDao {
  @Query("SELECT * FROM intruder_logs ORDER BY timestamp DESC")
  fun observeLogs(): Flow<List<IntruderLogEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertLog(log: IntruderLogEntity)

  @Query("DELETE FROM intruder_logs WHERE id = :id")
  suspend fun deleteLog(id: Long)

  @Query("DELETE FROM intruder_logs")
  suspend fun clearAllLogs()
}
