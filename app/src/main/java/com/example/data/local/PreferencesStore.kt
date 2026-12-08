package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppAccentPalette
import com.example.data.model.GdprConsent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.droidHubPrefs: DataStore<Preferences> by preferencesDataStore(name = "droidhub_prefs")

class PreferencesStore(private val context: Context) {

    private object Keys {
        val DARK_MODE = booleanPreferencesKey("dark_mode_enabled")
        val ACCENT_PALETTE = stringPreferencesKey("accent_palette")
        val GDPR_CONSENT = stringPreferencesKey("gdpr_consent")
        val LAST_SYNC_MS = longPreferencesKey("last_sync_epoch_ms")
    }

    // Default to crisp Light Mode
    val isDarkMode: Flow<Boolean> = context.droidHubPrefs.data.map { prefs ->
        prefs[Keys.DARK_MODE] ?: false
    }

    val accentPalette: Flow<AppAccentPalette> = context.droidHubPrefs.data.map { prefs ->
        AppAccentPalette.fromKey(prefs[Keys.ACCENT_PALETTE])
    }

    val gdprConsent: Flow<GdprConsent> = context.droidHubPrefs.data.map { prefs ->
        GdprConsent.fromValue(prefs[Keys.GDPR_CONSENT])
    }

    val lastSyncEpochMs: Flow<Long> = context.droidHubPrefs.data.map { prefs ->
        prefs[Keys.LAST_SYNC_MS] ?: 0L
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.droidHubPrefs.edit { it[Keys.DARK_MODE] = enabled }
    }

    suspend fun setAccentPalette(palette: AppAccentPalette) {
        context.droidHubPrefs.edit { it[Keys.ACCENT_PALETTE] = palette.storageKey }
    }

    suspend fun setGdprConsent(consent: GdprConsent) {
        context.droidHubPrefs.edit { it[Keys.GDPR_CONSENT] = consent.storageValue }
    }

    suspend fun setLastSyncEpochMs(epochMs: Long) {
        context.droidHubPrefs.edit { it[Keys.LAST_SYNC_MS] = epochMs }
    }
}
