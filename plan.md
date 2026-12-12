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
| Tata cara penggunaan | 4 langkah; langkah ke-4 "Pantau progress — Lihat materi dan kuis yang sudah kamu selesaikan di menu Profil." ditambahkan pemilik karena dokumen hanya memuat 3 (keputusan 2026-12-12) |
| Lupa kata sandi | Mandiri: tautan email Supabase membuka aplikasi lewat `pakar://auth-callback` ke layar kata sandi baru (revisi 2026-12-12). Email bawaan Supabase dibatasi 2/jam sampai SMTP diisi |
| Google Sign-In | Aktif di layar Masuk memakai Credential Manager native + Supabase `id_token`; SHA-1 rilis sudah terdaftar di Android OAuth client. Akun Google tetap melewati persetujuan data dan panduan |
| Progres materi | Per bagian (17 bagian + kuis), disimpan di `learning_progress.section_id` + `last_read_at`; modul selesai bila semua bagiannya selesai |
| Rujukan | 13 rujukan seperti APK lama, dengan pencarian penulis/tahun |
| Kontak peneliti | Dihapus dari layar Masuk, menu Bantuan, layar Ganti kata sandi, dan teks persetujuan |
| Bagikan aplikasi | Menu di Profil: bagikan APK, simpan ke Drive/folder, simpan ke Unduhan (Android 10+), bagikan pesan teks |
| PDF hasil kuis | A4 dua halaman: pernyataan, jawaban, kunci, nilai; tersimpan ke Downloads/PAKAR (Android 10+) dan bisa dibagikan |
| Riwayat pembelajaran | Status tiap bagian + waktu terakhir dibaca, serta riwayat kuis dengan unduh PDF per pengerjaan |
| Ilustrasi | Memakai gambar lama di `app/src/main/res/drawable/` |
| Hak cipta | Atas nama pemilik (SNR), diurus pihak lain |
| Pengujian | Tampilan diperiksa lewat gambar di mesin pengembang; sisanya diuji pemilik di HP |

Ditunda, tidak menghambat (tercatat di `flaky.md`):

- SMTP kustom untuk email reset (email bawaan Supabase dibatasi 2/jam).
- Pendaftaran SHA-1 debug di Google Cloud (build rilis CI sudah terdaftar).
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
        │   │   │   ├── theme/               Color.kt, Type.kt, Shape.kt, Theme.kt, Motion.kt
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
        │       ├── font/                    Fraunces dan Plus Jakarta Sans (OFL)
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

### 4.0 Arah desain: premium, hangat, tenang

Revisi pemilik (2026-12-11): tampilan, tata letak, dan animasi dibuat **mewah dan
halus**. Tidak ada satu pun komponen yang terasa bawaan (default) Material.
Dikerjakan bertahap: fondasinya di Tahap 1B, lalu setiap layar baru di Tahap 2–6
langsung memakai aturan bagian ini.

Prinsip:

1. **Tenang dan lega.** Ruang kosong lebih banyak daripada isi; satu fokus per layar.
   Pasien membaca materi kesehatan yang berat, jadi tampilan harus menenangkan,
   bukan ramai.
2. **Kedalaman yang lembut.** Kartu melayang dengan bayangan berwarna anggur yang
   samar, bukan bayangan abu-abu tebal. Latar krem dengan semburat merah muda,
   bukan warna datar.
3. **Tipografi berkarakter.** Judul memakai huruf serif yang anggun, isi memakai
   sans-serif modern yang mudah dibaca (4.2).
4. **Setiap sentuhan terasa.** Semua elemen yang bisa disentuh memberi umpan balik:
   sedikit mengecil saat ditekan, kembali dengan pegas, dan getar halus pada aksi
   penting (4.9).
5. **Gerak bermakna dan singkat.** Isi layar muncul berurutan dengan halus, layar
   berpindah dengan geser-pudar, angka dan progres bergerak naik. Tidak ada
   animasi hiasan yang memperlambat pengguna.
6. **Premium tetap mudah diakses.** Kontras teks tetap minimal 4,5:1, target sentuh
   48 dp, teks tidak terpotong pada ukuran font besar, dan animasi dikurangi bila
   pengguna mematikan animasi di pengaturan HP.

