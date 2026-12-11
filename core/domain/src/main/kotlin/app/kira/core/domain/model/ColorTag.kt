package app.kira.core.domain.model

/**
 * Colour label chosen by the user for subjects and projects. The domain stores only the
 * token; the design system decides the actual colour, so the palette can evolve freely.
 */
enum class ColorTag { Yellow, Amber, Coral, Sage, Sky, Lilac }
