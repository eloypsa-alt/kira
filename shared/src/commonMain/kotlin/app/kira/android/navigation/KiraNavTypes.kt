package app.kira.android.navigation

import androidx.navigation.NavType
import androidx.savedstate.SavedState
import androidx.savedstate.read
import androidx.savedstate.write
import kotlin.reflect.typeOf

/**
 * Navigation argument types for the enums used in routes.
 *
 * On Android, Navigation finds enum argument types by reflection; on iOS there is no reflection,
 * so every enum argument needs an explicit [NavType]. The same map is used on both platforms so
 * that routes behave identically. Values are stored by their enum name.
 */
internal inline fun <reified E : Enum<E>> enumNavType(): NavType<E> =
    object : NavType<E>(isNullableAllowed = false) {
        override val name: String = E::class.simpleName ?: "enum"

        override fun put(bundle: SavedState, key: String, value: E) {
            bundle.write { putString(key, value.name) }
        }

        override fun get(bundle: SavedState, key: String): E? =
            bundle.read { if (contains(key)) enumValueOf<E>(getString(key)) else null }

        override fun parseValue(value: String): E = enumValueOf(value)

        override fun serializeAsValue(value: E): String = value.name
    }

/** Type map for [WorkspaceRoute]. */
val WorkspaceRouteTypeMap = mapOf(typeOf<WorkspaceKind>() to enumNavType<WorkspaceKind>())

/** Type map for [ToolRoute]. */
val ToolRouteTypeMap = mapOf(typeOf<ToolKind>() to enumNavType<ToolKind>())
