package org.delcom.pam_2026_ifs23042_proyek1_fe.network.wisata.service

import okhttp3.MultipartBody
import org.delcom.pam_2026_ifs23042_proyek1_fe.network.wisata.data.RequestChangePassword
import org.delcom.pam_2026_ifs23042_proyek1_fe.network.wisata.data.RequestLogin
import org.delcom.pam_2026_ifs23042_proyek1_fe.network.wisata.data.RequestLogout
import org.delcom.pam_2026_ifs23042_proyek1_fe.network.wisata.data.RequestRefreshToken
import org.delcom.pam_2026_ifs23042_proyek1_fe.network.wisata.data.RequestRegister
import org.delcom.pam_2026_ifs23042_proyek1_fe.network.wisata.data.RequestReview
import org.delcom.pam_2026_ifs23042_proyek1_fe.network.wisata.data.RequestUpdateProfile
import org.delcom.pam_2026_ifs23042_proyek1_fe.network.wisata.data.RequestWisata
import org.delcom.pam_2026_ifs23042_proyek1_fe.network.wisata.data.ResponseLogin
import org.delcom.pam_2026_ifs23042_proyek1_fe.network.wisata.data.ResponseMessage
import org.delcom.pam_2026_ifs23042_proyek1_fe.network.wisata.data.ResponseRegister
import org.delcom.pam_2026_ifs23042_proyek1_fe.network.wisata.data.ResponseReviewList
import org.delcom.pam_2026_ifs23042_proyek1_fe.network.wisata.data.ResponseUser
import org.delcom.pam_2026_ifs23042_proyek1_fe.network.wisata.data.ResponseWisata
import org.delcom.pam_2026_ifs23042_proyek1_fe.network.wisata.data.ResponseWisataList

class WisataRepository(
    private val apiService: WisataApiService
) : IWisataRepository {

    override suspend fun register(request: RequestRegister) = apiService.register(request)
    override suspend fun login(request: RequestLogin) = apiService.login(request)
    override suspend fun refreshToken(request: RequestRefreshToken) = apiService.refreshToken(request)
    override suspend fun logout(request: RequestLogout) = apiService.logout(request)

    override suspend fun getMe() = apiService.getMe()
    override suspend fun updateProfile(request: RequestUpdateProfile) = apiService.updateProfile(request)
    override suspend fun changePassword(request: RequestChangePassword) = apiService.changePassword(request)
    override suspend fun updatePhoto(photo: MultipartBody.Part) = apiService.updatePhoto(photo)

    override suspend fun getAllWisata(
        search: String,
        kategori: String,
        page: Int,
        limit: Int
    ) = apiService.getAllWisata(search, kategori, page, limit)

    override suspend fun getWisataById(id: String) = apiService.getWisataById(id)
    override suspend fun createWisata(request: RequestWisata) = apiService.createWisata(request)
    override suspend fun updateWisata(id: String, request: RequestWisata) = apiService.updateWisata(id, request)
    override suspend fun updateFotoWisata(id: String, foto: MultipartBody.Part) = apiService.updateFotoWisata(id, foto)
    override suspend fun deleteWisata(id: String) = apiService.deleteWisata(id)

    override suspend fun getReviews(wisataId: String) = apiService.getReviews(wisataId)
    override suspend fun createReview(wisataId: String, request: RequestReview) = apiService.createReview(wisataId, request)
    override suspend fun updateReview(wisataId: String, reviewId: String, request: RequestReview) = apiService.updateReview(wisataId, reviewId, request)
    override suspend fun deleteReview(wisataId: String, reviewId: String) = apiService.deleteReview(wisataId, reviewId)
}