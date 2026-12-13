package app.kira.android.presentation.projects

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.kira.android.di.AppContainer
import app.kira.android.di.containerViewModelFactory
import app.kira.core.domain.common.SaveResult
import app.kira.core.domain.common.ValidationError
import app.kira.core.domain.model.ColorTag
import app.kira.core.domain.model.Project
import app.kira.core.domain.model.ProjectId
import app.kira.core.domain.model.ProjectStatus
import app.kira.core.domain.model.WorkspaceId
import app.kira.core.domain.usecase.DeleteProjectUseCase
import app.kira.core.domain.usecase.ObserveProjectsUseCase
import app.kira.core.domain.usecase.ProjectDraft
import app.kira.core.domain.usecase.SaveProjectUseCase
import app.kira.core.domain.usecase.SetProjectArchivedUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate

/** The list filter of a workspace: all projects in use, one status, or the archive. */
sealed interface ProjectFilter {
    data object All : ProjectFilter
    data class Status(val status: ProjectStatus) : ProjectFilter
    data object Archived : ProjectFilter

    companion object {
        val entries: List<ProjectFilter> =
            listOf(All) + ProjectStatus.entries.map(::Status) + Archived
    }
}

data class ProjectListUiState(
    val loaded: Boolean = false,
    val filter: ProjectFilter = ProjectFilter.All,
    val projects: List<Project> = emptyList(),
) {
    /** True when the workspace has nothing at all, archived or not. */
    val workspaceEmpty: Boolean get() = loaded && projects.isEmpty()

    val shown: List<Project>
        get() = when (val f = filter) {
            ProjectFilter.All -> projects.filterNot { it.isArchived }
            is ProjectFilter.Status -> projects.filter { !it.isArchived && it.status == f.status }
            ProjectFilter.Archived -> projects.filter { it.isArchived }
        }
}

/** Projects, Personal and Ideas share this list; each shows only its own projects (author's answer 2). */
class ProjectListViewModel(workspaceId: WorkspaceId, observeProjects: ObserveProjectsUseCase) : ViewModel() {
    private val filter = MutableStateFlow<ProjectFilter>(ProjectFilter.All)

    val uiState: StateFlow<ProjectListUiState> =
        combine(observeProjects(workspaceId, includeArchived = true), filter) { all, f ->
            ProjectListUiState(loaded = true, filter = f, projects = all)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProjectListUiState())

    fun onFilter(value: ProjectFilter) = filter.update { value }

    companion object {
        fun factory(container: AppContainer, workspaceId: WorkspaceId) = containerViewModelFactory(container) { c, _ ->
            ProjectListViewModel(workspaceId, c.observeProjects)
        }
    }
}

data class ProjectFormUiState(
    val isNew: Boolean = true,
    val loaded: Boolean = false,
    val name: String = "",
    val description: String = "",
    val status: ProjectStatus = ProjectStatus.Active,
    val color: ColorTag = ColorTag.Yellow,
    val due: LocalDate? = null,
    val archived: Boolean = false,
    val errors: Set<ValidationError> = emptySet(),
    val saving: Boolean = false,
    val confirmDelete: Boolean = false,
    val notFound: Boolean = false,
    /** True once saved, archived or deleted: the screen goes back. */
    val done: Boolean = false,
)

class ProjectFormViewModel(
    private val id: ProjectId?,
    private val workspaceId: WorkspaceId,
    observeProjects: ObserveProjectsUseCase,
    private val save: SaveProjectUseCase,
    private val setArchived: SetProjectArchivedUseCase,
    private val delete: DeleteProjectUseCase,
) : ViewModel() {
    private val state = MutableStateFlow(ProjectFormUiState(isNew = id == null, loaded = id == null))
    val uiState: StateFlow<ProjectFormUiState> = state.asStateFlow()

    init {
        if (id != null) {
            viewModelScope.launch {
                val project = observeProjects(workspaceId, includeArchived = true).first().firstOrNull { it.id == id }
                state.update {
                    if (project == null) it.copy(loaded = true, notFound = true)
                    else it.copy(
                        loaded = true,
                        name = project.name,
                        description = project.description,
                        status = project.status,
                        color = project.color,
                        due = project.dueDate,
                        archived = project.isArchived,
                    )
                }
            }
        }
    }

    fun onName(value: String) = state.update {
        it.copy(name = value, errors = it.errors - ValidationError.NameRequired - ValidationError.NameTooLong - ValidationError.DuplicateName)
    }
    fun onDescription(value: String) = state.update { it.copy(description = value, errors = it.errors - ValidationError.DescriptionTooLong) }
    fun onStatus(value: ProjectStatus) = state.update { it.copy(status = value) }
    fun onColor(value: ColorTag) = state.update { it.copy(color = value) }
    fun onDue(value: LocalDate?) = state.update { it.copy(due = value) }

    fun onSave() {
        val s = state.value
        if (s.saving) return
        state.update { it.copy(saving = true) }
        viewModelScope.launch {
            val result = save(
                ProjectDraft(
                    id = id,
                    workspaceId = workspaceId,
                    name = s.name,
                    description = s.description,
                    status = s.status,
                    color = s.color,
                    dueDate = s.due,
                ),
            )
            state.update {
                when (result) {
                    is SaveResult.Saved -> it.copy(saving = false, done = true)
                    is SaveResult.Invalid -> it.copy(saving = false, errors = result.errors)
                    SaveResult.NotFound -> it.copy(saving = false, notFound = true)
                }
            }
        }
    }

    private var busy = false

    /** Runs one change at a time: a second tap while the first is running is ignored. */
    private fun once(block: suspend () -> Unit) {
        if (busy || state.value.done) return
        busy = true
        viewModelScope.launch {
            try { block() } finally { busy = false }
        }
    }

    fun onArchive(archived: Boolean) {
        val target = id ?: return
        once {
            setArchived(target, archived)
            state.update { it.copy(done = true) }
        }
    }

    fun onDeleteRequested() = state.update { it.copy(confirmDelete = true) }
    fun onDeleteDismissed() = state.update { it.copy(confirmDelete = false) }

    fun onDeleteConfirmed() {
        val target = id ?: return
        once {
            delete(target)
            state.update { it.copy(confirmDelete = false, done = true) }
        }
    }

    companion object {
        fun factory(container: AppContainer, id: ProjectId?, workspaceId: WorkspaceId) =
            containerViewModelFactory(container) { c, _ ->
                ProjectFormViewModel(id, workspaceId, c.observeProjects, c.saveProject, c.setProjectArchived, c.deleteProject)
            }
    }
}
