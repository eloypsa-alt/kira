package app.kira.core.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import app.kira.core.domain.model.AnimationMode
import app.kira.core.domain.model.KiraPreferences
import app.kira.core.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

/** User preferences in a Preferences DataStore file (`kira_preferences.preferences_pb`). */
class DataStorePreferencesRepository(
    private val dataStore: DataStore<Preferences>,
) : PreferencesRepository {

    override fun observePreferences(): Flow<KiraPreferences> = dataStore.data
        // A corrupt or unreadable file must not crash the app: fall back to defaults.
        .catch { error -> if (error is IOException) emit(emptyPreferences()) else throw error }
        .map { prefs ->
            KiraPreferences(
                animationMode = prefs[Keys.AnimationMode]
                    ?.let { stored -> AnimationMode.entries.firstOrNull { it.name == stored } }
                    ?: AnimationMode.System,
            )
        }

    override suspend fun setAnimationMode(mode: AnimationMode) {
        dataStore.edit { it[Keys.AnimationMode] = mode.name }
    }

    private object Keys {
        val AnimationMode = stringPreferencesKey("animation_mode")
    }

    companion object {
        const val FILE_NAME = "kira_preferences"
    }
}
