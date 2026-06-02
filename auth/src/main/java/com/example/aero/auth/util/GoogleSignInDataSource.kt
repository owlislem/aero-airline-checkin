package com.example.aero.auth.util

import android.content.Context
import android.util.Log
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.example.aero.auth.R
import com.example.aero.core.GOOGLE_WEB_CLIENT_ID
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GoogleSignInDataSource @Inject constructor() {
    suspend fun idToken(context: Context): String? {
        return try {
            val googleIdTokenOption = GetSignInWithGoogleOption.Builder(GOOGLE_WEB_CLIENT_ID).build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdTokenOption)
                .build()
            val credential = CredentialManager.create(context)
                .getCredential(context, request)
                .credential

            if (credential is GoogleIdTokenCredential) credential.idToken else null
        } catch (e: Exception) {
            Log.e(TAG, context.getString(R.string.error_google_sign_in), e)
            null
        }
    }

    private companion object {
        const val TAG = "GoogleSignInDataSource"
    }
}
