package com.tabungyuk.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tabungyuk.app.model.JenisTransaksi
import com.tabungyuk.app.model.KategoriPengeluaran
import com.tabungyuk.app.model.TargetTabungan
import com.tabungyuk.app.model.Transaksi
import com.tabungyuk.app.ui.components.KameraScanStruk
import com.tabungyuk.app.ui.components.PengendaliKameraStruk
import com.tabungyuk.app.ui.util.formatRupiah
import com.tabungyuk.app.ui.util.formatTanggal
import com.tabungyuk.app.ui.util.formatTanggalPanjang
import com.tabungyuk.app.ui.util.labelBulanIni

@Composable
private fun NativePageHeader(
    title: String,
    onBack: () -> Unit,
    action: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Kembali",
                tint = FigmaInk
            )
        }
        Spacer(Modifier.width(4.dp))
        Text(
            text = title,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = FigmaInk,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (action != null) {
            Spacer(Modifier.width(4.dp))
            action()
        }
    }
}

@Composable
private fun NativeFieldLabel(text: String) {
    Text(
        text = text,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        color = FigmaInk,
        modifier = Modifier.padding(bottom = 6.dp)
    )
}

@Composable
private fun NativePickerBox(
    text: String,
    placeholder: Boolean = false,
    trailing: @Composable (() -> Unit)? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .border(1.dp, FigmaBorder, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = text,
            fontSize = 14.sp,
            color = if (placeholder) FigmaMuted else FigmaInk,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (trailing != null) {
            Spacer(Modifier.width(8.dp))
            trailing()
        }
    }
}

@Composable
private fun nativeTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color.White,
    focusedBorderColor = FigmaPrimary,
    unfocusedBorderColor = FigmaBorder,
    focusedTextColor = FigmaInk,
    unfocusedTextColor = FigmaInk,
    cursorColor = FigmaPrimary
)

@Composable
private fun NativePrimaryButton(
    text: String,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFF72B6F5),
            contentColor = Color.White
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
    ) {
        Text(text = text, fontSize = 15.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
internal fun AddTransactionPage(
    jenis: JenisTransaksi,
    onJenisChange: (JenisTransaksi) -> Unit,
    nominal: String,
    onNominalChange: (String) -> Unit,
    kategori: KategoriPengeluaran,
    targetTerpilih: TargetTabungan?,
    tanggalIso: String,
    catatan: String,
    onCatatanChange: (String) -> Unit,
    onPilihKategoriAtauTarget: () -> Unit,
    onPilihTanggal: () -> Unit,
    onBukaScanStruk: () -> Unit,
    onSimpan: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FigmaBg)
            .imePadding()
    ) {
        NativePageHeader(title = "Add Transaction", onBack = onBack)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Segmented toggle Pengeluaran vs Pemasukan
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(FigmaCardBlue)
                    .padding(4.dp)
            ) {
                val isKeluar = jenis == JenisTransaksi.PENGELUARAN
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isKeluar) Color.White else Color.Transparent)
                        .clickable { onJenisChange(JenisTransaksi.PENGELUARAN) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Pengeluaran",
                        fontSize = 14.sp,
                        fontWeight = if (isKeluar) FontWeight.Bold else FontWeight.Medium,
                        color = if (isKeluar) FigmaInk else FigmaMuted
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (!isKeluar) Color.White else Color.Transparent)
                        .clickable { onJenisChange(JenisTransaksi.MENABUNG) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Pemasukan",
                        fontSize = 14.sp,
                        fontWeight = if (!isKeluar) FontWeight.Bold else FontWeight.Medium,
                        color = if (!isKeluar) FigmaInk else FigmaMuted
                    )
                }
            }

            Column {
                NativeFieldLabel("Nominal")
                OutlinedTextField(
                    value = nominal,
                    onValueChange = { onNominalChange(it.filter(Char::isDigit)) },
                    prefix = { Text("Rp ", fontWeight = FontWeight.Bold, color = FigmaInk, fontSize = 20.sp) },
                    placeholder = { Text("0", fontSize = 20.sp, color = FigmaMuted) },
                    singleLine = true,
                    textStyle = androidx.compose.ui.text.TextStyle(
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = FigmaInk
                    ),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(16.dp),
                    colors = nativeTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Column {
                NativeFieldLabel(
                    if (jenis == JenisTransaksi.PENGELUARAN) "Kategori" else "Alokasi ke Target (opsional)"
                )
                val labelPilihan = if (jenis == JenisTransaksi.PENGELUARAN) {
                    kategori.label
                } else {
                    targetTerpilih?.let { "Target: ${it.nama}" } ?: "Pemasukan umum (tanpa target)"
                }
                NativePickerBox(
                    text = labelPilihan,
                    trailing = { Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null, tint = FigmaMuted) },
                    onClick = onPilihKategoriAtauTarget
                )
            }

            Column {
                NativeFieldLabel("Tanggal")
                NativePickerBox(
                    text = formatTanggalPanjang(tanggalIso),
                    trailing = { Icon(Icons.Filled.CalendarToday, contentDescription = null, tint = FigmaMuted, modifier = Modifier.size(18.dp)) },
                    onClick = onPilihTanggal
                )
            }

            Column {
                NativeFieldLabel("Catatan (opsional)")
                OutlinedTextField(
                    value = catatan,
                    onValueChange = onCatatanChange,
                    placeholder = { Text("Tambahkan catatan", color = FigmaMuted) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = nativeTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White)
                    .border(1.dp, FigmaBorder, RoundedCornerShape(16.dp))
                    .clickable(onClick = onBukaScanStruk)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Filled.DocumentScanner, contentDescription = null, tint = FigmaPrimaryDark, modifier = Modifier.size(20.dp))
                Text(
                    "Atau pindai struk dengan kamera / ML Kit",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = FigmaPrimaryDark
                )
            }

            Spacer(Modifier.height(8.dp))
        }

        Box(Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
            NativePrimaryButton(text = "Simpan Transaksi", onClick = onSimpan)
        }
    }
}

