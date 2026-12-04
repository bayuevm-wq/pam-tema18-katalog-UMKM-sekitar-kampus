package id.ac.itera.katalogumkm.data

import id.ac.itera.katalogumkm.db.DrafProduk
import id.ac.itera.katalogumkm.db.KatalogDb

// Kebutuhan draf. FormProdukViewModel hanya mengenal interface ini,
// sehingga di test bisa diberi DrafUji tanpa database.
interface PenyimpanDraf {
    fun ambil(): DrafProduk?
    fun simpan(nama: String, harga: String, stok: String, kategori: String, umkmId: Int, deskripsi: String)
    fun hapus()
}

// Versi asli: membungkus query SQLDelight (isinya sama seperti Checkpoint 7)
class PenyimpananDraf(private val db: KatalogDb) : PenyimpanDraf {

    private val q get() = db.drafQueries

    override fun ambil(): DrafProduk? = q.ambilDraf().executeAsOneOrNull()

    override fun simpan(nama: String, harga: String, stok: String, kategori: String, umkmId: Int, deskripsi: String) {
        q.simpanDraf(nama, harga, stok, kategori, umkmId.toLong(), deskripsi)
    }

    override fun hapus() {
        q.hapusDraf()
    }
}
