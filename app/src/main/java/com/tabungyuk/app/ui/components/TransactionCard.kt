package com.tabungyuk.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tabungyuk.app.model.JenisTransaksi
import com.tabungyuk.app.model.Transaksi
import com.tabungyuk.app.ui.theme.ErrorRed
import com.tabungyuk.app.ui.theme.TealPrimary
import com.tabungyuk.app.ui.util.formatRupiah
import com.tabungyuk.app.ui.util.formatTanggal

/**
 * Kartu satu baris transaksi: ikon jenis, label/kategori, tanggal, nominal.
 */
@Composable
fun TransactionCard(
    transaksi: Transaksi,
    modifier: Modifier = Modifier
) {
    val isMenabung = transaksi.jenis == JenisTransaksi.MENABUNG
    val warna = if (isMenabung) TealPrimary else ErrorRed
    val ikon = if (isMenabung) Icons.Filled.ArrowUpward else Icons.Filled.ArrowDownward

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Lingkaran ikon berisi warna sesuai jenis transaksi.
            Card(
                modifier = Modifier.size(40.dp),
                shape = CircleShape,
                colors = CardDefaults.cardColors(
                    containerColor = warna.copy(alpha = 0.12f)
                )
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = ikon,
                        contentDescription = transaksi.jenis.label,
                        tint = warna,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = transaksi.catatan.ifBlank { transaksi.jenis.label },
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = buildString {
                        append(transaksi.kategori?.label ?: transaksi.jenis.label)
                        append(" • ")
                        append(formatTanggal(transaksi.waktu))
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = (if (isMenabung) "+ " else "- ") + formatRupiah(transaksi.nominal),
                style = MaterialTheme.typography.titleMedium,
                color = warna,
                maxLines = 1
            )
        }
    }
}

/**
 * Baris ringkasan kecil (label kiri, nilai kanan) untuk kartu pengeluaran.
 */
@Composable
fun SummaryRow(
    label: String,
    nilai: String,
    modifier: Modifier = Modifier,
    warnaNilai: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = nilai,
            style = MaterialTheme.typography.titleMedium,
            color = warnaNilai
        )
    }
}
