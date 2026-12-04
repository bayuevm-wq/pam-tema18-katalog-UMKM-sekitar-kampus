package id.ac.itera.katalogumkm.ui

import id.ac.itera.katalogumkm.data.KOORDINAT_UMKM
import id.ac.itera.katalogumkm.platform.LokasiPalsu
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

@OptIn(ExperimentalCoroutinesApi::class)
class TerdekatViewModelTest {
    @BeforeTest fun mulai() = Dispatchers.setMain(StandardTestDispatcher())
    @AfterTest fun selesai() = Dispatchers.resetMain()

    @Test
    fun izinDiberikanMenemukanUmkmTerdekat() = runTest {
        // Pembeli berdiri tepat di titik Warung Bu Sari (id 1)
        val vm = TerdekatViewModel(LokasiPalsu(KOORDINAT_UMKM.getValue(1)))
        vm.hasilIzin(true)
        advanceUntilIdle()
        val hasil = assertIs<TerdekatUiState.Ketemu>(vm.ui.value)
        assertEquals(1, hasil.hasil.umkm.id)
        assertEquals(0, hasil.hasil.meter)
    }

    @Test
    fun izinDitolakMenampilkanJalurManual() {
        val vm = TerdekatViewModel(LokasiPalsu())
        vm.hasilIzin(false)
        assertEquals(TerdekatUiState.IzinDitolak, vm.ui.value)
    }

    @Test
    fun lokasiTidakDidapatMenampilkanDaftar() = runTest {
        val vm = TerdekatViewModel(LokasiPalsu(null))     // seperti desktop
        vm.cari()
        advanceUntilIdle()
        assertEquals(TerdekatUiState.TidakDapat, vm.ui.value)
    }
}
