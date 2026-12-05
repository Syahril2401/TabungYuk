package com.tabungyuk.app.data

import android.content.Context
import android.content.SharedPreferences
import com.tabungyuk.app.model.AplikasiDipantau
import com.tabungyuk.app.model.TargetTabungan
import com.tabungyuk.app.model.Transaksi
import kotlinx.serialization.KSerializer
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

/**
 * Penyimpanan lokal sederhana (SharedPreferences + JSON).
 *
 * Tujuannya bukan menggantikan Supabase, melainkan menjaga data tetap ada saat
 * perangkat sedang offline atau saat Supabase belum dikonfigurasi.
 */
class PenyimpananLokal(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("tabungyuk_lokal", Context.MODE_PRIVATE)

    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        encodeDefaults = true
    }

    fun bacaTarget(): List<TargetTabungan> =
        baca(KUNCI_TARGET, ListSerializer(TargetTabungan.serializer()))

    fun simpanTarget(nilai: List<TargetTabungan>) =
        simpan(KUNCI_TARGET, ListSerializer(TargetTabungan.serializer()), nilai)

    fun bacaTransaksi(): List<Transaksi> =
        baca(KUNCI_TRANSAKSI, ListSerializer(Transaksi.serializer()))

    fun simpanTransaksi(nilai: List<Transaksi>) =
        simpan(KUNCI_TRANSAKSI, ListSerializer(Transaksi.serializer()), nilai)

    fun bacaAplikasi(): List<AplikasiDipantau> =
        baca(KUNCI_APLIKASI, ListSerializer(AplikasiDipantau.serializer()))

    fun simpanAplikasi(nilai: List<AplikasiDipantau>) =
        simpan(KUNCI_APLIKASI, ListSerializer(AplikasiDipantau.serializer()), nilai)

    private fun <T> baca(kunci: String, serializer: KSerializer<List<T>>): List<T> {
        val teks = prefs.getString(kunci, null) ?: return emptyList()
        return runCatching { json.decodeFromString(serializer, teks) }.getOrDefault(emptyList())
    }

    private fun <T> simpan(kunci: String, serializer: KSerializer<List<T>>, nilai: List<T>) {
        prefs.edit().putString(kunci, json.encodeToString(serializer, nilai)).apply()
    }

    private companion object {
        const val KUNCI_TARGET = "daftar_target"
        const val KUNCI_TRANSAKSI = "daftar_transaksi"
        const val KUNCI_APLIKASI = "daftar_aplikasi_dipantau"
    }
}
