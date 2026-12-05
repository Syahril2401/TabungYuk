package com.tabungyuk.app.data

import android.content.Context
import com.tabungyuk.app.model.KategoriPengeluaran
import com.tabungyuk.app.model.Transaksi
import com.tabungyuk.app.ui.util.formatRupiah
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Date

/** Batas kategori dan pengecekan pelanggaran/peringatan awal anggaran yang disimpan di perangkat. */
object AnggaranRepository {
    private var prefs: android.content.SharedPreferences? = null
    private val _batas = MutableStateFlow<Map<KategoriPengeluaran, Long>>(
        KategoriPengeluaran.entries.associateWith { 0L }
    )
    val batas: StateFlow<Map<KategoriPengeluaran, Long>> = _batas.asStateFlow()

    fun init(context: Context) {
        prefs = context.applicationContext.getSharedPreferences("tabungyuk_anggaran", Context.MODE_PRIVATE)
        _batas.value = KategoriPengeluaran.entries.associateWith(::bacaDariPrefs)
    }

    private fun bacaDariPrefs(kategori: KategoriPengeluaran): Long =
        prefs?.getLong(kunci(kategori), 0L) ?: 0L

    fun baca(kategori: KategoriPengeluaran): Long = _batas.value[kategori] ?: bacaDariPrefs(kategori)

    fun semua(): Map<KategoriPengeluaran, Long> = _batas.value

    fun simpan(kategori: KategoriPengeluaran, nominal: Long) {
        val nilaiAman = nominal.coerceAtLeast(0L)
        prefs?.edit()?.putLong(kunci(kategori), nilaiAman)?.apply()
        _batas.value = _batas.value + (kategori to nilaiAman)
    }

    fun hapus(kategori: KategoriPengeluaran) = simpan(kategori, 0L)

    /**
     * Pesan untuk notifikasi aplikasi pantauan ketika belanja tercatat sudah mencapai
     * batas (>= 100%) atau mendekati batas (>= 80%, peringatan awal FR-05).
     */
    fun pesanJikaMelewati(transaksi: List<Transaksi>, sekarang: Date = Date()): String? {
        val status = RingkasanKeuangan.hitungStatusAnggaran(transaksi, _batas.value, sekarang)
        status.firstOrNull { it.level == LevelPeringatanAnggaran.TERLAMPAUI }?.let { item ->
            return "Anggaran ${item.kategori.label} sudah tercapai: ${formatRupiah(item.terpakai)} dari ${formatRupiah(item.batas)}."
        }
        status.firstOrNull { it.level == LevelPeringatanAnggaran.HAMPIR_HABIS }?.let { item ->
            return "Anggaran ${item.kategori.label} sudah terpakai ${item.persentase}% (${formatRupiah(item.terpakai)} dari ${formatRupiah(item.batas)})."
        }
        return null
    }

    private fun kunci(kategori: KategoriPengeluaran) = "batas_${kategori.name}"
}
