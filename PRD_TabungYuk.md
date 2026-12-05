# Product Requirements Document (PRD) — TabungYuk

| Item | Detail |
|---|---|
| Versi dokumen | 1.0 |
| Status | PRD untuk MVP proyek akademik dan arah produk lanjutan |
| Platform MVP | Android |
| Teknologi MVP | Kotlin, Jetpack Compose, penyimpanan lokal perangkat, Google ML Kit untuk OCR struk |
| Backend | Belum dipakai pada MVP; Supabase direncanakan untuk fase rilis/online |
| Pengguna utama | Mahasiswa dan dewasa muda yang ingin memahami arus uangnya |

## 1. Ringkasan Produk

TabungYuk adalah aplikasi **Personal Financial Management (PFM)** yang membantu pengguna mencatat dan memahami uang dari berbagai sumber. Aplikasi menampilkan pemasukan, pengeluaran, target tabungan, anggaran, pola belanja, serta pengingat ketika pengguna membuka aplikasi e-commerce atau m-banking yang dipilih.

TabungYuk bukan bank, dompet digital, atau tempat penyimpanan uang. MVP berjalan lokal di perangkat. Pengguna memasukkan transaksi dan saldo rekening sendiri; aplikasi tidak mengirim atau melakukan pembayaran.

## 2. Masalah Pengguna

- Catatan uang tersebar di beberapa rekening, dompet digital, dan aplikasi.
- Pengguna sulit melihat sisa uang setelah pemasukan dan pengeluaran.
- Target tabungan sering tidak terhubung dengan kebiasaan belanja sehari-hari.
- Pengguna bisa membeli secara impulsif tanpa mempertimbangkan anggaran atau target.
- Mencatat struk satu per satu memerlukan waktu.

## 3. Visi, Posisi, dan Nilai Produk

**Visi:** membantu pengguna membuat keputusan uang sehari-hari dengan lebih sadar.

**Positioning:** satu dashboard untuk memantau dan merencanakan uang dari berbagai rekening, bukan menggantikan aplikasi bank.

**Nilai utama:**

1. **Financial overview:** ringkasan saldo tercatat, pemasukan, pengeluaran, dan anggaran.
2. **Multi-bank manual:** menggabungkan saldo dan catatan dari beberapa rekening dalam satu tampilan.
3. **Smart saving:** menghubungkan target dengan progres dan setoran.
4. **Mindful spending:** jeda dan pengingat saat pengguna membuka aplikasi belanja atau m-banking.
5. **Insight yang mudah dipahami:** membantu pengguna mengenali pola, bukan mengambil keputusan atas nama pengguna.

## 4. Sasaran dan Bukan Sasaran

### Sasaran MVP

- Data transaksi dan target tetap tersedia setelah aplikasi ditutup dan dibuka kembali pada perangkat yang sama.
- Ringkasan Home dan grafik berubah otomatis ketika transaksi baru dicatat.
- Pengguna dapat mencatat pemasukan/pengeluaran, target, setoran, serta anggaran tanpa akun online.
- Pengguna dapat memindai struk dan memeriksa hasil OCR sebelum menyimpan transaksi.
- Pengguna dapat memilih aplikasi tertentu untuk menerima pengingat penggunaan.
- Tampilan memakai desain Figma yang sudah disediakan.

### Bukan sasaran MVP

- Menghubungkan rekening atau mengambil transaksi bank secara otomatis.
- Melakukan transfer, pembayaran, atau memindahkan uang pengguna.
- Memblokir aplikasi, mencegah transaksi, atau mengendalikan aplikasi bank/e-commerce.
- Menyediakan saran investasi atau nasihat keuangan profesional.
- Menyinkronkan data lintas perangkat atau menyediakan akun cloud.
- Menyediakan langganan, iklan, atau integrasi mitra pada build akademik.

## 5. Pengguna dan Skenario Utama

### Persona utama: mahasiswa

Mahasiswa menerima uang saku atau pemasukan tambahan, memakai beberapa rekening/e-wallet, dan ingin mengatur pengeluaran harian sambil menabung untuk tujuan tertentu. Ia lebih nyaman memasukkan data sendiri daripada memberikan kredensial bank.

### Skenario

