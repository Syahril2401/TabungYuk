package com.tabungyuk.app.ui.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private val lokalId = Locale.forLanguageTag("id-ID")

/** Format angka rupiah sederhana: 2400000 -> "Rp2.400.000". */
fun formatRupiah(nominal: Long): String {
    val negatif = nominal < 0
    val angka = kotlin.math.abs(nominal).toString()
    val bagian = mutableListOf<String>()
    var sisa = angka
    while (sisa.length > 3) {
        bagian.add(0, sisa.takeLast(3))
        sisa = sisa.dropLast(3)
    }
    bagian.add(0, sisa)
    return if (negatif) "-Rp${bagian.joinToString(".")}" else "Rp${bagian.joinToString(".")}"
}

/**
 * Mengubah teks tanggal dari Supabase ("2026-10-18" atau "2026-10-18T07:12:00+00:00")
 * menjadi "18 Okt 2026". Mengembalikan teks asli bila tidak bisa dibaca.
 */
fun formatTanggal(nilai: String?): String {
    if (nilai.isNullOrBlank()) return "-"
    val tanggal = bacaTanggal(nilai) ?: return nilai
    return SimpleDateFormat("dd MMM yyyy", lokalId).format(tanggal)
}

/** "2026-10-18T07:12:00+00:00" -> "18 Okt 2026, 14:12" (waktu lokal perangkat). */
fun formatWaktu(iso: String?): String {
    if (iso.isNullOrBlank()) return "-"
    val tanggal = bacaTanggal(iso) ?: return iso
    return SimpleDateFormat("dd MMM yyyy, HH:mm", lokalId).format(tanggal)
}

/** "2026-10-18" -> "18 Oktober 2026" (Indonesia, aman di API 24+). */
fun formatTanggalPanjang(nilai: String?): String {
    if (nilai.isNullOrBlank()) return "-"
    val tanggal = bacaTanggal(nilai) ?: return nilai
    return SimpleDateFormat("d MMMM yyyy", lokalId).format(tanggal)
}

/** Contoh: "SELASA, 1 DESEMBER" untuk header Beranda (aman di API 24+). */
fun labelHariIniPanjang(sekarang: Date = Date()): String =
    SimpleDateFormat("EEEE, d MMMM", lokalId).format(sekarang).uppercase(lokalId)

/** Contoh: "2026-12" untuk bulan berjalan menurut tanggal perangkat (aman di API 24+). */
fun bulanIniIso(sekarang: Date = Date()): String =
    SimpleDateFormat("yyyy-MM", Locale.US).format(sekarang)

/** Contoh: "Desember 2026" untuk judul anggaran bulanan (aman di API 24+). */
fun labelBulanIni(sekarang: Date = Date()): String =
    SimpleDateFormat("MMMM yyyy", lokalId).format(sekarang)
        .replaceFirstChar { it.titlecase(lokalId) }

/** Mengubah waktu ISO 8601 transaksi menjadi "yyyy-MM-dd" di zona waktu lokal perangkat. */
fun tanggalIsoLokal(waktu: String): String? {
    val parsed = bacaTanggal(waktu) ?: return null
    return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(parsed)
}

/** Tanggal hari ini dalam format "yyyy-MM-dd". */
fun hariIniIso(sekarang: Date = Date()): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).format(sekarang)

/** Format durasi milidetik menjadi teks ringkas, mis. "45 mnt", "24 jam", "7 hari", atau "Aktif terus". */
fun formatDurasiSingkat(millis: Long): String {
    if (millis <= 0L) return "Aktif terus"
    val totalMenit = (millis + 59_999L) / 60_000L
    val hari = totalMenit / (24 * 60)
    val sisaJam = (totalMenit % (24 * 60)) / 60
    val sisaMenit = totalMenit % 60
    return when {
        hari > 0 && sisaJam > 0 -> "$hari hari $sisaJam jam"
        hari > 0 -> "$hari hari"
        sisaJam > 0 && sisaMenit > 0 -> "$sisaJam jam $sisaMenit mnt"
        sisaJam > 0 -> "$sisaJam jam"
        else -> "$sisaMenit mnt"
    }
}

/** Milidetik UTC (hasil DatePicker) -> "yyyy-MM-dd". */
fun millisUtcKeIso(millis: Long): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US)
        .apply { timeZone = TimeZone.getTimeZone("UTC") }
        .format(Date(millis))

/**
 * Membuat waktu transaksi ISO 8601 dari tanggal yang dipilih, memakai jam saat ini.
 * Contoh: "2026-10-18T14:30:00+07:00".
 */
fun waktuUntukTanggal(tanggalIso: String): String {
    val bagian = tanggalIso.split("-")
    val kalender = Calendar.getInstance()
    if (bagian.size == 3) {
        val tahun = bagian[0].toIntOrNull()
        val bulan = bagian[1].toIntOrNull()
        val hari = bagian[2].toIntOrNull()
        if (tahun != null && bulan != null && hari != null) {
            kalender.set(Calendar.YEAR, tahun)
            kalender.set(Calendar.MONTH, bulan - 1)
            kalender.set(Calendar.DAY_OF_MONTH, hari)
        }
    }
    return SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.US).format(Date(kalender.timeInMillis))
}

/** Mencoba beberapa pola tanggal/jam dan mengembalikan [Date] pertama yang cocok. */
private fun bacaTanggal(nilai: String): Date? {
    val bersih = nilai.replace(Regex("\\.\\d+"), "")
    val pola = listOf(
        "yyyy-MM-dd'T'HH:mm:ssXXX",
        "yyyy-MM-dd HH:mm:ssXXX",
        "yyyy-MM-dd'T'HH:mm:ss",
        "yyyy-MM-dd HH:mm:ss",
        "yyyy-MM-dd",
        "dd MMM yyyy"
    )
    for (satuPola in pola) {
        val hasil = runCatching {
            SimpleDateFormat(satuPola, Locale.US).parse(bersih)
        }.getOrNull() ?: runCatching {
            SimpleDateFormat(satuPola, lokalId).parse(bersih)
        }.getOrNull()
        if (hasil != null) return hasil
    }
    return null
}
