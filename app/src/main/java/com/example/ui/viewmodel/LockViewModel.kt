package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.model.AppIconAlias
import com.example.data.model.DecoyMode
import com.example.data.model.EventDetailCode
import com.example.data.model.EventType
import com.example.data.model.FailsafeCorner
import com.example.data.model.LockState
import com.example.data.model.MotionSensitivity
import com.example.data.model.PointF
import com.example.data.model.PracticeFeedback
import com.example.data.model.ReleaseUpdateInfo
import com.example.data.model.SecurityConfig
import com.example.data.model.SecurityEvent
import com.example.data.model.UnlockType
import com.example.data.model.UpdateCheckStatus
import com.example.data.repository.SecurityRepository
import com.example.logic.AppIconSwitcher
import com.example.logic.GestureMatcher
import com.example.logic.GitHubUpdateChecker
import com.example.logic.UpdateNotifier
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale

data class LockUiState(
  val config: SecurityConfig = SecurityConfig(),
  val showSplash: Boolean = true,
  val lockState: LockState = LockState.DASHBOARD,
  val isArmed: Boolean = false,
  val armCountdown: Int? = null,
  val isEmergencyPinOpen: Boolean = false,
  val enteredEmergencyPin: String = "",
  val isPinError: Boolean = false,
  val pinLockoutRemainingSec: Int = 0,
  val testModeActive: Boolean = false,
  val practiceFeedback: PracticeFeedback = PracticeFeedback.None,
  val testFeedbackSuccess: Boolean = false,
  val previewDecoyMode: DecoyMode? = null,
  val logs: List<SecurityEvent> = emptyList(),
  val activeTrainingType: UnlockType? = null,
  val showLogsDialog: Boolean = false,
  val showPinConfigDialog: Boolean = false,
  val tempRecordedPoints: List<PointF> = emptyList(),
  val tempQuadrantList: List<Int> = emptyList(),
  val tempTapCount: Int = 4,
  val isShowingDeadBattery: Boolean = false,
  val failedAttempts: Int = 0,
  val updateCheckStatus: UpdateCheckStatus = UpdateCheckStatus.IDLE,
  val availableUpdate: ReleaseUpdateInfo? = null,
  val showUpdateBanner: Boolean = false
)

