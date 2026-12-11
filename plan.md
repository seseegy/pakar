# PAKAR — Plan pengerjaan

Rencana lengkap dan berurutan untuk membangun aplikasi PAKAR dari nol sampai siap
rilis dan dicatatkan hak ciptanya. Acuan isi aplikasi: `docs/revisi_materi.txt`.

Tiga berkas pendamping yang wajib diisi selama pengerjaan:

| Berkas | Isi |
|---|---|
| `plan.md` | Berkas ini: keputusan, struktur proyek, panduan, urutan langkah |
| `sofar.md` | Catatan kemajuan: langkah mana yang selesai dan apa yang dikerjakan |
| `flaky.md` | Hal yang masih ragu atau di luar kendali. Boleh dilewati dulu |

Aturan main:

1. Kerjakan langkah sesuai nomor. Setiap langkah selesai: centang di `plan.md`,
   lalu tulis ringkasan di `sofar.md`.
2. Kalau menemui hal yang ragu (keputusan belum jelas, hal di luar kendali, pilihan
   yang berdampak luas), catat di `flaky.md` lalu lanjut ke langkah berikutnya.
   Jangan berhenti menunggu.
3. Pemilik menjawab `flaky.md` bila ada waktu. Jawaban dipindahkan ke bagian 1
   dan langkah terkait diperbaiki.
4. Keputusan di bagian 1 tidak diubah tanpa persetujuan pemilik.

---

## 1. Keputusan pemilik (dikunci)

| Hal | Keputusan |
|---|---|
| Nama aplikasi | PAKAR (Platform Aplikasi Kanker) |
| Package | `id.snr.pakar` |
| Tujuan | Edukasi kanker payudara untuk penelitian skripsi UM PKU Surakarta |
| Isi materi, soal, teks | Dikunci dari `docs/revisi_materi.txt` |
| Sisi pemilik | Dashboard admin di dalam APK yang sama, bukan website |
| Koneksi | Online saja. Tidak ada mode luring untuk saat ini |
| Kuis | Terbuka: bisa kapan saja, bisa berulang. Analisis memakai skor pengerjaan pertama |
| Data yang dikumpulkan | Nama, email, persetujuan, waktu selesai modul, jawaban dan skor kuis |
| Login | Email dan kata sandi saja untuk saat ini |
| Ilustrasi | Memakai gambar lama di `app/src/main/res/drawable/` |
| Hak cipta | Atas nama pemilik (SNR), diurus pihak lain |
| Pengujian | Tampilan diperiksa lewat gambar di mesin pengembang; sisanya diuji pemilik di HP |

Ditunda, tidak menghambat (tercatat di `flaky.md`):

- Google Sign-In.
- Nama dan kontak peneliti pada teks persetujuan.
- Cara rekrut responden.

---

## 2. Struktur proyek

```
pakar/
├── plan.md, sofar.md, flaky.md     rencana, kemajuan, hal yang ragu
├── PROJECT.md                      ringkasan proyek (tujuan, skema, risiko)
├── README.md                       cara membuka proyek di Android Studio
├── .gitignore
├── docs/                           dokumen sumber
│   └── revisi_materi.txt           ACUAN ISI APLIKASI
├── supabase/migrations/
│   └── 20261211220000_init_schema.sql   skema database (sudah diterapkan)
├── build.gradle.kts                versi plugin untuk seluruh proyek
├── settings.gradle.kts             nama proyek dan daftar repositori
├── gradle/libs.versions.toml       seluruh nomor versi pustaka
├── gradle/wrapper/                 Gradle wrapper
└── app/
    ├── build.gradle.kts
    ├── proguard-rules.pro
    └── src/
        ├── main/
        │   ├── AndroidManifest.xml
        │   ├── java/id/snr/pakar/
        │   │   ├── PAKARApp.kt              inisialisasi aplikasi
        │   │   ├── MainActivity.kt          satu Activity, isi Compose
        │   │   ├── data/
        │   │   │   ├── remote/              SupabaseClient.kt, AuthApi.kt, RestApi.kt
        │   │   │   ├── repository/          AuthRepository, LearningRepository, AdminRepository
        │   │   │   ├── session/             SessionManager.kt (DataStore: sesi & peran)
        │   │   │   └── model/               Profile, LearningProgress, QuizAttempt, AdminPatient
        │   │   ├── domain/                  SkorKuis.kt, Materi.kt (4 modul), BankSoal.kt (14 soal)
        │   │   ├── ui/
        │   │   │   ├── theme/               Color.kt, Type.kt, Shape.kt, Theme.kt
        │   │   │   ├── components/          PAKARTopBar, PAKARButton, IllustrationCard,
        │   │   │   │                        SectionCard, PopUpMateriSelesai
        │   │   │   ├── navigation/          Route.kt, PAKARNavHost.kt
        │   │   │   └── screens/             satu berkas per layar + ViewModel-nya
        │   │   │       ├── auth/            Splash, Login, Register, ForgotPassword
        │   │   │       ├── home/            Guide, Home
        │   │   │       ├── learn/           MaterialList, MaterialDetail
        │   │   │       ├── quiz/            Quiz, QuizResult, QuizHistory
        │   │   │       ├── profile/         Progress, Profile, About, Sources
        │   │   │       └── admin/           AdminDashboard, AdminPatientDetail
        │   │   └── util/                    Formatters.kt, CsvExporter.kt, PdfExporter.kt
        │   └── res/
        │       ├── drawable/                gambar lama (ilustrasi, splash, logo)
        │       ├── values/                  strings.xml, colors.xml, themes.xml
        │       ├── xml/                     backup_rules.xml, data_extraction_rules.xml
        │       └── mipmap-*/                ikon aplikasi
        └── test/java/id/snr/pakar/          unit test (JVM)
```

