package com.tabungyuk.app.data

import com.tabungyuk.app.model.JenisTransaksi
import com.tabungyuk.app.model.KategoriPengeluaran
import com.tabungyuk.app.model.TargetTabungan
import com.tabungyuk.app.model.Transaksi
import com.tabungyuk.app.ui.util.formatRupiah
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Locale

class RingkasanKeuanganTest {

    private val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    /** Rabu, 2 Desember 2026 -> Senin minggu ini = 2026-11-30, Minggu = 2026-12-06. */
    private val tanggalAcuan = fmt.parse("2026-12-02")!!

    @Test
    fun kriteria1_dan_2_saldoTercatatDanRingkasanBulanan() {
        val transaksi = listOf(
            // Bulan lalu: memengaruhi saldo tercatat, TIDAK memengaruhi ringkasan bulan ini
            Transaksi("1", JenisTransaksi.MENABUNG, 1_000_000L, null, "Uang saku Nov", "2026-11-15T10:00:00+07:00"),
            Transaksi("2", JenisTransaksi.PENGELUARAN, 250_000L, KategoriPengeluaran.MAKAN, "Makan Nov", "2026-11-20T12:00:00+07:00"),
            // Bulan berjalan (Desember 2026)
            Transaksi("3", JenisTransaksi.MENABUNG, 500_000L, null, "Freelance Des", "2026-12-01T09:00:00+07:00"),
            Transaksi("4", JenisTransaksi.PENGELUARAN, 120_000L, KategoriPengeluaran.TRANSPORT, "Bensin", "2026-12-02T14:00:00+07:00")
        )

        val hasil = RingkasanKeuangan.hitungBeranda(transaksi, emptyList(), tanggalAcuan)

        // X - Y = (1.000.000 + 500.000) - (250.000 + 120.000) = 1.130.000
        assertEquals(1_130_000L, hasil.saldoTercatat)
        assertEquals(500_000L, hasil.pemasukanBulanIni)
        assertEquals(120_000L, hasil.pengeluaranBulanIni)
    }

    @Test
    fun kriteria3_pengeluaranMingguanSeninSampaiMinggu() {
        val transaksi = listOf(
            // Minggu lalu (Jumat, 27 Nov 2026)
            Transaksi("0", JenisTransaksi.PENGELUARAN, 80_000L, KategoriPengeluaran.MAKAN, "Minggu lalu", "2026-11-27T12:00:00+07:00"),
            // Senin minggu ini (30 Nov 2026) -> indeks 0
            Transaksi("1", JenisTransaksi.PENGELUARAN, 25_000L, KategoriPengeluaran.MAKAN, "Senin", "2026-11-30T08:00:00+07:00"),
            // Rabu minggu ini (2 Des 2026) -> indeks 2
            Transaksi("2", JenisTransaksi.PENGELUARAN, 50_000L, KategoriPengeluaran.KULIAH, "Rabu", "2026-12-02T15:00:00+07:00"),
            // Minggu minggu ini (6 Des 2026) -> indeks 6
            Transaksi("3", JenisTransaksi.PENGELUARAN, 35_000L, KategoriPengeluaran.HIBURAN, "Minggu", "2026-12-06T19:00:00+07:00"),
            // Pemasukan tidak boleh masuk grafik pengeluaran
            Transaksi("4", JenisTransaksi.MENABUNG, 200_000L, null, "Masuk", "2026-12-02T10:00:00+07:00")
        )

        val hasil = RingkasanKeuangan.hitungBeranda(transaksi, emptyList(), tanggalAcuan)

        assertEquals(listOf(25_000L, 0L, 50_000L, 0L, 0L, 0L, 35_000L), hasil.pengeluaranMingguan)
        assertEquals(110_000L, hasil.totalMingguIni)
        assertEquals(80_000L, hasil.totalMingguLalu)
    }

