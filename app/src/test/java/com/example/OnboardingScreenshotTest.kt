package com.example

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.test.core.app.ApplicationProvider
import com.example.ui.screens.DeviceSimulatorScreen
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
class OnboardingScreenshotTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun onboarding_login_screen_is_visible() {
    val application = ApplicationProvider.getApplicationContext<Application>()
    val viewModel = AssistantViewModel(application)

    composeTestRule.setContent {
      MyApplicationTheme {
        MainAppContainer(viewModel = viewModel)
      }
    }

    composeTestRule.onNodeWithText("Continuar con Google").assertIsDisplayed()
    composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/onboarding.png")
  }

  @Test
  fun agent_action_labels_are_visible() {
    val application = ApplicationProvider.getApplicationContext<Application>()
    val viewModel = AssistantViewModel(application)

    composeTestRule.setContent {
      MyApplicationTheme {
        DeviceSimulatorScreen(viewModel = viewModel)
      }
    }

    listOf("WhatsApp", "Historial Notis", "Crear Alarma", "Plan Cartagena").forEach { label ->
      composeTestRule.onNodeWithText(label).assertIsDisplayed()
    }
    composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/agent.png")
  }
}