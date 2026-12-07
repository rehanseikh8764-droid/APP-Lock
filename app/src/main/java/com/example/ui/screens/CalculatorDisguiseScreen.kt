package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.AppLockViewModel

@Composable
fun CalculatorDisguiseScreen(viewModel: AppLockViewModel, onDisableDisguise: () -> Unit) {
  var display by remember { mutableStateOf("0") }
  var expression by remember { mutableStateOf("") }

  fun onButtonClick(label: String) {
    when (label) {
      "C" -> {
        display = "0"
        expression = ""
      }
      "=" -> {
        if (display == "1234" || expression.contains("1234")) {
          viewModel.setStealthMode(false)
          onDisableDisguise()
        } else {
          try {
            display = if (display.contains(".")) display else (display.toLongOrNull() ?: 0).toString()
          } catch (e: Exception) {
            display = "Error"
          }
        }
      }
      else -> {
        if (display == "0") display = label else display += label
        expression += label
      }
    }
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .padding(16.dp)
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(bottom = 24.dp),
      verticalArrangement = Arrangement.Bottom,
      horizontalAlignment = Alignment.End
    ) {
      Text(
        text = display,
        style = MaterialTheme.typography.displayLarge,
        color = MaterialTheme.colorScheme.onBackground,
        textAlign = TextAlign.End,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 24.dp)
      )

      val rows = listOf(
        listOf("C", "(", ")", "/"),
        listOf("7", "8", "9", "×"),
        listOf("4", "5", "6", "-"),
        listOf("1", "2", "3", "+"),
        listOf("0", ".", "=")
      )

      rows.forEach { row ->
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceEvenly
        ) {
          row.forEach { label ->
            val isZero = label == "0"
            Box(
              modifier = Modifier
                .padding(6.dp)
                .size(if (isZero) 160.dp else 74.dp, 74.dp)
                .clip(RoundedCornerShape(37.dp))
                .background(
                  when (label) {
                    "C", "(", ")" -> MaterialTheme.colorScheme.surfaceVariant
                    "/", "×", "-", "+", "=" -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.surfaceContainerHigh
                  }
                )
                .clickable { onButtonClick(label) },
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = label,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = if (label == "=" || label == "+" || label == "-") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
              )
            }
          }
        }
      }
    }
  }
}
