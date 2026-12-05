# TabungYuk

Aplikasi Android untuk membantu mahasiswa membangun kebiasaan menabung dan lebih sadar
sebelum berbelanja. Dibuat dengan Kotlin + Jetpack Compose, Supabase sebagai backend,
dan ML Kit Text Recognition untuk membaca bukti transaksi.

## Fitur

1. **Beranda** — total tabungan, progres target aktif, ringkasan, dan transaksi terbaru.
2. **Aktivitas** — seluruh catatan menabung dan pengeluaran.
3. **Target** — daftar target tabungan beserta progres dan tenggatnya.
4. **Tambah transaksi** — jenis, nominal, kategori, tanggal, catatan, dan **pindai bukti
   transaksi** dengan ML Kit Text Recognition (nominal, tanggal, dan keterangan dibaca
   sebagai **draf** yang harus diperiksa pengguna).
5. **Pengingat** — pengguna memilih sendiri aplikasi e-commerce / m-banking yang dipantau.
   Saat aplikasi itu dibuka, TabungYuk mengirim **notifikasi biasa** yang bisa diketuk untuk
   membuka halaman pengingat dengan pilihan *Lanjut*, *Ingatkan nanti (30 menit)*, dan
   *Jangan ingatkan untuk aplikasi ini*.

## Batasan yang disengaja

TabungYuk **tidak** memblokir, menutup, atau mengendalikan aplikasi lain. Aplikasi ini juga
**tidak** memakai Accessibility Service maupun `SYSTEM_ALERT_WINDOW`, dan tidak membaca isi
layar, notifikasi, SMS, PIN, nomor rekening, ataupun data transaksi aplikasi lain.

`UsageStatsManager` hanya dipakai untuk mengetahui aplikasi mana yang sedang dibuka.
Deteksi dapat berbeda antarperangkat dan dipengaruhi pengaturan hemat baterai.

## Menjalankan aplikasi

1. Buka folder proyek di Android Studio, lalu tunggu Gradle selesai.
2. Jalankan `app` pada emulator/perangkat (minSdk 24).
3. Tanpa konfigurasi Supabase, aplikasi tetap bisa dipakai: data disimpan di perangkat dan
   Beranda menampilkan keterangan "Supabase belum dikonfigurasi".
4. Untuk mencoba pengingat: buka tab **Pengingat** → *Aktifkan Akses Penggunaan* (halaman
   Pengaturan Android) → nyalakan **Pantau aplikasi pilihan** → izinkan notifikasi →
   pilih aplikasi. Notifikasi akan muncul saat aplikasi itu dibuka.

## Menyiapkan Supabase

1. Buat proyek baru di <https://supabase.com>.
2. Buka **SQL Editor**, tempel isi `supabase/schema.sql`, lalu jalankan. Skrip ini membuat
   tabel `savings_goals`, `transactions`, `tracked_apps`, mengaktifkan Row Level Security,
   dan menambahkan policy agar setiap pengguna hanya mengakses datanya sendiri.
3. Buka **Authentication → Providers → Email** dan pastikan provider Email aktif.
   Kalau ingin langsung bisa masuk setelah daftar, matikan *Confirm email*.
4. Buka **Project Settings → API**, salin **Project URL** dan **anon/publishable key**.
5. Isi `local.properties` (berkas ini tidak ikut ter-commit):

   ```properties
   sdk.dir=C\:\\Users\\<nama>\\AppData\\Local\\Android\\Sdk
   supabase.url=https://xxxxxxxxxxxxxxxx.supabase.co
   supabase.anonKey=eyJhbGciOiJIUzI1NiIsInR5cCI6...
   ```

   Nilai ini dibaca saat build dan dimasukkan ke `BuildConfig.SUPABASE_URL` /
   `BuildConfig.SUPABASE_ANON_KEY`. Jangan pernah menaruh **service role key** di aplikasi
   Android.
6. Build ulang. Aplikasi akan menampilkan layar Masuk/Daftar. Setelah masuk, data
   disinkronkan dengan tabel milik pengguna tersebut.

## Struktur singkat

```
app/src/main/java/com/tabungyuk/app/
├── MainActivity.kt            # navigasi bawah + gerbang login
├── TabungYukApp.kt            # Application: init Supabase & repository
├── data/                      # Supabase, penyimpanan lokal, repository
├── model/                     # model data (juga bentuk baris tabel)
├── ocr/                       # ML Kit Text Recognition + parsing draf
├── pengingat/                 # UsageStats, service pemantauan, notifikasi
└── ui/                        # screens, components, theme, util
supabase/schema.sql            # tabel + Row Level Security
```

## Catatan penyimpanan data

Setiap perubahan disimpan lebih dulu di perangkat (SharedPreferences + JSON), lalu dikirim ke
Supabase. Kalau jaringan gagal, data lokal tetap utuh dan aplikasi menampilkan pesan yang
jelas. Gambar bukti transaksi **tidak** diunggah; OCR berjalan sepenuhnya di perangkat.
