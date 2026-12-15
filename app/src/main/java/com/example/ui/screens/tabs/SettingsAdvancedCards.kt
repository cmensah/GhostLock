package com.example.ui.screens.tabs

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.BuildConfig
import com.example.R
import com.example.data.model.AppIconAlias
import com.example.data.model.DecoyMode
import com.example.data.model.MotionSensitivity
import com.example.data.model.SecurityConfig
import com.example.data.model.UpdateCheckStatus
import com.example.ui.theme.CyberAmber
import com.example.ui.theme.CyberCyanPrimary
import com.example.ui.theme.CyberDarkSurface
import com.example.ui.theme.CyberDarkSurfaceVariant
import com.example.ui.theme.CyberGreen
import com.example.ui.theme.CyberOutline
import com.example.ui.theme.CyberRed
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.util.localizedDescription
import com.example.ui.util.localizedName
import com.example.ui.viewmodel.LockUiState

@Composable
fun DecoyModeSettingsCard(
  config: SecurityConfig,
  onSelectDecoy: (DecoyMode) -> Unit,
  onPreviewDecoy: (DecoyMode) -> Unit
) {
  Card(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("decoy_mode_card"),
    colors = CardDefaults.cardColors(containerColor = CyberDarkSurface),
    shape = RoundedCornerShape(18.dp),
    border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(CyberCyanPrimary.copy(alpha = 0.4f)))
  ) {
    Column(
      modifier = Modifier.padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.VisibilityOff, contentDescription = null, tint = CyberCyanPrimary, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(10.dp))
        Column {
          Text(
            text = stringResource(R.string.title_decoy_mode),
            color = TextPrimary,
            fontFamily = SpaceGroteskFontFamily,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
          )
          Text(
            text = stringResource(R.string.desc_decoy_mode),
            color = TextSecondary,
            fontSize = 11.sp
          )
        }
      }

      DecoyMode.entries.forEach { mode ->
        val isSelected = config.decoyMode == mode
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .background(
              color = if (isSelected) Color(0xFF002B36) else CyberDarkSurfaceVariant,
              shape = RoundedCornerShape(12.dp)
            )
            .border(
              width = 1.dp,
              color = if (isSelected) CyberCyanPrimary else CyberOutline,
              shape = RoundedCornerShape(12.dp)
            )
            .clickable { onSelectDecoy(mode) }
            .padding(12.dp)
            .testTag("decoy_option_${mode.name}"),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = mode.localizedName(),
              color = if (isSelected) CyberCyanPrimary else TextPrimary,
              fontSize = 13.sp,
              fontWeight = FontWeight.Bold
            )
            Text(
              text = mode.localizedDescription(),
              color = TextSecondary,
              fontSize = 11.sp
            )
          }

          if (isSelected) {
            OutlinedButton(
              onClick = { onPreviewDecoy(mode) },
              colors = ButtonDefaults.outlinedButtonColors(contentColor = CyberCyanPrimary),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier.testTag("settings_preview_decoy")
            ) {
              Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(14.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text(stringResource(R.string.btn_preview_decoy), fontSize = 10.sp)
            }
          }
        }
      }
    }
  }
}

