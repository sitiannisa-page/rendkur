package com.runtracker.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.runtracker.data.model.AuthState
import com.runtracker.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Loading)
    val authState: StateFlow<AuthState> = _authState

    init {
        checkCurrentSession()
    }

    fun checkCurrentSession() {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            authRepository.getCurrentUser().fold(
                onSuccess = { user -> _authState.value = AuthState.Authenticated(user) },
                onFailure = { _authState.value = AuthState.Unauthenticated }
            )
        }
    }

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _authState.value = AuthState.Error("Email dan password tidak boleh kosong")
            return
        }
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            authRepository.login(email, password).fold(
                onSuccess = { user -> _authState.value = AuthState.Authenticated(user) },
                onFailure = { e -> _authState.value = AuthState.Error(e.message ?: "Login gagal") }
            )
        }
    }

    fun register(name: String, email: String, password: String) {
        if (name.isBlank() || email.isBlank() || password.isBlank()) {
            _authState.value = AuthState.Error("Semua kolom wajib diisi")
            return
        }
        if (password.length < 8) {
            _authState.value = AuthState.Error("Password minimal 8 karakter")
            return
        }
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            authRepository.register(name, email, password).fold(
                onSuccess = { user -> _authState.value = AuthState.Authenticated(user) },
                onFailure = { e -> _authState.value = AuthState.Error(e.message ?: "Registrasi gagal") }
            )
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            _authState.value = AuthState.Unauthenticated
        }
    }

    fun clearError() {
        if (_authState.value is AuthState.Error) {
            _authState.value = AuthState.Unauthenticated
        }
    }
}
