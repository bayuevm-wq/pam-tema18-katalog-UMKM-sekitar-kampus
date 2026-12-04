package id.ac.itera.katalogumkm.domain

import id.ac.itera.katalogumkm.data.contohUmkm
import id.ac.itera.katalogumkm.platform.Koordinat
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class UmkmTerdekatTest {

    @Test
    fun memilihUmkmDenganJarakTerkecil() {
        // Koordinat buatan supaya test tidak berubah walau KOORDINAT_UMKM diganti titik asli
        val koordinat = mapOf(1 to Koordinat(0.0, 0.0), 3 to Koordinat(0.0, 0.001))
        val hasil = umkmTerdekat(Koordinat(0.0, 0.0009), contohUmkm, koordinat)
        assertEquals(3, hasil?.umkm?.id)
    }

    @Test
    fun tanpaKoordinatHasilnyaNull() {
        assertNull(umkmTerdekat(Koordinat(0.0, 0.0), contohUmkm, emptyMap()))
    }
}
