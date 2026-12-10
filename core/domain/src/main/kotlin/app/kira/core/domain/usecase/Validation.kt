package app.kira.core.domain.usecase

import app.kira.core.domain.common.Limits
import app.kira.core.domain.common.ValidationError
import java.time.LocalDate

internal fun MutableSet<ValidationError>.checkName(name: String) {
    if (name.isEmpty()) add(ValidationError.NameRequired)
    if (name.length > Limits.NAME_MAX) add(ValidationError.NameTooLong)
}

internal fun MutableSet<ValidationError>.checkRange(start: LocalDate?, end: LocalDate?) {
    if (start != null && end != null && end.isBefore(start)) add(ValidationError.EndBeforeStart)
}

/** Collapses inner whitespace and trims, so "  Cálculo   I " and "Cálculo I" are the same name. */
internal fun String.normalizedName(): String = trim().replace(Regex("\\s+"), " ")

internal fun String?.normalizedOptional(): String? = this?.trim()?.takeIf { it.isNotEmpty() }
