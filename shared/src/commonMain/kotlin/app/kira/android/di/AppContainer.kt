package app.kira.android.di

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
 * Application-wide dependency container (ADR-011). It exposes use cases only: screens and
 * ViewModels never see repositories, Room or DataStore. Each property maps 1:1 to what a
 * Hilt module would @Provides, which keeps a future migration mechanical.
 */
interface AppContainer {
    val clock: Clock

    /** The device time zone, for anything shown as local date or time. */
    val timeZone: TimeZone

    val observeWorkspaces: ObserveWorkspacesUseCase

    val observeSemesters: ObserveSemestersUseCase
    val observeSemester: ObserveSemesterUseCase
    val saveSemester: SaveSemesterUseCase
    val setSemesterArchived: SetSemesterArchivedUseCase
    val deleteSemester: DeleteSemesterUseCase

    val observeSubjects: ObserveSubjectsUseCase
    val getSubject: GetSubjectUseCase
    val saveSubject: SaveSubjectUseCase
    val setSubjectArchived: SetSubjectArchivedUseCase
    val deleteSubject: DeleteSubjectUseCase

    val observeProjects: ObserveProjectsUseCase
    val getProject: GetProjectUseCase
    val saveProject: SaveProjectUseCase
    val setProjectArchived: SetProjectArchivedUseCase
    val deleteProject: DeleteProjectUseCase

    val observeRecentActivity: ObserveRecentActivityUseCase
    val observePreferences: ObservePreferencesUseCase
    val setAnimationMode: SetAnimationModeUseCase
}
