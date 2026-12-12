# audit-fungsi-ui-ux-backend.md — Audit seluruh fungsi PAKAR

Audit 2026-12-12 atas branch `plan/pembangunan-ulang`: 33 file Kotlin
8.489 baris, 16 file tes, 2 migration Supabase, 35 golden layar.
Sudut pandang: fungsi kode, fitur, UI/UX, animasi, backend, lalu what-if
dari perspektif dosen/pemilik penelitian dan pasien/pengguna.

## 1. Inventaris fungsi dan status

### Gerbang dan auth (MainActivity, AuthScreens, AuthRepository)
- Splash dengan tombol Mulai, cek sesi, login, daftar dengan consent,
  lupa password, cek email, panduan 4 langkah sekali tampil, error sesi.
- Validasi nama, email, password, konfirmasi, indikator kekuatan password.
- Sesi dipulihkan dari refresh token, refresh otomatis saat token akses
  kedaluwarsa, logout lokal tetap jalan walau server tidak terjangkau.
- Error server diterjemahkan ramah, pesan mentah tidak diteruskan.

### Beranda dan navigasi (MainShell, HomeScreen, PakarBottomBar)
- 4 tab: Beranda, Materi, Progress, Profil. Pill meluncur, rail layar lebar.
- Sapaan, hero, mulai belajar ke bagian belum selesai berikutnya,
  kemajuan jujur dari server, kartu modul dan kuis, tata cara, sumber.
- Back handler per rute, konfirmasi keluar, penanganan sesi berakhir.

### Materi (MaterialsScreens, ProgressRepository)
- Hub 4 modul, overview, detail 17 bagian, akordeon gejala, lembar gen,
  tandai selesai idempoten, dialog modul selesai, lanjut bagian berikutnya.
- Waktu selesai diisi trigger server, bukan jam HP.

### Kuis (QuizScreens, QuizRepository, QuizPdf)
- 14 pernyataan, indikator nomor, Benar/Salah, peringatan belum dijawab,
  konfirmasi kirim dan keluar, hasil, lembar jawaban, riwayat, ulangi.
- Skor dihitung ulang trigger server dari jawaban; kiriman klien diabaikan.
- Pengerjaan pertama adalah skor analisis; ulangan tercatat terpisah.
- PDF A4 dua halaman, unduh ke Downloads, bagikan, unduh ulang menimpa.

### Progress dan profil (ProgressScreens, ProfileScreens)
- Persen keseluruhan dan per modul, cincin dan batang spring, waktu
  selesai modul, status kuis, riwayat materi dan kuis.
- Ganti nama tersimpan ke server, bantuan, tentang, sumber dengan
  pencarian 13 referensi final, keluar.

### Backend Supabase
- Tabel profiles, learning_progress, quiz_attempts; view pengerjaan
  pertama; RLS aktif semua tabel, 8 policy; anon dicabut.
- Trigger: profil otomatis saat daftar, guard role dan consent,
  skor kuis server, larangan ubah/hapus pengerjaan, waktu selesai server.
- Constraint 17 pasangan modul/bagian yang sah.
- Rekap pemilik lewat query SQL dan dashboard, ekspor CSV manual.
- Tes RLS di CI dan verifikasi live dengan pengguna sintetis.

### Animasi dan designsystem
- Satu token warna, radius, spacing, bayangan, durasi, easing, spring.
- Stagger masuk, umpan balik sentuh skala, pill navigasi, progress spring,
  kartu kuis membesar, akordeon expand, transisi layar arah maju/mundur,
  Lottie perayaan hasil, shimmer loading, keadaan kosong dan error.
- Reduced-motion dihormati. Animasi hanya transform dan alpha.

## 2. Temuan kritis dan penting

### K1. Lupa password belum tuntas ujung ke ujung
Aplikasi mengirim email reset, tetapi tidak ada deep link dan tidak ada
layar atur password baru di aplikasi. Tautan email membuka halaman web
Supabase, pasien lansia hampir pasti bingung dan terkunci di luar.
Perbaikan: deep link `pakar://reset` plus layar password baru, atau
matikan verifikasi email dan sediakan reset dibantu petugas.

