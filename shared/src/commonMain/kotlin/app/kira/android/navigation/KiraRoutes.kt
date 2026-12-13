package app.kira.android.navigation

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

/** Settings, reached from the drawer (Phase 2B). */
@Serializable data object SettingsRoute

/*
 * Academic (Phase 2B-2). Ids travel as plain strings so that no argument needs reflection on iOS;
 * an empty id in a form route means "create a new one".
 */
@Serializable data class SemesterRoute(val id: String)
@Serializable data class SemesterFormRoute(val id: String = "")
@Serializable data class SubjectFormRoute(val semesterId: String, val id: String = "")

/** A project form in Projects, Personal or Ideas; [space] is the [WorkspaceKind] name. */
@Serializable data class ProjectFormRoute(val space: String, val id: String = "")

// @Keep: R8 must not obfuscate enums used as navigation arguments (lint MissingKeepAnnotation).
@KeepForR8
@Serializable
enum class WorkspaceKind { Academic, Personal, Projects, Ideas }

@KeepForR8
@Serializable
enum class ToolKind { Inbox, Alert, Focus, Progress }
