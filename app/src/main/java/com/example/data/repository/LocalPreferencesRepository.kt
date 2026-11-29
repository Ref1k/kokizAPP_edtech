package com.example.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.KokizThemeMode
import com.example.data.model.LearningPaceMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.kokizDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "kokiz_preferences"
)

class LocalPreferencesRepository(private val context: Context) {

    private val kvkkConsentKey = booleanPreferencesKey("kvkk_ai_consent")
    private val analyticsCookiesKey = booleanPreferencesKey("analytics_cookies_consent")
    private val activeLocalMemberIdKey = stringPreferencesKey("active_local_member_id")
    private val guestUsedFeaturesKey = stringSetPreferencesKey("guest_used_features")
    private val themeModeKey = stringPreferencesKey("ui_theme_mode")
    private val notificationsEnabledKey = booleanPreferencesKey("notifications_enabled")
    private val reminderTimeKey = stringPreferencesKey("daily_reminder_time")
    private val guestAvatarPathKey = stringPreferencesKey("guest_avatar_path")
    private val learningPaceKey = stringPreferencesKey("eksiklerim_learning_pace")
    private val universityDepartmentKey = stringPreferencesKey("user_university_department")
    private val sinaptikBestScoresKey = stringPreferencesKey("sinaptik_best_scores_v1")
    private val seededFakeHoursCleanedKey = booleanPreferencesKey("seeded_fake_hours_cleaned_v1")

    val kvkkConsentFlow: Flow<Boolean> = context.kokizDataStore.data.map { prefs ->
        prefs[kvkkConsentKey] ?: true
    }

    val analyticsCookiesFlow: Flow<Boolean> = context.kokizDataStore.data.map { prefs ->
        prefs[analyticsCookiesKey] ?: false
    }

    val activeLocalMemberIdFlow: Flow<String?> = context.kokizDataStore.data.map { prefs ->
        prefs[activeLocalMemberIdKey]?.takeIf { it.isNotBlank() }
    }

    val guestUsedFeaturesFlow: Flow<Set<String>> = context.kokizDataStore.data.map { prefs ->
        prefs[guestUsedFeaturesKey] ?: emptySet()
    }

    val themeModeFlow: Flow<KokizThemeMode> = context.kokizDataStore.data.map { prefs ->
        KokizThemeMode.fromKey(prefs[themeModeKey])
    }

    val notificationsEnabledFlow: Flow<Boolean> = context.kokizDataStore.data.map { prefs ->
        prefs[notificationsEnabledKey] ?: false
    }

    val reminderTimeFlow: Flow<String> = context.kokizDataStore.data.map { prefs ->
        prefs[reminderTimeKey]?.takeIf { it.isNotBlank() } ?: "20:00"
    }

    val guestAvatarPathFlow: Flow<String?> = context.kokizDataStore.data.map { prefs ->
        prefs[guestAvatarPathKey]?.takeIf { it.isNotBlank() }
    }

    val learningPaceFlow: Flow<LearningPaceMode> = context.kokizDataStore.data.map { prefs ->
        LearningPaceMode.fromKey(prefs[learningPaceKey])
    }

    val universityDepartmentFlow: Flow<String> = context.kokizDataStore.data.map { prefs ->
        prefs[universityDepartmentKey]?.trim().orEmpty()
    }

    val sinaptikSubjectBestScoresFlow: Flow<Map<String, Int>> = context.kokizDataStore.data.map { prefs ->
        decodeScoreMap(prefs[sinaptikBestScoresKey])
    }

    suspend fun setKvkkConsent(enabled: Boolean) {
        context.kokizDataStore.edit { prefs ->
            prefs[kvkkConsentKey] = enabled
        }
    }

    suspend fun setAnalyticsCookies(enabled: Boolean) {
        context.kokizDataStore.edit { prefs ->
            prefs[analyticsCookiesKey] = enabled
        }
    }

    suspend fun setThemeMode(mode: KokizThemeMode) {
        context.kokizDataStore.edit { prefs ->
            prefs[themeModeKey] = mode.key
        }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.kokizDataStore.edit { prefs ->
            prefs[notificationsEnabledKey] = enabled
        }
    }

    suspend fun setReminderTime(time: String) {
        context.kokizDataStore.edit { prefs ->
            prefs[reminderTimeKey] = time
        }
    }

    suspend fun setGuestAvatarPath(path: String?) {
        context.kokizDataStore.edit { prefs ->
            if (path.isNullOrBlank()) {
                prefs.remove(guestAvatarPathKey)
            } else {
                prefs[guestAvatarPathKey] = path
            }
        }
    }

    suspend fun setLearningPace(mode: LearningPaceMode) {
        context.kokizDataStore.edit { prefs ->
            prefs[learningPaceKey] = mode.key
        }
    }

    suspend fun setUniversityDepartment(department: String) {
        context.kokizDataStore.edit { prefs ->
            val cleaned = department.trim().take(80)
            if (cleaned.isEmpty()) {
                prefs.remove(universityDepartmentKey)
            } else {
                prefs[universityDepartmentKey] = cleaned
            }
        }
    }

    suspend fun recordSinaptikSubjectScore(levelKey: String, subject: String, score: Int) {
        if (score <= 0) return
        val compositeKey = "${levelKey.lowercase()}|${subject.trim()}"
        context.kokizDataStore.edit { prefs ->
            val current = decodeScoreMap(prefs[sinaptikBestScoresKey]).toMutableMap()
            val prev = current[compositeKey] ?: 0
            if (score > prev) {
                current[compositeKey] = score
                prefs[sinaptikBestScoresKey] = encodeScoreMap(current)
            }
        }
    }

    suspend fun clearSinaptikScores() {
        context.kokizDataStore.edit { prefs ->
            prefs.remove(sinaptikBestScoresKey)
        }
    }

    suspend fun setActiveLocalMemberId(memberId: String?) {
        context.kokizDataStore.edit { prefs ->
            if (memberId.isNullOrBlank()) {
                prefs.remove(activeLocalMemberIdKey)
            } else {
                prefs[activeLocalMemberIdKey] = memberId
            }
        }
    }

    suspend fun markGuestFeatureUsed(featureKey: String) {
        context.kokizDataStore.edit { prefs ->
            val current = prefs[guestUsedFeaturesKey] ?: emptySet()
            prefs[guestUsedFeaturesKey] = current + featureKey
        }
    }

    suspend fun resetGuestTrials() {
        context.kokizDataStore.edit { prefs ->
            prefs.remove(guestUsedFeaturesKey)
        }
    }

    suspend fun isSeededFakeHoursCleaned(): Boolean =
        context.kokizDataStore.data.map { prefs ->
            prefs[seededFakeHoursCleanedKey] ?: false
        }.first()

    suspend fun markSeededFakeHoursCleaned() {
        context.kokizDataStore.edit { prefs ->
            prefs[seededFakeHoursCleanedKey] = true
        }
    }

    private fun decodeScoreMap(raw: String?): Map<String, Int> {
        if (raw.isNullOrBlank()) return emptyMap()
        return raw.split(";;")
            .mapNotNull { entry ->
                val idx = entry.lastIndexOf("::")
                if (idx <= 0) return@mapNotNull null
                val key = entry.substring(0, idx)
                val value = entry.substring(idx + 2).toIntOrNull() ?: return@mapNotNull null
                key to value
            }
            .toMap()
    }

    private fun encodeScoreMap(map: Map<String, Int>): String {
        return map.entries.joinToString(";;") { (k, v) ->
            "${k.replace(";;", " ").replace("::", " ")}::$v"
        }
    }
}
