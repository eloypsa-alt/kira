package app.kira.core.domain.repository

import app.kira.core.domain.model.KiraPreferences
import app.kira.core.domain.model.AnimationMode
import app.kira.core.domain.model.Project
import app.kira.core.domain.model.ProjectId
import app.kira.core.domain.model.RecentItem
import app.kira.core.domain.model.Semester
import app.kira.core.domain.model.SemesterId
import app.kira.core.domain.model.Subject
import app.kira.core.domain.model.SubjectId
import app.kira.core.domain.model.Workspace
import app.kira.core.domain.model.WorkspaceId
import kotlinx.coroutines.flow.Flow

/*
 * Repository contracts. Implementations live in :core:data; tests use in-memory fakes.
 * Observe* functions emit again whenever the stored data changes.
 */

interface WorkspaceRepository {
    fun observeWorkspaces(): Flow<List<Workspace>>
    suspend fun exists(id: WorkspaceId): Boolean
}

interface SemesterRepository {
    fun observeSemesters(includeArchived: Boolean): Flow<List<Semester>>
    fun observeSemester(id: SemesterId): Flow<Semester?>
    suspend fun get(id: SemesterId): Semester?
    suspend fun existsWithName(name: String, excluding: SemesterId?): Boolean
    suspend fun upsert(semester: Semester)
    suspend fun countSubjects(id: SemesterId): Int
    /** Returns false when nothing was deleted. */
    suspend fun delete(id: SemesterId): Boolean
}

interface SubjectRepository {
    fun observeSubjects(semesterId: SemesterId, includeArchived: Boolean): Flow<List<Subject>>
    suspend fun get(id: SubjectId): Subject?
    suspend fun existsWithName(semesterId: SemesterId, name: String, excluding: SubjectId?): Boolean
    suspend fun upsert(subject: Subject)
    suspend fun delete(id: SubjectId): Boolean
}

interface ProjectRepository {
    /** [workspaceId] null = all workspaces. */
    fun observeProjects(workspaceId: WorkspaceId?, includeArchived: Boolean): Flow<List<Project>>
    suspend fun get(id: ProjectId): Project?
    suspend fun existsWithName(workspaceId: WorkspaceId, name: String, excluding: ProjectId?): Boolean
    suspend fun upsert(project: Project)
    suspend fun delete(id: ProjectId): Boolean
}

interface RecentActivityRepository {
    fun observeRecent(limit: Int): Flow<List<RecentItem>>
}

interface PreferencesRepository {
    fun observePreferences(): Flow<KiraPreferences>
    suspend fun setAnimationMode(mode: AnimationMode)
}
