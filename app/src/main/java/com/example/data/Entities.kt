package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "locked_apps")
data class LockedAppEntity(
  @PrimaryKey val packageName: String,
  val appName: String,
  val category: String, // Social, Finance, Gallery, Work, System
  val isLocked: Boolean,
  val iconResName: String = "ic_lock"
)

@Entity(tableName = "intruder_logs")
data class IntruderLogEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val appName: String,
  val timestamp: Long,
  val imagePath: String,
  val wrongAttempts: Int
)
