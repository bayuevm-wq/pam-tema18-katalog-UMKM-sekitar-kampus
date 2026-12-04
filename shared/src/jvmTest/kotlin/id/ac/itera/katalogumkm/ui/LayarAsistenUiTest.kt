package id.ac.itera.katalogumkm.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.test.waitUntilExactlyOneExists
import id.ac.itera.katalogumkm.ai.AsistenGagal
import id.ac.itera.katalogumkm.data.contohProduk
import id.ac.itera.katalogumkm.data.contohUmkm
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class LayarAsistenUiTest {

    @Test
    fun asistenGagalMenampilkanPesanTanpaCrash() = runComposeUiTest {
        setContent {
            LayarAsisten(
                produk = contohProduk,
                umkm = contohUmkm,
                onPilih = {},
                vm = AsistenViewModel(AsistenGagal())
            )
        }
        onNodeWithText("Minta saran").assertIsNotEnabled()       // kolom masih kosong
        onNodeWithText("Kamu cari apa?").performTextInput("lapar, budget 10 ribu")
        onNodeWithText("Minta saran").performClick()
        // Coroutine berjalan di Main, jadi tunggu sampai pesan muncul (paling lama 3 detik)
        waitUntilExactlyOneExists(hasText("Saran AI belum bisa dibuat", substring = true), 3_000)
        onNodeWithText("Semua").assertExists()                   // filter tetap bisa dipakai
    }
}
