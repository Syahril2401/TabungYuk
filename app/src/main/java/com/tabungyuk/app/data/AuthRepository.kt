package com.tabungyuk.app.data

import android.util.Log
import com.tabungyuk.app.BuildConfig
import io.github.jan.supabase.auth.OtpType
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.exception.AuthErrorCode
import io.github.jan.supabase.auth.exception.AuthRestException
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.status.SessionStatus
import io.ktor.http.HttpHeaders
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.StateFlow
import java.io.IOException

/** Jenis pesan supaya UI bisa membedakan sukses, informasi, dan kesalahan. */
enum class JenisPesan { SUKSES, INFO, ERROR }

/** Satu pesan siap tampil beserta jenisnya. */
data class PesanAuth(val teks: String, val jenis: JenisPesan)

/**
 * Hasil operasi autentikasi yang sudah aman ditampilkan ke pengguna.
 *
 * Exception mentah dari SDK (yang bisa memuat URL request, header, atau kunci
 * API) tidak pernah diteruskan ke UI — hanya pesan dari kelas ini.
 */
sealed interface HasilAuth {

    /** Berhasil dan sesi langsung aktif; UI berpindah ke halaman utama sendiri. */
    data object Sukses : HasilAuth

    /** Pendaftaran berhasil, tetapi email masih harus dikonfirmasi sebelum bisa masuk. */
    data object PerluKonfirmasiEmail : HasilAuth

    /**
     * Operasi gagal. [pesan] selalu berupa kalimat ramah dan sudah membawa
     * jenisnya sendiri.
     *
     * @param tawarkanKirimUlang true bila pengguna layak diberi tombol
     *   "Kirim ulang email konfirmasi".
     * @param tungguDetik sisa waktu tunggu (detik) dari server, bila Supabase
     *   memberitahukannya lewat header `Retry-After`.
     */
    data class Gagal(
        val pesan: PesanAuth,
        val tawarkanKirimUlang: Boolean = false,
        val tungguDetik: Int? = null
    ) : HasilAuth
}

/** Operasi yang sedang dijalankan; dipakai agar teks pesan sesuai konteks. */
private enum class OperasiAuth { MASUK, DAFTAR, KIRIM_ULANG }

/**
 * Pembungkus tipis Supabase Auth (email + kata sandi).
 * Hanya dipakai bila Supabase sudah dikonfigurasi.
 */
object AuthRepository {

    private const val TAG = "TabungYukAuth"

    private const val PESAN_UMUM =
        "Tidak bisa memproses permintaan saat ini. Coba lagi sebentar lagi."
    private const val PESAN_JARINGAN =
        "Tidak bisa terhubung ke internet. Periksa koneksimu lalu coba lagi."
    private const val PESAN_BELUM_DIKONFIGURASI =
        "Fitur masuk belum tersedia karena Supabase belum dikonfigurasi."

    private val auth get() = SupabaseKlien.klien?.auth

    val statusSesi: StateFlow<SessionStatus>?
        get() = auth?.sessionStatus

    val emailPengguna: String?
        get() = auth?.currentUserOrNull()?.email

    suspend fun masuk(email: String, sandi: String): HasilAuth {
        val authKlien = auth ?: return gagalBelumDikonfigurasi()
        return proses(OperasiAuth.MASUK) {
            authKlien.signInWith(Email) {
                this.email = email.trim()
                password = sandi
            }
            HasilAuth.Sukses
        }
    }

    /**
     * Mendaftar akun baru.
     *
     * Bila konfirmasi email aktif di Supabase, pendaftaran TIDAK membuat sesi
     * login: pengguna harus mengonfirmasi lewat email lalu masuk sendiri.
     */
    suspend fun daftar(email: String, sandi: String): HasilAuth {
        val authKlien = auth ?: return gagalBelumDikonfigurasi()
        return proses(OperasiAuth.DAFTAR) {
            authKlien.signUpWith(Email) {
                this.email = email.trim()
                password = sandi
            }
            if (authKlien.currentSessionOrNull() == null) {
                HasilAuth.PerluKonfirmasiEmail
            } else {
                HasilAuth.Sukses
            }
        }
    }

    /**
     * Mengirim ulang email konfirmasi pendaftaran.
     *
     * Sukses hanya bila Supabase benar-benar menerima permintaannya; kalau
     * gagal, pemanggil tidak boleh mengaku email sudah terkirim.
     */
    suspend fun kirimUlangKonfirmasi(email: String): HasilAuth {
        val authKlien = auth ?: return gagalBelumDikonfigurasi()
        return proses(OperasiAuth.KIRIM_ULANG) {
            authKlien.resendEmail(OtpType.Email.SIGNUP, email.trim())
            HasilAuth.Sukses
        }
    }

    suspend fun keluar() {
        auth?.signOut()
    }

    /** Menjalankan [aksi] dan mengubah semua kegagalan menjadi pesan yang aman. */
    private suspend fun proses(operasi: OperasiAuth, aksi: suspend () -> HasilAuth): HasilAuth =
        try {
            aksi()
        } catch (galat: CancellationException) {
            throw galat
        } catch (galat: Throwable) {
            terjemahkan(galat, operasi)
        }

    private fun gagalBelumDikonfigurasi() =
        HasilAuth.Gagal(PesanAuth(PESAN_BELUM_DIKONFIGURASI, JenisPesan.ERROR))

    private fun gagalBiasa(teks: String) = HasilAuth.Gagal(PesanAuth(teks, JenisPesan.ERROR))