### K2. Verifikasi email wajib adalah gesekan terbesar pasien
Pasien harus membuka email, mencari tautan, mungkin di spam, lalu kembali.
Untuk populasi pasien dan pendamping, ini titik gagal onboarding nomor satu.
Keputusan dosen/pemilik: matikan verifikasi untuk kelancaran penelitian,
atau pertahankan demi keaslian email. Keduanya sah, harus dipilih sadar.

### K3. Jawaban kuis hilang saat rotasi atau proses mati
State kuis, formulir, dan navigasi memakai `remember`, bukan
`rememberSaveable`. HP diputar, aplikasi dibunuh sistem, atau pindah ke
WhatsApp lama: jawaban 14 soal dan posisi layar hilang.
Perbaikan: rememberSaveable untuk jawaban kuis, indeks soal, tab, rute,
dan isian formulir non-password.

### K4. Urutan penelitian tidak ditegakkan
Kuis bisa dikerjakan sebelum membaca materi dan lembar jawaban langsung
terlihat. Skor pertama terlindungi, tetapi bila desain penelitian adalah
pretest, intervensi, posttest, aplikasi tidak membedakan pre dan post,
tidak mengunci urutan, dan tidak mencatat fase pengerjaan.
Pertanyaan dosen: cukup skor pertama, atau perlu label pre/post eksplisit?

### K5. Selesai modul bisa diklaim tanpa membaca
Tombol selesai tidak mensyaratkan gulir sampai bawah atau waktu minimum.
Data waktu selesai modul bisa tidak mencerminkan paparan materi.
Mitigasi ringan: syaratkan gulir mencapai akhir bagian sebelum tombol
aktif, tanpa menghukum pasien yang membaca cepat.

### K6. Online only di lingkungan rumah sakit
Seluruh aplikasi terkunci tanpa internet, padahal materi bersifat statis
dan sudah ada di APK. Sinyal buruk di RS membuat edukasi gagal total.
Keputusan produk saat ini memang online only; catat sebagai risiko
operasional penelitian, siapkan hotspot atau jadwal pengisian terbimbing.

### P1. Token sesi di SharedPreferences polos
Refresh token tersimpan tanpa enkripsi. allowBackup=false mengurangi
risiko, tetapi HP di-root atau dicuri tetap membuka sesi.
Perbaikan: EncryptedSharedPreferences atau Android Keystore.

### P2. Kirim kuis tanpa kunci idempoten
Timeout setelah server menyimpan membuat pasien mengirim ulang dan
tercatat pengerjaan kedua. Skor analisis tetap pengerjaan pertama,
jadi dampak penelitian kecil, tetapi riwayat terlihat ganda.
Perbaikan: client_attempt_id unik dari aplikasi, server menolak duplikat.

### P3. Nama bisa diganti kapan saja tanpa jejak
Pencocokan data pasien dengan daftar responden bisa kacau bila nama
berubah di tengah penelitian. Pertimbangkan kunci nama setelah kuis
pertama, atau catat riwayat perubahan nama di server.

### P4. Tidak ada hapus akun dan ekspor data diri
Pasien tidak bisa meminta hapus data dari aplikasi. Untuk etika dan
UU PDP, sediakan jalur permintaan hapus lewat pemilik, minimal tertulis
di halaman Bantuan dan lembar consent.

### P5. Versi consent tidak tersimpan
consent_at tercatat, tetapi teks dan versi persetujuan yang disetujui
tidak. Bila teks berubah di tengah penelitian, bukti persetujuan lemah.
Perbaikan: kolom consent_version diisi aplikasi.

### P6. Pemilik bergantung dashboard Supabase
Tidak ada layar admin di aplikasi. Pemilik melihat data lewat dashboard
dan query SQL, ekspor CSV manual. Cukup untuk skripsi, rapuh untuk
penggunaan rutin dan rawan salah hapus data saat membuka tabel.
Mitigasi: akun admin hanya untuk pemilik, query rekap baku, backup berkala.

