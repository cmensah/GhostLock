package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.FailsafeCorner
import com.example.data.model.SecurityConfig
import com.example.data.model.UnlockType
import com.example.ui.dialogs.LanguageSelectorDialog
import com.example.ui.dialogs.QuadrantTrainerDialog
import com.example.ui.dialogs.SymbolTrainerDialog
import com.example.ui.dialogs.TapTrainerDialog
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberCyanPrimary
import com.example.ui.theme.CyberDarkBg
import com.example.ui.theme.CyberDarkSurface
import com.example.ui.theme.CyberDarkSurfaceVariant
import com.example.ui.theme.CyberGreen
import com.example.ui.theme.CyberOutline
import com.example.ui.theme.CyberRed
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.util.localizedShortName
import com.example.ui.viewmodel.LockUiState
import com.example.ui.viewmodel.LockViewModel

@Composable
fun OnboardingScreen(
  uiState: LockUiState,
  viewModel: LockViewModel,
  modifier: Modifier = Modifier
) {
  var currentStep by remember { mutableIntStateOf(1) }
  var showLanguageDialog by remember { mutableStateOf(false) }
  var selectedCorner by remember { mutableStateOf(uiState.config.failsafeCorner) }
  var pinInput by remember { mutableStateOf("") }
  var pinConfirm by remember { mutableStateOf("") }
  var pinErrorResId by remember { mutableStateOf<Int?>(null) }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(CyberDarkBg)
      .safeDrawingPadding()
      .padding(horizontal = 20.dp, vertical = 16.dp)
      .testTag("onboarding_screen"),
    contentAlignment = Alignment.TopCenter
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 560.dp),
      verticalArrangement = Arrangement.SpaceBetween
    ) {
      // Top Step Bar + Quick Language Button
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = stringResource(R.string.onboarding_step_format, currentStep, 3),
            color = CyberCyanPrimary,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
          )
          OutlinedButton(
            onClick = { showLanguageDialog = true },
            colors = ButtonDefaults.outlinedButtonColors(contentColor = CyberCyanPrimary),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.testTag("onboarding_language_button")
          ) {
            Icon(Icons.Default.Language, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = when (uiState.config.selectedLanguageTag) {
                "fr" -> "FR"
                "es" -> "ES"
                "de" -> "DE"
                "pt" -> "PT"
                "en" -> "EN"
                else -> "AUTO"
              },
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold
            )
          }
        }

        LinearProgressIndicator(
          progress = { currentStep / 3f },
          modifier = Modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(RoundedCornerShape(3.dp)),
          color = CyberCyanPrimary,
          trackColor = CyberDarkSurfaceVariant
        )
      }

      // Main Step Content
      Box(
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(vertical = 20.dp)
      ) {
        AnimatedContent(targetState = currentStep, label = "onboarding_step") { step ->
          when (step) {
            1 -> OnboardingWelcomeStep()
            2 -> OnboardingGestureStep(
              config = uiState.config,
              onSelectUnlockType = { viewModel.setUnlockType(it) },
              onCustomize = { viewModel.openTraining(it) }
            )
            else -> OnboardingPinStep(
              pinInput = pinInput,
              pinConfirm = pinConfirm,
              errorResId = pinErrorResId,
              selectedCorner = selectedCorner,
              onPinChange = {
                if (it.length <= 8 && it.all { c -> c.isDigit() }) {
                  pinInput = it
                  pinErrorResId = null
                }
              },
              onConfirmChange = {
                if (it.length <= 8 && it.all { c -> c.isDigit() }) {
                  pinConfirm = it
                  pinErrorResId = null
                }
              },
              onSelectCorner = { selectedCorner = it }
            )
          }
        }
      }

      // Bottom Action Controls
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        if (currentStep > 1) {
          OutlinedButton(
            onClick = { currentStep-- },
            modifier = Modifier
              .weight(1f)
              .height(52.dp)
              .testTag("onboarding_back_button"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondary)
          ) {
            Text(stringResource(R.string.onboarding_btn_back), fontWeight = FontWeight.SemiBold)
          }
        }

        Button(
          onClick = {
            if (currentStep < 3) {
              currentStep++
            } else {
              when {
                pinInput.length < 4 -> pinErrorResId = R.string.error_pin_too_short
                pinInput == SecurityConfig.DEFAULT_LEGACY_PIN -> pinErrorResId = R.string.error_default_pin_forbidden
                pinInput != pinConfirm -> pinErrorResId = R.string.error_pin_mismatch
                else -> viewModel.completeOnboarding(pinInput, selectedCorner)
              }
            }
          },
          modifier = Modifier
            .weight(if (currentStep > 1) 1.6f else 1f)
            .height(52.dp)
            .testTag("onboarding_next_button"),
          shape = RoundedCornerShape(14.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = CyberCyanPrimary,
            contentColor = Color.Black
          )
        ) {
          Text(
            text = if (currentStep < 3) {
              stringResource(R.string.onboarding_btn_next)
            } else {
              stringResource(R.string.onboarding_btn_finish)
            },
            fontWeight = FontWeight.ExtraBold,
            fontSize = 14.sp
          )
        }
      }
    }
  }

  if (showLanguageDialog) {
    LanguageSelectorDialog(
      currentTag = uiState.config.selectedLanguageTag,
      onSelectLanguage = {
        viewModel.setLanguage(it)
        showLanguageDialog = false
      },
      onDismiss = { showLanguageDialog = false }
    )
  }

  if (uiState.activeTrainingType == UnlockType.SYMBOL) {
    SymbolTrainerDialog(
      onDismiss = { viewModel.closeTraining() },
      onSaveSymbol = { points ->
        viewModel.recordTrainingPoints(points)
        viewModel.saveTrainedSymbol()
      }
    )
  }

  if (uiState.activeTrainingType == UnlockType.TAP_COUNT) {
    TapTrainerDialog(
      initialTapCount = uiState.config.savedTapCount,
      onDismiss = { viewModel.closeTraining() },
      onSaveTapCount = { count ->
        viewModel.updateTempTapCount(count)
        viewModel.saveTrainedTapCount()
      }
    )
  }

  if (uiState.activeTrainingType == UnlockType.QUADRANT_COMBO) {
    QuadrantTrainerDialog(
      initialCombo = uiState.config.savedQuadrantCombo,
      onDismiss = { viewModel.closeTraining() },
      onSaveCombo = { combo ->
        viewModel.clearTempQuadrants()
        combo.forEach { viewModel.appendTempQuadrant(it) }
        viewModel.saveTrainedQuadrantCombo()
      }
    )
  }
}

