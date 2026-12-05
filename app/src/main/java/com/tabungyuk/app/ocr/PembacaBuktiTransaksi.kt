package com.tabungyuk.app.ocr

import android.content.Context
import android.net.Uri
import com.google.android.gms.tasks.Task
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.TextRecognizer
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.tabungyuk.app.model.KategoriPengeluaran
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Draf hasil pembacaan bukti transaksi.
 * Semua nilai di sini masih perkiraan dan wajib diperiksa pengguna sebelum disimpan (FR-06).
 */
data class DrafBukti(
    val teks: String,
    val nominal: Long?,
    val tanggalIso: String?,
    val keterangan: String?,
    val kategori: KategoriPengeluaran? = null
)

/**
 * Membaca nominal, tanggal, toko/keterangan, dan usulan kategori dari foto/screenshot
 * bukti transaksi dengan ML Kit Text Recognition. Pemrosesan dilakukan di perangkat.
 */
object PembacaBuktiTransaksi {

    private val pengenal: TextRecognizer by lazy {
        TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    }

    suspend fun baca(context: Context, uri: Uri): DrafBukti {
        val gambar = withContext(Dispatchers.IO) {
            InputImage.fromFilePath(context, uri)
        }
        val teks = pengenal.process(gambar).tunggu().text
        return withContext(Dispatchers.Default) {
            parseTeks(teks)
        }
    }

    /** Membaca struk dari berkas foto sementara hasil kamera in-app, lalu menghapus berkasnya. */
    suspend fun bacaDariBerkasSementara(context: Context, berkas: java.io.File): DrafBukti {
        return try {
            baca(context, Uri.fromFile(berkas))
        } finally {
            withContext(Dispatchers.IO) { runCatching { berkas.delete() } }
        }
    }

    fun parseTeks(teks: String): DrafBukti = DrafBukti(
        teks = teks,
        nominal = cariNominal(teks),
        tanggalIso = cariTanggal(teks),
        keterangan = cariKeterangan(teks),
        kategori = tebakKategori(teks)
    )
}

private suspend fun <T> Task<T>.tunggu(): T = suspendCancellableCoroutine { lanjutan ->
    addOnSuccessListener { lanjutan.resume(it) }
    addOnFailureListener { lanjutan.resumeWithException(it) }
    addOnCanceledListener { lanjutan.cancel() }
}

// --- Pembacaan nominal ------------------------------------------------------

private val kataKunciNominal = listOf("grand total", "total", "jumlah", "nominal", "bayar", "transfer", "tagihan")
private val kataAbaikanNominal = listOf("kembalian", "kembali", "change", "poin", "point", "diskon", "hemat")

/** Kata yang menandakan baris ini kemungkinan memuat nominal utama. */
private val polaDenganMataUang = Regex("(?i)(?:rp|idr)\\.?\\s*([0-9][0-9.,]{2,})")
private val polaRibuan = Regex("[0-9]{1,3}(?:[.,][0-9]{3})+")

private fun cariNominal(teks: String): Long? {
    val kandidat = mutableListOf<Pair<Long, Int>>()

    for (baris in teks.lines()) {
        val barisKecil = baris.lowercase(Locale.US)
        if (kataAbaikanNominal.any { barisKecil.contains(it) }) continue
        val bobotBaris = when {
            barisKecil.contains("grand total") -> 4
            barisKecil.contains("total") && !barisKecil.contains("subtotal") -> 3
            kataKunciNominal.any { barisKecil.contains(it) } -> 2
            else -> 0
        }

        for (cocok in polaDenganMataUang.findAll(baris)) {
            keRupiah(cocok.groupValues[1])?.let { kandidat.add(it to (2 + bobotBaris)) }
        }
        if (bobotBaris > 0) {
            for (cocok in polaRibuan.findAll(baris)) {
                keRupiah(cocok.value)?.let { kandidat.add(it to (1 + bobotBaris)) }
            }
        }
    }

    // Cadangan: angka apa pun yang berformat ribuan.
    if (kandidat.isEmpty()) {
        for (cocok in polaRibuan.findAll(teks)) {
            keRupiah(cocok.value)?.let { kandidat.add(it to 0) }
        }
    }

    return kandidat.maxWithOrNull(compareBy({ it.second }, { it.first }))?.first
}

/** "1.200.000" / "1,200,000" / "12.500,00" -> 1200000. */
private fun keRupiah(teks: String): Long? {
    val bersih = teks.replace(Regex("[^0-9.,]"), "")
    if (bersih.isBlank()) return null
    val tanpaDesimal = bersih.replace(Regex("[.,][0-9]{2}$"), "")
    return tanpaDesimal.replace(Regex("[.,]"), "").toLongOrNull()?.takeIf { it > 0L }
}

