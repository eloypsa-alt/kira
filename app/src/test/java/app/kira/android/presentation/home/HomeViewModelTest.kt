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
import java.time.Clock
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @After fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `state carries the local time of the injected clock`() {
        val clock = Clock.fixed(Instant.parse("2026-12-10T18:30:00Z"), ZoneId.of("America/Santiago"))
        val vm = HomeViewModel(clock)
        assertEquals(LocalDateTime.of(2026, 12, 10, 15, 30), vm.uiState.value.now)
    }
}
