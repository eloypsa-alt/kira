package app.kira.android.presentation.shell

import androidx.compose.runtime.Stable
import androidx.navigation.NavHostController
import app.kira.android.navigation.TopLevelDestination
import app.kira.android.navigation.navigateToTopLevel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * State of the navigation shell, lifted out of the bottom bar (Phase 2A-ter, D2).
 *
 * Today only KIRA's own bottom bar uses it. It exists so that a later phase can add a native
 * SwiftUI tab bar on iOS 26 (Liquid Glass, ADR-016) that reads [currentTab] and calls [select],
 * while the Compose bar is hidden with KiraApp(showBottomBar = false). Screens, routes, ViewModels
 * and the NavHost would not change.
 */
@Stable
class KiraShellState {
    private val current = MutableStateFlow<TopLevelDestination?>(TopLevelDestination.Home)

    /** The tab that owns the screen on top, or null on a workspace or tool screen. */
    val currentTab: StateFlow<TopLevelDestination?> = current.asStateFlow()

    internal var navController: NavHostController? = null

    /**
     * Same navigation as the bottom bar: one back stack per tab, saved and restored. Calls made
     * while no KiraApp is showing this state are ignored.
     */
    fun select(destination: TopLevelDestination) {
        navController?.navigateToTopLevel(destination)
    }

    internal fun onTopLevelOwnerChanged(tab: TopLevelDestination?) {
        current.value = tab
    }
}
