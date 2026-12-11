package app.kira.core.domain.usecase

import app.kira.core.domain.model.AnimationMode
import app.kira.core.domain.model.KiraPreferences
import app.kira.core.domain.model.RecentItem
import app.kira.core.domain.repository.PreferencesRepository
import app.kira.core.domain.repository.RecentActivityRepository
import kotlinx.coroutines.flow.Flow

class ObserveRecentActivityUseCase(private val repository: RecentActivityRepository) {
    operator fun invoke(limit: Int = 8): Flow<List<RecentItem>> = repository.observeRecent(limit)
}

class ObservePreferencesUseCase(private val repository: PreferencesRepository) {
    operator fun invoke(): Flow<KiraPreferences> = repository.observePreferences()
}

class SetAnimationModeUseCase(private val repository: PreferencesRepository) {
    suspend operator fun invoke(mode: AnimationMode) = repository.setAnimationMode(mode)
}
