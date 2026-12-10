package app.kira.core.data.repository

import app.kira.core.data.db.IdName
import app.kira.core.data.db.ProjectDao
import app.kira.core.data.db.RecentActivityDao
import app.kira.core.data.db.SemesterDao
import app.kira.core.data.db.SubjectDao
import app.kira.core.data.db.WorkspaceDao
import app.kira.core.data.db.toDomain
import app.kira.core.data.db.toEntity
import app.kira.core.domain.model.Project
import app.kira.core.domain.model.ProjectId
import app.kira.core.domain.model.RecentItem
import app.kira.core.domain.model.Semester
import app.kira.core.domain.model.SemesterId
import app.kira.core.domain.model.Subject
import app.kira.core.domain.model.SubjectId
import app.kira.core.domain.model.Workspace
import app.kira.core.domain.model.WorkspaceId
import app.kira.core.domain.repository.ProjectRepository
import app.kira.core.domain.repository.RecentActivityRepository
import app.kira.core.domain.repository.SemesterRepository
import app.kira.core.domain.repository.SubjectRepository
import app.kira.core.domain.repository.WorkspaceRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Locale

/**
 * Name comparison is done in Kotlin, not with SQL `COLLATE NOCASE`, because SQLite only
 * folds ASCII: "Álgebra" and "álgebra" must count as the same name.
 */
private fun List<IdName>.containsName(name: String, excludingId: String?): Boolean {
    val wanted = name.lowercase(Locale.ROOT)
    return any { it.id != excludingId && it.name.lowercase(Locale.ROOT) == wanted }
}

class RoomWorkspaceRepository(private val dao: WorkspaceDao) : WorkspaceRepository {
    override fun observeWorkspaces(): Flow<List<Workspace>> =
        dao.observeAll().map { rows -> rows.mapNotNull { it.toDomain() } }

    override suspend fun exists(id: WorkspaceId): Boolean = dao.exists(id.value)
}

class RoomSemesterRepository(private val dao: SemesterDao) : SemesterRepository {
    override fun observeSemesters(includeArchived: Boolean): Flow<List<Semester>> =
        dao.observe(includeArchived).map { rows -> rows.map { it.toDomain() } }

    override fun observeSemester(id: SemesterId): Flow<Semester?> =
        dao.observeById(id.value).map { it?.toDomain() }

    override suspend fun get(id: SemesterId): Semester? = dao.getById(id.value)?.toDomain()

    override suspend fun existsWithName(name: String, excluding: SemesterId?): Boolean =
        dao.names().containsName(name, excluding?.value)

    override suspend fun upsert(semester: Semester) = dao.upsert(semester.toEntity())

    override suspend fun countSubjects(id: SemesterId): Int = dao.countSubjects(id.value)

    override suspend fun delete(id: SemesterId): Boolean = dao.deleteById(id.value) > 0
}

class RoomSubjectRepository(private val dao: SubjectDao) : SubjectRepository {
    override fun observeSubjects(semesterId: SemesterId, includeArchived: Boolean): Flow<List<Subject>> =
        dao.observeBySemester(semesterId.value, includeArchived).map { rows -> rows.map { it.toDomain() } }

    override suspend fun get(id: SubjectId): Subject? = dao.getById(id.value)?.toDomain()

    override suspend fun existsWithName(semesterId: SemesterId, name: String, excluding: SubjectId?): Boolean =
        dao.names(semesterId.value).containsName(name, excluding?.value)

    override suspend fun upsert(subject: Subject) = dao.upsert(subject.toEntity())

    override suspend fun delete(id: SubjectId): Boolean = dao.deleteById(id.value) > 0
}

class RoomProjectRepository(private val dao: ProjectDao) : ProjectRepository {
    override fun observeProjects(workspaceId: WorkspaceId?, includeArchived: Boolean): Flow<List<Project>> =
        dao.observe(workspaceId?.value, includeArchived).map { rows -> rows.map { it.toDomain() } }

    override suspend fun get(id: ProjectId): Project? = dao.getById(id.value)?.toDomain()

    override suspend fun existsWithName(workspaceId: WorkspaceId, name: String, excluding: ProjectId?): Boolean =
        dao.names(workspaceId.value).containsName(name, excluding?.value)

    override suspend fun upsert(project: Project) = dao.upsert(project.toEntity())

    override suspend fun delete(id: ProjectId): Boolean = dao.deleteById(id.value) > 0
}

class RoomRecentActivityRepository(private val dao: RecentActivityDao) : RecentActivityRepository {
    override fun observeRecent(limit: Int): Flow<List<RecentItem>> =
        dao.observeRecent(limit).map { rows -> rows.mapNotNull { it.toDomain() } }
}
