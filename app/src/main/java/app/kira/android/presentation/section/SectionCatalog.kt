package app.kira.android.presentation.section

import androidx.annotation.StringRes
import app.kira.android.R
import app.kira.android.navigation.ToolKind
import app.kira.android.navigation.WorkspaceKind
import app.kira.android.navigation.labelRes
import app.kira.core.designsystem.component.KiraOrnament

/**
 * Static description of a section that is not built yet: what it will hold and in which
 * phase of the master plan (section 18) it becomes functional. This is product copy, not
 * user data, so it is safe to show before persistence exists.
 */
data class SectionInfo(
    @StringRes val titleRes: Int,
    @StringRes val kickerRes: Int,
    @StringRes val descriptionRes: Int,
    @StringRes val emptyTitleRes: Int,
    val phase: Int,
    val ornament: KiraOrnament,
)

object SectionCatalog {
    val keep = SectionInfo(R.string.tab_keep, R.string.keep_kicker, R.string.keep_description, R.string.keep_empty_title, 3, KiraOrnament.Heart)
    val calendar = SectionInfo(R.string.tab_calendar, R.string.calendar_kicker, R.string.calendar_description, R.string.calendar_empty_title, 5, KiraOrnament.Star)
    val plan = SectionInfo(R.string.tab_plan, R.string.plan_kicker, R.string.plan_description, R.string.plan_empty_title, 6, KiraOrnament.Sparkle)
    val nucleo = SectionInfo(R.string.tab_nucleo, R.string.nucleo_kicker, R.string.nucleo_description, R.string.nucleo_empty_title, 4, KiraOrnament.Spiral)

    fun workspace(space: WorkspaceKind): SectionInfo = when (space) {
        WorkspaceKind.Academic -> SectionInfo(space.labelRes, R.string.academic_kicker, R.string.academic_description, R.string.academic_empty_title, 2, KiraOrnament.Star)
        WorkspaceKind.Personal -> SectionInfo(space.labelRes, R.string.personal_kicker, R.string.personal_description, R.string.personal_empty_title, 2, KiraOrnament.Heart)
        WorkspaceKind.Projects -> SectionInfo(space.labelRes, R.string.projects_kicker, R.string.projects_description, R.string.projects_empty_title, 2, KiraOrnament.Spiral)
        WorkspaceKind.Ideas -> SectionInfo(space.labelRes, R.string.ideas_kicker, R.string.ideas_description, R.string.ideas_empty_title, 2, KiraOrnament.Sparkle)
    }

    fun tool(tool: ToolKind): SectionInfo = when (tool) {
        ToolKind.Inbox -> SectionInfo(tool.labelRes, R.string.inbox_kicker, R.string.inbox_description, R.string.inbox_empty_title, 6, KiraOrnament.Sparkle)
        ToolKind.Alert -> SectionInfo(tool.labelRes, R.string.alert_kicker, R.string.alert_description, R.string.alert_empty_title, 7, KiraOrnament.Star)
        ToolKind.Focus -> SectionInfo(tool.labelRes, R.string.focus_kicker, R.string.focus_description, R.string.focus_empty_title, 8, KiraOrnament.Spiral)
        ToolKind.Progress -> SectionInfo(tool.labelRes, R.string.progress_kicker, R.string.progress_description, R.string.progress_empty_title, 8, KiraOrnament.Heart)
    }
}
