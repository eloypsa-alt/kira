package app.kira.core.domain.model

/** User preferences stored in DataStore. */
data class KiraPreferences(
    val animationMode: AnimationMode = AnimationMode.System,
)

/** System = follow Android's "Remove animations"; On/Off override it (spec section 16). */
enum class AnimationMode { System, On, Off }
