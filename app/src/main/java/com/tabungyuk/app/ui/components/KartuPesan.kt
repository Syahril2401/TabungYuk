package com.tabungyuk.app.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.tabungyuk.app.ui.theme.AmberAccent
import com.tabungyuk.app.ui.theme.ErrorRed

/**
 * Kartu pesan status: informasi (kuning) atau kegagalan jaringan (merah).
 * Dipakai agar pengguna tahu apa yang sedang terjadi pada data mereka.
 */
@Composable
fun KartuPesan(
    pesan: String,
    gagal: Boolean = false,
    labelAksi: String? = null,
    onAksi: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val warna = if (gagal) ErrorRed else AmberAccent
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = warna.copy(alpha = 0.10f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
            Text(
                text = pesan,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (labelAksi != null && onAksi != null) {
                Spacer(Modifier.height(2.dp))
                Row {
                    TextButton(onClick = onAksi) { Text(labelAksi) }
                }
            }
        }
    }
}
