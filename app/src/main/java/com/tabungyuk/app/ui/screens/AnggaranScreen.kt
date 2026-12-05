package com.tabungyuk.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.tabungyuk.app.data.AnggaranRepository
import com.tabungyuk.app.data.LevelPeringatanAnggaran
import com.tabungyuk.app.data.RingkasanKeuangan
import com.tabungyuk.app.data.TabunganRepository
import com.tabungyuk.app.model.KategoriPengeluaran
import com.tabungyuk.app.ui.util.formatRupiah
import com.tabungyuk.app.ui.util.labelBulanIni

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun AnggaranScreen(onBack: () -> Unit) {
    val transactions by TabunganRepository.transaksi.collectAsState()
    val limits by AnggaranRepository.batas.collectAsState()
    var category by remember { mutableStateOf(KategoriPengeluaran.MAKAN) }
    var input by remember {
        mutableStateOf((limits[KategoriPengeluaran.MAKAN] ?: 0L).takeIf { it > 0 }?.toString().orEmpty())
    }
    var error by remember { mutableStateOf<String?>(null) }
    val semuaStatus = remember(transactions, limits) {
        RingkasanKeuangan.hitungStatusAnggaran(transactions, limits)
    }
    val statusDipilih = semuaStatus.first { it.kategori == category }
    val spent = statusDipilih.terpakai
    val cap = statusDipilih.batas

    Scaffold(topBar = {
        TopAppBar(title = { Text("Anggaran Bulanan") }, navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
            }
        })
    }) { inset ->
        Column(Modifier.fillMaxSize().padding(inset).verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("Atur batas pengeluaran per kategori untuk ${labelBulanIni()}.",
                style = MaterialTheme.typography.bodyLarge)
            KategoriPengeluaran.entries.chunked(2).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { item ->
                        FilterChip(selected = category == item, onClick = {
                            category = item
                            input = (limits[item] ?: 0L).takeIf { it > 0 }?.toString().orEmpty()
                            error = null
                        }, label = { Text(item.label) })
                    }
                }
            }
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(category.label, style = MaterialTheme.typography.titleMedium)
                    Text("Pengeluaran bulan ini: ${formatRupiah(spent)}", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    if (cap > 0) {
                        LinearProgressIndicator(progress = { statusDipilih.rasio.coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth())
                        Text("Batas ${formatRupiah(cap)} • Sisa ${formatRupiah(statusDipilih.sisa)}")
                        if (statusDipilih.level == LevelPeringatanAnggaran.TERLAMPAUI) {
                            Text("Batas kategori terlampaui.", color = MaterialTheme.colorScheme.error)
                        } else if (statusDipilih.level == LevelPeringatanAnggaran.HAMPIR_HABIS) {
                            Text("Perhatian: anggaran kategori sudah terpakai ${statusDipilih.persentase}%.", color = MaterialTheme.colorScheme.error)
                        }
                    } else Text("Belum ada batas untuk kategori ini.")
                }
            }
            OutlinedTextField(value = input, onValueChange = { value -> if (value.all(Char::isDigit)) { input = value; error = null } },
                label = { Text("Batas ${category.label} (Rp)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true, modifier = Modifier.fillMaxWidth())
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Button(onClick = {
                val amount = input.toLongOrNull()
                if (amount == null || amount <= 0L) error = "Masukkan batas lebih dari Rp0."
                else {
                    AnggaranRepository.simpan(category, amount)
                    error = null
                }
            }, modifier = Modifier.fillMaxWidth().height(50.dp)) { Text("Simpan batas kategori") }
            Text("Ringkasan seluruh kategori", style = MaterialTheme.typography.titleMedium)
            semuaStatus.filter { it.batas > 0L }.forEach { status ->
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(status.kategori.label)
                        Text("${formatRupiah(status.terpakai)} / ${formatRupiah(status.batas)}")
                    }
                    LinearProgressIndicator(progress = { status.rasio.coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth())
                }
            }
            Spacer(Modifier.height(6.dp))
            Text("Anggaran dihitung dari transaksi yang kamu catat di TabungYuk, bukan dari rekening atau e-wallet.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(12.dp))
        }
    }
}