@Composable
internal fun ScanReceiptPage(
    punyaIzinKamera: Boolean,
    sedangMemproses: Boolean,
    kameraStruk: PengendaliKameraStruk,
    onMintaIzinKamera: () -> Unit,
    onAmbilFoto: () -> Unit,
    onPilihGaleri: () -> Unit,
    onIsiManual: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FigmaBg)
    ) {
        NativePageHeader(title = "Scan Receipt", onBack = onBack)

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 20.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(FigmaCardBlue)
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Text(
                    "Foto struk diproses langsung oleh ML Kit di perangkat dan selalu ditinjau sebelum disimpan.",
                    fontSize = 12.sp,
                    color = FigmaPrimaryDark
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(22.dp))
                    .background(FigmaInk)
            ) {
                if (punyaIzinKamera) {
                    KameraScanStruk(
                        pengendali = kameraStruk,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            "Pindai struk langsung di TabungYuk",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Izinkan akses kamera agar kamu bisa memotret struk langsung di layar ini. Gambar tidak dikirim ke server.",
                            fontSize = 12.5.sp,
                            color = FigmaCardBlue
                        )
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = onMintaIzinKamera,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = FigmaPrimary, contentColor = FigmaInk)
                        ) {
                            Text("Izinkan Kamera", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                if (sedangMemproses) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xCC07152E)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(18.dp))
                                .background(Color.White)
                                .padding(horizontal = 24.dp, vertical = 18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(30.dp), color = FigmaPrimary)
                            Spacer(Modifier.height(10.dp))
                            Text("Membaca struk dengan ML Kit...", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = FigmaInk)
                            Text("Diproses lokal di perangkat", fontSize = 11.sp, color = FigmaMuted)
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onPilihGaleri,
                    enabled = !sedangMemproses,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).height(46.dp)
                ) {
                    Text("Pilih dari Galeri", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = FigmaPrimaryDark)
                }
                OutlinedButton(
                    onClick = onIsiManual,
                    enabled = !sedangMemproses,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).height(46.dp)
                ) {
                    Text("Isi Manual", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = FigmaInk)
                }
            }
        }

        Box(Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
            NativePrimaryButton(
                text = when {
                    sedangMemproses -> "Sedang memindai..."
                    !punyaIzinKamera -> "Aktifkan Kamera untuk Pindai"
                    else -> "Ambil Foto & Pindai Struk"
                },
                enabled = !sedangMemproses,
                onClick = onAmbilFoto
            )
        }
    }
}

