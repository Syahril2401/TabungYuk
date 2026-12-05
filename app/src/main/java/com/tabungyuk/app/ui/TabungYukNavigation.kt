package com.tabungyuk.app.ui

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.core.tween
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.padding
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.tabungyuk.app.ui.screens.AktivitasScreen
import com.tabungyuk.app.ui.screens.AnggaranScreen
import com.tabungyuk.app.ui.screens.BerandaScreen
import com.tabungyuk.app.ui.screens.EvaluasiBelanjaScreen
import com.tabungyuk.app.ui.screens.InsightScreen
import com.tabungyuk.app.ui.screens.PengingatIntervensiScreen
import com.tabungyuk.app.ui.screens.RekeningScreen
import com.tabungyuk.app.ui.screens.PengingatScreen
import com.tabungyuk.app.ui.screens.TambahTransaksiScreen
import com.tabungyuk.app.ui.screens.TargetScreen

private const val BERANDA = "beranda"
private const val AKTIVITAS = "aktivitas"
private const val TARGET = "target"
private const val PENGINGAT = "pengingat"
private const val INSIGHT = "insight"
private const val TRANSAKSI_BARU = "transaksi-baru"
private const val ANGGARAN = "anggaran"
private const val EVALUASI = "evaluasi-belanja"
private const val INTERVENSI = "intervensi/{paket}"
private const val REKENING = "rekening"

private data class TujuanUtama(val route: String, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)

@Composable
fun TabungYukNavigation(paketPengingat: String? = null, onIntervensiSelesai: () -> Unit = {}) {
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    androidx.compose.runtime.LaunchedEffect(paketPengingat) {
        paketPengingat?.let { nav.navigate("intervensi/$it") { launchSingleTop = true } }
    }
    val tujuan = listOf(
        TujuanUtama(BERANDA, "Beranda", Icons.Filled.Home),
        TujuanUtama(AKTIVITAS, "Aktivitas", Icons.AutoMirrored.Filled.ReceiptLong),
        TujuanUtama(TARGET, "Target", Icons.Filled.AccountBalanceWallet),
        TujuanUtama(PENGINGAT, "Pengingat", Icons.Filled.NotificationsActive),
        TujuanUtama(INSIGHT, "Insight", Icons.Filled.Insights)
    )

    Scaffold(bottomBar = {
        if (tujuan.any { it.route == route }) {
            NavigationBar {
                tujuan.forEach { item ->
                    NavigationBarItem(
                        selected = route == item.route,
                        onClick = {
                            if (route != item.route) nav.navigate(item.route) {
                                popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label) }
                    )
                }
            }
        }
    }) { padding ->
        NavHost(
            navController = nav,
            startDestination = BERANDA,
            modifier = Modifier.padding(padding),
            enterTransition = { slideInHorizontally(initialOffsetX = { it / 5 }, animationSpec = tween(220)) + fadeIn(tween(180)) },
            exitTransition = { slideOutHorizontally(targetOffsetX = { -it / 5 }, animationSpec = tween(220)) + fadeOut(tween(160)) },
            popEnterTransition = { slideInHorizontally(initialOffsetX = { -it / 5 }, animationSpec = tween(220)) + fadeIn(tween(180)) },
            popExitTransition = { slideOutHorizontally(targetOffsetX = { it / 5 }, animationSpec = tween(220)) + fadeOut(tween(160)) }
        ) {
            composable(BERANDA) {
                BerandaScreen(
                    onTambahTabungan = { nav.navigate(TRANSAKSI_BARU) },
                    onLihatTarget = { nav.navigate(TARGET) },
                    onLihatTransaksi = { nav.navigate(AKTIVITAS) },
                    onLihatPengingat = { nav.navigate(PENGINGAT) },
                    onLihatRekening = { nav.navigate(REKENING) }
                )
            }
            composable(AKTIVITAS) { AktivitasScreen(onTambah = { nav.navigate(TRANSAKSI_BARU) }) }
            composable(TARGET) { TargetScreen() }
            composable(PENGINGAT) { PengingatScreen() }
            composable(INSIGHT) {
                InsightScreen(
                    onBukaAnggaran = { nav.navigate(ANGGARAN) },
                    onEvaluasiBelanja = { nav.navigate(EVALUASI) }
                )
            }
            composable(TRANSAKSI_BARU) {
                TambahTransaksiScreen(onSelesai = { nav.popBackStack() })
            }
            composable(ANGGARAN) { AnggaranScreen(onBack = { nav.popBackStack() }) }
            composable(REKENING) { RekeningScreen(onBack = { nav.popBackStack() }) }
            composable(EVALUASI) { EvaluasiBelanjaScreen(onBack = { nav.popBackStack() }) }
            composable(
                route = INTERVENSI,
                arguments = listOf(navArgument("paket") { type = NavType.StringType })
            ) { backStackEntry ->
                PengingatIntervensiScreen(
                    paket = backStackEntry.arguments?.getString("paket").orEmpty(),
                    onSelesai = {
                        onIntervensiSelesai()
                        nav.navigate(BERANDA) {
                            popUpTo(BERANDA) { inclusive = false }
                            launchSingleTop = true
                        }
                    }
                )
            }
        }
    }
}
