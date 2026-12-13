package app.kira.android.presentation.projects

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
import app.kira.android.navigation.WorkspaceKind
import app.kira.android.presentation.common.KiraFormScreen
import app.kira.android.presentation.common.display
import app.kira.android.presentation.common.labelRes
import app.kira.android.presentation.common.messageFor
import app.kira.android.presentation.common.pickerMillisToDate
import app.kira.android.presentation.common.toColorTag
import app.kira.android.presentation.common.toPickerMillis
import app.kira.android.presentation.common.toSwatch
import app.kira.android.presentation.section.SectionCatalog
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
import app.kira.core.designsystem.component.KiraPanel
import app.kira.core.designsystem.component.KiraPanelTone
import app.kira.core.designsystem.component.KiraText
import app.kira.core.designsystem.component.KiraTextField
import app.kira.core.designsystem.illustration.KiraScribble
import app.kira.core.designsystem.theme.KiraSwatch
import app.kira.core.designsystem.theme.KiraTheme
import app.kira.core.domain.common.Limits
import app.kira.core.domain.common.ValidationError
import app.kira.core.domain.model.ColorTag
import app.kira.core.domain.model.ProjectId
import app.kira.core.domain.model.ProjectStatus
import app.kira.core.domain.model.WorkspaceId
import app.kira.shared.resources.*
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import app.kira.core.domain.model.WorkspaceKind as DomainWorkspace

/** The stored workspace behind a drawer entry. */
fun WorkspaceKind.workspaceId(): WorkspaceId = when (this) {
    WorkspaceKind.Academic -> DomainWorkspace.Academic.stableId
    WorkspaceKind.Personal -> DomainWorkspace.Personal.stableId
    WorkspaceKind.Projects -> DomainWorkspace.Projects.stableId
    WorkspaceKind.Ideas -> DomainWorkspace.Ideas.stableId
}

val ProjectStatus.labelRes: StringResource
    get() = when (this) {
        ProjectStatus.Active -> Res.string.status_active
        ProjectStatus.Paused -> Res.string.status_paused
        ProjectStatus.Done -> Res.string.status_done
    }

// ---------------------------------------------------------------- list

@Composable
fun ProjectListRoute(
    space: WorkspaceKind,
    onOpenProject: (ProjectId) -> Unit,
    onNewProject: () -> Unit,
    viewModel: ProjectListViewModel = viewModel(
        key = "projects-${space.name}",
        factory = ProjectListViewModel.factory(LocalAppContainer.current, space.workspaceId()),
    ),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ProjectListScreen(space, state, viewModel::onFilter, onOpenProject, onNewProject)
}

@Composable
fun ProjectListScreen(
    space: WorkspaceKind,
    state: ProjectListUiState,
    onFilter: (ProjectFilter) -> Unit,
    onOpenProject: (ProjectId) -> Unit,
    onNewProject: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = KiraTheme.spacing
    val colors = KiraTheme.colors
    val info = SectionCatalog.workspace(space)
    val filterLabels = ProjectFilter.entries.associateWith { stringResource(it.labelRes) }
    val statusLabels = ProjectStatus.entries.associateWith { stringResource(it.labelRes) }
    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.gutter)
            .padding(top = spacing.m, bottom = spacing.xxl)
            .testTag(ProjectTestTags.List),
    ) {
        KiraMicrotext(stringResource(info.kickerRes))
        Spacer(Modifier.height(spacing.s))
        KiraHeadline(stringResource(info.titleRes), style = KiraTheme.typography.display)
        KiraScribble(colors.accent, Modifier.width(96.dp).height(14.dp))
        Spacer(Modifier.height(spacing.m))
        KiraText(
            stringResource(info.descriptionRes),
            Modifier.padding(start = spacing.offset),
            style = KiraTheme.typography.body,
            color = colors.onBackgroundMuted,
        )
        Spacer(Modifier.height(spacing.l))
        KiraButton(stringResource(Res.string.projects_new), onClick = onNewProject)
        Spacer(Modifier.height(spacing.xl))
        KiraHeadline(stringResource(Res.string.projects_list_title), style = KiraTheme.typography.title)
        Spacer(Modifier.height(spacing.s))
        KiraOptionSelector(
            label = null,
            options = ProjectFilter.entries,
            selected = state.filter,
            optionLabel = { filterLabels.getValue(it) },
            onSelect = onFilter,
        )
        Spacer(Modifier.height(spacing.m))
        if (!state.loaded) return@Column
        if (state.shown.isEmpty()) {
            KiraPanel(Modifier.fillMaxWidth(), tone = KiraPanelTone.Outline) {
                if (state.workspaceEmpty) {
                    KiraEmptyState(
                        title = stringResource(info.emptyTitleRes),
                        body = stringResource(Res.string.projects_empty_body),
                        ornament = info.ornament,
                        blobSeed = space.ordinal + 2,
                    )
                } else {
                    KiraEmptyState(
                        title = stringResource(Res.string.projects_filter_empty_title),
                        body = stringResource(Res.string.projects_filter_empty_body),
                        ornament = info.ornament,
                        blobSeed = space.ordinal + 5,
                    )
                }
            }
        } else {
            state.shown.forEachIndexed { index, project ->
                key(project.id) {
                    KiraEntrance(minOf(index, 8)) {
                        val status = statusLabels.getValue(project.status)
                        KiraEntityRow(
                            title = project.name,
                            caption = project.dueDate?.let { stringResource(Res.string.project_due_caption, status, it.display()) } ?: status,
                            color = project.color.toSwatch().color,
                            tag = if (project.isArchived) stringResource(Res.string.tag_archived) else null,
                            onClick = { onOpenProject(project.id) },
                        )
                    }
                }
            }
        }
    }
}

