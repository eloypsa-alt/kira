package app.kira.android.presentation.shell

import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination
import androidx.navigation.NavBackStackEntry
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import org.jetbrains.compose.resources.stringResource
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import app.kira.shared.resources.*
import app.kira.android.navigation.CalendarRoute
import app.kira.android.navigation.HomeRoute
import app.kira.android.navigation.KeepRoute
import app.kira.android.navigation.NucleoRoute
import app.kira.android.navigation.PlanRoute
import app.kira.android.navigation.SettingsRoute
import app.kira.android.navigation.navigateToSettings
import app.kira.android.presentation.settings.SettingsRoute
import app.kira.android.navigation.ToolRoute
import app.kira.android.navigation.ToolRouteTypeMap
import app.kira.android.navigation.TopLevelDestination
import app.kira.android.navigation.WorkspaceRoute
import app.kira.android.navigation.WorkspaceRouteTypeMap
import app.kira.android.navigation.navigateToTool
import app.kira.android.navigation.navigateToWorkspace
import app.kira.android.navigation.topLevelOwner
import app.kira.android.presentation.home.HomeRoute
import app.kira.android.presentation.section.SectionCatalog
import app.kira.android.presentation.section.SectionScreen
import app.kira.android.presentation.academic.AcademicRoute
import app.kira.android.presentation.academic.SemesterDetailRoute
import app.kira.android.presentation.academic.SemesterFormEntry
import app.kira.android.presentation.academic.SubjectFormEntry
import app.kira.android.navigation.SemesterFormRoute
import app.kira.android.navigation.SubjectFormRoute
import app.kira.android.navigation.SemesterRoute
import app.kira.android.navigation.navigateSingleTop
import app.kira.android.presentation.home.RecentTarget
import app.kira.android.navigation.ProjectFormRoute
import app.kira.android.presentation.projects.ProjectFormEntry
import app.kira.android.presentation.projects.ProjectListRoute
import app.kira.core.domain.model.ProjectId
import app.kira.android.navigation.WorkspaceKind
import app.kira.core.domain.model.SemesterId
import app.kira.core.domain.model.SubjectId
import app.kira.core.designsystem.component.KiraBottomBar
import app.kira.core.designsystem.component.KiraTabItem
import app.kira.core.designsystem.component.KiraTopBar
import app.kira.core.designsystem.illustration.KiraGlyph
import app.kira.core.designsystem.theme.KiraMotion
import app.kira.core.designsystem.theme.KiraTheme
import app.kira.core.designsystem.theme.kiraBackdrop
import kotlinx.coroutines.launch

/**
 * Hybrid navigation shell (spec section 4):
 *  - primary bar with the five tabs, always visible (showBottomBar = false is reserved for a
 *    future native iOS tab bar driven by [KiraShellState], D2);
 *  - drawer with the four workspaces and the four complementary tools;
 *  - workspaces and tools open as pushed screens with a back affordance.
 */
@Composable
fun KiraApp(
    navController: NavHostController = rememberNavController(),
    shellState: KiraShellState = remember { KiraShellState() },
    showBottomBar: Boolean = true,
) {
    val colors = KiraTheme.colors
    val motion = KiraTheme.motion
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentTab = backStackEntry?.destination.topLevelOwner()
    val isTopLevel = currentTab != null
    DisposableEffect(shellState, navController) {
        shellState.navController = navController
        onDispose { shellState.navController = null }
    }
    // Nothing is published before the NavHost has its first entry, so currentTab never shows a
    // false null at start-up.
    SideEffect { if (backStackEntry != null) shellState.onTopLevelOwnerChanged(currentTab) }

    val tabs = TopLevelDestination.entries.map { KiraTabItem(stringResource(it.labelRes), it.glyph) }

    ModalNavigationDrawer(
        drawerState = drawerState,
        // The edge swipe only opens the drawer from top-level screens; on pushed screens the
        // same gesture is the system back gesture.
        gesturesEnabled = isTopLevel || drawerState.isOpen,
        scrimColor = colors.background.copy(alpha = 0.72f),
        drawerContent = {
            KiraDrawerContent(
                currentEntry = backStackEntry,
                onWorkspace = {
                    scope.launch { drawerState.close() }
                    navController.navigateToWorkspace(it)
                },
                onTool = {
                    scope.launch { drawerState.close() }
                    navController.navigateToTool(it)
                },
                onSettings = {
                    scope.launch { drawerState.close() }
                    navController.navigateToSettings()
                },
                onClose = { scope.launch { drawerState.close() } },
            )
        },
    ) {
        Column(Modifier.fillMaxSize().kiraBackdrop()) {
            Box(Modifier.statusBarsPadding()) {
                if (isTopLevel) {
                    KiraTopBar(
                        navigationGlyph = KiraGlyph.Menu,
                        navigationLabel = stringResource(Res.string.nav_open_menu),
                        onNavigationClick = { scope.launch { drawerState.open() } },
                    )
                } else {
                    KiraTopBar(
                        navigationGlyph = KiraGlyph.Back,
                        navigationLabel = stringResource(Res.string.nav_back),
                        onNavigationClick = { navController.popBackStack() },
                    )
                }
            }
            Box(Modifier.weight(1f)) {
                KiraNavHost(navController, motion)
            }
            if (showBottomBar) {
                KiraBottomBar(
                    items = tabs,
                    selectedIndex = currentTab?.ordinal ?: -1,
                    onSelect = { shellState.select(TopLevelDestination.entries[it]) },
                    modifier = Modifier.testTag(KiraTestTags.BottomBar),
                )
            }
        }
    }
}