@Composable
internal fun ReviewReceiptPage(
    pesanOcr: String,
    catatan: String,
    onCatatanChange: (String) -> Unit,
    tanggalIso: String,
    kategori: KategoriPengeluaran,
    nominal: String,
    onNominalChange: (String) -> Unit,
    onPilihTanggal: () -> Unit,
    onPilihKategori: () -> Unit,
    onSimpan: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FigmaBg)
            .imePadding()
    ) {
        NativePageHeader(title = "Review Receipt", onBack = onBack)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(FigmaCardBlue)
                    .padding(14.dp)
            ) {
                Text(pesanOcr, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = FigmaPrimaryDark)
            }

            Column {
                NativeFieldLabel("Nama toko / keterangan")
                OutlinedTextField(
                    value = catatan,
                    onValueChange = onCatatanChange,
                    placeholder = { Text("Nama toko atau catatan", color = FigmaMuted) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = nativeTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(Modifier.weight(1f)) {
                    NativeFieldLabel("Tanggal")
                    NativePickerBox(text = formatTanggal(tanggalIso), onClick = onPilihTanggal)
                }
                Column(Modifier.weight(1f)) {
                    NativeFieldLabel("Kategori")
                    NativePickerBox(
                        text = kategori.label,
                        trailing = { Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null, tint = FigmaMuted) },
                        onClick = onPilihKategori
                    )
                }
            }

            Column {
                NativeFieldLabel("Total Pengeluaran (hasil OCR, dapat dikoreksi)")
                OutlinedTextField(
                    value = nominal,
                    onValueChange = { onNominalChange(it.filter(Char::isDigit)) },
                    prefix = { Text("Rp ", fontWeight = FontWeight.Bold, color = FigmaInk, fontSize = 20.sp) },
                    placeholder = { Text("0", fontSize = 20.sp, color = FigmaMuted) },
                    singleLine = true,
                    textStyle = androidx.compose.ui.text.TextStyle(
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = FigmaInk
                    ),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(16.dp),
                    colors = nativeTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(FigmaCardBlue)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text("Konfirmasi sebelum simpan", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = FigmaInk)
                val previewRp = nominal.toLongOrNull()?.let { formatRupiah(it) } ?: "Rp0"
                Text(
                    "Pengeluaran $previewRp • ${kategori.label} • ${formatTanggal(tanggalIso)}",
                    fontSize = 12.5.sp,
                    color = FigmaPrimaryDark
                )
                Text(
                    "Gambar dan teks OCR hanya diproses lokal di perangkat.",
                    fontSize = 11.5.sp,
                    color = FigmaMuted
                )
            }
        }

        Box(Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
            NativePrimaryButton(text = "Konfirmasi & Simpan", onClick = onSimpan)
        }
    }
}

