package com.example.data

import kotlinx.coroutines.flow.Flow

class AppRepository(private val lockedAppDao: LockedAppDao, private val intruderLogDao: IntruderLogDao) {

  val allAppsFlow: Flow<List<LockedAppEntity>> = lockedAppDao.observeAllApps()
  val intruderLogsFlow: Flow<List<IntruderLogEntity>> = intruderLogDao.observeLogs()

  suspend fun initializeDefaultAppsIfNeeded() {
    val existing = lockedAppDao.getAllApps()
    if (existing.isEmpty()) {
      val defaultApps =
        listOf(
          LockedAppEntity("com.whatsapp", "WhatsApp", "Social", true, "ic_chat"),
          LockedAppEntity("com.instagram.android", "Instagram", "Social", true, "ic_camera"),
          LockedAppEntity("com.google.android.apps.nbu.paisa.user", "Google Pay / UPI", "Finance", true, "ic_payments"),
          LockedAppEntity("com.google.android.apps.photos", "Gallery & Photos", "Gallery", true, "ic_photo"),
          LockedAppEntity("org.telegram.messenger", "Telegram", "Social", false, "ic_send"),
          LockedAppEntity("com.google.android.gm", "Gmail", "Work", false, "ic_email"),
          LockedAppEntity("com.android.settings", "System Settings", "System", true, "ic_settings"),
          LockedAppEntity("com.facebook.katana", "Facebook", "Social", false, "ic_group"),
          LockedAppEntity("com.phonepe.app", "PhonePe", "Finance", true, "ic_account_balance"),
          LockedAppEntity("com.sec.android.app.popupcalculator", "Calculator", "System", false, "ic_calculate"),
          LockedAppEntity("com.whatsapp.w4b", "WhatsApp Business", "Work", false, "ic_business"),
          LockedAppEntity("com.spotify.music", "Spotify Music", "Media", false, "ic_music")
        )
      lockedAppDao.insertApps(defaultApps)
    }
  }

  suspend fun updateAppLockStatus(packageName: String, isLocked: Boolean) {
    val app = lockedAppDao.getApp(packageName)
    if (app != null) {
      lockedAppDao.updateApp(app.copy(isLocked = isLocked))
    }
  }

  suspend fun insertIntruderLog(log: IntruderLogEntity) {
    intruderLogDao.insertLog(log)
  }

  suspend fun deleteIntruderLog(id: Long) {
    intruderLogDao.deleteLog(id)
  }

  suspend fun clearIntruderLogs() {
    intruderLogDao.clearAllLogs()
  }
}
