package id.ac.itera.katalogumkm

import androidx.compose.ui.window.ComposeUIViewController
import id.ac.itera.katalogumkm.data.DriverFactory
import id.ac.itera.katalogumkm.platform.LokasiPalsu
import id.ac.itera.katalogumkm.platform.LokasiIos

fun MainViewController() = ComposeUIViewController { App(DriverFactory(), LokasiIos(), "") }
