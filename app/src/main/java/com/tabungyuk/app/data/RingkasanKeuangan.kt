package com.tabungyuk.app.data

import com.tabungyuk.app.model.JenisTransaksi
import com.tabungyuk.app.model.KategoriPengeluaran
import com.tabungyuk.app.model.TargetTabungan
import com.tabungyuk.app.model.Transaksi
import com.tabungyuk.app.ui.util.formatRupiah
import com.tabungyuk.app.ui.util.formatTanggal
import com.tabungyuk.app.ui.util.tanggalIsoLokal
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class LevelPeringatanAnggaran { BELUM_DIATUR, AMAN, HAMPIR_HABIS, TERLAMPAUI }

data class StatusAnggaranKategori(
    val kategori: KategoriPengeluaran,
    val batas: Long,
    val terpakai: Long
) {
    val sisa: Long get() = (batas - terpakai).coerceAtLeast(0L)
    val rasio: Float get() = if (batas <= 0L) 0f else (terpakai.toFloat() / batas).coerceAtLeast(0f)
    val persentase: Int get() = (rasio * 100f).toInt()
    val level: LevelPeringatanAnggaran
        get() = when {
            batas <= 0L -> LevelPeringatanAnggaran.BELUM_DIATUR
            terpakai >= batas -> LevelPeringatanAnggaran.TERLAMPAUI
            rasio >= AMBANG_PERINGATAN_AWAL -> LevelPeringatanAnggaran.HAMPIR_HABIS
            else -> LevelPeringatanAnggaran.AMAN
        }

    companion object {
        const val AMBANG_PERINGATAN_AWAL = 0.8f
    }
}

data class RingkasanBeranda(
    val saldoTercatat: Long,
    val pemasukanBulanIni: Long,
    val pengeluaranBulanIni: Long,
    /** Pengeluaran Senin (indeks 0) sampai Minggu (indeks 6) pada minggu berjalan. */
    val pengeluaranMingguan: List<Long>,
    val totalMingguIni: Long,
    val totalMingguLalu: Long,
    val targetAktif: TargetTabungan?
)

data class RingkasanInsight(
    val totalPengeluaran: Long,
    val totalPemasukan: Long,
    val jumlahTransaksi: Int,
    val rentangTanggal: String,
    val perKategori: List<Pair<KategoriPengeluaran, Long>>,
    val kategoriTerbesar: Pair<KategoriPengeluaran, Long>?,
    val rekomendasi: String
)

/**
 * Perhitungan deterministik untuk Beranda, Target, Anggaran, dan Insight.
 * Seluruh fungsi aman untuk Android API 24+ (menggunakan Calendar, tanpa java.time).
 */
object RingkasanKeuangan {

    /**
     * Memilih target aktif: target pertama yang belum selesai (kurang > 0).
     * Target selesai tidak terus dipilih jika masih ada target yang belum selesai (FR-04).
     */
    fun pilihTargetAktif(daftarTarget: List<TargetTabungan>): TargetTabungan? =
        daftarTarget.firstOrNull { it.kurang > 0L } ?: daftarTarget.firstOrNull()

