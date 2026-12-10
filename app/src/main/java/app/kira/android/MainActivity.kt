package app.kira.android

import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import app.kira.android.di.LocalAppContainer
import app.kira.android.presentation.shell.KiraApp
import app.kira.core.designsystem.theme.KiraMotion
import app.kira.core.designsystem.theme.KiraTheme

class MainActivity : ComponentActivity() {

    private val animationsEnabled = mutableStateOf(true)

    override fun onCreate(savedInstanceState: Bundle?) {
        // KIRA is dark-only in Phase 1, so system bar icons are always light.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        animationsEnabled.value = systemAnimationsEnabled()
        setContent {
            CompositionLocalProvider(LocalAppContainer provides (application as KiraApplication).container) {
                KiraTheme(motion = KiraMotion(enabled = animationsEnabled.value)) {
                    KiraApp()
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // The setting can change while KIRA is in the background (the user goes to Settings
        // and comes back); changing it does not recreate the activity, so re-read it here.
        animationsEnabled.value = systemAnimationsEnabled()
    }

    /**
     * Respects Android's "Remove animations" accessibility setting. An in-app switch that
     * overrides it will be stored in DataStore once persistence lands (Phase 2).
     */
    private fun systemAnimationsEnabled(): Boolean =
        Settings.Global.getFloat(contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) != 0f
}
