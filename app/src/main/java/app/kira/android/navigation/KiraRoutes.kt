package app.kira.android.navigation

import androidx.annotation.Keep
import kotlinx.serialization.Serializable

/**
 * Type-safe navigation routes. Top-level routes are the five tabs of the primary bar;
 * workspaces and tools are secondary destinations reached from the drawer or from Inicio.
 *
 * Workspaces and tools are parameterised routes on purpose: they share one screen
 * implementation and, from Phase 2, the same data sources (spec section 4: "no duplicar
 * calendarios, editores o sistemas de tareas").
 */
@Serializable data object HomeRoute
@Serializable data object KeepRoute
@Serializable data object CalendarRoute
@Serializable data object PlanRoute
@Serializable data object NucleoRoute

@Serializable data class WorkspaceRoute(val space: WorkspaceKind)
@Serializable data class ToolRoute(val tool: ToolKind)

// @Keep: R8 must not obfuscate enums used as navigation arguments (lint MissingKeepAnnotation).
@Keep
@Serializable
enum class WorkspaceKind { Academic, Personal, Projects, Ideas }

@Keep
@Serializable
enum class ToolKind { Inbox, Alert, Focus, Progress }
