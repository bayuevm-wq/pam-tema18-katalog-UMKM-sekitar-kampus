package id.ac.itera.katalogumkm.platform

// Titik di peta: lintang (lat) dan bujur (lon)
data class Koordinat(val lat: Double, val lon: Double)

// KEBUTUHAN ditulis di commonMain, CARANYA ditulis per platform.
// Interface (bukan expect) karena Android butuh Context, mengambil lokasi butuh waktu,
// bisa gagal, dan perlu versi palsu untuk unit test di Modul 10.
interface PenyediaLokasi {
    // null bila izin ditolak, GPS mati, atau lokasi belum didapat
    suspend fun sekarang(): Koordinat?
}

// Versi palsu: koordinat tetap di sekitar gerbang ITERA.
// Dipakai sementara di titik masuk (sebelum Langkah 6) dan nanti di unit test.
class LokasiPalsu(
    private val tetap: Koordinat? = Koordinat(-5.3605, 105.3112)
) : PenyediaLokasi {
    override suspend fun sekarang(): Koordinat? = tetap
}
