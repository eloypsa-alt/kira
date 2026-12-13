package app.kira.android.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.kira.android.di.AppContainer
import app.kira.android.di.containerViewModelFactory
import app.kira.android.navigation.WorkspaceKind
import app.kira.core.domain.model.ProjectId
import app.kira.core.domain.model.RecentItem
import app.kira.core.domain.model.RecentItemType
import app.kira.core.domain.model.SemesterId
import app.kira.core.domain.model.SubjectId
import app.kira.core.domain.usecase.GetProjectUseCase
import app.kira.core.domain.usecase.GetSubjectUseCase
import app.kira.core.domain.usecase.ObserveRecentActivityUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import app.kira.core.domain.model.WorkspaceKind as DomainWorkspace

/** One line of Inicio's "Actividad reciente", with the local day it changed. */
data class RecentEntry(val item: RecentItem, val day: LocalDate)

data class RecentUiState(val loaded: Boolean = false, val entries: List<RecentEntry> = emptyList())

/** Where a recent item opens. Subjects and projects need their parent, looked up on tap. */
sealed interface RecentTarget {
    data class Semester(val id: SemesterId) : RecentTarget
    data class Subject(val semesterId: SemesterId, val id: SubjectId) : RecentTarget
    data class Project(val space: WorkspaceKind, val id: ProjectId) : RecentTarget
}

/** Inicio's recent activity (Phase 2B-2, stage 6): real items, each one a link. */
class RecentActivityViewModel(
    observeRecent: ObserveRecentActivityUseCase,
    private val getSubject: GetSubjectUseCase,
    private val getProject: GetProjectUseCase,
    private val timeZone: TimeZone,
) : ViewModel() {
    val uiState: StateFlow<RecentUiState> = observeRecent().map { items ->
        RecentUiState(
            loaded = true,
            entries = items.map { RecentEntry(it, it.updatedAt.toLocalDateTime(timeZone).date) },
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RecentUiState())

    private val pending = MutableStateFlow<RecentTarget?>(null)

    /** The screen navigates when this is set, then calls [onNavigated]. */
    val target: StateFlow<RecentTarget?> = pending.asStateFlow()

    private var opening: Job? = null

    /** One tap at a time: further taps are ignored until the first one has navigated. */
    fun onOpen(item: RecentItem) {
        if (opening?.isActive == true || pending.value != null) return
        opening = viewModelScope.launch {
            pending.value = when (item.type) {
                RecentItemType.Semester -> RecentTarget.Semester(SemesterId(item.id))
                RecentItemType.Subject -> getSubject(SubjectId(item.id))?.let { RecentTarget.Subject(it.semesterId, it.id) }
                RecentItemType.Project -> getProject(ProjectId(item.id))?.let { project ->
                    DomainWorkspace.fromId(project.workspaceId)?.toNavigation()?.let { RecentTarget.Project(it, project.id) }
                }
            }
        }
    }

    fun onNavigated() {
        pending.value = null
    }

    companion object {
        fun factory(container: AppContainer) = containerViewModelFactory(container) { c, _ ->
            RecentActivityViewModel(c.observeRecentActivity, c.getSubject, c.getProject, c.timeZone)
        }
    }
}

private fun DomainWorkspace.toNavigation(): WorkspaceKind = when (this) {
    DomainWorkspace.Academic -> WorkspaceKind.Academic
    DomainWorkspace.Personal -> WorkspaceKind.Personal
    DomainWorkspace.Projects -> WorkspaceKind.Projects
    DomainWorkspace.Ideas -> WorkspaceKind.Ideas
}
