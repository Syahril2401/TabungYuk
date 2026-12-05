package com.tabungyuk.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.tabungyuk.app.data.TabunganRepository
import com.tabungyuk.app.ui.util.formatRupiah

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun EvaluasiBelanjaScreen(onBack: () -> Unit) {
    val goals by TabunganRepository.target.collectAsState()
    var item by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var checked by remember { mutableStateOf(false) }
    val amount = amountText.toLongOrNull()
    val goal = goals.firstOrNull { it.kurang > 0 }

    Scaffold(topBar = {
        TopAppBar(title = { Text("Jeda Sebelum Belanja") }, navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
            }
        })
    }) { inset ->
        Column(Modifier.fillMaxSize().padding(inset).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("Luangkan waktu sebentar untuk menilai apakah barang ini sesuai prioritasmu.",
                style = MaterialTheme.typography.bodyLarge)
            OutlinedTextField(item, { item = it; checked = false }, label = { Text("Barang yang ingin dibeli") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(
                amountText,
                { value -> if (value.all(Char::isDigit)) { amountText = value; checked = false } },
                label = { Text("Harganya (Rp)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            goal?.let {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Target: ${it.nama}", style = MaterialTheme.typography.titleMedium)
                        Text("Masih perlu ${formatRupiah(it.kurang)} untuk mencapai target.")
                        if (amount != null && amount > 0) Text("Barang ini setara dengan ${(amount.toDouble() / it.kurang.coerceAtLeast(1) * 100).toInt()}% dari sisa target.")
                    }
                }
            }
            if (checked) {
                Text(if (amount != null && goal != null && amount >= goal.kurang)
                    "Harga barang ini sama atau lebih besar dari sisa target tabungan. Mau menundanya?"
                else "Pertimbangkan apakah barang ini memang dibutuhkan dan sesuai anggaranmu.",
                    color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodyLarge)
            }
            Button(onClick = { checked = true }, enabled = item.isNotBlank() && (amount ?: 0) > 0,
                modifier = Modifier.fillMaxWidth().height(50.dp)) { Text("Evaluasi pembelian") }
            if (checked) {
                OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Tunda pembelian") }
                TextButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Saya tetap melanjutkan") }
            }
            Spacer(Modifier.height(4.dp))
            Text("TabungYuk hanya memberi pengingat dan tidak mengendalikan transaksi di aplikasi lain.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
