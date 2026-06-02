package com.example.aero.auth.repository

import com.example.aero.auth.entity.AuthResponse
import com.example.aero.auth.entity.GoogleSignInRequest
import com.example.aero.auth.entity.LoginRequest
import com.example.aero.auth.entity.RegistrationRequest
import com.example.aero.auth.retrofit.AuthApi
import com.example.aero.core.retrofit.TokenManager
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow

@Singleton
class AuthRepository @Inject constructor(
    private val api: AuthApi,
    private val tokenManager: TokenManager
) {
    val currentUserId: Flow<String?> = tokenManager.getUserIdFlow()
    val currentUserName: Flow<String?> = tokenManager.getUserNameFlow()

    suspend fun register(
        name: String,
        email: String,
        phone: String,
        password: String,
        fcmToken: String? = null
    ): AuthResponse {
        val response = api.register(RegistrationRequest(name, email, phone, password, fcmToken))
        tokenManager.saveAuth(response.userId, response.name, response.email, response.accessToken, response.refreshToken)
        return response
    }

    suspend fun login(email: String, password: String, fcmToken: String? = null): AuthResponse {
        val response = api.login(LoginRequest(email, password, fcmToken))
        tokenManager.saveAuth(response.userId, response.name, response.email, response.accessToken, response.refreshToken)
        return response
    }

    suspend fun googleSignIn(idToken: String, fcmToken: String? = null): AuthResponse {
        val response = api.googleSignIn(GoogleSignInRequest(idToken, fcmToken))
        tokenManager.saveAuth(response.userId, response.name, response.email, response.accessToken, response.refreshToken)
        return response
    }

    suspend fun logout() {
        val refreshToken = tokenManager.getRefreshToken()
        if (refreshToken != null) {
            try {
                api.logout(mapOf("refreshToken" to refreshToken))
            } catch (_: Exception) {}
        }
        tokenManager.clear()
    }
}
