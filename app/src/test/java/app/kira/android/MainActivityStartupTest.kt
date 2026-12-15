package app.kira.android

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/**
 * The real entry point starts and shows Inicio: catches a missing resource, font or string in the
 * debug variant on every run (Phase 2A-ter, stage 0).
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class MainActivityStartupTest {

    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun startsOnInicio() {
        compose.onNodeWithText("PRÓXIMO COMPROMISO").assertIsDisplayed()
    }
}
