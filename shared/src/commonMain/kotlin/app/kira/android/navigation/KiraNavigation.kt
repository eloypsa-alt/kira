package app.kira.android.navigation

import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController

/**
 * Switches tab the standard Android way: one back stack per tab, state saved and restored,
 * and the back button from any tab returns to Inicio before leaving the app.
 */
fun NavHostController.navigateToTopLevel(destination: TopLevelDestination) {
    navigate(destination.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

fun NavHostController.navigateToWorkspace(space: WorkspaceKind) {
    navigate(WorkspaceRoute(space)) { launchSingleTop = true }
}

fun NavHostController.navigateToTool(tool: ToolKind) {
    navigate(ToolRoute(tool)) { launchSingleTop = true }
}

fun NavHostController.navigateToSettings() {
    navigate(SettingsRoute) { launchSingleTop = true }
}

/** The tab that owns [destination], or null for secondary destinations (workspaces, tools). */
fun NavDestination?.topLevelOwner(): TopLevelDestination? {
    if (this == null) return null
    return TopLevelDestination.entries.firstOrNull { tab ->
        hierarchy.any { it.hasRoute(tab.routeClass) }
    }
}

/** Opens a screen; a quick second tap does not stack the same screen twice. */
fun <T : Any> NavHostController.navigateSingleTop(route: T) {
    navigate(route) { launchSingleTop = true }
}
