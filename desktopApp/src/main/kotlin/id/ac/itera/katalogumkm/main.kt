package id.ac.itera.katalogumkm

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import id.ac.itera.katalogumkm.data.DriverFactory
import id.ac.itera.katalogumkm.platform.LokasiDesktop

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "katalog UMKM",
    ) {
        App(DriverFactory(), LokasiDesktop(), System.getenv("GEMINI_API_KEY") ?: "")
    }
}