### P7. Paket gratis Supabase bisa tidur
Proyek gratis berhenti setelah sekitar 7 hari tidak aktif. Di tengah
pengambilan data, aplikasi tiba-tiba tidak bisa login.
Mitigasi: buka dashboard berkala selama penelitian atau naik paket.

### P8. Tidak ada pemantauan error dan versi
Tidak ada crash reporting dan tidak ada cek versi minimum. Pasien bisa
memakai APK lama yang tidak kompatibel tanpa pemilik tahu.
Perbaikan ringan: tampilkan versi di Tentang (sudah ada) dan catat
versi APK saat daftar; pertimbangkan endpoint versi minimum.

### P9. Splash menuntut ketukan ekstra
Setiap buka aplikasi, pasien yang sudah login tetap menekan Mulai.
Satu ketukan kecil, tetapi untuk lansia dan pemakaian berulang terasa.
Perbaikan: splash otomatis lanjut setelah animasi singkat.

### P10. Perayaan hasil sama untuk skor rendah
Lottie perayaan tampil juga untuk kategori Kurang. Bisa terasa tidak
peka. Perbaikan: animasi dan teks penyemangat berbeda per kategori.

## 3. What-if perspektif dosen dan pemilik penelitian

1. Bagaimana membuktikan skor analisis adalah pengerjaan pertama?
   View quiz_first_attempts dan urutan created_at server; jawaban mentah
   tersimpan, skor dihitung trigger, tidak bisa diubah pasien.
2. Pasien mengerjakan kuis berkali-kali sebelum membaca materi?
   Semua tercatat; analisis memakai pertama. Bila desainnya pre/post,
   perlu label fase, lihat K4.
3. Pasien berbagi akun dengan keluarga? Data tercampur satu identitas.
   Mitigasi prosedural: satu pasien satu email, tekankan saat rekrutmen.
4. Pasien mendaftar dua email? Terhitung dua responden. Perlu skrining
   manual nama dan email saat rekap.
5. Email pasien tidak aktif atau lupa password? Lihat K1 dan K2, ini
   risiko kehilangan responden terbesar.
6. Internet RS mati saat pengambilan data? Lihat K6, siapkan hotspot.
7. HP pasien Android lama? minSdk 24, APK 2,08 MB, ringan.
8. Pasien tidak bisa membaca huruf kecil? Huruf besar sistem teruji
   golden, target sentuh 48 dp, kontras token dijaga.
9. Data hilang karena proyek Supabase tidur atau terhapus? Backup CSV
   berkala selama penelitian, jangan hanya mengandalkan cloud gratis.
10. Siapa bisa melihat data pasien? RLS: pasien hanya datanya, admin
    semua. Kunci service role tidak pernah masuk aplikasi.
11. Bagaimana audit perubahan data? Trigger melarang ubah kuis dan
    menjaga role/consent; perubahan nama belum teraudit, lihat P3.
12. Referensi ditanya penguji? 13 sumber final terverifikasi, laporan
    riset di docs/sumber-referensi-riset.md, Samad dan Muna dihapus.
13. Sitasi Winata dan Winarti 2026 ditanya kronologinya? Siapkan
    jawaban tanggal revisi materi, atau hapus dari daftar.
14. Kuesioner ditanya validitasnya? Sumber Sugiharto 2014 teridentifikasi,
    psikometri aslinya belum terverifikasi; siapkan uji validitas sendiri
    atau kutip penelitian pemakai berikutnya.
15. Hak cipta ditanya? Contoh ciptaan PDF siap, pengajuan oleh pemilik,
    keystore dan tanda tangan release konsisten.
16. Aplikasi ditanya bedanya dengan aplikasi lama? Server nyata, data
    pemilik terlihat, skor server, UI designsystem, 2,08 MB dari 31 MB.
