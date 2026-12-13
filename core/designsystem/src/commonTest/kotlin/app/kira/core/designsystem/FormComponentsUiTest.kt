package app.kira.core.designsystem

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import app.kira.core.designsystem.component.KiraColorPicker
import app.kira.core.designsystem.component.KiraConfirmDialog
import app.kira.core.designsystem.component.KiraDatePickerDialog
import app.kira.core.designsystem.component.KiraDialogTone
import app.kira.core.designsystem.component.KiraOptionSelector
import app.kira.core.designsystem.component.KiraTextField
import app.kira.core.designsystem.theme.KiraMotion
import app.kira.core.designsystem.theme.KiraSwatch
import app.kira.core.designsystem.theme.KiraTheme
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** Form components of Phase 2B, on Android (Robolectric) and on the iOS simulator. */
@OptIn(ExperimentalTestApi::class)
class FormComponentsUiTest : UiTest() {

    @Test
    fun textFieldTypesCutsAtMaxLengthAndAnnouncesTheError() = runComposeUiTest {
        var text by mutableStateOf("")
        setContent {
            KiraTheme(motion = KiraMotion(enabled = false)) {
                KiraTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = "Nombre",
                    error = if (text.isBlank()) "El nombre es obligatorio" else null,
                    maxLength = 5,
                )
            }
        }
        onNodeWithText("El nombre es obligatorio").assertIsDisplayed()
        onNodeWithContentDescription("Nombre")
            .assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Error))
            .performTextInput("Cálculo")
        waitForIdle()
        assertEquals("Cálcu", text)
        onNodeWithContentDescription("Nombre").assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Error))
    }

    @Test
    fun optionSelectorAndColorPickerSelectOneOption() = runComposeUiTest {
        var status by mutableStateOf("Activo")
        var swatch by mutableStateOf(KiraSwatch.Yellow)
        setContent {
            KiraTheme(motion = KiraMotion(enabled = false)) {
                Column {
                    KiraOptionSelector(
                        label = "Estado",
                        options = listOf("Activo", "En pausa", "Terminado"),
                        selected = status,
                        optionLabel = { it },
                        onSelect = { status = it },
                    )
                    KiraColorPicker(
                        label = "Color",
                        selected = swatch,
                        swatchLabel = { it.name },
                        onSelect = { swatch = it },
                    )
                }
            }
        }
        onNodeWithText("Activo").assertIsSelected()
        onNodeWithText("En pausa").assertIsNotSelected().performClick()
        waitForIdle()
        assertEquals("En pausa", status)
        onNodeWithText("En pausa").assertIsSelected()

        onNodeWithContentDescription("Yellow").assertIsSelected()
        onNodeWithContentDescription("Sage").performClick()
        waitForIdle()
        assertEquals(KiraSwatch.Sage, swatch)
        onNodeWithContentDescription("Sage").assertIsSelected()
    }

    @Test
    fun confirmDialogReportsTheChoice() = runComposeUiTest {
        var result by mutableStateOf<String?>(null)
        setContent {
            KiraTheme(motion = KiraMotion(enabled = false)) {
                var open by remember { mutableStateOf(true) }
                if (open) {
                    KiraConfirmDialog(
                        title = "¿Eliminar el semestre?",
                        message = "Se eliminarán 0 asignaturas.",
                        confirmLabel = "Eliminar",
                        dismissLabel = "Cancelar",
                        onConfirm = { result = "confirm"; open = false },
                        onDismiss = { result = "dismiss"; open = false },
                        tone = KiraDialogTone.Danger,
                    )
                }
            }
        }
        onNodeWithText("¿Eliminar el semestre?").assertIsDisplayed()
        onNodeWithText("Cancelar").performClick()
        waitForIdle()
        assertEquals("dismiss", result)
        onNodeWithText("¿Eliminar el semestre?").assertDoesNotExist()
    }

    @Test
    fun datePickerDialogReturnsTheSelectedDate() = runComposeUiTest {
        // 2026-03-02T00:00:00Z, the Material 3 convention (UTC midnight).
        val march2 = 1_772_409_600_000L
        var picked by mutableStateOf<Long?>(-1L)
        setContent {
            KiraTheme(motion = KiraMotion(enabled = false)) {
                KiraDatePickerDialog(
                    initialSelectedDateMillis = march2,
                    confirmLabel = "Aceptar",
                    dismissLabel = "Cancelar",
                    onConfirm = { picked = it },
                    onDismiss = { picked = null },
                )
            }
        }
        // The test screen is short: the panel scrolls, so bring the buttons into view first.
        onNodeWithText("Aceptar").performScrollTo().assertIsDisplayed().performClick()
        waitForIdle()
        assertEquals(march2, picked)
        onNodeWithText("Cancelar").performScrollTo().performClick()
        waitForIdle()
        assertNull(picked)
    }
}
