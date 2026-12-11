package app.kira.core.domain.usecase

import app.kira.core.domain.model.Workspace
import app.kira.core.domain.repository.WorkspaceRepository
import kotlinx.coroutines.flow.Flow

class ObserveWorkspacesUseCase(private val repository: WorkspaceRepository) {
    operator fun invoke(): Flow<List<Workspace>> = repository.observeWorkspaces()
}
