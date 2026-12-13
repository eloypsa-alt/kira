package app.kira.android.presentation.shell

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.kira.android.di.LocalAppContainer
import app.kira.core.designsystem.theme.KiraMotion
import app.kira.core.domain.model.AnimationMode
import kotlinx.coroutines.flow.map

/**
 * Decision E3 of Phase 2B: the user's choice in Ajustes wins inside KIRA. "Seguir el sistema"
 * (the default) follows the platform setting (Android's animator scale, iOS Reduce Motion).
 */
fun animationsEnabled(mode: AnimationMode, systemEnabled: Boolean): Boolean = when (mode) {
    AnimationMode.System -> systemEnabled
    AnimationMode.On -> true
    AnimationMode.Off -> false
}

/** The motion policy for the whole app. Must be called inside the LocalAppContainer provider. */
@Composable
fun rememberKiraMotion(): KiraMotion {
    val container = LocalAppContainer.current
    val modes = remember(container) { container.observePreferences().map { it.animationMode } }
    val mode by modes.collectAsStateWithLifecycle(initialValue = AnimationMode.System)
    val system = rememberSystemAnimationsEnabled()
    return KiraMotion(enabled = animationsEnabled(mode, system))
}
