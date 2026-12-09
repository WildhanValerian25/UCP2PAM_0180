package com.example.ucp2pam_0180.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "session_ternakku")

/**
 * Menyimpan token JWT & username di DataStore agar user tetap login
 * walaupun aplikasi ditutup.
 */
class TokenManager(context: Context) {

    private val dataStore = context.applicationContext.dataStore

    val token: Flow<String?> = dataStore.data.map { it[TOKEN_KEY] }
    val username: Flow<String?> = dataStore.data.map { it[USERNAME_KEY] }

    suspend fun saveSession(token: String, username: String) {
        dataStore.edit {
            it[TOKEN_KEY] = token
            it[USERNAME_KEY] = username
        }
    }

    suspend fun clearSession() {
        dataStore.edit { it.clear() }
    }

    companion object {
        private val TOKEN_KEY = stringPreferencesKey("token")
        private val USERNAME_KEY = stringPreferencesKey("username")
    }
}
