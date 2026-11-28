package com.example.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.i18n.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "chinatown_prefs")

class UserPreferencesStore(private val context: Context) {

    companion object {
        private val KEY_DISPLAY_NAME = stringPreferencesKey("display_name")
        private val KEY_AVATAR_ID = intPreferencesKey("avatar_id")
        private val KEY_LANGUAGE = stringPreferencesKey("app_language")
        private val KEY_TUTORIAL_COMPLETED = booleanPreferencesKey("tutorial_completed")
        private val KEY_SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
    }

    val displayName: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[KEY_DISPLAY_NAME] ?: "Mott St. Trader"
    }

    val avatarId: Flow<Int> = context.dataStore.data.map { prefs ->
        (prefs[KEY_AVATAR_ID] ?: 0).coerceIn(0, 29)
    }

    val appLanguage: Flow<AppLanguage> = context.dataStore.data.map { prefs ->
        AppLanguage.fromKey(prefs[KEY_LANGUAGE])
    }

    val tutorialCompleted: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_TUTORIAL_COMPLETED] ?: false
    }

    val soundEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_SOUND_ENABLED] ?: true
    }

    suspend fun saveDisplayName(name: String) {
        val clean = name.trim().take(24)
        if (clean.isNotEmpty()) {
            context.dataStore.edit { prefs ->
                prefs[KEY_DISPLAY_NAME] = clean
            }
        }
    }

    suspend fun saveAvatarId(avatarId: Int) {
        context.dataStore.edit { prefs ->
            prefs[KEY_AVATAR_ID] = avatarId.coerceIn(0, 29)
        }
    }

    suspend fun saveLanguage(language: AppLanguage) {
        context.dataStore.edit { prefs ->
            prefs[KEY_LANGUAGE] = language.storageKey
        }
    }

    suspend fun setTutorialCompleted(completed: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[KEY_TUTORIAL_COMPLETED] = completed
        }
    }

    suspend fun saveSoundEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[KEY_SOUND_ENABLED] = enabled
        }
    }
}