private val ProjectFilter.labelRes: StringResource
    get() = when (this) {
        ProjectFilter.All -> Res.string.filter_all
        is ProjectFilter.Status -> status.labelRes
        ProjectFilter.Archived -> Res.string.filter_archived
    }

// ---------------------------------------------------------------- form

@Composable
fun ProjectFormEntry(
    space: WorkspaceKind,
    id: ProjectId?,
    onDone: () -> Unit,
    viewModel: ProjectFormViewModel = viewModel(
        key = "project-form-${space.name}-${id?.value}",
        factory = ProjectFormViewModel.factory(LocalAppContainer.current, id, space.workspaceId()),
    ),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(state.done) { if (state.done) onDone() }
    ProjectFormScreen(
        space = space,
        state = state,
        onName = viewModel::onName,
        onDescription = viewModel::onDescription,
        onStatus = viewModel::onStatus,
        onColor = viewModel::onColor,
        onDue = viewModel::onDue,
        onSave = viewModel::onSave,
        onArchive = viewModel::onArchive,
        onDelete = viewModel::onDeleteRequested,
        onDeleteConfirmed = viewModel::onDeleteConfirmed,
        onDeleteDismissed = viewModel::onDeleteDismissed,
    )
}

@Composable
fun ProjectFormScreen(
    space: WorkspaceKind,
    state: ProjectFormUiState,
    onName: (String) -> Unit,
    onDescription: (String) -> Unit,
    onStatus: (ProjectStatus) -> Unit,
    onColor: (ColorTag) -> Unit,
    onDue: (LocalDate?) -> Unit,
    onSave: () -> Unit,
    onArchive: (Boolean) -> Unit,
    onDelete: () -> Unit,
    onDeleteConfirmed: () -> Unit,
    onDeleteDismissed: () -> Unit,
) {
    val spacing = KiraTheme.spacing
    var picking by remember { mutableStateOf(false) }
    val statusLabels = ProjectStatus.entries.associateWith { stringResource(it.labelRes) }
    val swatchLabels = KiraSwatch.entries.associateWith { stringResource(it.labelRes) }
    KiraFormScreen(
        kicker = stringResource(SectionCatalog.workspace(space).kickerRes),
        title = stringResource(if (state.isNew) Res.string.project_form_new else Res.string.project_form_edit),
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
            value = state.description,
            onValueChange = onDescription,
            label = stringResource(Res.string.project_description),
            singleLine = false,
            maxLength = Limits.DESCRIPTION_MAX,
            error = state.errors.messageFor(ValidationError.DescriptionTooLong),
        )
        KiraOptionSelector(
            label = stringResource(Res.string.project_status),
            options = ProjectStatus.entries,
            selected = state.status,
            optionLabel = { statusLabels.getValue(it) },
            onSelect = onStatus,
        )
        KiraColorPicker(
            label = stringResource(Res.string.form_color),
            selected = state.color.toSwatch(),
            swatchLabel = { swatchLabels.getValue(it) },
            onSelect = { onColor(it.toColorTag()) },
        )
        KiraDateField(
            label = stringResource(Res.string.project_due),
            valueText = state.due?.display(),
            placeholder = stringResource(Res.string.form_date_empty),
            onClick = { picking = true },
            clearLabel = stringResource(Res.string.form_date_clear),
            onClear = { onDue(null) },
        )
    }
    if (picking) {
        KiraDatePickerDialog(
            initialSelectedDateMillis = state.due?.toPickerMillis(),
            confirmLabel = stringResource(Res.string.form_date_accept),
            dismissLabel = stringResource(Res.string.form_cancel),
            onConfirm = { millis ->
                onDue(millis?.pickerMillisToDate())
                picking = false
            },
            onDismiss = { picking = false },
        )
    }
    if (state.confirmDelete) {
        KiraConfirmDialog(
            title = stringResource(Res.string.project_delete_title),
            message = stringResource(Res.string.project_delete_body, state.name),
            confirmLabel = stringResource(Res.string.action_delete),
            dismissLabel = stringResource(Res.string.form_cancel),
            onConfirm = onDeleteConfirmed,
            onDismiss = onDeleteDismissed,
            tone = KiraDialogTone.Danger,
        )
    }
}

object ProjectTestTags {
    const val List = "kira_projects"
}
