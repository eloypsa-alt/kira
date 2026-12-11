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
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toJavaLocalDateTime
import kotlinx.datetime.toLocalDateTime
import java.time.LocalDateTime
import kotlin.time.Clock

/** What Inicio shows. Phase 2A: only the live clock; stored activity arrives in 2B. */
data class HomeUiState(val now: LocalDateTime)

class HomeViewModel(
    private val clock: Clock,
    private val timeZone: TimeZone,
) : ViewModel() {

    // The UI still formats with java.time; it moves to common code with Compose
    // Multiplatform (ADR-016). The clock and time zone are already multiplatform.
    private fun localNow(): LocalDateTime = clock.now().toLocalDateTime(timeZone).toJavaLocalDateTime()

    val uiState: StateFlow<HomeUiState> = flow {
        while (true) {
            val current = localNow()
            emit(HomeUiState(current))
            val intoMinute = current.second * 1_000L + current.nano / 1_000_000
            delay((60_000L - intoMinute).coerceAtLeast(1_000))
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState(localNow()),
    )

    companion object {
        fun factory(container: AppContainer) =
            containerViewModelFactory(container) { c, _ -> HomeViewModel(c.clock, c.timeZone) }
    }
}
