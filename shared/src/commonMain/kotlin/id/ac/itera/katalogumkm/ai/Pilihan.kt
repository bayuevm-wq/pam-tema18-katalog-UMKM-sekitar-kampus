package id.ac.itera.katalogumkm.ai

// Ditulis SATU kali. Dipakai di form, prompt, skema, dan filter.
// Kalau kategori baru ditambah, keempatnya ikut berubah.
val KATEGORI_PRODUK = listOf("Makanan", "Minuman", "Jasa")

const val HARGA_BEBAS = "Bebas"
val KISARAN_HARGA = listOf(
    "Di bawah Rp5.000",
    "Rp5.000 sampai Rp15.000",
    "Di atas Rp15.000",
    HARGA_BEBAS                 // pembeli tidak menyebut harga, jangan dipaksa menebak
)

// Dipakai filter: apakah harga produk masuk kisaran
fun cocokKisaran(harga: Long, kisaran: String): Boolean = when (kisaran) {
    KISARAN_HARGA[0] -> harga < 5_000
    KISARAN_HARGA[1] -> harga in 5_000..15_000
    KISARAN_HARGA[2] -> harga > 15_000
    else -> true
}
