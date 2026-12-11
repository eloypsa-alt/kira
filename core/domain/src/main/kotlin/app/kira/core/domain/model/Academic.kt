package app.kira.core.domain.model

import kotlin.time.Instant
import kotlinx.datetime.LocalDate

data class Semester(
    val id: SemesterId,
    val name: String,
    val startDate: LocalDate?,
    val endDate: LocalDate?,
    val archivedAt: Instant?,
    val createdAt: Instant,
    val updatedAt: Instant,
) {
    val isArchived: Boolean get() = archivedAt != null
}

data class Subject(
    val id: SubjectId,
    val semesterId: SemesterId,
    val name: String,
    val code: String?,
    val color: ColorTag,
    val archivedAt: Instant?,
    val createdAt: Instant,
    val updatedAt: Instant,
) {
    val isArchived: Boolean get() = archivedAt != null
}
