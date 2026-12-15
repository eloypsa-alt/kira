package app.kira.android.navigation

import app.kira.core.designsystem.component.KiraCardTone
import app.kira.core.designsystem.illustration.KiraSculptureTone
import org.jetbrains.compose.resources.StringResource
import app.kira.shared.resources.*
import app.kira.core.designsystem.illustration.KiraGlyph
import kotlin.reflect.KClass

/** The five tabs of the primary bar, in the order fixed by the master spec (section 4). */
enum class TopLevelDestination(
    val route: Any,
    val routeClass: KClass<*>,
    val labelRes: StringResource,
    val glyph: KiraGlyph,
) {
    Home(HomeRoute, HomeRoute::class, Res.string.tab_home, KiraGlyph.Home),
    Keep(KeepRoute, KeepRoute::class, Res.string.tab_keep, KiraGlyph.Keep),
    Calendar(CalendarRoute, CalendarRoute::class, Res.string.tab_calendar, KiraGlyph.Calendar),
    Plan(PlanRoute, PlanRoute::class, Res.string.tab_plan, KiraGlyph.Plan),
    Nucleo(NucleoRoute, NucleoRoute::class, Res.string.tab_nucleo, KiraGlyph.Nucleo),
}

val WorkspaceKind.labelRes: StringResource
    get() = when (this) {
        WorkspaceKind.Academic -> Res.string.space_academic
        WorkspaceKind.Personal -> Res.string.space_personal
        WorkspaceKind.Projects -> Res.string.space_projects
        WorkspaceKind.Ideas -> Res.string.space_ideas
    }

val WorkspaceKind.glyph: KiraGlyph
    get() = when (this) {
        WorkspaceKind.Academic -> KiraGlyph.Academic
        WorkspaceKind.Personal -> KiraGlyph.Personal
        WorkspaceKind.Projects -> KiraGlyph.Projects
        WorkspaceKind.Ideas -> KiraGlyph.Ideas
    }

val ToolKind.labelRes: StringResource
    get() = when (this) {
        ToolKind.Inbox -> Res.string.tool_inbox
        ToolKind.Alert -> Res.string.tool_alert
        ToolKind.Focus -> Res.string.tool_focus
        ToolKind.Progress -> Res.string.tool_progress
    }

val ToolKind.glyph: KiraGlyph
    get() = when (this) {
        ToolKind.Inbox -> KiraGlyph.Inbox
        ToolKind.Alert -> KiraGlyph.Alert
        ToolKind.Focus -> KiraGlyph.Focus
        ToolKind.Progress -> KiraGlyph.Progress
    }

/** Colour of each workspace, shared by its Inicio card and its screen header (decision V3). */
val WorkspaceKind.cardTone: KiraCardTone
    get() = when (this) {
        WorkspaceKind.Academic -> KiraCardTone.Crema
        WorkspaceKind.Personal -> KiraCardTone.Mora
        WorkspaceKind.Projects -> KiraCardTone.Oliva
        WorkspaceKind.Ideas -> KiraCardTone.Cereza
    }

val WorkspaceKind.sculptureTone: KiraSculptureTone
    get() = when (this) {
        WorkspaceKind.Academic -> KiraSculptureTone.Crema
        WorkspaceKind.Personal -> KiraSculptureTone.Mora
        WorkspaceKind.Projects -> KiraSculptureTone.Oliva
        WorkspaceKind.Ideas -> KiraSculptureTone.Cereza
    }

/** Ceramic tone of each tool in Inicio's sphere selector (decision V6). */
val ToolKind.sculptureTone: KiraSculptureTone
    get() = when (this) {
        ToolKind.Inbox -> KiraSculptureTone.Oliva
        ToolKind.Alert -> KiraSculptureTone.Cereza
        ToolKind.Focus -> KiraSculptureTone.Mora
        ToolKind.Progress -> KiraSculptureTone.Crema
    }
