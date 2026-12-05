package com.tabungyuk.app.pengingat

import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.tabungyuk.app.data.AnggaranRepository
import com.tabungyuk.app.data.PengingatRepository
import com.tabungyuk.app.data.RingkasanKeuangan
import com.tabungyuk.app.data.TabunganRepository
import com.tabungyuk.app.ui.util.formatRupiah
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Memeriksa secara berkala aplikasi mana yang sedang dibuka.
 *
 * Kalau aplikasi itu termasuk pilihan pengguna, TabungYuk mengirim notifikasi
 * pengingat biasa. Service ini tidak memblokir, menutup, atau mengendalikan
 * aplikasi lain.
 */
class DeteksiAplikasiService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var pekerjaan: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        mulaiDiDepan()
        if (pekerjaan?.isActive != true) {
            pekerjaan = scope.launch { pantauLayar() }
        }
        return START_STICKY
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    private fun mulaiDiDepan() {
        val tipe = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
        } else {
            0
        }
        ServiceCompat.startForeground(
            this,
            NotifikasiPengingat.ID_PEMANTAUAN,
            NotifikasiPengingat.notifikasiPemantauan(this),
            tipe
        )
    }

    private suspend fun pantauLayar() {
        var aplikasiSebelumnya: String? = null
        while (scope.isActive) {
            val sekarang = System.currentTimeMillis()
            if (!IzinAksesPenggunaan.sudahDiberikan(this) || !PengingatRepository.pemantauanAktif) {
                PengingatRepository.pemantauanAktif = false
                stopSelf()
                break
            }
            val berakhir = PengingatRepository.waktuBerakhir()
            if (berakhir in 1..sekarang) {
                PengingatRepository.pemantauanAktif = false
                PengingatRepository.aturWaktuBerakhir(0L)
                stopSelf()
                break
            }
            val aplikasiSekarang = AplikasiTerdepan.paket(this)
            if (aplikasiSekarang != null && aplikasiSekarang != aplikasiSebelumnya) {
                aplikasiSebelumnya = aplikasiSekarang
                periksa(aplikasiSekarang)
            }
            delay(JEDA_PERIKSA_MILLIS)
        }
    }

    private fun periksa(packageName: String) {
        // Jangan mengingatkan saat pengguna sedang memakai TabungYuk.
        if (packageName == this.packageName) return

        val sekarang = System.currentTimeMillis()
        if (!PengingatRepository.bolehIngatkan(packageName, sekarang)) return

        val aplikasi = PengingatRepository.cariAplikasi(packageName) ?: return
        NotifikasiPengingat.tampilkanPengingat(
            context = this,
            packageName = packageName,
            namaAplikasi = aplikasi.label.ifBlank { packageName },
            pesan = pesanPengingat(aplikasi.label.ifBlank { packageName })
        )
        PengingatRepository.catatPengingat(packageName, sekarang)
    }

    /** Pesan suportif, tanpa menyalahkan pengguna. */
    private fun pesanPengingat(namaAplikasi: String): String {
        val pesanAnggaran = AnggaranRepository.pesanJikaMelewati(TabunganRepository.transaksi.value)
        if (pesanAnggaran != null) {
            return "$pesanAnggaran Pengingat ini muncul saat $namaAplikasi dibuka."
        }
        val target = RingkasanKeuangan.pilihTargetAktif(TabunganRepository.target.value)
            ?.takeIf { it.kurang > 0L }
        return if (target != null) {
            "Target ${target.nama} masih kurang ${formatRupiah(target.kurang)}. Mau jeda sebentar sebelum lanjut?"
        } else {
            "Mau jeda sebentar sebelum lanjut? Menunda belanja sekali ini juga tidak masalah."
        }
    }

    companion object {
        private const val JEDA_PERIKSA_MILLIS = 2_500L

        fun mulai(context: Context) {
            runCatching {
                ContextCompat.startForegroundService(
                    context,
                    Intent(context, DeteksiAplikasiService::class.java)
                )
            }
        }

        fun hentikan(context: Context) {
            context.stopService(Intent(context, DeteksiAplikasiService::class.java))
        }

        /** Menyalakan/mematikan pemantauan sesuai pengaturan dan izin yang ada. */
        fun sinkronkan(context: Context) {
            val sekarang = System.currentTimeMillis()
            val berakhir = PengingatRepository.waktuBerakhir()
            if (berakhir in 1..sekarang) {
                PengingatRepository.pemantauanAktif = false
                PengingatRepository.aturWaktuBerakhir(0L)
            }
            val izinOk = IzinAksesPenggunaan.sudahDiberikan(context)
            if (!izinOk && PengingatRepository.pemantauanAktif) {
                PengingatRepository.pemantauanAktif = false
            }
            val perluJalan = PengingatRepository.pemantauanAktif && izinOk
            if (perluJalan) mulai(context) else hentikan(context)
        }
    }
}