1. Pengguna membuka aplikasi dalam mode lokal tanpa login.
2. Pengguna mencatat pemasukan atau pengeluaran; data tersimpan di perangkat.
3. Home memperbarui saldo tercatat, ringkasan bulan ini, transaksi terbaru, dan grafik mingguan.
4. Pengguna membuat target, seperti laptop atau biaya kuliah, lalu mencatat setoran.
5. Pengguna membuat anggaran kategori dan melihat peringatan ketika pengeluaran melewati batas.
6. Pengguna memilih aplikasi belanja untuk dipantau dan memberi izin Usage Access Android.
7. Saat aplikasi terpilih dibuka, TabungYuk menampilkan pengingat yang mendorong pengguna mempertimbangkan anggaran dan targetnya.
8. Pengguna memindai struk, meninjau nilai yang terbaca, memperbaiki bila perlu, lalu menyimpan transaksi.

## 6. Ruang Lingkup dan Prioritas Fitur

| Fitur | Prioritas | Perilaku yang diharapkan |
|---|---:|---|
| Mode lokal tanpa akun | P0 | Aplikasi langsung dapat dipakai; tidak meminta login/register. |
| Pencatatan pemasukan/pengeluaran | P0 | Nominal, jenis, kategori, tanggal, dan catatan tersimpan lokal. |
| Dashboard dinamis | P0 | Semua angka dan grafik berasal dari transaksi yang tersimpan. |
| Target dan setoran tabungan | P0 | Target, nominal terkumpul, sisa, dan progres dapat dipantau. |
| Anggaran kategori | P0 | Pengguna dapat menyimpan batas dan melihat pemakaian/pengingat. |
| Notifikasi transaksi | P1 | Membaca notifikasi yang diizinkan pengguna untuk membantu mencatat transaksi; konten sensitif tidak disimpan mentah. |
| Scan struk ML Kit | P1 | OCR membaca teks pada struk; pengguna meninjau hasil sebelum penyimpanan. |
| Pengingat aplikasi dengan UsageStatsManager | P1 | Mengamati aplikasi yang dipilih dan menampilkan peringatan; tidak memblokir atau mengakses isi transaksi. |
| Insight dan rekomendasi tabungan | P1 | Berdasarkan catatan yang ada, menyertakan alasan sederhana, dan dapat diabaikan. |
| Multi-rekening manual | P1 | Menambah nama bank/rekening dan saldo manual untuk ringkasan gabungan. |
| Sinkronisasi cloud Supabase | P2 | Ditambahkan setelah MVP lokal stabil, dengan autentikasi dan kebijakan akses. |
| Integrasi bank otomatis | P3 | Hanya bila akses resmi, persetujuan, keamanan, dan kerja sama memungkinkan. |

## 7. Kebutuhan Fungsional

### FR-01 — Penyimpanan lokal

- Aplikasi harus dapat dipakai tanpa jaringan dan tanpa akun.
- Transaksi, target, anggaran, daftar aplikasi yang dipantau, dan preferensi disimpan lokal.
- Data yang disimpan harus dapat dibaca kembali setelah aplikasi dimulai ulang.
- MVP tidak boleh mengirim data ke Supabase atau Firebase.

### FR-02 — Transaksi manual

- Pengguna dapat membuat transaksi pemasukan atau pengeluaran.
- Nominal wajib angka positif; nilai kosong, nol, atau negatif ditolak.
- Pengeluaran dapat memiliki kategori; pengguna dapat mengisi catatan dan tanggal.
- Setelah disimpan, daftar transaksi dan ringkasan terkait harus diperbarui tanpa memulai ulang aplikasi.
- Format uang menggunakan Rupiah dengan pemisah ribuan yang mudah dibaca.

### FR-03 — Perhitungan Home

- **Saldo tercatat** dihitung dari total pemasukan dikurangi total pengeluaran pada seluruh catatan lokal.
- **Pemasukan bulan ini** dan **pengeluaran bulan ini** hanya menghitung transaksi pada bulan dan tahun berjalan menurut tanggal perangkat.
- **Pengeluaran mingguan** dihitung per hari dari Senin sampai Minggu pada minggu berjalan.
- Grafik Home harus menggambar ulang ketika transaksi berubah.
- Jika belum ada catatan, nilai ditampilkan sebagai Rp0 dan grafik menampilkan keadaan kosong/netral; angka contoh desain tidak boleh tampil sebagai data pengguna.
- Target aktif menampilkan nama, progres, jumlah terkumpul, dan nominal target dari data lokal.
- Daftar transaksi terbaru menampilkan catatan tersimpan, bukan contoh statis.

