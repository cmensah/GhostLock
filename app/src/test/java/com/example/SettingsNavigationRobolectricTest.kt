package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.SecurityConfig
import com.example.data.repository.SecurityRepository
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SettingsNavigationRobolectricTest {

  @get:Rule(order = 0)
  val seedPrefsRule = object : ExternalResource() {
    override fun before() {
      val context = ApplicationProvider.getApplicationContext<Context>()
      val repo = SecurityRepository(context)
      repo.updateConfig(
        SecurityConfig(
          onboardingCompleted = true,
          selectedLanguageTag = "fr"
        )
      )
      repo.saveEmergencyPin("5829")
    }
  }

  @get:Rule(order = 1)
  val composeTestRule = createAndroidComposeRule<MainActivity>()

  @Test
  fun `clicking settings tab in french locale opens settings without crashing`() {
    // Advance past the brief liquid splash animation
    composeTestRule.mainClock.advanceTimeBy(2_500L)
    composeTestRule.waitForIdle()

    // Navigate to Settings tab
    composeTestRule.onNodeWithTag("nav_settings").performClick()
    composeTestRule.waitForIdle()

    // Verify key Settings cards mount cleanly (including GitHubUpdatesSettingsCard permission launcher)
    composeTestRule.onNodeWithTag("failsafe_settings_card").assertIsDisplayed()
    composeTestRule.onNodeWithTag("decoy_mode_card").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("motion_defense_card").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("discreet_icon_card").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("github_updates_card").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("language_settings_card").performScrollTo().assertIsDisplayed()
  }
}
