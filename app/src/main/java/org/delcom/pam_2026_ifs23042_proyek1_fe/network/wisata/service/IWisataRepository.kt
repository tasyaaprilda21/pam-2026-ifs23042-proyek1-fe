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
import org.delcom.pam_2026_ifs23042_proyek1_fe.network.wisata.data.ResponseWisataDetail

interface IWisataRepository {
    // Auth
    suspend fun register(request: RequestRegister): ResponseMessage<ResponseRegister>
    suspend fun login(request: RequestLogin): ResponseMessage<ResponseLogin>
    suspend fun refreshToken(request: RequestRefreshToken): ResponseMessage<ResponseLogin>
    suspend fun logout(request: RequestLogout): ResponseMessage<Unit>

    // User
    suspend fun getMe(): ResponseMessage<Map<String, ResponseUser>>
    suspend fun updateProfile(request: RequestUpdateProfile): ResponseMessage<Unit>
    suspend fun changePassword(request: RequestChangePassword): ResponseMessage<Unit>
    suspend fun updatePhoto(photo: MultipartBody.Part): ResponseMessage<Unit>

    // Wisata
    suspend fun getAllWisata(
        search: String,
        kategori: String,
        page: Int,
        limit: Int
    ): ResponseMessage<ResponseWisataList>
    suspend fun getWisataById(id: String): ResponseMessage<ResponseWisataDetail>
    suspend fun createWisata(request: RequestWisata): ResponseMessage<Map<String, String>>
    suspend fun updateWisata(id: String, request: RequestWisata): ResponseMessage<Unit>
    suspend fun updateFotoWisata(id: String, foto: MultipartBody.Part): ResponseMessage<Unit>
    suspend fun deleteWisata(id: String): ResponseMessage<Unit>

    // Review
    suspend fun getReviews(wisataId: String): ResponseMessage<ResponseReviewList>
    suspend fun createReview(wisataId: String, request: RequestReview): ResponseMessage<Map<String, String>>
    suspend fun updateReview(wisataId: String, reviewId: String, request: RequestReview): ResponseMessage<Unit>
    suspend fun deleteReview(wisataId: String, reviewId: String): ResponseMessage<Unit>
}