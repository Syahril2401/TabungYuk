package com.tabungyuk.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.view.WindowInsetsControllerCompat
import com.tabungyuk.app.pengingat.NotifikasiPengingat
import com.tabungyuk.app.ui.screens.FigmaPrototypeScreen
import com.tabungyuk.app.ui.theme.TabungYukTheme

class MainActivity : ComponentActivity() {

    private var paketPengingat by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        paketPengingat = intent?.getStringExtra(NotifikasiPengingat.EXTRA_PAKET)
        enableEdgeToEdge()
        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = true
            isAppearanceLightNavigationBars = true
        }
        setContent {
            TabungYukTheme {
                FigmaPrototypeScreen(
                    paketPengingat = paketPengingat,
                    onIntervensiSelesai = { paketPengingat = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        intent.getStringExtra(NotifikasiPengingat.EXTRA_PAKET)?.let { paket ->
            paketPengingat = paket
        }
    }
}
