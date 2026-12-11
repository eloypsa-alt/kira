package app.kira.core.domain.model

import kotlin.time.Instant
import kotlinx.datetime.LocalDate

enum class ProjectStatus { Active, Paused, Done }

data class Project(
    val id: ProjectId,
    val workspaceId: WorkspaceId,
    val name: String,
    val description: String,
    val status: ProjectStatus,
    val color: ColorTag,
    val dueDate: LocalDate?,
    val archivedAt: Instant?,
    val createdAt: Instant,
    val updatedAt: Instant,
) {
    val isArchived: Boolean get() = archivedAt != null
}
