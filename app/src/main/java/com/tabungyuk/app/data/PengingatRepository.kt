package com.tabungyuk.app.data

import android.content.Context
import android.content.SharedPreferences
import com.tabungyuk.app.model.AplikasiDipantau
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

/**
 * Sumber data aplikasi yang dipantau (`tracked_apps`) sekaligus pengaturan
 * pengingat yang hanya berlaku di perangkat (pemantauan aktif, tunda, jeda).
 */
object PengingatRepository {

    private lateinit var lokal: PenyimpananLokal
    private lateinit var prefs: SharedPreferences

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _aplikasi = MutableStateFlow<List<AplikasiDipantau>>(emptyList())
    val aplikasi: StateFlow<List<AplikasiDipantau>> = _aplikasi.asStateFlow()

    private val _pesan = MutableStateFlow<String?>(null)
    val pesan: StateFlow<String?> = _pesan.asStateFlow()

    private val _statusAktif = MutableStateFlow(false)
    val statusAktif: StateFlow<Boolean> = _statusAktif.asStateFlow()

    var pemantauanAktif: Boolean
        get() = prefs.getBoolean(KUNCI_AKTIF, false)
        set(nilai) {
            prefs.edit().putBoolean(KUNCI_AKTIF, nilai).apply()
            _statusAktif.value = nilai
        }

    fun aturWaktuBerakhir(millis: Long) {
        prefs.edit().putLong(KUNCI_BERAKHIR, millis).apply()
    }

    fun waktuBerakhir(): Long = prefs.getLong(KUNCI_BERAKHIR, 0L)

    fun init(context: Context) {
        lokal = PenyimpananLokal(context)
        prefs = context.applicationContext.getSharedPreferences("tabungyuk_pengingat", Context.MODE_PRIVATE)
        _aplikasi.value = lokal.bacaAplikasi()
        _statusAktif.value = prefs.getBoolean(KUNCI_AKTIF, false)
        muatUlang()
    }

    /** Menghapus seluruh pilihan aplikasi pantauan dan mematikan pemantauan (FR-07). */
    fun hapusSemuaPilihan() {
        _aplikasi.value = emptyList()
        lokal.simpanAplikasi(emptyList())
        pemantauanAktif = false
        aturWaktuBerakhir(0L)
    }

    fun muatUlang() {
        scope.launch {
            val klien = SupabaseKlien.klien ?: return@launch
            if (!SupabaseKlien.siapSinkron) return@launch
            runCatching {
                klien.from(TABEL_APLIKASI)
                    .select()
                    .decodeList<AplikasiDipantau>()
            }.onSuccess {
                _aplikasi.value = it
                lokal.simpanAplikasi(it)
            }.onFailure {
                _pesan.value = "Tidak bisa memuat daftar aplikasi dari Supabase. Daftar di perangkat tetap dipakai."
            }
        }
    }

    /** Package name aplikasi yang sedang dipantau (aktif). */
    fun paketAktif(): Set<String> = _aplikasi.value.filter { it.aktif }.map { it.packageName }.toSet()

    fun cariAplikasi(packageName: String): AplikasiDipantau? =
        _aplikasi.value.firstOrNull { it.packageName == packageName }

    /**
     * Menyalakan/mematikan pemantauan satu aplikasi.
     * Nama aplikasi ikut disimpan supaya notifikasi bisa memakai namanya.
     */
    suspend fun setAktif(packageName: String, label: String, aktif: Boolean) {
        val lama = cariAplikasi(packageName)
        val baru = lama?.copy(aktif = aktif)
            ?: AplikasiDipantau(
                id = UUID.randomUUID().toString(),
                packageName = packageName,
                label = label,
                aktif = aktif
            )
        _aplikasi.value = if (lama == null) _aplikasi.value + baru
        else _aplikasi.value.map { if (it.packageName == packageName) baru else it }
        lokal.simpanAplikasi(_aplikasi.value)

        val klien = SupabaseKlien.klien ?: return
        if (!SupabaseKlien.siapSinkron) return
        runCatching {
            if (lama != null) {
                // Baris sudah ada: perbarui kolom yang berubah saja.
                // `id` (primary key) sengaja tidak disentuh supaya tidak ikut tertimpa.
                klien.from(TABEL_APLIKASI).update(
                    {
                        set("aktif", aktif)
                        set("label", label)
                    }
                ) {
                    filter { eq("package_name", packageName) }
                }
            } else {
                klien.from(TABEL_APLIKASI).insert(baru) { defaultToNull = false }
            }
        }.onFailure {
            _pesan.value = "Perubahan tersimpan di perangkat, tetapi gagal dikirim ke Supabase."
        }
    }

    /** Menunda pengingat untuk satu aplikasi sampai waktu tertentu. */
    fun tunda(packageName: String, millis: Long) {
        prefs.edit().putLong(kunciTunda(packageName), millis).apply()
    }

    /** Memeriksa apakah pengingat untuk aplikasi ini boleh ditampilkan sekarang. */
    fun bolehIngatkan(packageName: String, sekarang: Long): Boolean {
        if (!pemantauanAktif) return false
        if (cariAplikasi(packageName)?.aktif != true) return false
        val ditundaSampai = prefs.getLong(kunciTunda(packageName), 0L)
        if (sekarang < ditundaSampai) return false
        val terakhir = prefs.getLong(kunciTerakhir(packageName), 0L)
        return sekarang - terakhir >= JEDA_MINIMAL_MILLIS
    }

    fun catatPengingat(packageName: String, sekarang: Long) {
        prefs.edit().putLong(kunciTerakhir(packageName), sekarang).apply()
    }

    /** Membatalkan penundaan supaya aplikasi kembali bisa diingatkan. */
    fun bersihkanTunda(packageName: String) {
        prefs.edit().remove(kunciTunda(packageName)).apply()
    }

    private fun kunciTunda(packageName: String) = "tunda_$packageName"

    private fun kunciTerakhir(packageName: String) = "terakhir_$packageName"

    private const val TABEL_APLIKASI = "tracked_apps"
    private const val KUNCI_AKTIF = "pemantauan_aktif"
    private const val KUNCI_BERAKHIR = "pemantauan_berakhir"

    /** Minimal 30 menit sebelum aplikasi yang sama diingatkan lagi. */
    const val JEDA_MINIMAL_MILLIS = 30 * 60 * 1000L

    /** Durasi "Ingatkan nanti". */
    const val DURASI_TUNDA_MILLIS = 30 * 60 * 1000L
}
