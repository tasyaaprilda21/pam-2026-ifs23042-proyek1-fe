package org.delcom.pam_2026_ifs23042_proyek1_fe.network.wisata.data

import kotlinx.serialization.Serializable

@Serializable
data class ResponseReview(
    val id: String,
    val wisataId: String,
    val userId: String,
    val rating: Int,
    val komentar: String,
    val createdAt: String = "",
    val updatedAt: String = ""
)

@Serializable
data class ResponseReviewList(
    val reviews: List<ResponseReview>,
    val rataRating: Double
)