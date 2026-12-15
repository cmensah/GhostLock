package com.example.ui.util

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.R
import com.example.data.model.AppIconAlias
import com.example.data.model.DecoyMode
import com.example.data.model.EventDetailCode
import com.example.data.model.EventType
import com.example.data.model.FailsafeCorner
import com.example.data.model.MotionSensitivity
import com.example.data.model.PracticeFeedback
import com.example.data.model.SecurityEvent
import com.example.data.model.UnlockType

@Composable
fun UnlockType.localizedLabel(): String = when (this) {
  UnlockType.SYMBOL -> stringResource(R.string.tab_symbol)
  UnlockType.TAP_COUNT -> stringResource(R.string.tab_taps)
  UnlockType.QUADRANT_COMBO -> stringResource(R.string.tab_quadrants)
}

@Composable
fun DecoyMode.localizedName(): String = when (this) {
  DecoyMode.PITCH_BLACK -> stringResource(R.string.decoy_pitch_black)
  DecoyMode.SYSTEM_UPDATE -> stringResource(R.string.decoy_system_update)
  DecoyMode.MINIMAL_AOD -> stringResource(R.string.decoy_minimal_aod)
}

@Composable
fun DecoyMode.localizedDescription(): String = when (this) {
  DecoyMode.PITCH_BLACK -> stringResource(R.string.decoy_pitch_black_desc)
  DecoyMode.SYSTEM_UPDATE -> stringResource(R.string.decoy_system_update_desc)
  DecoyMode.MINIMAL_AOD -> stringResource(R.string.decoy_minimal_aod_desc)
}

@Composable
fun MotionSensitivity.localizedName(): String = when (this) {
  MotionSensitivity.LOW -> stringResource(R.string.sensitivity_low)
  MotionSensitivity.MEDIUM -> stringResource(R.string.sensitivity_medium)
  MotionSensitivity.HIGH -> stringResource(R.string.sensitivity_high)
}

@Composable
fun AppIconAlias.localizedName(): String = when (this) {
  AppIconAlias.GHOSTLOCK -> stringResource(R.string.alias_ghostlock)
  AppIconAlias.CALCULATOR -> stringResource(R.string.alias_calculator)
  AppIconAlias.NOTES -> stringResource(R.string.alias_notes)
  AppIconAlias.CLOCK -> stringResource(R.string.alias_clock)
}

@Composable
fun FailsafeCorner.localizedShortName(): String = when (this) {
  FailsafeCorner.TOP_LEFT -> stringResource(R.string.corner_tl)
  FailsafeCorner.TOP_RIGHT -> stringResource(R.string.corner_tr)
  FailsafeCorner.BOTTOM_LEFT -> stringResource(R.string.corner_bl)
  FailsafeCorner.BOTTOM_RIGHT -> stringResource(R.string.corner_br)
}

@Composable
fun EventType.localizedTitle(): String = when (this) {
  EventType.ARMED -> stringResource(R.string.event_title_armed)
  EventType.DISARMED -> stringResource(R.string.event_title_disarmed)
  EventType.UNLOCKED_SYMBOL -> stringResource(R.string.event_title_unlocked_symbol)
  EventType.UNLOCKED_TAPS -> stringResource(R.string.event_title_unlocked_taps)
  EventType.UNLOCKED_QUADRANTS -> stringResource(R.string.event_title_unlocked_quadrants)
  EventType.UNLOCKED_FAILSAFE_PIN -> stringResource(R.string.event_title_unlocked_pin)
  EventType.FAILED_ATTEMPT -> stringResource(R.string.event_title_failed)
  EventType.MOTION_TAMPER -> stringResource(R.string.event_title_motion)
}

@Composable
fun SecurityEvent.localizedDetails(): String = when (detailCode) {
  EventDetailCode.ARMED_USER -> stringResource(R.string.event_detail_armed_user)
  EventDetailCode.ARMED_QUICK_TILE -> stringResource(R.string.event_detail_armed_tile)
  EventDetailCode.DISARMED_USER -> stringResource(R.string.event_detail_disarmed)
  EventDetailCode.UNLOCKED_SYMBOL_SCORE -> stringResource(R.string.event_detail_unlocked_symbol, detailArg)
  EventDetailCode.UNLOCKED_TAPS_COUNT -> stringResource(R.string.event_detail_unlocked_taps, detailArg)
  EventDetailCode.UNLOCKED_QUADRANTS_OK -> stringResource(R.string.event_detail_unlocked_quadrants)
  EventDetailCode.UNLOCKED_PIN_OK -> stringResource(R.string.event_detail_unlocked_pin)
  EventDetailCode.FAILED_SYMBOL_SCORE -> stringResource(R.string.event_detail_failed_symbol, detailArg)
  EventDetailCode.FAILED_TAPS_EXCEEDED -> stringResource(R.string.event_detail_failed_taps)
  EventDetailCode.FAILED_QUADRANTS -> stringResource(R.string.event_detail_failed_quadrants)
  EventDetailCode.FAILED_PIN -> stringResource(R.string.event_detail_failed_pin, detailArg)
  EventDetailCode.FAILED_HARDWARE_BUTTON -> stringResource(R.string.event_detail_failed_button, detailArg)
  EventDetailCode.MOTION_PICKUP_DETECTED -> stringResource(R.string.event_detail_motion_pickup, detailArg)
  EventDetailCode.NONE -> details.ifBlank { eventType.localizedTitle() }
}

@Composable
fun PracticeFeedback.localizedMessage(): String? = when (this) {
  PracticeFeedback.None -> null
  is PracticeFeedback.SandboxReady -> stringResource(R.string.feedback_sandbox_ready, unlockType.localizedLabel())
  is PracticeFeedback.SymbolMatch -> stringResource(R.string.feedback_symbol_match, percent)
  is PracticeFeedback.SymbolMismatch -> stringResource(R.string.feedback_symbol_mismatch, percent)
  is PracticeFeedback.TapMatch -> stringResource(R.string.feedback_tap_match, current, target)
  is PracticeFeedback.TapTooMany -> stringResource(R.string.feedback_tap_too_many, current, target)
  is PracticeFeedback.TapProgress -> stringResource(R.string.feedback_tap_progress, current, target)
  is PracticeFeedback.QuadrantMatch -> stringResource(R.string.feedback_quadrant_match, sequence)
  is PracticeFeedback.QuadrantProgress -> stringResource(R.string.feedback_quadrant_progress, step, total, quadrant)
  PracticeFeedback.QuadrantMismatch -> stringResource(R.string.feedback_quadrant_mismatch)
}
