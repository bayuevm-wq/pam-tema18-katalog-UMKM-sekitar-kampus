package id.ac.itera.katalogumkm.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ac.itera.katalogumkm.model.Umkm
import id.ac.itera.katalogumkm.platform.rememberBukaPengaturan
import id.ac.itera.katalogumkm.platform.rememberMintaIzinLokasi

@Composable
fun KartuUmkmTerdekat(vm: TerdekatViewModel, umkm: List<Umkm>) {
    val ui by vm.ui.collectAsState()
    // Izin diminta TEPAT saat tombol ditekan, bukan saat aplikasi dibuka
    val mintaIzin = rememberMintaIzinLokasi { boleh -> vm.hasilIzin(boleh) }
    val bukaPengaturan = rememberBukaPengaturan()

    Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            when (val s = ui) {
                TerdekatUiState.Belum ->
                    Button(onClick = mintaIzin) { Text("Cari UMKM terdekat") }

                TerdekatUiState.Mencari ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(Modifier.size(20.dp))
                        Text("  Mencari lokasimu...")
                    }

                is TerdekatUiState.Ketemu -> {
                    Text("UMKM terdekat", fontWeight = FontWeight.Bold)
                    Text("${s.hasil.umkm.nama} (± ${s.hasil.meter} m)", fontSize = 18.sp)
                    Text(s.hasil.umkm.lokasi, color = Color.Gray)
                    TextButton(onClick = vm::tutup) { Text("Tutup") }
                }

                // Tetap berfungsi: katalog di bawah tetap bisa dipakai, ditambah daftar manual
                TerdekatUiState.IzinDitolak -> {
                    Text("Izin lokasi ditolak. Tidak apa-apa, pilih UMKM dari daftar berikut:")
                    DaftarLokasiUmkm(umkm)
                    Row {
                        TextButton(onClick = bukaPengaturan) { Text("Buka Pengaturan") }
                        TextButton(onClick = vm::tutup) { Text("Tutup") }
                    }
                }

                TerdekatUiState.TidakDapat -> {
                    Text("Lokasi belum bisa didapat. Pilih UMKM dari daftar berikut:")
                    DaftarLokasiUmkm(umkm)
                    Row {
                        TextButton(onClick = mintaIzin) { Text("Coba lagi") }
                        TextButton(onClick = vm::tutup) { Text("Tutup") }
                    }
                }
            }
        }
    }
}

// Jalur manual: nama UMKM beserta alamatnya
@Composable
private fun DaftarLokasiUmkm(umkm: List<Umkm>) {
    umkm.forEach { u -> Text("• ${u.nama}: ${u.lokasi}", fontSize = 13.sp) }
}