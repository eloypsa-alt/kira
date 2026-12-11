package app.kira.android.presentation.home

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import app.kira.android.di.fixedClock
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlin.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @After fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `state carries the local time of the injected clock`() {
        val clock = fixedClock(Instant.parse("2026-12-10T18:30:00Z"))
        val vm = HomeViewModel(clock, TimeZone.of("America/Santiago"))
        assertEquals(LocalDateTime(2026, 12, 10, 15, 30), vm.uiState.value.now)
    }
}
