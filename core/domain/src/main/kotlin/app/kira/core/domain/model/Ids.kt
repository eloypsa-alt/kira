package app.kira.core.domain.model

import kotlin.jvm.JvmInline

/*
 * Stable identifiers. Every entity is identified by a UUID string generated on the device,
 * so exported backups can be re-imported without id clashes (plan, "Modelo de datos").
 * Value classes keep the ids from being mixed up at compile time at no runtime cost.
 */

@JvmInline value class WorkspaceId(val value: String)
@JvmInline value class SemesterId(val value: String)
@JvmInline value class SubjectId(val value: String)
@JvmInline value class ProjectId(val value: String)