### FR-04 — Target dan setoran

- Pengguna dapat membuat target dengan nama, nominal, dan tenggat opsional.
- Progres dihitung dari jumlah setoran dibagi nominal target dan dibatasi pada 0–100%.
- Setoran menambah jumlah terkumpul dan membuat catatan transaksi terkait agar riwayat tetap konsisten.
- Target yang selesai tidak boleh terus dipilih sebagai target aktif jika masih ada target yang belum selesai.

### FR-05 — Anggaran dan insight

- Pengguna dapat menentukan batas per kategori dan periode bulanan.
- Pemakaian kategori dihitung dari transaksi pengeluaran pada periode tersebut.
- Aplikasi memberi peringatan ketika batas terlampaui, serta dapat memberi peringatan awal sesuai ambang yang ditetapkan produk.
- Insight harus menjelaskan rentang tanggal dan data yang menjadi dasar kesimpulan.
- Insight bukan saran finansial profesional dan tidak boleh mengubah catatan tanpa persetujuan pengguna.

### FR-06 — Scan struk

- Pengguna memilih gambar atau mengambil foto struk.
- ML Kit Text Recognition berjalan di perangkat Android.
- OCR boleh memberi usulan nominal, tanggal, toko, dan kategori; hasilnya tidak disimpan sebagai transaksi sebelum pengguna meninjau dan mengonfirmasi.
- Jika OCR gagal atau hasil tidak yakin, pengguna tetap dapat mengisi data secara manual.
- Gambar dan teks OCR mentah tidak dikirim ke server pada MVP.

### FR-07 — Pengingat aplikasi (Android)

- Pengguna memilih sendiri aplikasi yang ingin dipantau.
- Fitur hanya aktif setelah pengguna membuka pengaturan Android dan memberikan Usage Access.
- Saat aplikasi terpilih berada di depan, TabungYuk boleh menampilkan pengingat berdasarkan aturan yang jelas.
- Fitur tidak membaca isi layar, transaksi, PIN, rekening, atau kata sandi aplikasi lain.
- Fitur tidak menutup, mengunci, atau mencegah pengguna memakai aplikasi tersebut.
- Pengguna dapat mematikan pemantauan dan menghapus pilihan kapan saja.

### FR-08 — Notifikasi transaksi (opsional)

- Hanya berjalan setelah pengguna memberi izin Notification Access secara sadar.
- Pemrosesan dibatasi pada aplikasi dan pola pesan yang dipilih.
- Jangan menyimpan notifikasi lengkap atau data autentikasi; simpan hanya atribut transaksi minimum setelah pengguna mengonfirmasi.
- Sediakan pengaturan sumber notifikasi dan tombol untuk mematikan fitur.

## 8. Aturan Bisnis dan Definisi Angka

- Pengguna bertanggung jawab atas ketepatan data manual.
- Saldo pada MVP adalah **saldo tercatat di TabungYuk**, bukan saldo resmi bank.
- Saldo rekening manual dan saldo transaksi harus dibedakan agar tidak dijumlahkan dua kali.
- Jika transaksi dari rekening dicatat sebagai transaksi, jangan otomatis menganggap saldo manual rekening telah diperbarui kecuali pengguna mengonfirmasinya.
- Pemasukan/pengeluaran menggunakan tanggal transaksi lokal, bukan waktu sinkronisasi.
- Setoran ke target adalah alokasi uang pengguna; jangan dihitung sebagai pemasukan baru jika uang tersebut sudah pernah dicatat sebagai pemasukan. Aturan pembukuan final perlu diputuskan sebelum rilis.
- Setiap angka insight harus dapat ditelusuri ke transaksi/anggaran yang menjadi sumbernya.

## 9. Kebutuhan Nonfungsional

### Privasi dan keamanan

