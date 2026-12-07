package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.ui.viewmodel.AppLockViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: AppLockViewModel) {
  val lockType by viewModel.lockType.collectAsState()
  val appIconTheme by viewModel.appIconTheme.collectAsState()
  val intruderThreshold by viewModel.intruderThreshold.collectAsState()
  val isStealthMode by viewModel.isStealthMode.collectAsState()
  val isFakeCrash by viewModel.isFakeCrash.collectAsState()

  var showLockTypeSelectionDialog by remember { mutableStateOf(false) }
  var showPinSetupDialog by remember { mutableStateOf(false) }
  var showPasswordSetupDialog by remember { mutableStateOf(false) }
  var showPatternSetupDialog by remember { mutableStateOf(false) }
  var showIconDisguiseDialog by remember { mutableStateOf(false) }

  var pinInput by remember { mutableStateOf("") }
  var passwordInput by remember { mutableStateOf("") }
  var patternInput by remember { mutableStateOf(listOf<Int>()) }

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("Security Settings", fontWeight = FontWeight.Bold) },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
      )
    }
  ) { padding ->
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(padding)
        .background(MaterialTheme.colorScheme.background)
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      item {
        Text(
          text = "Authentication & Security",
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.primary,
          fontWeight = FontWeight.Bold
        )
      }

      item {
        Card(
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
          Column {
            ListItem(
              headlineContent = { Text("Active Lock Security Type", fontWeight = FontWeight.SemiBold) },
              supportingContent = { Text("Current: $lockType (Tap to configure & set)") },
              leadingContent = { Icon(Icons.Default.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
              modifier = Modifier.clickable { showLockTypeSelectionDialog = true }
            )
          }
        }
      }

      item {
        Text(
          text = "App Icon Disguise (Anti-Spy / Decoy)",
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.primary,
          fontWeight = FontWeight.Bold
        )
      }

      item {
        Card(
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
          ListItem(
            headlineContent = { Text("Disguise App Icon", fontWeight = FontWeight.SemiBold) },
            supportingContent = { Text("Current Icon Theme: $appIconTheme") },
            leadingContent = { Icon(Icons.Default.Smartphone, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary) },
            trailingContent = {
              TextButton(onClick = { showIconDisguiseDialog = true }) {
                Text("Change Icon")
              }
            },
            modifier = Modifier.clickable { showIconDisguiseDialog = true }
          )
        }
      }

      item {
        Text(
          text = "Intruder Defense",
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.primary,
          fontWeight = FontWeight.Bold
        )
      }

      item {
        Card(
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
          ListItem(
            headlineContent = { Text("Intruder Selfie Trigger", fontWeight = FontWeight.SemiBold) },
            supportingContent = { Text("Capture selfie after $intruderThreshold wrong attempt${if (intruderThreshold > 1) "s" else ""}") },
            leadingContent = { Icon(Icons.Default.CameraAlt, contentDescription = null, tint = MaterialTheme.colorScheme.secondary) },
            trailingContent = {
              Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf(1, 2, 3).forEach { count ->
                  FilterChip(
                    selected = intruderThreshold == count,
                    onClick = { viewModel.setIntruderThreshold(count) },
                    label = { Text("$count") }
                  )
                }
              }
            }
          )
        }
      }

      item {
        Text(
          text = "Stealth & Advanced Features",
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.primary,
          fontWeight = FontWeight.Bold
        )
      }

      item {
        Card(
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
          Column {
            ListItem(
              headlineContent = { Text("Calculator Disguise Mode", fontWeight = FontWeight.SemiBold) },
              supportingContent = { Text("Disguise AppGuard Pro as a fully functioning calculator") },
              leadingContent = { Icon(Icons.Default.Calculate, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary) },
              trailingContent = {
                Switch(
                  checked = isStealthMode,
                  onCheckedChange = { viewModel.setStealthMode(it) }
                )
              }
            )
            Divider(color = MaterialTheme.colorScheme.surfaceVariant)
            ListItem(
              headlineContent = { Text("Fake Crash Dialog", fontWeight = FontWeight.SemiBold) },
              supportingContent = { Text("Show 'App has stopped' error on locked apps to trick intruders") },
              leadingContent = { Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
              trailingContent = {
                Switch(
                  checked = isFakeCrash,
                  onCheckedChange = { viewModel.setFakeCrash(it) }
                )
              }
            )
          }
        }
      }
    }
  }

  // 1. Select Lock Type Dialog
  if (showLockTypeSelectionDialog) {
    AlertDialog(
      onDismissRequest = { showLockTypeSelectionDialog = false },
      title = { Text("Choose Lock Security Type") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Text("Select the security lock you want to set up:")
          
          Button(
            onClick = {
              showLockTypeSelectionDialog = false
              showPinSetupDialog = true
            },
            modifier = Modifier.fillMaxWidth()
          ) {
            Icon(Icons.Default.Pin, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Set Up 4-Digit PIN")
          }

          Button(
            onClick = {
              showLockTypeSelectionDialog = false
              showPatternSetupDialog = true
            },
            modifier = Modifier.fillMaxWidth()
          ) {
            Icon(Icons.Default.GridOn, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Set Up Pattern Lock")
          }

          Button(
            onClick = {
              showLockTypeSelectionDialog = false
              showPasswordSetupDialog = true
            },
            modifier = Modifier.fillMaxWidth()
          ) {
            Icon(Icons.Default.Password, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Set Up Password")
          }

          OutlinedButton(
            onClick = {
              showLockTypeSelectionDialog = false
              viewModel.setBiometricLock()
            },
            modifier = Modifier.fillMaxWidth()
          ) {
            Icon(Icons.Default.Fingerprint, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Enable Fingerprint / Biometric")
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { showLockTypeSelectionDialog = false }) {
          Text("Cancel")
        }
      }
    )
  }

  // 2. PIN Setup Dialog
  if (showPinSetupDialog) {
    AlertDialog(
      onDismissRequest = { showPinSetupDialog = false },
      title = { Text("Set New 4-Digit PIN") },
      text = {
        Column {
          Text("Enter your new 4-digit security PIN:")
          Spacer(modifier = Modifier.height(8.dp))
          OutlinedTextField(
            value = pinInput,
            onValueChange = { if (it.length <= 4) pinInput = it },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            maxLines = 1
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            if (pinInput.length == 4) {
              viewModel.setMasterPin(pinInput)
              showPinSetupDialog = false
              pinInput = ""
            } else {
              viewModel.showToast("PIN must be exactly 4 digits")
            }
          }
        ) {
          Text("Save & Apply PIN")
        }
      },
      dismissButton = {
        TextButton(onClick = { showPinSetupDialog = false }) {
          Text("Cancel")
        }
      }
    )
  }

  // 3. Password Setup Dialog
  if (showPasswordSetupDialog) {
    AlertDialog(
      onDismissRequest = { showPasswordSetupDialog = false },
      title = { Text("Set New Master Password") },
      text = {
        Column {
          Text("Enter your new secure password:")
          Spacer(modifier = Modifier.height(8.dp))
          OutlinedTextField(
            value = passwordInput,
            onValueChange = { passwordInput = it },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            maxLines = 1
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            if (passwordInput.isNotBlank()) {
              viewModel.setMasterPassword(passwordInput)
              showPasswordSetupDialog = false
              passwordInput = ""
            } else {
              viewModel.showToast("Password cannot be empty")
            }
          }
        ) {
          Text("Save & Apply Password")
        }
      },
      dismissButton = {
        TextButton(onClick = { showPasswordSetupDialog = false }) {
          Text("Cancel")
        }
      }
    )
  }

  // 4. Pattern Setup Dialog
  if (showPatternSetupDialog) {
    AlertDialog(
      onDismissRequest = { showPatternSetupDialog = false },
      title = { Text("Draw & Set New Pattern") },
      text = {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text("Tap at least 4 dots in sequence to set your unlock pattern:")
          Spacer(modifier = Modifier.height(16.dp))
          
          Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            for (row in 0..2) {
              Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                for (col in 0..2) {
                  val idx = row * 3 + col
                  val selected = patternInput.contains(idx)
                  Box(
                    modifier = Modifier
                      .size(48.dp)
                      .clip(CircleShape)
                      .background(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                      .clickable {
                        if (!patternInput.contains(idx)) {
                          patternInput = patternInput + idx
                        }
                      },
                    contentAlignment = Alignment.Center
                  ) {
                    Text(
                      text = "${idx + 1}",
                      color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                      fontWeight = FontWeight.Bold
                    )
                  }
                }
              }
            }
          }
          Spacer(modifier = Modifier.height(12.dp))
          TextButton(onClick = { patternInput = emptyList() }) {
            Text("Clear Pattern")
          }
        }
      },
      confirmButton = {
        Button(
          onClick = {
            if (patternInput.size >= 4) {
              viewModel.setMasterPattern(patternInput)
              showPatternSetupDialog = false
              patternInput = emptyList()
            } else {
              viewModel.showToast("Select at least 4 dots for pattern")
            }
          }
        ) {
          Text("Save Pattern")
        }
      },
      dismissButton = {
        TextButton(onClick = { showPatternSetupDialog = false }) {
          Text("Cancel")
        }
      }
    )
  }

  // 5. App Icon Disguise Dialog
  if (showIconDisguiseDialog) {
    AlertDialog(
      onDismissRequest = { showIconDisguiseDialog = false },
      title = { Text("Choose Decoy App Icon") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          val themes = listOf(
            "Default (Shield Security)",
            "Calculator (Math Vault)",
            "Notes & Notepad",
            "Weather Forecast",
            "Music Player",
            "Camera & Photos",
            "Settings Gear"
          )
          themes.forEach { theme ->
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clickable {
                  viewModel.setAppIconTheme(theme)
                  showIconDisguiseDialog = false
                }
                .padding(vertical = 10.dp, horizontal = 8.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              RadioButton(
                selected = appIconTheme == theme,
                onClick = {
                  viewModel.setAppIconTheme(theme)
                  showIconDisguiseDialog = false
                }
              )
              Spacer(modifier = Modifier.width(12.dp))
              Text(text = theme, style = MaterialTheme.typography.bodyLarge)
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { showIconDisguiseDialog = false }) {
          Text("Close")
        }
      }
    )
  }
}
