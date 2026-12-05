package com.tabungyuk.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.tabungyuk.app.data.AuthRepository
import com.tabungyuk.app.data.HasilAuth
import com.tabungyuk.app.data.JenisPesan
import com.tabungyuk.app.data.PesanAuth
import com.tabungyuk.app.ui.theme.TealPrimary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Dua mode layar autentikasi: masuk ke akun lama atau mendaftar akun baru. */
private enum class ModeAuth { MASUK, DAFTAR }

/** Pola sederhana: ada teks, "@", domain, lalu titik dan akhiran. */
private val polaEmail = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")

private const val PESAN_AKUN_DIBUAT =
    "Akun berhasil dibuat. Periksa inbox atau folder spam untuk mengonfirmasi email sebelum masuk."

/** Jeda minimal antar-permintaan kirim ulang email konfirmasi. */
private const val JEDA_KIRIM_ULANG_DETIK = 60

/**
 * Layar masuk/daftar memakai Supabase Auth.
 * Hanya tampil bila Supabase sudah dikonfigurasi.
 */
@Composable
fun MasukScreen() {
    val scope = rememberCoroutineScope()

    var mode by remember { mutableStateOf(ModeAuth.MASUK) }
    var email by remember { mutableStateOf("") }
    var sandi by remember { mutableStateOf("") }
    var sedangProses by remember { mutableStateOf(false) }

    // Satu slot pesan, tetapi jenisnya eksplisit (sukses / informasi / kesalahan)
    // supaya pesan sukses tidak pernah tertukar dengan pesan error.
    var pesan by remember { mutableStateOf<PesanAuth?>(null) }
    var tawarkanKirimUlang by remember { mutableStateOf(false) }
    var sisaDetikKirimUlang by remember { mutableIntStateOf(0) }

    val modeDaftar = mode == ModeAuth.DAFTAR

    // Hitung mundur sederhana: tombol kirim ulang baru aktif setelah jeda selesai.
    LaunchedEffect(sisaDetikKirimUlang) {
        if (sisaDetikKirimUlang > 0) {
            delay(1_000)
            sisaDetikKirimUlang--
        }
    }

    /** Pesan kesalahan pertama pada isian, atau null bila isian sudah valid. */
    fun validasi(perluSandiPanjang: Boolean): String? {
        val emailBersih = email.trim()
        return when {
            emailBersih.isEmpty() -> "Email tidak boleh kosong"
            !polaEmail.matches(emailBersih) -> "Format email tidak valid"
            sandi.isEmpty() -> "Kata sandi tidak boleh kosong"
            perluSandiPanjang && sandi.length < 6 -> "Kata sandi minimal 6 karakter"
            else -> null
        }
    }

    /** Menampilkan kesalahan isian lokal tanpa menyentuh Supabase. */
    fun tampilkanMasalah(masalah: String) {
        pesan = PesanAuth(masalah, JenisPesan.ERROR)
        tawarkanKirimUlang = false
    }

    /**
     * Berpindah antara mode Masuk dan Daftar.
     * Isian email dan kata sandi sengaja tidak dihapus.
     */
    fun gantiMode(baru: ModeAuth) {
        mode = baru
        pesan = null
        tawarkanKirimUlang = false
    }

    fun jalankan(aksi: suspend () -> HasilAuth) {
        pesan = null
        tawarkanKirimUlang = false
        sedangProses = true
        scope.launch {
            when (val hasil = aksi()) {
                // Sesi aktif: layar ini akan tergantikan halaman utama.
                is HasilAuth.Sukses -> Unit
                is HasilAuth.PerluKonfirmasiEmail -> {
                    // Pendaftaran sukses; email konfirmasi boleh diminta ulang.
                    pesan = PesanAuth(PESAN_AKUN_DIBUAT, JenisPesan.SUKSES)
                    tawarkanKirimUlang = email.isNotBlank()
                }
                is HasilAuth.Gagal -> {
                    pesan = hasil.pesan
                    val bolehKirimUlang = hasil.tawarkanKirimUlang && email.isNotBlank()
                    tawarkanKirimUlang = bolehKirimUlang
                    // Hormati waktu tunggu dari server, tanpa mengirim ulang otomatis.
                    if (bolehKirimUlang) {
                        hasil.tungguDetik?.let { sisaDetikKirimUlang = it }
                    }
                }
            }
            sedangProses = false
        }
    }

    fun kirimUlang() {
        pesan = null
        sedangProses = true
        scope.launch {
            when (val hasil = AuthRepository.kirimUlangKonfirmasi(email.trim())) {
                is HasilAuth.Sukses -> {
                    // Baru boleh disebut terkirim setelah Supabase menerima permintaan.
                    pesan = PesanAuth(
                        "Email konfirmasi sudah dikirim ulang ke ${email.trim()}. " +
                            "Periksa inbox atau folder spam.",
                        JenisPesan.SUKSES
                    )
                    sisaDetikKirimUlang = JEDA_KIRIM_ULANG_DETIK
                }
                is HasilAuth.Gagal -> {
                    pesan = hasil.pesan
                    // Tombol tetap ada supaya bisa dicoba lagi setelah jeda.
                    tawarkanKirimUlang = true
                    sisaDetikKirimUlang = hasil.tungguDetik ?: JEDA_KIRIM_ULANG_DETIK
                }
                is HasilAuth.PerluKonfirmasiEmail -> Unit
            }
            sedangProses = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(40.dp))
        Text(
            text = if (modeDaftar) "Daftar akun TabungYuk" else "Masuk ke TabungYuk",
            style = MaterialTheme.typography.headlineMedium,
            color = TealPrimary,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = if (modeDaftar) {
                "Buat akun dengan email dan kata sandi, lalu konfirmasi lewat tautan yang " +
                    "dikirim ke emailmu."
            } else {
                "Masuk untuk menyinkronkan target dan catatanmu dengan Supabase."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = sandi,
            onValueChange = { sandi = it },
            label = { Text(if (modeDaftar) "Kata sandi (minimal 6 karakter)" else "Kata sandi") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth()
        )

        pesan?.let { pesanSekarang ->
            Text(
                text = pesanSekarang.teks,
                style = MaterialTheme.typography.bodyMedium,
                color = when (pesanSekarang.jenis) {
                    JenisPesan.SUKSES -> TealPrimary
                    JenisPesan.INFO -> MaterialTheme.colorScheme.onSurfaceVariant
                    JenisPesan.ERROR -> MaterialTheme.colorScheme.error
                }
            )
        }

        if (tawarkanKirimUlang) {
            OutlinedButton(
                onClick = { kirimUlang() },
                enabled = !sedangProses && sisaDetikKirimUlang == 0,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(
                    text = if (sisaDetikKirimUlang > 0) {
                        "Kirim ulang dalam $sisaDetikKirimUlang detik"
                    } else {
                        "Kirim ulang email konfirmasi"
                    }
                )
            }
        }

        Button(
            onClick = {
                val masalah = validasi(perluSandiPanjang = modeDaftar)
                when {
                    masalah != null -> tampilkanMasalah(masalah)
                    // Tombol utama mengikuti mode: masuk atau daftar.
                    modeDaftar -> jalankan { AuthRepository.daftar(email.trim(), sandi) }
                    else -> jalankan { AuthRepository.masuk(email.trim(), sandi) }
                }
            },
            enabled = !sedangProses,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            if (sedangProses) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                Spacer(Modifier.width(8.dp))
            }
            Text(if (modeDaftar) "Daftar akun" else "Masuk")
        }

        OutlinedButton(
            onClick = { gantiMode(if (modeDaftar) ModeAuth.MASUK else ModeAuth.DAFTAR) },
            enabled = !sedangProses,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Text(if (modeDaftar) "Sudah punya akun? Masuk" else "Daftar akun baru")
        }

        Spacer(Modifier.height(8.dp))
        Text(
            text = "TabungYuk tidak menyimpan PIN, nomor rekening, atau data login bank. " +
                "Hanya email dan catatan keuanganmu yang disimpan.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
