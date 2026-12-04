package id.ac.itera.katalogumkm.ai

import kotlinx.serialization.Serializable

// Nama field SAMA PERSIS dengan properties di SKEMA_SARAN
@Serializable
data class SaranProduk(
    val kategori: String,
    val kisaranHarga: String,
    val kataKunci: String = "",
    val alasan: String = ""
)