@Composable
fun MotionDefenseSettingsCard(
  config: SecurityConfig,
  onToggleMotion: (Boolean) -> Unit,
  onSelectSensitivity: (MotionSensitivity) -> Unit
) {
  Card(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("motion_defense_card"),
    colors = CardDefaults.cardColors(containerColor = CyberDarkSurface),
    shape = RoundedCornerShape(18.dp),
    border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(CyberOutline))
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
        Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Default.Sensors, contentDescription = null, tint = CyberAmber, modifier = Modifier.size(20.dp))
          Spacer(modifier = Modifier.width(10.dp))
          Column {
            Text(
              text = stringResource(R.string.title_motion_sensor),
              color = TextPrimary,
              fontFamily = SpaceGroteskFontFamily,
              fontSize = 14.sp,
              fontWeight = FontWeight.Bold
            )
            Text(
              text = stringResource(R.string.toggle_motion_sensor_desc),
              color = TextSecondary,
              fontSize = 11.sp
            )
          }
        }
        Switch(
          checked = config.enableMotionDetection,
          onCheckedChange = onToggleMotion,
          modifier = Modifier.testTag("toggle_motion_switch")
        )
      }

      AnimatedVisibility(visible = config.enableMotionDetection) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = stringResource(R.string.label_motion_sensitivity),
            color = TextPrimary,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            MotionSensitivity.entries.forEach { sensitivity ->
              val isSelected = config.motionSensitivity == sensitivity
              Box(
                modifier = Modifier
                  .weight(1f)
                  .height(44.dp)
                  .background(
                    color = if (isSelected) Color(0xFF332600) else CyberDarkSurfaceVariant,
                    shape = RoundedCornerShape(10.dp)
                  )
                  .border(
                    width = 1.dp,
                    color = if (isSelected) CyberAmber else CyberOutline,
                    shape = RoundedCornerShape(10.dp)
                  )
                  .clickable { onSelectSensitivity(sensitivity) }
                  .testTag("sensitivity_${sensitivity.name}"),
                contentAlignment = Alignment.Center
              ) {
                Text(
                  text = sensitivity.localizedName(),
                  color = if (isSelected) CyberAmber else TextPrimary,
                  fontSize = 12.sp,
                  fontWeight = FontWeight.Bold
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun DiscreetIconSettingsCard(
  config: SecurityConfig,
  onSelectAlias: (AppIconAlias) -> Unit
) {
  Card(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("discreet_icon_card"),
    colors = CardDefaults.cardColors(containerColor = CyberDarkSurface),
    shape = RoundedCornerShape(18.dp),
    border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(CyberOutline))
  ) {
    Column(
      modifier = Modifier.padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.Apps, contentDescription = null, tint = CyberCyanPrimary, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(10.dp))
        Column {
          Text(
            text = stringResource(R.string.title_discreet_icon),
            color = TextPrimary,
            fontFamily = SpaceGroteskFontFamily,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
          )
          Text(
            text = stringResource(R.string.desc_discreet_icon),
            color = TextSecondary,
            fontSize = 11.sp
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        AppIconAlias.entries.forEach { alias ->
          val isSelected = config.appIconAlias == alias
          val icon = when (alias) {
            AppIconAlias.GHOSTLOCK -> Icons.Default.Shield
            AppIconAlias.CALCULATOR -> Icons.Default.Calculate
            AppIconAlias.NOTES -> Icons.Default.Description
            AppIconAlias.CLOCK -> Icons.Default.AccessTime
          }
          Column(
            modifier = Modifier
              .weight(1f)
              .background(
                color = if (isSelected) Color(0xFF002B36) else CyberDarkSurfaceVariant,
                shape = RoundedCornerShape(12.dp)
              )
              .border(
                width = 1.dp,
                color = if (isSelected) CyberCyanPrimary else CyberOutline,
                shape = RoundedCornerShape(12.dp)
              )
              .clickable { onSelectAlias(alias) }
              .padding(vertical = 12.dp, horizontal = 4.dp)
              .testTag("alias_option_${alias.name}"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            Icon(
              imageVector = icon,
              contentDescription = alias.localizedName(),
              tint = if (isSelected) CyberCyanPrimary else TextSecondary,
              modifier = Modifier.size(22.dp)
            )
            Text(
              text = alias.localizedName(),
              color = if (isSelected) CyberCyanPrimary else TextPrimary,
              fontSize = 10.sp,
              fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
              maxLines = 1
            )
          }
        }
      }

      Text(
        text = stringResource(R.string.hint_discreet_icon),
        color = TextSecondary,
        fontSize = 11.sp
      )
    }
  }
}

@Composable
fun GitHubUpdatesSettingsCard(
  uiState: LockUiState,
  onToggleAutoUpdate: (Boolean) -> Unit,
  onSaveRepoSlug: (String) -> Unit,
  onCheckNow: () -> Unit,
  onOpenRelease: () -> Unit
) {
  val context = LocalContext.current
  var repoInput by remember(uiState.config.githubRepoSlug) {
    mutableStateOf(uiState.config.githubRepoSlug)
  }

  val notifPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission()
  ) { _ ->
    // Even if notification permission is declined, the in-app banner still works cleanly
    onToggleAutoUpdate(true)
  }

  Card(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("github_updates_card"),
    colors = CardDefaults.cardColors(containerColor = CyberDarkSurface),
    shape = RoundedCornerShape(18.dp),
    border = CardDefaults.outlinedCardBorder().copy(brush = SolidColor(CyberGreen.copy(alpha = 0.4f)))
  ) {
    Column(
      modifier = Modifier.padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.CloudDownload, contentDescription = null, tint = CyberGreen, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(10.dp))
        Column {
          Text(
            text = stringResource(R.string.title_github_updates),
            color = TextPrimary,
            fontFamily = SpaceGroteskFontFamily,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
          )
          Text(
            text = stringResource(R.string.desc_github_updates),
            color = TextSecondary,
            fontSize = 11.sp
          )
        }
      }

      // Auto-notify switch
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = stringResource(R.string.toggle_auto_update),
            color = TextPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
          )
          Text(
            text = stringResource(R.string.toggle_auto_update_desc),
            color = TextSecondary,
            fontSize = 11.sp
          )
        }
        Switch(
          checked = uiState.config.enableUpdateCheck,
          onCheckedChange = { enable ->
            if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
              val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
              ) == PackageManager.PERMISSION_GRANTED
              if (!granted) {
                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
              } else {
                onToggleAutoUpdate(true)
              }
            } else {
              onToggleAutoUpdate(enable)
            }
          },
          modifier = Modifier.testTag("toggle_github_updates_switch")
        )
      }

      // Repo slug input + Save
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        OutlinedTextField(
          value = repoInput,
          onValueChange = { repoInput = it },
          label = { Text(stringResource(R.string.label_github_repo), fontSize = 11.sp) },
          placeholder = { Text(stringResource(R.string.placeholder_github_repo), fontSize = 12.sp) },
          singleLine = true,
          modifier = Modifier
            .weight(1f)
            .testTag("github_repo_input"),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = CyberGreen,
            unfocusedBorderColor = CyberOutline,
            focusedContainerColor = CyberDarkSurfaceVariant,
            unfocusedContainerColor = CyberDarkSurfaceVariant,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary
          )
        )

        OutlinedButton(
          onClick = { onSaveRepoSlug(repoInput) },
          colors = ButtonDefaults.outlinedButtonColors(contentColor = CyberCyanPrimary),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.testTag("btn_save_github_repo")
        ) {
          Text(stringResource(R.string.btn_save_repo), fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
      }

      // Check Now + Status feedback
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        OutlinedButton(
          onClick = onCheckNow,
          enabled = uiState.updateCheckStatus != UpdateCheckStatus.CHECKING,
          colors = ButtonDefaults.outlinedButtonColors(contentColor = CyberGreen),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.testTag("btn_check_updates")
        ) {
          if (uiState.updateCheckStatus == UpdateCheckStatus.CHECKING) {
            CircularProgressIndicator(
              modifier = Modifier.size(14.dp),
              strokeWidth = 2.dp,
              color = CyberGreen
            )
          } else {
            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
          }
          Spacer(modifier = Modifier.width(6.dp))
          Text(stringResource(R.string.btn_check_updates), fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }

        Text(
          text = "v${BuildConfig.VERSION_NAME}",
          color = TextSecondary,
          fontFamily = JetBrainsMonoFontFamily,
          fontSize = 11.sp
        )
      }

      val statusMessage: Pair<String, Color>? = when (uiState.updateCheckStatus) {
        UpdateCheckStatus.IDLE -> null
        UpdateCheckStatus.CHECKING -> stringResource(R.string.update_status_checking) to CyberCyanPrimary
        UpdateCheckStatus.UP_TO_DATE -> stringResource(R.string.update_status_up_to_date, BuildConfig.VERSION_NAME) to CyberGreen
        UpdateCheckStatus.UPDATE_AVAILABLE -> {
          val tag = uiState.availableUpdate?.latestTag ?: ""
          stringResource(R.string.update_status_available, tag) to CyberGreen
        }
        UpdateCheckStatus.REPO_NOT_CONFIGURED -> stringResource(R.string.update_status_not_configured) to CyberAmber
        UpdateCheckStatus.ERROR -> stringResource(R.string.update_status_error) to CyberRed
      }

      if (statusMessage != null) {
        Text(
          text = statusMessage.first,
          color = statusMessage.second,
          fontSize = 12.sp,
          fontWeight = FontWeight.Medium,
          modifier = Modifier.testTag("update_status_text")
        )
      }

      if (uiState.availableUpdate != null) {
        Button(
          onClick = onOpenRelease,
          colors = ButtonDefaults.buttonColors(containerColor = CyberGreen, contentColor = Color.Black),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("btn_open_release_settings")
        ) {
          Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "${stringResource(R.string.btn_open_release)} (${uiState.availableUpdate.latestTag})",
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp
          )
        }
      }
    }
  }
}
