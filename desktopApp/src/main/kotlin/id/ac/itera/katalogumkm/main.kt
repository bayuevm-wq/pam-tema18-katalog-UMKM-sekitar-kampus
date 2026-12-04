package id.ac.itera.katalogumkm

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import id.ac.itera.katalogumkm.data.DriverFactory
import id.ac.itera.katalogumkm.platform.LokasiPalsu

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "katalog UMKM",
    ) {
        App(DriverFactory(), LokasiPalsu())
    }
}