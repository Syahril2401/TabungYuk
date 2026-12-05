package com.tabungyuk.app.pengingat

import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Process
import android.provider.Settings

/**
 * Membantu memeriksa apakah pengguna sudah memberi "Akses penggunaan" (Usage Access),
 * dan membuka halaman Pengaturan Android yang sesuai.
 */
object IzinAksesPenggunaan {

    @Suppress("DEPRECATION")
    fun sudahDiberikan(context: Context): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as? AppOpsManager ?: return false
        val mode = appOps.checkOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            Process.myUid(),
            context.packageName
        )
        if (mode == AppOpsManager.MODE_DEFAULT) {
            return context.packageManager.checkPermission(
                android.Manifest.permission.PACKAGE_USAGE_STATS,
                context.packageName
            ) == PackageManager.PERMISSION_GRANTED
        }
        return mode == AppOpsManager.MODE_ALLOWED
    }

    fun bukaPengaturan(context: Context) {
        runCatching {
            context.startActivity(
                Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
    }
}
