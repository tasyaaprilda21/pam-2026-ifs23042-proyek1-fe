package org.delcom.pam_2026_ifs23042_proyek1_fe.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.delcom.pam_2026_ifs23042_proyek1_fe.network.wisata.data.RequestReview
import org.delcom.pam_2026_ifs23042_proyek1_fe.network.wisata.data.ResponseReview
import org.delcom.pam_2026_ifs23042_proyek1_fe.network.wisata.service.IWisataRepository
import javax.inject.Inject

data class ReviewUiState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val reviews: List<ResponseReview> = emptyList(),
    val rataRating: Double = 0.0,
    val errorMessage: String = ""
)

@HiltViewModel
class ReviewViewModel @Inject constructor(
    private val repository: IWisataRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReviewUiState())
    val uiState: StateFlow<ReviewUiState> = _uiState

    fun getReviews(wisataId: String) {
        viewModelScope.launch {
            _uiState.value = ReviewUiState(isLoading = true)
            try {
                val response = repository.getReviews(wisataId)
                if (response.status == "success" && response.data != null) {
                    _uiState.value = ReviewUiState(
                        reviews = response.data.reviews,
                        rataRating = response.data.rataRating
                    )
                } else {
                    _uiState.value = ReviewUiState(errorMessage = response.message)
                }
            } catch (e: Exception) {
                _uiState.value = ReviewUiState(
                    errorMessage = e.message ?: "Terjadi kesalahan"
                )
            }
        }
    }

    fun createReview(wisataId: String, rating: Int, komentar: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                val response = repository.createReview(
                    wisataId, RequestReview(rating, komentar)
                )
                if (response.status == "success") {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isSuccess = true
                    )
                    getReviews(wisataId)
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = response.message
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = e.message ?: "Terjadi kesalahan"
                )
            }
        }
    }

    fun updateReview(wisataId: String, reviewId: String, rating: Int, komentar: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                val response = repository.updateReview(
                    wisataId, reviewId, RequestReview(rating, komentar)
                )
                if (response.status == "success") {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isSuccess = true
                    )
                    getReviews(wisataId)
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = response.message
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = e.message ?: "Terjadi kesalahan"
                )
            }
        }
    }

    fun deleteReview(wisataId: String, reviewId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                val response = repository.deleteReview(wisataId, reviewId)
                if (response.status == "success") {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isSuccess = true
                    )
                    getReviews(wisataId)
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = response.message
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = e.message ?: "Terjadi kesalahan"
                )
            }
        }
    }

    fun resetState() {
        _uiState.value = ReviewUiState()
    }
}