package com.tabungyuk.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tabungyuk.app.data.PengingatRepository
import com.tabungyuk.app.data.TabunganRepository
import com.tabungyuk.app.pengingat.DaftarAplikasi
import com.tabungyuk.app.ui.theme.TealPrimary
import com.tabungyuk.app.ui.util.formatRupiah
import kotlinx.coroutines.launch

/**
 * Halaman yang dibuka dari notifikasi pengingat.
 * Memberi tiga pilihan ringan: lanjut, ingatkan nanti, atau jangan ingatkan lagi.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PengingatIntervensiScreen(paket: String, onSelesai: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val daftarTarget by TabunganRepository.target.collectAsState()

    val namaAplikasi = remember(paket) { DaftarAplikasi.namaAplikasi(context, paket) }
    val target = daftarTarget.firstOrNull { it.kurang > 0L }
    val pesan = if (target != null) {
        "Target ${target.nama} masih kurang ${formatRupiah(target.kurang)}. Mau jeda sebentar sebelum lanjut?"
    } else {
        "Mau jeda sebentar sebelum lanjut? Menunda belanja sekali ini juga tidak masalah."
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Sebentar dulu",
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(8.dp))
            Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = null,
                tint = TealPrimary,
                modifier = Modifier.height(56.dp)
            )
            Text(
                text = "$namaAplikasi baru saja dibuka",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.align(Alignment.Start)
            )
            Text(
                text = pesan,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.align(Alignment.Start)
            )

            if (target != null) {
                Text(
                    text = "Terkumpul ${formatRupiah(target.terkumpul)} dari ${formatRupiah(target.nominalTarget)} (${target.persentase}%).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.Start)
                )
            }

            Spacer(Modifier.height(4.dp))

            Button(
                onClick = {
                    context.packageManager.getLaunchIntentForPackage(paket)?.let(context::startActivity)
                    onSelesai()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("Lanjut")
            }

            OutlinedButton(
                onClick = {
                    PengingatRepository.tunda(
                        packageName = paket,
                        millis = System.currentTimeMillis() + PengingatRepository.DURASI_TUNDA_MILLIS
                    )
                    onSelesai()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("Ingatkan nanti (30 menit)")
            }

            TextButton(
                onClick = {
                    scope.launch {
                        PengingatRepository.setAktif(
                            packageName = paket,
                            label = namaAplikasi,
                            aktif = false
                        )
                        onSelesai()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Jangan ingatkan untuk aplikasi ini")
            }

            Text(
                text = "TabungYuk hanya mengirim pengingat. Aplikasi ini tidak memblokir atau menutup " +
                    "$namaAplikasi.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