@Composable
private fun KiraNavHost(navController: NavHostController, motion: KiraMotion) {
    // Phase 2C: between tabs the screens cross-fade; deeper screens slide in a short way from the
    // right and slide back on return, so the change has a direction instead of a blink.
    val ease = KiraMotion.EditorialEasing
    fun AnimatedContentTransitionScope<NavBackStackEntry>.betweenTabs() =
        initialState.destination.isTab() && targetState.destination.isTab()
    NavHost(
        navController = navController,
        startDestination = HomeRoute,
        enterTransition = {
            when {
                !motion.enabled -> EnterTransition.None
                betweenTabs() -> fadeIn(tween(220, easing = ease))
                else -> slideInHorizontally(tween(320, easing = ease)) { it / 5 } + fadeIn(tween(240, easing = ease))
            }
        },
        exitTransition = {
            when {
                !motion.enabled -> ExitTransition.None
                betweenTabs() -> fadeOut(tween(140))
                else -> slideOutHorizontally(tween(320, easing = ease)) { -it / 10 } + fadeOut(tween(200))
            }
        },
        popEnterTransition = {
            when {
                !motion.enabled -> EnterTransition.None
                betweenTabs() -> fadeIn(tween(220, easing = ease))
                else -> slideInHorizontally(tween(320, easing = ease)) { -it / 10 } + fadeIn(tween(240, easing = ease))
            }
        },
        popExitTransition = {
            when {
                !motion.enabled -> ExitTransition.None
                betweenTabs() -> fadeOut(tween(140))
                else -> slideOutHorizontally(tween(320, easing = ease)) { it / 5 } + fadeOut(tween(200))
            }
        },
    ) {
        composable<HomeRoute> {
            HomeRoute(
                modifier = Modifier.testTag(KiraTestTags.Home),
                onOpenWorkspace = navController::navigateToWorkspace,
                onOpenTool = navController::navigateToTool,
                onOpenRecent = { target ->
                    when (target) {
                        is RecentTarget.Semester -> navController.navigateSingleTop(SemesterRoute(target.id.value))
                        is RecentTarget.Subject -> navController.navigateSingleTop(SubjectFormRoute(target.semesterId.value, target.id.value))
                        is RecentTarget.Project -> navController.navigateSingleTop(ProjectFormRoute(target.space.name, target.id.value))
                    }
                },
            )
        }
        composable<KeepRoute> { SectionScreen(SectionCatalog.keep, onOpenWorkspace = navController::navigateToWorkspace) }
        composable<CalendarRoute> { SectionScreen(SectionCatalog.calendar, onOpenWorkspace = navController::navigateToWorkspace) }
        composable<PlanRoute> { SectionScreen(SectionCatalog.plan, onOpenWorkspace = navController::navigateToWorkspace) }
        composable<NucleoRoute> { SectionScreen(SectionCatalog.nucleo, onOpenWorkspace = navController::navigateToWorkspace) }
        composable<WorkspaceRoute>(typeMap = WorkspaceRouteTypeMap) { entry ->
            when (val space = entry.toRoute<WorkspaceRoute>().space) {
                WorkspaceKind.Academic -> AcademicRoute(
                    onOpenSemester = { navController.navigateSingleTop(SemesterRoute(it.value)) },
                    onNewSemester = { navController.navigateSingleTop(SemesterFormRoute()) },
                )
                else -> ProjectListRoute(
                    space = space,
                    onOpenProject = { navController.navigateSingleTop(ProjectFormRoute(space.name, it.value)) },
                    onNewProject = { navController.navigateSingleTop(ProjectFormRoute(space.name)) },
                )
            }
        }
        composable<ProjectFormRoute> { entry ->
            val route = entry.toRoute<ProjectFormRoute>()
            ProjectFormEntry(
                space = WorkspaceKind.valueOf(route.space),
                id = route.id.takeIf { it.isNotEmpty() }?.let(::ProjectId),
                onDone = { navController.popBackStack() },
            )
        }
        composable<SemesterRoute> { entry ->
            val id = SemesterId(entry.toRoute<SemesterRoute>().id)
            SemesterDetailRoute(
                id = id,
                onEdit = { navController.navigateSingleTop(SemesterFormRoute(id.value)) },
                onNewSubject = { navController.navigateSingleTop(SubjectFormRoute(id.value)) },
                onOpenSubject = { navController.navigateSingleTop(SubjectFormRoute(id.value, it.value)) },
                onDeleted = { navController.popBackStack() },
            )
        }
        composable<SemesterFormRoute> { entry ->
            val id = entry.toRoute<SemesterFormRoute>().id.takeIf { it.isNotEmpty() }?.let(::SemesterId)
            SemesterFormEntry(id = id, onDone = { navController.popBackStack() })
        }
        composable<SubjectFormRoute> { entry ->
            val route = entry.toRoute<SubjectFormRoute>()
            SubjectFormEntry(
                id = route.id.takeIf { it.isNotEmpty() }?.let(::SubjectId),
                semesterId = SemesterId(route.semesterId),
                onDone = { navController.popBackStack() },
            )
        }
        composable<ToolRoute>(typeMap = ToolRouteTypeMap) { entry ->
            SectionScreen(SectionCatalog.tool(entry.toRoute<ToolRoute>().tool), onOpenWorkspace = navController::navigateToWorkspace)
        }
        composable<SettingsRoute> { SettingsRoute() }
    }
}

/** Stable tags so UI tests can tell the drawer, the tab bar and Inicio apart. */
object KiraTestTags {
    const val BottomBar = "kira_bottom_bar"
    const val Drawer = "kira_drawer"
    const val Home = "kira_home"
}

/** True for the five tab roots, whose changes cross-fade instead of sliding. */
private fun NavDestination.isTab(): Boolean = TopLevelDestination.entries.any { hasRoute(it.routeClass) }
