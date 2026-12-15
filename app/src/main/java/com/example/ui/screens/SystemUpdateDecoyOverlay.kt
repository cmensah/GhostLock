package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.StealthOledBlack
import kotlinx.coroutines.delay

/**
 * Credible dark Android OS system update decoy screen rendered beneath the invisible
 * GhostLock gesture listener.
 */
@Composable
fun SystemUpdateDecoyOverlay(
  modifier: Modifier = Modifier
) {
  var progressPercent by remember { mutableIntStateOf(17) }

  LaunchedEffect(Unit) {
    while (true) {
      delay(4500L)
      progressPercent = if (progressPercent >= 89) 19 else progressPercent + 1
    }
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(StealthOledBlack)
      .padding(32.dp)
      .testTag("system_update_decoy_overlay"),
    contentAlignment = Alignment.Center
  ) {
    Column(
      modifier = Modifier.widthIn(max = 320.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center
    ) {
      Box(
        modifier = Modifier
          .size(64.dp)
          .background(Color(0xFF141B24), CircleShape),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = Icons.Default.SystemUpdate,
          contentDescription = null,
          tint = Color(0xFF8AB4F8),
          modifier = Modifier.size(34.dp)
        )
      }

      Spacer(modifier = Modifier.height(26.dp))

      Text(
        text = stringResource(R.string.update_decoy_title),
        color = Color(0xFFE8EAED),
        fontSize = 18.sp,
        fontWeight = FontWeight.Medium,
        textAlign = TextAlign.Center
      )

      Spacer(modifier = Modifier.height(18.dp))

      LinearProgressIndicator(
        progress = { progressPercent / 100f },
        modifier = Modifier
          .fillMaxWidth()
          .height(5.dp)
          .clip(RoundedCornerShape(3.dp)),
        color = Color(0xFF8AB4F8),
        trackColor = Color(0xFF20252C)
      )

      Spacer(modifier = Modifier.height(12.dp))

      Text(
        text = stringResource(R.string.update_decoy_step, progressPercent),
        color = Color(0xFF9AA0A6),
        fontFamily = JetBrainsMonoFontFamily,
        fontSize = 12.sp,
        textAlign = TextAlign.Center
      )

      Spacer(modifier = Modifier.height(28.dp))

      Text(
        text = stringResource(R.string.update_decoy_subtitle),
        color = Color(0xFF6B7280),
        fontSize = 12.sp,
        lineHeight = 18.sp,
        textAlign = TextAlign.Center
      )
    }
  }
}
