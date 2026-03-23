package org.delcom.pam_2026_ifs23042_proyek1_fe.network.wisata.data

import kotlinx.serialization.Serializable

@Serializable
data class RequestReview(
    val rating: Int,
    val komentar: String
)