package com.tabungyuk.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tabungyuk.app.data.AnggaranRepository
import com.tabungyuk.app.data.RingkasanKeuangan
import com.tabungyuk.app.data.TabunganRepository
import com.tabungyuk.app.ui.theme.BluePrimary
import com.tabungyuk.app.ui.util.formatRupiah

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun InsightScreen(onBukaAnggaran: () -> Unit = {}, onEvaluasiBelanja: () -> Unit = {}) {
    val transactions by TabunganRepository.transaksi.collectAsState()
    val targets by TabunganRepository.target.collectAsState()
    val limits by AnggaranRepository.batas.collectAsState()
    val insight = remember(transactions, targets, limits) {
        RingkasanKeuangan.hitungInsight(transactions, targets, limits)
    }
    val maxCategory = insight.perKategori.maxOfOrNull { it.second }?.coerceAtLeast(1L) ?: 1L

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Insight", style = MaterialTheme.typography.titleLarge) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text("Pahami ke mana uangmu pergi • ${insight.rentangTanggal}", style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Column(Modifier.fillMaxWidth().padding(20.dp)) {
                        Text("Total pengeluaran tercatat", style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(8.dp))
                        Text(formatRupiah(insight.totalPengeluaran), style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface)
                        Text("Berdasarkan ${insight.jumlahTransaksi} transaksi (${insight.rentangTanggal})",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Ringkasan & saran tabungan", style = MaterialTheme.typography.titleMedium)
                        Text(insight.rekomendasi, style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            item { Text("Pengeluaran per kategori", style = MaterialTheme.typography.titleMedium) }
            if (insight.perKategori.isEmpty()) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Column(Modifier.fillMaxWidth().padding(20.dp)) {
                            Text("Belum ada data pengeluaran", fontWeight = FontWeight.SemiBold)
                            Text("Catat transaksi pengeluaran untuk melihat ringkasannya.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            } else {
                insight.perKategori.forEach { (category, amount) ->
                    item(key = category.name) {
                        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(category.label, style = MaterialTheme.typography.bodyLarge)
                                Text(formatRupiah(amount), style = MaterialTheme.typography.labelLarge)
                            }
                            LinearProgressIndicator(
                                progress = { amount.toFloat() / maxCategory },
                                modifier = Modifier.fillMaxWidth().height(8.dp),
                                color = BluePrimary,
                                trackColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        }
                    }
                }
            }
            item {
                Button(onClick = onBukaAnggaran, modifier = Modifier.fillMaxWidth()) {
                    Text("Atur anggaran bulanan")
                }
                androidx.compose.material3.OutlinedButton(onClick = onEvaluasiBelanja, modifier = Modifier.fillMaxWidth()) {
                    Text("Evaluasi pembelian")
                }
            }
            item {
                Text("Insight ini hanya menghitung catatan yang kamu masukkan; belum terhubung otomatis ke rekening.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 20.dp))
            }
        }
    }
}
