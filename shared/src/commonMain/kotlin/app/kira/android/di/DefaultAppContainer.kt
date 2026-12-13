package app.kira.android.di

import app.kira.core.data.KiraDataLayer
import app.kira.core.domain.common.IdGenerator
import app.kira.core.domain.usecase.DeleteProjectUseCase
import app.kira.core.domain.usecase.DeleteSemesterUseCase
import app.kira.core.domain.usecase.DeleteSubjectUseCase
import app.kira.core.domain.usecase.GetProjectUseCase
import app.kira.core.domain.usecase.GetSubjectUseCase
import app.kira.core.domain.usecase.ObservePreferencesUseCase
import app.kira.core.domain.usecase.ObserveProjectsUseCase
import app.kira.core.domain.usecase.ObserveRecentActivityUseCase
import app.kira.core.domain.usecase.ObserveSemesterUseCase
import app.kira.core.domain.usecase.ObserveSemestersUseCase
import app.kira.core.domain.usecase.ObserveSubjectsUseCase
import app.kira.core.domain.usecase.ObserveWorkspacesUseCase
import app.kira.core.domain.usecase.SaveProjectUseCase
import app.kira.core.domain.usecase.SaveSemesterUseCase
import app.kira.core.domain.usecase.SaveSubjectUseCase
import app.kira.core.domain.usecase.SetAnimationModeUseCase
import app.kira.core.domain.usecase.SetProjectArchivedUseCase
import app.kira.core.domain.usecase.SetSemesterArchivedUseCase
import app.kira.core.domain.usecase.SetSubjectArchivedUseCase
import kotlinx.datetime.TimeZone
import kotlin.time.Clock

/**
 * Production container. Everything is created lazily, in dependency order:
 * storage (inside [data]) → repositories → use cases. Tests pass an in-memory
 * [KiraDataLayer], a fixed [Clock], a fixed [TimeZone] and predictable [IdGenerator].
 */
class DefaultAppContainer(
    private val data: KiraDataLayer,
    override val clock: Clock = Clock.System,
    override val timeZone: TimeZone = TimeZone.currentSystemDefault(),
    private val ids: IdGenerator = IdGenerator.Uuid,
) : AppContainer {

    override val observeWorkspaces by lazy { ObserveWorkspacesUseCase(data.workspaces) }

    override val observeSemesters by lazy { ObserveSemestersUseCase(data.semesters) }
    override val observeSemester by lazy { ObserveSemesterUseCase(data.semesters) }
    override val saveSemester by lazy { SaveSemesterUseCase(data.semesters, clock, ids) }
    override val setSemesterArchived by lazy { SetSemesterArchivedUseCase(data.semesters, clock) }
    override val deleteSemester by lazy { DeleteSemesterUseCase(data.semesters) }

    override val observeSubjects by lazy { ObserveSubjectsUseCase(data.subjects) }
    override val getSubject by lazy { GetSubjectUseCase(data.subjects) }
    override val saveSubject by lazy { SaveSubjectUseCase(data.subjects, data.semesters, clock, ids) }
    override val setSubjectArchived by lazy { SetSubjectArchivedUseCase(data.subjects, clock) }
    override val deleteSubject by lazy { DeleteSubjectUseCase(data.subjects) }

    override val observeProjects by lazy { ObserveProjectsUseCase(data.projects) }
    override val getProject by lazy { GetProjectUseCase(data.projects) }
    override val saveProject by lazy { SaveProjectUseCase(data.projects, data.workspaces, clock, ids) }
    override val setProjectArchived by lazy { SetProjectArchivedUseCase(data.projects, clock) }
    override val deleteProject by lazy { DeleteProjectUseCase(data.projects) }

    override val observeRecentActivity by lazy { ObserveRecentActivityUseCase(data.recentActivity) }
    override val observePreferences by lazy { ObservePreferencesUseCase(data.preferences) }
    override val setAnimationMode by lazy { SetAnimationModeUseCase(data.preferences) }
}
