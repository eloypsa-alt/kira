package app.kira.android.presentation.section

import org.jetbrains.compose.resources.StringResource
import app.kira.shared.resources.*
import app.kira.android.navigation.ToolKind
import app.kira.android.navigation.WorkspaceKind
import app.kira.android.navigation.glyph
import app.kira.android.navigation.labelRes
import app.kira.core.designsystem.illustration.KiraGlyph
import app.kira.core.designsystem.component.KiraOrnament

/**
 * Static description of a section that is not built yet: what it will hold and in which
 * phase of the master plan (section 18) it becomes functional. This is product copy, not
 * user data, so it is safe to show before persistence exists.
 */
data class SectionInfo(
    val titleRes: StringResource,
    val kickerRes: StringResource,
    val descriptionRes: StringResource,
    val emptyTitleRes: StringResource,
    val phase: Int,
    val ornament: KiraOrnament,
    /** The section's own glyph, drawn large and trembling at the top of its screen (Phase 2C). */
    val glyph: KiraGlyph,
)

object SectionCatalog {
    val keep = SectionInfo(Res.string.tab_keep, Res.string.keep_kicker, Res.string.keep_description, Res.string.keep_empty_title, 3, KiraOrnament.Heart, KiraGlyph.Keep)
    val calendar = SectionInfo(Res.string.tab_calendar, Res.string.calendar_kicker, Res.string.calendar_description, Res.string.calendar_empty_title, 5, KiraOrnament.Star, KiraGlyph.Calendar)
    val plan = SectionInfo(Res.string.tab_plan, Res.string.plan_kicker, Res.string.plan_description, Res.string.plan_empty_title, 6, KiraOrnament.Sparkle, KiraGlyph.Plan)
    val nucleo = SectionInfo(Res.string.tab_nucleo, Res.string.nucleo_kicker, Res.string.nucleo_description, Res.string.nucleo_empty_title, 4, KiraOrnament.Spiral, KiraGlyph.Nucleo)

    fun workspace(space: WorkspaceKind): SectionInfo = when (space) {
        WorkspaceKind.Academic -> SectionInfo(space.labelRes, Res.string.academic_kicker, Res.string.academic_description, Res.string.academic_empty_title, 2, KiraOrnament.Star, space.glyph)
        WorkspaceKind.Personal -> SectionInfo(space.labelRes, Res.string.personal_kicker, Res.string.personal_description, Res.string.personal_empty_title, 2, KiraOrnament.Heart, space.glyph)
        WorkspaceKind.Projects -> SectionInfo(space.labelRes, Res.string.projects_kicker, Res.string.projects_description, Res.string.projects_empty_title, 2, KiraOrnament.Spiral, space.glyph)
        WorkspaceKind.Ideas -> SectionInfo(space.labelRes, Res.string.ideas_kicker, Res.string.ideas_description, Res.string.ideas_empty_title, 2, KiraOrnament.Sparkle, space.glyph)
    }

    fun tool(tool: ToolKind): SectionInfo = when (tool) {
        ToolKind.Inbox -> SectionInfo(tool.labelRes, Res.string.inbox_kicker, Res.string.inbox_description, Res.string.inbox_empty_title, 6, KiraOrnament.Sparkle, tool.glyph)
        ToolKind.Alert -> SectionInfo(tool.labelRes, Res.string.alert_kicker, Res.string.alert_description, Res.string.alert_empty_title, 7, KiraOrnament.Star, tool.glyph)
        ToolKind.Focus -> SectionInfo(tool.labelRes, Res.string.focus_kicker, Res.string.focus_description, Res.string.focus_empty_title, 8, KiraOrnament.Spiral, tool.glyph)
        ToolKind.Progress -> SectionInfo(tool.labelRes, Res.string.progress_kicker, Res.string.progress_description, Res.string.progress_empty_title, 8, KiraOrnament.Heart, tool.glyph)
    }
}
