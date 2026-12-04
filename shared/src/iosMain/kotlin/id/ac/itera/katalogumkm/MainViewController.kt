package id.ac.itera.katalogumkm

import androidx.compose.ui.window.ComposeUIViewController
import id.ac.itera.katalogumkm.data.DriverFactory
import id.ac.itera.katalogumkm.platform.LokasiPalsu

fun MainViewController() = ComposeUIViewController { App(DriverFactory(), LokasiPalsu()) }