@Composable
internal fun CreateGoalPage(
    namaTarget: String,
    onNamaTargetChange: (String) -> Unit,
    nominalTarget: String,
    onNominalTargetChange: (String) -> Unit,
    tenggatIso: String?,
    onPilihTenggat: () -> Unit,
    onHapusTenggat: () -> Unit,
    onSimpan: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FigmaBg)
            .imePadding()
    ) {
        NativePageHeader(title = "Create Goal", onBack = onBack)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column {
                NativeFieldLabel("Nama target tabungan")
                OutlinedTextField(
                    value = namaTarget,
                    onValueChange = onNamaTargetChange,
                    placeholder = { Text("Mis. Laptop kuliah, Liburan", color = FigmaMuted) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = nativeTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Column {
                NativeFieldLabel("Nominal target")
                OutlinedTextField(
                    value = nominalTarget,
                    onValueChange = { onNominalTargetChange(it.filter(Char::isDigit)) },
                    prefix = { Text("Rp ", fontWeight = FontWeight.Bold, color = FigmaInk, fontSize = 20.sp) },
                    placeholder = { Text("0", fontSize = 20.sp, color = FigmaMuted) },
                    singleLine = true,
                    textStyle = androidx.compose.ui.text.TextStyle(
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = FigmaInk
                    ),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(16.dp),
                    colors = nativeTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Column {
                NativeFieldLabel("Tenggat waktu (opsional)")
                NativePickerBox(
                    text = tenggatIso?.let { formatTanggalPanjang(it) } ?: "Pilih tenggat (opsional)",
                    placeholder = tenggatIso == null,
                    trailing = {
                        if (tenggatIso != null) {
                            Text(
                                "Hapus",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = FigmaRed,
                                modifier = Modifier.clickable(onClick = onHapusTenggat)
                            )
                        } else {
                            Icon(Icons.Filled.CalendarToday, contentDescription = null, tint = FigmaMuted, modifier = Modifier.size(18.dp))
                        }
                    },
                    onClick = onPilihTenggat
                )
            }

            val previewNominal = nominalTarget.toLongOrNull() ?: 0L
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(FigmaCardBlue)
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("Pratinjau target", fontSize = 12.sp, color = FigmaMuted)
                Text(
                    namaTarget.ifBlank { "Target tabungan baru" },
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = FigmaInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    "Sasaran: ${formatRupiah(previewNominal)}",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = FigmaPrimaryDark
                )
                Text(
                    "Tenggat: ${tenggatIso?.let { formatTanggal(it) } ?: "Tanpa tenggat"}",
                    fontSize = 12.5.sp,
                    color = FigmaMuted
                )
            }
        }

        Box(Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
            NativePrimaryButton(text = "Simpan Target", onClick = onSimpan)
        }
    }
}

@Composable
internal fun AddSavingsPage(
    goal: TargetTabungan?,
    nominalSetoran: String,
    onNominalSetoranChange: (String) -> Unit,
    tanggalSetoran: String,
    catatanSetoran: String,
    onCatatanSetoranChange: (String) -> Unit,
    onPilihTanggal: () -> Unit,
    onSimpan: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FigmaBg)
            .imePadding()
    ) {
        NativePageHeader(title = "Tambah Setoran", onBack = onBack)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (goal == null) {
                    Text("Belum ada target tabungan", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = FigmaInk)
                    Text("Buat target dahulu sebelum mencatat setoran.", fontSize = 12.5.sp, color = FigmaMuted)
                } else {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(goal.nama, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = FigmaInk)
                        Text("${goal.persentase}%", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = FigmaPrimaryDark)
                    }
                    LinearProgressIndicator(
                        progress = { goal.progres },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                        color = FigmaPrimary,
                        trackColor = FigmaBg
                    )
                    Text(
                        "${formatRupiah(goal.terkumpul)} dari ${formatRupiah(goal.nominalTarget)} • Sisa ${formatRupiah(goal.kurang)}",
                        fontSize = 12.sp,
                        color = FigmaMuted
                    )
                }
            }

            Column {
                NativeFieldLabel("Nominal setoran")
                OutlinedTextField(
                    value = nominalSetoran,
                    onValueChange = { onNominalSetoranChange(it.filter(Char::isDigit)) },
                    prefix = { Text("Rp ", fontWeight = FontWeight.Bold, color = FigmaInk, fontSize = 20.sp) },
                    placeholder = { Text("0", fontSize = 20.sp, color = FigmaMuted) },
                    singleLine = true,
                    textStyle = androidx.compose.ui.text.TextStyle(
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = FigmaInk
                    ),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(16.dp),
                    colors = nativeTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Column {
                NativeFieldLabel("Tanggal setoran")
                NativePickerBox(
                    text = formatTanggalPanjang(tanggalSetoran),
                    trailing = { Icon(Icons.Filled.CalendarToday, contentDescription = null, tint = FigmaMuted, modifier = Modifier.size(18.dp)) },
                    onClick = onPilihTanggal
                )
            }

            Column {
                NativeFieldLabel("Catatan setoran (opsional)")
                OutlinedTextField(
                    value = catatanSetoran,
                    onValueChange = onCatatanSetoranChange,
                    placeholder = { Text("Mis. Sisihan uang saku", color = FigmaMuted) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = nativeTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (goal != null) {
                val tambahan = nominalSetoran.toLongOrNull() ?: 0L
                val baruTerkumpul = goal.terkumpul + tambahan
                val persenBaru = if (goal.nominalTarget > 0L) {
                    ((baruTerkumpul.toFloat() / goal.nominalTarget).coerceIn(0f, 1f) * 100).toInt()
                } else 0
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(FigmaCardBlue)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("Pratinjau setelah setoran", fontSize = 12.sp, color = FigmaMuted)
                    Text("${formatRupiah(baruTerkumpul)} ($persenBaru%)", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = FigmaInk)
                    Text(
                        "Setoran menambah jumlah terkumpul target dan membuat catatan transaksi agar riwayat tetap konsisten.",
                        fontSize = 12.sp,
                        color = FigmaPrimaryDark
                    )
                }
            }
        }

        Box(Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
            NativePrimaryButton(text = "Simpan Setoran", onClick = onSimpan)
        }
    }
}

@Composable
internal fun SetBudgetPage(
    batasAnggaran: Map<KategoriPengeluaran, Long>,
    onEditKategori: (KategoriPengeluaran, Long) -> Unit,
    onSelesai: () -> Unit,
    onBack: () -> Unit
) {
    val totalBatas = batasAnggaran.values.sum()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FigmaBg)
    ) {
        NativePageHeader(title = "Atur Anggaran", onBack = onBack)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(FigmaCardBlue)
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("Periode bulanan: ${labelBulanIni()}", fontSize = 12.5.sp, color = FigmaMuted)
                Text(formatRupiah(totalBatas), fontSize = 26.sp, fontWeight = FontWeight.Bold, color = FigmaInk)
                Text("Ketuk kategori di bawah untuk mengatur atau menghapus batas bulanan.", fontSize = 12.sp, color = FigmaPrimaryDark)
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                KategoriPengeluaran.entries.forEach { item ->
                    val limit = batasAnggaran[item] ?: 0L
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onEditKategori(item, limit) }
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(item.label, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = FigmaInk)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(FigmaBg)
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = if (limit > 0L) formatRupiah(limit) else "Atur batas",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (limit > 0L) FigmaPrimaryDark else FigmaMuted
                            )
                        }
                    }
                }
            }
        }

        Box(Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
            NativePrimaryButton(text = "Selesai", onClick = onSelesai)
        }
    }
}

