package com.example.aero.auth.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aero.auth.R
import com.example.aero.auth.entity.AuthResponse
import com.example.aero.auth.repository.AuthRepository
import com.example.aero.auth.util.FcmTokenDataSource
import com.example.aero.auth.util.GoogleSignInDataSource
import com.example.aero.core.state.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val repository: AuthRepository,
    private val fcmTokenDataSource: FcmTokenDataSource,
    private val googleSignInDataSource: GoogleSignInDataSource,
    @ApplicationContext private val appContext: Context
) : ViewModel() {
    private val _currentUserId = MutableStateFlow<String?>(null)
    val currentUserId: StateFlow<String?> = _currentUserId.asStateFlow()

    private val _currentUserName = MutableStateFlow<String?>(null)
    val currentUserName: StateFlow<String?> = _currentUserName.asStateFlow()

    private val _authReady = MutableStateFlow(false)
    val authReady: StateFlow<Boolean> = _authReady.asStateFlow()

    private val _authState = MutableStateFlow<UiState<AuthResponse>?>(null)
    val authState: StateFlow<UiState<AuthResponse>?> = _authState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.currentUserId.collectLatest { id ->
                _currentUserId.value = id
                _authReady.value = true
            }
        }
        viewModelScope.launch {
            repository.currentUserName.collectLatest { name ->
                _currentUserName.value = name
            }
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _authState.value = UiState.Loading
            try {
                val fcmToken = fcmTokenDataSource.token()
                val response = repository.login(email, password, fcmToken)
                _authState.value = UiState.Success(response)
            } catch (e: Exception) {
                _authState.value = UiState.Error(e.localizedMessage ?: appContext.getString(R.string.error_sign_in_failed))
            }
        }
    }

    fun register(name: String, email: String, phone: String, password: String) {
        viewModelScope.launch {
            _authState.value = UiState.Loading
            try {
                val fcmToken = fcmTokenDataSource.token()
                val response = repository.register(name, email, phone, password, fcmToken)
                _authState.value = UiState.Success(response)
            } catch (e: Exception) {
                _authState.value = UiState.Error(e.localizedMessage ?: appContext.getString(R.string.error_registration_failed))
            }
        }
    }

    fun googleSignIn(context: Context) {
        viewModelScope.launch {
            _authState.value = UiState.Loading
            try {
                val idToken = googleSignInDataSource.idToken(context)
                if (idToken == null) {
                    _authState.value = UiState.Error(appContext.getString(R.string.google_account_unavailable))
                    return@launch
                }
                val fcmToken = fcmTokenDataSource.token()
                val response = repository.googleSignIn(idToken, fcmToken)
                _authState.value = UiState.Success(response)
            } catch (e: Exception) {
                _authState.value = UiState.Error(e.localizedMessage ?: appContext.getString(R.string.error_google_sign_in_failed))
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            _authState.value = null
        }
    }
}
