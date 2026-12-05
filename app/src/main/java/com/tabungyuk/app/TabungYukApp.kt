package com.tabungyuk.app

import android.app.Application
import com.tabungyuk.app.data.AnggaranRepository
import com.tabungyuk.app.data.PengingatRepository
import com.tabungyuk.app.data.RekeningRepository
import com.tabungyuk.app.data.TabunganRepository
import com.tabungyuk.app.pengingat.DeteksiAplikasiService
import com.tabungyuk.app.pengingat.NotifikasiPengingat

/**
 * Menyiapkan penyimpanan lokal untuk seluruh entitas MVP dan kanal notifikasi.
 */
class TabungYukApp : Application() {

    override fun onCreate() {
        super.onCreate()
        TabunganRepository.init(this)
        PengingatRepository.init(this)
        AnggaranRepository.init(this)
        RekeningRepository.init(this)
        NotifikasiPengingat.buatKanal(this)
        DeteksiAplikasiService.sinkronkan(this)
    }
}
