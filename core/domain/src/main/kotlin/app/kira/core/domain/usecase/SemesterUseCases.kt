package app.kira.core.domain.usecase

import app.kira.core.domain.common.DeleteResult
import app.kira.core.domain.common.IdGenerator
import app.kira.core.domain.common.SaveResult
import app.kira.core.domain.common.ValidationError
import app.kira.core.domain.model.Semester
import app.kira.core.domain.model.SemesterId
import app.kira.core.domain.repository.SemesterRepository
import kotlinx.coroutines.flow.Flow
import kotlin.time.Clock
import kotlinx.datetime.LocalDate

/** What the form sends. [id] null creates a new semester. */
data class SemesterDraft(
    val id: SemesterId? = null,
    val name: String,
    val startDate: LocalDate? = null,
    val endDate: LocalDate? = null,
)

class ObserveSemestersUseCase(private val repository: SemesterRepository) {
    operator fun invoke(includeArchived: Boolean = false): Flow<List<Semester>> =
        repository.observeSemesters(includeArchived)
}

class ObserveSemesterUseCase(private val repository: SemesterRepository) {
    operator fun invoke(id: SemesterId): Flow<Semester?> = repository.observeSemester(id)
}

class SaveSemesterUseCase(
    private val repository: SemesterRepository,
    private val clock: Clock,
    private val ids: IdGenerator,
) {
    suspend operator fun invoke(draft: SemesterDraft): SaveResult<Semester> {
        val name = draft.name.normalizedName()
        val errors = mutableSetOf<ValidationError>()
        errors.checkName(name)
        errors.checkRange(draft.startDate, draft.endDate)
        if (name.isNotEmpty() && repository.existsWithName(name, excluding = draft.id)) {
            errors += ValidationError.DuplicateName
        }
        if (errors.isNotEmpty()) return SaveResult.Invalid(errors)

        val now = clock.now()
        val existing = draft.id?.let { repository.get(it) ?: return SaveResult.NotFound }
        val semester = existing?.copy(
            name = name,
            startDate = draft.startDate,
            endDate = draft.endDate,
            updatedAt = now,
        ) ?: Semester(
            id = SemesterId(ids.newId()),
            name = name,
            startDate = draft.startDate,
            endDate = draft.endDate,
            archivedAt = null,
            createdAt = now,
            updatedAt = now,
        )
        repository.upsert(semester)
        return SaveResult.Saved(semester)
    }
}

class SetSemesterArchivedUseCase(
    private val repository: SemesterRepository,
    private val clock: Clock,
) {
    /** Returns false if the semester does not exist. */
    suspend operator fun invoke(id: SemesterId, archived: Boolean): Boolean {
        val semester = repository.get(id) ?: return false
        val now = clock.now()
        repository.upsert(semester.copy(archivedAt = if (archived) now else null, updatedAt = now))
        return true
    }
}

/**
 * Deletes a semester only when it has no subjects. The user has to delete or move them
 * first, so nothing related is ever removed silently (spec section 14).
 */
class DeleteSemesterUseCase(private val repository: SemesterRepository) {
    suspend operator fun invoke(id: SemesterId): DeleteResult {
        if (repository.get(id) == null) return DeleteResult.NotFound
        val children = repository.countSubjects(id)
        if (children > 0) return DeleteResult.BlockedByChildren(children)
        return if (repository.delete(id)) DeleteResult.Deleted else DeleteResult.NotFound
    }
}
