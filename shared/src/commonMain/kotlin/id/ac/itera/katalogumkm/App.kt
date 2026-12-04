package id.ac.itera.katalogumkm

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import id.ac.itera.katalogumkm.data.DriverFactory
import id.ac.itera.katalogumkm.data.PenyimpananDraf
import id.ac.itera.katalogumkm.data.ProdukApi
import id.ac.itera.katalogumkm.data.SumberProdukOffline
import id.ac.itera.katalogumkm.data.buatClient
import id.ac.itera.katalogumkm.data.contohUmkm
import id.ac.itera.katalogumkm.db.KatalogDb
import id.ac.itera.katalogumkm.nav.RuteAsisten
import id.ac.itera.katalogumkm.nav.RuteDetail
import id.ac.itera.katalogumkm.nav.RuteForm
import id.ac.itera.katalogumkm.nav.RuteKatalog
import id.ac.itera.katalogumkm.nav.RuteProfil
import id.ac.itera.katalogumkm.nav.TAB
import id.ac.itera.katalogumkm.nav.pindahTab
import id.ac.itera.katalogumkm.platform.PenyediaLokasi
import id.ac.itera.katalogumkm.ui.DetailViewModel
import id.ac.itera.katalogumkm.ui.FormProdukScreen
import id.ac.itera.katalogumkm.ui.FormProdukViewModel
import id.ac.itera.katalogumkm.ui.KatalogScreen
import id.ac.itera.katalogumkm.ui.KatalogViewModel
import id.ac.itera.katalogumkm.ui.LayarAsisten
import id.ac.itera.katalogumkm.ui.LayarDetail
import id.ac.itera.katalogumkm.ui.LayarProfil
import id.ac.itera.katalogumkm.ui.TerdekatViewModel
import id.ac.itera.katalogumkm.ai.AsistenGemini
import id.ac.itera.katalogumkm.ai.AsistenPalsu
import id.ac.itera.katalogumkm.ai.AsistenProduk
import id.ac.itera.katalogumkm.ui.AsistenViewModel

// Checkpoint 7: App menerima DriverFactory dari tiap platform (MainActivity, main.kt desktop, iOS)
// Checkpoint 8: App juga menerima PenyediaLokasi dari tiap platform
@Composable
fun App(driverFactory: DriverFactory, lokasi: PenyediaLokasi, kunciGemini: String) {
    MaterialTheme {
        val db = remember { KatalogDb(driverFactory.createDriver()) }

        // HttpClient dibuat SATU kali, dipakai ProdukApi dan AsistenGemini
        val client = remember { buatClient() }
        val sumber = remember { SumberProdukOffline(db, ProdukApi(client)) }
        val draf = remember { PenyimpananDraf(db) }

        // Jika kunci kosong, otomatis pakai AsistenPalsu
        val asisten: AsistenProduk = remember {
            if (kunciGemini.isBlank()) AsistenPalsu() else AsistenGemini(client, kunciGemini)
        }

        val katalogVm = viewModel { KatalogViewModel(sumber) }
        val terdekatVm = viewModel { TerdekatViewModel(lokasi) }

        val nav = rememberNavController()

        Scaffold(
            bottomBar = {
                NavigationBar {
                    val entry by nav.currentBackStackEntryAsState()
                    TAB.forEach { tab ->
                        NavigationBarItem(
                            selected = entry?.destination?.hasRoute(tab.rute::class) == true,
                            onClick = { pindahTab(nav, tab.rute) },
                            icon = { Text(tab.label) }
                        )
                    }
                }
            }
        ) { padding ->
            NavHost(
                navController = nav,
                startDestination = RuteKatalog,
                modifier = Modifier.padding(padding).consumeWindowInsets(padding)
            ) {
                // Rute 1: Katalog Screen (Tugas Natan)
                composable<RuteKatalog> {
                    KatalogScreen(
                        terdekatVm = terdekatVm,
                        vm = katalogVm,
                        umkm = contohUmkm,
                        onTambah = { nav.navigate(RuteForm) },
                        onPilih = { id -> nav.navigate(RuteDetail(id)) }
                    )
                }

                // Rute 2: Detail Screen (Mengirimkan `sumber` & `cobaLagi` ke DetailViewModel & LayarDetail)
                composable<RuteDetail> { entry ->
                    val id = entry.toRoute<RuteDetail>().id
                    val vm = viewModel { DetailViewModel(id, sumber) }
                    val state by vm.uiState.collectAsState()
                    LayarDetail(
                        state = state,
                        kembali = { nav.popBackStack() },
                        cobaLagi = vm::muat
                    )
                }

                // Rute 3: Form Screen
                composable<RuteForm> {
                    FormProdukScreen(
                        umkm = contohUmkm,
                        onKembali = { nav.popBackStack() },
                        // Tidak perlu muat ulang: produk baru langsung masuk database,
                        // dan katalog ikut berubah sendiri lewat Flow
                        onTersimpan = { nav.popBackStack() },
                        vm = viewModel { FormProdukViewModel(sumber, draf) }
                    )
                }

                composable<RuteAsisten> {
                    val produk by katalogVm.produk.collectAsState()
                    LayarAsisten(
                        vm = viewModel { AsistenViewModel(asisten) },
                        produk = produk,
                        umkm = contohUmkm,
                        onPilih = { id -> nav.navigate(RuteDetail(id)) }
                    )
                }
                composable<RuteProfil> { LayarProfil() }
            }
        }
    }
}