class LockViewModel(application: Application) : AndroidViewModel(application) {
  private val appContext = application.applicationContext
  private val repository = SecurityRepository(appContext)
  private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
    val vibratorManager = application.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
    vibratorManager?.defaultVibrator
  } else {
    @Suppress("DEPRECATION")
    application.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
  }

  private val _uiState = MutableStateFlow(LockUiState(config = repository.configFlow.value))
  val uiState: StateFlow<LockUiState> = _uiState.asStateFlow()

  private var countdownJob: Job? = null
  private var deadBatteryJob: Job? = null
  private var pinLockoutJob: Job? = null
  private var tapAccumulator = mutableListOf<Long>()
  private var quadrantAccumulator = mutableListOf<Int>()
  private var lastTapTimestamp = 0L

  init {
    viewModelScope.launch {
      repository.configFlow.collect { config ->
        _uiState.update { it.copy(config = config) }
      }
    }
    viewModelScope.launch {
      repository.eventsFlow.collect { events ->
        _uiState.update { it.copy(logs = events) }
      }
    }
    refreshPinLockoutTicker()
  }

  fun onSplashFinished() {
    _uiState.update { it.copy(showSplash = false) }
    maybeAutoCheckForUpdates()
  }

  fun handleQuickTileArm() {
    val config = _uiState.value.config
    _uiState.update { it.copy(showSplash = false) }
    if (config.onboardingCompleted) {
      repository.logEvent(EventType.ARMED, detailCode = EventDetailCode.ARMED_QUICK_TILE)
      triggerLockNow(immediate = true)
    }
  }

  fun completeOnboarding(newPin: String, corner: FailsafeCorner) {
    if (newPin.length in 4..8 && newPin != SecurityConfig.DEFAULT_LEGACY_PIN) {
      repository.saveEmergencyPin(newPin)
      val updated = repository.configFlow.value.copy(
        failsafeCorner = corner,
        onboardingCompleted = true
      )
      repository.updateConfig(updated)
      maybeAutoCheckForUpdates()
    }
  }

  fun toggleArmed() {
    val newArmed = !_uiState.value.isArmed
    _uiState.update { it.copy(isArmed = newArmed) }
    if (newArmed) {
      repository.logEvent(EventType.ARMED, detailCode = EventDetailCode.ARMED_USER)
    } else {
      repository.logEvent(EventType.DISARMED, detailCode = EventDetailCode.DISARMED_USER)
    }
  }

  fun triggerLockNow(immediate: Boolean = false) {
    countdownJob?.cancel()
    val delaySec = if (immediate) 0 else _uiState.value.config.armDelaySeconds

    if (delaySec <= 0) {
      startLockTransition()
    } else {
      countdownJob = viewModelScope.launch {
        for (sec in delaySec downTo 1) {
          _uiState.update { it.copy(armCountdown = sec) }
          delay(1000)
        }
        _uiState.update { it.copy(armCountdown = null) }
        startLockTransition()
      }
    }
  }

  fun cancelCountdown() {
    countdownJob?.cancel()
    countdownJob = null
    _uiState.update { it.copy(armCountdown = null) }
  }

  private fun startLockTransition() {
    tapAccumulator.clear()
    quadrantAccumulator.clear()
    repository.logEvent(EventType.ARMED, detailCode = EventDetailCode.ARMED_USER)
    if (_uiState.value.config.enableFakeShutdown) {
      _uiState.update { it.copy(lockState = LockState.FAKING_SHUTDOWN, isArmed = true) }
      viewModelScope.launch {
        delay(2500)
        _uiState.update { it.copy(lockState = LockState.LOCKED) }
      }
    } else {
      _uiState.update { it.copy(lockState = LockState.LOCKED, isArmed = true) }
    }
  }

  // --- Lock Screen Touch & Sensor Handlers ---

  fun onGestureCompleted(points: List<PointF>, isTestMode: Boolean = false) {
    if (points.size < 4) return
    val template = _uiState.value.config.savedSymbolPoints
    val score = GestureMatcher.calculateMatchScore(points, template)
    val isMatch = score >= 0.65f
    val percent = (score * 100).toInt()

    if (isTestMode) {
      _uiState.update {
        it.copy(
          practiceFeedback = if (isMatch) PracticeFeedback.SymbolMatch(percent) else PracticeFeedback.SymbolMismatch(percent),
          testFeedbackSuccess = isMatch
        )
      }
      if (isMatch) triggerHapticFeedback()
      return
    }

    if (isMatch) {
      handleUnlockSuccess(EventType.UNLOCKED_SYMBOL, EventDetailCode.UNLOCKED_SYMBOL_SCORE, percent.toString())
    } else {
      handleFailedAttempt(EventDetailCode.FAILED_SYMBOL_SCORE, percent.toString())
    }
  }

  fun onTapDetected(isTestMode: Boolean = false) {
    val now = System.currentTimeMillis()
    if (now - lastTapTimestamp > 1500) {
      tapAccumulator.clear()
    }
    lastTapTimestamp = now
    tapAccumulator.add(now)

    val targetCount = _uiState.value.config.savedTapCount

    if (isTestMode) {
      val current = tapAccumulator.size
      if (current == targetCount) {
        _uiState.update {
          it.copy(
            practiceFeedback = PracticeFeedback.TapMatch(current, targetCount),
            testFeedbackSuccess = true
          )
        }
        triggerHapticFeedback()
        tapAccumulator.clear()
      } else if (current > targetCount) {
        _uiState.update {
          it.copy(
            practiceFeedback = PracticeFeedback.TapTooMany(current, targetCount),
            testFeedbackSuccess = false
          )
        }
        tapAccumulator.clear()
      } else {
        _uiState.update {
          it.copy(
            practiceFeedback = PracticeFeedback.TapProgress(current, targetCount),
            testFeedbackSuccess = false
          )
        }
      }
      return
    }

    if (tapAccumulator.size == targetCount) {
      handleUnlockSuccess(EventType.UNLOCKED_TAPS, EventDetailCode.UNLOCKED_TAPS_COUNT, targetCount.toString())
      tapAccumulator.clear()
    } else if (tapAccumulator.size > targetCount + 2) {
      handleFailedAttempt(EventDetailCode.FAILED_TAPS_EXCEEDED)
      tapAccumulator.clear()
    }
  }

  fun onQuadrantTouched(quadrant: Int, isTestMode: Boolean = false) {
    quadrantAccumulator.add(quadrant)
    val targetCombo = _uiState.value.config.savedQuadrantCombo

    val currentSub = quadrantAccumulator.toList()
    val isPrefix = targetCombo.take(currentSub.size) == currentSub

    if (!isPrefix) {
      if (isTestMode) {
        _uiState.update {
          it.copy(
            practiceFeedback = PracticeFeedback.QuadrantMismatch,
            testFeedbackSuccess = false
          )
        }
      } else {
        handleFailedAttempt(EventDetailCode.FAILED_QUADRANTS)
      }
      quadrantAccumulator.clear()
      return
    }

    if (currentSub.size == targetCombo.size) {
      if (isTestMode) {
        _uiState.update {
          it.copy(
            practiceFeedback = PracticeFeedback.QuadrantMatch(targetCombo.joinToString(" \u2192 ") { q -> "Q$q" }),
            testFeedbackSuccess = true
          )
        }
        triggerHapticFeedback()
      } else {
        handleUnlockSuccess(EventType.UNLOCKED_QUADRANTS, EventDetailCode.UNLOCKED_QUADRANTS_OK)
      }
      quadrantAccumulator.clear()
    } else {
      if (isTestMode) {
        _uiState.update {
          it.copy(
            practiceFeedback = PracticeFeedback.QuadrantProgress(currentSub.size, targetCombo.size, quadrant),
            testFeedbackSuccess = false
          )
        }
      }
    }
  }

  fun onMotionTamperDetected(peakMs2: Float) {
    if (_uiState.value.lockState != LockState.LOCKED) return
    val currentAttempts = _uiState.value.failedAttempts + 1
    _uiState.update { it.copy(failedAttempts = currentAttempts) }
    val formattedPeak = String.format(Locale.US, "%.1f", peakMs2)
    repository.logEvent(
      type = EventType.MOTION_TAMPER,
      detailCode = EventDetailCode.MOTION_PICKUP_DETECTED,
      detailArg = formattedPeak
    )
    triggerDeadBatteryFlash()
  }

  // --- Emergency Corner PIN & Anti-Brute-Force Lockout ---

  fun onEmergencyCornerLongPressed() {
    refreshPinLockoutTicker()
    _uiState.update {
      it.copy(
        isEmergencyPinOpen = true,
        enteredEmergencyPin = "",
        isPinError = false
      )
    }
    triggerHapticFeedback()
  }

  fun appendEmergencyPinDigit(digit: Char) {
    if (_uiState.value.pinLockoutRemainingSec > 0) return
    val current = _uiState.value.enteredEmergencyPin
    val targetLen = _uiState.value.config.pinLength
    if (current.length < targetLen) {
      val updated = current + digit
      _uiState.update { it.copy(enteredEmergencyPin = updated, isPinError = false) }
      if (updated.length == targetLen) {
        submitEmergencyPin()
      }
    }
  }

  fun deleteEmergencyPinDigit() {
    if (_uiState.value.pinLockoutRemainingSec > 0) return
    val current = _uiState.value.enteredEmergencyPin
    if (current.isNotEmpty()) {
      _uiState.update { it.copy(enteredEmergencyPin = current.dropLast(1), isPinError = false) }
    }
  }

  fun dismissEmergencyPin() {
    _uiState.update {
      it.copy(
        isEmergencyPinOpen = false,
        enteredEmergencyPin = "",
        isPinError = false
      )
    }
  }

  fun submitEmergencyPin() {
    if (_uiState.value.pinLockoutRemainingSec > 0) return
    val entered = _uiState.value.enteredEmergencyPin
    if (repository.verifyEmergencyPin(entered)) {
      repository.resetPinFailures()
      pinLockoutJob?.cancel()
      _uiState.update {
        it.copy(
          isEmergencyPinOpen = false,
          enteredEmergencyPin = "",
          isPinError = false,
          pinLockoutRemainingSec = 0
        )
      }
      handleUnlockSuccess(EventType.UNLOCKED_FAILSAFE_PIN, EventDetailCode.UNLOCKED_PIN_OK)
    } else {
      val (attempts, _) = repository.recordPinFailure()
      refreshPinLockoutTicker()
      _uiState.update {
        it.copy(
          enteredEmergencyPin = "",
          isPinError = true
        )
      }
      handleFailedAttempt(EventDetailCode.FAILED_PIN, attempts.toString())
    }
  }

  private fun refreshPinLockoutTicker() {
    pinLockoutJob?.cancel()
    val untilMs = repository.getPinLockoutUntilMs()
    val remainingMs = untilMs - System.currentTimeMillis()
    if (remainingMs <= 0L) {
      _uiState.update { it.copy(pinLockoutRemainingSec = 0) }
      return
    }
    pinLockoutJob = viewModelScope.launch {
      while (true) {
        val leftMs = repository.getPinLockoutUntilMs() - System.currentTimeMillis()
        if (leftMs <= 0L) {
          _uiState.update { it.copy(pinLockoutRemainingSec = 0) }
          break
        }
        val leftSec = ((leftMs + 999L) / 1000L).toInt()
        _uiState.update { it.copy(pinLockoutRemainingSec = leftSec) }
        delay(500L)
      }
    }
  }

  private fun handleUnlockSuccess(
    eventType: EventType,
    detailCode: EventDetailCode,
    detailArg: String = ""
  ) {
    triggerHapticFeedback()
    deadBatteryJob?.cancel()
    repository.logEvent(type = eventType, detailCode = detailCode, detailArg = detailArg)
    _uiState.update {
      it.copy(
        lockState = LockState.DASHBOARD,
        isEmergencyPinOpen = false,
        enteredEmergencyPin = "",
        isPinError = false,
        practiceFeedback = PracticeFeedback.None,
        isShowingDeadBattery = false,
        failedAttempts = 0
      )
    }
  }

  private fun handleFailedAttempt(detailCode: EventDetailCode, detailArg: String = "") {
    val currentAttempts = _uiState.value.failedAttempts + 1
    _uiState.update { it.copy(failedAttempts = currentAttempts) }
    repository.logEvent(type = EventType.FAILED_ATTEMPT, detailCode = detailCode, detailArg = detailArg)
    triggerDeadBatteryFlash()
  }

  fun onHardwareButtonTamper(buttonName: String) {
    val currentAttempts = _uiState.value.failedAttempts + 1
    _uiState.update { it.copy(failedAttempts = currentAttempts) }
    repository.logEvent(
      type = EventType.FAILED_ATTEMPT,
      detailCode = EventDetailCode.FAILED_HARDWARE_BUTTON,
      detailArg = buttonName
    )
    triggerDeadBatteryFlash()
  }

  fun triggerDeadBatteryFlash() {
    if (!_uiState.value.config.showDeadBatteryOnTamper) return
    deadBatteryJob?.cancel()
    deadBatteryJob = viewModelScope.launch {
      _uiState.update { it.copy(isShowingDeadBattery = true) }
      delay(1800)
      _uiState.update { it.copy(isShowingDeadBattery = false) }
    }
  }

  private fun triggerHapticFeedback() {
    if (!_uiState.value.config.vibrateOnSuccess) return
    runCatching {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        vibrator?.vibrate(VibrationEffect.createOneShot(80, VibrationEffect.DEFAULT_AMPLITUDE))
      } else {
        @Suppress("DEPRECATION")
        vibrator?.vibrate(80)
      }
    }
  }

  // --- Configuration & Training ---

  fun setUnlockType(type: UnlockType) {
    repository.updateConfig(_uiState.value.config.copy(activeUnlockType = type))
  }

  fun setFailsafeCorner(corner: FailsafeCorner) {
    repository.updateConfig(_uiState.value.config.copy(failsafeCorner = corner))
  }

  fun setDecoyMode(mode: DecoyMode) {
    repository.updateConfig(_uiState.value.config.copy(decoyMode = mode))
  }

  fun setPreviewDecoyMode(mode: DecoyMode?) {
    _uiState.update { it.copy(previewDecoyMode = mode) }
  }

  fun toggleMotionDetection(enabled: Boolean) {
    repository.updateConfig(_uiState.value.config.copy(enableMotionDetection = enabled))
  }

  fun setMotionSensitivity(sensitivity: MotionSensitivity) {
    repository.updateConfig(_uiState.value.config.copy(motionSensitivity = sensitivity))
  }

  fun setAppIconAlias(alias: AppIconAlias) {
    AppIconSwitcher.applyAlias(appContext, alias)
    repository.updateConfig(_uiState.value.config.copy(appIconAlias = alias))
  }

  fun toggleFakeShutdown(enabled: Boolean) {
    repository.updateConfig(_uiState.value.config.copy(enableFakeShutdown = enabled))
  }

  fun toggleVibrateOnSuccess(enabled: Boolean) {
    repository.updateConfig(_uiState.value.config.copy(vibrateOnSuccess = enabled))
  }

  fun toggleDimBrightness(enabled: Boolean) {
    repository.updateConfig(_uiState.value.config.copy(dimBrightnessToMin = enabled))
  }

  fun toggleEnableLockTask(enabled: Boolean) {
    repository.updateConfig(_uiState.value.config.copy(enableLockTask = enabled))
  }

  fun toggleAutoReopenOnHome(enabled: Boolean) {
    repository.updateConfig(_uiState.value.config.copy(autoReopenOnHome = enabled))
  }

  fun toggleShowDeadBatteryOnTamper(enabled: Boolean) {
    repository.updateConfig(_uiState.value.config.copy(showDeadBatteryOnTamper = enabled))
  }

  fun setArmDelaySeconds(seconds: Int) {
    repository.updateConfig(_uiState.value.config.copy(armDelaySeconds = seconds))
  }

  fun setLanguage(languageTag: String) {
    repository.updateConfig(_uiState.value.config.copy(selectedLanguageTag = languageTag))
  }

  fun setBackupPin(pin: String) {
    if (pin.length in 4..8) {
      repository.saveEmergencyPin(pin)
      _uiState.update { it.copy(showPinConfigDialog = false) }
    }
  }

  // --- GitHub Release Update Checker ---

  fun toggleUpdateCheck(enabled: Boolean) {
    repository.updateConfig(_uiState.value.config.copy(enableUpdateCheck = enabled))
    if (!enabled) {
      _uiState.update { it.copy(showUpdateBanner = false, updateCheckStatus = UpdateCheckStatus.IDLE) }
    }
  }

  fun setGithubRepoSlug(slug: String) {
    val trimmed = slug.trim()
    repository.updateConfig(
      _uiState.value.config.copy(
        githubRepoSlug = trimmed,
        dismissedReleaseTag = ""
      )
    )
    if (GitHubUpdateChecker.isValidRepoSlug(trimmed)) {
      checkForUpdates(manual = true)
    }
  }

  private fun maybeAutoCheckForUpdates() {
    val config = _uiState.value.config
    if (!config.onboardingCompleted || !config.enableUpdateCheck) return
    if (!GitHubUpdateChecker.isValidRepoSlug(config.githubRepoSlug)) return

    val now = System.currentTimeMillis()
    if (now - config.lastUpdateCheckMs < AUTO_UPDATE_INTERVAL_MS) return
    checkForUpdates(manual = false)
  }

  fun checkForUpdates(manual: Boolean = true) {
    val config = _uiState.value.config
    val slug = config.githubRepoSlug.trim()
    if (!GitHubUpdateChecker.isValidRepoSlug(slug)) {
      _uiState.update { it.copy(updateCheckStatus = UpdateCheckStatus.REPO_NOT_CONFIGURED) }
      return
    }

    viewModelScope.launch {
      _uiState.update { it.copy(updateCheckStatus = UpdateCheckStatus.CHECKING) }
      val result = GitHubUpdateChecker.fetchLatestRelease(slug)
      val now = System.currentTimeMillis()
      repository.updateConfig(_uiState.value.config.copy(lastUpdateCheckMs = now))

      result.onSuccess { release ->
        val isNewer = GitHubUpdateChecker.isRemoteVersionNewer(
          currentVersion = BuildConfig.VERSION_NAME,
          remoteTag = release.latestTag
        )
        if (isNewer) {
          val dismissed = _uiState.value.config.dismissedReleaseTag == release.latestTag
          _uiState.update {
            it.copy(
              updateCheckStatus = UpdateCheckStatus.UPDATE_AVAILABLE,
              availableUpdate = release,
              showUpdateBanner = manual || !dismissed
            )
          }
          if (!dismissed || manual) {
            UpdateNotifier.showUpdateAvailableNotification(appContext, release)
          }
        } else {
          _uiState.update {
            it.copy(
              updateCheckStatus = UpdateCheckStatus.UP_TO_DATE,
              availableUpdate = null,
              showUpdateBanner = false
            )
          }
        }
      }.onFailure {
        _uiState.update {
          it.copy(updateCheckStatus = if (manual) UpdateCheckStatus.ERROR else UpdateCheckStatus.IDLE)
        }
      }
    }
  }

  fun dismissUpdateBanner() {
    val tag = _uiState.value.availableUpdate?.latestTag ?: ""
    if (tag.isNotEmpty()) {
      repository.updateConfig(_uiState.value.config.copy(dismissedReleaseTag = tag))
    }
    _uiState.update { it.copy(showUpdateBanner = false) }
  }

  fun openAvailableUpdateRelease() {
    val url = _uiState.value.availableUpdate?.releaseUrl ?: return
    UpdateNotifier.openReleaseInBrowser(appContext, url)
  }

  // --- Trainers ---

  fun openTraining(type: UnlockType) {
    when (type) {
      UnlockType.SYMBOL -> _uiState.update {
        it.copy(activeTrainingType = type, tempRecordedPoints = emptyList())
      }
      UnlockType.TAP_COUNT -> _uiState.update {
        it.copy(activeTrainingType = type, tempTapCount = it.config.savedTapCount)
      }
      UnlockType.QUADRANT_COMBO -> _uiState.update {
        it.copy(activeTrainingType = type, tempQuadrantList = emptyList())
      }
    }
  }

  fun closeTraining() {
    _uiState.update {
      it.copy(
        activeTrainingType = null,
        tempRecordedPoints = emptyList(),
        tempQuadrantList = emptyList()
      )
    }
  }

  fun recordTrainingPoints(points: List<PointF>) {
    _uiState.update { it.copy(tempRecordedPoints = points) }
  }

  fun saveTrainedSymbol() {
    val points = _uiState.value.tempRecordedPoints
    if (points.size >= 4) {
      val normalized = GestureMatcher.normalize(points)
      val updated = _uiState.value.config.copy(
        savedSymbolPoints = normalized,
        activeUnlockType = UnlockType.SYMBOL
      )
      repository.updateConfig(updated)
      closeTraining()
    }
  }

  fun updateTempTapCount(count: Int) {
    _uiState.update { it.copy(tempTapCount = count.coerceIn(2, 10)) }
  }

  fun saveTrainedTapCount() {
    val count = _uiState.value.tempTapCount
    val updated = _uiState.value.config.copy(
      savedTapCount = count,
      activeUnlockType = UnlockType.TAP_COUNT
    )
    repository.updateConfig(updated)
    closeTraining()
  }

  fun appendTempQuadrant(q: Int) {
    val current = _uiState.value.tempQuadrantList.toMutableList()
    if (current.size < 8) {
      current.add(q)
      _uiState.update { it.copy(tempQuadrantList = current) }
    }
  }

  fun clearTempQuadrants() {
    _uiState.update { it.copy(tempQuadrantList = emptyList()) }
  }

  fun saveTrainedQuadrantCombo() {
    val combo = _uiState.value.tempQuadrantList
    if (combo.size >= 2) {
      val updated = _uiState.value.config.copy(
        savedQuadrantCombo = combo,
        activeUnlockType = UnlockType.QUADRANT_COMBO
      )
      repository.updateConfig(updated)
      closeTraining()
    }
  }

  fun setTestMode(active: Boolean) {
    tapAccumulator.clear()
    quadrantAccumulator.clear()
    _uiState.update {
      it.copy(
        testModeActive = active,
        practiceFeedback = if (active) PracticeFeedback.SandboxReady(it.config.activeUnlockType) else PracticeFeedback.None,
        testFeedbackSuccess = false
      )
    }
  }

  fun setShowLogsDialog(show: Boolean) {
    _uiState.update { it.copy(showLogsDialog = show) }
  }

  fun setShowPinConfigDialog(show: Boolean) {
    _uiState.update { it.copy(showPinConfigDialog = show) }
  }

  fun clearLogs() {
    repository.clearLogs()
  }

  companion object {
    private const val AUTO_UPDATE_INTERVAL_MS = 6L * 60L * 60L * 1000L // 6 hours
  }
}
