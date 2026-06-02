package com.example.aero.core.retrofit

import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import javax.inject.Inject
import javax.inject.Provider
import javax.inject.Singleton

@Singleton
class AuthAuthenticator @Inject constructor(
    private val tokenManager: TokenManager,
    private val tokenApiProvider: Provider<TokenApi>
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        if (response.code != 401) {
            return null
        }

        return runBlocking {
            val refreshToken = tokenManager.getRefreshToken() ?: return@runBlocking null

            if (responseCount(response) >= 3) {
                tokenManager.clear()
                return@runBlocking null
            }

            val newToken = try {
                val service = tokenApiProvider.get()
                val refreshResponse = service.refresh(mapOf("refreshToken" to refreshToken))
                refreshResponse.accessToken
            } catch (e: Exception) {
                null
            }

            if (newToken != null) {
                tokenManager.saveAccessToken(newToken)
                response.request.newBuilder()
                    .header("Authorization", "Bearer $newToken")
                    .build()
            } else {
                tokenManager.clear()
                null
            }
        }
    }

    private fun responseCount(response: Response): Int {
        var result = 1
        var currResponse: Response? = response.priorResponse
        while (currResponse != null) {
            result++
            currResponse = currResponse.priorResponse
        }
        return result
    }
}
