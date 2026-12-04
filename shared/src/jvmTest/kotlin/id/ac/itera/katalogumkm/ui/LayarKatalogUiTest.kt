package id.ac.itera.katalogumkm.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.runComposeUiTest
import id.ac.itera.katalogumkm.data.contohProduk
import id.ac.itera.katalogumkm.data.contohUmkm
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class LayarKatalogUiTest {

    @Test
    fun daftarMenampilkanProdukYangDiberikan() = runComposeUiTest {
        setContent {
            LayarKatalog(semua = contohProduk.take(2), umkm = contohUmkm)
        }
        onNodeWithText("Keripik Pisang Coklat").assertIsDisplayed()
        onNodeWithText("Es Kopi Susu Gula Aren").assertIsDisplayed()
        onNodeWithText("2 dari 2 produk tersedia").assertIsDisplayed()
    }
}
