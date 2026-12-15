package com.example.data.model

enum class UnlockType(val displayName: String, val description: String) {
  SYMBOL("Drawn Symbol", "Draw a secret continuous symbol or shape anywhere on the dark screen"),
  TAP_COUNT("Tap Sequence", "Tap the screen a secret number of times in rhythm"),
  QUADRANT_COMBO("Quadrant Pattern", "Tap secret screen quadrants in an exact sequence")
}

enum class FailsafeCorner(val displayName: String, val shortName: String) {
  TOP_LEFT("Top-Left Corner", "TL"),
  TOP_RIGHT("Top-Right Corner", "TR"),
  BOTTOM_LEFT("Bottom-Left Corner", "BL"),
  BOTTOM_RIGHT("Bottom-Right Corner", "BR")
}

enum class DecoyMode {
  PITCH_BLACK,
  SYSTEM_UPDATE,
  MINIMAL_AOD
}

enum class MotionSensitivity(val thresholdMs2: Float) {
  LOW(3.2f),
  MEDIUM(2.0f),
  HIGH(1.1f)
}

enum class AppIconAlias(val aliasClassName: String) {
  GHOSTLOCK("com.example.alias.GhostLockAlias"),
  CALCULATOR("com.example.alias.CalculatorAlias"),
  NOTES("com.example.alias.NotesAlias"),
  CLOCK("com.example.alias.ClockAlias")
}

enum class LockState {
  DASHBOARD,
  FAKING_SHUTDOWN,
  LOCKED
}

data class PointF(
  val x: Float,
  val y: Float
)

enum class EventType {
  ARMED,
  UNLOCKED_SYMBOL,
  UNLOCKED_TAPS,
  UNLOCKED_QUADRANTS,
  UNLOCKED_FAILSAFE_PIN,
  FAILED_ATTEMPT,
  MOTION_TAMPER,
  DISARMED
}

enum class EventDetailCode {
  NONE,
  ARMED_USER,
  ARMED_QUICK_TILE,
  DISARMED_USER,
  UNLOCKED_SYMBOL_SCORE,
  UNLOCKED_TAPS_COUNT,
  UNLOCKED_QUADRANTS_OK,
  UNLOCKED_PIN_OK,
  FAILED_SYMBOL_SCORE,
  FAILED_TAPS_EXCEEDED,
  FAILED_QUADRANTS,
  FAILED_PIN,
  FAILED_HARDWARE_BUTTON,
  MOTION_PICKUP_DETECTED
}

data class SecurityEvent(
  val id: Long = System.currentTimeMillis(),
  val timestamp: Long = System.currentTimeMillis(),
  val eventType: EventType,
  val details: String = "",
  val detailCode: EventDetailCode = EventDetailCode.NONE,
  val detailArg: String = ""
)

sealed class PracticeFeedback {
  data object None : PracticeFeedback()
  data class SandboxReady(val unlockType: UnlockType) : PracticeFeedback()
  data class SymbolMatch(val percent: Int) : PracticeFeedback()
  data class SymbolMismatch(val percent: Int) : PracticeFeedback()
  data class TapMatch(val current: Int, val target: Int) : PracticeFeedback()
  data class TapTooMany(val current: Int, val target: Int) : PracticeFeedback()
  data class TapProgress(val current: Int, val target: Int) : PracticeFeedback()
  data class QuadrantMatch(val sequence: String) : PracticeFeedback()
  data class QuadrantProgress(val step: Int, val total: Int, val quadrant: Int) : PracticeFeedback()
  data object QuadrantMismatch : PracticeFeedback()
}

enum class UpdateCheckStatus {
  IDLE,
  CHECKING,
  UPDATE_AVAILABLE,
  UP_TO_DATE,
  REPO_NOT_CONFIGURED,
  ERROR
}

data class ReleaseUpdateInfo(
  val latestTag: String,
  val releaseName: String,
  val releaseUrl: String,
  val publishedAt: String = ""
)

data class SecurityConfig(
  val activeUnlockType: UnlockType = UnlockType.SYMBOL,
  val savedSymbolPoints: List<PointF> = defaultSymbolPoints(),
  val savedTapCount: Int = 4,
  val savedQuadrantCombo: List<Int> = listOf(1, 2, 4, 3), // Quadrants 1..4
  val pinLength: Int = 4,
  val isCustomPinConfigured: Boolean = false,
  val failsafeCorner: FailsafeCorner = FailsafeCorner.TOP_RIGHT,
  val decoyMode: DecoyMode = DecoyMode.PITCH_BLACK,
  val enableFakeShutdown: Boolean = true,
  val vibrateOnSuccess: Boolean = true,
  val dimBrightnessToMin: Boolean = true,
  val armDelaySeconds: Int = 3,
  val enableLockTask: Boolean = true,
  val autoReopenOnHome: Boolean = true,
  val showDeadBatteryOnTamper: Boolean = true,
  val enableMotionDetection: Boolean = false,
  val motionSensitivity: MotionSensitivity = MotionSensitivity.MEDIUM,
  val appIconAlias: AppIconAlias = AppIconAlias.GHOSTLOCK,
  val onboardingCompleted: Boolean = false,
  val selectedLanguageTag: String = "", // Empty string = System Default
  val enableUpdateCheck: Boolean = true,
  val githubRepoSlug: String = "",
  val dismissedReleaseTag: String = "",
  val lastUpdateCheckMs: Long = 0L
) {
  companion object {
    const val DEFAULT_LEGACY_PIN = "1234"

    fun defaultSymbolPoints(): List<PointF> {
      return listOf(
        PointF(0.2f, 0.2f),
        PointF(0.8f, 0.2f),
        PointF(0.2f, 0.8f),
        PointF(0.8f, 0.8f)
      )
    }
  }
}
