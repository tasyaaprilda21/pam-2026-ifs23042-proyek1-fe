package org.delcom.pam_2026_ifs23042_proyek1_fe.network.wisata.data

import kotlinx.serialization.Serializable

@Serializable
data class ResponseUser(
    val id: String,
    val name: String,
    val email: String,
    val urlPhoto: String = "",
    val createdAt: String = "",
    val updatedAt: String = ""
)