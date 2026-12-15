package com.example

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp")
class GuestFlowTest {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()

    @org.junit.After fun clearLocalState() {
        val app = ui.activity.application as CalmFocusApplication
        kotlinx.coroutines.runBlocking(kotlinx.coroutines.Dispatchers.IO) {
            app.database.clearAllTables()
        }
    }

    private fun node(tag: String): SemanticsNodeInteraction {
        ui.waitUntil(15000) {
            ui.mainClock.advanceTimeBy(100)
            ui.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
        }
        return ui.onNodeWithTag(tag)
    }

    @Test fun loginLinkOpensLoginTab() {
        node("onboarding_login_link").performClick()
        node("input_login_email").assertExists()
        node("input_login_password").assertExists()
    }

    @Test fun guestSetsPinAndAddsSite() {
        node("onboarding_guest_link").performClick()
        node("permissions_continue_button").performScrollTo().performClick()
        node("setup_pin_screen")
        repeat(2) { "654321".forEach { node("keypad_digit_$it").performClick() } }
        node("bottom_tab_blocklist").performClick()
        node("fab_add_rule").performClick()
        node("input_new_domain").performTextInput("https://www.example.org/foo")
        node("save_rule_button").performScrollTo().performClick()
        node("switch_rule_example.org").assertIsOn().performClick()
        "654321".forEach { node("keypad_digit_$it").performClick() }
        ui.waitUntil(10000) {
            ui.onAllNodes(hasTestTag("switch_rule_example.org") and isOff()).fetchSemanticsNodes().isNotEmpty()
        }
    }
}
