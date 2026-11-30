package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.ui.i18n.ArabicStrings
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CalisthenicsUiRobolectricTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  @Test
  fun `arabic onboarding completes and navigates across all 6 main destinations`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val container = AppContainer(context)

    composeTestRule.setContent {
      CalisthenicsOsRoot(container = container)
    }

    composeTestRule.waitUntil(timeoutMillis = 10_000) {
      runCatching {
        composeTestRule.onNodeWithTag("onboarding_finish_button").fetchSemanticsNode()
        true
      }.getOrDefault(false)
    }

    composeTestRule.onNodeWithTag("onboarding_lang_ar").performScrollTo().performClick()
    composeTestRule.onNodeWithTag("onboarding_finish_button").performScrollTo().performClick()

    composeTestRule.waitUntil(timeoutMillis = 10_000) {
      runCatching {
        composeTestRule.onNodeWithTag("nav_${Routes.DASHBOARD}").fetchSemanticsNode()
        true
      }.getOrDefault(false)
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("nav_${Routes.DASHBOARD}").assertIsDisplayed()

    composeTestRule.onNodeWithTag("nav_${Routes.TRAINING}").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("create_program_btn").assertIsDisplayed()

    composeTestRule.onNodeWithTag("nav_${Routes.EXERCISES}").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("exercises_search_input").assertIsDisplayed()

    composeTestRule.onNodeWithTag("nav_${Routes.PROGRESS}").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText(ArabicStrings.consistencySection).assertIsDisplayed()

    composeTestRule.onNodeWithTag("nav_${Routes.SKILLS}").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("skills_create_btn").assertIsDisplayed()

    composeTestRule.onNodeWithTag("nav_${Routes.SETTINGS}").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText(ArabicStrings.appearanceAndLanguage).assertIsDisplayed()

    assert(ArabicStrings.navDashboard == "الرئيسية")
  }
}
