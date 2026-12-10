package app.kira.core.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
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
import java.io.File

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

    companion object {
        /** Production storage in the app's private directory. */
        fun create(context: Context): KiraDataLayer {
            val appContext = context.applicationContext
            return KiraDataLayer(
                database = KiraDatabase.build(appContext),
                // Same location the Android-only preferencesDataStoreFile() used:
                // files/datastore/kira_preferences.preferences_pb.
                preferencesStore = PreferenceDataStoreFactory.create {
                    File(appContext.filesDir, "datastore/${DataStorePreferencesRepository.FILE_NAME}.preferences_pb")
                },
            )
        }

        /**
         * Throw-away storage for tests: an in-memory database and a preferences file chosen
         * by the caller (usually a temporary folder).
         */
        fun inMemory(context: Context, preferencesFile: File): KiraDataLayer = KiraDataLayer(
            database = KiraDatabase.build(context.applicationContext, name = null),
            preferencesStore = PreferenceDataStoreFactory.create { preferencesFile },
        )
    }
}
