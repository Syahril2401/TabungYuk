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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.tabungyuk.app.data.TabunganRepository
import com.tabungyuk.app.model.TargetTabungan
import com.tabungyuk.app.ui.components.KartuPesan
import com.tabungyuk.app.ui.theme.TealPrimary
import com.tabungyuk.app.ui.util.formatRupiah
import com.tabungyuk.app.ui.util.formatTanggal
import com.tabungyuk.app.ui.util.millisUtcKeIso
import kotlinx.coroutines.launch

/**
 * Layar 3 — Target Tabungan: daftar target beserta progresnya, dan form target baru.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TargetScreen() {
    val daftarTarget by TabunganRepository.target.collectAsState()
    val status by TabunganRepository.status.collectAsState()
    val scope = rememberCoroutineScope()

    var showForm by remember { mutableStateOf(false) }
    var namaTarget by remember { mutableStateOf("") }
    var jumlahTarget by remember { mutableStateOf("") }
    var tenggatIso by remember { mutableStateOf<String?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }
    var pesanError by remember { mutableStateOf<String?>(null) }
    var menyimpan by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Target Tabungan",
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
                Button(
                    onClick = {
                        showForm = !showForm
                        pesanError = null
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Icon(imageVector = Icons.Filled.Add, contentDescription = null)
                    Spacer(Modifier.padding(horizontal = 8.dp))
                    Text(
                        text = if (showForm) "Tutup Form" else "Buat Target Baru",
                        style = MaterialTheme.typography.labelLarge
                    )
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

            if (showForm) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(text = "Target Baru", style = MaterialTheme.typography.titleMedium)

                            OutlinedTextField(
                                value = namaTarget,
                                onValueChange = {
                                    namaTarget = it
                                    pesanError = null
                                },
                                label = { Text("Nama target") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = jumlahTarget,
                                onValueChange = { baru ->
                                    if (baru.all { it.isDigit() }) {
                                        jumlahTarget = baru
                                        pesanError = null
                                    }
                                },
                                label = { Text("Jumlah target (Rp)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = tenggatIso?.let { formatTanggal(it) } ?: "",
                                onValueChange = {},
                                label = { Text("Tenggat (opsional)") },
                                readOnly = true,
                                trailingIcon = {
                                    TextButton(onClick = { showDatePicker = true }) { Text("Pilih") }
                                },
                                modifier = Modifier.fillMaxWidth()
                            )

                            if (pesanError != null) {
                                Text(
                                    text = pesanError.orEmpty(),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }

                            Button(
                                onClick = {
                                    val jumlah = jumlahTarget.toLongOrNull()
                                    pesanError = when {
                                        namaTarget.isBlank() -> "Nama target tidak boleh kosong"
                                        jumlah == null || jumlah <= 0L -> "Jumlah target harus lebih dari 0"
                                        else -> null
                                    }
                                    if (pesanError == null && jumlah != null) {
                                        scope.launch {
                                            menyimpan = true
                                            TabunganRepository.tambahTarget(namaTarget, jumlah, tenggatIso)
                                            menyimpan = false
                                            namaTarget = ""
                                            jumlahTarget = ""
                                            tenggatIso = null
                                            showForm = false
                                        }
                                    }
                                },
                                enabled = !menyimpan,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                if (menyimpan) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp,
                                        color = Color.White
                                    )
                                    Spacer(Modifier.width(8.dp))
                                }
                                Text("Simpan Target")
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Daftar Target",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
                )
            }

            if (daftarTarget.isEmpty()) {
                item {
                    Text(
                        text = "Belum ada target. Tekan “Buat Target Baru” untuk mulai.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                items(daftarTarget, key = { it.id }) { target ->
                    TargetCard(target = target)
                }
            }

            item { Spacer(Modifier.height(12.dp)) }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { tenggatIso = millisUtcKeIso(it) }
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

/** Kartu satu target: nama, terkumpul/target, tenggat, progress bar + persentase. */
@Composable
private fun TargetCard(target: TargetTabungan) {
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = target.nama, style = MaterialTheme.typography.titleLarge)
                if (target.progres >= 1f) {
                    Text(
                        text = "Tercapai ✓",
                        style = MaterialTheme.typography.labelLarge,
                        color = TealPrimary,
                        fontWeight = FontWeight.Bold
                    )
                } else {
                    Text(
                        text = "${target.persentase}%",
                        style = MaterialTheme.typography.titleLarge,
                        color = TealPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Terkumpul ${formatRupiah(target.terkumpul)} dari ${formatRupiah(target.nominalTarget)}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (target.kurang > 0L) {
                Text(
                    text = "Kurang ${formatRupiah(target.kurang)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            target.tenggat?.let {
                Text(
                    text = "Tenggat: ${formatTanggal(it)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = { target.progres },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp),
                color = TealPrimary,
                trackColor = TealPrimary.copy(alpha = 0.15f)
            )
        }
    }
}