@Composable
private fun OnboardingWelcomeStep() {
  Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
    Box(
      modifier = Modifier
        .size(64.dp)
        .background(Color(0xFF003845), RoundedCornerShape(18.dp))
        .border(1.5.dp, CyberCyanPrimary, RoundedCornerShape(18.dp)),
      contentAlignment = Alignment.Center
    ) {
      Icon(Icons.Default.Shield, contentDescription = null, tint = CyberCyanPrimary, modifier = Modifier.size(34.dp))
    }

    Text(
      text = stringResource(R.string.onboarding_welcome_title),
      color = TextPrimary,
      fontFamily = SpaceGroteskFontFamily,
      fontSize = 24.sp,
      fontWeight = FontWeight.Bold,
      lineHeight = 30.sp
    )

    Text(
      text = stringResource(R.string.onboarding_welcome_desc),
      color = TextSecondary,
      fontSize = 14.sp,
      lineHeight = 20.sp
    )

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
      FeatureBulletCard(Icons.Default.Security, CyberGreen, stringResource(R.string.onboarding_feature_vault))
      FeatureBulletCard(Icons.Default.VisibilityOff, CyberCyanPrimary, stringResource(R.string.onboarding_feature_decoy))
      FeatureBulletCard(Icons.Default.Sensors, CyberAmber, stringResource(R.string.onboarding_feature_sensor))
    }
  }
}

@Composable
private fun FeatureBulletCard(icon: ImageVector, accent: Color, text: String) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .background(CyberDarkSurface, RoundedCornerShape(14.dp))
      .border(1.dp, CyberOutline, RoundedCornerShape(14.dp))
      .padding(14.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    Box(
      modifier = Modifier
        .size(34.dp)
        .background(accent.copy(alpha = 0.14f), CircleShape),
      contentAlignment = Alignment.Center
    ) {
      Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
    }
    Spacer(modifier = Modifier.width(12.dp))
    Text(text = text, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
  }
}

