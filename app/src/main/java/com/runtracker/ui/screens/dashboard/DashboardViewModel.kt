package com.runtracker.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.runtracker.data.model.RunSession
import com.runtracker.data.model.RunStats
import com.runtracker.data.model.User
import com.runtracker.data.repository.AuthRepository
import com.runtracker.data.repository.RunRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DashboardUiState(
    val user: User? = null,
    val recentRuns: List<RunSession> = emptyList(),
    val stats: RunStats = RunStats(),
    val isLoading: Boolean = true
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val runRepository: RunRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState

    init {
        loadDashboard()
    }

    fun loadDashboard() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            // Ambil user saat ini
            val userResult = authRepository.getCurrentUser()
            val user = userResult.getOrNull()

            if (user != null) {
                // Load history lari
                runRepository.getRunHistory(user.id).collect { runs ->
                    val stats = runRepository.getRunStats(user.id)
                    _uiState.update {
                        it.copy(
                            user = user,
                            recentRuns = runs.take(5), // Tampilkan 5 terbaru
                            stats = stats,
                            isLoading = false
                        )
                    }
                }
            } else {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun deleteRun(runId: String) {
        viewModelScope.launch {
            runRepository.deleteRun(runId)
            loadDashboard()
        }
    }
}
