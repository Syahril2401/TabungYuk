package com.tabungyuk.app.ui.screens

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.tabungyuk.app.data.TabunganRepository
import com.tabungyuk.app.model.JenisTransaksi
import com.tabungyuk.app.model.KategoriPengeluaran
import com.tabungyuk.app.ocr.PembacaBuktiTransaksi
import com.tabungyuk.app.ui.util.formatTanggal
import com.tabungyuk.app.ui.util.hariIniIso
import com.tabungyuk.app.ui.util.millisUtcKeIso
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Layar — Tambah Transaksi.
 * Jenis (Menabung / Pengeluaran), nominal, kategori, tanggal, catatan,
 * pindai bukti dengan ML Kit Text Recognition, lalu simpan.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TambahTransaksiScreen(onSelesai: () -> Unit = {}) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val daftarTarget by TabunganRepository.target.collectAsState()

    var jenis by remember { mutableStateOf(JenisTransaksi.MENABUNG) }
    var nominalText by remember { mutableStateOf("") }
    var kategori by remember { mutableStateOf(KategoriPengeluaran.MAKAN) }
    var catatan by remember { mutableStateOf("") }
    var tanggalIso by remember { mutableStateOf(hariIniIso()) }
    var targetDipilih by remember { mutableStateOf<String?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }

    var pratinjau by remember { mutableStateOf<ImageBitmap?>(null) }
    var ocrMemuat by remember { mutableStateOf(false) }
    var pesanOcr by remember { mutableStateOf<String?>(null) }

    var pesanError by remember { mutableStateOf<String?>(null) }
    var menyimpan by remember { mutableStateOf(false) }

    val pemilihFoto = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                pratinjau = muatPratinjau(context, uri)
                ocrMemuat = true
                pesanOcr = null
                runCatching { PembacaBuktiTransaksi.baca(context, uri) }
                    .onSuccess { draf ->
                        draf.nominal?.let { nominalText = it.toString() }
                        draf.tanggalIso?.let { tanggalIso = it }
                        draf.keterangan?.let { if (catatan.isBlank()) catatan = it }
                        draf.kategori?.let { kategori = it }
                        pesanOcr = if (draf.teks.isBlank()) {
                            "Tidak ada teks yang terbaca. Coba foto yang lebih jelas atau isi manual."
                        } else {
                            "Hasil pembacaan hanya perkiraan. Periksa nominal, tanggal, dan keterangan sebelum menyimpan."
                        }
                    }
                    .onFailure {
                        pesanOcr = "Gagal membaca gambar. Coba lagi dengan foto yang lebih jelas, " +
                            "atau isi nominal dan tanggal secara manual."
                    }
                ocrMemuat = false
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Tambah Transaksi",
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
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Spacer(Modifier.height(4.dp))

            // --- Pilihan jenis transaksi ---
            Text(text = "Jenis Transaksi", style = MaterialTheme.typography.titleMedium)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                JenisTransaksi.entries.forEach { pilihan ->
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .selectable(
                                selected = jenis == pilihan,
                                role = Role.RadioButton,
                                onClick = {
                                    jenis = pilihan
                                    pesanError = null
                                }
                            )
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = jenis == pilihan,
                            onClick = {
                                jenis = pilihan
                                pesanError = null
                            }
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(text = pilihan.label, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }

            // --- Nominal rupiah ---
            OutlinedTextField(
                value = nominalText,
                onValueChange = { baru ->
                    if (baru.all { it.isDigit() }) {
                        nominalText = baru
                        pesanError = null
                    }
                },
                label = { Text("Nominal (Rupiah)") },
                prefix = { Text("Rp") },
                placeholder = { Text("0") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                isError = pesanError != null,
                modifier = Modifier.fillMaxWidth()
            )

            // --- Tanggal transaksi ---
            OutlinedTextField(
                value = formatTanggal(tanggalIso),
                onValueChange = {},
                label = { Text("Tanggal transaksi") },
                readOnly = true,
                trailingIcon = {
                    TextButton(onClick = { showDatePicker = true }) { Text("Pilih") }
                },
                modifier = Modifier.fillMaxWidth()
            )

            // --- Kategori (hanya untuk pengeluaran) ---
            if (jenis == JenisTransaksi.PENGELUARAN) {
                Text(text = "Kategori Pengeluaran", style = MaterialTheme.typography.titleMedium)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    KategoriPengeluaran.entries.chunked(2).forEach { baris ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            baris.forEach { item ->
                                FilterChip(
                                    selected = kategori == item,
                                    onClick = { kategori = item },
                                    label = { Text(item.label) }
                                )
                            }
                        }
                    }
                }
            }

            // --- Target (hanya untuk menabung) ---
            if (jenis == JenisTransaksi.MENABUNG && daftarTarget.isNotEmpty()) {
                Text(text = "Tambahkan ke target (opsional)", style = MaterialTheme.typography.titleMedium)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val pilihan = listOf<Pair<String?, String>>(null to "Tanpa target") +
                        daftarTarget.map { it.id to it.nama }
                    pilihan.chunked(2).forEach { baris ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            baris.forEach { (id, nama) ->
                                FilterChip(
                                    selected = targetDipilih == id,
                                    onClick = { targetDipilih = id },
                                    label = { Text(nama) }
                                )
                            }
                        }
                    }
                }
            }

            // --- Keterangan ---
            OutlinedTextField(
                value = catatan,
                onValueChange = { catatan = it },
                label = { Text("Keterangan (opsional)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // --- Pindai bukti transaksi (ML Kit Text Recognition) ---
            OutlinedButton(
                onClick = {
                    pemilihFoto.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                enabled = !ocrMemuat,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                if (ocrMemuat) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(imageVector = Icons.Filled.DocumentScanner, contentDescription = null)
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (ocrMemuat) "Membaca bukti..." else "Pindai Bukti Transaksi",
                    style = MaterialTheme.typography.labelLarge
                )
            }

            pratinjau?.let { gambar ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Image(
                        bitmap = gambar,
                        contentDescription = "Pratinjau bukti transaksi",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .padding(8.dp)
                    )
                }
            }

            Text(
                text = pesanOcr
                    ?: "Pilih foto/screenshot bukti transaksi. TabungYuk membacanya di perangkat dan mengisi draf di atas.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (pesanError != null) {
                Text(
                    text = pesanError.orEmpty(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }

            // --- Simpan ---
            Button(
                onClick = {
                    val nominal = nominalText.toLongOrNull()
                    pesanError = when {
                        nominalText.isBlank() -> "Nominal tidak boleh kosong"
                        nominal == null || nominal <= 0L -> "Nominal harus lebih dari 0"
                        else -> null
                    }
                    if (pesanError == null && nominal != null) {
                        menyimpan = true
                        scope.launch {
                            TabunganRepository.tambahTransaksi(
                                jenis = jenis,
                                nominal = nominal,
                                kategori = if (jenis == JenisTransaksi.PENGELUARAN) kategori else null,
                                catatan = catatan,
                                tanggalIso = tanggalIso,
                                targetId = if (jenis == JenisTransaksi.MENABUNG) targetDipilih else null
                            )
                            menyimpan = false
                            onSelesai()
                        }
                    }
                },
                enabled = !menyimpan,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                if (menyimpan) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = Color.White
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Text(text = "Simpan Transaksi", style = MaterialTheme.typography.labelLarge)
            }

            Spacer(Modifier.height(16.dp))
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { tanggalIso = millisUtcKeIso(it) }
                    showDatePicker = false
                }) { Text("Pilih") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Batal") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

/** Memuat gambar yang dipilih sebagai pratinjau berukuran layar. */
private suspend fun muatPratinjau(context: Context, uri: Uri): ImageBitmap? =
    withContext(Dispatchers.IO) {
        runCatching {
            context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
                ?.asImageBitmap()
        }.getOrNull()
    }
