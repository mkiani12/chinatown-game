package com.example.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.game.achievements.LocalAchievementState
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

        // Local Achievement Tracker keys
        private val KEY_ACHIEVEMENTS_UNLOCKED = stringSetPreferencesKey("achievements_unlocked_ids")
        private val KEY_ACHIEVEMENTS_TIMESTAMPS = stringPreferencesKey("achievements_timestamps")
        private val KEY_STATS_MATCHES = intPreferencesKey("stats_matches_completed")
        private val KEY_STATS_WINS = intPreferencesKey("stats_total_wins")
        private val KEY_STATS_DEALS = intPreferencesKey("stats_total_deals")
        private val KEY_STATS_CASH_SPENT = intPreferencesKey("stats_total_cash_spent")
        private val KEY_STATS_MONOPOLIES = intPreferencesKey("stats_total_monopolies")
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

    val achievementState: Flow<LocalAchievementState> = context.dataStore.data.map { prefs ->
        val rawTimestamps = prefs[KEY_ACHIEVEMENTS_TIMESTAMPS].orEmpty()
        val parsedTimestamps = rawTimestamps
            .split(";")
            .mapNotNull { entry ->
                val parts = entry.split("=")
                if (parts.size == 2) {
                    val ts = parts[1].toLongOrNull() ?: return@mapNotNull null
                    parts[0] to ts
                } else null
            }
            .toMap()

        LocalAchievementState(
            unlockedIds = prefs[KEY_ACHIEVEMENTS_UNLOCKED] ?: emptySet(),
            unlockedAtEpochMs = parsedTimestamps,
            matchesCompleted = prefs[KEY_STATS_MATCHES] ?: 0,
            totalWins = prefs[KEY_STATS_WINS] ?: 0,
            totalDealsClosed = prefs[KEY_STATS_DEALS] ?: 0,
            totalCashSpent = prefs[KEY_STATS_CASH_SPENT] ?: 0,
            totalMonopoliesBuilt = prefs[KEY_STATS_MONOPOLIES] ?: 0,
        )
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

    suspend fun saveAchievementState(state: LocalAchievementState) {
        val encodedTimestamps = state.unlockedAtEpochMs.entries
            .joinToString(";") { (k, v) -> "$k=$v" }
        context.dataStore.edit { prefs ->
            prefs[KEY_ACHIEVEMENTS_UNLOCKED] = state.unlockedIds
            prefs[KEY_ACHIEVEMENTS_TIMESTAMPS] = encodedTimestamps
            prefs[KEY_STATS_MATCHES] = state.matchesCompleted
            prefs[KEY_STATS_WINS] = state.totalWins
            prefs[KEY_STATS_DEALS] = state.totalDealsClosed
            prefs[KEY_STATS_CASH_SPENT] = state.totalCashSpent
            prefs[KEY_STATS_MONOPOLIES] = state.totalMonopoliesBuilt
        }
    }
}
