package app.kira.core.domain.common

/** Why a save was rejected. The UI maps each one to a message on the right field. */
enum class ValidationError {
    NameRequired,
    NameTooLong,
    CodeTooLong,
    DescriptionTooLong,
    EndBeforeStart,
    DuplicateName,
    ParentNotFound,
}

sealed interface SaveResult<out T> {
    data class Saved<T>(val value: T) : SaveResult<T>
    data class Invalid(val errors: Set<ValidationError>) : SaveResult<Nothing>
    /** The item being edited no longer exists (deleted elsewhere). */
    data object NotFound : SaveResult<Nothing>
}

sealed interface DeleteResult {
    data object Deleted : DeleteResult
    data object NotFound : DeleteResult
    /** Deleting would orphan related items; nothing was deleted (spec section 14). */
    data class BlockedByChildren(val childCount: Int) : DeleteResult
}

object Limits {
    const val NAME_MAX = 80
    const val CODE_MAX = 20
    const val DESCRIPTION_MAX = 2_000
}
