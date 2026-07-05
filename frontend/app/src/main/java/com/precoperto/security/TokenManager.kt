package com.precoperto.security

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "auth_prefs")

class TokenManager(private val context: Context) {

    companion object {
        private val TOKEN_KEY = stringPreferencesKey("jwt_token")
        private val NOME_KEY  = stringPreferencesKey("user_nome")
        private val EMAIL_KEY = stringPreferencesKey("user_email")
    }

    suspend fun salvarToken(token: String, nome: String, email: String) {
        context.dataStore.edit { prefs ->
            prefs[TOKEN_KEY] = token
            prefs[NOME_KEY]  = nome
            prefs[EMAIL_KEY] = email
        }
    }

    suspend fun getToken(): String? =
        context.dataStore.data.map { it[TOKEN_KEY] }.firstOrNull()

    // Versão síncrona usada no interceptor do OkHttp
    fun getTokenSync(): String? = runBlocking { getToken() }

    suspend fun getNome(): String? =
        context.dataStore.data.map { it[NOME_KEY] }.firstOrNull()

    suspend fun getEmail(): String? =
        context.dataStore.data.map { it[EMAIL_KEY] }.firstOrNull()

    suspend fun isLogado(): Boolean = getToken() != null

    suspend fun logout() {
        context.dataStore.edit { it.clear() }
    }
}
