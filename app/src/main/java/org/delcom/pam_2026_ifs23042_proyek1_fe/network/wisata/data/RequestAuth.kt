package org.delcom.pam_2026_ifs23042_proyek1_fe.network.wisata.data

import kotlinx.serialization.Serializable

@Serializable
data class RequestLogin(
    val email: String,
    val password: String
)

@Serializable
data class RequestRegister(
    val name: String,
    val email: String,
    val password: String
)

@Serializable
data class RequestRefreshToken(
    val authToken: String,
    val refreshToken: String
)

@Serializable
data class RequestLogout(
    val authToken: String
)