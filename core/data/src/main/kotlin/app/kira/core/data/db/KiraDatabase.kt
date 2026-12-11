package app.kira.core.data.db

import android.content.Context
import androidx.room3.Database
import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.room3.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.driver.AndroidSQLiteDriver
import app.kira.core.domain.model.WorkspaceKind

/**
 * KIRA's single local database. Every schema change bumps [version], exports a new schema
 * JSON to core/data/schemas and ships a tested Migration that keeps existing data.
 * There is deliberately no fallbackToDestructiveMigration: losing data is never an option.
 */
@Database(
    entities = [WorkspaceEntity::class, SemesterEntity::class, SubjectEntity::class, ProjectEntity::class],
    version = KiraDatabase.VERSION,
    exportSchema = true,
)
abstract class KiraDatabase : RoomDatabase() {
    abstract fun workspaceDao(): WorkspaceDao
    abstract fun semesterDao(): SemesterDao
    abstract fun subjectDao(): SubjectDao
    abstract fun projectDao(): ProjectDao
    abstract fun recentActivityDao(): RecentActivityDao

    companion object {
        const val VERSION = 1
        const val FILE_NAME = "kira.db"

        /** All migrations, in order. Empty while the schema is at version 1. */
        val MIGRATIONS = emptyArray<Migration>()

        /**
         * Android storage. Uses the platform SQLite through [AndroidSQLiteDriver], which also
         * runs under Robolectric. iOS will build the same database class with its own driver
         * and file path (ADR-016).
         */
        fun build(context: Context, name: String? = FILE_NAME): KiraDatabase {
            val builder = if (name == null) {
                Room.inMemoryDatabaseBuilder(context, KiraDatabase::class.java)
            } else {
                Room.databaseBuilder(context, KiraDatabase::class.java, name)
            }
            return builder
                .setDriver(AndroidSQLiteDriver())
                .addMigrations(*MIGRATIONS)
                .addCallback(SeedWorkspaces)
                .build()
        }
    }
}

/**
 * Creates the four fixed workspaces. Runs on create and, idempotently, on every open, so
 * they exist even after a future migration rebuilds the table.
 */
internal object SeedWorkspaces : RoomDatabase.Callback() {
    override suspend fun onCreate(connection: SQLiteConnection) = seed(connection)
    override suspend fun onOpen(connection: SQLiteConnection) = seed(connection)

    fun seed(connection: SQLiteConnection) {
        WorkspaceKind.entries.forEachIndexed { position, kind ->
            connection.prepare("INSERT OR IGNORE INTO workspaces (id, kind, position) VALUES (?, ?, ?)").use { statement ->
                statement.bindText(1, kind.stableId.value)
                statement.bindText(2, kind.name)
                statement.bindLong(3, position.toLong())
                statement.step()
            }
        }
    }
}
