package app.kira.core.data

import app.kira.core.data.db.KiraDatabase
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * The Room schema of the current version must be exported (and committed) under
 * core/data/schemas: it is the reference every future migration is tested against.
 */
class SchemaExportTest {
    @Test
    fun currentSchemaIsExportedWithAllTablesAndRestrictKeys() {
        val file = File("schemas/app.kira.core.data.db.KiraDatabase/${KiraDatabase.VERSION}.json")
        assertTrue("Missing exported schema at ${file.absolutePath}", file.exists())
        val json = file.readText()
        listOf("workspaces", "semesters", "subjects", "projects").forEach { table ->
            assertTrue("Table $table not in schema", json.contains("\"tableName\": \"$table\""))
        }
        assertTrue("Foreign keys must be RESTRICT", json.contains("\"onDelete\": \"RESTRICT\""))
        println("KIRA_SCHEMA_BEGIN")
        println(json)
        println("KIRA_SCHEMA_END")
    }
}
