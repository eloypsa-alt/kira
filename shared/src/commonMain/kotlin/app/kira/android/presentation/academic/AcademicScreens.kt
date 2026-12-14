package app.kira.android.presentation.academic

import app.kira.core.designsystem.component.KiraEntrance
import androidx.compose.runtime.key
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.kira.android.di.LocalAppContainer
import app.kira.android.presentation.common.KiraFormScreen
import app.kira.android.presentation.common.display
import app.kira.android.presentation.common.labelRes
import app.kira.android.presentation.common.messageFor
import app.kira.android.presentation.common.pickerMillisToDate
import app.kira.android.presentation.common.toColorTag
import app.kira.android.presentation.common.toPickerMillis
import app.kira.android.presentation.common.toSwatch
import app.kira.core.designsystem.component.KiraButton
import app.kira.core.designsystem.component.KiraButtonStyle
import app.kira.core.designsystem.component.KiraColorPicker
import app.kira.core.designsystem.component.KiraConfirmDialog
import app.kira.core.designsystem.component.KiraDateField
import app.kira.core.designsystem.component.KiraDatePickerDialog
import app.kira.core.designsystem.component.KiraDialogTone
import app.kira.core.designsystem.component.KiraEmptyState
import app.kira.core.designsystem.component.KiraEntityRow
import app.kira.core.designsystem.component.KiraHeadline
import app.kira.core.designsystem.component.KiraMicrotext
import app.kira.core.designsystem.component.KiraOptionSelector
import app.kira.core.designsystem.component.KiraOrnament
import app.kira.core.designsystem.component.KiraPanel
import app.kira.core.designsystem.component.KiraPanelTone
import app.kira.core.designsystem.component.KiraTag
import app.kira.core.designsystem.component.KiraText
import app.kira.core.designsystem.component.KiraTextField
import app.kira.core.designsystem.illustration.KiraScribble
import app.kira.core.designsystem.theme.KiraTheme
import app.kira.core.domain.common.Limits
import app.kira.core.domain.common.ValidationError
import app.kira.core.domain.model.Semester
import app.kira.core.domain.model.SemesterId
import app.kira.core.domain.model.SubjectId
import app.kira.shared.resources.*
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource

// ---------------------------------------------------------------- Academic

@Composable
fun AcademicRoute(
    onOpenSemester: (SemesterId) -> Unit,
    onNewSemester: () -> Unit,
    viewModel: AcademicViewModel = viewModel(factory = AcademicViewModel.factory(LocalAppContainer.current)),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    AcademicScreen(state, onFilter = viewModel::onFilter, onOpenSemester = onOpenSemester, onNewSemester = onNewSemester)
}

