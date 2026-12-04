package id.ac.itera.katalogumkm.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ac.itera.katalogumkm.ai.KATEGORI_PRODUK
import id.ac.itera.katalogumkm.ai.KISARAN_HARGA
import id.ac.itera.katalogumkm.model.Produk
import id.ac.itera.katalogumkm.model.Umkm
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun LayarAsisten(
    produk: List<Produk>,              // dari database, jadi tetap ada saat offline
    umkm: List<Umkm>,
    onPilih: (Int) -> Unit,
    vm: AsistenViewModel = koinViewModel()
) {
    val ui by vm.ui.collectAsState()
    val filter by vm.filter.collectAsState()
    var kebutuhan by rememberSaveable { mutableStateOf("") }
    val cocok = produk.filter(filter::cocok)
    val namaUmkm = umkm.associate { it.id to it.nama }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Asisten Belanja", fontSize = 28.sp, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = kebutuhan,
                    onValueChange = { kebutuhan = it.take(200) },
                    label = { Text("Kamu cari apa?") },
                    placeholder = { Text("misalnya: lapar, budget 10 ribu") },
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = { vm.minta(kebutuhan) },
                    enabled = ui != AsistenUiState.Memuat && kebutuhan.isNotBlank()
                ) { Text("Minta saran") }
                Text(
                    "Teks ini diproses layanan AI Google. Jangan tulis nama, NIM, atau nomor HP.",
                    fontSize = 12.sp, color = Color.Gray
                )
            }
        }

        item {
            when (val s = ui) {
                AsistenUiState.Kosong -> {}
                AsistenUiState.Memuat -> CircularProgressIndicator()
                is AsistenUiState.Saran -> KartuSaran(s.isi, onPakai = vm::pakai, onAbaikan = vm::abaikan)
                is AsistenUiState.Gagal -> Text(s.pesan, color = MaterialTheme.colorScheme.error)
            }
        }

        item { PanelFilter(filter, vm) }

        item { Text("${cocok.size} produk cocok", color = Color.Gray) }

        items(cocok, key = { it.id }) { p ->
            KartuProduk(
                produk = p,
                namaUmkm = namaUmkm[p.umkmId] ?: "UMKM tidak dikenal",
                onKlik = { onPilih(p.id) }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PanelFilter(filter: FilterBelanja, vm: AsistenViewModel) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            if (filter.dariAi) "Filter (diisi dari Saran AI, bisa diubah)" else "Filter",
            fontWeight = FontWeight.Bold
        )
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = filter.kategori == null, onClick = { vm.ubahKategori(null) }, label = { Text("Semua") })
            KATEGORI_PRODUK.forEach { k ->
                FilterChip(selected = filter.kategori == k, onClick = { vm.ubahKategori(k) }, label = { Text(k) })
            }
        }
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            KISARAN_HARGA.forEach { h ->
                FilterChip(selected = filter.kisaranHarga == h, onClick = { vm.ubahKisaran(h) }, label = { Text(h) })
            }
        }
        KolomTeks(label = "Kata kunci", value = filter.kataKunci, onValueChange = vm::ubahKataKunci)
        TextButton(onClick = vm::hapusFilter) { Text("Hapus filter") }
    }
}