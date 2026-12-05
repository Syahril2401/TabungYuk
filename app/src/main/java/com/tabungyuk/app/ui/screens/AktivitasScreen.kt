package com.tabungyuk.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tabungyuk.app.data.TabunganRepository
import com.tabungyuk.app.model.JenisTransaksi
import com.tabungyuk.app.ui.components.KartuPesan
import com.tabungyuk.app.ui.components.SummaryRow
import com.tabungyuk.app.ui.components.TransactionCard
import com.tabungyuk.app.ui.theme.TealPrimary
import com.tabungyuk.app.ui.util.formatRupiah

/**
 * Layar 2 — Aktivitas: seluruh catatan tabungan dan pengeluaran pengguna.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AktivitasScreen(onTambah: () -> Unit) {
    val daftarTransaksi by TabunganRepository.transaksi.collectAsState()
    val status by TabunganRepository.status.collectAsState()

    val totalMenabung = daftarTransaksi
        .filter { it.jenis == JenisTransaksi.MENABUNG }
        .sumOf { it.nominal }
    val totalPengeluaran = daftarTransaksi
        .filter { it.jenis == JenisTransaksi.PENGELUARAN }
        .sumOf { it.nominal }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Aktivitas",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Spacer(Modifier.height(4.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        Text(
                            text = "Ringkasan",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(Modifier.height(10.dp))
                        SummaryRow(
                            label = "Total menabung",
                            nilai = formatRupiah(totalMenabung),
                            warnaNilai = TealPrimary
                        )
                        SummaryRow(
                            label = "Total pengeluaran",
                            nilai = formatRupiah(totalPengeluaran),
                            warnaNilai = MaterialTheme.colorScheme.error
                        )
                        SummaryRow(
                            label = "Jumlah catatan",
                            nilai = "${daftarTransaksi.size} transaksi"
                        )
                    }
                }
            }

            status.pesan?.let { pesan ->
                item {
                    KartuPesan(
                        pesan = pesan,
                        gagal = status.gagalJaringan,
                        labelAksi = if (status.gagalJaringan) "Coba lagi" else null,
                        onAksi = if (status.gagalJaringan) ({ TabunganRepository.muatUlang() }) else null
                    )
                }
            }

            item {
                Button(
                    onClick = onTambah,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = MaterialTheme.shapes.small
                ) {
                    Icon(imageVector = Icons.Filled.Add, contentDescription = null)
                    Spacer(Modifier.padding(horizontal = 8.dp))
                    Text(
                        text = "Tambah Transaksi",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            if (daftarTransaksi.isEmpty()) {
                item {
                    Text(
                        text = "Belum ada catatan. Transaksi yang kamu simpan akan muncul di sini.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                items(daftarTransaksi, key = { it.id }) { transaksi ->
                    TransactionCard(transaksi = transaksi)
                }
            }

            item { Spacer(Modifier.height(12.dp)) }
        }
    }
}