@Composable
fun AcademicScreen(
    state: AcademicUiState,
    onFilter: (ListFilter) -> Unit,
    onOpenSemester: (SemesterId) -> Unit,
    onNewSemester: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = KiraTheme.spacing
    val colors = KiraTheme.colors
    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.gutter)
            .padding(top = spacing.m, bottom = spacing.xxl)
            .testTag(AcademicTestTags.List),
    ) {
        KiraMicrotext(stringResource(Res.string.academic_kicker))
        Spacer(Modifier.height(spacing.s))
        KiraHeadline(stringResource(Res.string.space_academic), style = KiraTheme.typography.display)
        KiraScribble(colors.accent, Modifier.width(96.dp).height(14.dp))
        Spacer(Modifier.height(spacing.m))
        KiraText(
            stringResource(Res.string.academic_description),
            Modifier.padding(start = spacing.offset),
            style = KiraTheme.typography.body,
            color = colors.onBackgroundMuted,
        )
        Spacer(Modifier.height(spacing.l))
        KiraButton(stringResource(Res.string.academic_new_semester), onClick = onNewSemester)
        Spacer(Modifier.height(spacing.xl))
        KiraHeadline(stringResource(Res.string.academic_list_title), style = KiraTheme.typography.title)
        Spacer(Modifier.height(spacing.s))
        FilterSelector(state.filter, onFilter)
        Spacer(Modifier.height(spacing.m))
        if (!state.loaded) return@Column
        if (state.shown.isEmpty()) {
            KiraPanel(Modifier.fillMaxWidth(), tone = KiraPanelTone.Outline) {
                if (state.filter == ListFilter.Current) {
                    KiraEmptyState(
                        title = stringResource(Res.string.academic_empty_title),
                        body = stringResource(Res.string.academic_semesters_empty_body),
                        ornament = KiraOrnament.Star,
                        blobSeed = 2,
                    )
                } else {
                    KiraEmptyState(
                        title = stringResource(Res.string.academic_archived_empty_title),
                        body = stringResource(Res.string.academic_archived_empty_body),
                        ornament = KiraOrnament.Spiral,
                        blobSeed = 3,
                    )
                }
            }
        } else {
            state.shown.forEachIndexed { index, semester ->
                key(semester.id) {
                    KiraEntrance(minOf(index, 8)) {
                        KiraEntityRow(
                            title = semester.name,
                            caption = semester.dateRange(),
                            tag = if (semester.isArchived) stringResource(Res.string.tag_archived) else null,
                            onClick = { onOpenSemester(semester.id) },
                        )
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------- Semester detail

@Composable
fun SemesterDetailRoute(
    id: SemesterId,
    onEdit: () -> Unit,
    onNewSubject: () -> Unit,
    onOpenSubject: (SubjectId) -> Unit,
    onDeleted: () -> Unit,
    viewModel: SemesterDetailViewModel = viewModel(
        key = "semester-${id.value}",
        factory = SemesterDetailViewModel.factory(LocalAppContainer.current, id),
    ),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(state.deleted) { if (state.deleted) onDeleted() }
    SemesterDetailScreen(
        state = state,
        onFilter = viewModel::onFilter,
        onEdit = onEdit,
        onArchive = viewModel::onArchive,
        onDelete = viewModel::onDeleteRequested,
        onDeleteConfirmed = viewModel::onDeleteConfirmed,
        onDialogDismissed = viewModel::onDialogDismissed,
        onNewSubject = onNewSubject,
        onOpenSubject = onOpenSubject,
    )
}

@Composable
fun SemesterDetailScreen(
    state: SemesterDetailUiState,
    onFilter: (ListFilter) -> Unit,
    onEdit: () -> Unit,
    onArchive: (Boolean) -> Unit,
    onDelete: () -> Unit,
    onDeleteConfirmed: () -> Unit,
    onDialogDismissed: () -> Unit,
    onNewSubject: () -> Unit,
    onOpenSubject: (SubjectId) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = KiraTheme.spacing
    val semester = state.semester
    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.gutter)
            .padding(top = spacing.m, bottom = spacing.xxl)
            .testTag(AcademicTestTags.Detail),
    ) {
        KiraMicrotext(stringResource(Res.string.academic_kicker))
        Spacer(Modifier.height(spacing.s))
        if (!state.loaded) return@Column
        if (semester == null) {
            KiraText(stringResource(Res.string.form_not_found), style = KiraTheme.typography.body, color = KiraTheme.colors.error)
            return@Column
        }
        KiraHeadline(semester.name, style = KiraTheme.typography.display)
        semester.dateRange()?.let {
            Spacer(Modifier.height(spacing.s))
            KiraText(it, style = KiraTheme.typography.body, color = KiraTheme.colors.onBackgroundMuted)
        }
        if (semester.isArchived) {
            Spacer(Modifier.height(spacing.s))
            KiraTag(stringResource(Res.string.tag_archived))
        }
        Spacer(Modifier.height(spacing.l))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            KiraButton(stringResource(Res.string.action_edit), onClick = onEdit, style = KiraButtonStyle.Outline)
            KiraButton(
                stringResource(if (semester.isArchived) Res.string.action_restore else Res.string.action_archive),
                onClick = { onArchive(!semester.isArchived) },
                style = KiraButtonStyle.Outline,
            )
            KiraButton(stringResource(Res.string.action_delete), onClick = onDelete, style = KiraButtonStyle.Outline)
        }
        Spacer(Modifier.height(spacing.xl))
        KiraHeadline(stringResource(Res.string.semester_subjects_title), style = KiraTheme.typography.title)
        Spacer(Modifier.height(spacing.s))
        KiraButton(stringResource(Res.string.semester_new_subject), onClick = onNewSubject)
        Spacer(Modifier.height(spacing.m))
        FilterSelector(state.filter, onFilter)
        Spacer(Modifier.height(spacing.m))
        if (state.shown.isEmpty()) {
            KiraPanel(Modifier.fillMaxWidth(), tone = KiraPanelTone.Outline) {
                KiraEmptyState(
                    title = stringResource(Res.string.semester_subjects_empty_title),
                    body = stringResource(
                        if (state.filter == ListFilter.Current) Res.string.semester_subjects_empty_body
                        else Res.string.semester_archived_subjects_empty_body,
                    ),
                    ornament = KiraOrnament.Sparkle,
                    blobSeed = 4,
                )
            }
        } else {
            state.shown.forEachIndexed { index, subject ->
                key(subject.id) {
                    KiraEntrance(minOf(index, 8)) {
                        KiraEntityRow(
                            title = subject.name,
                            caption = subject.code,
                            color = subject.color.toSwatch().color,
                            onClick = { onOpenSubject(subject.id) },
                        )
                    }
                }
            }
        }
    }
    when (val dialog = state.dialog) {
        SemesterDialog.ConfirmDelete -> KiraConfirmDialog(
            title = stringResource(Res.string.semester_delete_title),
            message = stringResource(Res.string.semester_delete_body, semester?.name.orEmpty()),
            confirmLabel = stringResource(Res.string.action_delete),
            dismissLabel = stringResource(Res.string.form_cancel),
            onConfirm = onDeleteConfirmed,
            onDismiss = onDialogDismissed,
            tone = KiraDialogTone.Danger,
        )
        is SemesterDialog.Blocked -> KiraConfirmDialog(
            title = stringResource(Res.string.semester_blocked_title),
            message = stringResource(
                if (semester?.isArchived == true) Res.string.semester_blocked_archived_body else Res.string.semester_blocked_body,
                semester?.name.orEmpty(),
                dialog.subjects,
            ),
            // An archived semester cannot be archived again: the dialog only explains.
            confirmLabel = if (semester?.isArchived == true) null else stringResource(Res.string.semester_blocked_archive),
            dismissLabel = stringResource(Res.string.form_cancel),
            onConfirm = { onArchive(true) },
            onDismiss = onDialogDismissed,
        )
        null -> Unit
    }
}

// ---------------------------------------------------------------- Semester form

@Composable
fun SemesterFormEntry(
    id: SemesterId?,
    onDone: () -> Unit,
    viewModel: SemesterFormViewModel = viewModel(
        key = "semester-form-${id?.value}",
        factory = SemesterFormViewModel.factory(LocalAppContainer.current, id),
    ),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(state.done) { if (state.done) onDone() }
    SemesterFormScreen(state, viewModel::onName, viewModel::onStart, viewModel::onEnd, viewModel::onSave)
}

@Composable
fun SemesterFormScreen(
    state: SemesterFormUiState,
    onName: (String) -> Unit,
    onStart: (LocalDate?) -> Unit,
    onEnd: (LocalDate?) -> Unit,
    onSave: () -> Unit,
) {
    var picking by remember { mutableStateOf<DateTarget?>(null) }
    KiraFormScreen(
        kicker = stringResource(Res.string.academic_kicker),
        title = stringResource(if (state.isNew) Res.string.semester_form_new else Res.string.semester_form_edit),
        saving = state.saving,
        notFound = state.notFound,
        onSave = onSave,
        loaded = state.loaded,
    ) {
        if (!state.loaded) return@KiraFormScreen
        KiraTextField(
            value = state.name,
            onValueChange = onName,
            label = stringResource(Res.string.form_name),
            maxLength = Limits.NAME_MAX,
            error = state.errors.messageFor(
                ValidationError.NameRequired, ValidationError.NameTooLong, ValidationError.DuplicateName,
            ),
        )
        KiraDateField(
            label = stringResource(Res.string.semester_start),
            valueText = state.start?.display(),
            placeholder = stringResource(Res.string.form_date_empty),
            onClick = { picking = DateTarget.Start },
            clearLabel = stringResource(Res.string.form_date_clear),
            onClear = { onStart(null) },
        )
        KiraDateField(
            label = stringResource(Res.string.semester_end),
            valueText = state.end?.display(),
            placeholder = stringResource(Res.string.form_date_empty),
            onClick = { picking = DateTarget.End },
            clearLabel = stringResource(Res.string.form_date_clear),
            onClear = { onEnd(null) },
            error = state.errors.messageFor(ValidationError.EndBeforeStart),
        )
    }
    picking?.let { target ->
        KiraDatePickerDialog(
            initialSelectedDateMillis = (if (target == DateTarget.Start) state.start else state.end)?.toPickerMillis(),
            confirmLabel = stringResource(Res.string.form_date_accept),
            dismissLabel = stringResource(Res.string.form_cancel),
            onConfirm = { millis ->
                val date = millis?.pickerMillisToDate()
                if (target == DateTarget.Start) onStart(date) else onEnd(date)
                picking = null
            },
            onDismiss = { picking = null },
        )
    }
}

private enum class DateTarget { Start, End }

// ---------------------------------------------------------------- Subject form

@Composable
fun SubjectFormEntry(
    id: SubjectId?,
    semesterId: SemesterId,
    onDone: () -> Unit,
    viewModel: SubjectFormViewModel = viewModel(
        key = "subject-form-${id?.value}-${semesterId.value}",
        factory = SubjectFormViewModel.factory(LocalAppContainer.current, id, semesterId),
    ),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(state.done) { if (state.done) onDone() }
    SubjectFormScreen(
        state = state,
        onName = viewModel::onName,
        onCode = viewModel::onCode,
        onColor = viewModel::onColor,
        onSemester = viewModel::onSemester,
        onSave = viewModel::onSave,
        onArchive = viewModel::onArchive,
        onDelete = viewModel::onDeleteRequested,
        onDeleteConfirmed = viewModel::onDeleteConfirmed,
        onDeleteDismissed = viewModel::onDeleteDismissed,
    )
}

@Composable
fun SubjectFormScreen(
    state: SubjectFormUiState,
    onName: (String) -> Unit,
    onCode: (String) -> Unit,
    onColor: (app.kira.core.domain.model.ColorTag) -> Unit,
    onSemester: (SemesterId) -> Unit,
    onSave: () -> Unit,
    onArchive: (Boolean) -> Unit,
    onDelete: () -> Unit,
    onDeleteConfirmed: () -> Unit,
    onDeleteDismissed: () -> Unit,
) {
    val spacing = KiraTheme.spacing
    KiraFormScreen(
        kicker = stringResource(Res.string.academic_kicker),
        title = stringResource(if (state.isNew) Res.string.subject_form_new else Res.string.subject_form_edit),
        saving = state.saving,
        notFound = state.notFound,
        onSave = onSave,
        loaded = state.loaded,
        footer = {
            if (!state.isNew && state.loaded && !state.notFound) {
                Spacer(Modifier.height(spacing.l))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KiraButton(
                        stringResource(if (state.archived) Res.string.action_restore else Res.string.action_archive),
                        onClick = { onArchive(!state.archived) },
                        style = KiraButtonStyle.Outline,
                    )
                    KiraButton(stringResource(Res.string.action_delete), onClick = onDelete, style = KiraButtonStyle.Outline)
                }
            }
        },
    ) {
        if (!state.loaded) return@KiraFormScreen
        KiraTextField(
            value = state.name,
            onValueChange = onName,
            label = stringResource(Res.string.form_name),
            maxLength = Limits.NAME_MAX,
            error = state.errors.messageFor(
                ValidationError.NameRequired, ValidationError.NameTooLong, ValidationError.DuplicateName,
            ),
        )
        KiraTextField(
            value = state.code,
            onValueChange = onCode,
            label = stringResource(Res.string.subject_code),
            maxLength = Limits.CODE_MAX,
            error = state.errors.messageFor(ValidationError.CodeTooLong),
        )
        val swatchLabels = app.kira.core.designsystem.theme.KiraSwatch.entries.associateWith { stringResource(it.labelRes) }
        KiraColorPicker(
            label = stringResource(Res.string.form_color),
            selected = state.color.toSwatch(),
            swatchLabel = { swatchLabels.getValue(it) },
            onSelect = { onColor(it.toColorTag()) },
        )
        // Only when editing: a subject can move to another semester (author's answer 1).
        if (!state.isNew && state.semesters.size > 1) {
            KiraOptionSelector(
                label = stringResource(Res.string.subject_semester),
                options = state.semesters.map(Semester::id),
                selected = state.semesterId,
                optionLabel = { id -> state.semesters.first { it.id == id }.name },
                onSelect = onSemester,
            )
            state.errors.messageFor(ValidationError.ParentNotFound)?.let {
                KiraText(it, style = KiraTheme.typography.bodySmall, color = KiraTheme.colors.error)
            }
        }
    }
    if (state.confirmDelete) {
        KiraConfirmDialog(
            title = stringResource(Res.string.subject_delete_title),
            message = stringResource(Res.string.subject_delete_body, state.name),
            confirmLabel = stringResource(Res.string.action_delete),
            dismissLabel = stringResource(Res.string.form_cancel),
            onConfirm = onDeleteConfirmed,
            onDismiss = onDeleteDismissed,
            tone = KiraDialogTone.Danger,
        )
    }
}

// ---------------------------------------------------------------- shared pieces

@Composable
internal fun FilterSelector(filter: ListFilter, onFilter: (ListFilter) -> Unit) {
    val current = stringResource(Res.string.filter_active)
    val archived = stringResource(Res.string.filter_archived)
    KiraOptionSelector(
        label = null,
        options = ListFilter.entries,
        selected = filter,
        optionLabel = { if (it == ListFilter.Current) current else archived },
        onSelect = onFilter,
    )
}

@Composable
private fun Semester.dateRange(): String? {
    val s = startDate
    val e = endDate
    return when {
        s != null && e != null -> stringResource(Res.string.semester_dates, s.display(), e.display())
        s != null -> stringResource(Res.string.semester_from, s.display())
        e != null -> stringResource(Res.string.semester_until, e.display())
        else -> null
    }
}

object AcademicTestTags {
    const val List = "kira_academic"
    const val Detail = "kira_semester"
}
