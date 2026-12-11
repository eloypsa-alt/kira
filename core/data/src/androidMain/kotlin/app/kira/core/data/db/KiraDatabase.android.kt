package app.kira.core.data.db

import android.content.Context
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver

/**
 * Android storage: the platform SQLite through [AndroidSQLiteDriver] (also runs under
 * Robolectric), in context.getDatabasePath("kira.db"), the same file as before 2A-bis.
 * A null [name] gives an in-memory database for tests.
 */
fun KiraDatabase.Companion.build(context: Context, name: String? = FILE_NAME): KiraDatabase {
    val builder = if (name == null) {
        Room.inMemoryDatabaseBuilder(context, KiraDatabase::class.java)
    } else {
        Room.databaseBuilder(context, KiraDatabase::class.java, name)
    }
    return builder.buildKira(AndroidSQLiteDriver())
}
