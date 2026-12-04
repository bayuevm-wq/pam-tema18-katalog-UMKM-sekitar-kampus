package id.ac.itera.katalogumkm.platform

import androidx.compose.runtime.Composable

@Composable
expect fun rememberMintaIzinLokasi(hasil: (Boolean) -> Unit): () -> Unit

@Composable
expect fun rememberBukaPengaturan(): () -> Unit