@Composable
internal fun SmartSpendingPage(
    targetAktif: TargetTabungan?,
    saldoTercatat: Long,
    barangEvaluasi: String,
    onBarangChange: (String) -> Unit,
    hargaEvaluasi: String,
    onHargaChange: (String) -> Unit,
    kategoriEvaluasi: KategoriPengeluaran,
    onPilihKategori: () -> Unit,
    onEvaluasi: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FigmaBg)
            .imePadding()
    ) {
        NativePageHeader(title = "Smart Spending", onBack = onBack)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(FigmaCardBlue)
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("Jeda sebelum belanja", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = FigmaInk)
                Text(
                    targetAktif?.let { "Target aktif: ${it.nama} (sisa ${formatRupiah(it.kurang)})" }
                        ?: "Belum ada target aktif. Evaluasi tetap membantu melihat dampak anggaran.",
                    fontSize = 12.5.sp,
                    color = FigmaPrimaryDark
                )
                Text("Saldo tercatat: ${formatRupiah(saldoTercatat)}", fontSize = 12.5.sp, color = FigmaMuted)
            }

            Column {
                NativeFieldLabel("Barang yang ingin dibeli")
                OutlinedTextField(
                    value = barangEvaluasi,
                    onValueChange = onBarangChange,
                    placeholder = { Text("Mis. Sepatu lari, Headset", color = FigmaMuted) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = nativeTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Column {
                NativeFieldLabel("Perkiraan harga")
                OutlinedTextField(
                    value = hargaEvaluasi,
                    onValueChange = { onHargaChange(it.filter(Char::isDigit)) },
                    prefix = { Text("Rp ", fontWeight = FontWeight.Bold, color = FigmaInk, fontSize = 20.sp) },
                    placeholder = { Text("0", fontSize = 20.sp, color = FigmaMuted) },
                    singleLine = true,
                    textStyle = androidx.compose.ui.text.TextStyle(
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = FigmaInk
                    ),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(16.dp),
                    colors = nativeTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Column {
                NativeFieldLabel("Kategori pengeluaran")
                NativePickerBox(
                    text = kategoriEvaluasi.label,
                    trailing = { Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null, tint = FigmaMuted) },
                    onClick = onPilihKategori
                )
            }
        }

        Box(Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
            NativePrimaryButton(text = "Evaluasi Pembelian", onClick = onEvaluasi)
        }
    }
}

@Composable
internal fun GoalDetailPage(
    goal: TargetTabungan?,
    riwayatSetoran: List<Transaksi>,
    onEdit: () -> Unit,
    onTambahSetoran: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FigmaBg)
    ) {
        NativePageHeader(
            title = goal?.nama ?: "Detail Target",
            onBack = onBack,
            action = if (goal != null) {
                {
                    TextButton(onClick = onEdit) {
                        Text(
                            text = "Edit",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = FigmaPrimaryDark
                        )
                    }
                }
            } else null
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (goal == null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(FigmaCardBlue)
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("Belum ada target tabungan", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = FigmaInk)
                    Text("Buat target terlebih dahulu untuk memantau progres dan mencatat setoran.", fontSize = 13.sp, color = FigmaMuted)
                }
            } else {
                val selesai = goal.kurang == 0L && goal.nominalTarget > 0L

                // Kartu progres utama: tanpa mengulang nama target agar tidak dobel dengan judul atas
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(FigmaCardBlue)
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Total terkumpul", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = FigmaPrimaryDark)
                        Text(
                            text = if (selesai) "Tercapai ✓" else "${goal.persentase}%",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selesai) FigmaGreen else FigmaPrimaryDark
                        )
                    }
                    Text(
                        text = formatRupiah(goal.terkumpul),
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = FigmaInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    LinearProgressIndicator(
                        progress = { goal.progres },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp)),
                        color = if (selesai) FigmaGreen else FigmaPrimary,
                        trackColor = Color.White
                    )
                    Text(
                        text = "Target ${formatRupiah(goal.nominalTarget)} • Sisa ${formatRupiah(goal.kurang)}",
                        fontSize = 12.5.sp,
                        color = FigmaPrimaryDark
                    )
                }

                // Kartu detail angka target
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(Color.White)
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Detail target", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = FigmaInk)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Nominal target", fontSize = 13.sp, color = FigmaMuted)
                        Text(formatRupiah(goal.nominalTarget), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = FigmaInk)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Sisa kekurangan", fontSize = 13.sp, color = FigmaMuted)
                        Text(formatRupiah(goal.kurang), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = FigmaInk)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Tenggat", fontSize = 13.sp, color = FigmaMuted)
                        Text(
                            text = goal.tenggat?.let { formatTanggal(it) } ?: "Tanpa tenggat",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = FigmaInk
                        )
                    }
                }

                // Riwayat setoran untuk target ini (satu judul bersih, tidak dobel)
                Text("Riwayat setoran", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = FigmaInk)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(Color.White)
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (riwayatSetoran.isEmpty()) {
                        Text(
                            text = "Belum ada setoran tercatat untuk target ini.",
                            fontSize = 13.sp,
                            color = FigmaMuted
                        )
                    } else {
                        riwayatSetoran.forEach { tx ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        text = tx.catatan.ifBlank { "Setoran tabungan" },
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = FigmaInk,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = formatTanggal(tx.waktu),
                                        fontSize = 11.5.sp,
                                        color = FigmaMuted
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "+${formatRupiah(tx.nominal)}",
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = FigmaGreen
                                )
                            }
                        }
                    }
                }

                Text(
                    text = "Setoran dicatat secara manual di TabungYuk, bukan transfer otomatis dari bank.",
                    fontSize = 11.5.sp,
                    color = FigmaMuted
                )
            }
        }

        if (goal != null) {
            Box(Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
                NativePrimaryButton(text = "+ Tambah Setoran", onClick = onTambahSetoran)
            }
        }
    }
}

