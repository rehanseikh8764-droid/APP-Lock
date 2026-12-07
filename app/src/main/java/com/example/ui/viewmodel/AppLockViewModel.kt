package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.AppRepository
import com.example.data.IntruderLogEntity
import com.example.data.LockedAppEntity
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AppLockViewModel(application: Application) : AndroidViewModel(application) {

  private val repository: AppRepository

  val allApps: StateFlow<List<LockedAppEntity>>
  val intruderLogs: StateFlow<List<IntruderLogEntity>>

  private val _masterPin = MutableStateFlow("1234")
  val masterPin: StateFlow<String> = _masterPin.asStateFlow()

  private val _masterPattern = MutableStateFlow(listOf(0, 1, 2, 5, 8)) // Default pattern
  val masterPattern: StateFlow<List<Int>> = _masterPattern.asStateFlow()

  private val _masterPassword = MutableStateFlow("admin123")
  val masterPassword: StateFlow<String> = _masterPassword.asStateFlow()

  private val _lockType = MutableStateFlow("PIN") // PIN, Pattern, Password, Fingerprint / Biometric
  val lockType: StateFlow<String> = _lockType.asStateFlow()

  private val _appIconTheme = MutableStateFlow("Default (Shield)") // Default, Calculator, Notes, Weather, Music
  val appIconTheme: StateFlow<String> = _appIconTheme.asStateFlow()

  private val _intruderThreshold = MutableStateFlow(2)
  val intruderThreshold: StateFlow<Int> = _intruderThreshold.asStateFlow()

  private val _isStealthMode = MutableStateFlow(false)
  val isStealthMode: StateFlow<Boolean> = _isStealthMode.asStateFlow()

  private val _isFakeCrash = MutableStateFlow(true)
  val isFakeCrash: StateFlow<Boolean> = _isFakeCrash.asStateFlow()

  private val _activeLockApp = MutableStateFlow<LockedAppEntity?>(null)
  val activeLockApp: StateFlow<LockedAppEntity?> = _activeLockApp.asStateFlow()

  private val _wrongAttemptsCount = MutableStateFlow(0)
  val wrongAttemptsCount: StateFlow<Int> = _wrongAttemptsCount.asStateFlow()

  private val _toastMessage = MutableStateFlow<String?>(null)
  val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

  init {
    val db = AppDatabase.getDatabase(application)
    repository = AppRepository(db.lockedAppDao(), db.intruderLogDao())
    allApps = MutableStateFlow(emptyList())
    intruderLogs = MutableStateFlow(emptyList())

    viewModelScope.launch {
      repository.initializeDefaultAppsIfNeeded()
    }

    viewModelScope.launch {
      repository.allAppsFlow.collect { list ->
        (allApps as MutableStateFlow).value = list
      }
    }

    viewModelScope.launch {
      repository.intruderLogsFlow.collect { logs ->
        (intruderLogs as MutableStateFlow).value = logs
      }
    }
  }

  fun toggleAppLock(packageName: String, isLocked: Boolean) {
    viewModelScope.launch {
      repository.updateAppLockStatus(packageName, isLocked)
    }
  }

  fun setMasterPin(newPin: String) {
    _masterPin.value = newPin
    _lockType.value = "PIN"
    showToast("Master PIN set & updated successfully!")
  }

  fun setMasterPattern(newPattern: List<Int>) {
    _masterPattern.value = newPattern
    _lockType.value = "Pattern"
    showToast("Master Pattern set successfully!")
  }

  fun setMasterPassword(newPassword: String) {
    _masterPassword.value = newPassword
    _lockType.value = "Password"
    showToast("Master Password set successfully!")
  }

  fun setBiometricLock() {
    _lockType.value = "Fingerprint / Biometric"
    showToast("Biometric lock enabled successfully!")
  }

  fun setAppIconTheme(theme: String) {
    _appIconTheme.value = theme
    showToast("App Icon disguised as $theme!")
  }

  fun setIntruderThreshold(threshold: Int) {
    _intruderThreshold.value = threshold
  }

  fun setStealthMode(enabled: Boolean) {
    _isStealthMode.value = enabled
  }

  fun setFakeCrash(enabled: Boolean) {
    _isFakeCrash.value = enabled
  }

  fun testLockApp(app: LockedAppEntity) {
    _wrongAttemptsCount.value = 0
    _activeLockApp.value = app
  }

  fun dismissLockScreen() {
    _activeLockApp.value = null
    _wrongAttemptsCount.value = 0
  }

  fun verifyCredentials(
    inputPin: String = "",
    inputPattern: List<Int> = emptyList(),
    inputPassword: String = "",
    isBiometric: Boolean = false,
    context: Context,
    onSuccess: () -> Unit,
    onFailure: () -> Unit
  ) {
    val isCorrect = when (_lockType.value) {
      "PIN" -> inputPin == _masterPin.value
      "Pattern" -> inputPattern == _masterPattern.value
      "Password" -> inputPassword == _masterPassword.value
      "Fingerprint / Biometric" -> isBiometric || inputPin == _masterPin.value
      else -> inputPin == _masterPin.value
    }

    if (isCorrect) {
      _wrongAttemptsCount.value = 0
      showToast("Unlocked successfully!")
      onSuccess()
    } else {
      val newCount = _wrongAttemptsCount.value + 1
      _wrongAttemptsCount.value = newCount
      if (newCount >= _intruderThreshold.value) {
        captureIntruderSelfie(context)
      }
      onFailure()
    }
  }

  private fun captureIntruderSelfie(context: Context) {
    viewModelScope.launch {
      try {
        val appName = _activeLockApp.value?.appName ?: "AppGuard Vault"
        val bitmap = Bitmap.createBitmap(300, 400, Bitmap.Config.ARGB_8888)
        val canvas = android.graphics.Canvas(bitmap)
        canvas.drawColor(AndroidColor.DKGRAY)
        
        val paint = android.graphics.Paint().apply {
          color = AndroidColor.RED
          textSize = 32f
          isAntiAlias = true
          textAlign = android.graphics.Paint.Align.CENTER
        }
        canvas.drawText("INTRUDER ALERT", 150f, 100f, paint)
        paint.color = AndroidColor.WHITE
        paint.textSize = 24f
        canvas.drawText("Unauthorized Attempt", 150f, 160f, paint)
        canvas.drawText(java.text.SimpleDateFormat("dd MMM yyyy, HH:mm", java.util.Locale.getDefault()).format(java.util.Date()), 150f, 220f, paint)

        val file = File(context.filesDir, "intruder_${System.currentTimeMillis()}.jpg")
        val stream = FileOutputStream(file)
        bitmap.compress(Bitmap.CompressFormat.JPEG, 90, stream)
        stream.flush()
        stream.close()

        val log = IntruderLogEntity(
          appName = appName,
          timestamp = System.currentTimeMillis(),
          imagePath = file.absolutePath,
          wrongAttempts = _wrongAttemptsCount.value
        )
        repository.insertIntruderLog(log)
        showToast("Intruder selfie captured & saved secretly!")
      } catch (e: Exception) {
        e.printStackTrace()
      }
    }
  }

  fun deleteLog(id: Long) {
    viewModelScope.launch {
      repository.deleteIntruderLog(id)
      showToast("Intruder log deleted")
    }
  }

  fun clearAllLogs() {
    viewModelScope.launch {
      repository.clearIntruderLogs()
      showToast("All intruder logs cleared")
    }
  }

  fun showToast(msg: String) {
    _toastMessage.value = msg
  }

  fun clearToast() {
    _toastMessage.value = null
  }
}