    fun hitungBeranda(
        transaksi: List<Transaksi>,
        target: List<TargetTabungan>,
        sekarang: Date = Date()
    ): RingkasanBeranda {
        val saldoTercatat = transaksi.sumOf {
            if (it.jenis == JenisTransaksi.MENABUNG) it.nominal else -it.nominal
        }

        val bulanIni = SimpleDateFormat("yyyy-MM", Locale.US).format(sekarang)
        val tanggalMingguIni = daftarTanggalMingguBerjalan(sekarang)
        val tanggalMingguLalu = daftarTanggalMingguSebelumnya(sekarang).toSet()

        var pemasukanBulanIni = 0L
        var pengeluaranBulanIni = 0L
        val pengeluaranHarian = LongArray(7)
        var totalMingguLalu = 0L

        val indeksHariMingguIni = tanggalMingguIni.withIndex().associate { it.value to it.index }

        for (tx in transaksi) {
            val tglIso = tanggalIsoLokal(tx.waktu) ?: continue
            if (tglIso.startsWith(bulanIni)) {
                if (tx.jenis == JenisTransaksi.MENABUNG) {
                    pemasukanBulanIni += tx.nominal
                } else {
                    pengeluaranBulanIni += tx.nominal
                }
            }
            if (tx.jenis == JenisTransaksi.PENGELUARAN) {
                indeksHariMingguIni[tglIso]?.let { idx ->
                    pengeluaranHarian[idx] += tx.nominal
                }
                if (tglIso in tanggalMingguLalu) {
                    totalMingguLalu += tx.nominal
                }
            }
        }

        val mingguan = pengeluaranHarian.toList()
        return RingkasanBeranda(
            saldoTercatat = saldoTercatat,
            pemasukanBulanIni = pemasukanBulanIni,
            pengeluaranBulanIni = pengeluaranBulanIni,
            pengeluaranMingguan = mingguan,
            totalMingguIni = mingguan.sum(),
            totalMingguLalu = totalMingguLalu,
            targetAktif = pilihTargetAktif(target)
        )
    }

    fun hitungStatusAnggaran(
        transaksi: List<Transaksi>,
        batasKategori: Map<KategoriPengeluaran, Long>,
        sekarang: Date = Date()
    ): List<StatusAnggaranKategori> {
        val bulanIni = SimpleDateFormat("yyyy-MM", Locale.US).format(sekarang)
        val pengeluaranBulanIni = transaksi.filter { tx ->
            tx.jenis == JenisTransaksi.PENGELUARAN &&
                (tanggalIsoLokal(tx.waktu)?.startsWith(bulanIni) == true)
        }
        return KategoriPengeluaran.entries.map { kategori ->
            val terpakai = pengeluaranBulanIni
                .filter { (it.kategori ?: KategoriPengeluaran.LAINNYA) == kategori }
                .sumOf { it.nominal }
            StatusAnggaranKategori(
                kategori = kategori,
                batas = batasKategori[kategori] ?: 0L,
                terpakai = terpakai
            )
        }
    }

