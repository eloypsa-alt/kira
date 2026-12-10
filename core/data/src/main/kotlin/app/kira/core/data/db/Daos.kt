package app.kira.core.data.db

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkspaceDao {
    @Query("SELECT * FROM workspaces ORDER BY position")
    fun observeAll(): Flow<List<WorkspaceEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM workspaces WHERE id = :id)")
    suspend fun exists(id: String): Boolean

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(items: List<WorkspaceEntity>)
}

@Dao
interface SemesterDao {
    @Query(
        "SELECT * FROM semesters WHERE (:includeArchived OR archived_at IS NULL) " +
            "ORDER BY start_date IS NULL, start_date DESC, name COLLATE NOCASE",
    )
    fun observe(includeArchived: Boolean): Flow<List<SemesterEntity>>

    @Query("SELECT * FROM semesters WHERE id = :id")
    fun observeById(id: String): Flow<SemesterEntity?>

    @Query("SELECT * FROM semesters WHERE id = :id")
    suspend fun getById(id: String): SemesterEntity?

    @Query("SELECT id, name FROM semesters")
    suspend fun names(): List<IdName>

    @Upsert
    suspend fun upsert(item: SemesterEntity)

    @Query("SELECT COUNT(*) FROM subjects WHERE semester_id = :id")
    suspend fun countSubjects(id: String): Int

    @Query("DELETE FROM semesters WHERE id = :id")
    suspend fun deleteById(id: String): Int
}

@Dao
interface SubjectDao {
    @Query(
        "SELECT * FROM subjects WHERE semester_id = :semesterId " +
            "AND (:includeArchived OR archived_at IS NULL) ORDER BY name COLLATE NOCASE",
    )
    fun observeBySemester(semesterId: String, includeArchived: Boolean): Flow<List<SubjectEntity>>

    @Query("SELECT * FROM subjects WHERE id = :id")
    suspend fun getById(id: String): SubjectEntity?

    @Query("SELECT id, name FROM subjects WHERE semester_id = :semesterId")
    suspend fun names(semesterId: String): List<IdName>

    @Upsert
    suspend fun upsert(item: SubjectEntity)

    @Query("DELETE FROM subjects WHERE id = :id")
    suspend fun deleteById(id: String): Int
}

@Dao
interface ProjectDao {
    @Query(
        "SELECT * FROM projects WHERE (:workspaceId IS NULL OR workspace_id = :workspaceId) " +
            "AND (:includeArchived OR archived_at IS NULL) ORDER BY updated_at DESC",
    )
    fun observe(workspaceId: String?, includeArchived: Boolean): Flow<List<ProjectEntity>>

    @Query("SELECT * FROM projects WHERE id = :id")
    suspend fun getById(id: String): ProjectEntity?

    @Query("SELECT id, name FROM projects WHERE workspace_id = :workspaceId")
    suspend fun names(workspaceId: String): List<IdName>

    @Upsert
    suspend fun upsert(item: ProjectEntity)

    @Query("DELETE FROM projects WHERE id = :id")
    suspend fun deleteById(id: String): Int
}

@Dao
interface RecentActivityDao {
    @Query(
        "SELECT 'Semester' AS type, id, name AS title, updated_at, created_at FROM semesters WHERE archived_at IS NULL " +
            "UNION ALL SELECT 'Subject' AS type, id, name AS title, updated_at, created_at FROM subjects WHERE archived_at IS NULL " +
            "UNION ALL SELECT 'Project' AS type, id, name AS title, updated_at, created_at FROM projects WHERE archived_at IS NULL " +
            "ORDER BY updated_at DESC LIMIT :limit",
    )
    fun observeRecent(limit: Int): Flow<List<RecentRow>>
}
