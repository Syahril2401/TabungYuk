package com.tabungyuk.app.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.min

/**
 * Menyimpan dan memuat foto profil pengguna secara lokal di penyimpanan internal aplikasi.
 */
object ProfilLokal {

    private const val NAMA_BERKAS = "profil_avatar.jpg"
    private const val UKURAN_MAKS = 512

    private fun berkasAvatar(context: Context): File =
        File(context.applicationContext.filesDir, NAMA_BERKAS)

    suspend fun muatFoto(context: Context): ImageBitmap? = withContext(Dispatchers.IO) {
        val berkas = berkasAvatar(context)
        if (!berkas.exists()) return@withContext null
        runCatching {
            BitmapFactory.decodeFile(berkas.absolutePath)?.asImageBitmap()
        }.getOrNull()
    }

    suspend fun simpanFoto(context: Context, uri: Uri): ImageBitmap? = withContext(Dispatchers.IO) {
        runCatching {
            val bitmapAsli = decodeBitmap(context, uri) ?: return@runCatching null
            val persegi = potongPersegiDanKecilkan(bitmapAsli, UKURAN_MAKS)
            if (persegi !== bitmapAsli) {
                bitmapAsli.recycle()
            }
            val berkas = berkasAvatar(context)
            FileOutputStream(berkas).use { out ->
                persegi.compress(Bitmap.CompressFormat.JPEG, 90, out)
            }
            persegi.asImageBitmap()
        }.getOrNull()
    }

    suspend fun hapusFoto(context: Context) = withContext(Dispatchers.IO) {
        runCatching {
            val berkas = berkasAvatar(context)
            if (berkas.exists()) berkas.delete()
        }
    }

    private fun decodeBitmap(context: Context, uri: Uri): Bitmap? {
        val resolver = context.applicationContext.contentResolver
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(resolver, uri)
            ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                val sisiMin = min(info.size.width, info.size.height)
                if (sisiMin > UKURAN_MAKS * 2) {
                    decoder.setTargetSampleSize((sisiMin / UKURAN_MAKS).coerceAtLeast(1))
                }
            }
        } else {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            val sisiMin = min(bounds.outWidth, bounds.outHeight)
            var sample = 1
            while (sisiMin / (sample * 2) >= UKURAN_MAKS) {
                sample *= 2
            }
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
        }
    }

    private fun potongPersegiDanKecilkan(sumber: Bitmap, ukuranMaks: Int): Bitmap {
        val sisi = min(sumber.width, sumber.height)
        val x = (sumber.width - sisi) / 2
        val y = (sumber.height - sisi) / 2
        val persegi = Bitmap.createBitmap(sumber, x, y, sisi, sisi)
        if (sisi <= ukuranMaks) return persegi
        val kecil = Bitmap.createScaledBitmap(persegi, ukuranMaks, ukuranMaks, true)
        if (kecil !== persegi) persegi.recycle()
        return kecil
    }
}
