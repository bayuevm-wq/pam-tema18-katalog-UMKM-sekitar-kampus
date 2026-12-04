package id.ac.itera.katalogumkm.data

import id.ac.itera.katalogumkm.db.DrafProduk
import id.ac.itera.katalogumkm.model.Produk
import kotlinx.coroutines.flow.flowOf

// Fake Sumber: cepat (tanpa jaringan), bisa diatur (gagal), bisa diperiksa (terkirim)
class SumberUji : Sumber<Produk> {
    val terkirim = mutableListOf<Produk>()
    var gagal = false

    override suspend fun semua() = terkirim.toList()
    override suspend fun ambil(id: Int) = terkirim.first { it.id == id }
    override fun pantau(id: Int) = flowOf(terkirim.first { it.id == id })
    override suspend fun kirim(baru: Produk): Produk {
        if (gagal) error("internet kampus mati")
        val hasil = baru.copy(id = terkirim.size + 1)
        terkirim += hasil
        return hasil
    }
}

// Fake draf: tanpa database, mencatat apa yang terjadi
class DrafUji : PenyimpanDraf {
    var isi: DrafProduk? = null
    var jumlahSimpan = 0
    var dihapus = false

    override fun ambil(): DrafProduk? = isi
    override fun simpan(nama: String, harga: String, stok: String, kategori: String, umkmId: Int, deskripsi: String) {
        jumlahSimpan++
    }
    override fun hapus() {
        isi = null
        dihapus = true
    }
}
