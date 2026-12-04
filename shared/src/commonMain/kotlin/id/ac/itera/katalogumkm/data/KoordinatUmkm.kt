package id.ac.itera.katalogumkm.data

import id.ac.itera.katalogumkm.platform.Koordinat

// Koordinat tiap UMKM, kuncinya id UMKM di contohUmkm.
// Angka di bawah PERKIRAAN di sekitar ITERA. Ganti dengan titik asli:
// buka Google Maps, tekan lama di lokasi warung, lalu salin angka "lintang, bujur".
val KOORDINAT_UMKM: Map<Int, Koordinat> = mapOf(
    1 to Koordinat(-5.3609, 105.3108),   // Warung Bu Sari, depan gerbang utama
    2 to Koordinat(-5.3560, 105.3128),   // Kopi Kampus, samping asrama
    3 to Koordinat(-5.3583, 105.3150),   // Fotocopy Berkah, dekat GKU
    4 to Koordinat(-5.3628, 105.3133)    // Dapur Mama Rina, jalan masuk kos
)
