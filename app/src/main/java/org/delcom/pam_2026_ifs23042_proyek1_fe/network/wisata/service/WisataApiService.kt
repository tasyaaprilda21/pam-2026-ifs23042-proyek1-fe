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
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface WisataApiService {
    // Auth
    @POST("auth/register")
    suspend fun register(
        @Body request: RequestRegister
    ): ResponseMessage<ResponseRegister>

    @POST("auth/login")
    suspend fun login(
        @Body request: RequestLogin
    ): ResponseMessage<ResponseLogin>

    @POST("auth/refresh-token")
    suspend fun refreshToken(
        @Body request: RequestRefreshToken
    ): ResponseMessage<ResponseLogin>

    @POST("auth/logout")
    suspend fun logout(
        @Body request: RequestLogout
    ): ResponseMessage<Unit>

    // User
    @GET("users/me")
    suspend fun getMe(): ResponseMessage<Map<String, ResponseUser>>

    @PUT("users/me")
    suspend fun updateProfile(
        @Body request: RequestUpdateProfile
    ): ResponseMessage<Unit>

    @PUT("users/me/password")
    suspend fun changePassword(
        @Body request: RequestChangePassword
    ): ResponseMessage<Unit>

    @Multipart
    @PUT("users/me/photo")
    suspend fun updatePhoto(
        @Part photo: MultipartBody.Part
    ): ResponseMessage<Unit>

    // Wisata
    @GET("wisata")
    suspend fun getAllWisata(
        @Query("search") search: String = "",
        @Query("kategori") kategori: String = "",
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 10
    ): ResponseMessage<ResponseWisataList>


    @GET("wisata/{id}")
    suspend fun getWisataById(
        @Path("id") id: String
    ): ResponseMessage<ResponseWisataDetail>

    @POST("wisata")
    suspend fun createWisata(
        @Body request: RequestWisata
    ): ResponseMessage<Map<String, String>>

    @PUT("wisata/{id}")
    suspend fun updateWisata(
        @Path("id") id: String,
        @Body request: RequestWisata
    ): ResponseMessage<Unit>

    @Multipart
    @PUT("wisata/{id}/foto")
    suspend fun updateFotoWisata(
        @Path("id") id: String,
        @Part foto: MultipartBody.Part
    ): ResponseMessage<Unit>

    @DELETE("wisata/{id}")
    suspend fun deleteWisata(
        @Path("id") id: String
    ): ResponseMessage<Unit>

    // Review
    @GET("wisata/{wisataId}/reviews")
    suspend fun getReviews(
        @Path("wisataId") wisataId: String
    ): ResponseMessage<ResponseReviewList>

    @POST("wisata/{wisataId}/reviews")
    suspend fun createReview(
        @Path("wisataId") wisataId: String,
        @Body request: RequestReview
    ): ResponseMessage<Map<String, String>>

    @PUT("wisata/{wisataId}/reviews/{reviewId}")
    suspend fun updateReview(
        @Path("wisataId") wisataId: String,
        @Path("reviewId") reviewId: String,
        @Body request: RequestReview
    ): ResponseMessage<Unit>

    @DELETE("wisata/{wisataId}/reviews/{reviewId}")
    suspend fun deleteReview(
        @Path("wisataId") wisataId: String,
        @Path("reviewId") reviewId: String
    ): ResponseMessage<Unit>
}