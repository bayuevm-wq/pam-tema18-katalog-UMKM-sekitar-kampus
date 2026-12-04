package id.ac.itera.katalogumkm.ui

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class FormProdukUiStateTest {

    @Test
    fun formKosongTidakBisaDisimpan() {
        val state = FormProdukUiState()                  // Arrange
        val hasil = state.bisaSimpan                     // Act
        assertFalse(hasil)                               // Assert
    }

    @Test
    fun namaHanyaSpasiTidakBisaDisimpan() {
        val state = FormProdukUiState(nama = "     ", harga = "5000", stok = "10")
        assertFalse(state.bisaSimpan)
    }

    @Test
    fun namaHargaStokTerisiBisaDisimpan() {
        val state = FormProdukUiState(nama = "Es Teh", harga = "5000", stok = "10")
        assertTrue(state.bisaSimpan)
    }

    @Test
    fun sedangMenyimpanTidakBisaDisimpanLagi() {
        val state = FormProdukUiState(nama = "Es Teh", harga = "5000", stok = "10", sedangMenyimpan = true)
        assertFalse(state.bisaSimpan)
    }
}
