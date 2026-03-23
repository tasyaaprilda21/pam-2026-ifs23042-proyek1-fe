package org.delcom.pam_2026_ifs23042_proyek1_fe.network.wisata.data

import kotlinx.serialization.Serializable

@Serializable
data class ResponseWisata(
    val id: String,
    val userId: String,
    val nama: String,
    val lokasi: String,
    val deskripsi: String,
    val kategori: String,
    val foto: String? = null,
    val urlFoto: String = "",
    val createdAt: String = "",
    val updatedAt: String = ""
)

@Serializable
data class ResponseWisataList(
    val wisata: List<ResponseWisata>,
    val total: Long,
    val page: Int,
    val limit: Int
)