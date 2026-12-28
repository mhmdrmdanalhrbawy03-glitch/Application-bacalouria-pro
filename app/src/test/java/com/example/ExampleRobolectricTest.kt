package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.ui.screens.AuthScreen
import com.example.ui.theme.ManarAcademyTheme
import com.google.firebase.FirebaseApp
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertTrue("Expected non-blank app_name", appName.isNotBlank())
    val dbId = context.getString(R.string.firestore_database_id)
    assertTrue("Expected non-blank firestore_database_id", dbId.isNotBlank())
    val webClientId = context.getString(R.string.default_web_client_id)
    assertTrue("Expected valid default_web_client_id", webClientId.endsWith(".apps.googleusercontent.com"))
    assertFalse("Placeholder client ID found", webClientId.contains("placeholder", ignoreCase = true))
  }

  @Test
  fun `mainActivity launches and initializes without crash`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val app = FirebaseApp.initializeApp(context) ?: FirebaseApp.getInstance()
    assertNotNull("FirebaseApp should initialize", app)

    val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
    val activity = controller.get()
    assertNotNull("MainActivity should be created", activity)
    controller.pause().stop().destroy()
  }

  @Test
  fun `authScreen renders google sign in button`() {
    composeTestRule.setContent {
      ManarAcademyTheme {
        AuthScreen(onAuthSuccess = {})
      }
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("google_sign_in_button")
      .performScrollTo()
      .assertIsDisplayed()
  }
}