// --- Pembacaan tanggal ------------------------------------------------------

private val namaBulan = mapOf(
    "jan" to 1, "feb" to 2, "mar" to 3, "apr" to 4, "mei" to 5, "may" to 5,
    "jun" to 6, "jul" to 7, "agu" to 8, "ags" to 8, "aug" to 8, "sep" to 9,
    "okt" to 10, "oct" to 10, "nov" to 11, "des" to 12, "dec" to 12
)

private val polaTanggalAngka = Regex("\\b(\\d{1,2})[/\\-.](\\d{1,2})[/\\-.](\\d{4})\\b")
private val polaTanggalBulan = Regex("\\b(\\d{1,2})\\s+([A-Za-z]{3,9})\\s+(\\d{4})\\b")
private val polaTanggalIso = Regex("\\b(\\d{4})-(\\d{2})-(\\d{2})\\b")

private fun cariTanggal(teks: String): String? {
    polaTanggalIso.find(teks)?.let { cocok ->
        buatTanggal(cocok.groupValues[1], cocok.groupValues[2], cocok.groupValues[3])?.let { return it }
    }

    for (cocok in polaTanggalAngka.findAll(teks)) {
        // Format Indonesia umumnya hari/bulan/tahun.
        buatTanggal(cocok.groupValues[3], cocok.groupValues[2], cocok.groupValues[1])?.let { return it }
    }

    for (cocok in polaTanggalBulan.findAll(teks)) {
        val bulan = namaBulan[cocok.groupValues[2].lowercase(Locale.US).take(3)] ?: continue
        buatTanggal(cocok.groupValues[3], bulan.toString(), cocok.groupValues[1])?.let { return it }
    }
    return null
}

private fun buatTanggal(tahun: String, bulan: String, hari: String): String? {
    val t = tahun.toIntOrNull() ?: return null
    val b = bulan.toIntOrNull() ?: return null
    val h = hari.toIntOrNull() ?: return null
    if (t !in 2000..2100 || b !in 1..12 || h !in 1..31) return null
    val valid = runCatching {
        Calendar.getInstance().apply {
            isLenient = false
            set(Calendar.YEAR, t)
            set(Calendar.MONTH, b - 1)
            set(Calendar.DAY_OF_MONTH, h)
            time
        }
        true
    }.getOrDefault(false)
    if (!valid) return null
    return String.format(Locale.US, "%04d-%02d-%02d", t, b, h)
}

// --- Pembacaan keterangan & usulan kategori ---------------------------------

private fun cariKeterangan(teks: String): String? =
    teks.lines()
        .map { it.trim() }
        .firstOrNull { baris ->
            baris.length in 3..40 &&
                baris.count { it.isLetter() } >= 4 &&
                baris.none { it.isDigit() }
        }

private val kataKunciKategori: Map<KategoriPengeluaran, List<String>> = mapOf(
    KategoriPengeluaran.MAKAN to listOf(
        "kopi", "coffee", "cafe", "resto", "warung", "makan", "minum", "bakery", "roti",
        "ayam", "bakso", "mie", "nasi", "tea", "boba", "indomaret", "alfamart", "gofood",
        "grabfood", "shopeefood", "starbucks", "fore", "kenangan", "kfc", "mcd", "hokben"
    ),
    KategoriPengeluaran.TRANSPORT to listOf(
        "grab", "gojek", "goride", "gocar", "uber", "maxim", "bluebird", "taxi", "taksi",
        "pertamina", "spbu", "shell", "bensin", "bbm", "parkir", "tol", "kai", "kereta",
        "transjakarta", "mrt", "lrt", "krl", "ojek"
    ),
    KategoriPengeluaran.KULIAH to listOf(
        "gramedia", "buku", "fotokopi", "fotocopy", "print", "atk", "stationery", "kampus",
        "kuliah", "universitas", "binus", "spp", "ukt", "kursus", "modul", "kertas"
    ),
    KategoriPengeluaran.HIBURAN to listOf(
        "xxi", "cgv", "cinepolis", "bioskop", "cinema", "netflix", "spotify", "youtube",
        "steam", "game", "playstation", "nintendo", "konser", "tiket", "karaoke", "billiard"
    )
)

private fun tebakKategori(teks: String): KategoriPengeluaran? {
    val kecil = teks.lowercase(Locale.US)
    return kataKunciKategori.entries.firstOrNull { (_, kataKunci) ->
        kataKunci.any { kecil.contains(it) }
    }?.key
}
