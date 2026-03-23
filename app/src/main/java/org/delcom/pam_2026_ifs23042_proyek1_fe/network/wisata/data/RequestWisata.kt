package org.delcom.pam_2026_ifs23042_proyek1_fe.network.wisata.data

import kotlinx.serialization.Serializable

@Serializable
data class RequestWisata(
    val nama: String,
    val lokasi: String,
    val deskripsi: String,
    val kategori: String
)