    @Test
    fun kriteria6_keadaanKosongMenghasilkanNol() {
        val hasil = RingkasanKeuangan.hitungBeranda(emptyList(), emptyList(), tanggalAcuan)

        assertEquals(0L, hasil.saldoTercatat)
        assertEquals(0L, hasil.pemasukanBulanIni)
        assertEquals(0L, hasil.pengeluaranBulanIni)
        assertEquals(List(7) { 0L }, hasil.pengeluaranMingguan)
        assertEquals(0L, hasil.totalMingguIni)
        assertNull(hasil.targetAktif)
    }

    @Test
    fun fr04_targetSelesaiTidakTerusDipilihJikaAdaTargetBelumSelesai() {
        val selesai = TargetTabungan("1", "Headset", nominalTarget = 500_000L, terkumpul = 500_000L)
        val belumSelesai = TargetTabungan("2", "Laptop", nominalTarget = 8_000_000L, terkumpul = 2_000_000L)

        val aktif = RingkasanKeuangan.pilihTargetAktif(listOf(selesai, belumSelesai))
        assertEquals("2", aktif?.id)
        assertEquals(25, aktif?.persentase)
        assertEquals(6_000_000L, aktif?.kurang)

        // Progres dibatasi 0-100% walaupun setoran melebihi nominal target
        val lebih = TargetTabungan("3", "Buku", nominalTarget = 100_000L, terkumpul = 150_000L)
        assertEquals(1f, lebih.progres, 0.0001f)
        assertEquals(100, lebih.persentase)
        assertEquals(0L, lebih.kurang)
    }

    @Test
    fun fr05_statusAnggaranDanInsightRentangTanggal() {
        val transaksi = listOf(
            Transaksi("1", JenisTransaksi.PENGELUARAN, 450_000L, KategoriPengeluaran.MAKAN, "Kantin", "2026-12-01T12:00:00+07:00"),
            Transaksi("2", JenisTransaksi.PENGELUARAN, 160_000L, KategoriPengeluaran.TRANSPORT, "Ojek", "2026-12-05T08:00:00+07:00"),
            Transaksi("3", JenisTransaksi.PENGELUARAN, 50_000L, KategoriPengeluaran.HIBURAN, "Nonton", "2026-12-02T20:00:00+07:00")
        )
        val batas = mapOf(
            KategoriPengeluaran.MAKAN to 400_000L,     // 112% -> TERLAMPAUI
            KategoriPengeluaran.TRANSPORT to 200_000L, // 80% -> HAMPIR_HABIS
            KategoriPengeluaran.HIBURAN to 200_000L    // 25% -> AMAN
        )

        val status = RingkasanKeuangan.hitungStatusAnggaran(transaksi, batas, tanggalAcuan)
            .associateBy { it.kategori }

        assertEquals(LevelPeringatanAnggaran.TERLAMPAUI, status[KategoriPengeluaran.MAKAN]?.level)
        assertEquals(LevelPeringatanAnggaran.HAMPIR_HABIS, status[KategoriPengeluaran.TRANSPORT]?.level)
        assertEquals(LevelPeringatanAnggaran.AMAN, status[KategoriPengeluaran.HIBURAN]?.level)
        assertEquals(LevelPeringatanAnggaran.BELUM_DIATUR, status[KategoriPengeluaran.KULIAH]?.level)

        val insight = RingkasanKeuangan.hitungInsight(transaksi, emptyList(), batas, tanggalAcuan)
        assertEquals(660_000L, insight.totalPengeluaran)
        assertEquals(KategoriPengeluaran.MAKAN, insight.kategoriTerbesar?.first)
        assertTrue(insight.rentangTanggal.contains("2026"))
        assertTrue(insight.rekomendasi.contains("Makan & Minum"))
    }

    @Test
    fun fr02_formatRupiah() {
        assertEquals("Rp0", formatRupiah(0L))
        assertEquals("Rp25.000", formatRupiah(25_000L))
        assertEquals("Rp2.400.000", formatRupiah(2_400_000L))
        assertEquals("-Rp150.000", formatRupiah(-150_000L))
    }
}
