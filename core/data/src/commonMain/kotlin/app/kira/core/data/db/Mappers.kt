package app.kira.core.data.db

import app.kira.core.domain.model.ColorTag
import app.kira.core.domain.model.Project
import app.kira.core.domain.model.ProjectId
import app.kira.core.domain.model.ProjectStatus
import app.kira.core.domain.model.RecentItem
import app.kira.core.domain.model.RecentItemType
import app.kira.core.domain.model.Semester
import app.kira.core.domain.model.SemesterId
import app.kira.core.domain.model.Subject
import app.kira.core.domain.model.SubjectId
import app.kira.core.domain.model.Workspace
import app.kira.core.domain.model.WorkspaceId
import app.kira.core.domain.model.WorkspaceKind
import kotlin.time.Instant
import kotlinx.datetime.LocalDate

private fun Long?.toInstant(): Instant? = this?.let(Instant::fromEpochMilliseconds)
private fun Long?.toDate(): LocalDate? = this?.let { LocalDate.fromEpochDays(it) }

/** Unknown stored values (e.g. written by a newer version) fall back instead of crashing. */
private inline fun <reified E : Enum<E>> String.toEnum(fallback: E): E =
    enumValues<E>().firstOrNull { it.name == this } ?: fallback

internal fun WorkspaceEntity.toDomain(): Workspace? =
    WorkspaceKind.fromId(WorkspaceId(id))?.let { Workspace(WorkspaceId(id), it, position) }

internal fun SemesterEntity.toDomain() = Semester(
    id = SemesterId(id),
    name = name,
    startDate = startDate.toDate(),
    endDate = endDate.toDate(),
    archivedAt = archivedAt.toInstant(),
    createdAt = Instant.fromEpochMilliseconds(createdAt),
    updatedAt = Instant.fromEpochMilliseconds(updatedAt),
)

internal fun Semester.toEntity() = SemesterEntity(
    id = id.value,
    name = name,
    startDate = startDate?.toEpochDays(),
    endDate = endDate?.toEpochDays(),
    archivedAt = archivedAt?.toEpochMilliseconds(),
    createdAt = createdAt.toEpochMilliseconds(),
    updatedAt = updatedAt.toEpochMilliseconds(),
)

internal fun SubjectEntity.toDomain() = Subject(
    id = SubjectId(id),
    semesterId = SemesterId(semesterId),
    name = name,
    code = code,
    color = color.toEnum(ColorTag.Yellow),
    archivedAt = archivedAt.toInstant(),
    createdAt = Instant.fromEpochMilliseconds(createdAt),
    updatedAt = Instant.fromEpochMilliseconds(updatedAt),
)

internal fun Subject.toEntity() = SubjectEntity(
    id = id.value,
    semesterId = semesterId.value,
    name = name,
    code = code,
    color = color.name,
    archivedAt = archivedAt?.toEpochMilliseconds(),
    createdAt = createdAt.toEpochMilliseconds(),
    updatedAt = updatedAt.toEpochMilliseconds(),
)

internal fun ProjectEntity.toDomain() = Project(
    id = ProjectId(id),
    workspaceId = WorkspaceId(workspaceId),
    name = name,
    description = description,
    status = status.toEnum(ProjectStatus.Active),
    color = color.toEnum(ColorTag.Yellow),
    dueDate = dueDate.toDate(),
    archivedAt = archivedAt.toInstant(),
    createdAt = Instant.fromEpochMilliseconds(createdAt),
    updatedAt = Instant.fromEpochMilliseconds(updatedAt),
)

internal fun Project.toEntity() = ProjectEntity(
    id = id.value,
    workspaceId = workspaceId.value,
    name = name,
    description = description,
    status = status.name,
    color = color.name,
    dueDate = dueDate?.toEpochDays(),
    archivedAt = archivedAt?.toEpochMilliseconds(),
    createdAt = createdAt.toEpochMilliseconds(),
    updatedAt = updatedAt.toEpochMilliseconds(),
)

internal fun RecentRow.toDomain(): RecentItem? {
    val itemType = RecentItemType.entries.firstOrNull { it.name == type } ?: return null
    return RecentItem(
        type = itemType,
        id = id,
        title = title,
        updatedAt = Instant.fromEpochMilliseconds(updatedAt),
        wasEdited = updatedAt != createdAt,
    )
}
