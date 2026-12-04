package id.ac.itera.katalogumkm.ai

// Kuota habis, timeout, dan JSON rusak semuanya menjadi Result.failure,
// jadi satu fake cukup untuk memastikan layar menampilkan Gagal dan tidak crash.
class AsistenGagal : AsistenProduk {
    override suspend fun sarankan(kebutuhan: String) =
        Result.failure<SaranProduk>(IllegalStateException("kuota habis"))
}
