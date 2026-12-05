package com.tabungyuk.app.data

import android.content.Context
import com.tabungyuk.app.model.JenisTransaksi
import com.tabungyuk.app.model.KategoriPengeluaran
import com.tabungyuk.app.model.TargetTabungan
import com.tabungyuk.app.model.Transaksi
import com.tabungyuk.app.ui.util.waktuUntukTanggal
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

/** Status pemuatan data yang ditampilkan ke pengguna. */
data class StatusData(
    val memuat: Boolean = false,
    /** Pesan yang perlu diketahui pengguna (gagal jaringan, mode perangkat, dll). */
    val pesan: String? = null,
    /** True bila pesan berasal dari kegagalan jaringan. */
    val gagalJaringan: Boolean = false
)

/**
 * Sumber data target tabungan dan transaksi.
 *
 * Alur: baca dari penyimpanan lokal dulu (jadi UI langsung terisi), lalu coba
 * sinkronkan dengan Supabase. Setiap perubahan disimpan lokal lebih dulu, baru
 * dikirim ke Supabase. Kalau jaringan gagal, data lokal tetap utuh.
 */
object TabunganRepository {

    private lateinit var lokal: PenyimpananLokal
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _target = MutableStateFlow<List<TargetTabungan>>(emptyList())
    val target: StateFlow<List<TargetTabungan>> = _target.asStateFlow()

    private val _transaksi = MutableStateFlow<List<Transaksi>>(emptyList())
    val transaksi: StateFlow<List<Transaksi>> = _transaksi.asStateFlow()

    private val _status = MutableStateFlow(StatusData())
    val status: StateFlow<StatusData> = _status.asStateFlow()

    fun init(context: Context) {
        lokal = PenyimpananLokal(context)
        _target.value = lokal.bacaTarget()
        _transaksi.value = lokal.bacaTransaksi().sortedByDescending { it.waktu }
        muatUlang()
    }

    /** Memuat ulang data dari Supabase (atau menandai mode perangkat bila belum dikonfigurasi). */
    fun muatUlang() {
        _status.value = StatusData(memuat = true)
        scope.launch { muat() }
    }

    private suspend fun muat() {
        val klien = SupabaseKlien.klien
        if (klien == null) {
            _status.value = StatusData(
                memuat = false,
                pesan = "Supabase belum dikonfigurasi. Data disimpan di perangkat ini."
            )
            return
        }
        if (!SupabaseKlien.siapSinkron) {
            // Belum masuk: jangan panggil Supabase, cukup pakai data perangkat.
            _status.value = StatusData(
                pesan = "Mode perangkat aktif. Data disimpan di perangkat ini; sinkronisasi Supabase memerlukan sesi akun."
            )
            return
        }
        val hasil = runCatching {
            val daftarTarget = klien.from(TABEL_TARGET)
                .select { order("dibuat_pada", Order.ASCENDING) }
                .decodeList<TargetTabungan>()
            val daftarTransaksi = klien.from(TABEL_TRANSAKSI)
                .select { order("waktu", Order.DESCENDING) }
                .decodeList<Transaksi>()
            daftarTarget to daftarTransaksi
        }
        hasil.onSuccess { (daftarTarget, daftarTransaksi) ->
            _target.value = daftarTarget
            _transaksi.value = daftarTransaksi
            lokal.simpanTarget(daftarTarget)
            lokal.simpanTransaksi(daftarTransaksi)
            _status.value = StatusData()
        }.onFailure {
            _status.value = StatusData(
                memuat = false,
                pesan = "Tidak bisa memuat dari Supabase. Menampilkan data yang tersimpan di perangkat.",
                gagalJaringan = true
            )
        }
    }

