package app.kira.android.presentation.common

import androidx.compose.runtime.Composable
import app.kira.core.designsystem.theme.KiraSwatch
import app.kira.core.domain.common.Limits
import app.kira.core.domain.common.ValidationError
import app.kira.core.domain.model.ColorTag
import app.kira.shared.resources.Res
import app.kira.shared.resources.color_amber
import app.kira.shared.resources.color_coral
import app.kira.shared.resources.color_lilac
import app.kira.shared.resources.color_sage
import app.kira.shared.resources.color_sky
import app.kira.shared.resources.color_yellow
import app.kira.shared.resources.error_code_too_long
import app.kira.shared.resources.error_description_too_long
import app.kira.shared.resources.error_duplicate_name
import app.kira.shared.resources.error_end_before_start
import app.kira.shared.resources.error_name_required
import app.kira.shared.resources.error_name_too_long
import app.kira.shared.resources.error_parent_not_found
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Instant

/** The domain stores a colour token; the design system owns the actual colour. */
fun ColorTag.toSwatch(): KiraSwatch = when (this) {
    ColorTag.Yellow -> KiraSwatch.Yellow
    ColorTag.Amber -> KiraSwatch.Amber
    ColorTag.Coral -> KiraSwatch.Coral
    ColorTag.Sage -> KiraSwatch.Sage
    ColorTag.Sky -> KiraSwatch.Sky
    ColorTag.Lilac -> KiraSwatch.Lilac
}

fun KiraSwatch.toColorTag(): ColorTag = when (this) {
    KiraSwatch.Yellow -> ColorTag.Yellow
    KiraSwatch.Amber -> ColorTag.Amber
    KiraSwatch.Coral -> ColorTag.Coral
    KiraSwatch.Sage -> ColorTag.Sage
    KiraSwatch.Sky -> ColorTag.Sky
    KiraSwatch.Lilac -> ColorTag.Lilac
}

val KiraSwatch.labelRes: StringResource
    get() = when (this) {
        KiraSwatch.Yellow -> Res.string.color_yellow
        KiraSwatch.Amber -> Res.string.color_amber
        KiraSwatch.Coral -> Res.string.color_coral
        KiraSwatch.Sage -> Res.string.color_sage
        KiraSwatch.Sky -> Res.string.color_sky
        KiraSwatch.Lilac -> Res.string.color_lilac
    }

/** The message for a validation error, shown under the field it belongs to. */
@Composable
fun ValidationError.message(): String = when (this) {
    ValidationError.NameRequired -> stringResource(Res.string.error_name_required)
    ValidationError.NameTooLong -> stringResource(Res.string.error_name_too_long, Limits.NAME_MAX)
    ValidationError.CodeTooLong -> stringResource(Res.string.error_code_too_long, Limits.CODE_MAX)
    ValidationError.DescriptionTooLong -> stringResource(Res.string.error_description_too_long, Limits.DESCRIPTION_MAX)
    ValidationError.EndBeforeStart -> stringResource(Res.string.error_end_before_start)
    ValidationError.DuplicateName -> stringResource(Res.string.error_duplicate_name)
    ValidationError.ParentNotFound -> stringResource(Res.string.error_parent_not_found)
}

/** The first message among [errors] that belongs to a field, or null. */
@Composable
fun Set<ValidationError>.messageFor(vararg field: ValidationError): String? =
    field.firstOrNull { it in this }?.message()

/** Dates are shown as day/month/year, the usual order in Chile, with no words to translate. */
fun LocalDate.display(): String =
    "${day.toString().padStart(2, '0')}/${month.number.toString().padStart(2, '0')}/$year"

/** The calendar works in UTC-midnight milliseconds (Material 3); the domain in [LocalDate]. */
fun LocalDate.toPickerMillis(): Long = atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds()

fun Long.pickerMillisToDate(): LocalDate =
    Instant.fromEpochMilliseconds(this).toLocalDateTime(TimeZone.UTC).date
