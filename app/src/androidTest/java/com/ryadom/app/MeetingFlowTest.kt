package com.ryadom.app

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import androidx.lifecycle.ViewModelProvider
import com.ryadom.app.data.MeetingStore
import com.ryadom.app.ui.MeetingViewModel
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class MeetingFlowTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    @Before fun reset() {
        rule.runOnUiThread { ViewModelProvider(rule.activity)[MeetingViewModel::class.java].clear() }
    }

    @Test fun validatesSavesAndRestoresMeeting() {
        rule.onNodeWithTag("editMeeting").performScrollTo().performClick()
        rule.onNodeWithTag("saveMeeting").performScrollTo().performClick()
        rule.onNodeWithTag("validationError").assertTextEquals("Напишите, как вас зовут")
        rule.onNodeWithTag("firstName").performTextInput("Аня")
        rule.onNodeWithTag("secondName").performTextInput("Саша")
        rule.onNodeWithTag("saveMeeting").performScrollTo().performClick()
        rule.waitForIdle()
        val store = MeetingStore(InstrumentationRegistry.getInstrumentation().targetContext)
        assertEquals("Аня", store.load()?.firstName)
        val before = store.load()
        rule.activityRule.scenario.recreate()
        rule.onNodeWithText("Аня").assertExists()
        rule.onNodeWithText("Саша").assertExists()
        assertEquals(before, store.load())
    }

    @Test fun previewDoesNotCreateOrChangeMeeting() {
        val store = MeetingStore(InstrumentationRegistry.getInstrumentation().targetContext)
        assertNull(store.load())
        rule.onNodeWithTag("playDemo").performScrollTo()
        rule.mainClock.autoAdvance = false
        rule.onNodeWithTag("playDemo").performClick()
        rule.mainClock.advanceTimeBy(1000)
        rule.onNodeWithText("Демо").assertExists()
        rule.onNodeWithContentDescription("Завершить просмотр").performClick()
        rule.mainClock.autoAdvance = true
        assertNull(store.load())
    }
}
