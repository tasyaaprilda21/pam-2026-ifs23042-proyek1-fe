package org.delcom.pam_2026_ifs23042_proyek1_fe.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "wisata_pref")

class AuthTokenPref(private val context: Context) {

    companion object {
        val AUTH_TOKEN = stringPreferencesKey("auth_token")
        val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
    }

    val authToken: Flow<String> = context.dataStore.data
        .map { preferences ->
            preferences[AUTH_TOKEN] ?: ""
        }

    val refreshToken: Flow<String> = context.dataStore.data
        .map { preferences ->
            preferences[REFRESH_TOKEN] ?: ""
        }

    suspend fun saveAuthToken(authToken: String, refreshToken: String) {
        context.dataStore.edit { preferences ->
            preferences[AUTH_TOKEN] = authToken
            preferences[REFRESH_TOKEN] = refreshToken
        }
    }

    suspend fun clearAuthToken() {
        context.dataStore.edit { preferences ->
            preferences.remove(AUTH_TOKEN)
            preferences.remove(REFRESH_TOKEN)
        }
    }
}