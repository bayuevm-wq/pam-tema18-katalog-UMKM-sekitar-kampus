package id.ac.itera.katalogumkm.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.runComposeUiTest
import id.ac.itera.katalogumkm.data.DrafUji
import id.ac.itera.katalogumkm.data.SumberUji
import id.ac.itera.katalogumkm.data.contohUmkm
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class FormProdukUiTest {

    @Test
    fun simpanAktifSetelahFormDiisi() = runComposeUiTest {
        setContent {
            FormProdukScreen(
                umkm = contohUmkm,
                onKembali = {},
                onTersimpan = {},
                vm = FormProdukViewModel(SumberUji(), DrafUji())   // tanpa jaringan, tanpa Koin
            )
        }
        onNodeWithText("Simpan").assertIsNotEnabled()            // cari, periksa
        onNodeWithText("Nama produk").performTextInput("Es Teh")  // cari, lakukan
        onNodeWithText("Harga (Rp)").performTextInput("5000")
        onNodeWithText("Stok").performTextInput("10")
        onNodeWithText("Simpan").assertIsEnabled()               // periksa
    }
}
