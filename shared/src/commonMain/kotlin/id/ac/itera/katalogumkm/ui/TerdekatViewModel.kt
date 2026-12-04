package id.ac.itera.katalogumkm.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.ac.itera.katalogumkm.data.KOORDINAT_UMKM
import id.ac.itera.katalogumkm.data.contohUmkm
import id.ac.itera.katalogumkm.domain.UmkmDanJarak
import id.ac.itera.katalogumkm.domain.umkmTerdekat
import id.ac.itera.katalogumkm.model.Umkm
import id.ac.itera.katalogumkm.platform.Koordinat
import id.ac.itera.katalogumkm.platform.PenyediaLokasi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface TerdekatUiState {
    data object Belum : TerdekatUiState                          // tombol "Cari UMKM terdekat"
    data object Mencari : TerdekatUiState                        // indikator memuat
    data class Ketemu(val hasil: UmkmDanJarak) : TerdekatUiState // nama + jarak
    data object IzinDitolak : TerdekatUiState                    // daftar manual + Buka Pengaturan
    data object TidakDapat : TerdekatUiState                     // izin ada, lokasi tidak didapat (atau desktop)
}

class TerdekatViewModel(
    private val lokasi: PenyediaLokasi,          // ViewModel tidak tahu Android atau desktop
    private val daftar: List<Umkm> = contohUmkm,
    private val koordinat: Map<Int, Koordinat> = KOORDINAT_UMKM
) : ViewModel() {

    private val _ui = MutableStateFlow<TerdekatUiState>(TerdekatUiState.Belum)
    val ui: StateFlow<TerdekatUiState> = _ui.asStateFlow()

    // Dipanggil setelah pengguna menjawab dialog izin
    fun hasilIzin(boleh: Boolean) {
        if (boleh) cari() else _ui.value = TerdekatUiState.IzinDitolak
    }

    fun cari() {
        if (_ui.value == TerdekatUiState.Mencari) return   // cegah tekan berulang
        viewModelScope.launch {
            _ui.value = TerdekatUiState.Mencari
            val posisi = lokasi.sekarang()
            val hasil = posisi?.let { umkmTerdekat(it, daftar, koordinat) }
            _ui.value = if (hasil != null) TerdekatUiState.Ketemu(hasil) else TerdekatUiState.TidakDapat
        }
    }

    fun tutup() { _ui.value = TerdekatUiState.Belum }
}