@Composable
internal fun EditGoalPage(
    goal: TargetTabungan?,
    namaTarget: String,
    onNamaTargetChange: (String) -> Unit,
    nominalTarget: String,
    onNominalTargetChange: (String) -> Unit,
    tenggatIso: String?,
    onPilihTenggat: () -> Unit,
    onHapusTenggat: () -> Unit,
    onSimpan: () -> Unit,
    onMintaHapus: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FigmaBg)
            .imePadding()
    ) {
        NativePageHeader(title = "Edit Target", onBack = onBack)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column {
                NativeFieldLabel("Nama target tabungan")
                OutlinedTextField(
                    value = namaTarget,
                    onValueChange = onNamaTargetChange,
                    placeholder = { Text("Mis. Laptop kuliah, Liburan", color = FigmaMuted) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = nativeTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Column {
                NativeFieldLabel("Nominal target")
                OutlinedTextField(
                    value = nominalTarget,
                    onValueChange = { onNominalTargetChange(it.filter(Char::isDigit)) },
                    prefix = { Text("Rp ", fontWeight = FontWeight.Bold, color = FigmaInk, fontSize = 20.sp) },
                    placeholder = { Text("0", fontSize = 20.sp, color = FigmaMuted) },
                    singleLine = true,
                    textStyle = androidx.compose.ui.text.TextStyle(
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = FigmaInk
                    ),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(16.dp),
                    colors = nativeTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Column {
                NativeFieldLabel("Tenggat waktu (opsional)")
                NativePickerBox(
                    text = tenggatIso?.let { formatTanggalPanjang(it) } ?: "Pilih tenggat (opsional)",
                    placeholder = tenggatIso == null,
                    trailing = {
                        if (tenggatIso != null) {
                            Text(
                                "Hapus",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = FigmaRed,
                                modifier = Modifier.clickable(onClick = onHapusTenggat)
                            )
                        } else {
                            Icon(Icons.Filled.CalendarToday, contentDescription = null, tint = FigmaMuted, modifier = Modifier.size(18.dp))
                        }
                    },
                    onClick = onPilihTenggat
                )
            }

            val terkumpul = goal?.terkumpul ?: 0L
            val targetBaru = nominalTarget.toLongOrNull() ?: 0L
            val persenBaru = if (targetBaru > 0L) ((terkumpul.toFloat() / targetBaru).coerceIn(0f, 1f) * 100).toInt() else 0
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(FigmaCardBlue)
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("Pratinjau perubahan", fontSize = 12.sp, color = FigmaMuted)
                Text(
                    namaTarget.ifBlank { "Nama target" },
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = FigmaInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    "Terkumpul ${formatRupiah(terkumpul)} dari ${formatRupiah(targetBaru)} ($persenBaru%)",
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = FigmaPrimaryDark
                )
                Text(
                    "Tenggat: ${tenggatIso?.let { formatTanggal(it) } ?: "Tanpa tenggat"}",
                    fontSize = 12.sp,
                    color = FigmaMuted
                )
            }
        }

        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            NativePrimaryButton(text = "Simpan Perubahan", onClick = onSimpan)
            OutlinedButton(
                onClick = onMintaHapus,
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, FigmaRed),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("Hapus Target", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = FigmaRed)
            }
        }
    }
}

