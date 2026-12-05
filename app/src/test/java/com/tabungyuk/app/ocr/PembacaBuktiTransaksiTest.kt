package com.tabungyuk.app.ocr

import com.tabungyuk.app.model.KategoriPengeluaran
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PembacaBuktiTransaksiTest {

    @Test
    fun fr06_parseStrukKopiMembacaNominalTanggalTokoKategoriDanAbaikanKembalian() {
        val struk = """
            KOPI KENANGAN KEMANGGISAN
            Tanggal: 02/12/2026
            Es Kopi Susu         Rp24.000
            Roti Coklat          Rp15.000
            Grand Total          Rp39.000
            Tunai                Rp50.000
            Kembalian            Rp11.000
        """.trimIndent()

        val draf = PembacaBuktiTransaksi.parseTeks(struk)

        assertEquals(39_000L, draf.nominal)
        assertEquals("2026-12-02", draf.tanggalIso)
        assertEquals("KOPI KENANGAN KEMANGGISAN", draf.keterangan)
        assertEquals(KategoriPengeluaran.MAKAN, draf.kategori)
    }

    @Test
    fun fr06_parseTanggalTidakValidDitolak() {
        val struk = """
            GRAMEDIA MATRAMAN
            31/02/2026
            Total Rp125.000
        """.trimIndent()

        val draf = PembacaBuktiTransaksi.parseTeks(struk)

        assertEquals(125_000L, draf.nominal)
        assertNull(draf.tanggalIso)
        assertEquals(KategoriPengeluaran.KULIAH, draf.kategori)
    }

    @Test
    fun fr06_parseStrukTransportMenebakKategoriTransport() {
        val struk = """
            GoRide Perjalanan
            15 Nov 2026
            Total Bayar IDR 22.500
        """.trimIndent()

        val draf = PembacaBuktiTransaksi.parseTeks(struk)

        assertEquals(22_500L, draf.nominal)
        assertEquals("2026-11-15", draf.tanggalIso)
        assertEquals(KategoriPengeluaran.TRANSPORT, draf.kategori)
    }
}
