package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.AppLockViewModel

class MainActivity : ComponentActivity() {
  private val viewModel: AppLockViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        MainAppContent(viewModel)
      }
    }
  }
}

@Composable
fun MainAppContent(viewModel: AppLockViewModel) {
  var currentTab by remember { mutableIntStateOf(0) }
  val activeLockApp by viewModel.activeLockApp.collectAsStateWithLifecycle()
  val isStealthMode by viewModel.isStealthMode.collectAsStateWithLifecycle()
  val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

  val snackbarHostState = remember { SnackbarHostState() }

  LaunchedEffect(toastMessage) {
    toastMessage?.let {
      snackbarHostState.showSnackbar(it)
      viewModel.clearToast()
    }
  }

  Box(modifier = Modifier.fillMaxSize()) {
    if (isStealthMode) {
      CalculatorDisguiseScreen(
        viewModel = viewModel,
        onDisableDisguise = { viewModel.setStealthMode(false) }
      )
    } else {
      Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
          NavigationBar {
            NavigationBarItem(
              selected = currentTab == 0,
              onClick = { currentTab = 0 },
              icon = { Icon(Icons.Default.Apps, contentDescription = "Apps") },
              label = { Text("App Lock") }
            )
            NavigationBarItem(
              selected = currentTab == 1,
              onClick = { currentTab = 1 },
              icon = { Icon(Icons.Default.CameraAlt, contentDescription = "Intruders") },
              label = { Text("Intruders") }
            )
            NavigationBarItem(
              selected = currentTab == 2,
              onClick = { currentTab = 2 },
              icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
              label = { Text("Settings") }
            )
          }
        }
      ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
          when (currentTab) {
            0 -> HomeScreen(viewModel)
            1 -> IntruderLogsScreen(viewModel)
            2 -> SettingsScreen(viewModel)
          }
        }
      }
    }

    activeLockApp?.let { app ->
      LockScreenOverlay(
        app = app,
        viewModel = viewModel,
        onUnlocked = {
          viewModel.dismissLockScreen()
        }
      )
    }
  }
}