Catatan struktur:

- Satu Activity, seluruh layar Compose, perpindahan lewat Navigation Compose.
- Satu layar = satu berkas, ViewModel ditulis di berkas yang sama agar mudah dicari.
- `data/` tidak boleh bergantung pada `ui/`. `ui/` membaca lewat `repository/`.
- `domain/` murni Kotlin tanpa Android, sehingga mudah diuji.
- `data/local/` belum dibuat karena aplikasi online saja.

---

## 3. Panduan backend (Supabase)

Project ref: `hepumyvijtveebtxgexs`, region Tokyo. Skema sudah diterapkan dan
pembatas aksesnya sudah diuji (37 pemeriksaan di Postgres lokal, plus uji lewat REST).

### 3.1 Tabel

| Tabel | Isi | Ditulis oleh |
|---|---|---|
| `profiles` | `id`, `full_name`, `role` (patient/admin), `onboarding_completed`, `consent_given_at`, `created_at`, `updated_at` | Pasien saat daftar; `role` hanya diubah pemilik di dashboard |
| `learning_progress` | `user_id`, `module_id` (1–4), `completed_at`. Satu baris per modul per pasien | Pasien saat menekan tombol pada pop-up materi selesai |
| `quiz_attempts` | `user_id`, `correct_count`, `wrong_count`, `score_percent`, `category`, `answers` (jsonb), `completed_at` | Pasien saat menyelesaikan kuis |

Aturan yang dijaga database:

- Skor = `round(benar × 100 ÷ 14)`. Kolom `score_percent` harus cocok, kalau tidak ditolak.
- Kategori harus cocok dengan skor: Baik 76–100, Cukup 56–75, Kurang di bawah 56.
- Hasil kuis tidak bisa diubah atau dihapus dari aplikasi.
- Pasien hanya melihat dan menambah baris miliknya. Admin melihat semua. Anon tidak bisa apa pun.

### 3.2 View untuk dashboard admin

| View | Isi |
|---|---|
| `admin_patients` | Satu baris per pasien: tanggal daftar, jumlah modul selesai, jumlah pengerjaan kuis, skor dan kategori pertama, skor dan kategori terakhir |
| `admin_overview` | Satu baris ringkasan: jumlah pasien, yang sudah kuis, yang mengulang, rata-rata skor pertama, sebaran kategori |
| `admin_module_progress` | Jumlah pasien yang menyelesaikan tiap modul |

View hanya mengembalikan data untuk admin. Untuk pasien hasilnya kosong.

### 3.3 Auth

- Email dan kata sandi. Konfirmasi email sudah dimatikan di project.
- Pendaftaran lewat aplikasi membuat akun di Supabase Auth, lalu aplikasi menambahkan
  satu baris di `profiles` dengan `id` sama dan `consent_given_at` terisi.
  Supabase **tidak** membuat baris profil otomatis; sudah dicek langsung.
- Sesi disimpan DataStore (`SessionManager`). Token di-refresh otomatis oleh klien.
- Peran dibaca dari `profiles.role` setelah masuk. `admin` diarahkan ke dashboard,
  `patient` ke beranda.