Yang dihindari (tanda tampilan "default"): tombol pill ungu/abu bawaan, kartu abu
datar, bayangan hitam, `TopAppBar` polos, `Divider` abu di mana-mana,
`CircularProgressIndicator` polos di tengah layar kosong, dialog `AlertDialog`
bawaan, perpindahan layar tanpa transisi, dan font Roboto untuk judul.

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

Warna turunan untuk kesan premium (bukan warna baru, hanya olahan palet di atas):

| Token | Isi | Dipakai untuk |
|---|---|---|
| Gradasi anggur | `#B91F55` → `#8E173F`, diagonal | Tombol utama, kartu sorotan (hero), lingkar progres |
| Latar berkabut | Krem `#F7F1EB` dengan semburat merah muda `#F9DDE9` samar di sudut atas | Latar seluruh layar |
| Bayangan anggur | `#8E173F` dengan alfa 8–18 % | Bayangan kartu dan tombol |
| Kilau kartu | Garis tepi putih alfa 60 % di atas tepi beige | Tepi atas kartu agar tampak "terangkat" |
| Tirai teks | Gradasi transparan → krem | Di bawah ilustrasi atau di ujung daftar yang bisa digulir |

### 4.2 Tipografi

Dua keluarga huruf, disertakan di dalam APK (`res/font/`, lisensi SIL OFL 1.1),
sehingga tampil sama di semua HP tanpa unduhan:

- **Fraunces** (serif, semibold): judul besar dan judul layar. Memberi kesan
  hangat dan elegan.
- **Plus Jakarta Sans** (sans-serif, karya desainer Indonesia): semua teks lain.
  Bentuk huruf lebar dan jelas untuk dibaca lama.

| Gaya | Keluarga | Ukuran / tinggi baris | Dipakai untuk |
|---|---|---|---|
| DisplaySmall | Fraunces 600 | 36 / 44 | Sapaan besar ("Halo, {nama}"), angka skor |
| HeadlineLarge | Fraunces 600 | 32 / 40 | Judul beranda, judul dashboard |
| HeadlineSmall | Fraunces 600 | 24 / 32 | Judul layar, judul modul |
| TitleLarge | Plus Jakarta Sans 700 | 20 / 28 | Judul kartu besar, nama pasien |
| TitleMedium | Plus Jakarta Sans 700 | 16 / 24 | Judul bagian, judul kartu |
| BodyLarge | Plus Jakarta Sans 400 | 16 / 26 | Isi materi (tinggi baris ±1,6) |
| BodyMedium | Plus Jakarta Sans 400 | 14 / 22 | Teks bantuan, keterangan |
| LabelLarge | Plus Jakarta Sans 600 | 15 / 20, jarak huruf 0,2 | Tombol, tab |
| LabelMedium | Plus Jakarta Sans 600 | 12 / 16, jarak huruf 0,4 | Chip, label kecil, "overline" |

- Batasi lebar teks materi sekitar 60–70 karakter per baris.
- Judul serif tidak dipakai di bawah 20 sp (serif kecil sulit dibaca di layar).
- Angka (skor, statistik) memakai angka tabular agar tidak bergoyang saat beranimasi.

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
| Tinggi minimum tombol utama | 56 dp (semula 52 dp; dinaikkan untuk revisi premium) |
| Garis tepi kartu | 1 dp warna beige |

| Sudut kartu sorotan (hero) | 28 dp |
| Bayangan kartu | 10 dp, warna bayangan anggur 10 % |
| Bayangan tombol utama | 12 dp, warna bayangan anggur 18 % |
| Bayangan kartu saat ditekan | turun ke 4 dp |

Ilustrasi: ditampilkan utuh dengan `ContentScale.Fit` di dalam kartu yang
rasionya mengikuti gambar (16:9 untuk 1376×768, 4:3 untuk 1200×896). Tidak dipotong.
Latar kartu ilustrasi mengikuti warna tepi gambar agar gambar tampak menyatu.

### 4.4 Komponen yang dipakai berulang

Semua komponen dibuat sendiri di `ui/components/` di atas Material 3; layar tidak
memakai komponen Material mentah secara langsung.