- Jangan meminta PIN, kata sandi bank, OTP, atau service-role key.
- Data finansial lokal disimpan hanya di perangkat untuk MVP; jelaskan bahwa uninstall atau pembersihan data aplikasi dapat menghapusnya.
- Izin Android harus dijelaskan sebelum diarahkan ke Settings.
- Persetujuan Usage Access/Notification Access tidak boleh dipaksa.
- Fitur cloud di masa depan wajib memakai autentikasi dan aturan akses per pengguna; kunci service role tidak boleh berada di aplikasi Android.

### Kinerja dan reliabilitas

- Dashboard harus diperbarui segera setelah perubahan transaksi.
- Perhitungan grafik dan ringkasan tidak boleh menahan UI thread.
- Kegagalan OCR, izin, atau penyimpanan harus menghasilkan pesan yang dapat dipahami tanpa menghapus catatan yang sudah ada.
- Aplikasi harus tetap berguna tanpa koneksi internet.

### UI dan aksesibilitas

- Pertahankan desain Figma yang telah disepakati.
- Nilai dinamis harus menutup nilai contoh di desain tanpa mengubah struktur visual.
- Dialog dan pemilih tanggal mengikuti palet warna TabungYuk.
- Ukuran teks panjang dan nominal besar tidak boleh menimpa kontrol lain.
- Tombol memiliki area sentuh yang cukup dan label aksesibilitas.

## 10. Data MVP

| Entitas | Atribut inti |
|---|---|
| Transaksi | ID, jenis, nominal, kategori opsional, catatan, tanggal/waktu |
| Target tabungan | ID, nama, nominal target, jumlah terkumpul, tenggat opsional |
| Anggaran | Kategori, periode, batas nominal |
| Rekening manual | ID, nama bank, label rekening, saldo yang dimasukkan pengguna |
| Aplikasi dipantau | Package name, label, status aktif |
| Preferensi | Pengaturan izin/pengingat dan pilihan aplikasi |

Penyimpanan lokal menjadi sumber data tunggal pada MVP. Skema Supabase disiapkan kemudian, setelah struktur lokal dan kebijakan privasi stabil.

## 11. Model Bisnis

### Freemium yang diusulkan

**Free:** pencatatan dasar, satu rekening atau input sederhana, dashboard dasar, target terbatas, anggaran dasar, dan pengingat penggunaan aplikasi.

**Premium:** beberapa rekening dengan pengelolaan lebih lengkap, insight lebih mendalam, rekomendasi tabungan, lebih banyak target, laporan/ekspor, dan sinkronisasi lintas perangkat jika backend sudah tersedia.

Fitur dasar untuk memahami pemasukan/pengeluaran harus tetap bermanfaat secara gratis. Premium menawarkan kenyamanan dan analisis tambahan, bukan mengunci akses terhadap catatan dasar.

### Sumber pendapatan

1. **Premium** sebagai prioritas utama.
2. **Iklan relevan** sebagai pendapatan tambahan, ditempatkan tanpa mengganggu tugas pencatatan.
3. **Partnership** dengan bank/fintech sebagai peluang lanjutan, bukan sumber pendapatan yang diasumsikan pasti.
4. **Sponsorship** untuk program literasi finansial sebagai peluang jangka panjang.

Data transaksi pribadi tidak diperjualbelikan sebagai model pendapatan.

## 12. Metrik Keberhasilan

### MVP akademik

- Pengguna dapat membuat transaksi dan melihatnya tetap ada setelah aplikasi dimulai ulang.
- Saldo, ringkasan bulanan, target, transaksi terbaru, dan grafik berubah sesuai transaksi yang dicatat.
- Setoran memperbarui progres target secara benar.
- Aplikasi dapat digunakan tanpa koneksi dan tanpa membuat akun.
- Pemindaian struk selalu meminta konfirmasi sebelum menyimpan.
- Pengingat aplikasi hanya berjalan setelah izin dan tidak memblokir aplikasi lain.

### Produk setelah diluncurkan

- Persentase pengguna baru yang mencatat transaksi pertama.
- Pengguna aktif mingguan yang kembali melihat dashboard atau anggaran.
- Rasio target yang dibuat terhadap target yang menerima setoran.
- Tingkat keberhasilan pencatatan dari OCR setelah koreksi pengguna.
- Penggunaan fitur premium dan retensi pelanggan berbayar.
- Rasio izin Usage Access yang diberikan, dinonaktifkan, dan tingkat gangguan/keluhan.

