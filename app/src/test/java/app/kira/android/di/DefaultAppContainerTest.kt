package app.kira.android.di

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.kira.core.domain.common.SaveResult
import app.kira.core.domain.model.AnimationMode
import app.kira.core.domain.model.WorkspaceKind
import app.kira.core.domain.usecase.ProjectDraft
import app.kira.core.domain.usecase.SemesterDraft
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** The container wires use cases to the real repositories (end to end, in memory). */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class DefaultAppContainerTest {
    @get:Rule
    val tmp = TemporaryFolder()

    @Test
    fun useCasesReachTheSameStorage() = runTest {
        val (container, data) = testAppContainer(ApplicationProvider.getApplicationContext<Context>(), tmp.root)

        assertEquals(WorkspaceKind.entries, container.observeWorkspaces().first().map { it.kind })

        val saved = container.saveSemester(SemesterDraft(name = "2027 Otoño")) as SaveResult.Saved
        assertEquals("test-id-1", saved.value.id.value)
        assertEquals(listOf(saved.value), container.observeSemesters().first())

        container.saveProject(ProjectDraft(workspaceId = WorkspaceKind.Ideas.stableId, name = "Podcast"))
        assertEquals(setOf("Podcast", "2027 Otoño"), container.observeRecentActivity().first().map { it.title }.toSet())

        container.setAnimationMode(AnimationMode.On)
        assertEquals(AnimationMode.On, container.observePreferences().first().animationMode)
        data.close()
    }
}
