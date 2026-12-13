package app.kira.android

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.window.ComposeUIViewController
import app.kira.android.di.AppContainer
import app.kira.android.di.DefaultAppContainer
import app.kira.android.di.LocalAppContainer
import app.kira.android.presentation.shell.KiraApp
import app.kira.android.presentation.shell.rememberSystemAnimationsEnabled
import app.kira.core.data.KiraDataLayer
import app.kira.core.data.create
import app.kira.core.designsystem.theme.KiraMotion
import app.kira.core.designsystem.theme.KiraTheme
import platform.UIKit.UIViewController

/** The single application container for the whole process, as on Android (ADR-011). */
private val container: AppContainer by lazy { DefaultAppContainer(KiraDataLayer.create()) }

/** Entry point used by iosApp (SwiftUI). Same theme and shell as Android's MainActivity. */
@Suppress("FunctionName", "unused")
fun MainViewController(): UIViewController = ComposeUIViewController {
    CompositionLocalProvider(LocalAppContainer provides container) {
        KiraTheme(motion = KiraMotion(enabled = rememberSystemAnimationsEnabled())) {
            KiraApp()
        }
    }
}
