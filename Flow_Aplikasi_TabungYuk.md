# Flow Aplikasi TabungYuk

## Ringkasan alur

Pengguna masuk atau mendaftar, membuat target tabungan, lalu mencatat setoran dan pengeluaran secara manual. Jika ingin, pengguna memilih aplikasi belanja/m-banking untuk dipantau dan memberikan izin Usage Access Android. Saat aplikasi terpilih dibuka, TabungYuk menampilkan pengingat ringan. Pengguna tetap bebas melanjutkan atau membatalkan transaksi.

## Diagram flow utama

```mermaid
flowchart TD
    A([Buka TabungYuk]) --> B{Sudah masuk?}
    B -- Belum --> C{Punya akun?}
    C -- Tidak --> D[Daftar dengan email dan kata sandi]
    D --> E{Pendaftaran berhasil?}
    E -- Tidak --> D1[Tampilkan pesan yang mudah dipahami\ndan opsi coba lagi]
    D1 --> D
    E -- Ya --> F{Email perlu dikonfirmasi?}
    F -- Ya --> G[Konfirmasi email, lalu kembali ke aplikasi]
    G --> H[Masuk]
    F -- Tidak --> H
    C -- Ya --> H
    H --> I{Login berhasil?}
    I -- Tidak --> I1[Tampilkan alasan umum dan opsi coba lagi\natau reset kata sandi]
    I1 --> H
    I -- Ya --> J[Beranda / Ringkasan]
    B -- Ya --> J

    J --> K{Sudah punya target?}
    K -- Tidak --> L[Buat target tabungan]
    L --> M[Isi nama, nominal target, dan tenggat]
    M --> N[Simpan target]
    K -- Ya --> O[Lihat progres target]
    N --> O

    O --> P{Pilih tindakan}
    P --> Q[Catat transaksi]
    Q --> Q1{Jenis transaksi?}
    Q1 -- Setoran --> Q2[Isi nominal, tanggal, dan catatan opsional]
    Q1 -- Pengeluaran --> Q2
    Q2 --> Q3{Pakai foto struk/bukti?}
    Q3 -- Ya --> Q4[Pilih gambar dari perangkat]
    Q4 --> Q5[ML Kit membaca teks sebagai bantuan]
    Q5 --> Q6[Pengguna periksa dan koreksi hasil]
    Q3 -- Tidak --> Q7[Isi data secara manual]
    Q6 --> Q8[Simpan transaksi setelah dikonfirmasi]
    Q7 --> Q8
    Q8 --> O

    P --> R[Atur pengingat aplikasi]
    R --> R1[Pilih aplikasi yang ingin dipantau]
    R1 --> R2{Usage Access sudah diizinkan?}
    R2 -- Belum --> R3[Jelaskan fungsi izin dan minta pengguna\nmembuka Pengaturan Android]
    R3 --> R4{Pengguna memberikan izin?}
    R4 -- Tidak --> R5[Pengingat aplikasi tetap nonaktif]
    R5 --> O
    R4 -- Ya --> R6[Aktifkan pemantauan sesuai pilihan]
    R2 -- Sudah --> R6
    R6 --> R7[Ketika aplikasi pilihan dibuka,\ntampilkan pengingat TabungYuk]
    R7 --> R8{Keputusan pengguna}
    R8 -- Lanjut membuka aplikasi --> R9[Pengguna tetap mengendalikan aplikasi/transaksi]
    R8 -- Kembali ke TabungYuk --> O
    R9 --> O

    P --> S[Pengaturan]
    S --> S1[Kelola izin dan daftar aplikasi]
    S --> S2[Kelola akun / sinkronisasi]
    S --> S3[Keluar atau minta penghapusan data]
    S1 --> O
    S2 --> O
    S3 --> T([Selesai])
```

## Alur data singkat

```mermaid
flowchart LR
    U[Pengguna] -->|membuat/mengubah| A[UI Android Kotlin]
    A -->|target, catatan manual, preferensi| R[Repository]
    R --> L[Database lokal / mode perangkat]
    R -->|jika Supabase dikonfigurasi dan jaringan tersedia| S[Supabase Auth + PostgreSQL]
    S --> P[RLS: pengguna hanya mengakses datanya]
    P --> R
    I[UsageStatsManager] -->|status aplikasi terpilih sedang digunakan| N[Pengingat lokal]
    N --> U
    G[Gambar struk yang dipilih pengguna] --> M[ML Kit Text Recognition]
    M -->|teks hasil OCR untuk ditinjau| U
    U -->|konfirmasi/koreksi| A
```

## Navigasi layar yang disarankan

- **Autentikasi:** Masuk, Daftar, Lupa kata sandi, konfirmasi email bila diperlukan.
- **Beranda:** ringkasan tabungan, progres target, transaksi terbaru, pintasan tambah transaksi.
- **Target:** daftar target, detail target, tambah/edit target.
- **Tambah transaksi:** pilih setoran/pengeluaran, isi nominal dan catatan; pilihan foto/OCR sebagai bantuan.
- **Pengingat:** pilih aplikasi, penjelasan izin Usage Access, status izin, aktif/nonaktif.
- **Aktivitas:** daftar dan riwayat transaksi manual.
- **Pengaturan:** akun, sinkronisasi, privasi/izin, keluar, dan penghapusan data.

## Batas perilaku yang harus terlihat pada flow

- Pengingat tidak memblokir, mengunci, atau menimpa aplikasi lain secara paksa.
- Transaksi tidak otomatis diambil dari bank atau e-wallet. Pengguna mencatatnya sendiri, kecuali kelak ada integrasi resmi yang dirancang dan disetujui secara terpisah.
- Usage Access harus dijelaskan dan diaktifkan secara sukarela oleh pengguna; pengguna dapat mematikannya kembali.
- ML Kit hanya membantu membaca teks dari gambar yang dipilih pengguna. Pengguna memeriksa hasil OCR sebelum menyimpan.
- Jika Supabase tidak dikonfigurasi/tersedia, aplikasi hanya boleh memakai mode lokal jika mode tersebut memang diimplementasikan; jelaskan status sinkronisasi kepada pengguna.