| Komponen | Isi | Rasa premium |
|---|---|---|
| `PAKARBackground` | Latar layar | Krem berkabut dengan semburat merah muda di sudut atas |
| `PAKARTopBar` | Judul, tombol kembali bila perlu, aksi kanan | Judul serif; transparan di atas latar, berubah menjadi kaca krem dengan garis tipis saat isi digulir; tombol kembali bundar |
| `PAKARButton` | Tombol utama, tinggi 56 dp, lebar penuh, teks putih | Gradasi anggur, bayangan anggur, mengecil 3 % saat ditekan dengan pegas, getar halus, keadaan memuat (indikator kecil menggantikan teks dengan pudar-silang) |
| `PAKARSecondaryButton` | Garis tepi anggur, latar transparan | Latar merah muda lembut memudar masuk saat ditekan, mengecil dengan pegas |
| `PAKARTextButton` | Tautan teks (misalnya "Lupa kata sandi?") | Garis bawah muncul saat ditekan |
| `SectionCard` | Kartu putih krem dengan judul dan isi | Melayang dengan bayangan anggur samar, kilau tepi atas; bila bisa ditekan: mengecil 2 % dan bayangan turun |
| `HeroCard` | Kartu sorotan di beranda dan hasil kuis | Gradasi anggur, sudut 28 dp, teks putih, pola lingkaran samar di sudut |
| `IllustrationCard` | Gambar ilustrasi dengan rasio aslinya | Muncul dengan pudar dan sedikit membesar; latar menyatu dengan gambar |
| `InfoNote` | Kotak catatan singkat (misalnya "Bukan alat diagnosis") | Garis aksen anggur di kiri, ikon dalam lingkaran merah muda |
| `PAKARTextField` | Kolom isian | Label melayang, tepi menebal dan berwarna anggur saat fokus, pesan galat bergeser masuk |
| `PopUpMateriSelesai` | Dialog "Materi sudah selesai dibaca" dengan tombol | Lembar bawah (bottom sheet) dengan ikon centang yang tergambar, bukan `AlertDialog` |
| `BenarSalahPill` | Pilihan Benar/Salah untuk kuis | Pilihan terpilih mengisi warna dengan animasi, ikon muncul dengan pegas |
| `StatTile` | Angka besar dan label untuk ringkasan admin | Angka menghitung naik saat muncul |
| `StatusChip` | Chip kategori Baik/Cukup/Kurang | Titik warna di depan teks, latar warna lembut |
| `ProgressRing` | Persentase progres | Lingkar gradasi yang terisi bergerak |
| `PAKARBottomBar` | Navigasi bawah pasien | Melayang (bukan menempel), penanda aktif berbentuk kapsul yang bergeser |
| `PAKARLoading` / `PAKAREmpty` / `PAKARError` | Keadaan layar (4.7) | Kerangka berkilau (shimmer) sebagai pengganti putaran polos; ilustrasi kecil untuk kosong/galat |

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
| Login | Email, kata sandi, tombol Masuk, tautan Daftar; catatan "Lupa kata sandi? Hubungi peneliti" |
| Register | Nama lengkap, email, kata sandi, teks persetujuan, kotak centang wajib, tombol Daftar |
| ForgotPassword | Dibuat tetapi disembunyikan (keputusan pemilik); aktif lagi bila SMTP dan halaman atur-ulang disiapkan |
| Guide | "4 langkah mudah belajar bersama PAKAR", ilustrasi `img_guide_support` |
| Home | "Halo, {nama}", tata cara, tombol Mulai Belajar, pilihan materi, teks Sumber & catatan versi revisi, logo UM PKU |
| MaterialList | 4 modul dengan ilustrasi dan tanda selesai/belum |
| MaterialDetail | Isi modul, ilustrasi, catatan info, pop-up "Materi sudah selesai dibaca" di bagian akhir |
| Quiz | 14 pernyataan Benar/Salah, catatan "Kerjakan setelah membaca keempat modul", tombol selesai aktif bila semua terjawab |
| QuizResult | Jumlah benar, rumus skor, skor, kategori |
| QuizHistory | Daftar pengerjaan: tanggal, skor, kategori |
| Progress | Persentase keseluruhan, jumlah selesai dari 5, persentase tiap bagian (4 materi + kuis) |
| Profile | Data diri, akun (Ubah nama, Ganti kata sandi), riwayat pembelajaran, bantuan, tentang aplikasi, tombol Keluar, ekspor PDF hasil kuis |
| EditName | Kolom nama lengkap terisi nama saat ini, tombol Simpan aktif bila berubah, panel "Nama tersimpan" (tambahan pemilik) |
| ChangePassword | Kata sandi saat ini, kata sandi baru, ulangi; panel "Kata sandi diganti". Dibuka dari Profil dan dari tombol kunci di dashboard admin (tambahan pemilik) |
| About | Tentang aplikasi dan disclaimer |
| Sources | 8 referensi |
| AdminDashboard | StatTile ringkasan, daftar pasien, pencarian dan filter, tombol ekspor CSV |
| AdminPatientDetail | Data pasien, progress modul, daftar pengerjaan kuis beserta jawaban |