- Pemilik menjadi admin dengan cara: daftar lewat aplikasi, lalu mengubah `role`
  menjadi `admin` pada barisnya di tabel `profiles` di dashboard Supabase.
- Password minimal 6 (bawaan project). Lihat `flaky.md` untuk usul menaikkannya.

### 3.4 Permintaan REST yang dipakai aplikasi

| Kebutuhan | Permintaan |
|---|---|
| Daftar | `POST /auth/v1/signup` |
| Masuk | `POST /auth/v1/token?grant_type=password` |
| Keluar | `POST /auth/v1/logout` |
| Lupa password | `POST /auth/v1/recover` |
| Profil sendiri | `GET/POST/PATCH /rest/v1/profiles` |
| Tandai modul selesai | `POST /rest/v1/learning_progress` |
| Kirim hasil kuis | `POST /rest/v1/quiz_attempts` |
| Riwayat kuis sendiri | `GET /rest/v1/quiz_attempts?user_id=eq.<id>&order=completed_at.desc` |
| Dashboard admin | `GET /rest/v1/admin_overview`, `admin_patients`, `admin_module_progress` |
| Detail pasien (admin) | `GET /rest/v1/quiz_attempts?user_id=eq.<id>`, `learning_progress` |

Kunci yang dipakai aplikasi: URL project dan kunci anon, disimpan di
`local.properties` (tidak masuk git) dan dibaca `build.gradle.kts` sebagai
`BuildConfig`. Kunci service role tidak pernah masuk aplikasi.

### 3.5 Klien HTTP

Supabase punya SDK resmi untuk Kotlin, tetapi lokasi repositorinya belum berhasil
saya verifikasi dari mesin ini. Karena itu aplikasi memakai **Ktor + kotlinx.serialization
memanggil REST langsung**. Bentuk permintaannya sudah tercantum di 3.4, jadi
tidak tergantung SDK. Bila nanti SDK terverifikasi, penggantian hanya menyentuh
berkas di `data/remote/`.

---

## 4. Panduan UI/UX

### 4.1 Palet warna

Diambil dari ilustrasi lama dan ikon aplikasi.

| Peran | Warna | Hex | Sumber |
|---|---|---|---|
| Utama | Merah anggur | `#B91F55` | Ikon aplikasi |
| Utama gelap | Anggur tua | `#8E173F` | Varian utama |
| Utama terang | Merah muda lembut | `#F9DDE9` | Ilustrasi panduan dan splash |
| Latar | Krem hangat | `#F7F1EB` | Ilustrasi materi |
| Permukaan kartu | Putih krem | `#FFF9F5` | Varian latar |
| Sekunder | Terakota | `#A26961` | Ilustrasi splash |
| Aksen logo | Jingga | `#F77109` | Logo UM PKU, hanya untuk area logo |
| Teks utama | Cokelat tua | `#3B2320` | Varian terakota |
| Teks sekunder | Abu hangat | `#6F5B56` | Varian terakota |
| Garis | Beige | `#E5CCC2` | Ilustrasi materi |
| Sukses | Hijau daun | `#2E7D4F` | Kontras dengan palet |
| Peringatan | Kuning madu | `#B7791F` | Kontras dengan palet |
| Latar kuis benar/salah | Hijau muda / merah muda | `#E3F3E9` / `#FBE0E6` | Varian |

Aturan warna:

- Latar selalu krem, kartu putih krem. Warna anggur hanya untuk tombol utama,
  judul, dan penanda aktif.
- Jingga logo tidak dipakai untuk tombol atau teks.
- Teks di atas anggur memakai putih. Teks di atas krem memakai cokelat tua.
- Kontras teks utama minimal 4,5:1 terhadap latarnya.

### 4.2 Tipografi

Material 3 default (Roboto di Android). Gunakan sistem `MaterialTheme.typography`.

| Gaya | Ukuran | Dipakai untuk |
|---|---|---|
| HeadlineLarge | 32 | Judul beranda, judul dashboard |
| HeadlineSmall | 24 | Judul layar, judul modul |
| TitleLarge | 22 | Judul kartu besar, nama pasien |
| TitleMedium | 16, tebal | Judul bagian, judul kartu |
| BodyLarge | 16 | Isi materi |
| BodyMedium | 14 | Teks bantuan, keterangan |
| LabelLarge | 14, tebal | Tombol, tab |
| LabelMedium | 12 | Chip, label kecil |

