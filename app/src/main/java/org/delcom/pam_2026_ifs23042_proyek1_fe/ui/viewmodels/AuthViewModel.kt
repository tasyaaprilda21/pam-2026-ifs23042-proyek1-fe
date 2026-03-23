package org.delcom.pam_2026_ifs23042_proyek1_fe.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.delcom.pam_2026_ifs23042_proyek1_fe.network.wisata.data.RequestLogin
import org.delcom.pam_2026_ifs23042_proyek1_fe.network.wisata.data.RequestLogout
import org.delcom.pam_2026_ifs23042_proyek1_fe.network.wisata.data.RequestRegister
import org.delcom.pam_2026_ifs23042_proyek1_fe.network.wisata.service.IWisataRepository
import org.delcom.pam_2026_ifs23042_proyek1_fe.prefs.AuthTokenPref
import javax.inject.Inject

data class AuthUiState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: String = ""
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val repository: IWisataRepository,
    private val authTokenPref: AuthTokenPref
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            try {
                val response = repository.login(RequestLogin(email, password))
                if (response.status == "success" && response.data != null) {
                    authTokenPref.saveAuthToken(
                        authToken = response.data.authToken,
                        refreshToken = response.data.refreshToken
                    )

                    kotlinx.coroutines.delay(500)
                    _uiState.value = AuthUiState(isSuccess = true)
                } else {
                    _uiState.value = AuthUiState(errorMessage = response.message)
                }
            } catch (e: Exception) {
                _uiState.value = AuthUiState(errorMessage = e.message ?: "Terjadi kesalahan")
            }
        }
    }

    fun register(name: String, email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            try {
                val response = repository.register(RequestRegister(name, email, password))
                if (response.status == "success") {
                    _uiState.value = AuthUiState(isSuccess = true)
                } else {
                    _uiState.value = AuthUiState(errorMessage = response.message)
                }
            } catch (e: Exception) {
                _uiState.value = AuthUiState(errorMessage = e.message ?: "Terjadi kesalahan")
            }
        }
    }

    fun logout(authToken: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            try {
                repository.logout(RequestLogout(authToken))
                authTokenPref.clearAuthToken()
                _uiState.value = AuthUiState(isSuccess = true)
            } catch (e: Exception) {
                authTokenPref.clearAuthToken()
                _uiState.value = AuthUiState(isSuccess = true)
            }
        }
    }

    fun resetState() {
        _uiState.value = AuthUiState()
    }
}