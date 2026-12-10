package app.kira.core.data

import app.kira.core.data.db.ProjectEntity
import app.kira.core.data.db.SubjectEntity
import app.kira.core.data.db.toDomain
import app.kira.core.data.db.toEntity
import app.kira.core.domain.model.ColorTag
import app.kira.core.domain.model.ProjectStatus
import org.junit.Assert.assertEquals
import org.junit.Test

class MappersTest {
    @Test
    fun unknownEnumValuesFallBackInsteadOfCrashing() {
        val subject = SubjectEntity("s", "sem", "X", null, "Ultraviolet", null, 1, 1).toDomain()
        assertEquals(ColorTag.Yellow, subject.color)
        val project = ProjectEntity("p", "w", "X", "", "Cancelled", "Sky", null, null, 1, 1).toDomain()
        assertEquals(ProjectStatus.Active, project.status)
        assertEquals(ColorTag.Sky, project.color)
    }

    @Test
    fun entitiesRoundTrip() {
        val entity = ProjectEntity("p", "w", "Tesis", "d", "Done", "Lilac", 20_000, 5, 1, 2)
        assertEquals(entity, entity.toDomain().toEntity())
    }
}
