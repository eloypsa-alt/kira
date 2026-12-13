package app.kira.android.presentation.academic

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.kira.android.di.AppContainer
import app.kira.android.di.containerViewModelFactory
import app.kira.core.domain.common.DeleteResult
import app.kira.core.domain.common.SaveResult
import app.kira.core.domain.common.ValidationError
import app.kira.core.domain.model.ColorTag
import app.kira.core.domain.model.Semester
import app.kira.core.domain.model.SemesterId
import app.kira.core.domain.model.Subject
import app.kira.core.domain.model.SubjectId
import app.kira.core.domain.usecase.DeleteSemesterUseCase
import app.kira.core.domain.usecase.DeleteSubjectUseCase
import app.kira.core.domain.usecase.ObserveSemesterUseCase
import app.kira.core.domain.usecase.ObserveSemestersUseCase
import app.kira.core.domain.usecase.ObserveSubjectsUseCase
import app.kira.core.domain.usecase.SaveSemesterUseCase
import app.kira.core.domain.usecase.SaveSubjectUseCase
import app.kira.core.domain.usecase.SemesterDraft
import app.kira.core.domain.usecase.SetSemesterArchivedUseCase
import app.kira.core.domain.usecase.SetSubjectArchivedUseCase
import app.kira.core.domain.usecase.SubjectDraft
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate

/** Which half of a list is shown: the items in use or the archive. */
enum class ListFilter { Current, Archived }

// ---------------------------------------------------------------- Academic (list of semesters)

data class AcademicUiState(
    val loaded: Boolean = false,
    val filter: ListFilter = ListFilter.Current,
    val current: List<Semester> = emptyList(),
    val archived: List<Semester> = emptyList(),
) {
    val shown: List<Semester> get() = if (filter == ListFilter.Current) current else archived
}

class AcademicViewModel(observeSemesters: ObserveSemestersUseCase) : ViewModel() {
    private val filter = MutableStateFlow(ListFilter.Current)

