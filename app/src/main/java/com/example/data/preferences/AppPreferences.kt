package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.CurrencyOption
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.shiftLogDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "shiftlog_settings"
)

enum class ThemeMode(val code: String, val label: String) {
    DARK("dark", "Obsidian Dark"),
    LIGHT("light", "Titanium Light"),
    SYSTEM("system", "System");

    companion object {
        fun fromCode(code: String?): ThemeMode {
            return entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: DARK
        }
    }
}

/**
 * Ensemble character-inspired visual atmospheres for SHIFTLOG — DOOMSDAY CINEMATIC EDITION.
 * Each realm adapts the cinematic lighting field, Liquid Glass rim reflections,
 * chart palette, and Kirby Krackle plasma aura across the entire application.
 */
enum class DoomsdayRealm(
    val code: String,
    val title: String,
    val shortLabel: String,
    val inspiration: String,
) {
    DOOM(
        code = "doom",
        title = "Latveria Sovereign",
        shortLabel = "Doom",
        inspiration = "Doctor Doom • Arcane Emerald & Forged Titanium",
    ),
    STORM(
        code = "storm",
        title = "Bifrost Tempest",
        shortLabel = "Thor",
        inspiration = "Thor • Storm Lightning Cyan & Asgardian Gold",
    ),
    VANGUARD(
        code = "vanguard",
        title = "Tactical Vanguard",
        shortLabel = "Vanguard",
        inspiration = "Steve, Sam, Bucky & Yelena • Cobalt & Vibranium",
    ),
    FANTASTIC(
        code = "fantastic",
        title = "Baxter Cosmic",
        shortLabel = "Fantastic 4",
        inspiration = "Fantastic Four • Astral Plasma & Solar Nova",
    ),
    MUTANT(
        code = "mutant",
        title = "Cerebro Dominion",
        shortLabel = "X-Men",
        inspiration = "Magneto, Cyclops, Prof. X & Mystique • Violet & Ruby",
    );

    companion object {
        fun fromCode(code: String?): DoomsdayRealm {
            return entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: DOOM
        }
    }
}

enum class KrackleIntensity(val code: String, val label: String) {
    FULL("full", "Full"),
    SUBTLE("subtle", "Subtle"),
    OFF("off", "Off");

    companion object {
        fun fromCode(code: String?): KrackleIntensity {
            return entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: FULL
        }
    }
}

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val doomsdayRealm: DoomsdayRealm = DoomsdayRealm.DOOM,
    val krackleIntensity: KrackleIntensity = KrackleIntensity.FULL,
    val currency: CurrencyOption = CurrencyOption.INR,
    val hasUndoRestoreSnapshot: Boolean = false,
)

class AppPreferencesRepository(private val context: Context) {

    private object Keys {
        val IS_DARK_THEME_LEGACY = booleanPreferencesKey("is_dark_theme")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DOOMSDAY_REALM = stringPreferencesKey("doomsday_realm")
        val KRACKLE_INTENSITY = stringPreferencesKey("krackle_intensity")
        val CURRENCY_CODE = stringPreferencesKey("currency_code")
        val UNDO_RESTORE_JSON = stringPreferencesKey("undo_restore_json")
    }

    val preferences: Flow<UserPreferences> = context.shiftLogDataStore.data.map { prefs ->
        val mode = prefs[Keys.THEME_MODE]?.let { ThemeMode.fromCode(it) }
            ?: prefs[Keys.IS_DARK_THEME_LEGACY]?.let { if (it) ThemeMode.DARK else ThemeMode.LIGHT }
            ?: ThemeMode.DARK
        UserPreferences(
            themeMode = mode,
            doomsdayRealm = DoomsdayRealm.fromCode(prefs[Keys.DOOMSDAY_REALM]),
            krackleIntensity = KrackleIntensity.fromCode(prefs[Keys.KRACKLE_INTENSITY]),
            currency = CurrencyOption.fromCode(prefs[Keys.CURRENCY_CODE]),
            hasUndoRestoreSnapshot = !prefs[Keys.UNDO_RESTORE_JSON].isNullOrBlank(),
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.shiftLogDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.code
        }
    }

    suspend fun setDoomsdayRealm(realm: DoomsdayRealm) {
        context.shiftLogDataStore.edit { prefs ->
            prefs[Keys.DOOMSDAY_REALM] = realm.code
        }
    }

    suspend fun setKrackleIntensity(intensity: KrackleIntensity) {
        context.shiftLogDataStore.edit { prefs ->
            prefs[Keys.KRACKLE_INTENSITY] = intensity.code
        }
    }

    suspend fun setCurrency(currency: CurrencyOption) {
        context.shiftLogDataStore.edit { prefs ->
            prefs[Keys.CURRENCY_CODE] = currency.code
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
