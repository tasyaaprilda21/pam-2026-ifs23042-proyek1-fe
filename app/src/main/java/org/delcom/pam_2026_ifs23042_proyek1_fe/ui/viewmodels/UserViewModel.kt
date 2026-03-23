package org.delcom.pam_2026_ifs23042_proyek1_fe.ui.viewmodels

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.delcom.pam_2026_ifs23042_proyek1_fe.network.wisata.data.RequestChangePassword
import org.delcom.pam_2026_ifs23042_proyek1_fe.network.wisata.data.RequestUpdateProfile
import org.delcom.pam_2026_ifs23042_proyek1_fe.network.wisata.data.ResponseUser
import org.delcom.pam_2026_ifs23042_proyek1_fe.network.wisata.service.IWisataRepository
import javax.inject.Inject

data class UserUiState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: String = "",
    val user: ResponseUser? = null
)

@HiltViewModel
class UserViewModel @Inject constructor(
    private val repository: IWisataRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(UserUiState())
    val uiState: StateFlow<UserUiState> = _uiState

    fun getMe() {
        viewModelScope.launch {
            _uiState.value = UserUiState(isLoading = true)
            try {
                val response = repository.getMe()
                if (response.status == "success" && response.data != null) {
                    _uiState.value = UserUiState(user = response.data["user"])
                } else {
                    _uiState.value = UserUiState(errorMessage = response.message)
                }
            } catch (e: Exception) {
                _uiState.value = UserUiState(errorMessage = e.message ?: "Terjadi kesalahan")
            }
        }
    }

    fun updateProfile(name: String, email: String) {
        viewModelScope.launch {
            _uiState.value = UserUiState(isLoading = true)
            try {
                val response = repository.updateProfile(RequestUpdateProfile(name, email))
                if (response.status == "success") {
                    _uiState.value = UserUiState(isSuccess = true)
                } else {
                    _uiState.value = UserUiState(errorMessage = response.message)
                }
            } catch (e: Exception) {
                _uiState.value = UserUiState(errorMessage = e.message ?: "Terjadi kesalahan")
            }
        }
    }

    fun changePassword(oldPassword: String, newPassword: String) {
        viewModelScope.launch {
            _uiState.value = UserUiState(isLoading = true)
            try {
                val response = repository.changePassword(
                    RequestChangePassword(oldPassword, newPassword)
                )
                if (response.status == "success") {
                    _uiState.value = UserUiState(isSuccess = true)
                } else {
                    _uiState.value = UserUiState(errorMessage = response.message)
                }
            } catch (e: Exception) {
                _uiState.value = UserUiState(errorMessage = e.message ?: "Terjadi kesalahan")
            }
        }
    }

    fun updatePhoto(context: Context, uri: Uri) {
        viewModelScope.launch {
            _uiState.value = UserUiState(isLoading = true)
            try {
                val inputStream = context.contentResolver.openInputStream(uri)
                val bytes = inputStream?.readBytes() ?: return@launch
                val requestBody = bytes.toRequestBody("image/*".toMediaTypeOrNull())
                val part = MultipartBody.Part.createFormData("file", "photo.jpg", requestBody)
                val response = repository.updatePhoto(part)
                if (response.status == "success") {
                    _uiState.value = UserUiState(isSuccess = true)
                } else {
                    _uiState.value = UserUiState(errorMessage = response.message)
                }
            } catch (e: Exception) {
                _uiState.value = UserUiState(errorMessage = e.message ?: "Terjadi kesalahan")
            }
        }
    }

    fun resetState() {
        _uiState.value = UserUiState()
    }
}