- Isi materi memakai `BodyLarge` dengan tinggi baris 1,6 agar nyaman dibaca lama.
- Batasi lebar teks materi sekitar 60–70 karakter per baris.

### 4.3 Bentuk dan jarak

| Hal | Nilai |
|---|---|
| Sudut kartu | 20 dp |
| Sudut tombol | 16 dp |
| Sudut chip | penuh (pill) |
| Tinggi minimum elemen yang bisa disentuh | 48 dp |
| Jarak tepi layar | 20 dp |
| Jarak antarbagian | 24 dp |
| Jarak antarkartu | 12 dp |
| Jarak dalam kartu | 16 dp |
| Tinggi minimum tombol utama | 52 dp |
| Garis tepi kartu | 1 dp warna beige |

Ilustrasi: ditampilkan utuh dengan `ContentScale.Fit` di dalam kartu yang
rasionya mengikuti gambar (16:9 untuk 1376×768, 4:3 untuk 1200×896). Tidak dipotong.

### 4.4 Komponen yang dipakai berulang

| Komponen | Isi |
|---|---|
| `PAKARTopBar` | Judul, tombol kembali bila perlu, aksi kanan |
| `PAKARButton` | Tombol utama anggur, tinggi 52 dp, lebar penuh, teks putih |
| `PAKARSecondaryButton` | Tombol dengan garis tepi anggur, latar transparan |
| `IllustrationCard` | Gambar ilustrasi dengan rasio aslinya di dalam kartu |
| `SectionCard` | Kartu putih krem dengan judul dan isi |
| `InfoNote` | Kotak catatan singkat (misalnya "Bukan alat diagnosis") |
| `PopUpMateriSelesai` | Dialog "Materi sudah selesai dibaca" dengan tombol |
| `BenarSalahPill` | Pilihan Benar/Salah untuk kuis |
| `StatTile` | Angka besar dan label untuk ringkasan admin |
| `StatusChip` | Chip kategori Baik/Cukup/Kurang |

### 4.5 Navigasi

```
Splash
  └─ belum masuk → Login ─┬─ Register
  │                       └─ ForgotPassword
  └─ sudah masuk
       ├─ patient ─ panduan (sekali) → Beranda ─┬─ Daftar Materi → Detail Materi
       │                                         ├─ Kuis → Hasil Kuis
       │                                         └─ Profil ─┬─ Progress
       │                                                    ├─ Riwayat Kuis
       │                                                    ├─ Tentang
       │                                                    └─ Sumber
       └─ admin → Dashboard Admin → Detail Pasien
```

- Navigasi bawah untuk pasien: Beranda, Materi, Kuis, Profil.
- Tidak ada tombol "dashboard admin" di sisi pasien. Admin diarahkan otomatis.
- Setelah keluar, kembali ke Login dan tumpukan layar dibersihkan.

### 4.6 Daftar layar

Isi tiap layar mengikuti `docs/revisi_materi.txt`.

| Layar | Isi wajib |
|---|---|
| Splash | Gambar `img_splash_welcome`, logo UM PKU, nama aplikasi |
| Login | Email, kata sandi, tombol Masuk, tautan Daftar dan Lupa kata sandi |
| Register | Nama lengkap, email, kata sandi, teks persetujuan, kotak centang wajib, tombol Daftar |
| ForgotPassword | Email, tombol kirim tautan, pesan setelah terkirim |
| Guide | "4 langkah mudah belajar bersama PAKAR", ilustrasi `img_guide_support` |
| Home | "Halo, {nama}", tata cara, tombol Mulai Belajar, pilihan materi, teks Sumber & catatan versi revisi, logo UM PKU |
| MaterialList | 4 modul dengan ilustrasi dan tanda selesai/belum |
| MaterialDetail | Isi modul, ilustrasi, catatan info, pop-up "Materi sudah selesai dibaca" di bagian akhir |
| Quiz | 14 pernyataan Benar/Salah, catatan "Kerjakan setelah membaca keempat modul", tombol selesai aktif bila semua terjawab |
| QuizResult | Jumlah benar, rumus skor, skor, kategori |
| QuizHistory | Daftar pengerjaan: tanggal, skor, kategori |
| Progress | Persentase keseluruhan, jumlah selesai dari 5, persentase tiap bagian (4 materi + kuis) |
| Profile | Data diri, riwayat pembelajaran, bantuan, tentang aplikasi, tombol Keluar, ekspor PDF hasil kuis |
| About | Tentang aplikasi dan disclaimer |
| Sources | 8 referensi |
| AdminDashboard | StatTile ringkasan, daftar pasien, pencarian dan filter, tombol ekspor CSV |
| AdminPatientDetail | Data pasien, progress modul, daftar pengerjaan kuis beserta jawaban |