private data class OpsiDurasiJeda(
    val millis: Long,
    val judul: String,
    val deskripsi: String,
    val labelTombol: String
)

private val DAFTAR_DURASI_JEDA = listOf(
    OpsiDurasiJeda(
        millis = 60 * 60 * 1000L,
        judul = "1 Jam",
        deskripsi = "Jeda cepat saat tergoda promo atau flash sale",
        labelTombol = "Lanjutkan dengan 1 Jam"
    ),
    OpsiDurasiJeda(
        millis = 24 * 60 * 60 * 1000L,
        judul = "24 Jam (1 Hari)",
        deskripsi = "Aturan jeda 24 jam untuk menahan belanja impulsif",
        labelTombol = "Lanjutkan dengan 24 Jam"
    ),
    OpsiDurasiJeda(
        millis = 7L * 24 * 60 * 60 * 1000L,
        judul = "7 Hari (1 Minggu)",
        deskripsi = "Tantangan hemat mingguan atau saat tanggal tua",
        labelTombol = "Lanjutkan dengan 7 Hari"
    ),
    OpsiDurasiJeda(
        millis = 0L,
        judul = "Aktif Terus",
        deskripsi = "Tetap memantau sampai kamu matikan sendiri",
        labelTombol = "Lanjutkan (Aktif Terus)"
    )
)

