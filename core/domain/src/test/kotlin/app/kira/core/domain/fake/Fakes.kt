package app.kira.core.domain.fake

import app.kira.core.domain.common.IdGenerator
import app.kira.core.domain.model.Project
import app.kira.core.domain.model.ProjectId
import app.kira.core.domain.model.Semester
import app.kira.core.domain.model.SemesterId
import app.kira.core.domain.model.Subject
import app.kira.core.domain.model.SubjectId
import app.kira.core.domain.model.Workspace
import app.kira.core.domain.model.WorkspaceId
import app.kira.core.domain.model.WorkspaceKind
import app.kira.core.domain.repository.ProjectRepository
import app.kira.core.domain.repository.SemesterRepository
import app.kira.core.domain.repository.SubjectRepository
import app.kira.core.domain.repository.WorkspaceRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset

class MutableClock(var now: Instant = Instant.parse("2026-12-10T12:00:00Z")) : Clock() {
    override fun getZone() = ZoneOffset.UTC
    override fun withZone(zone: java.time.ZoneId?) = this
    override fun instant(): Instant = now
}

class SequentialIds : IdGenerator {
    private var next = 1
    override fun newId(): String = "id-${next++}"
}

class FakeWorkspaceRepository : WorkspaceRepository {
    private val items = WorkspaceKind.entries.mapIndexed { i, k -> Workspace(k.stableId, k, i) }
    override fun observeWorkspaces(): Flow<List<Workspace>> = MutableStateFlow(items)
    override suspend fun exists(id: WorkspaceId) = items.any { it.id == id }
}

class FakeSemesterRepository(private val subjects: FakeSubjectRepository? = null) : SemesterRepository {
    val items = MutableStateFlow<Map<SemesterId, Semester>>(emptyMap())
    override fun observeSemesters(includeArchived: Boolean) =
        items.map { m -> m.values.filter { includeArchived || !it.isArchived }.sortedBy { it.name } }
    override fun observeSemester(id: SemesterId) = items.map { it[id] }
    override suspend fun get(id: SemesterId) = items.value[id]
    override suspend fun existsWithName(name: String, excluding: SemesterId?) =
        items.value.values.any { it.id != excluding && it.name.equals(name, ignoreCase = true) }
    override suspend fun upsert(semester: Semester) { items.value = items.value + (semester.id to semester) }
    override suspend fun countSubjects(id: SemesterId) = subjects?.items?.value?.values?.count { it.semesterId == id } ?: 0
    override suspend fun delete(id: SemesterId): Boolean {
        val had = id in items.value
        items.value = items.value - id
        return had
    }
}

class FakeSubjectRepository : SubjectRepository {
    val items = MutableStateFlow<Map<SubjectId, Subject>>(emptyMap())
    override fun observeSubjects(semesterId: SemesterId, includeArchived: Boolean) =
        items.map { m -> m.values.filter { it.semesterId == semesterId && (includeArchived || !it.isArchived) } }
    override suspend fun get(id: SubjectId) = items.value[id]
    override suspend fun existsWithName(semesterId: SemesterId, name: String, excluding: SubjectId?) =
        items.value.values.any { it.semesterId == semesterId && it.id != excluding && it.name.equals(name, ignoreCase = true) }
    override suspend fun upsert(subject: Subject) { items.value = items.value + (subject.id to subject) }
    override suspend fun delete(id: SubjectId): Boolean {
        val had = id in items.value
        items.value = items.value - id
        return had
    }
}

class FakeProjectRepository : ProjectRepository {
    val items = MutableStateFlow<Map<ProjectId, Project>>(emptyMap())
    override fun observeProjects(workspaceId: WorkspaceId?, includeArchived: Boolean) =
        items.map { m -> m.values.filter { (workspaceId == null || it.workspaceId == workspaceId) && (includeArchived || !it.isArchived) } }
    override suspend fun get(id: ProjectId) = items.value[id]
    override suspend fun existsWithName(workspaceId: WorkspaceId, name: String, excluding: ProjectId?) =
        items.value.values.any { it.workspaceId == workspaceId && it.id != excluding && it.name.equals(name, ignoreCase = true) }
    override suspend fun upsert(project: Project) { items.value = items.value + (project.id to project) }
    override suspend fun delete(id: ProjectId): Boolean {
        val had = id in items.value
        items.value = items.value - id
        return had
    }
}
