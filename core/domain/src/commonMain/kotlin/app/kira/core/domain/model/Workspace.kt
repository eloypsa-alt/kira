package app.kira.core.domain.model

/** The four fixed workspaces of the master spec (section 4). Users cannot create more. */
enum class WorkspaceKind(val stableId: WorkspaceId) {
    Academic(WorkspaceId("workspace-academic")),
    Personal(WorkspaceId("workspace-personal")),
    Projects(WorkspaceId("workspace-projects")),
    Ideas(WorkspaceId("workspace-ideas")),
    ;

    companion object {
        fun fromId(id: WorkspaceId): WorkspaceKind? = entries.firstOrNull { it.stableId == id }
    }
}

data class Workspace(
    val id: WorkspaceId,
    val kind: WorkspaceKind,
    val position: Int,
)
