package com.example

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.example.ui.screens.IntroScreen
import com.example.ui.screens.HomeScreen
import com.example.viewmodel.SurveyViewModel
import com.example.ui.theme.MyApplicationTheme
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
class GreetingScreenshotTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun greeting_screenshot() {
    composeTestRule.setContent { 
      MyApplicationTheme { 
        IntroScreen(onFinished = {})
      } 
    }

    composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/intro.png")
  }

  @Test
  fun home_screenshot() {
    val context = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
    val application = context as android.app.Application
    val viewModel = SurveyViewModel(application)
    composeTestRule.setContent {
      MyApplicationTheme { 
        HomeScreen(
          viewModel = viewModel,
          onNavigateToProject = {},
          onNavigateToProjects = {},
          onNavigateToTrash = {},
          onNavigateToSettings = {},
          onNavigateToHelp = {},
          onNavigateToExtras = {}
        )
      }
    }

    composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/home.png")
  }
}
