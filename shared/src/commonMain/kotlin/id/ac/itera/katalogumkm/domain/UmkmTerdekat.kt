package id.ac.itera.katalogumkm.domain

import id.ac.itera.katalogumkm.model.Umkm
import id.ac.itera.katalogumkm.platform.Koordinat
import kotlin.math.PI
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

data class UmkmDanJarak(val umkm: Umkm, val meter: Int)

// UMKM dengan jarak terkecil dari posisi pembeli.
// UMKM yang belum punya koordinat dilewati. Hasil null kalau daftarnya kosong.
fun umkmTerdekat(
    posisi: Koordinat,
    daftar: List<Umkm>,
    koordinat: Map<Int, Koordinat>
): UmkmDanJarak? =
    daftar.mapNotNull { u -> koordinat[u.id]?.let { UmkmDanJarak(u, jarakMeter(posisi, it)) } }
        .minByOrNull { it.meter }

// Rumus haversine: jarak dua titik di permukaan bumi, dalam meter.
// Modul memakai selisih kuadrat (cukup untuk membandingkan), di sini pakai haversine
// karena jaraknya juga ditampilkan ke pembeli.
fun jarakMeter(a: Koordinat, b: Koordinat): Int {
    val r = 6_371_000.0                       // jari-jari bumi, meter
    fun rad(derajat: Double) = derajat * PI / 180
    val dLat = rad(b.lat - a.lat)
    val dLon = rad(b.lon - a.lon)
    val h = sin(dLat / 2).pow(2) + cos(rad(a.lat)) * cos(rad(b.lat)) * sin(dLon / 2).pow(2)
    return (2 * r * asin(sqrt(h))).toInt()
}