17. Etik penelitian: consent tercatat waktu server, data minimal nama,
    email, waktu modul, jawaban dan skor. Versi consent lihat P5.
18. Pasien berhenti di tengah? Progress per bagian tersimpan, bisa
    dilanjutkan kapan saja, rekap menunjukkan titik berhenti.
19. Waktu selesai modul dipercaya? Waktu server, tetapi klaim selesai
    tanpa membaca lihat K5.
20. Hasil PDF dibagikan pasien ke keluarga? Berisi nama dan skor,
    ingatkan pasien ini data kesehatan pribadi.

## 4. What-if perspektif pasien dan pengguna

1. Lupa password? Email reset terkirim, tetapi alur kembali belum
   tuntas, lihat K1. Ini perbaikan nomor satu.
2. Email verifikasi tidak datang? Cek spam, tunggu, daftar ulang
   ditolak karena email terdaftar. Perlu tombol kirim ulang verifikasi.
3. Salah ketik email saat daftar? Tidak ada ubah email di aplikasi,
   harus daftar ulang dengan email benar.
4. Internet putus di tengah kuis? Jawaban tetap di layar, kirim ulang
   saat koneksi kembali; jangan tutup aplikasi, lihat K3.
5. HP diputar atau aplikasi tertutup? Jawaban kuis bisa hilang, K3.
6. Menekan tombol dua kali? Tombol loading dan penonaktifan mencegah
   kirim ganda di UI; duplikat server lihat P2.
7. Ingin mengulang kuis? Bisa kapan saja, riwayat dan lembar jawaban
   tersedia, skor pertama tetap skor analisis.
8. Skor rendah, malu? Hasil bersifat pribadi, teks penyemangat,
   perayaan disesuaikan kategori, lihat P10.
9. Tidak paham istilah gen? Lembar info BRCA1, BRCA2, TP53 tersedia,
   bahasa materi sederhana, bantuan dan sumber bisa dicari.
10. Mata lelah, huruf kecil? Ikuti huruf besar sistem, layout teruji.
11. HP dipakai bergantian dengan keluarga? Keluar dari Profil,
    sesi dibersihkan lokal.
12. Ganti HP? Login email yang sama, progress dan riwayat dari server.
13. Ganti nama setelah menikah atau salah eja? Bisa di Profil, lihat P3.
14. PDF tidak terunduh? Android lama meminta izin simpan, Android baru
    langsung ke Downloads; umpan balik tampil di layar hasil.
15. Aplikasi terasa lambat? APK ringan, animasi transform saja,
    reduced-motion dihormati, gambar WebP dan Coil.
16. Animasi mengganggu? Matikan animasi di pengaturan HP, aplikasi
    mengikuti.
17. Salah menekan keluar? Ada konfirmasi keluar dan keluar kuis.
18. Materi sudah selesai semua? Beranda menunjukkan kemajuan penuh,
    kuis dan riwayat tetap bisa dibuka.
19. Ingin menghapus data? Belum ada di aplikasi, hubungi pemilik, P4.
20. Bertanya ke siapa bila bingung? Halaman Bantuan ada, tetapi belum
    ada kontak petugas; tambahkan kontak pendamping penelitian.

## 5. Prioritas perbaikan yang disarankan

1. K1 deep link reset password dan layar password baru.
2. K3 rememberSaveable jawaban kuis dan formulir.
3. K2 keputusan verifikasi email, tambah kirim ulang verifikasi.
4. P9 splash otomatis, P10 perayaan per kategori.
5. P2 kunci idempoten kuis, P5 versi consent, P1 token terenkripsi.
6. K4/K5 hanya bila dosen menghendaki label pre/post dan syarat gulir.
7. P4 jalur hapus data tertulis, kontak petugas di Bantuan.

Tidak ditemukan: kebocoran kunci rahasia di aplikasi, akses data pasien
lain lewat RLS, skor bisa dimanipulasi dari klien, atau komponen standar
tersisa di luar designsystem.
