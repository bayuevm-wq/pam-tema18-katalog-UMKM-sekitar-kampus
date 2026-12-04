package id.ac.itera.katalogumkm.ai

import kotlinx.coroutines.delay

// Satu interface, dua implementasi. Layar hanya tahu AsistenProduk.
interface AsistenProduk {
    suspend fun sarankan(kebutuhan: String): Result<SaranProduk>
}

// Versi palsu: tanpa kunci, tanpa kuota. Untuk mengerjakan layar,
// cadangan saat demo (kuota bisa habis), dan unit test di Modul 10.
class AsistenPalsu : AsistenProduk {
    override suspend fun sarankan(kebutuhan: String): Result<SaranProduk> {
        delay(1000)
        return Result.success(
            SaranProduk("Minuman", "Rp5.000 sampai Rp15.000", "kopi", "data palsu")
        )
    }
}
