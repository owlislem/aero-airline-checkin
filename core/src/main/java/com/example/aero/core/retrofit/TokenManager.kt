package com.example.aero.core.retrofit

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "auth_prefs")

@Singleton
class TokenManager @Inject constructor(@ApplicationContext private val context: Context) {

    companion object {
        private val ACCESS_TOKEN = stringPreferencesKey("access_token")
        private val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        private val USER_ID = stringPreferencesKey("user_id")
        private val USER_NAME = stringPreferencesKey("user_name")
        private val USER_EMAIL = stringPreferencesKey("user_email")
    }

    suspend fun saveAuth(
        userId: String,
        name: String,
        email: String,
        accessToken: String,
        refreshToken: String
    ) {
        context.dataStore.edit { preferences ->
            preferences[ACCESS_TOKEN] = accessToken
            preferences[REFRESH_TOKEN] = refreshToken
            preferences[USER_ID] = userId
            preferences[USER_NAME] = name
            preferences[USER_EMAIL] = email
        }
    }

    fun getAccessTokenFlow(): Flow<String?> = context.dataStore.data.map { it[ACCESS_TOKEN] }

    suspend fun getAccessToken(): String? = getAccessTokenFlow().first()

    fun getRefreshTokenFlow(): Flow<String?> = context.dataStore.data.map { it[REFRESH_TOKEN] }

    suspend fun getRefreshToken(): String? = getRefreshTokenFlow().first()

    fun getUserIdFlow(): Flow<String?> = context.dataStore.data.map { it[USER_ID] }

    suspend fun getUserId(): String? = getUserIdFlow().first()

    fun getUserNameFlow(): Flow<String?> = context.dataStore.data.map { it[USER_NAME] }

    suspend fun saveAccessToken(token: String) {
        context.dataStore.edit { it[ACCESS_TOKEN] = token }
    }

    suspend fun clear() {
        context.dataStore.edit { it.clear() }
    }
}
