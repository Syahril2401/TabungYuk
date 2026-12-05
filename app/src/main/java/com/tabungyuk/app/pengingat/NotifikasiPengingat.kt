package com.tabungyuk.app.pengingat

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.tabungyuk.app.MainActivity
import com.tabungyuk.app.R

/**
 * Notifikasi biasa (bukan paksa di atas aplikasi lain).
 * Notifikasi pengingat bisa diketuk untuk membuka halaman pengingat di TabungYuk.
 */
object NotifikasiPengingat {

    const val EXTRA_PAKET = "paket_pengingat"
    const val KANAL_PENGINGAT = "pengingat_sadar_finansial"
    const val KANAL_PEMANTAUAN = "status_pemantauan"
    const val ID_PEMANTAUAN = 101

    fun buatKanal(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        val pengingat = NotificationChannel(
            KANAL_PENGINGAT,
            "Pengingat sadar finansial",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Pengingat singkat saat kamu membuka aplikasi belanja atau m-banking pilihanmu."
        }
        val pemantauan = NotificationChannel(
            KANAL_PEMANTAUAN,
            "Status pemantauan",
            NotificationManager.IMPORTANCE_MIN
        ).apply {
            description = "Menandakan TabungYuk sedang memantau aplikasi pilihanmu."
        }
        manager.createNotificationChannels(listOf(pengingat, pemantauan))
    }

    fun notifikasiPemantauan(context: Context): android.app.Notification =
        NotificationCompat.Builder(context, KANAL_PEMANTAUAN)
            .setSmallIcon(R.drawable.ic_notifikasi)
            .setContentTitle("TabungYuk sedang memantau")
            .setContentText("Hanya untuk mendeteksi aplikasi pilihanmu. Ketuk untuk membuka TabungYuk.")
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_MIN)
            .setContentIntent(intentBukaAplikasi(context, null))
            .build()

    /** Menampilkan pengingat ringan untuk satu aplikasi. */
    fun tampilkanPengingat(context: Context, packageName: String, namaAplikasi: String, pesan: String) {
        val notifikasi = NotificationCompat.Builder(context, KANAL_PENGINGAT)
            .setSmallIcon(R.drawable.ic_notifikasi)
            .setContentTitle("Sebentar dulu, $namaAplikasi baru saja dibuka")
            .setContentText(pesan)
            .setStyle(NotificationCompat.BigTextStyle().bigText(pesan))
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(intentBukaAplikasi(context, packageName))
            .build()
        runCatching {
            NotificationManagerCompat.from(context).notify(packageName.hashCode(), notifikasi)
        }
    }

    private fun intentBukaAplikasi(context: Context, packageName: String?): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP
            if (packageName != null) putExtra(EXTRA_PAKET, packageName)
        }
        return PendingIntent.getActivity(
            context,
            packageName?.hashCode() ?: ID_PEMANTAUAN,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
