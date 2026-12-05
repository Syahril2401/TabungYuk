package com.tabungyuk.app.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.view.View
import android.view.ViewGroup
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.tabungyuk.app.data.AnggaranRepository
import com.tabungyuk.app.data.LevelPeringatanAnggaran
import com.tabungyuk.app.data.PengingatRepository
import com.tabungyuk.app.data.ProfilLokal
import com.tabungyuk.app.data.RekeningRepository
import com.tabungyuk.app.data.RingkasanKeuangan
import com.tabungyuk.app.data.TabunganRepository
import com.tabungyuk.app.model.JenisTransaksi
import com.tabungyuk.app.model.KategoriPengeluaran
import com.tabungyuk.app.ocr.DrafBukti
import com.tabungyuk.app.ocr.PembacaBuktiTransaksi
import com.tabungyuk.app.pengingat.AplikasiTerpasang
import com.tabungyuk.app.pengingat.DaftarAplikasi
import com.tabungyuk.app.pengingat.DeteksiAplikasiService
import com.tabungyuk.app.pengingat.IzinAksesPenggunaan
import com.tabungyuk.app.ui.components.rememberPengendaliKameraStruk
import com.tabungyuk.app.ui.util.formatDurasiSingkat
import com.tabungyuk.app.ui.util.formatRupiah
import com.tabungyuk.app.ui.util.formatTanggal
import com.tabungyuk.app.ui.util.hariIniIso
import com.tabungyuk.app.ui.util.labelBulanIni
import com.tabungyuk.app.ui.util.labelHariIniPanjang
import com.tabungyuk.app.ui.util.millisUtcKeIso
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

private enum class Frame(val file: String) {
    SPLASH("splash.svg"), ONBOARDING("onboarding.svg"), LOGIN("login.svg"),
    HOME("home.svg"), TRANSACTIONS("transactions.svg"), ADD_TRANSACTION("add_transaction.svg"),
    SCAN_RECEIPT("scan_receipt.svg"), REVIEW_RECEIPT("review_receipt.svg"),
    SAVINGS("savings.svg"), CREATE_GOAL("create_goal.svg"), GOAL_DETAIL("goal_detail.svg"),
    EDIT_GOAL("create_goal.svg"), ADD_SAVINGS("add_savings.svg"), BUDGET("budget.svg"), SET_BUDGET("set_budget.svg"),
    INSIGHTS("insights.svg"), SMART_SPENDING("smart_spending.svg"),
    PURCHASE_EVALUATION("purchase_evaluation.svg"), SHOPPING_LOCK("shopping_lock.svg"),
    SELECT_APPS("select_apps.svg"), CHOOSE_DURATION("choose_duration.svg"),
    LOCK_CONFIRMATION("lock_confirmation.svg"), PERMISSION_GUIDE("permission_guide.svg"),
    LOCK_ACTIVE("lock_active.svg"), LOCK_COMPLETED("lock_completed.svg"),
    EMPTY_TRANSACTIONS("empty_transactions.svg"), BUDGET_ALERT("budget_alert.svg")
}

private enum class TargetTanggal { TRANSAKSI, TENGGAT, TENGGAT_EDIT, SETORAN }
private enum class ArahNavigasi { PUSH, POP, TAB }

private val TAB_FRAMES = setOf(
    Frame.HOME, Frame.TRANSACTIONS, Frame.SAVINGS, Frame.BUDGET,
    Frame.BUDGET_ALERT, Frame.INSIGHTS, Frame.SHOPPING_LOCK,
    Frame.LOCK_ACTIVE, Frame.EMPTY_TRANSACTIONS
)

private val NATIVE_FRAMES = setOf(
    Frame.ADD_TRANSACTION, Frame.SCAN_RECEIPT, Frame.REVIEW_RECEIPT,
    Frame.CREATE_GOAL, Frame.GOAL_DETAIL, Frame.EDIT_GOAL,
    Frame.ADD_SAVINGS, Frame.SET_BUDGET, Frame.SMART_SPENDING,
    Frame.CHOOSE_DURATION
)

