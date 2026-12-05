package com.tabungyuk.app.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Jenis transaksi: menabung (menambah saldo) atau pengeluaran (mengurangi saldo).
 */
@Serializable
enum class JenisTransaksi(val label: String) {
    MENABUNG("Menabung"),
    PENGELUARAN("Pengeluaran")
}

/**
 * Kategori sederhana untuk pengeluaran mahasiswa.
 */
@Serializable
enum class KategoriPengeluaran(val label: String) {
    MAKAN("Makan & Minum"),
    TRANSPORT("Transportasi"),
    KULIAH("Kuliah & Buku"),
    HIBURAN("Hiburan"),
    LAINNYA("Lainnya")
}

/**
 * Satu baris catatan keuangan. Bentuknya sengaja sama dengan tabel `transactions`
 * di Supabase supaya bisa langsung disimpan/dibaca tanpa kelas tambahan.
 */
@Serializable
data class Transaksi(
    val id: String = "",
    val jenis: JenisTransaksi,
    val nominal: Long,
    val kategori: KategoriPengeluaran? = null,
    val catatan: String = "",
    /** Waktu transaksi dalam format ISO 8601, mis. "2026-10-18T14:30:00+07:00". */
    val waktu: String
)

/**
 * Target tabungan. Sama dengan tabel `savings_goals`.
 */
@Serializable
data class TargetTabungan(
    val id: String = "",
    val nama: String,
    @SerialName("nominal_target") val nominalTarget: Long,
    val terkumpul: Long = 0,
    /** Tenggat dalam format "yyyy-MM-dd". */
    val tenggat: String? = null
) {
    val progres: Float
        get() = if (nominalTarget <= 0L) 0f else (terkumpul.toFloat() / nominalTarget).coerceIn(0f, 1f)

    val persentase: Int
        get() = (progres * 100).toInt()

    /** Sisa nominal yang masih perlu dikumpulkan. */
    val kurang: Long
        get() = (nominalTarget - terkumpul).coerceAtLeast(0L)
}

/**
 * Aplikasi e-commerce / m-banking yang dipilih pengguna untuk dipantau.
 * Sama dengan tabel `tracked_apps`.
 */
@Serializable
data class AplikasiDipantau(
    val id: String = "",
    @SerialName("package_name") val packageName: String,
    val label: String = "",
    val aktif: Boolean = true
)

/** Rekening yang dimasukkan manual pengguna untuk ringkasan multi-bank MVP. */
@Serializable
data class RekeningManual(
    val id: String,
    val bank: String,
    val nama: String,
    val saldo: Long
)