@Composable
internal fun ChooseDurationPage(
    durasiTerpilihMillis: Long,
    onPilihDurasi: (Long) -> Unit,
    onLanjut: () -> Unit,
    onBack: () -> Unit
) {
    val opsiAktif = DAFTAR_DURASI_JEDA.firstOrNull { it.millis == durasiTerpilihMillis }
        ?: DAFTAR_DURASI_JEDA[1]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FigmaBg)
    ) {
        NativePageHeader(title = "Pilih Durasi Jeda", onBack = onBack)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Langkah 2 dari 3 • Pengingat Belanja",
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = FigmaPrimaryDark
            )
            Text(
                text = "Pilih lama pemantauan yang paling sesuai dengan kebiasaanmu. Kamu bisa mematikannya kapan saja.",
                fontSize = 13.5.sp,
                color = FigmaMuted,
                lineHeight = 19.sp
            )

            Spacer(Modifier.height(2.dp))

            DAFTAR_DURASI_JEDA.forEach { opsi ->
                val dipilih = opsi.millis == durasiTerpilihMillis
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (dipilih) FigmaCardBlue else Color.White)
                        .border(
                            width = if (dipilih) 1.5.dp else 1.dp,
                            color = if (dipilih) FigmaPrimary else FigmaBorder,
                            shape = RoundedCornerShape(18.dp)
                        )
                        .clickable { onPilihDurasi(opsi.millis) }
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = opsi.judul,
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = FigmaInk
                        )
                        Text(
                            text = opsi.deskripsi,
                            fontSize = 12.sp,
                            color = if (dipilih) FigmaPrimaryDark else FigmaMuted
                        )
                    }
                    if (dipilih) {
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "Dipilih ✓",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = FigmaPrimaryDark
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(FigmaCardBlue)
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Text(
                    text = "Pemantauan berjalan lokal di perangkat setelah izin Usage Access aktif, dan tidak memblokir aplikasi lain.",
                    fontSize = 12.sp,
                    color = FigmaPrimaryDark,
                    lineHeight = 17.sp
                )
            }
        }

        Box(Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
            NativePrimaryButton(text = opsiAktif.labelTombol, onClick = onLanjut)
        }
    }
}
