package id.ac.itera.katalogumkm.platform

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

@Composable
actual fun rememberMintaIzinLokasi(hasil: (Boolean) -> Unit): () -> Unit {
    val izin = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { jawaban ->
        hasil(jawaban.values.any { it })
    }
    return {
        izin.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }
}

@Composable
actual fun rememberBukaPengaturan(): () -> Unit {
    val context = LocalContext.current
    return {
        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", context.packageName, null)
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }
}