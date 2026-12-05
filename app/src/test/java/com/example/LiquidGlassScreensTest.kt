package com.example

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.test.core.app.ApplicationProvider
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.RelationshipMemoryScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.AssistantViewModel
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class LiquidGlassScreensTest {
    @get:Rule val composeTestRule = createComposeRule()

    @Test
    fun chatScreenShowsLiquidGlassComposer() {
        val viewModel = AssistantViewModel(ApplicationProvider.getApplicationContext<Application>())
        composeTestRule.setContent { MyApplicationTheme { ChatScreen(viewModel) } }
        composeTestRule.onNodeWithText("Pregúntale algo a tu asistente...").assertIsDisplayed()
        composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/liquid-glass-chat.png")
    }

    @Test
    fun memoryScreenShowsGlassCardsAndSettings() {
        val viewModel = AssistantViewModel(ApplicationProvider.getApplicationContext<Application>())
        composeTestRule.setContent { MyApplicationTheme { RelationshipMemoryScreen(viewModel) } }
        composeTestRule.onNodeWithText("Nivel de Relación").assertIsDisplayed()
        composeTestRule.onNodeWithText("Motor de Inteligencia").assertIsDisplayed()
        composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/liquid-glass-memory.png")
    }

    @Test
    fun voiceModeExplainsRealSpeechInputAndShowsMicrophoneOrb() {
        val viewModel = AssistantViewModel(ApplicationProvider.getApplicationContext<Application>())
        viewModel.setVoiceMode(true)
        composeTestRule.setContent { MyApplicationTheme { ChatScreen(viewModel) } }

        composeTestRule.onNodeWithText("Pulsa y habla con DulceApp").assertIsDisplayed()
        composeTestRule.onNodeWithText(
            "Toca el círculo y habla. Puedes preguntar o pedir ayuda; Dulce usará la conversación normal para responder."
        ).assertIsDisplayed()
        composeTestRule.onNodeWithTag("orb_voice_button").assertIsDisplayed()
        composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/voice-input.png")
    }
}
