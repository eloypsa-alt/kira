package app.kira.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import app.kira.android.di.LocalAppContainer
import app.kira.android.presentation.shell.KiraApp
import app.kira.android.presentation.shell.rememberSystemAnimationsEnabled
import app.kira.core.designsystem.theme.KiraMotion
import app.kira.core.designsystem.theme.KiraTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        // KIRA is dark-only in Phase 1, so system bar icons are always light.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        setContent {
            CompositionLocalProvider(LocalAppContainer provides (application as KiraApplication).container) {
                KiraTheme(motion = KiraMotion(enabled = rememberSystemAnimationsEnabled())) {
                    KiraApp()
                }
            }
        }
    }
}