    fun hitungInsight(
        transaksi: List<Transaksi>,
        target: List<TargetTabungan>,
        batasKategori: Map<KategoriPengeluaran, Long>,
        sekarang: Date = Date()
    ): RingkasanInsight {
        val tanggalTerurut = transaksi.mapNotNull { tanggalIsoLokal(it.waktu) }.sorted()
        val rentang = when {
            tanggalTerurut.isEmpty() -> "Belum ada catatan transaksi"
            tanggalTerurut.first() == tanggalTerurut.last() -> "Data ${formatTanggal(tanggalTerurut.first())}"
            else -> "${formatTanggal(tanggalTerurut.first())} – ${formatTanggal(tanggalTerurut.last())}"
        }

        val pengeluaran = transaksi.filter { it.jenis == JenisTransaksi.PENGELUARAN }
        val totalPengeluaran = pengeluaran.sumOf { it.nominal }
        val totalPemasukan = transaksi.filter { it.jenis == JenisTransaksi.MENABUNG }.sumOf { it.nominal }

        val perKategori = pengeluaran
            .groupBy { it.kategori ?: KategoriPengeluaran.LAINNYA }
            .map { (kat, items) -> kat to items.sumOf { it.nominal } }
            .sortedByDescending { it.second }

        val terbesar = perKategori.firstOrNull()
        val statusAnggaran = hitungStatusAnggaran(transaksi, batasKategori, sekarang)
        val terlampaui = statusAnggaran.firstOrNull { it.level == LevelPeringatanAnggaran.TERLAMPAUI }
        val hampirHabis = statusAnggaran.firstOrNull { it.level == LevelPeringatanAnggaran.HAMPIR_HABIS }
        val targetAktif = pilihTargetAktif(target)

        val rekomendasi = when {
            transaksi.isEmpty() ->
                "Mulai catat pemasukan dan pengeluaranmu agar TabungYuk dapat menampilkan pola belanja dan rekomendasi tabungan."
            terlampaui != null ->
                "Pengeluaran ${terlampaui.kategori.label} bulan ini (${formatRupiah(terlampaui.terpakai)}) sudah mencapai batas ${formatRupiah(terlampaui.batas)}. Pertimbangkan menahan belanja kategori ini sementara."
            hampirHabis != null ->
                "Anggaran ${hampirHabis.kategori.label} sudah terpakai ${hampirHabis.persentase}% (${formatRupiah(hampirHabis.terpakai)} dari ${formatRupiah(hampirHabis.batas)}). Sisa ${formatRupiah(hampirHabis.sisa)} untuk bulan ini."
            terbesar != null && targetAktif != null && targetAktif.kurang > 0L -> {
                val hemat10 = (terbesar.second / 10L).coerceAtLeast(1_000L)
                "Kategori terbesar adalah ${terbesar.first.label} (${formatRupiah(terbesar.second)}). Menghemat 10% (${formatRupiah(hemat10)}) bisa membantu target ${targetAktif.nama} yang masih kurang ${formatRupiah(targetAktif.kurang)}."
            }
            terbesar != null ->
                "Pengeluaran terbesarmu ada di ${terbesar.first.label} sebesar ${formatRupiah(terbesar.second)} dari total ${formatRupiah(totalPengeluaran)}. Ini hanya ringkasan catatanmu, bukan nasihat keuangan profesional."
            else ->
                "Kamu sudah mencatat pemasukan ${formatRupiah(totalPemasukan)} tanpa pengeluaran tercatat. Pertahankan kebiasaan mencatat secara rutin."
        }

        return RingkasanInsight(
            totalPengeluaran = totalPengeluaran,
            totalPemasukan = totalPemasukan,
            jumlahTransaksi = transaksi.size,
            rentangTanggal = rentang,
            perKategori = perKategori,
            kategoriTerbesar = terbesar,
            rekomendasi = rekomendasi
        )
    }

    /** Daftar 7 tanggal ISO ("yyyy-MM-dd") dari Senin sampai Minggu pada minggu [sekarang]. */
    fun daftarTanggalMingguBerjalan(sekarang: Date = Date()): List<String> {
        val cal = awalSeninMingguIni(sekarang)
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return (0..6).map { offset ->
            val salinan = cal.clone() as Calendar
            salinan.add(Calendar.DAY_OF_MONTH, offset)
            fmt.format(salinan.time)
        }
    }

    /** Daftar 7 tanggal ISO ("yyyy-MM-dd") dari Senin sampai Minggu pada minggu sebelumnya. */
    fun daftarTanggalMingguSebelumnya(sekarang: Date = Date()): List<String> {
        val cal = awalSeninMingguIni(sekarang)
        cal.add(Calendar.DAY_OF_MONTH, -7)
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return (0..6).map { offset ->
            val salinan = cal.clone() as Calendar
            salinan.add(Calendar.DAY_OF_MONTH, offset)
            fmt.format(salinan.time)
        }
    }

    private fun awalSeninMingguIni(sekarang: Date): Calendar {
        val cal = Calendar.getInstance()
        cal.time = sekarang
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        // Calendar.DAY_OF_WEEK: SUNDAY=1, MONDAY=2, ..., SATURDAY=7
        val dow = cal.get(Calendar.DAY_OF_WEEK)
        val mundurKeSenin = if (dow == Calendar.SUNDAY) -6 else Calendar.MONDAY - dow
        cal.add(Calendar.DAY_OF_MONTH, mundurKeSenin)
        return cal
    }
}