### 4.7 Keadaan yang wajib ditangani di setiap layar

- **Memuat:** kerangka berkilau (shimmer) berbentuk isi yang akan datang; indikator
  berputar hanya di dalam tombol.
- **Gagal:** pesan singkat dan tombol "Coba lagi".
- **Tidak ada koneksi:** pesan bahwa aplikasi perlu internet, tombol coba lagi.
- **Kosong:** ilustrasi kecil dan kalimat pemandu.
- **Berhasil:** pesan singkat (Snackbar bergaya PAKAR: melayang, sudut 16 dp,
  latar cokelat tua), bukan dialog.

### 4.8 Prinsip umum

- Bahasa Indonesia santai dengan sapaan "kamu", sama seperti materi.
- Satu aksi utama per layar.
- Tidak ada teks yang terpotong; teks panjang dibungkus, bukan dipotong.
- Daftar bisa digulir; tombol tetap terlihat di bawah bila penting.
- Animasi hanya untuk perpindahan dan umpan balik, singkat (4.9).

### 4.9 Gerak dan animasi

Token gerak ada di `ui/theme/Motion.kt`; layar tidak menulis angka durasi sendiri.

| Token | Nilai | Dipakai untuk |
|---|---|---|
| Durasi singkat | 150 ms | Perubahan warna, umpan balik tekan |
| Durasi sedang | 300 ms | Muncul/hilang elemen, pudar-silang |
| Durasi panjang | 450 ms | Lembar bawah, elemen besar |
| Durasi geser | 420 ms | Perpindahan layar dan pergantian isi satu layar |
| Easing tegas-melambat | `CubicBezier(0.05, 0.7, 0.1, 1.0)` | Elemen masuk |
| Easing tegas-mempercepat | `CubicBezier(0.3, 0.0, 0.8, 0.15)` | Elemen keluar |
| Easing standar | `CubicBezier(0.2, 0.0, 0.0, 1.0)` | Perubahan di tempat |
| Easing geser | `CubicBezier(0.3, 0.0, 0.1, 1.0)` | Layar bergeser: mulai lembut, melambat panjang |
| Pegas tekan | redaman 0,6; kekakuan sedang | Mengecil/membesar saat disentuh |
| Jeda berurutan | 60 ms per elemen, paling banyak 6 elemen | Isi layar muncul berurutan |

Aturan:

- **Perpindahan layar (direvisi pemilik, 2026-12-12: tanpa kedip):** geser penuh tanpa
  pudar. Maju = layar baru masuk dari kanan menutupi layar lama, yang bergeser 25 % ke
  kiri; kembali = kebalikannya. Pindah tab bawah = geser seperti membalik halaman, ke
  kiri atau kanan sesuai urutan tab. Formulir → panel berhasil juga bergeser seperti
  layar berikutnya. Navigasi bawah turun/naik tanpa pudar. Kedua layar selalu menempel
  atau bertumpuk, jadi tidak pernah ada bingkai kosong (dibuktikan
  `TransisiScreenshotTest`).
- **Isi layar:** muncul berurutan (menebal dari 40 % + naik 16 dp, tidak dari tak
  terlihat) hanya saat layar pertama kali tampil, tidak diulang saat kembali ke layar
  itu atau saat digulir.
- **Umpan balik sentuh:** semua yang bisa ditekan mengecil 2–3 % dengan pegas. Getar
  halus hanya untuk aksi penting (Daftar, Masuk, Selesai materi, Kirim kuis, pilih
  jawaban kuis).