    /**
     * Menerjemahkan exception SDK menjadi pesan ramah.
     *
     * Isi exception asli (URL, header, kunci API) tidak pernah dipakai sebagai
     * pesan. Saat mode debug hanya nama jenis error dan kodenya yang dicatat ke
     * Logcat — tanpa kata sandi, token, atau kunci.
     */
    private fun terjemahkan(galat: Throwable, operasi: OperasiAuth): HasilAuth.Gagal {
        if (BuildConfig.DEBUG) {
            val kode = (galat as? AuthRestException)?.errorCode?.name
            Log.d(
                TAG,
                "Autentikasi gagal: ${galat::class.java.simpleName}" + if (kode != null) " ($kode)" else ""
            )
        }
        return when (galat) {
            is AuthRestException -> dariKode(galat, operasi)
            is IOException -> gagalBiasa(PESAN_JARINGAN)
            else -> gagalBiasa(PESAN_UMUM)
        }
    }

    private fun dariKode(galat: AuthRestException, operasi: OperasiAuth): HasilAuth.Gagal =
        when (galat.errorCode) {
            AuthErrorCode.EmailNotConfirmed -> HasilAuth.Gagal(
                pesan = PesanAuth(
                    "Emailmu belum dikonfirmasi. Buka tautan di email konfirmasi, atau minta " +
                        "email konfirmasi baru.",
                    JenisPesan.ERROR
                ),
                tawarkanKirimUlang = true
            )
            AuthErrorCode.InvalidCredentials,
            AuthErrorCode.UserNotFound -> gagalBiasa("Email atau kata sandi salah.")
            AuthErrorCode.EmailExists,
            AuthErrorCode.UserAlreadyExists -> HasilAuth.Gagal(
                pesan = PesanAuth(
                    "Email ini sudah terdaftar. Coba masuk, atau minta email konfirmasi baru " +
                        "kalau belum sempat mengonfirmasi.",
                    JenisPesan.ERROR
                ),
                tawarkanKirimUlang = true
            )
            AuthErrorCode.WeakPassword -> gagalBiasa(
                "Kata sandi terlalu lemah. Gunakan minimal 6 karakter."
            )
            AuthErrorCode.EmailAddressInvalid -> gagalBiasa(
                "Format email tidak dikenali. Periksa penulisannya."
            )
            AuthErrorCode.EmailAddressNotAuthorized -> gagalBiasa(
                "Email ini tidak diizinkan mendaftar."
            )
            AuthErrorCode.OverEmailSendRateLimit -> batasKirimEmail(galat, operasi)
            AuthErrorCode.OverRequestRateLimit -> batasPermintaan(galat)
            AuthErrorCode.SignupDisabled -> gagalBiasa(
                "Pendaftaran akun baru sedang dinonaktifkan."
            )
            AuthErrorCode.UserBanned -> gagalBiasa("Akun ini sedang diblokir.")
            AuthErrorCode.EmailProviderDisabled -> gagalBiasa(
                "Masuk dengan email sedang dinonaktifkan."
            )
            AuthErrorCode.SessionExpired,
            AuthErrorCode.SessionNotFound -> gagalBiasa("Sesi sudah berakhir. Silakan masuk lagi.")
            else -> when {
                galat.statusCode == 429 -> batasPermintaan(galat)
                galat.statusCode >= 500 ->
                    gagalBiasa("Server sedang bermasalah. Coba lagi beberapa saat lagi.")
                else -> gagalBiasa(PESAN_UMUM)
            }
        }

    /**
     * Batas pengiriman email dari Supabase. Bukan kesalahan pengguna, jadi
     * ditandai sebagai informasi dan tidak pernah memicu kirim ulang otomatis.
     *
     * Penting: pesan dibedakan per operasi, sebab saat pendaftaran email
     * konfirmasi belum ada yang terkirim — tidak boleh dikatakan "sudah dikirim".
     */
    private fun batasKirimEmail(galat: AuthRestException, operasi: OperasiAuth): HasilAuth.Gagal {
        val detik = retryAfterDetik(galat)
        val tunggu = if (detik != null) "sekitar ${durasiTeks(detik)}" else "beberapa menit"
        val teks = when (operasi) {
            OperasiAuth.DAFTAR ->
                "Akun belum dibuat karena Supabase sedang membatasi pengiriman email " +
                    "konfirmasi. Tunggu $tunggu, lalu tekan Daftar akun lagi."
            OperasiAuth.KIRIM_ULANG ->
                "Email konfirmasi belum bisa dikirim ulang karena Supabase sedang membatasi " +
                    "pengiriman email. Tunggu $tunggu, lalu coba lagi."
            OperasiAuth.MASUK ->
                "Supabase sedang membatasi pengiriman email. Tunggu $tunggu, lalu coba lagi."
        }
        return HasilAuth.Gagal(
            pesan = PesanAuth(teks, JenisPesan.INFO),
            tungguDetik = detik
        )
    }

    private fun batasPermintaan(galat: AuthRestException): HasilAuth.Gagal {
        val detik = retryAfterDetik(galat)
        val tunggu = if (detik != null) "sekitar ${durasiTeks(detik)}" else "sebentar"
        return HasilAuth.Gagal(
            pesan = PesanAuth("Terlalu banyak percobaan. Tunggu $tunggu, lalu coba lagi.", JenisPesan.INFO),
            tungguDetik = detik
        )
    }

    /**
     * Membaca header `Retry-After` (detik) bila Supabase mengirimkannya.
     * Hanya dipakai untuk memberi tahu lama menunggu; kalau tidak ada atau
     * nilainya tidak wajar, hasilnya null.
     */
    private fun retryAfterDetik(galat: AuthRestException): Int? =
        galat.response.headers[HttpHeaders.RetryAfter]
            ?.trim()
            ?.toIntOrNull()
            ?.takeIf { it in 1..3600 }

    /** "45 detik" atau "3 menit". */
    private fun durasiTeks(detik: Int): String =
        if (detik < 90) "$detik detik" else "${(detik + 59) / 60} menit"
}
