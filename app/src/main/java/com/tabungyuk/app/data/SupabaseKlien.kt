package com.tabungyuk.app.data

import com.tabungyuk.app.BuildConfig
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.serializer.KotlinXSerializer
import kotlinx.serialization.json.Json

/**
 * Sumber Supabase. URL dan anon key diambil dari `local.properties`
 * (lihat README). Bila belum diisi, [klien] bernilai null dan aplikasi
 * berjalan dalam mode perangkat dengan penyimpanan lokal.
 *
 * Service role key TIDAK boleh dipakai di aplikasi Android.
 */
object SupabaseKlien {

    val klien: SupabaseClient? = buatKlien()

    val terkonfigurasi: Boolean
        get() = klien != null

    /**
     * True bila Supabase sudah dikonfigurasi dan pengguna sudah masuk.
     *
     * Dipakai sebelum memanggil Postgrest: tanpa sesi, permintaan pasti
     * ditolak Row Level Security (401), jadi lebih baik dilewati diam-diam
     * dan cukup memakai data perangkat.
     */
    val siapSinkron: Boolean
        get() = false // Tahap ini memakai penyimpanan lokal; login/register sedang dinonaktifkan.

    private fun buatKlien(): SupabaseClient? {
        val url = BuildConfig.SUPABASE_URL.trim()
        val anonKey = BuildConfig.SUPABASE_ANON_KEY.trim()
        val terisi = url.startsWith("http") && anonKey.length > 20
        if (!terisi) return null

        return createSupabaseClient(url, anonKey) {
            defaultSerializer = KotlinXSerializer(
                Json {
                    ignoreUnknownKeys = true
                    coerceInputValues = true
                    encodeDefaults = true
                }
            )
            install(Auth)
            install(Postgrest)
        }
    }
}
