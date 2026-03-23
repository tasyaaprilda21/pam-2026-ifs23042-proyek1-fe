package org.delcom.pam_2026_ifs23042_proyek1_fe.network.wisata.data

import kotlinx.serialization.Serializable

@Serializable
data class ResponseWisataDetail(
    val wisata: ResponseWisata,
    val rataRating: Double,
    val reviews: List<ResponseReview>
)