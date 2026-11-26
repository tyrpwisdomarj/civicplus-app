package com.example

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xxhdpi")
class TravelNavigationRobolectricTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `top bar 3D Travel button opens Travel 3D Explorer and all 4 mobile tabs work`() {
        composeRule.waitForIdle()

        // 1. Tap prominent top-bar 3D Travel shortcut
        composeRule.onNodeWithTag("top_bar_travel_3d_btn").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        // 2. Verify 3D Map and pinned 4-tab bar are immediately visible
        composeRule.onNodeWithTag("travel_3d_map_canvas").assertIsDisplayed()
        composeRule.onNodeWithTag("travel_mobile_tab_map").assertIsDisplayed()
        composeRule.onNodeWithTag("travel_tab_guide").assertIsDisplayed()
        composeRule.onNodeWithTag("travel_tab_booking").assertIsDisplayed()
        composeRule.onNodeWithTag("travel_tab_tickets").assertIsDisplayed()

        // 3. Open AI 3D Guide tab
        composeRule.onNodeWithTag("travel_tab_guide").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("generate_ai_travel_guide_btn").assertExists()

        // 4. Open Book Seats tab, pick 3D seat, and launch UPI payment modal
        composeRule.onNodeWithTag("travel_tab_booking").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("seat_B1_18").performScrollTo().performClick()
        composeRule.onNodeWithTag("confirm_travel_booking_btn").performScrollTo().performClick()
        composeRule.waitForIdle()

        // 5. Verify UPI payment checkout modal renders with Pay ₹1 button
        composeRule.onNodeWithTag("travel_payment_modal").assertIsDisplayed()
        composeRule.onNodeWithTag("checkout_confirm_pay_btn").assertExists()
    }

    @Test
    fun `landing quick launch card and bottom nav open Travel 3D Explorer cleanly`() {
        composeRule.waitForIdle()

        // Landing screen quick-launch banner opens Travel & 3D Explorer
        composeRule.onNodeWithTag("landing_open_travel_3d_card").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("travel_3d_map_canvas").assertIsDisplayed()

        // Switch away and return via bottom nav bar
        composeRule.onNodeWithTag("bottom_nav_police").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("bottom_nav_travel").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("travel_3d_map_canvas").assertIsDisplayed()
    }

    @Test
    fun `mobile drawer opens Travel 3D Explorer cleanly`() {
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("mobile_sidebar_toggle").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("sidebar_nav_travel").assertExists().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("travel_3d_map_canvas").assertIsDisplayed()
    }
}
