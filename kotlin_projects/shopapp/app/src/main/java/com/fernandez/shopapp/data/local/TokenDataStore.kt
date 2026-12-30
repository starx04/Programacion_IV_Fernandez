package com.fernandez.shopapp.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "shop_session")

/** Guarda los tokens JWT y los datos básicos del usuario para mantener la sesión entre aperturas. */
@Singleton
class TokenDataStore @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private companion object {
        val KEY_ACCESS = stringPreferencesKey("access_token")
        val KEY_REFRESH = stringPreferencesKey("refresh_token")
        val KEY_USER_ID = intPreferencesKey("user_id")
        val KEY_USERNAME = stringPreferencesKey("username")
        val KEY_EMAIL = stringPreferencesKey("email")
        val KEY_IS_STAFF = booleanPreferencesKey("is_staff")
    }

    data class UserSnapshot(
        val id: Int,
        val username: String,
        val email: String,
        val isStaff: Boolean,
    )

    // ── Lecturas ───────────────────────────────────────────────
    val accessToken: Flow<String?> = context.dataStore.data.map { it[KEY_ACCESS] }
    val refreshToken: Flow<String?> = context.dataStore.data.map { it[KEY_REFRESH] }
    val isLoggedIn: Flow<Boolean> = accessToken.map { !it.isNullOrBlank() }
    val isStaff: Flow<Boolean> = context.dataStore.data.map { it[KEY_IS_STAFF] == true }

    val userSnapshot: Flow<UserSnapshot?> = context.dataStore.data.map { prefs ->
        val id = prefs[KEY_USER_ID] ?: return@map null
        UserSnapshot(
            id = id,
            username = prefs[KEY_USERNAME].orEmpty(),
            email = prefs[KEY_EMAIL].orEmpty(),
            isStaff = prefs[KEY_IS_STAFF] == true,
        )
    }

    suspend fun getAccessToken(): String? = accessToken.first()
    suspend fun getRefreshToken(): String? = refreshToken.first()

    // ── Escrituras ─────────────────────────────────────────────
    suspend fun saveTokens(access: String, refresh: String) {
        context.dataStore.edit {
            it[KEY_ACCESS] = access
            it[KEY_REFRESH] = refresh
        }
    }

    suspend fun saveAccessToken(access: String) {
        context.dataStore.edit { it[KEY_ACCESS] = access }
    }

    suspend fun saveUser(id: Int, username: String, email: String, isStaff: Boolean) {
        context.dataStore.edit {
            it[KEY_USER_ID] = id
            it[KEY_USERNAME] = username
            it[KEY_EMAIL] = email
            it[KEY_IS_STAFF] = isStaff
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { it.clear() }
    }
}
