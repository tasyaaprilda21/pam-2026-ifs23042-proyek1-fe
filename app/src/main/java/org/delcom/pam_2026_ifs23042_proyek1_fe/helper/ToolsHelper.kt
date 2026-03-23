package org.delcom.pam_2026_ifs23042_proyek1_fe.helper

import android.content.Context
import android.widget.Toast

fun showToast(context: Context, message: String) {
    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
}

fun formatRating(rating: Double): String {
    return if (rating == rating.toLong().toDouble()) {
        rating.toLong().toString()
    } else {
        String.format("%.1f", rating)
    }
}

fun getKategoriList(): List<String> {
    return listOf(
        "Semua",
        "Alam",
        "Budaya",
        "Religi",
        "Kuliner",
        "Hiburan",
        "Olahraga",
        "Lainnya"
    )
}