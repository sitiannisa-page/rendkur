package com.runtracker.ui.screens.profile

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.runtracker.data.model.RunStats
import com.runtracker.data.repository.AuthRepository
import com.runtracker.data.repository.RunRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUiState(
    val isUploading: Boolean = false,
    val uploadedPhotoUrl: String? = null,
    val updatedName: String? = null,
    val stats: RunStats = RunStats(),
    val errorMessage: String? = null
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val runRepository: RunRepository
) : ViewModel() {

    private val _profileState = MutableStateFlow(ProfileUiState())
    val profileState: StateFlow<ProfileUiState> = _profileState

    init {
        loadStats()
    }

    private fun loadStats() {
        viewModelScope.launch {
            val user = authRepository.getCurrentUser().getOrNull() ?: return@launch
            val stats = runRepository.getRunStats(user.id)
            _profileState.update { it.copy(stats = stats) }
        }
    }

    fun uploadPhoto(uri: Uri, context: Context) {
        viewModelScope.launch {
            _profileState.update { it.copy(isUploading = true, errorMessage = null) }
            authRepository.uploadProfilePhoto(uri, context).fold(
                onSuccess = { url ->
                    _profileState.update { it.copy(isUploading = false, uploadedPhotoUrl = url) }
                },
                onFailure = { e ->
                    _profileState.update { it.copy(isUploading = false, errorMessage = e.message) }
                }
            )
        }
    }

    fun updateName(name: String) {
        viewModelScope.launch {
            authRepository.updateName(name).fold(
                onSuccess = { user ->
                    _profileState.update { it.copy(updatedName = user.name) }
                },
                onFailure = { e ->
                    _profileState.update { it.copy(errorMessage = e.message) }
                }
            )
        }
    }
}
