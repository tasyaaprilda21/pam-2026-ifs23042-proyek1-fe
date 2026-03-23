package org.delcom.pam_2026_ifs23042_proyek1_fe.network.wisata.data

import kotlinx.serialization.Serializable

@Serializable
data class RequestUpdateProfile(
    val name: String,
    val email: String
)

@Serializable
data class RequestChangePassword(
    val password: String,
    val newPassword: String
)