    val uiState: StateFlow<AcademicUiState> = combine(observeSemesters(includeArchived = true), filter) { all, f ->
        AcademicUiState(
            loaded = true,
            filter = f,
            current = all.filterNot { it.isArchived },
            archived = all.filter { it.isArchived },
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AcademicUiState())

    fun onFilter(value: ListFilter) = filter.update { value }

    companion object {
        fun factory(container: AppContainer) = containerViewModelFactory(container) { c, _ ->
            AcademicViewModel(c.observeSemesters)
        }
    }
}

// ---------------------------------------------------------------- Semester detail

/** A question the detail screen is asking with a dialog. */
sealed interface SemesterDialog {
    data object ConfirmDelete : SemesterDialog
    data class Blocked(val subjects: Int) : SemesterDialog
}

data class SemesterDetailUiState(
    val loaded: Boolean = false,
    val semester: Semester? = null,
    val filter: ListFilter = ListFilter.Current,
    val current: List<Subject> = emptyList(),
    val archived: List<Subject> = emptyList(),
    val dialog: SemesterDialog? = null,
    /** True once the semester was deleted: the screen goes back. */
    val deleted: Boolean = false,
) {
    val shown: List<Subject> get() = if (filter == ListFilter.Current) current else archived
}

class SemesterDetailViewModel(
    private val id: SemesterId,
    observeSemester: ObserveSemesterUseCase,
    observeSubjects: ObserveSubjectsUseCase,
    private val setArchived: SetSemesterArchivedUseCase,
    private val delete: DeleteSemesterUseCase,
) : ViewModel() {
    private val local = MutableStateFlow(SemesterDetailUiState())

    val uiState: StateFlow<SemesterDetailUiState> = combine(
        observeSemester(id),
        observeSubjects(id, includeArchived = true),
        local,
    ) { semester, subjects, l ->
        l.copy(
            loaded = true,
            semester = semester,
            current = subjects.filterNot { it.isArchived },
            archived = subjects.filter { it.isArchived },
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SemesterDetailUiState())

    fun onFilter(value: ListFilter) = local.update { it.copy(filter = value) }

    private var busy = false

    /** Runs one change at a time: a second tap while the first is running is ignored. */
    private fun once(block: suspend () -> Unit) {
        if (busy) return
        busy = true
        viewModelScope.launch {
            try { block() } finally { busy = false }
        }
    }

    fun onArchive(archived: Boolean) {
        local.update { it.copy(dialog = null) }
        once { setArchived(id, archived) }
    }

    /** Asks first; a semester that still has subjects explains why it cannot be deleted. */
    fun onDeleteRequested() {
        val count = uiState.value.current.size + uiState.value.archived.size
        local.update { it.copy(dialog = if (count > 0) SemesterDialog.Blocked(count) else SemesterDialog.ConfirmDelete) }
    }

    fun onDialogDismissed() = local.update { it.copy(dialog = null) }

    fun onDeleteConfirmed() {
        once {
            when (val result = delete(id)) {
                DeleteResult.Deleted, DeleteResult.NotFound -> local.update { it.copy(dialog = null, deleted = true) }
                is DeleteResult.BlockedByChildren -> local.update { it.copy(dialog = SemesterDialog.Blocked(result.childCount)) }
            }
        }
    }

    companion object {
        fun factory(container: AppContainer, id: SemesterId) = containerViewModelFactory(container) { c, _ ->
            SemesterDetailViewModel(id, c.observeSemester, c.observeSubjects, c.setSemesterArchived, c.deleteSemester)
        }
    }
}

// ---------------------------------------------------------------- Semester form

data class SemesterFormUiState(
    val isNew: Boolean = true,
    val loaded: Boolean = false,
    val name: String = "",
    val start: LocalDate? = null,
    val end: LocalDate? = null,
    val errors: Set<ValidationError> = emptySet(),
    val saving: Boolean = false,
    val notFound: Boolean = false,
    /** True once saved: the screen goes back. */
    val done: Boolean = false,
)

class SemesterFormViewModel(
    private val id: SemesterId?,
    private val observeSemester: ObserveSemesterUseCase,
    private val save: SaveSemesterUseCase,
) : ViewModel() {
    private val state = MutableStateFlow(SemesterFormUiState(isNew = id == null, loaded = id == null))
    val uiState: StateFlow<SemesterFormUiState> = state.asStateFlow()

    init {
        if (id != null) {
            viewModelScope.launch {
                val semester = observeSemester(id).first()
                state.update {
                    if (semester == null) it.copy(loaded = true, notFound = true)
                    else it.copy(loaded = true, name = semester.name, start = semester.startDate, end = semester.endDate)
                }
            }
        }
    }

    fun onName(value: String) = state.update { it.copy(name = value, errors = it.errors - NAME_ERRORS) }
    fun onStart(value: LocalDate?) = state.update { it.copy(start = value, errors = it.errors - ValidationError.EndBeforeStart) }
    fun onEnd(value: LocalDate?) = state.update { it.copy(end = value, errors = it.errors - ValidationError.EndBeforeStart) }

    fun onSave() {
        val s = state.value
        if (s.saving) return
        state.update { it.copy(saving = true) }
        viewModelScope.launch {
            val result = save(SemesterDraft(id = id, name = s.name, startDate = s.start, endDate = s.end))
            state.update {
                when (result) {
                    is SaveResult.Saved -> it.copy(saving = false, done = true)
                    is SaveResult.Invalid -> it.copy(saving = false, errors = result.errors)
                    SaveResult.NotFound -> it.copy(saving = false, notFound = true)
                }
            }
        }
    }

    companion object {
        fun factory(container: AppContainer, id: SemesterId?) = containerViewModelFactory(container) { c, _ ->
            SemesterFormViewModel(id, c.observeSemester, c.saveSemester)
        }
    }
}

// ---------------------------------------------------------------- Subject form

data class SubjectFormUiState(
    val isNew: Boolean = true,
    val loaded: Boolean = false,
    val semesterId: SemesterId,
    /** Where the subject can live: the semesters in use, plus its own even if archived. */
    val semesters: List<Semester> = emptyList(),
    val name: String = "",
    val code: String = "",
    val color: ColorTag = ColorTag.Yellow,
    val archived: Boolean = false,
    val errors: Set<ValidationError> = emptySet(),
    val saving: Boolean = false,
    val confirmDelete: Boolean = false,
    val notFound: Boolean = false,
    /** True once saved, archived or deleted: the screen goes back. */
    val done: Boolean = false,
)

class SubjectFormViewModel(
    private val id: SubjectId?,
    semesterId: SemesterId,
    observeSemesters: ObserveSemestersUseCase,
    private val observeSubjects: ObserveSubjectsUseCase,
    private val save: SaveSubjectUseCase,
    private val setArchived: SetSubjectArchivedUseCase,
    private val delete: DeleteSubjectUseCase,
) : ViewModel() {
    private val state = MutableStateFlow(SubjectFormUiState(isNew = id == null, loaded = id == null, semesterId = semesterId))

    /** Where the subject lived when the form opened: always offered, even if archived. */
    private val originalSemester = semesterId

    val uiState: StateFlow<SubjectFormUiState> = combine(state, observeSemesters(includeArchived = true)) { s, all ->
        s.copy(semesters = all.filter { !it.isArchived || it.id == s.semesterId || it.id == originalSemester })
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), state.value)

    init {
        if (id != null) {
            viewModelScope.launch {
                val subject = observeSubjects(semesterId, includeArchived = true).first().firstOrNull { it.id == id }
                state.update {
                    if (subject == null) it.copy(loaded = true, notFound = true)
                    else it.copy(
                        loaded = true,
                        name = subject.name,
                        code = subject.code.orEmpty(),
                        color = subject.color,
                        archived = subject.isArchived,
                    )
                }
            }
        }
    }

    fun onName(value: String) = state.update { it.copy(name = value, errors = it.errors - NAME_ERRORS) }
    fun onCode(value: String) = state.update { it.copy(code = value, errors = it.errors - ValidationError.CodeTooLong) }
    fun onColor(value: ColorTag) = state.update { it.copy(color = value) }

    /** Moving a subject to another semester (author's answer 1 to the 2B plan). */
    fun onSemester(value: SemesterId) = state.update {
        it.copy(semesterId = value, errors = it.errors - ValidationError.DuplicateName - ValidationError.ParentNotFound)
    }

    fun onSave() {
        val s = state.value
        if (s.saving) return
        state.update { it.copy(saving = true) }
        viewModelScope.launch {
            val result = save(SubjectDraft(id = id, semesterId = s.semesterId, name = s.name, code = s.code, color = s.color))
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
        fun factory(container: AppContainer, id: SubjectId?, semesterId: SemesterId) =
            containerViewModelFactory(container) { c, _ ->
                SubjectFormViewModel(
                    id, semesterId, c.observeSemesters, c.observeSubjects, c.saveSubject, c.setSubjectArchived, c.deleteSubject,
                )
            }
    }
}

private val NAME_ERRORS = setOf(ValidationError.NameRequired, ValidationError.NameTooLong, ValidationError.DuplicateName)
