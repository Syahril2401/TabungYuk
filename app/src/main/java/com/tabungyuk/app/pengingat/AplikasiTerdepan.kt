package com.tabungyuk.app.pengingat

import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context

/**
 * Membaca package name aplikasi yang sedang tampil di layar.
 *
 * Hanya memakai UsageStatsManager (daftar waktu aplikasi dibuka/ditutup).
 * Tidak membaca isi layar, notifikasi, SMS, atau data transaksi aplikasi lain.
 */
object AplikasiTerdepan {

    @Suppress("DEPRECATION")
    fun paket(context: Context): String? {
        val manager = context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager
            ?: return null
        val selesai = System.currentTimeMillis()
        val peristiwa = manager.queryEvents(selesai - JENDELA_MILLIS, selesai) ?: return null

        val event = UsageEvents.Event()
        var kandidat: String? = null
        var waktuKandidat = 0L

        while (peristiwa.hasNextEvent()) {
            peristiwa.getNextEvent(event)
            when (event.eventType) {
                UsageEvents.Event.MOVE_TO_FOREGROUND -> {
                    if (event.timeStamp >= waktuKandidat) {
                        kandidat = event.packageName
                        waktuKandidat = event.timeStamp
                    }
                }

                UsageEvents.Event.MOVE_TO_BACKGROUND -> {
                    if (event.packageName == kandidat && event.timeStamp >= waktuKandidat) {
                        kandidat = null
                    }
                }
            }
        }
        return kandidat
    }

    private const val JENDELA_MILLIS = 5 * 60 * 1000L
}
