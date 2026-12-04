package id.ac.itera.katalogumkm.di

import id.ac.itera.katalogumkm.ai.AsistenGemini
import id.ac.itera.katalogumkm.ai.AsistenPalsu
import id.ac.itera.katalogumkm.ai.AsistenProduk
import id.ac.itera.katalogumkm.data.DriverFactory
import id.ac.itera.katalogumkm.data.PenyimpanDraf
import id.ac.itera.katalogumkm.data.PenyimpananDraf
import id.ac.itera.katalogumkm.data.ProdukApi
import id.ac.itera.katalogumkm.data.Sumber
import id.ac.itera.katalogumkm.data.SumberProdukOffline
import id.ac.itera.katalogumkm.data.buatClient
import id.ac.itera.katalogumkm.db.KatalogDb
import id.ac.itera.katalogumkm.model.Produk
import id.ac.itera.katalogumkm.platform.PenyediaLokasi
import id.ac.itera.katalogumkm.ui.AsistenViewModel
import id.ac.itera.katalogumkm.ui.DetailViewModel
import id.ac.itera.katalogumkm.ui.FormProdukViewModel
import id.ac.itera.katalogumkm.ui.KatalogViewModel
import id.ac.itera.katalogumkm.ui.TerdekatViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

// Pembungkus kunci: Koin mencari berdasarkan TIPE, dan String terlalu umum
data class KunciGemini(val nilai: String)

// Tiga objek yang berbeda per platform, diberikan dari titik masuk
fun modulPlatform(driverFactory: DriverFactory, lokasi: PenyediaLokasi, kunciGemini: String) = module {
    single { driverFactory }
    single<PenyediaLokasi> { lokasi }
    single { KunciGemini(kunciGemini) }
}

val dataModule = module {
    single { KatalogDb(get<DriverFactory>().createDriver()) }   // database dibuat sekali
    single { buatClient() }                                     // HttpClient dibuat sekali
    single { ProdukApi(get()) }
    single { SumberProdukOffline(get(), get()) }
    single<Sumber<Produk>> { get<SumberProdukOffline>() }       // Detail dan Form meminta interface
    single<PenyimpanDraf> { PenyimpananDraf(get()) }
    single<AsistenProduk> {
        val kunci = get<KunciGemini>().nilai
        if (kunci.isBlank()) AsistenPalsu() else AsistenGemini(get(), kunci)
    }
}

val uiModule = module {
    viewModel { KatalogViewModel(get()) }
    viewModel { FormProdukViewModel(get(), get()) }
    viewModel { (id: Int) -> DetailViewModel(id, get()) }       // id dari rute
    viewModel { AsistenViewModel(get()) }
    viewModel { TerdekatViewModel(get()) }
}
