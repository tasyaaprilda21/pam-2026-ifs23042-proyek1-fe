package org.delcom.pam_2026_ifs23042_proyek1_fe.network.wisata.data

import kotlinx.serialization.Serializable

@Serializable
data class ResponseLogin(
    val authToken: String,
    val refreshToken: String
)

@Serializable
data class ResponseRegister(
    val userId: String
)