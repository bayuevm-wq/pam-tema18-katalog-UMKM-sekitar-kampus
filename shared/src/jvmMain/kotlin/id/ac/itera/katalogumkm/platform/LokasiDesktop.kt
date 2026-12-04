package id.ac.itera.katalogumkm.platform

// Laptop tidak punya GPS. null berarti "lokasi tidak didapat",
// sehingga layar menampilkan daftar UMKM untuk dipilih sendiri.
class LokasiDesktop : PenyediaLokasi {
    override suspend fun sekarang(): Koordinat? {
        println("[Lokasi] Desktop tidak punya GPS, pembeli memilih UMKM dari daftar")
        return null
    }
}