- **Angka dan progres:** bergerak naik dari 0 dalam 600–800 ms saat pertama tampil.
- **Kurangi gerak:** bila "Hapus animasi" aktif di pengaturan HP (skala durasi
  animator 0), semua animasi masuk dan berurutan dimatikan; umpan balik warna tetap.
- Animasi tidak boleh menghalangi: tombol sudah bisa ditekan selama animasi masuk.

### 4.10 Daftar periksa premium untuk setiap layar baru

Layar dianggap selesai bila:

1. Memakai `PAKARBackground`, `PAKARTopBar`, dan komponen dari 4.4, bukan komponen
   Material mentah.
2. Judul layar memakai serif, isi memakai Plus Jakarta Sans.
3. Isi muncul berurutan; semua elemen yang bisa ditekan punya umpan balik tekan.
4. Keempat keadaan 4.7 tampil dengan komponen PAKAR (shimmer, kosong, galat).
5. Tangkapan layar Roborazzi diambil pada ukuran normal, layar kecil (360×640 dp),
   dan font besar (skala 1,3), dan sudah diperiksa: tidak ada teks terpotong, tidak
   ada elemen bertumpuk, tidak ada yang tampak "default".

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
| Ktor Client | 3.6.2 | Mesin `ktor-client-okhttp` dengan OkHttp dikunci 5.4.0 (5.5.x menuntut compileSdk 37). Semula `ktor-client-android`, diganti saat audit akhir karena `HttpURLConnection` menolak PATCH di JVM. `ktor-client-mock` untuk uji |
| kotlinx-serialization | 1.11.0 | Semula 1.13.0; 1.12+ dibangun dengan Kotlin 2.4 dan tidak terbaca kompiler 2.2 (lihat `sofar.md`) |
| JUnit | 4.13.2 | Unit test |
| Roborazzi + Compose | 1.81.0 | Tangkapan layar di mesin pengembang |
| Fraunces, Plus Jakarta Sans | Google Fonts, TTF statis | Disertakan di `res/font/`, lisensi SIL OFL 1.1 |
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

### Tahap 1B — Fondasi desain premium

Revisi pemilik 2026-12-11. Dikerjakan bertahap; setiap langkah ditutup dengan
tangkapan layar Roborazzi yang sudah diperiksa.

- [x] 1B.1 Revisi panduan desain di `plan.md` (4.0–4.10) dan susun langkah ini.
- [x] 1B.2 Tipografi: font Fraunces dan Plus Jakarta Sans di `res/font/` beserta
      lisensinya, skala tipe baru di `Type.kt`.
- [x] 1B.3 Token premium: warna turunan dan gradasi (`Color.kt`), bayangan dan sudut
      (`Shape.kt`), gerak (`Motion.kt`), deteksi "kurangi gerak".
- [x] 1B.4 Komponen premium: `PAKARBackground`, `PAKARTopBar`, `PAKARButton`,
      `PAKARSecondaryButton`, `SectionCard`, `HeroCard`, `IllustrationCard`, `InfoNote`,
      modifier tekan-pegas dan muncul-berurutan.
- [x] 1B.5 Transisi perpindahan layar di `PAKARNavHost`.
- [x] 1B.6 Layar contoh memakai semuanya; tangkapan layar normal, layar kecil, dan font
      besar diperiksa. Syarat selesai: `assembleDebug`, `lintDebug` (0 error), dan
      `testDebugUnitTest` berhasil.

Komponen premium lain di 4.4 (`PAKARTextField`, `PopUpMateriSelesai`,
`BenarSalahPill`, `StatTile`, `StatusChip`, `ProgressRing`, `PAKARBottomBar`, keadaan
layar) dibuat pada tahap yang pertama kali membutuhkannya, dengan aturan yang sama.

### Tahap 2 — Akun

- [x] 2.1 `SupabaseClient`, `AuthApi`, kelas permintaan/jawaban.
- [x] 2.2 `SessionManager` (DataStore): token, status masuk, peran.
- [x] 2.3 Layar Login, Register (dengan persetujuan wajib), ForgotPassword.
- [x] 2.4 `AuthRepository`: daftar, masuk, keluar, lupa password, buat baris profil.
- [ ] 2.5 Arahkan berdasarkan status masuk dan peran (Splash → Login/Beranda/Dashboard).
      Syarat selesai: daftar lalu masuk di HP, baris profil muncul di tabel `profiles`.
      (Kode selesai dan diuji dengan server tiruan; menunggu uji pemilik di HP.)

