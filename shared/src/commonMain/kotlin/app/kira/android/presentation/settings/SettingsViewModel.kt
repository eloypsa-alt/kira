package app.kira.android.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.kira.android.di.AppContainer
import app.kira.android.di.containerViewModelFactory
import app.kira.core.domain.model.AnimationMode
import app.kira.core.domain.usecase.ObservePreferencesUseCase
import app.kira.core.domain.usecase.SetAnimationModeUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** What Ajustes shows. [loaded] is false until DataStore has answered once. */
data class SettingsUiState(
    val animationMode: AnimationMode = AnimationMode.System,
    val loaded: Boolean = false,
)

class SettingsViewModel(
    observePreferences: ObservePreferencesUseCase,
    private val setAnimationMode: SetAnimationModeUseCase,
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = observePreferences()
        .map { SettingsUiState(animationMode = it.animationMode, loaded = true) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsUiState())

    fun onAnimationModeSelected(mode: AnimationMode) {
        viewModelScope.launch { setAnimationMode(mode) }
    }

    companion object {
        fun factory(container: AppContainer) = containerViewModelFactory(container) { c, _ ->
            SettingsViewModel(c.observePreferences, c.setAnimationMode)
        }
    }
}
