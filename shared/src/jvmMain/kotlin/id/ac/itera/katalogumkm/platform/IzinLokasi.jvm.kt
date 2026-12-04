package id.ac.itera.katalogumkm.platform

import androidx.compose.runtime.Composable

@Composable
actual fun rememberMintaIzinLokasi(hasil: (Boolean) -> Unit): () -> Unit = { hasil(true) }

@Composable
actual fun rememberBukaPengaturan(): () -> Unit = {}