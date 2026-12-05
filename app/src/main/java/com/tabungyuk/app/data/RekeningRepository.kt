package com.tabungyuk.app.data

import android.content.Context
import com.tabungyuk.app.model.RekeningManual
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

/** Rekening MVP diinput manual dan disimpan di perangkat. */
object RekeningRepository {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private var prefs: android.content.SharedPreferences? = null
    private val state = MutableStateFlow<List<RekeningManual>>(emptyList())
    val rekening = state.asStateFlow()

    fun init(context: Context) {
        prefs = context.applicationContext.getSharedPreferences("tabungyuk_rekening", Context.MODE_PRIVATE)
        val text = prefs?.getString(KEY_REKENING, null)
        state.value = text?.let {
            runCatching { json.decodeFromString(ListSerializer(RekeningManual.serializer()), it) }.getOrNull()
        }.orEmpty()
    }

    fun tambah(bank: String, nama: String, saldo: Long): Boolean {
        val bankBersih = bank.trim()
        val namaBersih = nama.trim()
        if (bankBersih.isBlank() || namaBersih.isBlank() || saldo < 0L) return false
        simpan(state.value + RekeningManual(UUID.randomUUID().toString(), bankBersih, namaBersih, saldo))
        return true
    }

    fun hapus(id: String) = simpan(state.value.filterNot { it.id == id })

    private fun simpan(daftar: List<RekeningManual>) {
        state.value = daftar
        prefs?.edit()?.putString(KEY_REKENING, json.encodeToString(ListSerializer(RekeningManual.serializer()), daftar))?.apply()
    }

    private const val KEY_REKENING = "daftar_rekening"
}
