package id.ac.itera.katalogumkm.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.ac.itera.katalogumkm.ai.AsistenProduk
import id.ac.itera.katalogumkm.ai.HARGA_BEBAS
import id.ac.itera.katalogumkm.ai.KATEGORI_PRODUK
import id.ac.itera.katalogumkm.ai.KISARAN_HARGA
import id.ac.itera.katalogumkm.ai.SaranProduk
import id.ac.itera.katalogumkm.ai.cocokKisaran
import id.ac.itera.katalogumkm.model.Produk
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface AsistenUiState {
    data object Kosong : AsistenUiState                          // kolom kebutuhan + Minta saran
    data object Memuat : AsistenUiState                          // indikator, tombol nonaktif
    data class Saran(val isi: SaranProduk) : AsistenUiState      // kartu Saran AI
    data class Gagal(val pesan: String) : AsistenUiState         // pesan singkat, filter tetap bisa dipakai
}

// Filter katalog. Diisi dari Saran AI saat Pakai, dan SETIAP kolomnya tetap bisa diubah.
data class FilterBelanja(
    val kategori: String? = null,          // null = semua kategori
    val kisaranHarga: String = HARGA_BEBAS,
    val kataKunci: String = "",
    val dariAi: Boolean = false            // untuk label "diisi dari Saran AI"
) {
    fun cocok(p: Produk): Boolean =
        (kategori == null || p.kategori == kategori) &&
                cocokKisaran(p.harga, kisaranHarga) &&
                (kataKunci.isBlank() ||
                        p.nama.contains(kataKunci, ignoreCase = true) ||
                        p.deskripsi.contains(kataKunci, ignoreCase = true))
}

class AsistenViewModel(private val asisten: AsistenProduk) : ViewModel() {

    private val _ui = MutableStateFlow<AsistenUiState>(AsistenUiState.Kosong)
    val ui: StateFlow<AsistenUiState> = _ui.asStateFlow()

    private val _filter = MutableStateFlow(FilterBelanja())
    val filter: StateFlow<FilterBelanja> = _filter.asStateFlow()

    fun minta(kebutuhan: String) {
        // Cegah satu permintaan memakai kuota dua kali saat tombol ditekan berulang
        if (kebutuhan.isBlank() || _ui.value == AsistenUiState.Memuat) return
        viewModelScope.launch {
            _ui.value = AsistenUiState.Memuat
            _ui.value = asisten.sarankan(kebutuhan.trim()).fold(
                onSuccess = { AsistenUiState.Saran(it) },
                onFailure = { AsistenUiState.Gagal("Saran AI belum bisa dibuat. Atur filter di bawah secara manual.") }
            )
        }
    }

    // Pakai: salin saran ke filter. Tidak ada yang tersimpan, dan filter tetap bisa diubah.
    fun pakai() {
        val s = (_ui.value as? AsistenUiState.Saran)?.isi ?: return
        _filter.value = FilterBelanja(
            kategori = s.kategori.takeIf { it in KATEGORI_PRODUK },          // jaga-jaga nilai di luar daftar
            kisaranHarga = s.kisaranHarga.takeIf { it in KISARAN_HARGA } ?: HARGA_BEBAS,
            kataKunci = s.kataKunci,
            dariAi = true
        )
        _ui.value = AsistenUiState.Kosong
    }

    fun abaikan() { _ui.value = AsistenUiState.Kosong }

    // Koreksi oleh pembeli
    fun ubahKategori(k: String?) = _filter.update { it.copy(kategori = k) }
    fun ubahKisaran(k: String) = _filter.update { it.copy(kisaranHarga = k) }
    fun ubahKataKunci(t: String) = _filter.update { it.copy(kataKunci = t.take(30)) }
    fun hapusFilter() { _filter.value = FilterBelanja() }
}