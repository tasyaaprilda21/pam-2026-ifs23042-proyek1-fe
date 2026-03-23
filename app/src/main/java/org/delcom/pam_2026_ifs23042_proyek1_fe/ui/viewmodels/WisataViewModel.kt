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
import org.delcom.pam_2026_ifs23042_proyek1_fe.network.wisata.data.RequestWisata
import org.delcom.pam_2026_ifs23042_proyek1_fe.network.wisata.data.ResponseWisata
import org.delcom.pam_2026_ifs23042_proyek1_fe.network.wisata.service.IWisataRepository
import javax.inject.Inject

data class WisataListUiState(
    val isLoading: Boolean = false,
    val wisataList: List<ResponseWisata> = emptyList(),
    val errorMessage: String = "",
    val currentPage: Int = 1,
    val hasMore: Boolean = true,
    val total: Long = 0
)

data class WisataDetailUiState(
    val isLoading: Boolean = false,
    val wisata: ResponseWisata? = null,
    val rataRating: Double = 0.0,
    val errorMessage: String = "",
    val isSuccess: Boolean = false
)

@HiltViewModel
class WisataViewModel @Inject constructor(
    private val repository: IWisataRepository
) : ViewModel() {

    private val _listUiState = MutableStateFlow(WisataListUiState())
    val listUiState: StateFlow<WisataListUiState> = _listUiState

    private val _detailUiState = MutableStateFlow(WisataDetailUiState())
    val detailUiState: StateFlow<WisataDetailUiState> = _detailUiState

    private var currentSearch = ""
    private var currentKategori = ""

    fun getAllWisata(
        search: String = "",
        kategori: String = "",
        refresh: Boolean = false
    ) {
        if (refresh) {
            currentSearch = search
            currentKategori = kategori
            _listUiState.value = WisataListUiState(isLoading = true)
        } else {
            if (!_listUiState.value.hasMore || _listUiState.value.isLoading) return
            _listUiState.value = _listUiState.value.copy(isLoading = true)
        }

        viewModelScope.launch {
            try {
                val page = if (refresh) 1 else _listUiState.value.currentPage
                val response = repository.getAllWisata(
                    search = currentSearch,
                    kategori = if (currentKategori == "Semua") "" else currentKategori,
                    page = page,
                    limit = 10
                )
                if (response.status == "success" && response.data != null) {
                    val newList = if (refresh) response.data.wisata
                    else _listUiState.value.wisataList + response.data.wisata

                    _listUiState.value = WisataListUiState(
                        wisataList = newList,
                        currentPage = page + 1,
                        hasMore = newList.size < response.data.total,
                        total = response.data.total
                    )
                } else {
                    _listUiState.value = _listUiState.value.copy(
                        isLoading = false,
                        errorMessage = response.message
                    )
                }
            } catch (e: Exception) {
                _listUiState.value = _listUiState.value.copy(
                    isLoading = false,
                    errorMessage = e.message ?: "Terjadi kesalahan"
                )
            }
        }
    }

    fun getWisataById(id: String) {
        viewModelScope.launch {
            _detailUiState.value = WisataDetailUiState(isLoading = true)
            try {
                val response = repository.getWisataById(id)
                if (response.status == "success" && response.data != null) {
                    _detailUiState.value = WisataDetailUiState(
                        wisata = response.data.wisata,
                        rataRating = response.data.rataRating
                    )
                } else {
                    _detailUiState.value = WisataDetailUiState(errorMessage = response.message)
                }
            } catch (e: Exception) {
                _detailUiState.value = WisataDetailUiState(
                    errorMessage = e.message ?: "Terjadi kesalahan"
                )
            }
        }
    }
    fun createWisata(
    nama: String,
    lokasi: String,
    deskripsi: String,
    kategori: String,
    context: Context? = null,
    fotoUri: Uri? = null
    ) {
        viewModelScope.launch {
            _detailUiState.value = WisataDetailUiState(isLoading = true)
            try {
                val response = repository.createWisata(
                    RequestWisata(nama, lokasi, deskripsi, kategori)
                )
                if (response.status == "success" && response.data != null) {
                    val wisataId = response.data["wisataId"] ?: ""
                    // Upload foto jika ada
                    if (fotoUri != null && context != null && wisataId.isNotEmpty()) {
                        val inputStream = context.contentResolver.openInputStream(fotoUri)
                        val bytes = inputStream?.readBytes()
                        if (bytes != null) {
                            val requestBody = bytes.toRequestBody("image/*".toMediaTypeOrNull())
                            val part = MultipartBody.Part.createFormData("file", "foto.jpg", requestBody)
                            repository.updateFotoWisata(wisataId, part)
                        }
                    }
                    _detailUiState.value = WisataDetailUiState(isSuccess = true)
                } else {
                    _detailUiState.value = WisataDetailUiState(errorMessage = response.message)
                }
            } catch (e: Exception) {
                _detailUiState.value = WisataDetailUiState(
                    errorMessage = e.message ?: "Terjadi kesalahan"
                )
            }
        }
    }

    fun updateWisata(
        id: String,
        nama: String,
        lokasi: String,
        deskripsi: String,
        kategori: String,
        context: Context? = null,
        fotoUri: Uri? = null
    ) {
        viewModelScope.launch {
            _detailUiState.value = WisataDetailUiState(isLoading = true)
            try {
                val response = repository.updateWisata(
                    id, RequestWisata(nama, lokasi, deskripsi, kategori)
                )
                if (response.status == "success") {
                    // Upload foto baru jika ada
                    if (fotoUri != null && context != null) {
                        val inputStream = context.contentResolver.openInputStream(fotoUri)
                        val bytes = inputStream?.readBytes()
                        if (bytes != null) {
                            val requestBody = bytes.toRequestBody("image/*".toMediaTypeOrNull())
                            val part = MultipartBody.Part.createFormData("file", "foto.jpg", requestBody)
                            repository.updateFotoWisata(id, part)
                        }
                    }
                    _detailUiState.value = WisataDetailUiState(isSuccess = true)
                } else {
                    _detailUiState.value = WisataDetailUiState(errorMessage = response.message)
                }
            } catch (e: Exception) {
                _detailUiState.value = WisataDetailUiState(
                    errorMessage = e.message ?: "Terjadi kesalahan"
                )
            }
        }
    }

    fun updateFotoWisata(context: Context, id: String, uri: Uri) {
        viewModelScope.launch {
            _detailUiState.value = WisataDetailUiState(isLoading = true)
            try {
                val inputStream = context.contentResolver.openInputStream(uri)
                val bytes = inputStream?.readBytes() ?: return@launch
                val requestBody = bytes.toRequestBody("image/*".toMediaTypeOrNull())
                val part = MultipartBody.Part.createFormData("file", "foto.jpg", requestBody)
                val response = repository.updateFotoWisata(id, part)
                if (response.status == "success") {
                    _detailUiState.value = WisataDetailUiState(isSuccess = true)
                } else {
                    _detailUiState.value = WisataDetailUiState(errorMessage = response.message)
                }
            } catch (e: Exception) {
                _detailUiState.value = WisataDetailUiState(
                    errorMessage = e.message ?: "Terjadi kesalahan"
                )
            }
        }
    }

    fun deleteWisata(id: String) {
        viewModelScope.launch {
            _detailUiState.value = WisataDetailUiState(isLoading = true)
            try {
                val response = repository.deleteWisata(id)
                if (response.status == "success") {
                    _detailUiState.value = WisataDetailUiState(isSuccess = true)
                } else {
                    _detailUiState.value = WisataDetailUiState(errorMessage = response.message)
                }
            } catch (e: Exception) {
                _detailUiState.value = WisataDetailUiState(
                    errorMessage = e.message ?: "Terjadi kesalahan"
                )
            }
        }
    }

    fun resetDetailState() {
        _detailUiState.value = WisataDetailUiState()
    }
}