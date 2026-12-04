package id.ac.itera.katalogumkm.platform

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import android.os.Build
import android.os.CancellationSignal
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

class LokasiAndroid(private val context: Context) : PenyediaLokasi {

    @SuppressLint("MissingPermission")
    override suspend fun sekarang(): Koordinat? {
        val boleh = listOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ).any { context.checkSelfPermission(it) == PackageManager.PERMISSION_GRANTED }
        if (!boleh) return null

        val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val penyedia = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
            .filter { lm.isProviderEnabled(it) }
        if (penyedia.isEmpty()) return null

        penyedia.mapNotNull { lm.getLastKnownLocation(it) }
            .maxByOrNull { it.time }
            ?.let { return Koordinat(it.latitude, it.longitude) }

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return null
        return withTimeoutOrNull(10_000) {
            suspendCancellableCoroutine { lanjut ->
                val batal = CancellationSignal()
                lanjut.invokeOnCancellation { batal.cancel() }
                lm.getCurrentLocation(penyedia.first(), batal, context.mainExecutor) { lokasi ->
                    if (lanjut.isActive) {
                        lanjut.resume(lokasi?.let { Koordinat(it.latitude, it.longitude) })
                    }
                }
            }
        }
    }
}