package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.BuildConfig
import com.example.domain.CurrencyOption
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.shiftLogDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "shiftlog_settings"
)

enum class ThemeMode(val code: String, val label: String) {
    LIGHT("light", "Light"),
    DARK("dark", "Dark"),
    SYSTEM("system", "System");

    companion object {
        fun fromCode(code: String?): ThemeMode {
            return entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: LIGHT
        }
    }
}

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.LIGHT,
    val currency: CurrencyOption = CurrencyOption.INR,
    val hasUndoRestoreSnapshot: Boolean = false,
    val autoCheckUpdates: Boolean = true,
    val autoDownloadUpdates: Boolean = false,
    val lastUpdateCheckMillis: Long = 0L,
    val skippedVersionCode: Int = 0,
    val githubUpdateRepo: String = BuildConfig.GITHUB_UPDATE_REPO,
)

class AppPreferencesRepository(private val context: Context) {

    private object Keys {
        val IS_DARK_THEME_LEGACY = booleanPreferencesKey("is_dark_theme")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val CURRENCY_CODE = stringPreferencesKey("currency_code")
        val UNDO_RESTORE_JSON = stringPreferencesKey("undo_restore_json")
        val AUTO_CHECK_UPDATES = booleanPreferencesKey("auto_check_updates")
        val AUTO_DOWNLOAD_UPDATES = booleanPreferencesKey("auto_download_updates")
        val LAST_UPDATE_CHECK_MILLIS = longPreferencesKey("last_update_check_millis")
        val SKIPPED_VERSION_CODE = intPreferencesKey("skipped_version_code")
        val GITHUB_UPDATE_REPO = stringPreferencesKey("github_update_repo")
    }

    val preferences: Flow<UserPreferences> = context.shiftLogDataStore.data.map { prefs ->
        val mode = prefs[Keys.THEME_MODE]?.let { ThemeMode.fromCode(it) }
            ?: prefs[Keys.IS_DARK_THEME_LEGACY]?.let { if (it) ThemeMode.DARK else ThemeMode.LIGHT }
            ?: ThemeMode.LIGHT
        val configuredRepo = prefs[Keys.GITHUB_UPDATE_REPO]?.trim()
            ?.takeIf { it.isNotEmpty() }
            ?: BuildConfig.GITHUB_UPDATE_REPO
        UserPreferences(
            themeMode = mode,
            currency = CurrencyOption.fromCode(prefs[Keys.CURRENCY_CODE]),
            hasUndoRestoreSnapshot = !prefs[Keys.UNDO_RESTORE_JSON].isNullOrBlank(),
            autoCheckUpdates = prefs[Keys.AUTO_CHECK_UPDATES] ?: true,
            autoDownloadUpdates = prefs[Keys.AUTO_DOWNLOAD_UPDATES] ?: false,
            lastUpdateCheckMillis = prefs[Keys.LAST_UPDATE_CHECK_MILLIS] ?: 0L,
            skippedVersionCode = prefs[Keys.SKIPPED_VERSION_CODE] ?: 0,
            githubUpdateRepo = configuredRepo,
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.shiftLogDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.code
        }
    }

    suspend fun setCurrency(currency: CurrencyOption) {
        context.shiftLogDataStore.edit { prefs ->
            prefs[Keys.CURRENCY_CODE] = currency.code
        }
    }

    suspend fun setAutoCheckUpdates(enabled: Boolean) {
        context.shiftLogDataStore.edit { prefs ->
            prefs[Keys.AUTO_CHECK_UPDATES] = enabled
        }
    }

    suspend fun setAutoDownloadUpdates(enabled: Boolean) {
        context.shiftLogDataStore.edit { prefs ->
            prefs[Keys.AUTO_DOWNLOAD_UPDATES] = enabled
        }
    }

    suspend fun setLastUpdateCheckMillis(timestampMillis: Long) {
        context.shiftLogDataStore.edit { prefs ->
            prefs[Keys.LAST_UPDATE_CHECK_MILLIS] = timestampMillis
        }
    }

    suspend fun setSkippedVersionCode(versionCode: Int) {
        context.shiftLogDataStore.edit { prefs ->
            prefs[Keys.SKIPPED_VERSION_CODE] = versionCode
        }
    }

    suspend fun setGitHubUpdateRepo(repoSlug: String) {
        context.shiftLogDataStore.edit { prefs ->
            val trimmed = repoSlug.trim()
            if (trimmed.isEmpty()) {
                prefs.remove(Keys.GITHUB_UPDATE_REPO)
            } else {
                prefs[Keys.GITHUB_UPDATE_REPO] = trimmed
            }
        }
    }

    suspend fun saveUndoSnapshot(json: String) {
        context.shiftLogDataStore.edit { prefs ->
            prefs[Keys.UNDO_RESTORE_JSON] = json
        }
    }

    suspend fun getUndoSnapshot(): String? {
        return context.shiftLogDataStore.data.first()[Keys.UNDO_RESTORE_JSON]
    }

    suspend fun clearUndoSnapshot() {
        context.shiftLogDataStore.edit { prefs ->
            prefs.remove(Keys.UNDO_RESTORE_JSON)
        }
    }
}
