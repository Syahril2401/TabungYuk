package com.tabungyuk.app.pengingat

import android.content.Context
import android.content.Intent
import android.content.pm.ResolveInfo

/** Satu aplikasi yang bisa dipilih pengguna di layar Pengingat. */
data class AplikasiTerpasang(
    val packageName: String,
    val label: String
)

/**
 * Membaca daftar aplikasi yang punya ikon di launcher (e-commerce, m-banking, dll).
 * Hanya nama dan package name yang dibaca; tidak ada data lain yang diambil.
 */
object DaftarAplikasi {

    fun muat(context: Context): List<AplikasiTerpasang> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val daftar: List<ResolveInfo> = pm.queryIntentActivities(intent, 0)
        return daftar
            .asSequence()
            .mapNotNull { info ->
                val paket = info.activityInfo?.packageName ?: return@mapNotNull null
                if (paket == context.packageName) return@mapNotNull null
                val label = runCatching { info.loadLabel(pm).toString() }.getOrDefault(paket)
                AplikasiTerpasang(paket, label)
            }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase() }
            .toList()
    }

    /** Nama aplikasi dari package name; dikembalikan apa adanya bila tidak ditemukan. */
    fun namaAplikasi(context: Context, packageName: String): String {
        val pm = context.packageManager
        return runCatching {
            @Suppress("DEPRECATION")
            pm.getApplicationLabel(pm.getApplicationInfo(packageName, 0)).toString()
        }.getOrDefault(packageName)
    }

    fun adaTerpasang(context: Context, packageName: String): Boolean =
        runCatching {
            @Suppress("DEPRECATION")
            context.packageManager.getApplicationInfo(packageName, 0)
            true
        }.getOrDefault(false)
}
