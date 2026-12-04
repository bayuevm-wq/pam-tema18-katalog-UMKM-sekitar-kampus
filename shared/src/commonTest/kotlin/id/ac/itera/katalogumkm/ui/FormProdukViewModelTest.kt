package id.ac.itera.katalogumkm.ui

import id.ac.itera.katalogumkm.data.DrafUji
import id.ac.itera.katalogumkm.data.SumberUji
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
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class FormProdukViewModelTest {
    private val sumber = SumberUji()
    private val draf = DrafUji()

    @BeforeTest fun mulai() = Dispatchers.setMain(StandardTestDispatcher())
    @AfterTest fun selesai() = Dispatchers.resetMain()

    @Test
    fun simpanBerhasilMengosongkanFormDanMenghapusDraf() = runTest {
        val vm = FormProdukViewModel(sumber, draf)
        vm.ubahNama("Es Teh")
        vm.ubahHarga("5000")
        vm.ubahStok("10")
        vm.simpan()
        advanceUntilIdle()
        assertEquals(1, sumber.terkirim.size)
        assertEquals("", vm.uiState.value.nama)
        assertTrue(vm.uiState.value.tersimpan)
        assertTrue(draf.dihapus)
    }

    @Test
    fun simpanGagalTidakMenghapusIsianDanDraf() = runTest {
        sumber.gagal = true
        val vm = FormProdukViewModel(sumber, draf)
        vm.ubahNama("Es Teh")
        vm.ubahHarga("5000")
        vm.ubahStok("10")
        vm.simpan()
        advanceUntilIdle()
        assertEquals("Es Teh", vm.uiState.value.nama)
        assertNotNull(vm.uiState.value.pesan)
        assertFalse(vm.uiState.value.tersimpan)
        assertFalse(draf.dihapus)       // offline: draf tetap ada (Checkpoint 7)
    }
}