### Tahap 3 — Materi

- [x] 3.1 `Materi.kt`: isi 4 modul dari `revisi_materi.txt`, dipetakan ke ilustrasi.
- [x] 3.2 `BankSoal.kt`: 14 pernyataan dan kunci.
- [x] 3.3 Layar Guide dan Home.
- [x] 3.4 Layar MaterialList dan MaterialDetail, pop-up materi selesai.
- [ ] 3.5 `LearningRepository`: kirim dan baca `learning_progress`.
      Syarat selesai: menekan tombol pada pop-up menambah baris di `learning_progress`.
      (Kode selesai dan diuji dengan server tiruan; menunggu uji pemilik di HP.)

### Tahap 4 — Kuis

- [x] 4.1 `SkorKuis.kt`: hitung skor dan kategori.
- [x] 4.2 Unit test `SkorKuisTest`: 0 benar, 11 benar (79, Baik), 8 benar (57, Cukup),
      7 benar (50, Kurang), batas 56/76, semua nilai 0–14.
- [x] 4.3 Layar Quiz, QuizResult, QuizHistory.
- [ ] 4.4 `LearningRepository.kuis`: kirim hasil dan baca riwayat.
      Syarat selesai: hasil muncul di riwayat dan di dashboard admin.
      (Kode selesai dan diuji dengan server tiruan; riwayat menunggu uji HP, dashboard
      admin dibangun di Tahap 6.)

### Tahap 5 — Profil dan progress

- [x] 5.1 Layar Progress (perhitungan 5 bagian).
- [x] 5.2 Layar Profile, About, Sources.
- [ ] 5.3 Ekspor PDF hasil kuis.
      (Kode selesai, isi halaman diperiksa sebagai gambar; penulisan berkas dan share sheet
      menunggu uji HP karena PdfDocument tidak tersedia di Robolectric.)
- [x] 5.4 Tombol Keluar: mengakhiri sesi tanpa menghapus data.

### Tahap 6 — Dashboard admin

- [x] 6.1 `AdminRepository` membaca tiga view.
- [x] 6.2 Layar AdminDashboard: ringkasan, daftar pasien, cari dan filter.
- [x] 6.3 Layar AdminPatientDetail: progress modul, jawaban kuis.
- [ ] 6.4 `CsvExporter`: satu baris per pasien, dipakai lewat berbagi file Android.
      Syarat selesai: akun admin melihat semua pasien, akun pasien tidak bisa.
      (Kode selesai; CSV diuji di JVM, berbagi berkas dan pembatas akses menunggu uji HP.)

### Tahap 7 — Penyempurnaan

- [x] 7.1 Tangkapan layar seluruh layar, periksa teks terpotong dan tata letak.
- [x] 7.2 Perbaikan tampilan dari hasil pemeriksaan.
- [x] 7.3 Tangkapan layar pada dua ukuran layar dan ukuran font besar.
- [x] 7.4 Periksa semua keadaan di 4.7.
- [ ] 7.5 Audit premium: setiap layar lulus daftar periksa 4.10; gerak terasa mulus
      di HP pemilik (tanpa patah-patah), dan "Hapus animasi" dihormati.
      (Daftar periksa 4.10 dan "Hapus animasi" sudah diuji otomatis; kehalusan gerak di HP
      menunggu pemilik.)

### Tahap 8 — Rilis dan serah terima

- [x] 8.1 Keystore rilis dibuat (atas permintaan pemilik, oleh pengembang) dan diserahkan
      ke pemilik di luar repo; konfigurasi signing dari environment; workflow GitHub
      Actions `rilis.yml` merilis APK bertanda tangan ke GitHub Releases, `ci.yml` menguji
      setiap push. Menunggu pemilik mengisi 6 secret (`docs/RILIS.md` bagian 0).
- [ ] 8.2 Build release bertanda tangan, dicoba di HP.
      (Build rilis R8 berhasil; menunggu keystore pemilik dan uji HP.)
