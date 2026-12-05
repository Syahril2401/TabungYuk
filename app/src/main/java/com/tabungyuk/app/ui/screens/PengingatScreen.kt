package com.tabungyuk.app.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tabungyuk.app.data.PengingatRepository
import com.tabungyuk.app.pengingat.AplikasiTerpasang
import com.tabungyuk.app.pengingat.DaftarAplikasi
import com.tabungyuk.app.pengingat.DeteksiAplikasiService
import com.tabungyuk.app.pengingat.IzinAksesPenggunaan
import com.tabungyuk.app.ui.components.KartuPesan
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Layar 4 — Pengingat.
 * Pengguna memilih sendiri aplikasi e-commerce / m-banking yang ingin dipantau,
 * memberi Akses Penggunaan, dan menyalakan/mematikan pemantauan.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PengingatScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val aplikasiDipantau by PengingatRepository.aplikasi.collectAsState()
    val pesanRepo by PengingatRepository.pesan.collectAsState()

    var punyaIzin by remember { mutableStateOf(IzinAksesPenggunaan.sudahDiberikan(context)) }
    var pemantauanAktif by remember { mutableStateOf(PengingatRepository.pemantauanAktif) }
    var daftarAplikasi by remember { mutableStateOf<List<AplikasiTerpasang>>(emptyList()) }
    var memuatAplikasi by remember { mutableStateOf(true) }
    var kataKunci by remember { mutableStateOf("") }

    val launcherNotifikasi = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { diberikan ->
        if (diberikan && pemantauanAktif && punyaIzin) {
            DeteksiAplikasiService.mulai(context)
        } else if (!diberikan) {
            PengingatRepository.pemantauanAktif = false
            pemantauanAktif = false
            DeteksiAplikasiService.hentikan(context)
        }
    }

    // Izin bisa berubah kapan saja lewat Pengaturan Android, jadi statusnya diperbarui berkala.
    LaunchedEffect(Unit) {
        while (true) {
            delay(2_000)
            val izinSekarang = IzinAksesPenggunaan.sudahDiberikan(context)
            punyaIzin = izinSekarang
            if (!izinSekarang && pemantauanAktif) {
                pemantauanAktif = false
                PengingatRepository.pemantauanAktif = false
                DeteksiAplikasiService.hentikan(context)
            }
        }
    }

    LaunchedEffect(Unit) {
        daftarAplikasi = withContext(Dispatchers.IO) { DaftarAplikasi.muat(context) }
        memuatAplikasi = false
    }

    val dipantau = remember(aplikasiDipantau) { aplikasiDipantau.associateBy { it.packageName } }
    val jumlahDipantau = aplikasiDipantau.count { it.aktif }
    val hasilPencarian = remember(daftarAplikasi, kataKunci) {
        if (kataKunci.isBlank()) daftarAplikasi
        else daftarAplikasi.filter {
            it.label.contains(kataKunci, ignoreCase = true) ||
                it.packageName.contains(kataKunci, ignoreCase = true)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Jeda belanja",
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
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "Pengingat sadar finansial",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Saat kamu membuka aplikasi pilihanmu, TabungYuk mengirim notifikasi " +
                                "singkat berisi progres targetmu. Notifikasi ini bisa diketuk untuk membuka " +
                                "halaman pengingat.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "TabungYuk tidak memblokir, menutup, atau mengendalikan aplikasi lain. " +
                                "Aplikasi juga tidak membaca isi layar, notifikasi, SMS, PIN, nomor rekening, " +
                                "maupun data transaksi milikmu.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "Akses Penggunaan",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = if (punyaIzin) {
                                "Akses sudah aktif. TabungYuk hanya memakainya untuk mengetahui " +
                                    "aplikasi mana yang sedang dibuka."
                            } else {
                                "Belum aktif. Tanpa izin ini TabungYuk tidak bisa mendeteksi aplikasi " +
                                    "yang sedang dibuka. Izin diaktifkan lewat Pengaturan Android."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(12.dp))
                        OutlinedButton(
                            onClick = { IzinAksesPenggunaan.bukaPengaturan(context) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (punyaIzin) "Buka Pengaturan Akses Penggunaan" else "Aktifkan Akses Penggunaan")
                        }
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Pantau aplikasi pilihan", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = if (pemantauanAktif) {
                                    "$jumlahDipantau aplikasi sedang dipantau."
                                } else {
                                    "Sedang nonaktif."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Switch(
                            checked = pemantauanAktif,
                            enabled = punyaIzin,
                            onCheckedChange = { nyala ->
                                PengingatRepository.pemantauanAktif = nyala
                                pemantauanAktif = nyala
                                if (nyala) {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED
                                    ) {
                                        launcherNotifikasi.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        DeteksiAplikasiService.mulai(context)
                                    }
                                } else {
                                    DeteksiAplikasiService.hentikan(context)
                                }
                            }
                        )
                    }
                }
            }

            if (!punyaIzin) {
                item {
                    KartuPesan(
                        pesan = "Aktifkan Akses Penggunaan dulu agar pemantauan bisa dinyalakan.",
                        labelAksi = "Buka Pengaturan",
                        onAksi = { IzinAksesPenggunaan.bukaPengaturan(context) }
                    )
                }
            }

            pesanRepo?.let { pesan ->
                item { KartuPesan(pesan = pesan, labelAksi = null, onAksi = null) }
            }

            item {
                Text(
                    text = "Pilih aplikasi yang ingin diingatkan",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(top = 4.dp)
                )
                Text(
                    text = "Contoh: aplikasi belanja online atau m-banking yang paling sering kamu buka.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            item {
                OutlinedTextField(
                    value = kataKunci,
                    onValueChange = { kataKunci = it },
                    label = { Text("Cari aplikasi") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (memuatAplikasi) {
                item {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
            }

            if (!memuatAplikasi && hasilPencarian.isEmpty()) {
                item {
                    Text(
                        text = "Tidak ada aplikasi yang cocok.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            items(hasilPencarian, key = { it.packageName }) { aplikasi ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Apps,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = aplikasi.label,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            text = aplikasi.packageName,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = dipantau[aplikasi.packageName]?.aktif == true,
                        onCheckedChange = { nyala ->
                            scope.launch {
                                PengingatRepository.setAktif(
                                    packageName = aplikasi.packageName,
                                    label = aplikasi.label,
                                    aktif = nyala
                                )
                            }
                        }
                    )
                }
            }

            item {
                Spacer(Modifier.height(8.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Yang perlu diketahui",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "• Deteksi bisa berbeda antarperangkat dan bergantung pada pengaturan " +
                                "hemat baterai.\n" +
                                "• Aplikasi yang sama tidak diingatkan lagi dalam 30 menit.\n" +
                                "• “Ingatkan nanti” menunda pengingat 30 menit untuk aplikasi tersebut.\n" +
                                "• Selalu ada notifikasi status selama pemantauan menyala, dan " +
                                "pemantauan berhenti sendiri kalau izin dicabut.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item { Spacer(Modifier.height(12.dp)) }
        }
    }
}
