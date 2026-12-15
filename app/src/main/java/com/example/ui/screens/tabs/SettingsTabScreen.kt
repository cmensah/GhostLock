package com.example.ui.screens.tabs

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryAlert
import androidx.compose.material.icons.filled.BrightnessLow
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.BuildConfig
import com.example.R
import com.example.data.model.FailsafeCorner
import com.example.ui.dialogs.LanguageSelectorDialog
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberCyanPrimary
import com.example.ui.theme.CyberDarkSurface
import com.example.ui.theme.CyberDarkSurfaceVariant
import com.example.ui.theme.CyberGreen
import com.example.ui.theme.CyberOutline
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.util.localizedShortName
import com.example.ui.viewmodel.LockUiState
import com.example.ui.viewmodel.LockViewModel

@Composable
fun SettingsTabScreen(
  uiState: LockUiState,
  viewModel: LockViewModel,
  onNavigateToArm: () -> Unit,
  modifier: Modifier = Modifier
) {
  BackHandler {
    onNavigateToArm()
  }

  val config = uiState.config
  val scrollState = rememberScrollState()
  var showLanguageDialog by remember { mutableStateOf(false) }
  var showLicenseDialog by remember { mutableStateOf(false) }

  Column(
    modifier = modifier
      .fillMaxSize()
      .verticalScroll(scrollState)
      .padding(horizontal = 16.dp, vertical = 14.dp),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .widthIn(max = 600.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      // 1. Emergency Fail-Safe Card
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .testTag("failsafe_settings_card"),
        colors = CardDefaults.cardColors(containerColor = CyberDarkSurface),
        shape = RoundedCornerShape(18.dp),
        border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(CyberAmber.copy(alpha = 0.5f)))
      ) {
        Column(
          modifier = Modifier.padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Key, contentDescription = null, tint = CyberAmber, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text(
                text = stringResource(R.string.title_emergency_failsafe),
                color = TextPrimary,
                fontFamily = SpaceGroteskFontFamily,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
              )
              Text(
                text = stringResource(R.string.desc_emergency_failsafe),
                color = TextSecondary,
                fontSize = 11.sp
              )
            }
          }

          Text(
            text = stringResource(R.string.hint_emergency_corner),
            color = TextSecondary,
            fontSize = 12.sp
          )

          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
              text = stringResource(R.string.label_secret_corner),
              color = TextPrimary,
              fontSize = 12.sp,
              fontWeight = FontWeight.SemiBold
            )
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              FailsafeCorner.entries.forEach { corner ->
                val isSelected = config.failsafeCorner == corner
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
                    .clickable { viewModel.setFailsafeCorner(corner) }
                    .testTag("corner_${corner.name}"),
                  contentAlignment = Alignment.Center
                ) {
                  Text(
                    text = corner.localizedShortName(),
                    color = if (isSelected) CyberAmber else TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                  )
                }
              }
            }
          }

          // Master Backup PIN (PBKDF2-encrypted)
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .background(CyberDarkSurfaceVariant, RoundedCornerShape(12.dp))
              .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = stringResource(R.string.label_master_pin),
                color = TextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
              )
              Text(
                text = stringResource(R.string.master_pin_format, config.pinLength),
                color = TextSecondary,
                fontSize = 11.sp
              )
            }

            OutlinedButton(
              onClick = { viewModel.setShowPinConfigDialog(true) },
              modifier = Modifier.testTag("change_pin_button"),
              colors = ButtonDefaults.outlinedButtonColors(contentColor = CyberAmber)
            ) {
              Text(stringResource(R.string.btn_change_pin), fontSize = 11.sp)
            }
          }
        }
      }

      // 2. Stealth Decoy Mode Selector
      DecoyModeSettingsCard(
        config = config,
        onSelectDecoy = { viewModel.setDecoyMode(it) },
        onPreviewDecoy = { viewModel.setPreviewDecoyMode(it) }
      )

      // 3. Accelerometer Motion Defense
      MotionDefenseSettingsCard(
        config = config,
        onToggleMotion = { viewModel.toggleMotionDetection(it) },
        onSelectSensitivity = { viewModel.setMotionSensitivity(it) }
      )

      // 4. Discreet Launcher Icon
      DiscreetIconSettingsCard(
        config = config,
        onSelectAlias = { viewModel.setAppIconAlias(it) }
      )

      // 5. Stealth & Hardware Button Lockdown Toggles
      Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CyberDarkSurface),
        shape = RoundedCornerShape(18.dp),
        border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(CyberOutline))
      ) {
        Column(
          modifier = Modifier.padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
          Text(
            text = stringResource(R.string.title_hardware_lockdown),
            color = TextPrimary,
            fontFamily = SpaceGroteskFontFamily,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
          )

          SettingToggleRow(
            icon = Icons.Default.BatteryAlert,
            iconTint = Color(0xFFFF3333),
            title = stringResource(R.string.toggle_dead_battery),
            description = stringResource(R.string.toggle_dead_battery_desc),
            checked = config.showDeadBatteryOnTamper,
            onCheckedChange = { viewModel.toggleShowDeadBatteryOnTamper(it) },
            testTag = "toggle_dead_battery_switch"
          )

          SettingToggleRow(
            icon = Icons.Default.Lock,
            iconTint = CyberCyanPrimary,
            title = stringResource(R.string.toggle_lock_task),
            description = stringResource(R.string.toggle_lock_task_desc),
            checked = config.enableLockTask,
            onCheckedChange = { viewModel.toggleEnableLockTask(it) },
            testTag = "toggle_lock_task_switch"
          )

          SettingToggleRow(
            icon = Icons.Default.Security,
            iconTint = CyberGreen,
            title = stringResource(R.string.toggle_anti_home),
            description = stringResource(R.string.toggle_anti_home_desc),
            checked = config.autoReopenOnHome,
            onCheckedChange = { viewModel.toggleAutoReopenOnHome(it) },
            testTag = "toggle_auto_reopen_switch"
          )

          SettingToggleRow(
            icon = Icons.Default.BatteryAlert,
            iconTint = Color(0xFFFF5252),
            title = stringResource(R.string.toggle_fake_shutdown),
            description = stringResource(R.string.toggle_fake_shutdown_desc),
            checked = config.enableFakeShutdown,
            onCheckedChange = { viewModel.toggleFakeShutdown(it) },
            testTag = "toggle_fake_shutdown_switch"
          )

          SettingToggleRow(
            icon = Icons.Default.BrightnessLow,
            iconTint = CyberCyanPrimary,
            title = stringResource(R.string.toggle_dim_brightness),
            description = stringResource(R.string.toggle_dim_brightness_desc),
            checked = config.dimBrightnessToMin,
            onCheckedChange = { viewModel.toggleDimBrightness(it) },
            testTag = "toggle_dim_brightness_switch"
          )

          SettingToggleRow(
            icon = Icons.Default.Vibration,
            iconTint = CyberCyanPrimary,
            title = stringResource(R.string.toggle_haptic),
            description = stringResource(R.string.toggle_haptic_desc),
            checked = config.vibrateOnSuccess,
            onCheckedChange = { viewModel.toggleVibrateOnSuccess(it) },
            testTag = "toggle_vibrate_switch"
          )

          // Arm Delay Selector
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = stringResource(R.string.label_arming_delay),
                color = TextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
              )
              Text(
                text = stringResource(R.string.desc_arming_delay),
                color = TextSecondary,
                fontSize = 11.sp
              )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              listOf(0, 3, 5, 10).forEach { sec ->
                val isSelected = config.armDelaySeconds == sec
                Box(
                  modifier = Modifier
                    .background(
                      color = if (isSelected) CyberCyanPrimary else CyberDarkSurfaceVariant,
                      shape = RoundedCornerShape(8.dp)
                    )
                    .clickable { viewModel.setArmDelaySeconds(sec) }
                    .padding(horizontal = 8.dp, vertical = 8.dp)
                    .testTag("delay_${sec}s"),
                  contentAlignment = Alignment.Center
                ) {
                  Text(
                    text = if (sec == 0) stringResource(R.string.delay_instant) else "${sec}s",
                    color = if (isSelected) Color.Black else TextPrimary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                  )
                }
              }
            }
          }
        }
      }

      // 6. Audit Trail Launcher
      Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CyberDarkSurface),
        shape = RoundedCornerShape(18.dp),
        border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(CyberOutline))
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(18.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.History, contentDescription = null, tint = CyberCyanPrimary, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text(
                text = stringResource(R.string.title_audit_trail),
                color = TextPrimary,
                fontFamily = SpaceGroteskFontFamily,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
              )
              Text(
                text = stringResource(R.string.desc_audit_trail),
                color = TextSecondary,
                fontSize = 11.sp
              )
            }
          }

          OutlinedButton(
            onClick = { viewModel.setShowLogsDialog(true) },
            colors = ButtonDefaults.outlinedButtonColors(contentColor = CyberCyanPrimary)
          ) {
            Text(stringResource(R.string.btn_view_logs), fontSize = 11.sp)
          }
        }
      }

      // 7. GitHub Release Updates Card
      GitHubUpdatesSettingsCard(
        uiState = uiState,
        onToggleAutoUpdate = { viewModel.toggleUpdateCheck(it) },
        onSaveRepoSlug = { viewModel.setGithubRepoSlug(it) },
        onCheckNow = { viewModel.checkForUpdates(manual = true) },
        onOpenRelease = { viewModel.openAvailableUpdateRelease() }
      )

      // 8. Language Selector Card
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .testTag("language_settings_card"),
        colors = CardDefaults.cardColors(containerColor = CyberDarkSurface),
        shape = RoundedCornerShape(18.dp),
        border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(CyberCyanPrimary.copy(alpha = 0.4f)))
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(18.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Language, contentDescription = null, tint = CyberCyanPrimary, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text(
                text = stringResource(R.string.title_language),
                color = TextPrimary,
                fontFamily = SpaceGroteskFontFamily,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
              )
              val activeLangName = when (config.selectedLanguageTag) {
                "fr" -> "Français \uD83C\uDDEB\uD83C\uDDF7"
                "es" -> "Español \uD83C\uDDEA\uD83C\uDDF8"
                "de" -> "Deutsch \uD83C\uDDE9\uD83C\uDDEA"
                "pt" -> "Português \uD83C\uDDF5\uD83C\uDDF9"
                "en" -> "English \uD83C\uDDEC\uD83C\uDDE7"
                else -> "${stringResource(R.string.lang_system_default)} \uD83C\uDF10"
              }
              Text(activeLangName, color = CyberCyanPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
          }

          OutlinedButton(
            onClick = { showLanguageDialog = true },
            modifier = Modifier.testTag("btn_change_language"),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = CyberCyanPrimary)
          ) {
            Text(stringResource(R.string.btn_change), fontSize = 11.sp)
          }
        }
      }

      // 9. About & Open Source Card
      Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CyberDarkSurface),
        shape = RoundedCornerShape(18.dp),
        border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(CyberCyanPrimary.copy(alpha = 0.3f)))
      ) {
        Column(
          modifier = Modifier.padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(
                modifier = Modifier
                  .size(32.dp)
                  .background(Color(0xFF003845), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
              ) {
                Icon(Icons.Default.Security, contentDescription = null, tint = CyberCyanPrimary, modifier = Modifier.size(18.dp))
              }
              Spacer(modifier = Modifier.width(10.dp))
              Column {
                Text(
                  text = stringResource(R.string.title_about_app, BuildConfig.VERSION_NAME),
                  color = TextPrimary,
                  fontFamily = SpaceGroteskFontFamily,
                  fontSize = 14.sp,
                  fontWeight = FontWeight.Bold
                )
                Text(
                  text = stringResource(R.string.subtitle_about_app),
                  color = TextSecondary,
                  fontSize = 11.sp
                )
              }
            }

            Box(
              modifier = Modifier
                .background(Color(0xFF132A1C), RoundedCornerShape(6.dp))
                .border(1.dp, CyberGreen.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
              Text("Apache 2.0", color = CyberGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
          }

          Text(
            text = stringResource(R.string.desc_about_app),
            color = TextSecondary,
            fontSize = 12.sp,
            lineHeight = 16.sp
          )

          Row(
            modifier = Modifier
              .fillMaxWidth()
              .background(CyberDarkSurfaceVariant, RoundedCornerShape(10.dp))
              .padding(10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = stringResource(R.string.label_cicd_pipeline),
                color = TextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
              )
              Text(
                text = stringResource(R.string.desc_cicd_pipeline),
                color = TextSecondary,
                fontSize = 10.sp
              )
            }

            OutlinedButton(
              onClick = { showLicenseDialog = true },
              colors = ButtonDefaults.outlinedButtonColors(contentColor = CyberCyanPrimary),
              modifier = Modifier.testTag("btn_view_license")
            ) {
              Text(stringResource(R.string.btn_view_license), fontSize = 11.sp)
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(16.dp))
    }
  }

  if (showLanguageDialog) {
    LanguageSelectorDialog(
      currentTag = config.selectedLanguageTag,
      onSelectLanguage = { tag ->
        viewModel.setLanguage(tag)
        showLanguageDialog = false
      },
      onDismiss = { showLanguageDialog = false }
    )
  }

  if (showLicenseDialog) {
    Dialog(onDismissRequest = { showLicenseDialog = false }) {
      Card(
        modifier = Modifier
          .fillMaxWidth(0.95f)
          .padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = CyberDarkSurface),
        shape = RoundedCornerShape(20.dp),
        border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(CyberOutline))
      ) {
        Column(
          modifier = Modifier.padding(20.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          Text("Apache License 2.0", color = TextPrimary, fontFamily = SpaceGroteskFontFamily, fontSize = 16.sp, fontWeight = FontWeight.Bold)
          Text(
            text = "Copyright 2026 GhostLock Contributors\n\nLicensed under the Apache License, Version 2.0 (the \"License\"); you may not use this file except in compliance with the License.\n\nYou may obtain a copy of the License at:\nhttp://www.apache.org/licenses/LICENSE-2.0\n\nThis software is distributed on an \"AS IS\" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.",
            color = TextSecondary,
            fontSize = 12.sp,
            lineHeight = 16.sp
          )
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            Button(
              onClick = { showLicenseDialog = false },
              colors = ButtonDefaults.buttonColors(containerColor = CyberCyanPrimary, contentColor = Color.Black)
            ) {
              Text(stringResource(R.string.btn_close), fontWeight = FontWeight.Bold)
            }
          }
        }
      }
    }
  }
}

@Composable
private fun SettingToggleRow(
  icon: ImageVector,
  iconTint: Color,
  title: String,
  description: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  testTag: String
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
      Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
      Spacer(modifier = Modifier.width(10.dp))
      Column {
        Text(title, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        Text(description, color = TextSecondary, fontSize = 11.sp)
      }
    }
    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      modifier = Modifier.testTag(testTag)
    )
  }
}