### 4.7 Keadaan yang wajib ditangani di setiap layar

- **Memuat:** indikator berputar di tengah.
- **Gagal:** pesan singkat dan tombol "Coba lagi".
- **Tidak ada koneksi:** pesan bahwa aplikasi perlu internet, tombol coba lagi.
- **Kosong:** ilustrasi kecil dan kalimat pemandu.
- **Berhasil:** pesan singkat (Snackbar), bukan dialog.

### 4.8 Prinsip umum

- Bahasa Indonesia santai dengan sapaan "kamu", sama seperti materi.
- Satu aksi utama per layar.
- Tidak ada teks yang terpotong; teks panjang dibungkus, bukan dipotong.
- Daftar bisa digulir; tombol tetap terlihat di bawah bila penting.
- Animasi hanya untuk perpindahan dan umpan balik, singkat.

---

## 5. Versi alat dan pustaka

Hanya versi stabil. Angka dicatat di `gradle/libs.versions.toml`.

| Alat/pustaka | Versi | Catatan |
|---|---|---|
| Java | 17 (Temurin) | Terpasang di `/opt/jdk` |
| Gradle | 8.14.3 | Wrapper; pernah berjalan di mesin ini |
| Android Gradle Plugin | 8.13.2 | S.d. Gradle 8.14; versi 9.x butuh penyesuaian |
| Kotlin | 2.2.21 | Sama untuk plugin Compose |
| compileSdk / targetSdk | 36 | Platform terpasang |
| minSdk | 24 | Sama seperti aplikasi lama |
| Compose BOM | 2025.10.01 | Seri yang dipilih dengan AGP/Kotlin di atas |
| Material Icons Extended | 1.7.8 | |
| Activity Compose | 1.13.0 | |
| Lifecycle ViewModel Compose | 2.10.0 | Semula 2.11.1; 2.11.x butuh compileSdk 37 dan AGP 9.1 (lihat `sofar.md`) |
| Navigation Compose | 2.9.8 | Semula 2.10.2; 2.10.x butuh compileSdk 37 dan AGP 9.1 (lihat `sofar.md`) |
| DataStore Preferences | 1.3.0 | Sesi |
| Ktor Client (Android + CIO) | 3.6.2 | Berkas `ktor-client-core` di Maven Central |
| kotlinx-serialization | 1.13.0 | |
| JUnit | 4.13.2 | Unit test |
| Roborazzi + Compose | 1.81.0 | Tangkapan layar di mesin pengembang |
| Robolectric | 4.16 | Ditambahkan di langkah 1.6; dibutuhkan Roborazzi. Uji memakai API 34 (lihat `flaky.md`) |

Versi Compose BOM yang lebih baru tersedia, tetapi belum pernah dicoba
bersama AGP 8.13.2 di mesin ini. Lihat `flaky.md`.

---

## 6. Urutan pengerjaan

Setiap langkah punya tujuan dan syarat selesai. Setelah syarat terpenuhi:
centang, tulis `sofar.md`.

### Tahap 0 — Persiapan

- [x] 0.1 Simpan dokumen dan skema ke git.
- [x] 0.2 Tulis `.gitignore` dan `README.md`.
- [x] 0.3 Terima lisensi Android SDK **hanya setelah pemilik setuju**. (Disetujui pemilik, 2026-12-11.)
- [x] 0.4 Bangun aplikasi kosong pertama (`id.snr.pakar`), satu layar "Halo".
      Syarat selesai: `assembleDebug` berhasil dan APK dihasilkan.

### Tahap 1 — Fondasi aplikasi

- [x] 1.1 `libs.versions.toml`, `build.gradle.kts` (root dan app), `settings.gradle.kts`.
- [x] 1.2 Tema: warna, tipografi, bentuk, `Theme.kt`.
- [x] 1.3 `MainActivity`, `PAKARApp`, kerangka `PAKARNavHost` dan `Route`.
- [x] 1.4 Komponen dasar: `PAKARTopBar`, `PAKARButton`, `SectionCard`, `IllustrationCard`.
- [x] 1.5 Ikon aplikasi dari `pakar_app_icon.jpg` ke `mipmap-*`.
- [x] 1.6 Pengujian tangkapan layar Roborazzi berjalan untuk satu layar contoh.

