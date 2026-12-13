package app.kira.core.domain.usecase

import app.kira.core.domain.common.DeleteResult
import app.kira.core.domain.common.IdGenerator
import app.kira.core.domain.common.Limits
import app.kira.core.domain.common.SaveResult
import app.kira.core.domain.common.ValidationError
import app.kira.core.domain.model.ColorTag
import app.kira.core.domain.model.SemesterId
import app.kira.core.domain.model.Subject
import app.kira.core.domain.model.SubjectId
import app.kira.core.domain.repository.SemesterRepository
import app.kira.core.domain.repository.SubjectRepository
import kotlinx.coroutines.flow.Flow
import kotlin.time.Clock

data class SubjectDraft(
    val id: SubjectId? = null,
    val semesterId: SemesterId,
    val name: String,
    val code: String? = null,
    val color: ColorTag = ColorTag.Yellow,
)

class ObserveSubjectsUseCase(private val repository: SubjectRepository) {
    operator fun invoke(semesterId: SemesterId, includeArchived: Boolean = false): Flow<List<Subject>> =
        repository.observeSubjects(semesterId, includeArchived)
}

class SaveSubjectUseCase(
    private val subjects: SubjectRepository,
    private val semesters: SemesterRepository,
    private val clock: Clock,
    private val ids: IdGenerator,
) {
    suspend operator fun invoke(draft: SubjectDraft): SaveResult<Subject> {
        val name = draft.name.normalizedName()
        val code = draft.code.normalizedOptional()
        val errors = mutableSetOf<ValidationError>()
        errors.checkName(name)
        if (code != null && code.length > Limits.CODE_MAX) errors += ValidationError.CodeTooLong
        if (semesters.get(draft.semesterId) == null) errors += ValidationError.ParentNotFound
        if (name.isNotEmpty() && subjects.existsWithName(draft.semesterId, name, excluding = draft.id)) {
            errors += ValidationError.DuplicateName
        }
        if (errors.isNotEmpty()) return SaveResult.Invalid(errors)

        val now = clock.now()
        val existing = draft.id?.let { subjects.get(it) ?: return SaveResult.NotFound }
        val subject = existing?.copy(
            semesterId = draft.semesterId,
            name = name,
            code = code,
            color = draft.color,
            updatedAt = now,
        ) ?: Subject(
            id = SubjectId(ids.newId()),
            semesterId = draft.semesterId,
            name = name,
            code = code,
            color = draft.color,
            archivedAt = null,
            createdAt = now,
            updatedAt = now,
        )
        subjects.upsert(subject)
        return SaveResult.Saved(subject)
    }
}

/** One subject by id, or null (Inicio needs its semester to open it). */
class GetSubjectUseCase(private val repository: SubjectRepository) {
    suspend operator fun invoke(id: SubjectId): Subject? = repository.get(id)
}

class SetSubjectArchivedUseCase(
    private val repository: SubjectRepository,
    private val clock: Clock,
) {
    suspend operator fun invoke(id: SubjectId, archived: Boolean): Boolean {
        val subject = repository.get(id) ?: return false
        val now = clock.now()
        repository.upsert(subject.copy(archivedAt = if (archived) now else null, updatedAt = now))
        return true
    }
}

/** In Phase 2 a subject has no children; notes, tasks and events will block it from Phase 3 on. */
class DeleteSubjectUseCase(private val repository: SubjectRepository) {
    suspend operator fun invoke(id: SubjectId): DeleteResult =
        if (repository.delete(id)) DeleteResult.Deleted else DeleteResult.NotFound
}
