package com.example

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.test.espresso.Espresso.pressBack
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.semantics.SemanticsActions
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class ExampleInstrumentedTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun launcherActivityStartsAndCreatesWindow() {
        composeRule.onNodeWithTag("nav_animals").assertIsDisplayed()
    }

    @Test
    fun animalCardCanReceiveFocusAndActivateWithRemoteOk() {
        composeRule.onNodeWithTag("nav_animals").performClick()
        val animalCard = composeRule.onNodeWithTag("animal_character_card")
        animalCard.assertIsDisplayed()
        animalCard.performSemanticsAction(SemanticsActions.RequestFocus)
        animalCard.assertIsFocused()
        animalCard.performKeyInput { pressKey(Key.Enter) }
        pressBack()
        composeRule.onNodeWithTag("nav_animals").assertIsDisplayed()
    }

    @Test
    fun seasonTabsAreFocusableAndDpadCanMoveBetweenThem() {
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasTestTag("card_game_seasons"))
        composeRule.onNodeWithTag("card_game_seasons").performClick()
        val winterTab = composeRule.onNodeWithTag("season_tab_0")
        val summerTab = composeRule.onNodeWithTag("season_tab_1")
        winterTab.assertIsDisplayed()
        winterTab.performSemanticsAction(SemanticsActions.RequestFocus)
        winterTab.assertIsFocused()
        winterTab.performKeyInput { pressKey(Key.DirectionRight) }
        summerTab.assertIsFocused()
    }
}
