package app.kira.android.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TopLevelDestinationTest {

    @Test
    fun `primary bar has the five tabs in the order of the master spec`() {
        assertEquals(
            listOf("Home", "Keep", "Calendar", "Plan", "Nucleo"),
            TopLevelDestination.entries.map { it.name },
        )
    }

    @Test
    fun `every tab has a distinct route type`() {
        val routes = TopLevelDestination.entries.map { it.routeClass }
        assertEquals(routes.size, routes.toSet().size)
        TopLevelDestination.entries.forEach { assertTrue(it.routeClass.isInstance(it.route)) }
    }

    @Test
    fun `there are four workspaces and four tools`() {
        assertEquals(listOf("Academic", "Personal", "Projects", "Ideas"), WorkspaceKind.entries.map { it.name })
        assertEquals(listOf("Inbox", "Alert", "Focus", "Progress"), ToolKind.entries.map { it.name })
    }
}
