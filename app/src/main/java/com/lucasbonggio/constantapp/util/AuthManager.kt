package com.lucasbonggio.constantapp.util

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_prefs")
class AuthManager(private val context: Context) {

    companion object {
        private val TOKEN_KEY = stringPreferencesKey("jwt_token")
    }

    suspend fun saveToken(token: String){
        context.dataStore.edit{ prefs ->
            prefs[TOKEN_KEY] = token
        }
    }

    suspend fun getToken(): String? = context.dataStore.data
        .map { prefs -> prefs[TOKEN_KEY] }
        .first()

    suspend fun hasToken(): Boolean = getToken() != null

    suspend fun clearToken(){
        context.dataStore.edit { it.clear()  }
    }
}