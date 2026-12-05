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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.tabungyuk.app.data.RekeningRepository
import com.tabungyuk.app.ui.util.formatRupiah

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun RekeningScreen(onBack: () -> Unit) {
    val rekening by RekeningRepository.rekening.collectAsState()
    var bank by remember { mutableStateOf("") }
    var nama by remember { mutableStateOf("") }
    var saldo by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val totalSaldo = rekening.sumOf { it.saldo }

    Scaffold(topBar = {
        TopAppBar(title = { Text("Rekening Saya") }, navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
            }
        })
    }) { inset ->
        LazyColumn(Modifier.fillMaxSize().padding(inset).padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Spacer(Modifier.height(4.dp))
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Total saldo yang kamu masukkan", style = MaterialTheme.typography.bodyMedium)
                        Text(formatRupiah(totalSaldo), style = MaterialTheme.typography.headlineMedium)
                    }
                }
            }
            item { Text("Tambah rekening manual", style = MaterialTheme.typography.titleMedium) }
            item { OutlinedTextField(bank, { bank = it; error = null }, label = { Text("Bank / e-wallet") }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
            item { OutlinedTextField(nama, { nama = it; error = null }, label = { Text("Nama rekening (mis. Tabungan utama)") }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
            item {
                OutlinedTextField(saldo, { value -> if (value.all(Char::isDigit)) { saldo = value; error = null } },
                    label = { Text("Saldo saat ini (Rp)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true, modifier = Modifier.fillMaxWidth())
            }
            item {
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                Button(onClick = {
                    val amount = saldo.toLongOrNull()
                    error = when {
                        bank.isBlank() -> "Nama bank atau e-wallet perlu diisi."
                        nama.isBlank() -> "Nama rekening perlu diisi."
                        amount == null -> "Masukkan saldo dalam angka."
                        else -> null
                    }
                    if (error == null && amount != null) {
                        RekeningRepository.tambah(bank, nama, amount)
                        bank = ""; nama = ""; saldo = ""
                    }
                }, modifier = Modifier.fillMaxWidth().height(48.dp)) { Text("Simpan rekening") }
            }
            item { Text("Daftar rekening", style = MaterialTheme.typography.titleMedium) }
            if (rekening.isEmpty()) item { Text("Belum ada rekening. Tambahkan saldo secara manual untuk melihat ringkasan multi-bank.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
            items(rekening, key = { it.id }) { account ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp)) {
                            Text(account.bank, style = MaterialTheme.typography.titleMedium)
                            Text(account.nama, style = MaterialTheme.typography.bodyMedium)
                            Text(formatRupiah(account.saldo), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                            TextButton(onClick = { RekeningRepository.hapus(account.id) }) { Text("Hapus rekening") }
                    }
                }
            }
            item {
                Text("Saldo rekening dimasukkan manual dan tidak disinkronkan otomatis dengan bank.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            item { Spacer(Modifier.height(12.dp)) }
        }
    }
}
