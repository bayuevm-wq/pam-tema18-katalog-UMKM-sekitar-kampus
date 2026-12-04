package id.ac.itera.katalogumkm.ui

import id.ac.itera.katalogumkm.ai.AsistenGagal
import id.ac.itera.katalogumkm.ai.AsistenPalsu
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
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class AsistenViewModelTest {
    @BeforeTest fun mulai() = Dispatchers.setMain(StandardTestDispatcher())
    @AfterTest fun selesai() = Dispatchers.resetMain()

    @Test
    fun awalnyaKosong() {
        val vm = AsistenViewModel(AsistenPalsu())
        assertEquals(AsistenUiState.Kosong, vm.ui.value)
    }

    @Test
    fun asistenBerhasilMenampilkanSaran() = runTest {
        val vm = AsistenViewModel(AsistenPalsu())
        vm.minta("haus, pengen kopi")
        advanceUntilIdle()                  // delay(1000) di AsistenPalsu dilompati waktu virtual
        assertIs<AsistenUiState.Saran>(vm.ui.value)
    }

    @Test
    fun asistenGagalMenampilkanPesan() = runTest {
        val vm = AsistenViewModel(AsistenGagal())
        vm.minta("haus, pengen kopi")
        advanceUntilIdle()
        assertIs<AsistenUiState.Gagal>(vm.ui.value)
    }

    @Test
    fun pakaiMenyalinSaranKeFilterYangBisaDiubah() = runTest {
        val vm = AsistenViewModel(AsistenPalsu())
        vm.minta("haus, pengen kopi")
        advanceUntilIdle()
        vm.pakai()
        assertEquals("Minuman", vm.filter.value.kategori)
        assertTrue(vm.filter.value.dariAi)
        vm.ubahKategori("Makanan")          // pembeli mengoreksi
        assertEquals("Makanan", vm.filter.value.kategori)
    }
}
