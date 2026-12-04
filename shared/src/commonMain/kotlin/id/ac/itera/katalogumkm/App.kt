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
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import id.ac.itera.katalogumkm.data.DriverFactory
import id.ac.itera.katalogumkm.data.contohUmkm
import id.ac.itera.katalogumkm.di.dataModule
import id.ac.itera.katalogumkm.di.modulPlatform
import id.ac.itera.katalogumkm.di.uiModule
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
import id.ac.itera.katalogumkm.ui.KatalogScreen
import id.ac.itera.katalogumkm.ui.KatalogViewModel
import id.ac.itera.katalogumkm.ui.LayarAsisten
import id.ac.itera.katalogumkm.ui.LayarDetail
import id.ac.itera.katalogumkm.ui.LayarProfil
import org.koin.compose.KoinApplication
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import org.koin.dsl.koinConfiguration

// Checkpoint 10: titik masuk tetap memberi tiga hal khusus platform.
// Sisanya dirakit Koin lewat dataModule dan uiModule.
@Composable
fun App(driverFactory: DriverFactory, lokasi: PenyediaLokasi, kunciGemini: String) {
    KoinApplication(
        configuration = koinConfiguration {
            modules(modulPlatform(driverFactory, lokasi, kunciGemini), dataModule, uiModule)
        }
    ) {
        KatalogApp()
    }
}

@Composable
fun KatalogApp() {
    MaterialTheme {
        // Di luar NavHost supaya daftar tetap sama saat pindah tab, dan dipakai juga oleh Asisten
        val katalogVm = koinViewModel<KatalogViewModel>()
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
                composable<RuteKatalog> {
                    KatalogScreen(
                        umkm = contohUmkm,
                        onTambah = { nav.navigate(RuteForm) },
                        onPilih = { id -> nav.navigate(RuteDetail(id)) },
                        vm = katalogVm
                    )
                }

                composable<RuteDetail> { entry ->
                    val id = entry.toRoute<RuteDetail>().id
                    val vm = koinViewModel<DetailViewModel> { parametersOf(id) }
                    val state by vm.uiState.collectAsState()
                    LayarDetail(state = state, kembali = { nav.popBackStack() }, cobaLagi = vm::muat)
                }

                composable<RuteForm> {
                    FormProdukScreen(
                        umkm = contohUmkm,
                        onKembali = { nav.popBackStack() },
                        onTersimpan = { nav.popBackStack() }
                    )
                }

                composable<RuteAsisten> {
                    val produk by katalogVm.produk.collectAsState()
                    LayarAsisten(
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
