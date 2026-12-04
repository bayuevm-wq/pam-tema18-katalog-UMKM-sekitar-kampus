package id.ac.itera.katalogumkm.di

import id.ac.itera.katalogumkm.ai.AsistenGagal
import id.ac.itera.katalogumkm.ai.AsistenProduk
import id.ac.itera.katalogumkm.data.DrafUji
import id.ac.itera.katalogumkm.data.PenyimpanDraf
import id.ac.itera.katalogumkm.data.Sumber
import id.ac.itera.katalogumkm.data.SumberUji
import id.ac.itera.katalogumkm.model.Produk
import id.ac.itera.katalogumkm.platform.LokasiPalsu
import id.ac.itera.katalogumkm.platform.PenyediaLokasi
import id.ac.itera.katalogumkm.ui.AsistenUiState
import id.ac.itera.katalogumkm.ui.AsistenViewModel
import id.ac.itera.katalogumkm.ui.FormProdukViewModel
import id.ac.itera.katalogumkm.ui.TerdekatUiState
import id.ac.itera.katalogumkm.ui.TerdekatViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import org.koin.test.KoinTest
import org.koin.test.get
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

// Pengganti dataModule + modulPlatform: tanpa database, jaringan, kunci, dan GPS
val modulUji = module {
    single<Sumber<Produk>> { SumberUji() }
    single<PenyimpanDraf> { DrafUji() }
    single<AsistenProduk> { AsistenGagal() }
    single<PenyediaLokasi> { LokasiPalsu() }
}

@OptIn(ExperimentalCoroutinesApi::class)
class ModulAplikasiTest : KoinTest {

    @BeforeTest
    fun mulai() {
        Dispatchers.setMain(StandardTestDispatcher())    // ViewModel memakai viewModelScope
        startKoin { modules(uiModule, modulUji) }        // uiModule SAMA PERSIS dengan aplikasi
    }

    @AfterTest
    fun selesai() {
        stopKoin()                                       // wajib, kalau tidak: KoinAppAlreadyStartedException
        Dispatchers.resetMain()
    }

    @Test
    fun formViewModelDirakitKoin() {
        val vm = get<FormProdukViewModel>()
        assertFalse(vm.uiState.value.bisaSimpan)
    }

    @Test
    fun asistenDanTerdekatDirakitKoin() {
        assertEquals(AsistenUiState.Kosong, get<AsistenViewModel>().ui.value)
        assertEquals(TerdekatUiState.Belum, get<TerdekatViewModel>().ui.value)
    }
}
