package app.kira.core.domain.usecase

import app.kira.core.domain.common.DeleteResult
import app.kira.core.domain.common.IdGenerator
import app.kira.core.domain.common.Limits
import app.kira.core.domain.common.SaveResult
import app.kira.core.domain.common.ValidationError
import app.kira.core.domain.model.ColorTag
import app.kira.core.domain.model.Project
import app.kira.core.domain.model.ProjectId
import app.kira.core.domain.model.ProjectStatus
import app.kira.core.domain.model.WorkspaceId
import app.kira.core.domain.repository.ProjectRepository
import app.kira.core.domain.repository.WorkspaceRepository
import kotlinx.coroutines.flow.Flow
import kotlin.time.Clock
import kotlinx.datetime.LocalDate

data class ProjectDraft(
    val id: ProjectId? = null,
    val workspaceId: WorkspaceId,
    val name: String,
    val description: String = "",
    val status: ProjectStatus = ProjectStatus.Active,
    val color: ColorTag = ColorTag.Yellow,
    val dueDate: LocalDate? = null,
)

class ObserveProjectsUseCase(private val repository: ProjectRepository) {
    operator fun invoke(workspaceId: WorkspaceId? = null, includeArchived: Boolean = false): Flow<List<Project>> =
        repository.observeProjects(workspaceId, includeArchived)
}

class SaveProjectUseCase(
    private val projects: ProjectRepository,
    private val workspaces: WorkspaceRepository,
    private val clock: Clock,
    private val ids: IdGenerator,
) {
    suspend operator fun invoke(draft: ProjectDraft): SaveResult<Project> {
        val name = draft.name.normalizedName()
        val description = draft.description.trim()
        val errors = mutableSetOf<ValidationError>()
        errors.checkName(name)
        if (description.length > Limits.DESCRIPTION_MAX) errors += ValidationError.DescriptionTooLong
        if (!workspaces.exists(draft.workspaceId)) errors += ValidationError.ParentNotFound
        if (name.isNotEmpty() && projects.existsWithName(draft.workspaceId, name, excluding = draft.id)) {
            errors += ValidationError.DuplicateName
        }
        if (errors.isNotEmpty()) return SaveResult.Invalid(errors)

        val now = clock.now()
        val existing = draft.id?.let { projects.get(it) ?: return SaveResult.NotFound }
        val project = existing?.copy(
            workspaceId = draft.workspaceId,
            name = name,
            description = description,
            status = draft.status,
            color = draft.color,
            dueDate = draft.dueDate,
            updatedAt = now,
        ) ?: Project(
            id = ProjectId(ids.newId()),
            workspaceId = draft.workspaceId,
            name = name,
            description = description,
            status = draft.status,
            color = draft.color,
            dueDate = draft.dueDate,
            archivedAt = null,
            createdAt = now,
            updatedAt = now,
        )
        projects.upsert(project)
        return SaveResult.Saved(project)
    }
}

/** One project by id, or null (Inicio needs its workspace to open it). */
class GetProjectUseCase(private val repository: ProjectRepository) {
    suspend operator fun invoke(id: ProjectId): Project? = repository.get(id)
}

class SetProjectArchivedUseCase(
    private val repository: ProjectRepository,
    private val clock: Clock,
) {
    suspend operator fun invoke(id: ProjectId, archived: Boolean): Boolean {
        val project = repository.get(id) ?: return false
        val now = clock.now()
        repository.upsert(project.copy(archivedAt = if (archived) now else null, updatedAt = now))
        return true
    }
}

class DeleteProjectUseCase(private val repository: ProjectRepository) {
    suspend operator fun invoke(id: ProjectId): DeleteResult =
        if (repository.delete(id)) DeleteResult.Deleted else DeleteResult.NotFound
}
