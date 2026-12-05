package com.tabungyuk.app.ui.components

import android.content.Context
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import java.io.File

/**
 * Pengendali kamera in-app untuk memicu pemotretan struk langsung dari tombol UI.
 */
class PengendaliKameraStruk {
    internal var imageCapture: ImageCapture? = null
    internal var camera: Camera? = null

    val siap: Boolean
        get() = imageCapture != null

    fun ambilFoto(
        context: Context,
        onSukses: (File) -> Unit,
        onGagal: (String) -> Unit
    ) {
        val capture = imageCapture
        if (capture == null) {
            onGagal("Kamera belum siap. Tunggu sebentar atau pilih foto dari galeri.")
            return
        }
        val berkas = File(context.cacheDir, "struk_${System.currentTimeMillis()}.jpg")
        val outputOptions = ImageCapture.OutputFileOptions.Builder(berkas).build()
        val executor = ContextCompat.getMainExecutor(context)

        capture.takePicture(
            outputOptions,
            executor,
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                    onSukses(berkas)
                }

                override fun onError(exception: ImageCaptureException) {
                    runCatching { berkas.delete() }
                    onGagal("Gagal mengambil foto struk. Coba lagi atau pilih dari galeri.")
                }
            }
        )
    }
}

@Composable
fun rememberPengendaliKameraStruk(): PengendaliKameraStruk = remember { PengendaliKameraStruk() }

/**
 * Viewfinder kamera langsung di dalam aplikasi TabungYuk menggunakan CameraX.
 * Gambar hanya diproses lokal oleh ML Kit dan tidak diunggah ke server.
 */
@Composable
fun KameraScanStruk(
    pengendali: PengendaliKameraStruk,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember {
        PreviewView(context).apply {
            // COMPATIBLE (TextureView) agar menyatu rapi dengan overlay & dialog Compose.
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }

    var flashAktif by remember { mutableStateOf(false) }
    var punyaFlash by remember { mutableStateOf(false) }
    var pesanError by remember { mutableStateOf<String?>(null) }

    DisposableEffect(lifecycleOwner, previewView) {
        val providerFuture = ProcessCameraProvider.getInstance(context)
        val executor = ContextCompat.getMainExecutor(context)
        var providerTerikat: ProcessCameraProvider? = null

        providerFuture.addListener(
            {
                runCatching {
                    val provider = providerFuture.get()
                    providerTerikat = provider

                    val preview = Preview.Builder().build().also {
                        it.surfaceProvider = previewView.surfaceProvider
                    }
                    val capture = ImageCapture.Builder()
                        .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                        .build()

                    val selector = when {
                        provider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA) -> CameraSelector.DEFAULT_BACK_CAMERA
                        provider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA) -> CameraSelector.DEFAULT_FRONT_CAMERA
                        else -> throw IllegalStateException("Tidak ada kamera tersedia di perangkat ini.")
                    }

                    provider.unbindAll()
                    val cam = provider.bindToLifecycle(lifecycleOwner, selector, preview, capture)
                    pengendali.imageCapture = capture
                    pengendali.camera = cam
                    punyaFlash = cam.cameraInfo.hasFlashUnit()
                    pesanError = null
                }.onFailure { err ->
                    pengendali.imageCapture = null
                    pengendali.camera = null
                    pesanError = err.message ?: "Kamera tidak dapat dibuka di perangkat ini."
                }
            },
            executor
        )

        onDispose {
            runCatching { pengendali.camera?.cameraControl?.enableTorch(false) }
            runCatching { providerTerikat?.unbindAll() }
            pengendali.imageCapture = null
            pengendali.camera = null
        }
    }

    Box(modifier = modifier.background(Color(0xFF07152E))) {
        AndroidView(
            factory = { previewView },
            modifier = Modifier.fillMaxSize()
        )

        // Bingkai pemandu posisi struk
        Canvas(Modifier.fillMaxSize()) {
            val padX = size.width * 0.13f
            val padY = size.height * 0.12f
            val left = padX
            val right = size.width - padX
            val top = padY
            val bottom = size.height - padY
            val len = 24.dp.toPx()
            val stroke = 3.dp.toPx()
            val color = Color(0xFF76B5F3)

            // Sudut kiri atas
            drawLine(color, Offset(left, top), Offset(left + len, top), stroke, StrokeCap.Round)
            drawLine(color, Offset(left, top), Offset(left, top + len), stroke, StrokeCap.Round)
            // Sudut kanan atas
            drawLine(color, Offset(right, top), Offset(right - len, top), stroke, StrokeCap.Round)
            drawLine(color, Offset(right, top), Offset(right, top + len), stroke, StrokeCap.Round)
            // Sudut kiri bawah
            drawLine(color, Offset(left, bottom), Offset(left + len, bottom), stroke, StrokeCap.Round)
            drawLine(color, Offset(left, bottom), Offset(left, bottom - len), stroke, StrokeCap.Round)
            // Sudut kanan bawah
            drawLine(color, Offset(right, bottom), Offset(right - len, bottom), stroke, StrokeCap.Round)
            drawLine(color, Offset(right, bottom), Offset(right, bottom - len), stroke, StrokeCap.Round)
        }

        if (punyaFlash) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xAA07152E))
                    .clickable {
                        val baru = !flashAktif
                        flashAktif = baru
                        runCatching { pengendali.camera?.cameraControl?.enableTorch(baru) }
                    }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    text = if (flashAktif) "Flash: Nyala" else "Flash: Mati",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 10.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xAA07152E))
                .padding(horizontal = 12.dp, vertical = 5.dp)
        ) {
            Text(
                text = pesanError ?: "Arahkan struk ke bingkai lalu tekan tombol pindai di bawah",
                color = Color.White,
                fontSize = 11.sp
            )
        }
    }
}
