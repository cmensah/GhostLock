package com.example

import android.content.Context
import android.content.res.Configuration
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.AppIconAlias
import com.example.data.model.DecoyMode
import com.example.data.model.MotionSensitivity
import com.example.data.model.SecurityConfig
import com.example.data.model.UnlockType
import com.example.data.repository.SecurityRepository
import com.example.data.security.CryptoVault
import com.example.logic.GestureMatcher
import com.example.logic.GitHubUpdateChecker
import com.example.logic.MotionTamperMonitor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("GhostLock", appName)
  }

  @Test
  fun `gesture matcher recognizes identical symbol`() {
    val defaultSymbol = SecurityConfig.defaultSymbolPoints()
    val score = GestureMatcher.calculateMatchScore(defaultSymbol, defaultSymbol)
    assertTrue("Self match score should be >= 0.85, got $score", score >= 0.85f)
  }

  @Test
  fun `crypto vault encrypts decrypts and hashes pin safely`() {
    val vault = CryptoVault()
    val original = "{\"secret\":\"ghostlock-v1.1\"}"
    val encrypted = vault.encrypt(original)
    assertTrue(encrypted.startsWith("v1:"))
    assertNotEquals(original, encrypted)
    assertEquals(original, vault.decrypt(encrypted))

    val (hash, salt) = vault.hashPin("7492")
    assertTrue(vault.verifyPin("7492", hash, salt))
    assertFalse(vault.verifyPin("1234", hash, salt))
  }

  @Test
  fun `progressive pin lockout curve escalates correctly`() {
    assertEquals(0L, CryptoVault.calculateLockoutDurationMs(1))
    assertEquals(0L, CryptoVault.calculateLockoutDurationMs(2))
    assertEquals(5_000L, CryptoVault.calculateLockoutDurationMs(3))
    assertEquals(15_000L, CryptoVault.calculateLockoutDurationMs(4))
    assertEquals(30_000L, CryptoVault.calculateLockoutDurationMs(5))
    assertEquals(60_000L, CryptoVault.calculateLockoutDurationMs(6))
    assertEquals(60_000L, CryptoVault.calculateLockoutDurationMs(10))
  }

  @Test
  fun `security repository saves encrypted config and verifies salted pin`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = SecurityRepository(context)

    val customConfig = SecurityConfig(
      activeUnlockType = UnlockType.TAP_COUNT,
      savedTapCount = 5,
      selectedLanguageTag = "fr",
      decoyMode = DecoyMode.SYSTEM_UPDATE,
      enableMotionDetection = true,
      motionSensitivity = MotionSensitivity.HIGH,
      appIconAlias = AppIconAlias.CALCULATOR,
      onboardingCompleted = true,
      githubRepoSlug = "cmer/GhostLock"
    )
    repo.updateConfig(customConfig)
    repo.saveEmergencyPin("987654")

    val loaded = repo.configFlow.value
    assertEquals(UnlockType.TAP_COUNT, loaded.activeUnlockType)
    assertEquals(5, loaded.savedTapCount)
    assertEquals(6, loaded.pinLength)
    assertTrue(loaded.isCustomPinConfigured)
    assertEquals("fr", loaded.selectedLanguageTag)
    assertEquals(DecoyMode.SYSTEM_UPDATE, loaded.decoyMode)
    assertTrue(loaded.enableMotionDetection)
    assertEquals(MotionSensitivity.HIGH, loaded.motionSensitivity)
    assertEquals(AppIconAlias.CALCULATOR, loaded.appIconAlias)
    assertEquals("cmer/GhostLock", loaded.githubRepoSlug)
    assertTrue(repo.verifyEmergencyPin("987654"))
    assertFalse(repo.verifyEmergencyPin("1234"))
  }

  @Test
  fun `motion tamper monitor computes magnitude and thresholds`() {
    val magnitude = MotionTamperMonitor.computeMagnitude(3f, 4f, 0f)
    assertEquals(5f, magnitude, 0.001f)
    assertTrue(MotionTamperMonitor.exceedsThreshold(2.5f, MotionSensitivity.HIGH))
    assertTrue(MotionTamperMonitor.exceedsThreshold(2.5f, MotionSensitivity.MEDIUM))
    assertFalse(MotionTamperMonitor.exceedsThreshold(2.5f, MotionSensitivity.LOW))
    assertTrue(MotionTamperMonitor.exceedsThreshold(magnitude, MotionSensitivity.LOW))
  }

  @Test
  fun `github update checker validates slugs urls and semver comparisons`() {
    assertTrue(GitHubUpdateChecker.isValidRepoSlug("owner-name/GhostLock.Android"))
    assertFalse(GitHubUpdateChecker.isValidRepoSlug("https://github.com/owner/repo"))
    assertFalse(GitHubUpdateChecker.isValidRepoSlug("../evil/repo"))

    assertTrue(GitHubUpdateChecker.isSafeGitHubReleaseUrl("https://github.com/owner/GhostLock/releases/tag/v1.2.0"))
    assertFalse(GitHubUpdateChecker.isSafeGitHubReleaseUrl("http://github.com/owner/GhostLock/releases"))
    assertFalse(GitHubUpdateChecker.isSafeGitHubReleaseUrl("https://evil.example.com/apk"))

    assertTrue(GitHubUpdateChecker.isRemoteVersionNewer("1.1.0", "v1.2.0"))
    assertTrue(GitHubUpdateChecker.isRemoteVersionNewer("1.1.0", "v1.1.1"))
    assertFalse(GitHubUpdateChecker.isRemoteVersionNewer("1.1.0", "v1.1.0"))
    assertFalse(GitHubUpdateChecker.isRemoteVersionNewer("1.2.0", "v1.1.9"))
  }

  @Test
  fun `french locale resolves localized arm label`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val config = Configuration(context.resources.configuration)
    config.setLocale(Locale.FRENCH)
    val localizedContext = context.createConfigurationContext(config)
    val armLabel = localizedContext.getString(R.string.nav_arm)
    assertEquals("Armer", armLabel)
  }
}
