package io.github.mixanoise.jetpackui.lab

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test

class FocusLabTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    @Test fun toggleUpdatesProgress() {
        rule.onNodeWithText("Build custom components").performScrollTo().performClick()
        rule.onNodeWithText("2 of 3 complete").performScrollTo().assertIsDisplayed()
    }

    @Test fun addTaskAndFilter() {
        rule.onNodeWithContentDescription("New task").performScrollTo().performTextInput("Write UI tests")
        rule.onNodeWithText("Add task").performScrollTo().performClick()
        rule.onNodeWithText("Write UI tests").performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("Show done").performScrollTo().performClick()
        rule.onNodeWithText("Write UI tests").assertDoesNotExist()
    }

    @Test fun darkThemeAndReducedMotionControls() {
        rule.onNodeWithText("Dark theme").performScrollTo().performClick()
        rule.onNodeWithText("Dark theme (selected)").assertExists()
        rule.onNodeWithText("Reduce motion").performScrollTo().performClick().assertIsOn()
    }

    @Test fun emptyFilter() {
        rule.onNodeWithText("Show done").performScrollTo().performClick()
        rule.onNodeWithText("Review design tokens").performScrollTo().performClick()
        rule.onNodeWithText("Nothing here").performScrollTo().assertIsDisplayed()
    }
}