- [x] 8.3 Daftar periksa uji manual untuk pemilik.
- [ ] 8.4 Bahan hak cipta: potongan kode, tangkapan layar, manual pemakaian.
      (Draf siap di `docs/hak-cipta/`; menunggu nama pencipta/pemegang dan tangkapan
      layar dari HP, lalu PDF dibuat ulang dengan skripnya.)

### Tahap 10 — Revisi besar 2026-12-12 (keputusan pemilik)

- [x] 10.1 Materi per bagian: gambaran modul, layar bagian, "Bagian x dari y", Selesai & Lanjut, pilihan bagian lain, pop-up akhir.
- [x] 10.2 Kuis satu pernyataan per layar: strip 1–14, Sebelumnya/Selanjutnya, peringatan belum dijawab, konfirmasi selesai.
- [x] 10.3 Google Sign-In native + persetujuan data untuk akun Google.
- [x] 10.4 Lupa kata sandi mandiri lewat deep link + layar kata sandi baru.
- [x] 10.5 Progres per bagian (skema, repository, Progress, dashboard admin, CSV).
- [x] 10.6 13 rujukan + pencarian, lembar info gen, akordeon 7 gejala.
- [x] 10.7 Bagikan aplikasi (APK/Drive/Unduhan/pesan) dan PDF dua halaman per pengerjaan.
- [x] 10.8 Hapus "Hubungi peneliti" dari semua layar.
- [x] 10.10 Revisi teks seluruh modul (modul 1 = 4 bagian, modul 2 = 6, modul 3 = 3, modul 4 = 4) + sitasi; katalog database menjadi 17 bagian.
- [x] 10.11 Integritas server: waktu consent/progres/kuis dan skor kuis dihitung di database.
- [x] 10.12 Pencegah pasien ganda: akun Google dengan email yang sudah dipakai akun lain ditolak sebelum profil dibuat.
- [ ] 10.9 Uji di HP: Google, reset email, simpan/bagikan APK, PDF, dashboard per bagian.

### Tahap 9 — Fitur dasar tambahan (keputusan pemilik, 2026-12-12)

- [x] 9.1 Ganti kata sandi (pasien dari Profil, admin dari dashboard). Kata sandi saat ini
      diperiksa dengan masuk ulang, lalu `PUT /auth/v1/user`.
- [x] 9.2 Konfirmasi "Tinggalkan kuis?" saat tombol kembali ditekan di kuis yang sudah
      diisi tetapi belum dikirim; jawaban dan id pengerjaan disimpan di `SavedStateHandle`
      sehingga bertahan bila Android menutup aplikasi di latar belakang.
- [x] 9.3 "Tekan sekali lagi untuk keluar" di Beranda dan Dashboard admin (jeda 2 detik).
- [x] 9.4 Ubah nama lengkap dari Profil (`PATCH profiles.full_name`, kolom yang memang boleh
      diubah pasien menurut migration).
- [ ] 9.5 Dicoba di HP (bagian I di `docs/UJI_MANUAL.md`).

### Audit akhir (2026-12-12)

- [x] A.1 Backend hidup: RLS, hak kolom, view admin, endpoint Auth (22/22 uji REST).
- [x] A.2 Kode repository aplikasi dijalankan terhadap server sungguhan (13/13), memakai
      akun contoh; satu-satunya tulis adalah PATCH bernilai sama.
- [x] A.3 Mesin HTTP diganti ke OkHttp agar PATCH (Lanjut di panduan, Ubah nama) pasti jalan.
- [x] A.4 Audit tampilan diperluas: mode mendatar dan font 200 %; temuan diperbaiki.
- [x] A.5 Build rilis R8: serializer seluruh DTO tetap ada.

---

## 7. Syarat proyek dinyatakan selesai

1. Semua langkah tahap 0–8 tercentang.
2. Semua unit test lulus.
3. Tangkapan layar seluruh layar sudah diperiksa.
4. Pemilik sudah menguji di HP: daftar, masuk, materi, kuis, dashboard admin, ekspor.
5. Uji pembatas akses: akun pasien tidak dapat membuka data pasien lain.
6. APK release bertanda tangan dan bahan hak cipta sudah diserahkan.
7. `flaky.md` sudah dibaca pemilik dan tiap butir sudah dijawab atau diterima.
