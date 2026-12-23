package com.prathyasha.prayer.ui.main

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import com.prathyasha.prayer.MainActivity
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/**
 * Smoke test launching [MainActivity] and asserting the initial splash or home screen renders.
 */
class MainScreenTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun appLaunches_andRendersTitle() {
        val hasTitle = composeTestRule.onAllNodesWithText("Prathyasha", substring = true)
            .fetchSemanticsNodes().isNotEmpty() ||
            composeTestRule.onAllNodesWithText("പ്രത്യാശ", substring = true)
                .fetchSemanticsNodes().isNotEmpty()
        assertTrue("Expected Prathyasha title to be rendered on launch", hasTitle)
    }

    @Test
    fun homeOrSplash_isInteractive() {
        composeTestRule.onAllNodesWithText("പ്രത്യാശ", substring = true)
            .takeIf { it.fetchSemanticsNodes().isNotEmpty() }
            ?.get(0)
            ?.assertIsDisplayed()
            ?: composeTestRule.onAllNodesWithText("Prathyasha", substring = true)[0]
                .assertIsDisplayed()
    }
}
