package com.tabungyuk.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tabungyuk.app.data.AuthRepository
import com.tabungyuk.app.data.RekeningRepository
import com.tabungyuk.app.data.RingkasanKeuangan
import com.tabungyuk.app.data.TabunganRepository
import com.tabungyuk.app.ui.components.KartuPesan
import com.tabungyuk.app.ui.components.TransactionCard
import com.tabungyuk.app.ui.theme.BlueDark
import com.tabungyuk.app.ui.theme.BluePrimary
import com.tabungyuk.app.ui.util.formatRupiah

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BerandaScreen(
    onTambahTabungan: () -> Unit,
    onLihatTarget: () -> Unit,
    onLihatTransaksi: () -> Unit,
    onLihatPengingat: () -> Unit,
    onLihatRekening: () -> Unit
) {
    val goals by TabunganRepository.target.collectAsState()
    val transactions by TabunganRepository.transaksi.collectAsState()
    val status by TabunganRepository.status.collectAsState()
    val rekening by RekeningRepository.rekening.collectAsState()
    val ringkasan = remember(transactions, goals) {
        RingkasanKeuangan.hitungBeranda(transactions, goals)
    }
    val activeGoal = ringkasan.targetAktif
    val name = AuthRepository.emailPengguna?.substringBefore("@")?.replaceFirstChar { it.uppercase() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("TABUNGYUK", style = MaterialTheme.typography.labelMedium, color = BlueDark)
                        Text("Hai${name?.let { ", $it" } ?: ""}!", style = MaterialTheme.typography.titleLarge)
                    }
                },
                actions = {
                    FilledTonalIconButton(onClick = onLihatPengingat) {
                        Icon(Icons.Filled.NotificationsActive, contentDescription = "Pengingat", tint = BlueDark)
                    }
                    Spacer(Modifier.size(12.dp))
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text("Langkah kecil hari ini, masa depan lebih cerah.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Column(Modifier.fillMaxWidth().padding(20.dp)) {
                        Text("Saldo tercatat di TabungYuk", style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(8.dp))
                        Text(formatRupiah(ringkasan.saldoTercatat), style = MaterialTheme.typography.headlineMedium,
                            color = BlueDark)
                        Spacer(Modifier.height(12.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text("Pemasukan bulan ini", style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(formatRupiah(ringkasan.pemasukanBulanIni), style = MaterialTheme.typography.titleMedium,
                                    color = BlueDark)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Pengeluaran bulan ini", style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(formatRupiah(ringkasan.pengeluaranBulanIni), style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp)) {
                        Text("Saldo semua rekening", style = MaterialTheme.typography.titleMedium)
                        Text(formatRupiah(rekening.sumOf { it.saldo }), style = MaterialTheme.typography.headlineSmall,
                            color = BlueDark)
                        Text("Saldo dimasukkan manual", style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                        TextButton(onClick = onLihatRekening) { Text("Kelola rekening") }
                    }
                }
            }
            if (status.memuat) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
            status.pesan?.let { message ->
                item {
                    KartuPesan(
                        pesan = message,
                        gagal = status.gagalJaringan,
                        labelAksi = if (status.gagalJaringan) "Coba lagi" else null,
                        onAksi = if (status.gagalJaringan) ({ TabunganRepository.muatUlang() }) else null
                    )
                }
            }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Row(Modifier.fillMaxWidth().padding(vertical = 16.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically) {
                        AksiCepat("Catat", Icons.Filled.Add, onTambahTabungan)
                        AksiCepat("Scan struk", Icons.Filled.DocumentScanner, onTambahTabungan)
                        AksiCepat("Target", Icons.Filled.Flag, onLihatTarget)
                        AksiCepat("Jeda belanja", Icons.Filled.NotificationsActive, onLihatPengingat)
                    }
                }
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically) {
                    Text("Target tabungan", style = MaterialTheme.typography.titleMedium)
                    TextButton(onClick = onLihatTarget) { Text("Lihat semua") }
                }
                if (activeGoal == null) {
                    KartuKosong("Mulai dengan satu target", "Tentukan tujuan tabungan pertamamu.",
                        "Buat target", onLihatTarget)
                } else {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(activeGoal.nama, style = MaterialTheme.typography.titleMedium)
                                Text("${activeGoal.persentase}%", color = BlueDark, fontWeight = FontWeight.Bold)
                            }
                            LinearProgressIndicator(
                                progress = { activeGoal.progres }, modifier = Modifier.fillMaxWidth().height(8.dp),
                                color = BluePrimary, trackColor = MaterialTheme.colorScheme.primaryContainer
                            )
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(formatRupiah(activeGoal.terkumpul), style = MaterialTheme.typography.labelMedium)
                                Text("dari ${formatRupiah(activeGoal.nominalTarget)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically) {
                    Text("Transaksi terbaru", style = MaterialTheme.typography.titleMedium)
                    TextButton(onClick = onLihatTransaksi) { Text("Lihat semua") }
                }
            }
            if (transactions.isEmpty()) {
                item { KartuKosong("Belum ada transaksi", "Catatanmu akan muncul di sini.",
                    "Tambah catatan", onTambahTabungan) }
            } else {
                items(transactions.take(3), key = { it.id }) { TransactionCard(it) }
            }
            item { Spacer(Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun AksiCepat(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        FilledTonalIconButton(onClick = onClick, modifier = Modifier.size(44.dp)) {
            Icon(icon, contentDescription = label, tint = BlueDark)
        }
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
internal fun KartuKosong(judul: String, isi: String, labelAksi: String, onAksi: () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(judul, style = MaterialTheme.typography.titleMedium)
            Text(isi, style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            androidx.compose.material3.OutlinedButton(onClick = onAksi, modifier = Modifier.fillMaxWidth()) {
                Text(labelAksi)
            }
        }
    }
}
