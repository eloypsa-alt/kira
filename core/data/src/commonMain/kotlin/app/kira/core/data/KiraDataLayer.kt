package app.kira.core.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import app.kira.core.data.db.KiraDatabase
import app.kira.core.data.preferences.DataStorePreferencesRepository
import app.kira.core.data.repository.RoomProjectRepository
import app.kira.core.data.repository.RoomRecentActivityRepository
import app.kira.core.data.repository.RoomSemesterRepository
import app.kira.core.data.repository.RoomSubjectRepository
import app.kira.core.data.repository.RoomWorkspaceRepository
import app.kira.core.domain.repository.PreferencesRepository
import app.kira.core.domain.repository.ProjectRepository
import app.kira.core.domain.repository.RecentActivityRepository
import app.kira.core.domain.repository.SemesterRepository
import app.kira.core.domain.repository.SubjectRepository
import app.kira.core.domain.repository.WorkspaceRepository

/**
 * Entry point of :core:data. Builds the storage (Room, DataStore) and exposes ONLY domain
 * repository interfaces, so nothing outside this module depends on Room or DataStore types.
 *
 * Must be created once per process (DataStore allows a single instance per file); the
 * application container owns it.
 */
class KiraDataLayer(
    private val database: KiraDatabase,
    preferencesStore: DataStore<Preferences>,
) {
    val workspaces: WorkspaceRepository by lazy { RoomWorkspaceRepository(database.workspaceDao()) }
    val semesters: SemesterRepository by lazy { RoomSemesterRepository(database.semesterDao()) }
    val subjects: SubjectRepository by lazy { RoomSubjectRepository(database.subjectDao()) }
    val projects: ProjectRepository by lazy { RoomProjectRepository(database.projectDao()) }
    val recentActivity: RecentActivityRepository by lazy { RoomRecentActivityRepository(database.recentActivityDao()) }
    val preferences: PreferencesRepository by lazy { DataStorePreferencesRepository(preferencesStore) }

    fun close() = database.close()

    /** Platform factories are extensions on this companion (androidMain, iosMain). */
    companion object
}