@Composable
private fun OnboardingGestureStep(
  config: SecurityConfig,
  onSelectUnlockType: (UnlockType) -> Unit,
  onCustomize: (UnlockType) -> Unit
) {
  Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
    Icon(Icons.Default.TouchApp, contentDescription = null, tint = CyberCyanPrimary, modifier = Modifier.size(36.dp))
    Text(
      text = stringResource(R.string.onboarding_gesture_title),
      color = TextPrimary,
      fontFamily = SpaceGroteskFontFamily,
      fontSize = 22.sp,
      fontWeight = FontWeight.Bold
    )
    Text(
      text = stringResource(R.string.onboarding_gesture_desc),
      color = TextSecondary,
      fontSize = 13.sp
    )

    UnlockType.entries.forEach { type ->
      val selected = config.activeUnlockType == type
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .clickable { onSelectUnlockType(type) }
          .testTag("onboarding_unlock_${type.name}"),
        colors = CardDefaults.cardColors(
          containerColor = if (selected) Color(0xFF002B36) else CyberDarkSurface
        ),
        shape = RoundedCornerShape(16.dp),
        border = CardDefaults.outlinedCardBorder().copy(
          brush = SolidColor(if (selected) CyberCyanPrimary else CyberOutline)
        )
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = when (type) {
                UnlockType.SYMBOL -> stringResource(R.string.unlock_symbol)
                UnlockType.TAP_COUNT -> stringResource(R.string.unlock_taps_format, config.savedTapCount)
                UnlockType.QUADRANT_COMBO -> stringResource(R.string.unlock_quadrants)
              },
              color = if (selected) CyberCyanPrimary else TextPrimary,
              fontSize = 15.sp,
              fontWeight = FontWeight.Bold
            )
            Text(
              text = when (type) {
                UnlockType.SYMBOL -> stringResource(R.string.unlock_symbol_desc)
                UnlockType.TAP_COUNT -> stringResource(R.string.unlock_taps_desc)
                UnlockType.QUADRANT_COMBO -> config.savedQuadrantCombo.joinToString(" \u2192 ") { "Q$it" }
              },
              color = TextSecondary,
              fontSize = 12.sp
            )
          }

          if (selected) {
            OutlinedButton(
              onClick = { onCustomize(type) },
              colors = ButtonDefaults.outlinedButtonColors(contentColor = CyberCyanPrimary),
              shape = RoundedCornerShape(10.dp)
            ) {
              Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text(stringResource(R.string.btn_edit_code), fontSize = 11.sp)
            }
          } else {
            Icon(
              Icons.Default.CheckCircle,
              contentDescription = null,
              tint = CyberOutline,
              modifier = Modifier.size(22.dp)
            )
          }
        }
      }
    }
  }
}

@Composable
private fun OnboardingPinStep(
  pinInput: String,
  pinConfirm: String,
  errorResId: Int?,
  selectedCorner: FailsafeCorner,
  onPinChange: (String) -> Unit,
  onConfirmChange: (String) -> Unit,
  onSelectCorner: (FailsafeCorner) -> Unit
) {
  Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
    Icon(Icons.Default.Key, contentDescription = null, tint = CyberAmber, modifier = Modifier.size(36.dp))
    Text(
      text = stringResource(R.string.onboarding_pin_title),
      color = TextPrimary,
      fontFamily = SpaceGroteskFontFamily,
      fontSize = 22.sp,
      fontWeight = FontWeight.Bold
    )
    Text(
      text = stringResource(R.string.onboarding_pin_desc),
      color = TextSecondary,
      fontSize = 13.sp
    )

    OutlinedTextField(
      value = pinInput,
      onValueChange = onPinChange,
      label = { Text(stringResource(R.string.label_new_pin)) },
      visualTransformation = PasswordVisualTransformation(),
      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
      singleLine = true,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("onboarding_pin_input"),
      colors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = CyberCyanPrimary,
        unfocusedBorderColor = CyberOutline,
        focusedContainerColor = CyberDarkSurfaceVariant,
        unfocusedContainerColor = CyberDarkSurfaceVariant,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary
      )
    )

    OutlinedTextField(
      value = pinConfirm,
      onValueChange = onConfirmChange,
      label = { Text(stringResource(R.string.label_confirm_pin)) },
      visualTransformation = PasswordVisualTransformation(),
      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
      singleLine = true,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("onboarding_pin_confirm"),
      colors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = CyberCyanPrimary,
        unfocusedBorderColor = CyberOutline,
        focusedContainerColor = CyberDarkSurfaceVariant,
        unfocusedContainerColor = CyberDarkSurfaceVariant,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary
      )
    )

    if (errorResId != null) {
      Text(
        text = stringResource(errorResId),
        color = CyberRed,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.testTag("onboarding_pin_error")
      )
    }

    Spacer(modifier = Modifier.height(4.dp))

    Text(
      text = stringResource(R.string.label_secret_corner),
      color = TextPrimary,
      fontSize = 13.sp,
      fontWeight = FontWeight.SemiBold
    )

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      FailsafeCorner.entries.forEach { corner ->
        val isSelected = selectedCorner == corner
        Box(
          modifier = Modifier
            .weight(1f)
            .height(48.dp)
            .background(
              color = if (isSelected) Color(0xFF332600) else CyberDarkSurfaceVariant,
              shape = RoundedCornerShape(10.dp)
            )
            .border(
              width = 1.dp,
              color = if (isSelected) CyberAmber else CyberOutline,
              shape = RoundedCornerShape(10.dp)
            )
            .clickable { onSelectCorner(corner) }
            .testTag("onboarding_corner_${corner.name}"),
          contentAlignment = Alignment.Center
        ) {
          Text(
            text = corner.localizedShortName(),
            color = if (isSelected) CyberAmber else TextPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
          )
        }
      }
    }
  }
}
