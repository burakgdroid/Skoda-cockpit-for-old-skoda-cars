package com.example

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], qualifiers = "w800dp-h360dp-land-hdpi")
class Android13LaunchTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `all cockpit tabs render cleanly on android 13 landscape`() {
        composeRule.waitForIdle()
        assertTrue(
            "Home Android Auto button missing on Android 13",
            composeRule.onAllNodesWithTag("home_android_auto_button").fetchSemanticsNodes().isNotEmpty()
        )

        // Toggle Demo mode safely
        composeRule.onNodeWithTag("demo_toggle_button").performClick()
        composeRule.waitForIdle()

        // Trip tab
        composeRule.onNodeWithTag("rail_trip").performClick()
        composeRule.waitForIdle()
        assertTrue(
            "Trip GPS button missing on Android 13",
            composeRule.onAllNodesWithTag("trip_gps_button").fetchSemanticsNodes().isNotEmpty()
        )

        // Media tab
        composeRule.onNodeWithTag("rail_media").performClick()
        composeRule.waitForIdle()
        assertTrue(
            "Media volume slider missing on Android 13",
            composeRule.onAllNodesWithTag("media_volume_slider").fetchSemanticsNodes().isNotEmpty()
        )

        // Vehicle tab
        composeRule.onNodeWithTag("rail_vehicle").performClick()
        composeRule.waitForIdle()
        assertTrue(
            "Edit odometer button missing on Android 13",
            composeRule.onAllNodesWithTag("edit_odometer_button").fetchSemanticsNodes().isNotEmpty()
        )
    }
}