## 13. Kriteria Penerimaan MVP

1. Setelah transaksi pemasukan RpX dan pengeluaran RpY dicatat, saldo tercatat sama dengan X − Y.
2. Transaksi di luar bulan berjalan tidak mengubah ringkasan bulan ini, tetapi tetap memengaruhi saldo tercatat sepanjang riwayat.
3. Pengeluaran bertanggal Senin–Minggu muncul pada hari yang tepat di grafik mingguan.
4. Mengubah data lewat transaksi baru memperbarui Home tanpa restart.
5. Menutup dan membuka aplikasi tidak menghilangkan transaksi maupun target lokal.
6. Belum ada data menghasilkan nilai nol dan keadaan kosong; tidak ada nominal contoh yang disajikan sebagai saldo pengguna.
7. Target, setoran, dan persentase progres berasal dari data target lokal.
8. Pemindaian struk menampilkan layar review sebelum membuat transaksi.
9. Menolak izin Usage Access membuat pemantauan tetap nonaktif dan tidak menghalangi fitur keuangan lain.
10. Aplikasi tidak melakukan request Supabase/Firebase selama mode lokal MVP.

## 14. Risiko dan Mitigasi

| Risiko | Mitigasi |
|---|---|
| Pengguna mengira saldo lokal adalah saldo bank | Beri label “saldo tercatat/manual” dan jelaskan bahwa belum tersambung ke bank. |
| Data hilang saat aplikasi dihapus | Jelaskan keterbatasan lokal; tambahkan ekspor/cadangan sebelum rilis publik. |
| OCR salah membaca nominal | Wajibkan review/edit sebelum simpan. |
| Izin Usage Access menimbulkan kekhawatiran privasi | Jelaskan tujuan, batasi package terpilih, sediakan kontrol matikan/hapus. |
| Integrasi bank tidak tersedia untuk seluruh bank | Jadikan input multi-bank manual sebagai MVP; API resmi sebagai roadmap. |
| Perhitungan saldo ganda pada setoran/rekening | Tetapkan aturan pembukuan dan tampilkan sumber angka dengan jelas. |
| Insight keliru karena data belum lengkap | Tampilkan rentang data dan minta pengguna melengkapi catatan; hindari klaim berlebihan. |

## 15. Roadmap

1. **MVP lokal:** transaksi, target, anggaran, ringkasan/grafik dinamis, OCR, dan pengingat aplikasi.
2. **Validasi:** uji alur dengan mahasiswa, perbaiki istilah, akurasi angka, dan kualitas pengingat.
3. **Multi-bank manual lebih lengkap:** rekening, saldo, serta transaksi per rekening tanpa integrasi otomatis.
4. **Cloud:** autentikasi, skema Supabase, kebijakan RLS, sinkronisasi, ekspor dan pemulihan.
5. **Premium dan insight lanjutan:** personalisasi, proyeksi, rekomendasi, laporan, dan eksperimen monetisasi.
6. **Integrasi mitra:** pertimbangkan hanya setelah akses resmi, keamanan, kepatuhan, dan perjanjian tersedia.

## 16. Keputusan yang Masih Perlu Dikunci

- Apakah pemasukan dicatat sebagai pemasukan biasa dan setoran tabungan sebagai alokasi, agar saldo tersedia tidak membingungkan.
- Apakah saldo multi-rekening menjadi sumber saldo utama atau ringkasan terpisah dari saldo berbasis transaksi.
- Ambang notifikasi anggaran dan aturan kapan pengingat aplikasi ditampilkan.
- Paket batas Free/Premium, harga, serta kebijakan iklan setelah validasi calon pengguna.
- Kebijakan cadangan lokal dan masa retensi data sebelum rilis publik.

---

**Status implementasi saat dokumen dibuat:** aplikasi sedang berjalan dalam mode lokal; Supabase belum dipakai untuk sinkronisasi. Ringkasan Home, target, transaksi terbaru, dan grafik mingguan dibaca dari aliran data transaksi/target lokal. Nilai ini menggambarkan catatan yang dimasukkan ke TabungYuk dan bukan saldo real-time dari bank.
