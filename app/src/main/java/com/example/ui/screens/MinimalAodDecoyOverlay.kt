package com.example.ui.screens

import android.content.Context
import android.os.BatteryManager
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryStd
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.StealthOledBlack
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Minimalist dim OLED Always-On Display decoy with periodic pixel shifting to avoid burn-in.
 */
@Composable
fun MinimalAodDecoyOverlay(
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
  var shiftStep by remember { mutableIntStateOf(0) }

  LaunchedEffect(Unit) {
    while (true) {
      delay(30_000L)
      nowMs = System.currentTimeMillis()
      shiftStep = (shiftStep + 1) % 6
    }
  }

  val batteryPct = remember(nowMs) {
    runCatching {
      val bm = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
      bm?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)?.coerceIn(1, 100) ?: 68
    }.getOrDefault(68)
  }

  val timeText = remember(nowMs) {
    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(nowMs))
  }
  val dateText = remember(nowMs) {
    SimpleDateFormat("EEE, d MMM", Locale.getDefault()).format(Date(nowMs))
  }

  // Subtle burn-in protection shift pattern
  val (dx, dy) = when (shiftStep) {
    0 -> 0 to -36
    1 -> 12 to -24
    2 -> -10 to -12
    3 -> 8 to -42
    4 -> -12 to -28
    else -> 4 to -18
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(StealthOledBlack)
      .testTag("minimal_aod_decoy_overlay"),
    contentAlignment = Alignment.Center
  ) {
    Column(
      modifier = Modifier.offset { IntOffset(dx, dy) },
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center
    ) {
      Text(
        text = timeText,
        color = Color(0xFF9E9E9E),
        fontFamily = JetBrainsMonoFontFamily,
        fontSize = 62.sp,
        fontWeight = FontWeight.Light,
        letterSpacing = 2.sp
      )

      Spacer(modifier = Modifier.height(6.dp))

      Text(
        text = dateText,
        color = Color(0xFF686868),
        fontSize = 15.sp,
        fontWeight = FontWeight.Normal
      )

      Spacer(modifier = Modifier.height(22.dp))

      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Default.BatteryStd,
          contentDescription = null,
          tint = Color(0xFF5A5A5A),
          modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
          text = stringResource(R.string.aod_battery_format, batteryPct),
          color = Color(0xFF5A5A5A),
          fontFamily = JetBrainsMonoFontFamily,
          fontSize = 12.sp
        )
      }
    }
  }
}