    suspend fun tambahTransaksi(
        jenis: JenisTransaksi,
        nominal: Long,
        kategori: KategoriPengeluaran?,
        catatan: String,
        tanggalIso: String,
        targetId: String?
    ): Boolean {
        if (nominal <= 0L) return false
        val baru = Transaksi(
            id = UUID.randomUUID().toString(),
            jenis = jenis,
            nominal = nominal,
            kategori = if (jenis == JenisTransaksi.PENGELUARAN) kategori else null,
            catatan = catatan.trim(),
            waktu = waktuUntukTanggal(tanggalIso)
        )
        val daftarBaru = (listOf(baru) + _transaksi.value).sortedByDescending { it.waktu }
        _transaksi.value = daftarBaru
        lokal.simpanTransaksi(daftarBaru)

        val targetDiperbarui: TargetTabungan? = if (jenis == JenisTransaksi.MENABUNG && targetId != null) {
            _target.value.firstOrNull { it.id == targetId }?.let { lama ->
                val baruTarget = lama.copy(terkumpul = lama.terkumpul + nominal)
                _target.value = _target.value.map { if (it.id == targetId) baruTarget else it }
                lokal.simpanTarget(_target.value)
                baruTarget
            }
        } else {
            null
        }

        val klien = SupabaseKlien.klien ?: return true
        if (!SupabaseKlien.siapSinkron) return true
        withContext(Dispatchers.IO) {
            runCatching {
                klien.from(TABEL_TRANSAKSI).insert(baru) { defaultToNull = false }
                if (targetDiperbarui != null) {
                    klien.from(TABEL_TARGET).update(
                        { set("terkumpul", targetDiperbarui.terkumpul) }
                    ) {
                        filter { eq("id", targetDiperbarui.id) }
                    }
                }
            }.onFailure {
                _status.value = StatusData(
                    pesan = "Transaksi tersimpan di perangkat, tetapi gagal dikirim ke Supabase.",
                    gagalJaringan = true
                )
            }
        }
        return true
    }

    suspend fun tambahTarget(nama: String, nominalTarget: Long, tenggatIso: String?): TargetTabungan? {
        val namaBersih = nama.trim()
        if (namaBersih.isBlank() || nominalTarget <= 0L) return null
        val baru = TargetTabungan(
            id = UUID.randomUUID().toString(),
            nama = namaBersih,
            nominalTarget = nominalTarget,
            terkumpul = 0L,
            tenggat = tenggatIso?.takeIf { it.isNotBlank() }
        )
        val daftarBaru = _target.value + baru
        _target.value = daftarBaru
        lokal.simpanTarget(daftarBaru)

        val klien = SupabaseKlien.klien ?: return baru
        if (!SupabaseKlien.siapSinkron) return baru
        withContext(Dispatchers.IO) {
            runCatching {
                klien.from(TABEL_TARGET).insert(baru) { defaultToNull = false }
            }.onFailure {
                _status.value = StatusData(
                    pesan = "Target tersimpan di perangkat, tetapi gagal dikirim ke Supabase.",
                    gagalJaringan = true
                )
            }
        }
        return baru
    }

    suspend fun perbaruiTarget(
        id: String,
        nama: String,
        nominalTarget: Long,
        tenggatIso: String?
    ): Boolean {
        val namaBersih = nama.trim()
        if (namaBersih.isBlank() || nominalTarget <= 0L) return false
        val lama = _target.value.firstOrNull { it.id == id } ?: return false
        val baru = lama.copy(
            nama = namaBersih,
            nominalTarget = nominalTarget,
            tenggat = tenggatIso?.takeIf { it.isNotBlank() }
        )
        val daftarBaru = _target.value.map { if (it.id == id) baru else it }
        _target.value = daftarBaru
        lokal.simpanTarget(daftarBaru)

        val klien = SupabaseKlien.klien ?: return true
        if (!SupabaseKlien.siapSinkron) return true
        withContext(Dispatchers.IO) {
            runCatching {
                klien.from(TABEL_TARGET).update(
                    {
                        set("nama", baru.nama)
                        set("nominal_target", baru.nominalTarget)
                        set("tenggat", baru.tenggat)
                    }
                ) {
                    filter { eq("id", id) }
                }
            }.onFailure {
                _status.value = StatusData(
                    pesan = "Perubahan target tersimpan di perangkat, tetapi gagal dikirim ke Supabase.",
                    gagalJaringan = true
                )
            }
        }
        return true
    }

    suspend fun hapusTarget(id: String): Boolean {
        if (_target.value.none { it.id == id }) return false
        val daftarBaru = _target.value.filterNot { it.id == id }
        _target.value = daftarBaru
        lokal.simpanTarget(daftarBaru)

        val klien = SupabaseKlien.klien ?: return true
        if (!SupabaseKlien.siapSinkron) return true
        withContext(Dispatchers.IO) {
            runCatching {
                klien.from(TABEL_TARGET).delete {
                    filter { eq("id", id) }
                }
            }.onFailure {
                _status.value = StatusData(
                    pesan = "Target dihapus di perangkat, tetapi gagal disinkronkan ke Supabase.",
                    gagalJaringan = true
                )
            }
        }
        return true
    }

    private const val TABEL_TARGET = "savings_goals"
    private const val TABEL_TRANSAKSI = "transactions"
}
