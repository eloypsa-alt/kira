package app.kira.core.domain.model

import kotlin.time.Instant

/** One entry of Inicio's "Actividad reciente": something the user created or edited. */
data class RecentItem(
    val type: RecentItemType,
    val id: String,
    val title: String,
    val updatedAt: Instant,
    /** False when the item was created and never edited since. */
    val wasEdited: Boolean,
)

enum class RecentItemType { Semester, Subject, Project }
