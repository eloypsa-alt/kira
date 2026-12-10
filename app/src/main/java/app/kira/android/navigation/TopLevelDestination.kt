package app.kira.android.navigation

import androidx.annotation.StringRes
import app.kira.android.R
import app.kira.core.designsystem.illustration.KiraGlyph
import kotlin.reflect.KClass

/** The five tabs of the primary bar, in the order fixed by the master spec (section 4). */
enum class TopLevelDestination(
    val route: Any,
    val routeClass: KClass<*>,
    @StringRes val labelRes: Int,
    val glyph: KiraGlyph,
) {
    Home(HomeRoute, HomeRoute::class, R.string.tab_home, KiraGlyph.Home),
    Keep(KeepRoute, KeepRoute::class, R.string.tab_keep, KiraGlyph.Keep),
    Calendar(CalendarRoute, CalendarRoute::class, R.string.tab_calendar, KiraGlyph.Calendar),
    Plan(PlanRoute, PlanRoute::class, R.string.tab_plan, KiraGlyph.Plan),
    Nucleo(NucleoRoute, NucleoRoute::class, R.string.tab_nucleo, KiraGlyph.Nucleo),
}

val WorkspaceKind.labelRes: Int
    @StringRes get() = when (this) {
        WorkspaceKind.Academic -> R.string.space_academic
        WorkspaceKind.Personal -> R.string.space_personal
        WorkspaceKind.Projects -> R.string.space_projects
        WorkspaceKind.Ideas -> R.string.space_ideas
    }

val WorkspaceKind.glyph: KiraGlyph
    get() = when (this) {
        WorkspaceKind.Academic -> KiraGlyph.Academic
        WorkspaceKind.Personal -> KiraGlyph.Personal
        WorkspaceKind.Projects -> KiraGlyph.Projects
        WorkspaceKind.Ideas -> KiraGlyph.Ideas
    }

val ToolKind.labelRes: Int
    @StringRes get() = when (this) {
        ToolKind.Inbox -> R.string.tool_inbox
        ToolKind.Alert -> R.string.tool_alert
        ToolKind.Focus -> R.string.tool_focus
        ToolKind.Progress -> R.string.tool_progress
    }

val ToolKind.glyph: KiraGlyph
    get() = when (this) {
        ToolKind.Inbox -> KiraGlyph.Inbox
        ToolKind.Alert -> KiraGlyph.Alert
        ToolKind.Focus -> KiraGlyph.Focus
        ToolKind.Progress -> KiraGlyph.Progress
    }
