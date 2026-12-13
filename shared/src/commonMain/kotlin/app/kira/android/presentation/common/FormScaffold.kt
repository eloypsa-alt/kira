package app.kira.android.presentation.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import app.kira.core.designsystem.component.KiraButton
import app.kira.core.designsystem.component.KiraHeadline
import app.kira.core.designsystem.component.KiraMicrotext
import app.kira.core.designsystem.component.KiraText
import app.kira.core.designsystem.theme.KiraTheme
import app.kira.shared.resources.Res
import app.kira.shared.resources.form_not_found
import app.kira.shared.resources.form_save
import app.kira.shared.resources.form_saving
import org.jetbrains.compose.resources.stringResource

/**
 * A full-screen form (decision E1 of Phase 2B): kicker, title, the fields and the Save button,
 * which says "Guardando…" and ignores taps while saving. The shell's top bar gives the Back button.
 */
@Composable
fun KiraFormScreen(
    kicker: String,
    title: String,
    saving: Boolean,
    notFound: Boolean,
    onSave: () -> Unit,
    /** False until an edited item has loaded, so an empty form is never saved over it. */
    loaded: Boolean = true,
    modifier: Modifier = Modifier,
    testTag: String = FormTestTags.Screen,
    footer: @Composable ColumnScope.() -> Unit = {},
    fields: @Composable ColumnScope.() -> Unit,
) {
    val spacing = KiraTheme.spacing
    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.gutter, vertical = spacing.l)
            .testTag(testTag),
    ) {
        KiraMicrotext(kicker)
        Spacer(Modifier.height(spacing.s))
        KiraHeadline(title, style = KiraTheme.typography.display)
        Spacer(Modifier.height(spacing.xl))
        if (notFound) {
            KiraText(stringResource(Res.string.form_not_found), style = KiraTheme.typography.body, color = KiraTheme.colors.error)
            return@Column
        }
        Column(verticalArrangement = Arrangement.spacedBy(spacing.l)) { fields() }
        Spacer(Modifier.height(spacing.xl))
        KiraButton(
            text = stringResource(if (saving) Res.string.form_saving else Res.string.form_save),
            onClick = onSave,
            enabled = !saving && loaded,
            modifier = Modifier.fillMaxWidth(),
        )
        footer()
    }
}

object FormTestTags {
    const val Screen = "kira_form"
}
