package app.kira.core.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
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
        val MIGRATIONS = emptyArray<androidx.room.migration.Migration>()

        fun build(context: Context, name: String? = FILE_NAME): KiraDatabase {
            val builder = if (name == null) {
                Room.inMemoryDatabaseBuilder(context, KiraDatabase::class.java)
            } else {
                Room.databaseBuilder(context, KiraDatabase::class.java, name)
            }
            return builder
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
    override fun onCreate(db: SupportSQLiteDatabase) = seed(db)
    override fun onOpen(db: SupportSQLiteDatabase) = seed(db)

    fun seed(db: SupportSQLiteDatabase) {
        WorkspaceKind.entries.forEachIndexed { position, kind ->
            db.execSQL(
                "INSERT OR IGNORE INTO workspaces (id, kind, position) VALUES (?, ?, ?)",
                arrayOf<Any>(kind.stableId.value, kind.name, position),
            )
        }
    }
}