### Tahap 2 — Akun

- [ ] 2.1 `SupabaseClient`, `AuthApi`, kelas permintaan/jawaban.
- [ ] 2.2 `SessionManager` (DataStore): token, status masuk, peran.
- [ ] 2.3 Layar Login, Register (dengan persetujuan wajib), ForgotPassword.
- [ ] 2.4 `AuthRepository`: daftar, masuk, keluar, lupa password, buat baris profil.
- [ ] 2.5 Arahkan berdasarkan status masuk dan peran (Splash → Login/Beranda/Dashboard).
      Syarat selesai: daftar lalu masuk di HP, baris profil muncul di tabel `profiles`.

### Tahap 3 — Materi

- [ ] 3.1 `Materi.kt`: isi 4 modul dari `revisi_materi.txt`, dipetakan ke ilustrasi.
- [ ] 3.2 `BankSoal.kt`: 14 pernyataan dan kunci.
- [ ] 3.3 Layar Guide dan Home.
- [ ] 3.4 Layar MaterialList dan MaterialDetail, pop-up materi selesai.
- [ ] 3.5 `LearningRepository`: kirim dan baca `learning_progress`.
      Syarat selesai: menekan tombol pada pop-up menambah baris di `learning_progress`.

### Tahap 4 — Kuis

- [ ] 4.1 `SkorKuis.kt`: hitung skor dan kategori.
- [ ] 4.2 Unit test `SkorKuisTest`: 0 benar, 11 benar (79, Baik), 8 benar (57, Cukup),
      7 benar (50, Kurang), batas 56/76, semua nilai 0–14.
- [ ] 4.3 Layar Quiz, QuizResult, QuizHistory.
- [ ] 4.4 `LearningRepository.kuis`: kirim hasil dan baca riwayat.
      Syarat selesai: hasil muncul di riwayat dan di dashboard admin.

### Tahap 5 — Profil dan progress

- [ ] 5.1 Layar Progress (perhitungan 5 bagian).
- [ ] 5.2 Layar Profile, About, Sources.
- [ ] 5.3 Ekspor PDF hasil kuis.
- [ ] 5.4 Tombol Keluar: mengakhiri sesi tanpa menghapus data.

### Tahap 6 — Dashboard admin

- [ ] 6.1 `AdminRepository` membaca tiga view.
- [ ] 6.2 Layar AdminDashboard: ringkasan, daftar pasien, cari dan filter.
- [ ] 6.3 Layar AdminPatientDetail: progress modul, jawaban kuis.
- [ ] 6.4 `CsvExporter`: satu baris per pasien, dipakai lewat berbagi file Android.
      Syarat selesai: akun admin melihat semua pasien, akun pasien tidak bisa.

### Tahap 7 — Penyempurnaan

- [ ] 7.1 Tangkapan layar seluruh layar, periksa teks terpotong dan tata letak.
- [ ] 7.2 Perbaikan tampilan dari hasil pemeriksaan.
- [ ] 7.3 Tangkapan layar pada dua ukuran layar dan ukuran font besar.
- [ ] 7.4 Periksa semua keadaan di 4.7.

### Tahap 8 — Rilis dan serah terima

- [ ] 8.1 Keystore release dibuat pemilik, konfigurasi signing dari environment.
- [ ] 8.2 Build release bertanda tangan, dicoba di HP.
- [ ] 8.3 Daftar periksa uji manual untuk pemilik.
- [ ] 8.4 Bahan hak cipta: potongan kode, tangkapan layar, manual pemakaian.

---

## 7. Syarat proyek dinyatakan selesai

1. Semua langkah tahap 0–8 tercentang.
2. Semua unit test lulus.
3. Tangkapan layar seluruh layar sudah diperiksa.
4. Pemilik sudah menguji di HP: daftar, masuk, materi, kuis, dashboard admin, ekspor.
5. Uji pembatas akses: akun pasien tidak dapat membuka data pasien lain.
6. APK release bertanda tangan dan bahan hak cipta sudah diserahkan.
7. `flaky.md` sudah dibaca pemilik dan tiap butir sudah dijawab atau diterima.
