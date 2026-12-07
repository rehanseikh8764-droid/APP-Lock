package com.example.ui.screens

import android.content.Context
import android.os.Vibrator
import android.os.VibrationEffect
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.LockedAppEntity
import com.example.ui.viewmodel.AppLockViewModel

@Composable
fun LockScreenOverlay(
  app: LockedAppEntity,
  viewModel: AppLockViewModel,
  onUnlocked: () -> Unit
) {
  val context = LocalContext.current
  val lockType by viewModel.lockType.collectAsState()
  val wrongAttempts by viewModel.wrongAttemptsCount.collectAsState()
  val isFakeCrash by viewModel.isFakeCrash.collectAsState()

  var enteredCode by remember { mutableStateOf("") }
  var enteredPassword by remember { mutableStateOf("") }
  var selectedPattern by remember { mutableStateOf(listOf<Int>()) }
  var showError by remember { mutableStateOf(false) }
  var showFakeCrashDialog by remember { mutableStateOf(false) }

  val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator

  fun vibratePhone() {
    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
      vibrator?.vibrate(VibrationEffect.createOneShot(100, VibrationEffect.DEFAULT_AMPLITUDE))
    } else {
      @Suppress("DEPRECATION")
      vibrator?.vibrate(100)
    }
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .padding(24.dp),
    contentAlignment = Alignment.Center
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .widthIn(max = 420.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center
    ) {
      Box(
        modifier = Modifier
          .size(80.dp)
          .clip(CircleShape)
          .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = when (lockType) {
            "Pattern" -> Icons.Default.GridOn
            "Password" -> Icons.Default.Password
            "Fingerprint / Biometric" -> Icons.Default.Fingerprint
            else -> Icons.Default.Lock
          },
          contentDescription = "Locked",
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(40.dp)
        )
      }

      Spacer(modifier = Modifier.height(16.dp))

      Text(
        text = app.appName,
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onBackground
      )

      Text(
        text = "Security Type: $lockType",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
      )

      Spacer(modifier = Modifier.height(24.dp))

      // Render Lock UI according to lockType
      when (lockType) {
        "PIN" -> {
          Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            for (i in 0 until 4) {
              val isFilled = i < enteredCode.length
              Box(
                modifier = Modifier
                  .size(18.dp)
                  .clip(CircleShape)
                  .background(
                    if (isFilled) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.surfaceVariant
                  )
                  .border(
                    width = 2.dp,
                    color = if (showError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                    shape = CircleShape
                  )
              )
            }
          }
        }
        "Password" -> {
          OutlinedTextField(
            value = enteredPassword,
            onValueChange = { enteredPassword = it },
            label = { Text("Enter Master Password") },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
          )
          Spacer(modifier = Modifier.height(12.dp))
          Button(
            onClick = {
              viewModel.verifyCredentials(
                inputPassword = enteredPassword,
                context = context,
                onSuccess = { onUnlocked() },
                onFailure = {
                  vibratePhone()
                  showError = true
                  if (isFakeCrash) showFakeCrashDialog = true
                  enteredPassword = ""
                }
              )
            },
            modifier = Modifier.fillMaxWidth()
          ) {
            Text("Unlock App")
          }
        }
        "Pattern" -> {
          Text(
            text = "Connect dots in your pattern sequence",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.primary
          )
          Spacer(modifier = Modifier.height(12.dp))
          Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            for (row in 0..2) {
              Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                for (col in 0..2) {
                  val index = row * 3 + col
                  val isSelected = selectedPattern.contains(index)
                  Box(
                    modifier = Modifier
                      .size(56.dp)
                      .clip(CircleShape)
                      .background(
                        if (isSelected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surfaceVariant
                      )
                      .clickable {
                        vibratePhone()
                        if (!selectedPattern.contains(index)) {
                          selectedPattern = selectedPattern + index
                          if (selectedPattern.size >= 4) {
                            viewModel.verifyCredentials(
                              inputPattern = selectedPattern,
                              context = context,
                              onSuccess = { onUnlocked() },
                              onFailure = {
                                vibratePhone()
                                showError = true
                                if (isFakeCrash) showFakeCrashDialog = true
                                selectedPattern = emptyList()
                              }
                            )
                          }
                        }
                      },
                    contentAlignment = Alignment.Center
                  ) {
                    Text(
                      text = "${index + 1}",
                      color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                      fontWeight = FontWeight.Bold
                    )
                  }
                }
              }
            }
          }
          Spacer(modifier = Modifier.height(8.dp))
          TextButton(onClick = { selectedPattern = emptyList() }) {
            Text("Reset Pattern")
          }
        }
        "Fingerprint / Biometric" -> {
          Box(
            modifier = Modifier
              .size(90.dp)
              .clip(CircleShape)
              .background(MaterialTheme.colorScheme.primaryContainer)
              .clickable {
                vibratePhone()
                viewModel.verifyCredentials(
                  isBiometric = true,
                  context = context,
                  onSuccess = { onUnlocked() },
                  onFailure = {
                    vibratePhone()
                    showError = true
                  }
                )
              },
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Default.Fingerprint,
              contentDescription = "Scan Fingerprint",
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(50.dp)
            )
          }
          Spacer(modifier = Modifier.height(16.dp))
          Text("Tap fingerprint sensor or icon to unlock", style = MaterialTheme.typography.bodySmall)
        }
      }

      if (wrongAttempts > 0) {
        Spacer(modifier = Modifier.height(12.dp))
        Text(
          text = "Wrong passcode! ($wrongAttempts attempt${if (wrongAttempts > 1) "s" else ""})",
          color = MaterialTheme.colorScheme.error,
          style = MaterialTheme.typography.bodySmall,
          fontWeight = FontWeight.SemiBold
        )
      }

      if (lockType == "PIN") {
        Spacer(modifier = Modifier.height(24.dp))
        val buttons = listOf(
          listOf("1", "2", "3"),
          listOf("4", "5", "6"),
          listOf("7", "8", "9"),
          listOf("FP", "0", "DEL")
        )

        buttons.forEach { row ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
          ) {
            row.forEach { label ->
              KeypadButton(
                label = label,
                onClick = {
                  vibratePhone()
                  when (label) {
                    "DEL" -> {
                      if (enteredCode.isNotEmpty()) {
                        enteredCode = enteredCode.dropLast(1)
                      }
                    }
                    "FP" -> {
                      viewModel.verifyCredentials(
                        isBiometric = true,
                        context = context,
                        onSuccess = { onUnlocked() },
                        onFailure = {
                          showError = true
                          vibratePhone()
                        }
                      )
                    }
                    else -> {
                      if (enteredCode.length < 4) {
                        enteredCode += label
                        if (enteredCode.length == 4) {
                          viewModel.verifyCredentials(
                            inputPin = enteredCode,
                            context = context,
                            onSuccess = { onUnlocked() },
                            onFailure = {
                              vibratePhone()
                              showError = true
                              if (isFakeCrash) {
                                showFakeCrashDialog = true
                              }
                              enteredCode = ""
                            }
                          )
                        }
                      }
                    }
                  }
                }
              )
            }
          }
          Spacer(modifier = Modifier.height(10.dp))
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      TextButton(
        onClick = { viewModel.dismissLockScreen() }
      ) {
        Icon(Icons.Default.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text("Cancel / Return to Vault")
      }
    }
  }

  if (showFakeCrashDialog) {
    AlertDialog(
      onDismissRequest = { showFakeCrashDialog = false },
      title = { Text("${app.appName} keeps stopping") },
      text = { Text("App has encountered an unexpected security exception and must close.") },
      confirmButton = {
        Button(
          onClick = {
            showFakeCrashDialog = false
            viewModel.dismissLockScreen()
          }
        ) {
          Text("Close App")
        }
      }
    )
  }
}

@Composable
fun KeypadButton(label: String, onClick: () -> Unit) {
  val isSpecial = label == "DEL" || label == "FP"
  Box(
    modifier = Modifier
      .size(64.dp)
      .clip(CircleShape)
      .background(
        if (isSpecial) MaterialTheme.colorScheme.surfaceVariant
        else MaterialTheme.colorScheme.surfaceContainerHigh
      )
      .clickable(onClick = onClick),
    contentAlignment = Alignment.Center
  ) {
    if (label == "FP") {
      Icon(
        imageVector = Icons.Default.Fingerprint,
        contentDescription = "Fingerprint",
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(28.dp)
      )
    } else if (label == "DEL") {
      Icon(
        imageVector = Icons.Default.Backspace,
        contentDescription = "Delete",
        tint = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.size(22.dp)
      )
    } else {
      Text(
        text = label,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface
      )
    }
  }
}
