package app.kira.android.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.kira.android.di.AppContainer
import app.kira.android.di.containerViewModelFactory
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import java.time.Clock
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit

/** What Inicio shows. Phase 2A: only the live clock; stored activity arrives in 2B. */
data class HomeUiState(val now: LocalDateTime)

class HomeViewModel(private val clock: Clock) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = flow {
        while (true) {
            val current = LocalDateTime.now(clock)
            emit(HomeUiState(current))
            val nextMinute = current.truncatedTo(ChronoUnit.MINUTES).plusMinutes(1)
            delay(ChronoUnit.MILLIS.between(current, nextMinute).coerceAtLeast(1_000))
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState(LocalDateTime.now(clock)),
    )

    companion object {
        fun factory(container: AppContainer) =
            containerViewModelFactory(container) { c, _ -> HomeViewModel(c.clock) }
    }
}