@Composable
fun FigmaPrototypeScreen(
    paketPengingat: String? = null,
    onIntervensiSelesai: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current

    val tracked by PengingatRepository.aplikasi.collectAsState()
    val pemantauanAktif by PengingatRepository.statusAktif.collectAsState()
    val transaksiLokal by TabunganRepository.transaksi.collectAsState()
    val targetLokal by TabunganRepository.target.collectAsState()
    val batasAnggaran by AnggaranRepository.batas.collectAsState()
    val rekeningLokal by RekeningRepository.rekening.collectAsState()

    var stack by remember { mutableStateOf(listOf(Frame.SPLASH)) }
    var arahNav by remember { mutableStateOf(ArahNavigasi.TAB) }
    val frame = stack.last()

    // State formulir transaksi & OCR
    var jenis by remember { mutableStateOf(JenisTransaksi.PENGELUARAN) }
    var nominal by remember { mutableStateOf("") }
    var catatan by remember { mutableStateOf("") }
    var kategori by remember { mutableStateOf(KategoriPengeluaran.MAKAN) }
    var tanggalTransaksi by remember { mutableStateOf(hariIniIso()) }
    var targetTransaksiId by remember { mutableStateOf<String?>(null) }
    var pesanOcr by remember { mutableStateOf("Periksa nominal, tanggal, toko, dan kategori sebelum menyimpan.") }
    var sedangMemproses by remember { mutableStateOf(false) }

    // State formulir target & setoran
    var namaTarget by remember { mutableStateOf("") }
    var nominalTarget by remember { mutableStateOf("") }
    var tenggat by remember { mutableStateOf<String?>(null) }
    var editNamaTarget by remember { mutableStateOf("") }
    var editNominalTarget by remember { mutableStateOf("") }
    var editTenggat by remember { mutableStateOf<String?>(null) }
    var dialogHapusTarget by remember { mutableStateOf(false) }
    var selectedGoalId by remember { mutableStateOf<String?>(null) }
    var nominalSetoran by remember { mutableStateOf("") }
    var catatanSetoran by remember { mutableStateOf("") }
    var tanggalSetoran by remember { mutableStateOf(hariIniIso()) }

    // State anggaran
    var kategoriAnggaran by remember { mutableStateOf(KategoriPengeluaran.MAKAN) }
    var nominalAnggaran by remember { mutableStateOf("") }

    // State smart spending / evaluasi belanja
    var barangEvaluasi by remember { mutableStateOf("") }
    var hargaEvaluasi by remember { mutableStateOf("") }
    var kategoriEvaluasi by remember { mutableStateOf(KategoriPengeluaran.HIBURAN) }

    // State pengingat aplikasi (default: aturan jeda 24 jam)
    var durasiMillis by remember { mutableLongStateOf(24 * 60 * 60 * 1000L) }
    var menungguIzinPemantauan by remember { mutableStateOf(false) }
    var punyaIzinPenggunaan by remember { mutableStateOf(IzinAksesPenggunaan.sudahDiberikan(context)) }
    var daftarAplikasi by remember { mutableStateOf<List<AplikasiTerpasang>>(emptyList()) }
    var cariAplikasi by remember { mutableStateOf("") }
    var waktuSekarang by remember { mutableLongStateOf(System.currentTimeMillis()) }

    // State kamera pemindai struk langsung di aplikasi
    var punyaIzinKamera by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    val kameraStruk = rememberPengendaliKameraStruk()

    // State dialog & filter
    var dialogKategori by remember { mutableStateOf(false) }
    var dialogKategoriUntukEvaluasi by remember { mutableStateOf(false) }
    var dialogTargetTransaksi by remember { mutableStateOf(false) }
    var dialogAnggaran by remember { mutableStateOf(false) }
    var dialogAplikasi by remember { mutableStateOf(false) }
    var dialogFilter by remember { mutableStateOf(false) }
    var dialogRekening by remember { mutableStateOf(false) }
    var dialogAkhiriBreak by remember { mutableStateOf(false) }
    var dialogInfo by remember { mutableStateOf<Pair<String, String>?>(null) }
    var filterTransaksi by remember { mutableStateOf("Semua") }
    var tanggalPickerTarget by remember { mutableStateOf<TargetTanggal?>(null) }

    // Foto profil lokal perangkat
    var fotoProfil by remember { mutableStateOf<ImageBitmap?>(null) }

    // Input rekening manual (Multi-bank MVP)
    var inputBank by remember { mutableStateOf("") }
    var inputNamaRek by remember { mutableStateOf("") }
    var inputSaldoRek by remember { mutableStateOf("") }

    fun push(next: Frame) {
        arahNav = ArahNavigasi.PUSH
        stack = stack + next
    }
    fun pop() {
        if (stack.size > 1) {
            if (frame == Frame.PERMISSION_GUIDE) {
                menungguIzinPemantauan = false
                PengingatRepository.pemantauanAktif = false
            }
            arahNav = ArahNavigasi.POP
            stack = stack.dropLast(1)
        }
    }
    fun tab(next: Frame) {
        arahNav = ArahNavigasi.TAB
        stack = listOf(next)
    }
    fun bukaTabTransaksi() {
        tab(if (transaksiLokal.isEmpty()) Frame.EMPTY_TRANSACTIONS else Frame.TRANSACTIONS)
    }
    fun bukaTabPengingat() {
        val izin = IzinAksesPenggunaan.sudahDiberikan(context)
        punyaIzinPenggunaan = izin
        tab(if (pemantauanAktif && izin) Frame.LOCK_ACTIVE else Frame.SHOPPING_LOCK)
    }
    fun akhiriSesiBreak(pesanToast: String) {
        PengingatRepository.pemantauanAktif = false
        PengingatRepository.aturWaktuBerakhir(0L)
        DeteksiAplikasiService.hentikan(context)
        Toast.makeText(context, pesanToast, Toast.LENGTH_SHORT).show()
        tab(Frame.LOCK_COMPLETED)
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted && IzinAksesPenggunaan.sudahDiberikan(context)) {
            PengingatRepository.pemantauanAktif = true
            PengingatRepository.aturWaktuBerakhir(
                if (durasiMillis > 0L) System.currentTimeMillis() + durasiMillis else 0L
            )
            DeteksiAplikasiService.mulai(context)
            tab(Frame.LOCK_ACTIVE)
        } else {
            PengingatRepository.pemantauanAktif = false
            DeteksiAplikasiService.hentikan(context)
            Toast.makeText(
                context,
                "Izin notifikasi diperlukan agar pengingat dapat ditampilkan.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    fun terapkanHasilOcr(draft: DrafBukti) {
        nominal = draft.nominal?.toString().orEmpty()
        tanggalTransaksi = draft.tanggalIso ?: hariIniIso()
        catatan = draft.keterangan.orEmpty()
        draft.kategori?.let { kategori = it }
        pesanOcr = if (draft.teks.isBlank()) {
            "Tidak ada teks terbaca. Kamu tetap bisa mengisi data secara manual."
        } else {
            "Hasil OCR adalah perkiraan. Periksa & koreksi sebelum menyimpan."
        }
        push(Frame.REVIEW_RECEIPT)
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        punyaIzinKamera = granted
        if (!granted) {
            Toast.makeText(
                context,
                "Izin kamera ditolak. Kamu tetap bisa pilih foto dari galeri atau isi manual.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    fun ambilFotoDanPindai() {
        if (sedangMemproses) return
        if (!punyaIzinKamera) {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            return
        }
        sedangMemproses = true
        kameraStruk.ambilFoto(
            context = context,
            onSukses = { berkas ->
                scope.launch {
                    runCatching { PembacaBuktiTransaksi.bacaDariBerkasSementara(context, berkas) }
                        .onSuccess { draft -> terapkanHasilOcr(draft) }
                        .onFailure {
                            pesanOcr = "Gagal membaca struk. Silakan isi data transaksi secara manual."
                            Toast.makeText(
                                context,
                                "Gagal membaca foto struk. Kamu tetap bisa mengisi manual.",
                                Toast.LENGTH_LONG
                            ).show()
                            push(Frame.REVIEW_RECEIPT)
                        }
                    sedangMemproses = false
                }
            },
            onGagal = { pesan ->
                sedangMemproses = false
                Toast.makeText(context, pesan, Toast.LENGTH_LONG).show()
            }
        )
    }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                sedangMemproses = true
                runCatching { PembacaBuktiTransaksi.baca(context, uri) }
                    .onSuccess { draft -> terapkanHasilOcr(draft) }
                    .onFailure {
                        pesanOcr = "Gagal membaca foto. Silakan isi data transaksi secara manual."
                        Toast.makeText(
                            context,
                            "Gagal membaca foto. Kamu tetap bisa mengisi manual.",
                            Toast.LENGTH_LONG
                        ).show()
                        push(Frame.REVIEW_RECEIPT)
                    }
                sedangMemproses = false
            }
        }
    }

    val profilePhotoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val hasil = ProfilLokal.simpanFoto(context, uri)
                if (hasil != null) {
                    fotoProfil = hasil
                    Toast.makeText(context, "Foto profil diperbarui.", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Gagal memuat foto yang dipilih.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        fotoProfil = ProfilLokal.muatFoto(context)
    }

    LaunchedEffect(paketPengingat) {
        if (paketPengingat != null && frame in setOf(Frame.SPLASH, Frame.ONBOARDING)) {
            tab(Frame.HOME)
        }
    }

    LaunchedEffect(frame) {
        if (frame == Frame.SPLASH) {
            delay(1_000)
            if (stack.lastOrNull() == Frame.SPLASH) {
                tab(if (paketPengingat != null) Frame.HOME else Frame.ONBOARDING)
            }
        }
        if ((frame == Frame.SELECT_APPS || frame == Frame.LOCK_ACTIVE) && daftarAplikasi.isEmpty()) {
            daftarAplikasi = withContext(Dispatchers.IO) { DaftarAplikasi.muat(context) }
        }
        if (frame == Frame.SCAN_RECEIPT) {
            punyaIzinKamera = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        }
        if (frame in setOf(Frame.SHOPPING_LOCK, Frame.LOCK_ACTIVE, Frame.PERMISSION_GUIDE)) {
            punyaIzinPenggunaan = IzinAksesPenggunaan.sudahDiberikan(context)
            if (!punyaIzinPenggunaan && pemantauanAktif) {
                PengingatRepository.pemantauanAktif = false
                DeteksiAplikasiService.hentikan(context)
            }
        }
    }

    LaunchedEffect(frame, pemantauanAktif) {
        if (frame == Frame.LOCK_ACTIVE) {
            while (true) {
                waktuSekarang = System.currentTimeMillis()
                val berakhir = PengingatRepository.waktuBerakhir()
                if (!pemantauanAktif || (berakhir in 1..waktuSekarang)) {
                    PengingatRepository.pemantauanAktif = false
                    PengingatRepository.aturWaktuBerakhir(0L)
                    DeteksiAplikasiService.hentikan(context)
                    tab(Frame.LOCK_COMPLETED)
                    break
                }
                delay(1_000)
            }
        }
    }

    DisposableEffect(lifecycleOwner, frame, menungguIzinPemantauan) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val izinSekarang = IzinAksesPenggunaan.sudahDiberikan(context)
                punyaIzinPenggunaan = izinSekarang
                if (frame == Frame.PERMISSION_GUIDE && menungguIzinPemantauan && izinSekarang) {
                    menungguIzinPemantauan = false
                    aktifkanPemantauanDenganIzin(context, durasiMillis, permissionLauncher) {
                        tab(Frame.LOCK_ACTIVE)
                    }
                } else if (!izinSekarang && pemantauanAktif) {
                    PengingatRepository.pemantauanAktif = false
                    DeteksiAplikasiService.hentikan(context)
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Tombol/gesture kembali bawaan HP kembali ke layar sebelumnya bila berada di sub-halaman.
    BackHandler(enabled = stack.size > 1) { pop() }

    val ringkasanBeranda = remember(transaksiLokal, targetLokal) {
        RingkasanKeuangan.hitungBeranda(transaksiLokal, targetLokal)
    }
    val statusAnggaran = remember(transaksiLokal, batasAnggaran) {
        RingkasanKeuangan.hitungStatusAnggaran(transaksiLokal, batasAnggaran)
    }
    val ringkasanInsight = remember(transaksiLokal, targetLokal, batasAnggaran) {
        RingkasanKeuangan.hitungInsight(transaksiLokal, targetLokal, batasAnggaran)
    }
    val targetAktif = ringkasanBeranda.targetAktif
    val targetDetail = remember(targetLokal, selectedGoalId, targetAktif) {
        targetLokal.firstOrNull { it.id == selectedGoalId } ?: targetAktif
    }
    val transaksiTersaring = remember(transaksiLokal, filterTransaksi) {
        when (filterTransaksi) {
            "Pengeluaran" -> transaksiLokal.filter { it.jenis == JenisTransaksi.PENGELUARAN }
            "Pemasukan" -> transaksiLokal.filter { it.jenis == JenisTransaksi.MENABUNG }
            else -> transaksiLokal
        }
    }
    val aplikasiAktif = remember(tracked) { tracked.filter { it.aktif } }

    Box(Modifier.fillMaxSize().background(FigmaBg)) {
        val statusBarHeight = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
        val navBarHeight = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        val bottomBarBackdrop = if (frame in TAB_FRAMES) androidx.compose.ui.graphics.Color.White else FigmaBg

        // Latar status bar atas
        Box(
            Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(statusBarHeight)
                .background(FigmaBg)
        )
        // Latar navigation bar bawaan HP di bagian bawah agar tidak menimpa UI
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(navBarHeight)
                .background(bottomBarBackdrop)
        )

        // Seluruh halaman (baik Compose native maupun SVG + overlay) dianimasikan menyatu di dalam AnimatedContent
        AnimatedContent(
            targetState = frame,
            modifier = Modifier
                .fillMaxSize()
                .padding(top = statusBarHeight, bottom = navBarHeight),
            transitionSpec = {
                when (arahNav) {
                    ArahNavigasi.PUSH ->
                        (slideInHorizontally(tween(220)) { it / 6 } + fadeIn(tween(200))) togetherWith
                            (slideOutHorizontally(tween(180)) { -it / 10 } + fadeOut(tween(150)))
                    ArahNavigasi.POP ->
                        (slideInHorizontally(tween(220)) { -it / 6 } + fadeIn(tween(200))) togetherWith
                            (slideOutHorizontally(tween(180)) { it / 10 } + fadeOut(tween(150)))
                    ArahNavigasi.TAB ->
                        fadeIn(tween(170)) togetherWith fadeOut(tween(130))
                }
            },
            label = "tabungyuk-page-transition"
        ) { displayed ->
            if (displayed in NATIVE_FRAMES) {
                when (displayed) {
                    Frame.ADD_TRANSACTION -> AddTransactionPage(
                        jenis = jenis,
                        onJenisChange = { jenis = it },
                        nominal = nominal,
                        onNominalChange = { nominal = it },
                        kategori = kategori,
                        targetTerpilih = targetLokal.firstOrNull { it.id == targetTransaksiId },
                        tanggalIso = tanggalTransaksi,
                        catatan = catatan,
                        onCatatanChange = { catatan = it },
                        onPilihKategoriAtauTarget = {
                            if (jenis == JenisTransaksi.PENGELUARAN) {
                                dialogKategoriUntukEvaluasi = false
                                dialogKategori = true
                            } else {
                                dialogTargetTransaksi = true
                            }
                        },
                        onPilihTanggal = { tanggalPickerTarget = TargetTanggal.TRANSAKSI },
                        onBukaScanStruk = { push(Frame.SCAN_RECEIPT) },
                        onSimpan = {
                            val value = nominal.toLongOrNull()
                            if (value == null || value <= 0L) {
                                Toast.makeText(context, "Masukkan nominal lebih dari Rp0.", Toast.LENGTH_SHORT).show()
                            } else {
                                scope.launch {
                                    val katSimpan = if (jenis == JenisTransaksi.PENGELUARAN) kategori else null
                                    val tgtSimpan = if (jenis == JenisTransaksi.MENABUNG) targetTransaksiId else null
                                    TabunganRepository.tambahTransaksi(
                                        jenis = jenis,
                                        nominal = value,
                                        kategori = katSimpan,
                                        catatan = catatan,
                                        tanggalIso = tanggalTransaksi,
                                        targetId = tgtSimpan
                                    )
                                    val pesanPeringatan = if (jenis == JenisTransaksi.PENGELUARAN) {
                                        AnggaranRepository.pesanJikaMelewati(TabunganRepository.transaksi.value)
                                    } else null
                                    Toast.makeText(
                                        context,
                                        pesanPeringatan ?: "Transaksi tersimpan di perangkat.",
                                        if (pesanPeringatan != null) Toast.LENGTH_LONG else Toast.LENGTH_SHORT
                                    ).show()
                                    nominal = ""
                                    catatan = ""
                                    targetTransaksiId = null
                                    tab(Frame.TRANSACTIONS)
                                }
                            }
                        },
                        onBack = { pop() }
                    )

                    Frame.SCAN_RECEIPT -> ScanReceiptPage(
                        punyaIzinKamera = punyaIzinKamera,
                        sedangMemproses = sedangMemproses,
                        kameraStruk = kameraStruk,
                        onMintaIzinKamera = { cameraPermissionLauncher.launch(Manifest.permission.CAMERA) },
                        onAmbilFoto = { ambilFotoDanPindai() },
                        onPilihGaleri = {
                            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        onIsiManual = {
                            tanggalTransaksi = hariIniIso()
                            push(Frame.ADD_TRANSACTION)
                        },
                        onBack = { pop() }
                    )

                    Frame.REVIEW_RECEIPT -> ReviewReceiptPage(
                        pesanOcr = pesanOcr,
                        catatan = catatan,
                        onCatatanChange = { catatan = it },
                        tanggalIso = tanggalTransaksi,
                        kategori = kategori,
                        nominal = nominal,
                        onNominalChange = { nominal = it },
                        onPilihTanggal = { tanggalPickerTarget = TargetTanggal.TRANSAKSI },
                        onPilihKategori = {
                            dialogKategoriUntukEvaluasi = false
                            dialogKategori = true
                        },
                        onSimpan = {
                            val amount = nominal.toLongOrNull()
                            if (amount == null || amount <= 0L) {
                                Toast.makeText(context, "Periksa nominal hasil OCR (harus lebih dari Rp0).", Toast.LENGTH_SHORT).show()
                            } else {
                                scope.launch {
                                    TabunganRepository.tambahTransaksi(
                                        jenis = JenisTransaksi.PENGELUARAN,
                                        nominal = amount,
                                        kategori = kategori,
                                        catatan = catatan,
                                        tanggalIso = tanggalTransaksi,
                                        targetId = null
                                    )
                                    Toast.makeText(context, "Transaksi dari struk tersimpan.", Toast.LENGTH_SHORT).show()
                                    nominal = ""
                                    catatan = ""
                                    tab(Frame.TRANSACTIONS)
                                }
                            }
                        },
                        onBack = { pop() }
                    )

                    Frame.CREATE_GOAL -> CreateGoalPage(
                        namaTarget = namaTarget,
                        onNamaTargetChange = { namaTarget = it },
                        nominalTarget = nominalTarget,
                        onNominalTargetChange = { nominalTarget = it },
                        tenggatIso = tenggat,
                        onPilihTenggat = { tanggalPickerTarget = TargetTanggal.TENGGAT },
                        onHapusTenggat = { tenggat = null },
                        onSimpan = {
                            val amount = nominalTarget.toLongOrNull()
                            if (namaTarget.isBlank() || amount == null || amount <= 0L) {
                                Toast.makeText(context, "Isi nama dan nominal target lebih dari Rp0.", Toast.LENGTH_SHORT).show()
                            } else {
                                scope.launch {
                                    val baru = TabunganRepository.tambahTarget(namaTarget, amount, tenggat)
                                    if (baru != null) selectedGoalId = baru.id
                                    Toast.makeText(context, "Target tersimpan di perangkat.", Toast.LENGTH_SHORT).show()
                                    namaTarget = ""
                                    nominalTarget = ""
                                    tenggat = null
                                    tab(Frame.SAVINGS)
                                }
                            }
                        },
                        onBack = { pop() }
                    )

                    Frame.ADD_SAVINGS -> AddSavingsPage(
                        goal = targetDetail,
                        nominalSetoran = nominalSetoran,
                        onNominalSetoranChange = { nominalSetoran = it },
                        tanggalSetoran = tanggalSetoran,
                        catatanSetoran = catatanSetoran,
                        onCatatanSetoranChange = { catatanSetoran = it },
                        onPilihTanggal = { tanggalPickerTarget = TargetTanggal.SETORAN },
                        onSimpan = {
                            val goal = targetDetail
                            val amount = nominalSetoran.toLongOrNull()
                            if (goal == null) {
                                Toast.makeText(context, "Buat target tabungan dahulu.", Toast.LENGTH_SHORT).show()
                            } else if (amount == null || amount <= 0L) {
                                Toast.makeText(context, "Masukkan nominal setoran lebih dari Rp0.", Toast.LENGTH_SHORT).show()
                            } else {
                                scope.launch {
                                    val catatanFinal = catatanSetoran.trim().ifBlank { "Setoran untuk ${goal.nama}" }
                                    TabunganRepository.tambahTransaksi(
                                        jenis = JenisTransaksi.MENABUNG,
                                        nominal = amount,
                                        kategori = null,
                                        catatan = catatanFinal,
                                        tanggalIso = tanggalSetoran,
                                        targetId = goal.id
                                    )
                                    Toast.makeText(context, "Setoran tersimpan di perangkat.", Toast.LENGTH_SHORT).show()
                                    nominalSetoran = ""
                                    catatanSetoran = ""
                                    tab(Frame.GOAL_DETAIL)
                                }
                            }
                        },
                        onBack = { pop() }
                    )

                    Frame.SET_BUDGET -> SetBudgetPage(
                        batasAnggaran = batasAnggaran,
                        onEditKategori = { item, limit ->
                            kategoriAnggaran = item
                            nominalAnggaran = limit.takeIf { it > 0L }?.toString().orEmpty()
                            dialogAnggaran = true
                        },
                        onSelesai = { tab(Frame.BUDGET) },
                        onBack = { pop() }
                    )

                    Frame.SMART_SPENDING -> SmartSpendingPage(
                        targetAktif = targetAktif,
                        saldoTercatat = ringkasanBeranda.saldoTercatat,
                        barangEvaluasi = barangEvaluasi,
                        onBarangChange = { barangEvaluasi = it },
                        hargaEvaluasi = hargaEvaluasi,
                        onHargaChange = { hargaEvaluasi = it },
                        kategoriEvaluasi = kategoriEvaluasi,
                        onPilihKategori = {
                            dialogKategoriUntukEvaluasi = true
                            dialogKategori = true
                        },
                        onEvaluasi = {
                            val harga = hargaEvaluasi.toLongOrNull()
                            if (barangEvaluasi.isBlank() || harga == null || harga <= 0L) {
                                Toast.makeText(context, "Isi nama barang dan perkiraan harga lebih dari Rp0.", Toast.LENGTH_SHORT).show()
                            } else {
                                push(Frame.PURCHASE_EVALUATION)
                            }
                        },
                        onBack = { pop() }
                    )

                    Frame.GOAL_DETAIL -> {
                        val goal = targetDetail
                        val riwayatSetoran = remember(transaksiLokal, goal) {
                            if (goal == null) emptyList()
                            else transaksiLokal.filter { tx ->
                                tx.jenis == JenisTransaksi.MENABUNG &&
                                    tx.catatan.contains(goal.nama, ignoreCase = true)
                            }
                        }
                        GoalDetailPage(
                            goal = goal,
                            riwayatSetoran = riwayatSetoran,
                            onEdit = {
                                if (goal != null) {
                                    editNamaTarget = goal.nama
                                    editNominalTarget = goal.nominalTarget.toString()
                                    editTenggat = goal.tenggat
                                    push(Frame.EDIT_GOAL)
                                }
                            },
                            onTambahSetoran = {
                                nominalSetoran = ""
                                catatanSetoran = ""
                                tanggalSetoran = hariIniIso()
                                push(Frame.ADD_SAVINGS)
                            },
                            onBack = { pop() }
                        )
                    }

                    Frame.EDIT_GOAL -> EditGoalPage(
                        goal = targetDetail,
                        namaTarget = editNamaTarget,
                        onNamaTargetChange = { editNamaTarget = it },
                        nominalTarget = editNominalTarget,
                        onNominalTargetChange = { editNominalTarget = it },
                        tenggatIso = editTenggat,
                        onPilihTenggat = { tanggalPickerTarget = TargetTanggal.TENGGAT_EDIT },
                        onHapusTenggat = { editTenggat = null },
                        onSimpan = {
                            val goal = targetDetail
                            val amount = editNominalTarget.toLongOrNull()
                            if (goal == null) {
                                pop()
                            } else if (editNamaTarget.isBlank() || amount == null || amount <= 0L) {
                                Toast.makeText(context, "Isi nama dan nominal target lebih dari Rp0.", Toast.LENGTH_SHORT).show()
                            } else {
                                scope.launch {
                                    TabunganRepository.perbaruiTarget(goal.id, editNamaTarget, amount, editTenggat)
                                    Toast.makeText(context, "Perubahan target disimpan.", Toast.LENGTH_SHORT).show()
                                    pop()
                                }
                            }
                        },
                        onMintaHapus = { dialogHapusTarget = true },
                        onBack = { pop() }
                    )

                    Frame.CHOOSE_DURATION -> ChooseDurationPage(
                        durasiTerpilihMillis = durasiMillis,
                        onPilihDurasi = { durasiMillis = it },
                        onLanjut = { push(Frame.LOCK_CONFIRMATION) },
                        onBack = { pop() }
                    )

                    else -> Unit
                }
            } else {
                // Halaman berbasis SVG Figma: WebView + overlay + tap layer disatukan dalam satu Box
                var svgSiap by remember(displayed) { mutableStateOf(false) }
                LaunchedEffect(displayed) {
                    delay(180)
                    svgSiap = true
                }
                val kontenAlpha by animateFloatAsState(
                    targetValue = if (svgSiap) 1f else 0f,
                    animationSpec = tween(140),
                    label = "svg-fade"
                )

                BoxWithConstraints(
                    Modifier
                        .fillMaxSize()
                        .background(FigmaBg)
                        .graphicsLayer { alpha = kontenAlpha }
                ) {
                    val bottomCrop = if (displayed in TAB_FRAMES) FIGMA_BOTTOM_BAR_CROP else FIGMA_BOTTOM_SAFE_HEIGHT
                    val visibleFigmaHeight = 852f - FIGMA_STATUS_BAR_HEIGHT - bottomCrop
                    val sx = maxWidth / 393f
                    val sy = maxHeight / visibleFigmaHeight

                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { ctx ->
                            WebView(ctx).apply {
                                layoutParams = ViewGroup.LayoutParams(-1, -1)
                                settings.javaScriptEnabled = false
                                settings.allowFileAccess = true
                                settings.allowContentAccess = false
                                settings.setSupportZoom(false)
                                isVerticalScrollBarEnabled = false
                                isHorizontalScrollBarEnabled = false
                                overScrollMode = View.OVER_SCROLL_NEVER
                                webViewClient = object : WebViewClient() {
                                    override fun onPageCommitVisible(view: WebView?, url: String?) {
                                        svgSiap = true
                                    }
                                    override fun onPageFinished(view: WebView?, url: String?) {
                                        svgSiap = true
                                    }
                                }
                                setBackgroundColor(Color.rgb(243, 247, 255))
                            }
                        },
                        update = { view ->
                            val tagKunci = "${displayed.file}:$bottomCrop"
                            if (view.tag != tagKunci) {
                                view.tag = tagKunci
                                val topVh = String.format(Locale.US, "%.4f", -FIGMA_STATUS_BAR_HEIGHT / visibleFigmaHeight * 100f)
                                val heightVh = String.format(Locale.US, "%.4f", 852f / visibleFigmaHeight * 100f)
                                val bgHex = if (displayed in TAB_FRAMES) "#FFFFFF" else "#F3F7FF"
                                view.loadDataWithBaseURL(
                                    "file:///android_asset/",
                                    """<!doctype html><meta name="viewport" content="width=device-width,initial-scale=1,maximum-scale=1,user-scalable=no"><style>html,body{margin:0;width:100%;height:100%;overflow:hidden;overscroll-behavior:none;touch-action:none;background:$bgHex}img{position:absolute;left:0;top:${topVh}vh;display:block;width:100vw;height:${heightVh}vh;object-fit:fill;user-select:none;-webkit-user-drag:none}</style><img src="figma/${displayed.file}">""",
                                    "text/html",
                                    "UTF-8",
                                    null
                                )
                            }
                        }
                    )

                    // Layer tap terikat ke `displayed`
                    Box(Modifier.fillMaxSize().pointerInput(displayed, stack, tracked, transaksiLokal, pemantauanAktif) {
                        detectTapGestures { tap ->
                            val x = tap.x / size.width * 393f
                            val y = FIGMA_STATUS_BAR_HEIGHT + tap.y / size.height * visibleFigmaHeight
                            fun hit(left: Float, top: Float, width: Float, height: Float) =
                                x in left..(left + width) && y in top..(top + height)

                            when {
                                displayed == Frame.ONBOARDING && (hit(315f, 35f, 70f, 55f) || hit(24f, 700f, 345f, 85f)) ->
                                    tab(Frame.HOME)

                                TAB_FRAMES.contains(displayed) && hit(0f, 752f, 393f, 100f) -> when {
                                    x < 78f -> tab(Frame.HOME)
                                    x < 157f -> bukaTabTransaksi()
                                    x < 236f -> bukaTabPengingat()
                                    x < 314f -> tab(Frame.SAVINGS)
                                    else -> tab(Frame.INSIGHTS)
                                }

                                // HOME
                                displayed == Frame.HOME && hit(24f, 250f, 345f, 80f) -> {
                                    if (targetAktif != null) {
                                        selectedGoalId = targetAktif.id
                                        push(Frame.GOAL_DETAIL)
                                    } else {
                                        push(Frame.CREATE_GOAL)
                                    }
                                }
                                displayed == Frame.HOME && hit(24f, 335f, 80f, 100f) -> {
                                    tanggalTransaksi = hariIniIso()
                                    push(Frame.ADD_TRANSACTION)
                                }
                                displayed == Frame.HOME && hit(105f, 335f, 86f, 100f) -> push(Frame.SCAN_RECEIPT)
                                displayed == Frame.HOME && hit(192f, 335f, 86f, 100f) -> push(Frame.CREATE_GOAL)
                                displayed == Frame.HOME && hit(279f, 335f, 90f, 100f) -> bukaTabPengingat()
                                displayed == Frame.HOME && hit(24f, 590f, 170f, 70f) -> push(Frame.BUDGET)
                                displayed == Frame.HOME && hit(199f, 590f, 170f, 70f) -> push(Frame.SMART_SPENDING)
                                displayed == Frame.HOME && hit(300f, 665f, 75f, 55f) -> bukaTabTransaksi()
                                displayed == Frame.HOME && hit(290f, 35f, 45f, 55f) -> bukaTabPengingat()
                                displayed == Frame.HOME && hit(335f, 35f, 55f, 60f) -> dialogRekening = true

                                // TRANSACTIONS & EMPTY_TRANSACTIONS
                                displayed == Frame.TRANSACTIONS && hit(300f, 45f, 85f, 65f) -> dialogFilter = true
                                displayed == Frame.TRANSACTIONS && hit(24f, 675f, 345f, 75f) -> {
                                    tanggalTransaksi = hariIniIso()
                                    push(Frame.ADD_TRANSACTION)
                                }
                                displayed == Frame.EMPTY_TRANSACTIONS && hit(24f, 675f, 345f, 85f) -> {
                                    tanggalTransaksi = hariIniIso()
                                    push(Frame.ADD_TRANSACTION)
                                }

                                // SAVINGS
                                displayed == Frame.SAVINGS && hit(24f, 590f, 345f, 70f) -> push(Frame.CREATE_GOAL)

                                // BUDGET & INSIGHTS
                                displayed == Frame.BUDGET && hit(285f, 35f, 100f, 100f) -> push(Frame.SET_BUDGET)
                                displayed == Frame.INSIGHTS && hit(280f, 35f, 105f, 100f) -> push(Frame.SET_BUDGET)
                                displayed == Frame.BUDGET_ALERT && hit(24f, 480f, 345f, 60f) -> push(Frame.SET_BUDGET)
                                displayed == Frame.BUDGET_ALERT && hit(24f, 550f, 345f, 70f) -> tab(Frame.BUDGET)

                                // PURCHASE_EVALUATION
                                displayed == Frame.PURCHASE_EVALUATION && hit(24f, 690f, 345f, 60f) -> {
                                    Toast.makeText(context, "Keputusan bijak! Pembelian ditunda.", Toast.LENGTH_SHORT).show()
                                    tab(Frame.HOME)
                                }
                                displayed == Frame.PURCHASE_EVALUATION && hit(24f, 755f, 345f, 60f) -> {
                                    jenis = JenisTransaksi.PENGELUARAN
                                    nominal = hargaEvaluasi
                                    catatan = barangEvaluasi
                                    kategori = kategoriEvaluasi
                                    tanggalTransaksi = hariIniIso()
                                    push(Frame.ADD_TRANSACTION)
                                }

                                // SHOPPING_LOCK FLOW
                                displayed == Frame.SHOPPING_LOCK && hit(24f, 595f, 345f, 80f) -> push(Frame.SELECT_APPS)
                                displayed == Frame.SELECT_APPS && hit(24f, 750f, 345f, 70f) -> {
                                    if (aplikasiAktif.isEmpty()) {
                                        Toast.makeText(context, "Pilih minimal 1 aplikasi terlebih dahulu.", Toast.LENGTH_SHORT).show()
                                        dialogAplikasi = true
                                    } else {
                                        push(Frame.CHOOSE_DURATION)
                                    }
                                }
                                displayed == Frame.LOCK_CONFIRMATION && hit(24f, 690f, 345f, 60f) -> {
                                    if (aplikasiAktif.isEmpty()) {
                                        Toast.makeText(context, "Pilih minimal 1 aplikasi terlebih dahulu.", Toast.LENGTH_SHORT).show()
                                        push(Frame.SELECT_APPS)
                                    } else if (IzinAksesPenggunaan.sudahDiberikan(context)) {
                                        aktifkanPemantauanDenganIzin(context, durasiMillis, permissionLauncher) {
                                            tab(Frame.LOCK_ACTIVE)
                                        }
                                    } else {
                                        PengingatRepository.pemantauanAktif = false
                                        menungguIzinPemantauan = true
                                        push(Frame.PERMISSION_GUIDE)
                                    }
                                }
                                displayed == Frame.PERMISSION_GUIDE && hit(24f, 750f, 345f, 70f) -> {
                                    menungguIzinPemantauan = true
                                    IzinAksesPenggunaan.bukaPengaturan(context)
                                }
                                displayed == Frame.LOCK_COMPLETED && hit(24f, 750f, 345f, 75f) -> tab(Frame.SHOPPING_LOCK)

                                // Tombol kembali pojok kiri atas
                                x < 64f && y in 32f..108f && stack.size > 1 -> pop()
                            }
                        }
                    })

                    // Overlay dinamis per halaman — ikut bergerak & fade bersama `displayed`!
                    when (displayed) {
                        Frame.HOME -> {
                            FigmaValue(labelHariIniPanjang(), 24f, 32f, 225f, 25f, sx, sy, 11f, FigmaBg, FigmaMuted)
                            FigmaValue("Hi, Teman!", 24f, 51f, 165f, 30f, sx, sy, 24f, FigmaBg)
                            fotoProfil?.let { avatarBitmap ->
                                Box(
                                    modifier = Modifier
                                        .offset(sx * 325f, sy * (31f - FIGMA_STATUS_BAR_HEIGHT))
                                        .size(sx * 48f, sy * 49f)
                                        .background(FigmaBg)
                                        .clickable { dialogRekening = true },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Image(
                                        bitmap = avatarBitmap,
                                        contentDescription = "Foto profil",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(sx * 42f)
                                            .clip(CircleShape)
                                            .border(1.dp, androidx.compose.ui.graphics.Color.White, CircleShape)
                                    )
                                }
                            }
                            FigmaValue(
                                formatRupiah(ringkasanBeranda.saldoTercatat),
                                39f, 130f, 290f, 52f, sx, sy, 31f, FigmaCardBlue, FigmaInk, FontWeight.Bold
                            )
                            FigmaValue(formatRupiah(ringkasanBeranda.pemasukanBulanIni), 39f, 199f, 165f, 28f, sx, sy, 16f, FigmaCardBlue)
                            FigmaValue(formatRupiah(ringkasanBeranda.pengeluaranBulanIni), 245f, 202f, 120f, 35f, sx, sy, 14f, FigmaCardBlue)

                            FigmaValue(targetAktif?.nama ?: "Buat target tabungan", 63f, 262f, 230f, 28f, sx, sy, 16f, androidx.compose.ui.graphics.Color.White)
                            FigmaValue("${targetAktif?.persentase ?: 0}%", 318f, 262f, 46f, 28f, sx, sy, 16f, androidx.compose.ui.graphics.Color.White, FigmaPrimaryDark, FontWeight.Bold)
                            FigmaProgress(targetAktif?.progres ?: 0f, 38f, 288f, 318f, 14f, sx, sy)
                            FigmaValue(formatRupiah(targetAktif?.terkumpul ?: 0L), 38f, 307f, 150f, 26f, sx, sy, 14f, androidx.compose.ui.graphics.Color.White)
                            FigmaValue(
                                targetAktif?.let { "dari ${formatRupiah(it.nominalTarget)}" } ?: "Belum ada target",
                                236f, 304f, 126f, 31f, sx, sy, 11f, androidx.compose.ui.graphics.Color.White, FigmaMuted
                            )

                            FigmaValue(formatRupiah(ringkasanBeranda.totalMingguIni), 38f, 451f, 205f, 37f, sx, sy, 21f, androidx.compose.ui.graphics.Color.White, FigmaInk, FontWeight.Bold)
                            val (teksPerubahan, warnaPerubahan) = if (ringkasanBeranda.totalMingguLalu > 0L) {
                                val persen = ((ringkasanBeranda.totalMingguIni - ringkasanBeranda.totalMingguLalu) * 100 /
                                    ringkasanBeranda.totalMingguLalu).toInt()
                                if (persen <= 0) "↓ ${kotlin.math.abs(persen)}% vs minggu lalu" to FigmaGreen
                                else "↑ $persen% vs minggu lalu" to FigmaRed
                            } else "Minggu ini" to FigmaGreen
                            FigmaValue(teksPerubahan, 244f, 449f, 118f, 30f, sx, sy, 9.5f, androidx.compose.ui.graphics.Color.White, warnaPerubahan, FontWeight.SemiBold)
                            FigmaWeeklyChart(ringkasanBeranda.pengeluaranMingguan, 38f, 481f, 318f, 76f, sx, sy)

                            val transaksiTerbaru = transaksiLokal.take(4)
                            val posisiTransaksi = listOf(48f to 665f, 224f to 665f, 48f to 706f, 224f to 706f)
                            posisiTransaksi.forEachIndexed { index, (px, py) ->
                                val tx = transaksiTerbaru.getOrNull(index)
                                val label = tx?.catatan?.takeIf(String::isNotBlank)
                                    ?: tx?.kategori?.label
                                    ?: tx?.jenis?.label
                                    ?: ""
                                val teksNominal = tx?.let {
                                    (if (it.jenis == JenisTransaksi.PENGELUARAN) "−" else "+") + formatRupiah(it.nominal)
                                }.orEmpty()
                                val warnaNominal = when (tx?.jenis) {
                                    JenisTransaksi.MENABUNG -> FigmaGreen
                                    JenisTransaksi.PENGELUARAN -> FigmaRed
                                    null -> FigmaMuted
                                }
                                FigmaValue(label, px, py, 145f, 23f, sx, sy, 12.5f, FigmaBg)
                                FigmaValue(teksNominal, px, py + 20f, 145f, 22f, sx, sy, 11f, FigmaBg, warnaNominal)
                            }
                            if (transaksiTerbaru.isEmpty()) {
                                FigmaValue("Belum ada transaksi", 48f, 665f, 165f, 23f, sx, sy, 12.5f, FigmaBg, FigmaMuted)
                            }
                        }

                        Frame.TRANSACTIONS -> {
                            val totalMasukFilter = transaksiTersaring.filter { it.jenis == JenisTransaksi.MENABUNG }.sumOf { it.nominal }
                            val totalKeluarFilter = transaksiTersaring.filter { it.jenis == JenisTransaksi.PENGELUARAN }.sumOf { it.nominal }

                            FigmaSurfaceCard(24f, 150f, 345f, 84f, sx, sy, background = FigmaCardBlue) {
                                Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text("Pemasukan", fontSize = 11.sp, color = FigmaMuted)
                                        Text(formatRupiah(totalMasukFilter), fontSize = 15.sp, fontWeight = FontWeight.Bold, color = FigmaGreen, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                                        Text("Pengeluaran", fontSize = 11.sp, color = FigmaMuted)
                                        Text(formatRupiah(totalKeluarFilter), fontSize = 15.sp, fontWeight = FontWeight.Bold, color = FigmaRed, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }

                            FigmaSurfaceCard(24f, 246f, 345f, 424f, sx, sy, background = FigmaBg, cornerRadiusDp = 12f, paddingHorizontal = 0f, paddingVertical = 4f) {
                                Column(Modifier.fillMaxSize()) {
                                    Row(Modifier.fillMaxWidth().padding(bottom = 8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Text("Filter: $filterTransaksi (${transaksiTersaring.size})", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = FigmaMuted)
                                        Text("Ubah filter", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = FigmaPrimaryDark, modifier = Modifier.clickable { dialogFilter = true })
                                    }
                                    if (transaksiTersaring.isEmpty()) {
                                        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(androidx.compose.ui.graphics.Color.White).padding(20.dp), contentAlignment = Alignment.Center) {
                                            Text("Belum ada transaksi untuk filter \"$filterTransaksi\".", fontSize = 13.sp, color = FigmaMuted)
                                        }
                                    } else {
                                        LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            items(transaksiTersaring, key = { it.id }) { tx ->
                                                val isMasuk = tx.jenis == JenisTransaksi.MENABUNG
                                                Row(
                                                    Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(androidx.compose.ui.graphics.Color.White).padding(horizontal = 14.dp, vertical = 10.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Column(Modifier.weight(1f)) {
                                                        Text(tx.catatan.ifBlank { tx.kategori?.label ?: tx.jenis.label }, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = FigmaInk, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                        Text("${tx.kategori?.label ?: tx.jenis.label} • ${formatTanggal(tx.waktu)}", fontSize = 11.sp, color = FigmaMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                    }
                                                    Spacer(Modifier.width(8.dp))
                                                    Text((if (isMasuk) "+" else "−") + formatRupiah(tx.nominal), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = if (isMasuk) FigmaGreen else FigmaRed, maxLines = 1)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Frame.SAVINGS -> {
                            val totalTerkumpul = targetLokal.sumOf { it.terkumpul }
                            val totalNominalTarget = targetLokal.sumOf { it.nominalTarget }
                            val jumlahSelesai = targetLokal.count { it.kurang == 0L && it.nominalTarget > 0L }

                            FigmaSurfaceCard(24f, 112f, 345f, 150f, sx, sy, background = FigmaCardBlue) {
                                Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                                    Text("Total tabungan target tercatat", fontSize = 12.sp, color = FigmaMuted)
                                    Text(formatRupiah(totalTerkumpul), fontSize = 26.sp, fontWeight = FontWeight.Bold, color = FigmaInk, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        if (targetLokal.isEmpty()) "Belum ada target tabungan lokal"
                                        else "${targetLokal.size} target ($jumlahSelesai tercapai) • Total sasaran ${formatRupiah(totalNominalTarget)}",
                                        fontSize = 11.5.sp, color = FigmaPrimaryDark, maxLines = 2, overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            FigmaSurfaceCard(24f, 276f, 345f, 306f, sx, sy, background = FigmaBg, cornerRadiusDp = 12f, paddingHorizontal = 0f, paddingVertical = 4f) {
                                if (targetLokal.isEmpty()) {
                                    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(androidx.compose.ui.graphics.Color.White).padding(20.dp), contentAlignment = Alignment.Center) {
                                        Text("Belum ada target tabungan.\nTekan tombol di bawah untuk membuat target pertamamu.", fontSize = 13.sp, color = FigmaMuted)
                                    }
                                } else {
                                    LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        items(targetLokal, key = { it.id }) { goal ->
                                            val selesai = goal.kurang == 0L && goal.nominalTarget > 0L
                                            Column(
                                                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(androidx.compose.ui.graphics.Color.White)
                                                    .clickable { selectedGoalId = goal.id; push(Frame.GOAL_DETAIL) }.padding(14.dp),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                                    Text(goal.nama, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = FigmaInk, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                                    Text(if (selesai) "Tercapai ✓" else "${goal.persentase}%", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = if (selesai) FigmaGreen else FigmaPrimaryDark)
                                                }
                                                LinearProgressIndicator(progress = { goal.progres }, modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp)), color = if (selesai) FigmaGreen else FigmaPrimary, trackColor = FigmaBg)
                                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                    Text(formatRupiah(goal.terkumpul), fontSize = 12.sp, color = FigmaInk)
                                                    Text("dari ${formatRupiah(goal.nominalTarget)}", fontSize = 11.5.sp, color = FigmaMuted)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Frame.BUDGET -> {
                            val totalBatas = statusAnggaran.sumOf { it.batas }
                            val totalTerpakai = statusAnggaran.filter { it.batas > 0L }.sumOf { it.terpakai }
                            val peringatan = statusAnggaran.filter {
                                it.level == LevelPeringatanAnggaran.TERLAMPAUI || it.level == LevelPeringatanAnggaran.HAMPIR_HABIS
                            }

                            FigmaSurfaceCard(24f, 112f, 345f, 128f, sx, sy, background = FigmaCardBlue) {
                                Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                                    Text("Anggaran ${labelBulanIni()}", fontSize = 12.sp, color = FigmaMuted)
                                    Text(formatRupiah(totalTerpakai), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = FigmaInk, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        if (totalBatas > 0L) "dari total batas ${formatRupiah(totalBatas)} • Sisa ${formatRupiah((totalBatas - totalTerpakai).coerceAtLeast(0L))}"
                                        else "Belum ada batas kategori diatur. Ketuk kategori untuk mengatur.",
                                        fontSize = 11.5.sp, color = FigmaPrimaryDark, maxLines = 2
                                    )
                                }
                            }

                            FigmaSurfaceCard(24f, 256f, 345f, 336f, sx, sy, background = androidx.compose.ui.graphics.Color.White) {
                                Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                                    statusAnggaran.forEach { st ->
                                        val warnaBar = when (st.level) {
                                            LevelPeringatanAnggaran.TERLAMPAUI -> FigmaRed
                                            LevelPeringatanAnggaran.HAMPIR_HABIS -> FigmaAmber
                                            else -> FigmaPrimary
                                        }
                                        val sub = when (st.level) {
                                            LevelPeringatanAnggaran.TERLAMPAUI -> "Batas terlampaui (${st.persentase}%)"
                                            LevelPeringatanAnggaran.HAMPIR_HABIS -> "Mendekati batas (${st.persentase}%)"
                                            LevelPeringatanAnggaran.BELUM_DIATUR -> "Ketuk untuk atur batas"
                                            LevelPeringatanAnggaran.AMAN -> null
                                        }
                                        FigmaCategoryProgressRow(
                                            label = st.kategori.label,
                                            rightText = if (st.batas > 0L) "${formatRupiah(st.terpakai)} / ${formatRupiah(st.batas)}" else formatRupiah(st.terpakai),
                                            progress = st.rasio,
                                            barColor = warnaBar,
                                            subtitle = sub,
                                            onClick = {
                                                kategoriAnggaran = st.kategori
                                                nominalAnggaran = st.batas.takeIf { it > 0L }?.toString().orEmpty()
                                                dialogAnggaran = true
                                            }
                                        )
                                    }
                                }
                            }

                            if (peringatan.isNotEmpty()) {
                                val item = peringatan.first()
                                FigmaSurfaceCard(24f, 606f, 345f, 52f, sx, sy, background = androidx.compose.ui.graphics.Color(0xFFFFF3E3), borderColor = FigmaAmber, cornerRadiusDp = 14f, onClick = { push(Frame.BUDGET_ALERT) }) {
                                    Text(
                                        text = if (item.level == LevelPeringatanAnggaran.TERLAMPAUI)
                                            "Peringatan: ${item.kategori.label} melebihi batas (${item.persentase}%). Ketuk detail."
                                        else "Perhatian: ${item.kategori.label} sudah terpakai ${item.persentase}%. Ketuk detail.",
                                        fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = FigmaInk, maxLines = 2
                                    )
                                }
                            } else {
                                FigmaSurfaceCard(24f, 606f, 345f, 44f, sx, sy, background = FigmaBg, cornerRadiusDp = 12f) {
                                    Text("Dihitung dari catatan lokal bulan berjalan.", fontSize = 11.sp, color = FigmaMuted)
                                }
                            }
                        }

                        Frame.BUDGET_ALERT -> {
                            val terlampaui = statusAnggaran.filter {
                                it.level == LevelPeringatanAnggaran.TERLAMPAUI || it.level == LevelPeringatanAnggaran.HAMPIR_HABIS
                            }
                            FigmaSurfaceCard(24f, 205f, 345f, 265f, sx, sy, background = androidx.compose.ui.graphics.Color.White) {
                                Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text(if (terlampaui.isEmpty()) "Anggaran bulan ini aman" else "Peringatan Anggaran ${labelBulanIni()}", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = FigmaInk)
                                    if (terlampaui.isEmpty()) {
                                        Text("Belum ada kategori yang melewati 80% batas anggaran bulananmu.", fontSize = 13.sp, color = FigmaMuted)
                                    } else {
                                        terlampaui.take(3).forEach { st ->
                                            FigmaCategoryProgressRow(
                                                label = st.kategori.label,
                                                rightText = "${formatRupiah(st.terpakai)} / ${formatRupiah(st.batas)}",
                                                progress = st.rasio,
                                                barColor = if (st.level == LevelPeringatanAnggaran.TERLAMPAUI) FigmaRed else FigmaAmber,
                                                subtitle = if (st.level == LevelPeringatanAnggaran.TERLAMPAUI) "Terlampaui (${st.persentase}%)" else "Peringatan awal (${st.persentase}%)"
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Frame.INSIGHTS -> {
                            FigmaSurfaceCard(24f, 112f, 345f, 130f, sx, sy, background = FigmaCardBlue) {
                                Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                                    Text("Total pengeluaran tercatat", fontSize = 12.sp, color = FigmaMuted)
                                    Text(formatRupiah(ringkasanInsight.totalPengeluaran), fontSize = 25.sp, fontWeight = FontWeight.Bold, color = FigmaInk, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${ringkasanInsight.rentangTanggal} • ${ringkasanInsight.jumlahTransaksi} transaksi", fontSize = 11.5.sp, color = FigmaPrimaryDark, maxLines = 2)
                                }
                            }

                            FigmaSurfaceCard(24f, 258f, 345f, 238f, sx, sy, background = androidx.compose.ui.graphics.Color.White) {
                                Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("Pola pengeluaran per kategori", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = FigmaInk)
                                    if (ringkasanInsight.perKategori.isEmpty()) {
                                        Text("Belum ada data pengeluaran tercatat. Catat transaksi untuk melihat rincian per kategori.", fontSize = 12.sp, color = FigmaMuted)
                                    } else {
                                        val totalKeluar = ringkasanInsight.totalPengeluaran.coerceAtLeast(1L)
                                        ringkasanInsight.perKategori.take(4).forEach { (kat, jumlah) ->
                                            val persen = (jumlah * 100 / totalKeluar).toInt()
                                            FigmaCategoryProgressRow(kat.label, "${formatRupiah(jumlah)} ($persen%)", jumlah.toFloat() / totalKeluar, FigmaPrimary)
                                        }
                                    }
                                }
                            }

                            FigmaSurfaceCard(24f, 551f, 345f, 189f, sx, sy, background = androidx.compose.ui.graphics.Color.White) {
                                Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                                    Text("Insight & saran tabungan", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = FigmaInk)
                                    Text(ringkasanInsight.rekomendasi, fontSize = 12.sp, color = FigmaInk, lineHeight = 16.sp, maxLines = 4, overflow = TextOverflow.Ellipsis)
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Lihat peringatan anggaran", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = FigmaPrimaryDark, modifier = Modifier.clickable { push(Frame.BUDGET_ALERT) })
                                        Text("Evaluasi belanja", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = FigmaPrimaryDark, modifier = Modifier.clickable { push(Frame.SMART_SPENDING) })
                                    }
                                }
                            }
                        }

                        Frame.PURCHASE_EVALUATION -> {
                            val harga = hargaEvaluasi.toLongOrNull() ?: 0L
                            val statusKat = statusAnggaran.firstOrNull { it.kategori == kategoriEvaluasi }
                            FigmaSurfaceCard(24f, 216f, 345f, 150f, sx, sy, background = androidx.compose.ui.graphics.Color.White) {
                                Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceEvenly) {
                                    Text("Rencana pembelian", fontSize = 12.sp, color = FigmaMuted)
                                    Text(barangEvaluasi.ifBlank { "Barang rencana belanja" }, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = FigmaInk, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${formatRupiah(harga)} • ${kategoriEvaluasi.label}", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = FigmaPrimaryDark)
                                }
                            }
                            FigmaSurfaceCard(24f, 382f, 345f, 146f, sx, sy, background = FigmaCardBlue) {
                                Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceEvenly) {
                                    Text("Dampak terhadap target & anggaran", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = FigmaInk)
                                    val teksTarget = if (targetAktif != null && targetAktif.kurang > 0L && harga > 0L) {
                                        "Setara ${(harga * 100 / targetAktif.kurang).toInt()}% dari sisa target ${targetAktif.nama} (${formatRupiah(targetAktif.kurang)})."
                                    } else "Belum ada target aktif yang berjalan."
                                    val teksAnggaran = if (statusKat != null && statusKat.batas > 0L) {
                                        val proyeksi = statusKat.terpakai + harga
                                        if (proyeksi > statusKat.batas) "Akan melebihi anggaran ${kategoriEvaluasi.label} (${formatRupiah(proyeksi)} / ${formatRupiah(statusKat.batas)})."
                                        else "Masih dalam batas anggaran ${kategoriEvaluasi.label} (sisa ${formatRupiah(statusKat.batas - proyeksi)})."
                                    } else "Belum ada batas anggaran untuk ${kategoriEvaluasi.label}."
                                    Text(teksTarget, fontSize = 12.sp, color = FigmaInk)
                                    Text(teksAnggaran, fontSize = 12.sp, color = FigmaPrimaryDark)
                                }
                            }
                            FigmaSurfaceCard(24f, 544f, 345f, 102f, sx, sy, background = androidx.compose.ui.graphics.Color.White) {
                                Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center) {
                                    Text("Keputusan tetap di tanganmu. TabungYuk tidak memblokir transaksi.", fontSize = 12.sp, color = FigmaMuted)
                                }
                            }
                        }

                        Frame.SHOPPING_LOCK -> {
                            FigmaSurfaceCard(24f, 346f, 345f, 44f, sx, sy, background = FigmaCardBlue) {
                                Text(
                                    text = if (punyaIzinPenggunaan) "Izin Akses Penggunaan aktif • ${aplikasiAktif.size} aplikasi dipilih"
                                    else "Izin Akses Penggunaan belum aktif • Pemantauan nonaktif",
                                    fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = FigmaPrimaryDark, maxLines = 1, overflow = TextOverflow.Ellipsis
                                )
                            }
                            FigmaSurfaceCard(24f, 456f, 345f, 128f, sx, sy, background = androidx.compose.ui.graphics.Color.White) {
                                Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                                    Text("Status: ${if (pemantauanAktif && punyaIzinPenggunaan) "Sedang memantau" else "Nonaktif"}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = if (pemantauanAktif && punyaIzinPenggunaan) FigmaGreen else FigmaInk)
                                    Text(
                                        if (aplikasiAktif.isEmpty()) "Belum ada aplikasi dipilih. Pilih aplikasi belanja atau m-banking yang ingin diberi jeda pengingat."
                                        else "Aplikasi dipilih: ${aplikasiAktif.joinToString { it.label.ifBlank { it.packageName } }}",
                                        fontSize = 12.sp, color = FigmaMuted, maxLines = 3, overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        Frame.SELECT_APPS -> {
                            FigmaSurfaceCard(24f, 240f, 345f, 368f, sx, sy, background = androidx.compose.ui.graphics.Color.White) {
                                Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text("Aplikasi terpilih (${aplikasiAktif.size})", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = FigmaInk)
                                        if (aplikasiAktif.isEmpty()) {
                                            Text("Belum ada aplikasi dipilih. Ketuk tombol di bawah untuk memilih dari aplikasi yang terpasang di perangkat.", fontSize = 12.sp, color = FigmaMuted)
                                        } else {
                                            aplikasiAktif.take(6).forEach { app ->
                                                Text("• ${app.label.ifBlank { app.packageName }}", fontSize = 12.5.sp, color = FigmaInk, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            }
                                            if (aplikasiAktif.size > 6) Text("+${aplikasiAktif.size - 6} aplikasi lainnya", fontSize = 11.5.sp, color = FigmaMuted)
                                        }
                                    }
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        TextButton(onClick = { dialogAplikasi = true }) { Text("Pilih / Ubah Aplikasi") }
                                        if (aplikasiAktif.isNotEmpty()) {
                                            TextButton(onClick = {
                                                PengingatRepository.hapusSemuaPilihan()
                                                DeteksiAplikasiService.hentikan(context)
                                                Toast.makeText(context, "Semua pilihan aplikasi dihapus.", Toast.LENGTH_SHORT).show()
                                            }) { Text("Hapus semua", color = FigmaRed) }
                                        }
                                    }
                                }
                            }
                        }

                        Frame.LOCK_CONFIRMATION -> {
                            FigmaSurfaceCard(24f, 112f, 345f, 222f, sx, sy, background = FigmaCardBlue) {
                                Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceEvenly) {
                                    Text("Ringkasan pengingat", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = FigmaInk)
                                    Text("Durasi pemantauan: ${formatDurasiSingkat(durasiMillis)}", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = FigmaPrimaryDark)
                                    Text(
                                        "Aplikasi (${aplikasiAktif.size}): " + if (aplikasiAktif.isEmpty()) "Belum dipilih" else aplikasiAktif.joinToString { it.label.ifBlank { it.packageName } },
                                        fontSize = 12.sp, color = FigmaInk, maxLines = 3, overflow = TextOverflow.Ellipsis
                                    )
                                    Text("Status izin Usage Access: ${if (punyaIzinPenggunaan) "Aktif" else "Perlu diaktifkan di Pengaturan Android"}", fontSize = 11.5.sp, color = FigmaMuted)
                                }
                            }
                            FigmaSurfaceCard(24f, 350f, 345f, 173f, sx, sy, background = androidx.compose.ui.graphics.Color.White) {
                                Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceEvenly) {
                                    Text("Batasan privasi TabungYuk", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = FigmaInk)
                                    Text("• Tidak memblokir atau menutup aplikasi lain.", fontSize = 12.sp, color = FigmaMuted)
                                    Text("• Tidak membaca isi layar, PIN, rekening, atau kata sandi.", fontSize = 12.sp, color = FigmaMuted)
                                    Text("• Kamu dapat mematikan pemantauan kapan saja.", fontSize = 12.sp, color = FigmaMuted)
                                }
                            }
                        }

                        Frame.LOCK_ACTIVE -> {
                            val waktuBerakhir = PengingatRepository.waktuBerakhir()
                            val sisaMillis = (waktuBerakhir - waktuSekarang).coerceAtLeast(0L)
                            FigmaSurfaceCard(24f, 112f, 345f, 42f, sx, sy, background = FigmaCardBlue, cornerRadiusDp = 16f, paddingHorizontal = 14f, paddingVertical = 8f) {
                                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.CenterStart) {
                                    Text(
                                        text = "Pengingat aktif • Aplikasi tetap bisa dibuka kapan saja.",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = FigmaPrimaryDark,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            FigmaSurfaceCard(24f, 170f, 345f, 199f, sx, sy, background = FigmaCardBlue, cornerRadiusDp = 24f) {
                                Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceEvenly, horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Pemantauan Pengingat Aktif", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = FigmaPrimaryDark)
                                    Text(
                                        text = if (waktuBerakhir > 0L) formatDurasiSingkat(sisaMillis) else "Aktif Terus",
                                        fontSize = 28.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = FigmaInk
                                    )
                                    Text(
                                        text = if (waktuBerakhir > 0L) "Kamu bisa melepas satu aplikasi atau mengakhiri sesi kapan saja."
                                        else "Notifikasi pengingat muncul saat kamu membuka aplikasi terpilih.",
                                        fontSize = 11.5.sp,
                                        color = FigmaMuted,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                            FigmaSurfaceCard(
                                x = 16f,
                                y = 380f,
                                width = 361f,
                                height = 366f,
                                sx = sx,
                                sy = sy,
                                background = FigmaBg,
                                cornerRadiusDp = 0f,
                                paddingHorizontal = 8f,
                                paddingVertical = 4f
                            ) {
                                Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Column(
                                        Modifier
                                            .weight(1f)
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(20.dp))
                                            .background(androidx.compose.ui.graphics.Color.White)
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Aplikasi yang dipantau (${aplikasiAktif.size})",
                                                fontSize = 13.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = FigmaInk
                                            )
                                            Text(
                                                text = "+ Ubah",
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = FigmaPrimaryDark,
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .clickable { dialogAplikasi = true }
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                        if (aplikasiAktif.isEmpty()) {
                                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = "Belum ada aplikasi yang dipantau.",
                                                    fontSize = 12.sp,
                                                    color = FigmaMuted
                                                )
                                            }
                                        } else {
                                            LazyColumn(
                                                Modifier.fillMaxSize(),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                items(aplikasiAktif, key = { it.packageName }) { app ->
                                                    val namaApp = app.label.ifBlank { app.packageName }
                                                    Row(
                                                        Modifier
                                                            .fillMaxWidth()
                                                            .clip(RoundedCornerShape(12.dp))
                                                            .background(FigmaBg)
                                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(
                                                            text = namaApp,
                                                            fontSize = 12.5.sp,
                                                            fontWeight = FontWeight.Medium,
                                                            color = FigmaInk,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                            modifier = Modifier.weight(1f)
                                                        )
                                                        Spacer(Modifier.width(8.dp))
                                                        Box(
                                                            Modifier
                                                                .clip(RoundedCornerShape(10.dp))
                                                                .background(androidx.compose.ui.graphics.Color(0xFFFDECEC))
                                                                .clickable {
                                                                    scope.launch {
                                                                        PengingatRepository.setAktif(app.packageName, namaApp, false)
                                                                        PengingatRepository.bersihkanTunda(app.packageName)
                                                                        if (PengingatRepository.paketAktif().isEmpty()) {
                                                                            akhiriSesiBreak("Semua aplikasi dilepas. Sesi break diakhiri.")
                                                                        } else {
                                                                            Toast.makeText(
                                                                                context,
                                                                                "$namaApp dilepas dari sesi break.",
                                                                                Toast.LENGTH_SHORT
                                                                            ).show()
                                                                        }
                                                                    }
                                                                }
                                                                .padding(horizontal = 10.dp, vertical = 5.dp)
                                                        ) {
                                                            Text(
                                                                text = "Lepas",
                                                                fontSize = 11.5.sp,
                                                                fontWeight = FontWeight.SemiBold,
                                                                color = FigmaRed
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    Box(
                                        Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(androidx.compose.ui.graphics.Color(0xFFFDECEC))
                                            .border(1.dp, FigmaRed, RoundedCornerShape(16.dp))
                                            .clickable { dialogAkhiriBreak = true },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "Akhiri Break Sekarang",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = FigmaRed
                                        )
                                    }
                                }
                            }
                        }

                        else -> Unit
                    }
                }
            }
        }
    }

    // =========================================================================
    // DIALOG MATERIAL 3 (Palet Warna TabungYuk)
    // =========================================================================

    paketPengingat?.let { paket ->
        val namaApp = remember(paket) { DaftarAplikasi.namaAplikasi(context, paket) }
        val peringatanAnggaran = remember(transaksiLokal, batasAnggaran) { AnggaranRepository.pesanJikaMelewati(transaksiLokal) }
        AlertDialog(
            onDismissRequest = onIntervensiSelesai,
            title = { Text("Sebentar dulu, $namaApp dibuka") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (peringatanAnggaran != null) Text(peringatanAnggaran, color = FigmaRed, fontWeight = FontWeight.SemiBold)
                    if (targetAktif != null && targetAktif.kurang > 0L) {
                        Text("Target ${targetAktif.nama} baru tercapai ${targetAktif.persentase}% (masih kurang ${formatRupiah(targetAktif.kurang)}).")
                    } else {
                        Text("Mau jeda sebentar sebelum lanjut? Menunda belanja impulsif membantu anggaran tetap aman.")
                    }
                    Text("TabungYuk hanya memberi pengingat dan tidak memblokir atau membaca transaksi di $namaApp.", fontSize = 12.sp, color = FigmaMuted)
                    TextButton(
                        onClick = {
                            PengingatRepository.tunda(paket, System.currentTimeMillis() + PengingatRepository.DURASI_TUNDA_MILLIS)
                            Toast.makeText(context, "Pengingat $namaApp ditunda 30 menit.", Toast.LENGTH_SHORT).show()
                            onIntervensiSelesai()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Ingatkan nanti (30 menit)") }
                    TextButton(
                        onClick = {
                            scope.launch {
                                PengingatRepository.setAktif(paket, namaApp, false)
                                Toast.makeText(context, "Pengingat untuk $namaApp dimatikan.", Toast.LENGTH_SHORT).show()
                                onIntervensiSelesai()
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Jangan ingatkan aplikasi ini", color = FigmaRed) }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    context.packageManager.getLaunchIntentForPackage(paket)?.let(context::startActivity)
                    onIntervensiSelesai()
                }) { Text("Lanjut ke $namaApp") }
            },
            dismissButton = { TextButton(onClick = onIntervensiSelesai) { Text("Tetap di TabungYuk") } },
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            textContentColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    if (dialogRekening) {
        val totalRekening = rekeningLokal.sumOf { it.saldo }
        AlertDialog(
            onDismissRequest = { dialogRekening = false },
            title = { Text("Profil & Rekening Manual") },
            text = {
                LazyColumn(modifier = Modifier.heightIn(max = 420.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    item {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(FigmaBg)
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (fotoProfil != null) {
                                Image(
                                    bitmap = fotoProfil!!,
                                    contentDescription = "Pratinjau foto profil",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(CircleShape)
                                        .border(1.5.dp, FigmaPrimary, CircleShape)
                                )
                            } else {
                                Box(
                                    Modifier
                                        .size(52.dp)
                                        .clip(CircleShape)
                                        .background(FigmaCardBlue),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Person,
                                        contentDescription = "Avatar bawaan",
                                        tint = FigmaPrimaryDark
                                    )
                                }
                            }
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("Foto Profil", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = FigmaInk)
                                Text(
                                    if (fotoProfil != null) "Tersimpan lokal di perangkat" else "Memakai avatar bawaan",
                                    fontSize = 11.sp,
                                    color = FigmaMuted
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    TextButton(
                                        onClick = {
                                            profilePhotoPicker.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        }
                                    ) { Text("Ganti Foto", fontSize = 12.sp) }
                                    if (fotoProfil != null) {
                                        TextButton(
                                            onClick = {
                                                scope.launch {
                                                    ProfilLokal.hapusFoto(context)
                                                    fotoProfil = null
                                                    Toast.makeText(context, "Foto profil dikembalikan ke bawaan.", Toast.LENGTH_SHORT).show()
                                                }
                                            }
                                        ) { Text("Reset", color = FigmaRed, fontSize = 12.sp) }
                                    }
                                }
                            }
                        }
                    }
                    item { HorizontalDivider() }
                    item {
                        Text("Aplikasi berjalan lokal tanpa akun online. Menghapus aplikasi atau data aplikasi dapat menghapus catatan lokal.", fontSize = 12.sp, color = FigmaMuted)
                    }
                    item {
                        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(FigmaCardBlue).padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("Ringkasan rekening manual (terpisah dari saldo transaksi)", fontSize = 11.sp, color = FigmaMuted)
                            Text(formatRupiah(totalRekening), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = FigmaInk)
                            Text("Saldo dimasukkan manual, bukan saldo real-time bank.", fontSize = 11.sp, color = FigmaPrimaryDark)
                        }
                    }
                    if (rekeningLokal.isNotEmpty()) {
                        items(rekeningLokal, key = { it.id }) { rek ->
                            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(FigmaBg).padding(horizontal = 10.dp, vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text("${rek.bank} • ${rek.nama}", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = FigmaInk)
                                    Text(formatRupiah(rek.saldo), fontSize = 12.sp, color = FigmaPrimaryDark)
                                }
                                TextButton(onClick = { RekeningRepository.hapus(rek.id) }) { Text("Hapus", color = FigmaRed, fontSize = 12.sp) }
                            }
                        }
                    }
                    item { HorizontalDivider() }
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Tambah rekening manual", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = FigmaInk)
                            OutlinedTextField(inputBank, { inputBank = it }, label = { Text("Bank / e-wallet (mis. BCA, GoPay)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(inputNamaRek, { inputNamaRek = it }, label = { Text("Label rekening") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(inputSaldoRek, { inputSaldoRek = it.filter(Char::isDigit) }, label = { Text("Saldo manual (Rp)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                            TextButton(
                                onClick = {
                                    val s = inputSaldoRek.toLongOrNull()
                                    if (inputBank.isBlank() || inputNamaRek.isBlank() || s == null) {
                                        Toast.makeText(context, "Lengkapi nama bank, label, dan saldo.", Toast.LENGTH_SHORT).show()
                                    } else {
                                        RekeningRepository.tambah(inputBank, inputNamaRek, s)
                                        inputBank = ""; inputNamaRek = ""; inputSaldoRek = ""
                                        Toast.makeText(context, "Rekening manual tersimpan.", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                modifier = Modifier.align(Alignment.End)
                            ) { Text("+ Simpan Rekening") }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { dialogRekening = false }) { Text("Tutup") } },
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            textContentColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    if (dialogKategori) AlertDialog(
        onDismissRequest = { dialogKategori = false },
        title = { Text("Pilih kategori pengeluaran") },
        text = {
            Column {
                KategoriPengeluaran.entries.forEach { item ->
                    TextButton(
                        onClick = {
                            if (dialogKategoriUntukEvaluasi) kategoriEvaluasi = item else kategori = item
                            dialogKategori = false
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(item.label) }
                }
            }
        },
        confirmButton = { TextButton(onClick = { dialogKategori = false }) { Text("Tutup") } },
        containerColor = MaterialTheme.colorScheme.surface,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        textContentColor = MaterialTheme.colorScheme.onSurfaceVariant
    )

    if (dialogTargetTransaksi) AlertDialog(
        onDismissRequest = { dialogTargetTransaksi = false },
        title = { Text("Alokasikan pemasukan ke target") },
        text = {
            Column {
                TextButton(onClick = { targetTransaksiId = null; dialogTargetTransaksi = false }, modifier = Modifier.fillMaxWidth()) { Text("Pemasukan umum (tanpa target)") }
                targetLokal.forEach { goal ->
                    TextButton(onClick = { targetTransaksiId = goal.id; dialogTargetTransaksi = false }, modifier = Modifier.fillMaxWidth()) { Text("${goal.nama} (${goal.persentase}%)") }
                }
            }
        },
        confirmButton = { TextButton(onClick = { dialogTargetTransaksi = false }) { Text("Tutup") } },
        containerColor = MaterialTheme.colorScheme.surface,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        textContentColor = MaterialTheme.colorScheme.onSurfaceVariant
    )

    if (dialogAnggaran) AlertDialog(
        onDismissRequest = { dialogAnggaran = false },
        title = { Text("Anggaran ${kategoriAnggaran.label}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(nominalAnggaran, { nominalAnggaran = it.filter(Char::isDigit) }, label = { Text("Batas per bulan (Rp)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                if ((batasAnggaran[kategoriAnggaran] ?: 0L) > 0L) {
                    TextButton(onClick = {
                        AnggaranRepository.hapus(kategoriAnggaran)
                        Toast.makeText(context, "Batas ${kategoriAnggaran.label} dihapus.", Toast.LENGTH_SHORT).show()
                        dialogAnggaran = false
                    }) { Text("Hapus batas kategori", color = FigmaRed) }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val amount = nominalAnggaran.toLongOrNull()
                if (amount != null && amount > 0L) {
                    AnggaranRepository.simpan(kategoriAnggaran, amount)
                    Toast.makeText(context, "Anggaran ${kategoriAnggaran.label} disimpan.", Toast.LENGTH_SHORT).show()
                    dialogAnggaran = false
                } else {
                    Toast.makeText(context, "Masukkan nominal batas lebih dari Rp0.", Toast.LENGTH_SHORT).show()
                }
            }) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = { dialogAnggaran = false }) { Text("Batal") } },
        containerColor = MaterialTheme.colorScheme.surface,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        textContentColor = MaterialTheme.colorScheme.onSurfaceVariant
    )

    if (dialogAplikasi) {
        val hasilCari = remember(daftarAplikasi, cariAplikasi) {
            if (cariAplikasi.isBlank()) daftarAplikasi
            else daftarAplikasi.filter { it.label.contains(cariAplikasi, ignoreCase = true) || it.packageName.contains(cariAplikasi, ignoreCase = true) }
        }
        fun tutupDialogAplikasi() {
            dialogAplikasi = false
            if (frame == Frame.LOCK_ACTIVE && PengingatRepository.paketAktif().isEmpty()) {
                akhiriSesiBreak("Tidak ada aplikasi dipantau. Sesi break diakhiri.")
            }
        }
        AlertDialog(
            onDismissRequest = { tutupDialogAplikasi() },
            title = { Text("Pilih aplikasi yang dipantau") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(cariAplikasi, { cariAplikasi = it }, label = { Text("Cari aplikasi") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    LazyColumn(modifier = Modifier.heightIn(max = 280.dp)) {
                        items(hasilCari, key = { it.packageName }) { app ->
                            val active = tracked.any { it.packageName == app.packageName && it.aktif }
                            Row(
                                Modifier.fillMaxWidth().clickable { scope.launch { PengingatRepository.setAktif(app.packageName, app.label, !active) } }.padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(checked = active, onCheckedChange = { checked -> scope.launch { PengingatRepository.setAktif(app.packageName, app.label, checked) } })
                                Text(app.label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { tutupDialogAplikasi() }) { Text("Selesai") } },
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            textContentColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    if (dialogAkhiriBreak) {
        AlertDialog(
            onDismissRequest = { dialogAkhiriBreak = false },
            title = { Text("Akhiri sesi break?") },
            text = {
                Text(
                    "Pemantauan dan notifikasi pengingat akan langsung dihentikan meskipun sisa waktu belum habis. " +
                        "Kamu tetap bisa menyalakannya lagi kapan saja."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        dialogAkhiriBreak = false
                        akhiriSesiBreak("Sesi break dihentikan.")
                    }
                ) { Text("Ya, Akhiri", color = FigmaRed, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { dialogAkhiriBreak = false }) { Text("Lanjutkan Break") }
            },
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            textContentColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    dialogInfo?.let { (title, message) ->
        AlertDialog(
            onDismissRequest = { dialogInfo = null },
            title = { Text(title) },
            text = { Text(message) },
            confirmButton = { TextButton(onClick = { dialogInfo = null }) { Text("Mengerti") } },
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            textContentColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    if (dialogFilter) AlertDialog(
        onDismissRequest = { dialogFilter = false },
        title = { Text("Filter transaksi") },
        text = {
            Column {
                listOf("Semua", "Pengeluaran", "Pemasukan").forEach { pilihan ->
                    TextButton(onClick = { filterTransaksi = pilihan; dialogFilter = false }, modifier = Modifier.fillMaxWidth()) {
                        Text(if (pilihan == filterTransaksi) "$pilihan ✓" else pilihan, fontWeight = if (pilihan == filterTransaksi) FontWeight.Bold else FontWeight.Normal)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { dialogFilter = false }) { Text("Tutup") } },
        containerColor = MaterialTheme.colorScheme.surface,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        textContentColor = MaterialTheme.colorScheme.onSurfaceVariant
    )

    if (dialogHapusTarget) {
        val goalHapus = targetDetail
        AlertDialog(
            onDismissRequest = { dialogHapusTarget = false },
            title = { Text("Hapus target?") },
            text = {
                Text(
                    "Target \"${goalHapus?.nama.orEmpty()}\" akan dihapus dari daftar target. " +
                        "Riwayat transaksi yang sudah tercatat tetap tersimpan."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    dialogHapusTarget = false
                    if (goalHapus != null) {
                        scope.launch {
                            TabunganRepository.hapusTarget(goalHapus.id)
                            selectedGoalId = null
                            Toast.makeText(context, "Target \"${goalHapus.nama}\" dihapus.", Toast.LENGTH_SHORT).show()
                            tab(Frame.SAVINGS)
                        }
                    }
                }) { Text("Hapus", color = FigmaRed, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { dialogHapusTarget = false }) { Text("Batal") }
            },
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            textContentColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    tanggalPickerTarget?.let { target ->
        val picker = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { tanggalPickerTarget = null },
            confirmButton = {
                TextButton(onClick = {
                    picker.selectedDateMillis?.let { millis ->
                        val iso = millisUtcKeIso(millis)
                        when (target) {
                            TargetTanggal.TRANSAKSI -> tanggalTransaksi = iso
                            TargetTanggal.TENGGAT -> tenggat = iso
                            TargetTanggal.TENGGAT_EDIT -> editTenggat = iso
                            TargetTanggal.SETORAN -> tanggalSetoran = iso
                        }
                    }
                    tanggalPickerTarget = null
                }) { Text("Pilih") }
            },
            dismissButton = { TextButton(onClick = { tanggalPickerTarget = null }) { Text("Batal") } }
        ) {
            DatePicker(state = picker, colors = DatePickerDefaults.colors(containerColor = MaterialTheme.colorScheme.surface))
        }
    }
}

private fun aktifkanPemantauanDenganIzin(
    context: android.content.Context,
    durasiMillis: Long,
    launcher: androidx.activity.result.ActivityResultLauncher<String>,
    onAktif: () -> Unit
) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
    ) {
        launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
    } else {
        PengingatRepository.pemantauanAktif = true
        PengingatRepository.aturWaktuBerakhir(
            if (durasiMillis > 0L) System.currentTimeMillis() + durasiMillis else 0L
        )
        DeteksiAplikasiService.mulai(context)
        onAktif()
    }
}
