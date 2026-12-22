package com.example.campushub.data.prefs
import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking

private val Context.dataStore by preferencesDataStore(name = "campus_prefs")

class TokenStore(context: Context) {

    private val store = context.applicationContext.dataStore

    private val TOKEN = stringPreferencesKey("token")
    private val ROLE = stringPreferencesKey("role")
    private val NAME = stringPreferencesKey("name")

    val token: Flow<String?> = store.data.map { it[TOKEN] }
    val role: Flow<String?> = store.data.map { it[ROLE] }
    val name: Flow<String?> = store.data.map { it[NAME] }
    private val LAST_CHECK = stringPreferencesKey("last_check")

    val lastCheck: Flow<String?> = store.data.map { it[LAST_CHECK] }

    suspend fun saveLastCheck(iso: String) {
        store.edit { it[LAST_CHECK] = iso }
    }
    suspend fun save(token: String, role: String, name: String) {
        store.edit {
            it[TOKEN] = token
            it[ROLE] = role
            it[NAME] = name
        }
    }

    suspend fun clear() {
        store.edit { it.clear() }
    }

    // used by the OkHttp interceptor (it is not a suspend function)
    fun getTokenBlocking(): String? = runBlocking { token.first() }
}