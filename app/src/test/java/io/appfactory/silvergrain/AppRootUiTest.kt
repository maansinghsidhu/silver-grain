package io.appfactory.silvergrain

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertContentDescriptionContains
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import io.appfactory.silvergrain.ui.AppRoot
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class AppRootUiTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Before
    fun setUp() {
        AppContainer.resetForTests()
    }

    @After
    fun tearDown() {
        AppContainer.resetForTests()
    }

    @Test
    fun appRoot_dialStepsNavigateTabsAndToggleProPreview() {
        composeRule.setContent {
            AppRoot()
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("exposure_dial").assertIsDisplayed()
        composeRule.onNodeWithTag("dial_aperture_value").assertTextEquals("f/5.6")

        composeRule.onNodeWithTag("dial_step_plus").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("dial_aperture_value").assertTextEquals("f/6.7")
        composeRule.onNodeWithTag("exposure_dial").assertContentDescriptionContains("f/6.7", substring = true)

        composeRule.onNodeWithTag("tab_logbook").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Film Roll Logbook").assertIsDisplayed()

        composeRule.onNodeWithTag("tab_darkroom").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Darkroom & Pro Optics").assertIsDisplayed()

        composeRule.onNodeWithTag("tab_settings").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Calibration & Settings").assertIsDisplayed()
        composeRule.onNodeWithTag("tier_status_badge").assertTextContains("FREE", substring = true)

        composeRule.onNodeWithTag("dev_preview_toggle").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 3_000) {
            composeRule
                .onAllNodesWithTag("switch_pro_preview")
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        composeRule.onNodeWithTag("switch_pro_preview").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule
                .onAllNodesWithTag("tier_status_badge")
                .fetchSemanticsNodes()
                .any { node ->
                    node.config
                        .getOrNull(SemanticsProperties.Text)
                        ?.any { it.text.contains("PRO") } == true
                }
        }
        composeRule.onNodeWithTag("tier_status_badge").assertTextContains("PRO", substring = true)
    }
}
