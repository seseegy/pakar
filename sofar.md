# PAKAR — Catatan kemajuan (`sofar.md`)

Isi: apa saja yang sudah dikerjakan, sesuai urutan di `plan.md`.
Setiap kali satu langkah selesai, tambahkan entri di sini dan centang di `plan.md`.

Bentuk entri: tanggal, nomor langkah, apa yang dikerjakan, hasil, hal yang perlu
diketahui pemilik.

---

## Sebelum `plan.md` dibuat (2026-12-11)

Dikerjakan sebelum rencana ini ada. Tercatat agar tidak dikerjakan dua kali.

### Lingkungan mesin pengembang

- Java 17 (Temurin) terpasang di `/opt/jdk`.
- Android SDK terpasang di `/opt/android-sdk`: platform android-36, build-tools
  35.0.0 dan 36.0.0, platform-tools, cmdline-tools.
- Gradle 8.14.3 pernah berjalan di proyek uji kecil.
- **Lisensi Android SDK belum diterima.** Belum ada build Android yang berhasil
  di mesin ini.
- Emulator tidak bisa berjalan (tidak ada akselerasi hardware).
- `dl.google.com` terblokir di jaringan ini. Sudah diatasi dengan skrip
  `/home/rosdi/.gradle/init.d/google-maven-mirror.gradle` yang mengalihkan ke
  `redirector.gvt1.com`. Skrip ini hanya ada di mesin ini, bukan di repo.

### Supabase

- Project `hepumyvijtveebtxgexs` (nama `pakar`, region Tokyo).
- Skema database ditulis di `supabase/migrations/20261211220000_init_schema.sql`
  dan **sudah diterapkan** ke project: 3 tabel, 3 view admin, 7 policy RLS.
- Pembatas akses diuji 37 pemeriksaan di Postgres lokal, semua lulus. Juga diuji
  lewat REST sungguhan dengan akun cobaan (akun itu sudah dihapus).
- Konfirmasi email **dimatikan** lewat CLI, atas permintaan pemilik. Sudah dicek:
  hanya pengaturan itu yang berubah. Diuji dengan daftar lalu langsung masuk.
- Temuan: Supabase tidak membuat baris `profiles` otomatis saat daftar. Aplikasi
  harus membuatnya sendiri (langkah 2.4).
- Postgres 16 terpasang di mesin ini hanya untuk menguji skema (database `pakar_uji`).

### Aset

- 14 berkas gambar lama tersalin ke `app/src/main/res/drawable/` dari arsip
  `pakar.zip`: 10 ilustrasi, splash, ikon aplikasi, logo UM PKU, dan 2 berkas
  XML ikon bawaan Android Studio (`ic_launcher_background.xml`,
  `ic_launcher_foreground.xml`). Dua berkas XML itu bukan aset PAKAR dan akan
  diganti ikon dari `pakar_app_icon.jpg` (langkah 1.5).

### Dokumen

- `PROJECT.md`: ringkasan proyek, sudah memuat keputusan pemilik dan teks
  persetujuan penggunaan data (bagian 7).
- `plan.md`: dibuat dari nol sesuai permintaan pemilik.

### Keadaan git

- Repo `pakar` terhubung ke `github.com/seseegy/pakar`.
- **Belum ada yang dikomit** sejak dokumen awal. Perubahan tertunda: `PROJECT.md`,
  `plan.md`, folder `app/` (gambar), folder `supabase/`.

---

## Kemajuan per langkah

| Langkah | Status | Catatan |
|---|---|---|
| 0.1 Simpan dokumen dan skema ke git | selesai | Semua berkas sudah terlacak git; tidak ada komit baru |
| 0.2 `.gitignore` dan `README.md` | selesai | 2026-12-11 |
| 0.3 Lisensi Android SDK | selesai | Disetujui pemilik; lihat log 2026-12-11 |
| 0.4 Build aplikasi kosong pertama | selesai | `assembleDebug` berhasil, APK 16,8 MB |
| 1.1 – 1.6 Fondasi aplikasi | selesai | 2026-12-11; 2 versi diubah (lifecycle, navigation) |
| 1B.1 – 1B.6 Fondasi desain premium | selesai | 2026-12-11; revisi pemilik |
| 2.1 – 2.4 Akun | selesai | 2026-12-11; serialization 1.13.0 → 1.11.0 |
| 2.5 Pengarahan setelah masuk | kode selesai | Menunggu uji pemilik di HP (syarat selesai) |
| 3.1 – 3.4 Materi | selesai | 2026-12-11; isi dijaga MateriTest |
| 3.5 LearningRepository | kode selesai | Menunggu uji pemilik di HP (syarat selesai) |
| 4.1 – 4.3 Kuis | selesai | 2026-12-12 |
| 4.4 Kirim dan baca hasil kuis | kode selesai | Menunggu uji HP; tampil di dashboard admin setelah Tahap 6 |
| 5.1, 5.2, 5.4 Profil dan progress | selesai | 2026-12-12 |
| 5.3 Ekspor PDF | kode selesai | Menunggu uji HP (PdfDocument tidak bisa diuji di JVM) |
| 6.1 – 6.3 Dashboard admin | selesai | 2026-12-12 |
| 6.4 CsvExporter | kode selesai | Menunggu uji HP (berbagi berkas, akses admin vs pasien) |
| 7.1 – 7.4 Penyempurnaan | selesai | 2026-12-12; audit otomatis 5 konfigurasi |
| 7.5 Audit premium | sebagian | Diuji otomatis; rasa gerak di HP menunggu pemilik |
| 8.1 Keystore dan konfigurasi tanda tangan | konfigurasi selesai | Keystore dibuat pemilik (`docs/RILIS.md`) |
| 8.2 Build rilis bertanda tangan | sebagian | R8 berhasil, jalur tanda tangan teruji; menunggu keystore dan HP |
| 8.3 Daftar periksa uji manual | selesai | `docs/UJI_MANUAL.md` |
| 8.4 Bahan hak cipta | draf siap | Menunggu nama pencipta dan tangkapan layar HP |

---

## Log

### 2026-12-11

- Membuat `plan.md`, `sofar.md`, `flaky.md` dari nol.
- Pemilik menjawab tujuh pertanyaan perencanaan (lihat `plan.md` bagian 1):
  online saja; rancangan kuis cocok; data yang dikumpulkan cukup itu dulu;
  login cukup email dan kata sandi; pengujian lewat gambar lalu manual di HP.

### 2026-12-11 (sesi kerja di branch `opencode`, container cloud)

Keputusan pemilik yang diterapkan sesi ini (dicatat juga di `flaky.md`):
lisensi SDK boleh diterima; kerja satu per satu tanpa paralel; hanya di branch
`opencode`. Sesuai perintah, **tidak ada `git commit` maupun `git push`**.

Lingkungan sesi ini berbeda dari catatan sebelumnya (lihat `flaky.md` butir 11):
repo di `/home/user/pakar`, JDK 17 dan Android SDK dipasang dulu di awal sesi.

#### 0.1 Simpan dokumen dan skema ke git — selesai

- `git status` di awal sesi bersih: `plan.md`, `sofar.md`, `flaky.md`,
  `PROJECT.md`, `README.md`, `docs/`, `supabase/migrations/...init_schema.sql`, dan
  14 gambar di `app/src/main/res/drawable/` sudah terlacak git (komit terakhir
  `6c3ad8d`). Tidak ada komit baru.

#### 0.2 `.gitignore` dan `README.md` — selesai

- `.gitignore` baru: `build/`, `.gradle/`, `.kotlin/`, `.idea/`, `*.iml`,
  `local.properties`, `*.jks`, `*.keystore`, `keystore.properties`,
  `google-services.json`, `.env`, folder tangkapan layar (`**/screenshots/`,
  `**/roborazzi/`). `gradle-wrapper.jar` sengaja tetap ikut git.
- `README.md`: hanya menambah bagian "Cara membuka proyek".
- Dicek: `git check-ignore local.properties` → diabaikan.

#### 0.3 Lisensi Android SDK — selesai

- JDK: `apt-get install openjdk-17-jdk-headless` (17.0.21), ditautkan
  `ln -s /usr/lib/jvm/java-17-openjdk-amd64 /opt/jdk`.
- cmdline-tools 24.0 diunduh dari
  `https://dl.google.com/android/repository/commandlinetools-linux-17093898_latest.zip`,
  SHA-1 `004febf4fc1c08a429c3a8bb9811ce5b48c69652` cocok dengan manifest resmi,
  dibuka ke `/opt/android-sdk/cmdline-tools/latest`.
- Perintah yang diminta:
  `/opt/android-sdk/cmdline-tools/latest/bin/sdkmanager --sdk_root=/opt/android-sdk --licenses`
  → keluar dengan `Warning: The --licenses option is no longer needed.`
  (sdkmanager sudah diganti Android CLI `android` 1.1.17123800). Tidak ada teks
  lisensi yang ditampilkan dan tidak ada berkas lisensi yang ditulis.
- Teks lisensi `android-sdk-license` (16 Januari 2019, 14 pasal) dibaca utuh dari
  manifest resmi `repository2-3.xml`. Semua paket stabil yang dipasang memakai
  lisensi ini; lisensi `android-sdk-preview-license` tidak diperlukan karena tidak
  ada paket pratinjau yang dipasang.
- Pemasangan paket (alat resmi, metrik dimatikan):
  `android --no-metrics --sdk=/opt/android-sdk sdk install platforms/android-36 build-tools/35.0.0 build-tools/36.0.0 platform-tools`
  → keempat paket terunduh dari `dl.google.com` dan terpasang. Alat itu sendiri
  menulis `/opt/android-sdk/licenses/android-sdk-license`
  (isi `24333f8a63b6825ea9c5514f83c2829b004d1fee`). Tidak ada berkas lisensi yang
  ditulis tangan.

#### 0.4 Aplikasi kosong pertama — selesai

- Berkas baru: `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties`,
  `gradle/libs.versions.toml`, Gradle wrapper 8.14.3 (`gradlew`, `gradlew.bat`,
  `gradle/wrapper/gradle-wrapper.jar`, `gradle-wrapper.properties` dengan
  `distributionSha256Sum`), `app/build.gradle.kts`, `app/proguard-rules.pro`,
  `app/src/main/AndroidManifest.xml` (`allowBackup="false"`, satu Activity),
  `MainActivity.kt` (layar "Halo" + "PAKAR"), `PAKARApp.kt`,
  `res/values/strings.xml`, `colors.xml`, `themes.xml`, dan `local.properties`
  (`sdk.dir=/opt/android-sdk`, diabaikan git).
- Wrapper dibuat dengan Gradle 8.14.3 yang sudah ada di `/opt/gradle-8.14.3`.
- Versi dipakai persis dari `plan.md` bagian 5: AGP 8.13.2, Kotlin 2.2.21,
  Compose BOM 2025.10.01 (ui 1.9.4, material3 1.4.0), Activity Compose 1.13.0.
  **Tidak ada versi yang diubah.**
- Percobaan 1 gagal bukan karena versi: Maven Central membalas
  `429 Too Many Requests` saat mengunduh `kotlin-compiler-embeddable:2.2.21`.
  Percobaan 2 (diulang dengan `--max-workers=2`) berhasil.
- Hasil: `BUILD SUCCESSFUL`, `app/build/outputs/apk/debug/app-debug.apk`
  (16.796.880 byte). `aapt2 dump badging`: `package: name='id.snr.pakar'
  versionCode='1' versionName='1.0.0'`, `targetSdkVersion:'36'`, label `PAKAR`.
- `./gradlew lintDebug` → `BUILD SUCCESSFUL`, laporan: **0 errors, 32 warnings**
  (versi lebih baru tersedia, `allowBackup` usang di Android 12+, gambar belum
  dipakai, gambar di folder `drawable` tanpa densitas).
- Perintah membangun ulang:
  ```
  cd /home/user/pakar   # atau /home/rosdi/pakar di mesin pemilik
  export JAVA_HOME=/opt/jdk ANDROID_HOME=/opt/android-sdk ANDROID_SDK_ROOT=/opt/android-sdk PATH=/opt/jdk/bin:$PATH
  ./gradlew assembleDebug --max-workers=2
  ./gradlew lintDebug --max-workers=2
  ```

#### 1.1 Versi pustaka dan berkas build — selesai

- Ditambahkan ke `gradle/libs.versions.toml` dan `app/build.gradle.kts`:
  Material Icons Extended 1.7.8, Lifecycle ViewModel Compose, Navigation Compose,
  Roborazzi 1.81.0 (+ plugin Gradle), JUnit 4.13.2, Robolectric 4.16, Compose
  `ui-test-junit4` dan `ui-test-manifest` (dari BOM).
- `testOptions.unitTests.isIncludeAndroidResources = true` untuk Robolectric.
- **Perubahan versi (satu per satu):**
  1. Percobaan dengan versi `plan.md` (lifecycle 2.11.1, navigation 2.10.2) gagal di
     `:app:checkDebugAarMetadata`: `navigation-compose-android:2.10.2`,
     `lifecycle-runtime-compose-android:2.11.1`, dan
     `lifecycle-viewmodel-compose-android:2.11.1` "requires ... compile against
     version 37 or later" dan "requires Android Gradle plugin 9.1.0 or higher".
  2. `lifecycle` 2.11.1 → **2.10.0**. Masih gagal: navigation 2.10.2 menarik
     lifecycle 2.11.0 secara transitif (pesan sama).
  3. `navigationCompose` 2.10.2 → **2.9.8**. `BUILD SUCCESSFUL`.
  Kedua versi pengganti dicek di `aar-metadata.properties`: minCompileSdk 35,
  AGP minimum 8.6.0. `plan.md` bagian 5 sudah disesuaikan.

#### 1.2 Tema — selesai

- `ui/theme/Color.kt` (palet 4.1 lengkap), `Type.kt` (ukuran 4.2; `bodyLarge`
  tinggi baris 25,6 sp = 1,6), `Shape.kt` (`PAKARShape`: kartu 20 dp, tombol 16 dp,
  chip pill; `PAKARDimens`: jarak 20/24/12/16 dp, sentuh 48 dp, tombol 52 dp),
  `Theme.kt` (`PAKARTheme`, skema terang saja, tanpa warna dinamis).
- `outline` = abu hangat (tepi kolom isian butuh kontras), `outlineVariant` =
  beige (tepi kartu).
- Rasio kontras dihitung (WCAG). Lulus ≥ 4,5:1: teks utama/sekunder di latar dan
  kartu, putih di anggur (6,19), anggur di latar (5,53). Di bawah 4,5: lihat
  `flaky.md` butir 14. Diuji otomatis di `PaletKontrasTest`.

#### 1.3 MainActivity, PAKARApp, navigasi — selesai

- `MainActivity`: `enableEdgeToEdge()`, `PAKARTheme { PAKARNavHost() }`.
- `ui/navigation/Route.kt`: 17 layar sesuai plan 4.6, dengan argumen `modulId`
  dan `pasienId`. `PAKARNavHost.kt`: semua layar terdaftar; isinya masih
  `LayarSementara`, kecuali Splash yang sementara menampilkan `KerangkaScreen`.
- `ui/screens/KerangkaScreen.kt`: layar contoh Tahap 1 (Halo, nama aplikasi,
  ilustrasi splash, kartu, dua tombol). Akan diganti Splash sungguhan di Tahap 2.
- `themes.xml`: `statusBarColor` dihapus (usang di API 35, diganti edge-to-edge).

#### 1.4 Komponen dasar — selesai

- `ui/components/`: `PAKARTopBar` (judul anggur, tombol Kembali opsional, aksi),
  `PAKARButton` dan `PAKARSecondaryButton` (lebar penuh, min 52 dp, sudut 16 dp),
  `SectionCard` (putih krem, garis beige 1 dp, sudut 20 dp, padding 16 dp),
  `IllustrationCard` (rasio mengikuti ukuran asli gambar, `ContentScale.Fit`).

#### 1.5 Ikon aplikasi — selesai

- Dibuat dengan Python/Pillow dari `drawable/pakar_app_icon.jpg` (512×512):
  `mipmap-{mdpi,hdpi,xhdpi,xxhdpi,xxxhdpi}/ic_launcher.png` (48–192 px),
  `ic_launcher_round.png` (dipotong lingkaran), `ic_launcher_foreground.png`
  (kanvas 108 dp, gambar 72 dp di tengah, latar #B91F55), dan
  `mipmap-anydpi-v26/ic_launcher.xml` + `ic_launcher_round.xml` (ikon adaptif,
  latar `@color/ic_launcher_background` = #B91F55).
- Dihapus: `drawable/ic_launcher_background.xml` dan
  `drawable/ic_launcher_foreground.xml` (ikon bawaan Android Studio).
- Manifest: `android:icon="@mipmap/ic_launcher"`,
  `android:roundIcon="@mipmap/ic_launcher_round"`. `aapt2 dump badging`:
  `icon='res/mipmap-anydpi-v26/ic_launcher.xml'`.

#### 1.6 Roborazzi — selesai

- `app/src/test/.../ui/screens/KerangkaScreenshotTest.kt` (Robolectric, mode
  grafis NATIVE, 411×891 dp xxhdpi): `KerangkaScreen` dan `LayarSementara`.
  Unit test tambahan: `PaletKontrasTest` (2), `RouteTest` (3).
- `gradle.properties`: `roborazzi.test.record=true`, sehingga
  `testDebugUnitTest` selalu menulis gambar ke `app/build/outputs/roborazzi/`.
- `src/test/resources/robolectric.properties`: `sdk=34` (alasan di `flaky.md`).
- Kendala jaringan: Maven Central membalas `429 Too Many Requests` untuk
  `nativeruntime-dist-compat-1.0.18.jar` (159 MB) dan untuk unduhan `android-all`
  oleh Robolectric. Diatasi dengan skrip init **khusus container ini, di luar repo**:
  `/root/.gradle/init.d/maven-central-gcs-mirror.gradle`, yang memakai mirror
  resmi Maven Central milik Google
  (`maven-central.storage-download.googleapis.com`). SHA-1 berkas 159 MB itu
  dicocokkan dengan checksum Maven Central (`a966cdb1...`). Tidak ada perubahan di
  repo untuk ini.
- Kesalahan saya sendiri yang sudah diperbaiki: KDoc berisi `roborazzi/*.png`
  membuka komentar bersarang Kotlin (`Unclosed comment`).
- Hasil akhir (dijalankan ulang dengan `--no-build-cache --rerun-tasks`):
  `assembleDebug testDebugUnitTest` → `BUILD SUCCESSFUL`; 7 uji, 0 gagal;
  `kerangka_screen.png` dan `layar_sementara.png` (1233×2673 px) dihasilkan dan
  sudah dilihat: palet, sudut, tombol, dan ilustrasi utuh sesuai plan.
- `./gradlew lintDebug` → `BUILD SUCCESSFUL`, **0 errors, 39 warnings**
  (versi lebih baru tersedia 8, sumber daya belum dipakai 11, bitmap di folder
  tanpa densitas 12, bentuk ikon 5, ikon monokrom 2, `allowBackup` 1).
- APK debug: 24.412.241 byte.
- Perintah membangun ulang:
  ```
  export JAVA_HOME=/opt/jdk ANDROID_HOME=/opt/android-sdk ANDROID_SDK_ROOT=/opt/android-sdk PATH=/opt/jdk/bin:$PATH
  ./gradlew assembleDebug lintDebug testDebugUnitTest --max-workers=2
  # gambar: app/build/outputs/roborazzi/*.png
  ```

Berhenti di sini sesuai perintah: Tahap 2 belum dimulai.

### 2026-12-11 — Tahap 1B: revisi desain premium (permintaan pemilik)

Pemilik meminta tampilan, tata letak, dan animasi dibuat lebih mewah dan halus
secara bertahap, dan mengizinkan `plan.md` direvisi. Pekerjaan Tahap 0–1 sudah
dikomit dan di-push ke `opencode` (`a43f394`) atas izin pemilik.

#### 1B.1 Revisi panduan desain — selesai

- `plan.md` bagian 4: baru 4.0 (arah desain dan hal yang dihindari), warna turunan
  di 4.1 (gradasi anggur, latar berkabut, bayangan anggur), 4.2 tipografi baru
  (Fraunces + Plus Jakarta Sans), bayangan dan sudut hero di 4.3, tabel komponen
  4.4 dengan kolom "rasa premium", keadaan memuat memakai shimmer (4.7), 4.9 gerak
  dan animasi (token durasi/easing/pegas, aturan kurangi gerak), 4.10 daftar
  periksa premium per layar.
- Tinggi tombol utama 52 → 56 dp. Bagian 2 (struktur), 5 (font), dan 6 (Tahap 1B,
  langkah 7.5) disesuaikan. Bagian 1 (keputusan pemilik) dan palet asli tidak diubah.

#### 1B.2 Tipografi — selesai

- Font TTF statis dari Google Fonts (`fonts.googleapis.com/css2`, berkas di
  `fonts.gstatic.com`; `github.com/google/fonts` terblokir dari container ini):
  `res/font/fraunces_semibold.ttf` (v1.000) dan `plus_jakarta_sans_{regular,medium,
  semibold,bold}.ttf` (v2.071), masing-masing ±64–72 KB, memuat huruf Latin termasuk
  `é` dan tanda kutip lengkung.
- Hak cipta dibaca dari tabel `name` font: "Copyright 2020 The Fraunces Project
  Authors" dan "Copyright 2020 The Plus Jakarta Sans Project Authors", lisensi SIL
  OFL 1.1, tanpa Reserved Font Name. Teks lisensi lengkap (dari paket npm
  `@fontsource/*`) disertakan di `app/src/main/assets/licenses/OFL-*.txt` agar ikut
  dalam APK, sesuai syarat OFL.
- `Type.kt` ditulis ulang: skala 4.2, judul serif dengan jarak huruf −0,2 sp,
  `LineHeightStyle` seimbang, `AngkaTabular` (`tnum`) untuk skor/statistik.
- Diperiksa di tangkapan layar Roborazzi: kedua font tampil.

#### 1B.3 Token premium — selesai

- `Color.kt`: `GradasiAnggur` (#B91F55 → #8E173F diagonal), `GradasiNonaktif`,
  `BayanganKartu` (anggur tua 10 %), `BayanganTombol` (18 %), `KilauTepi`,
  `SemburatLatar`. Palet asli tidak diubah.
- `Shape.kt`: `PAKARShape.Hero` 28 dp, `PAKARElevation` (kartu 10/4 dp, tombol
  12/4 dp), `TinggiTombol` 56 dp.
- `Motion.kt` (baru): durasi 150/300/450/700 ms, easing tegas-melambat,
  tegas-mempercepat, standar, pegas tekan, jeda berurutan 60 ms (maks 6),
  `LocalKurangiGerak` dan `kurangiGerakAktif()` yang membaca
  `Settings.Global.ANIMATOR_DURATION_SCALE`. `PAKARTheme(kurangiGerak = ...)`
  menyediakannya ke seluruh layar. Diuji `KurangiGerakTest` (2 uji).

#### 1B.4 Komponen premium — selesai

- `Gerak.kt`: `Modifier.tekanPegas` (mengecil 2–3 % dengan pegas) dan
  `Modifier.munculBerurutan(urutan)` (pudar + naik 16 dp, hanya saat pertama tampil,
  disimpan dengan `rememberSaveable`, mati bila kurangi gerak).
- `PAKARBackground`: krem dengan semburat merah muda kanan atas dan terakota samar.
- `PAKARTopBar` ditulis ulang tanpa `TopAppBar` Material: judul serif, tombol
  kembali bundar, transparan → krem pekat + garis tipis saat `terguling`.
- `PAKARButton`: gradasi anggur, bayangan anggur, tekan-pegas, ripple putih,
  `getar` (haptic `Confirm`), `memuat` (indikator kecil, pudar-silang).
  `PAKARSecondaryButton`: tepi anggur 1,5 dp, latar merah muda saat ditekan.
- `SectionCard`: permukaan melayang dengan tepi berkilau, `overline`, opsional bisa
  ditekan (bayangan turun 10 → 4 dp). `HeroCard` (baru): gradasi, sudut 28 dp, pola
  lingkaran. `IllustrationCard`: latar dari warna sudut gambar, muncul pudar +
  membesar 0,96 → 1. `InfoNote` (baru): garis aksen dan ikon dalam lingkaran.

#### 1B.5 Transisi layar — selesai

- `PAKARNavHost`: maju = geser 8 % dari kanan + pudar masuk, layar lama geser 4 %
  ke kiri + pudar keluar; kembali = kebalikannya (`TransisiLayar`). Tanpa transisi
  bila kurangi gerak aktif.

#### 1B.6 Layar contoh dan pemeriksaan — selesai

- `KerangkaScreen` memakai latar, bilah atas, kartu sorotan, ilustrasi, kartu,
  catatan, dan tombol, semuanya muncul berurutan. `LayarSementara` memakai komponen
  yang sama.
- `KerangkaScreenshotTest` (5): normal 411×891 dp, layar kecil 360×640 dp, font
  besar (skala 1,3), layar sementara, dan lembar keadaan komponen (tombol aktif,
  memuat, nonaktif, kartu, catatan). Semua gambar diperiksa: tidak ada teks
  terpotong, teks font besar membungkus dengan benar, keadaan nonaktif terbaca.
- Hasil: `assembleDebug` dan `testDebugUnitTest` → `BUILD SUCCESSFUL`, 12 uji,
  0 gagal; `lintDebug` → 0 errors, 39 warnings (kategori sama seperti Tahap 1,
  tidak ada peringatan baru dari kode). APK debug 24.889.581 byte.
- Perintah:
  ```
  export JAVA_HOME=/opt/jdk ANDROID_HOME=/opt/android-sdk ANDROID_SDK_ROOT=/opt/android-sdk PATH=/opt/jdk/bin:$PATH
  ./gradlew assembleDebug lintDebug testDebugUnitTest --max-workers=2
  # gambar: app/build/outputs/roborazzi/
  ```

### 2026-12-11 — Tahap 2: Akun (dengan desain premium)

Permintaan pemilik sebelum mulai: teks "Halo" di layar contoh dihapus (sudah; layar
contoh itu kemudian diganti Splash sungguhan). Logo UMPKU
(`drawable/logo_umpku_official.png`) dipasang di Splash (atas) dan di bawah layar Masuk.

Akses Supabase sesi ini **hanya membaca** (tidak ada penulisan ke database maupun
pengaturan): daftar kunci API (untuk mengisi kunci anon ke `local.properties`, yang
diabaikan git), `GET /auth/v1/settings`, dan `GET /v1/projects/.../config/auth`.
Token akses pemilik tidak ditulis ke berkas mana pun.

#### 2.1 Klien Supabase — selesai

- Pustaka: Ktor 3.6.2 (`core`, `android`, `content-negotiation`,
  `serialization-kotlinx-json`; `mock` untuk uji), kotlinx-serialization, DataStore
  Preferences 1.3.0, plugin `kotlin.plugin.serialization` 2.2.21.
- **Perubahan versi:** percobaan 1 dengan kotlinx-serialization 1.13.0 gagal di
  `compileDebugKotlin`: "Class 'kotlin.Unit' was compiled with an incompatible version
  of Kotlin. The actual metadata version is 2.4.0, but the compiler version 2.2.0 can
  read versions up to 2.3.0" (1.13.0 menarik kotlin-stdlib 2.4.10). Diganti
  **1.11.0** (dibangun dengan Kotlin 2.3.20, versi yang juga dipakai Ktor 3.6.2).
  Percobaan 2 berhasil. kotlin-stdlib terangkat ke 2.3.21 oleh Ktor; masih terbaca.
- `ktor-client-auth` tidak dipakai: penyegaran token ditangani di repository.
- `app/build.gradle.kts`: `BuildConfig.SUPABASE_URL` dan `SUPABASE_ANON_KEY` dari
  `local.properties` (`supabase.url`, `supabase.anonKey`). Tanpa nilai itu aplikasi
  tetap terbangun dan menampilkan "Aplikasi belum terhubung ke server".
- `data/remote/`: `SupabaseConfig`, `SupabaseClient` (JSON, batas waktu 15/30 dtk,
  header `apikey`), `AuthApi` (signup, token password/refresh, logout, recover),
  `RestApi` (ambil/buat profil), `Dto.kt`. Izin `INTERNET` ditambahkan ke manifest.

#### 2.2 SessionManager — selesai

- `data/session/SessionManager.kt`: DataStore `sesi_pakar` berisi access/refresh
  token, waktu kedaluwarsa, id, email, nama, peran, status panduan. Antarmuka
  `PenyimpananSesi` dengan versi memori untuk uji. Kata sandi tidak disimpan.

#### 2.3 Layar Login, Register, ForgotPassword — selesai

- Komponen premium baru: `PAKARTextField` (label di atas, ikon dalam ubin, tepi
  anggur 2 dp saat fokus, galat bergeser masuk, tampil/sembunyi sandi, isi otomatis),
  `PAKARTextButton`, `KotakCentang` (gradasi + centang berpegas + getar),
  `BannerGalat` (dibacakan pembaca layar).
- `ui/screens/auth/`: `SplashScreen` (logo UMPKU, ilustrasi, nama aplikasi, titik
  memuat, galat + Coba lagi), `LoginScreen`, `RegisterScreen` (teks persetujuan
  disalin persis dari PROJECT.md 7 ke `domain/TeksPersetujuan.kt`, tombol Daftar
  nonaktif sampai dicentang), `ForgotPasswordScreen` (form → "Cek emailmu"). Setiap
  layar: ViewModel di berkas yang sama, konten tanpa status untuk pratinjau/uji.
- `domain/ValidasiAkun.kt`: nama 1–80, email, kata sandi minimal 6 (sama dengan server).

#### 2.4 AuthRepository — selesai

- Daftar → `/signup` (dengan `full_name` dan `consent_given_at` di user_metadata
  sebagai cadangan) → simpan sesi → buat baris `profiles` (`id`, `full_name`,
  `consent_given_at`; `role` tidak pernah dikirim). 409 = baris sudah ada → dibaca.
- Masuk → baca profil; bila belum ada, dibuat dari user_metadata (hanya bila ada
  waktu persetujuan; kalau tidak, ditolak "data akun belum lengkap").
- Token disegarkan bila sisa < 60 dtk atau saat 401; refresh ditolak → sesi dihapus.
- Keluar selalu menghapus sesi di HP walau tanpa koneksi.
- Galat dipetakan ke pesan Indonesia (`GalatAkun`): sandi salah, email terdaftar,
  terlalu banyak percobaan, tanpa koneksi, sesi berakhir, server.
- `AuthRepositoryTest` (11 uji, MockEngine, tanpa server sungguhan).

#### 2.5 Pengarahan — kode selesai, menunggu uji HP

- `PAKARNavHost`: Splash memeriksa sesi → Login / Panduan (pasien belum
  `onboarding_completed`) / Beranda / Dashboard admin; setelah masuk, daftar, atau
  keluar, tumpukan layar dibersihkan (`bukaBersih`). Layar Panduan, Beranda, dan
  Dashboard masih `LayarAkunSementara` (nama, email, peran, tombol Keluar sementara).
- `SplashViewModelTest` (4) dan `TujuanSetelahMasukTest` (3).
- **Belum dicentang** di `plan.md`: syarat selesai (daftar lalu masuk di HP, baris
  muncul di `profiles`) hanya bisa dibuktikan pemilik; saya tidak menulis ke database.

#### Hasil

- `assembleDebug` → `BUILD SUCCESSFUL`. `lintDebug` → 0 errors, 39 warnings
  (versi lebih baru tersedia, sumber daya belum dipakai, ikon, `allowBackup`).
- `testDebugUnitTest` → 40 uji, 0 gagal. Roborazzi: 12 gambar `akun_*.png` dan
  `komponen_akun.png`, semua diperiksa (normal, layar kecil, font 1,3, galat, memuat).
- Perintah:
  ```
  # local.properties: sdk.dir, supabase.url, supabase.anonKey
  export JAVA_HOME=/opt/jdk ANDROID_HOME=/opt/android-sdk ANDROID_SDK_ROOT=/opt/android-sdk PATH=/opt/jdk/bin:$PATH
  ./gradlew assembleDebug lintDebug testDebugUnitTest --max-workers=2
  ```

### 2026-12-11 — Tahap 3: Materi (dengan desain premium)

Keputusan pemilik di awal tahap: **"Lupa kata sandi" disembunyikan.** Tautannya di
layar Masuk diganti catatan "Lupa kata sandi? Hubungi peneliti untuk mengatur ulang.";
layar dan kodenya tetap ada tetapi tidak terjangkau (bisa diaktifkan lagi bila SMTP
dan halaman atur-ulang disiapkan). Dicatat di `plan.md` bagian 1 dan 4.6.

Permintaan pemilik "generate gambar kalau ada yang kurang pas": di sesi ini tidak
tersedia alat pembuat gambar raster, jadi tidak ada gambar baru yang dibuat. Ilustrasi
yang kurang pas dan usulan prompt untuk membuatnya dicatat di `flaky.md` butir 29.

#### 3.1 Materi.kt — selesai

- `domain/Materi.kt`: model `Modul` → `Bagian` → `Blok` (paragraf, daftar, langkah,
  kartu, catatan ⓘ, ilustrasi, sumber). Isi 4 modul disalin kata per kata dari
  `docs/revisi_materi.txt`, termasuk salah ketik di dokumen (tidak diperbaiki; daftar di
  `flaky.md` butir 28). Pengolahan bentuk saja dicatat di butir 26.
- Pemetaan ilustrasi: modul 1 `img_medical_anatomy`; modul 2 `img_clay_kenali_kondisi`
  dan `img_clay_sadari` (bagian SADARI); modul 3 `img_care_consultation`; modul 4
  `img_clay_lifestyle_nutrition` (sampul + pola makan), `_activity`, `_stress`, `_rest`.
- `TataCara` dan `SumberDanCatatan` (teks "Sumber & catatan" versi revisi) di berkas
  yang sama.
- `MateriTest` (4 uji) memeriksa bahwa **setiap** teks materi, tata cara, catatan, dan
  soal ada di dokumen sumber (mengabaikan spasi dan huruf besar-kecil). Dicoba negatif:
  mengganti "tingan" menjadi "ringan" membuat pembandingan gagal.

#### 3.2 BankSoal.kt — selesai

- 14 pernyataan persis dari tabel dokumen; kunci Benar untuk 1, 3, 4, 5, 6, 7, 8, 10, 11,
  13, 14 dan Salah untuk 2, 9, 12; "Sumber soal: diadaptasi dari Sugiharto (2014)."
  Diuji di `MateriTest`.

#### 3.3 Layar Guide dan Home — selesai

- Panduan: ilustrasi `img_guide_support`, "Tata Cara Penggunaan", langkah bernomor,
  tombol "Lanjut ke Beranda" yang mengisi `profiles.onboarding_completed = true`
  (PATCH, hanya kolom itu) lalu ke Beranda; panduan tidak tampil lagi.
- Beranda: logo UMPKU, "Halo, {nama lengkap}", "Selamat datang di PAKAR.", kartu
  sorotan progres materi, tata cara dengan tombol "Mulai Belajar" di bawahnya (membuka
  materi pertama yang belum selesai), pilihan materi, kartu "Sumber & catatan".
- Navigasi bawah pasien melayang (Beranda, Materi, Kuis, Profil) dengan penanda kapsul
  berpegas dan tirai krem; pindah tab memakai pudar-silang. Kuis masih layar sementara
  (Tahap 4); Profil masih layar akun sementara dengan tombol Keluar (Tahap 5).

#### 3.4 MaterialList, MaterialDetail, pop-up — selesai

- Daftar Materi: kartu progres (bilah gradasi bergerak naik), 4 kartu modul besar
  dengan ilustrasi utuh dan chip "Selesai dibaca"/"Belum dibaca" (kilau saat memuat,
  galat + "Coba lagi").
- Detail Materi: sampul, judul serif, bagian-bagian dengan komponen premium (kartu
  bernomor, butir berpoin, langkah SADARI bergaris waktu, catatan ⓘ, sumber miring).
- Pop-up "Materi sudah selesai dibaca" berupa lembar bawah dengan centang yang
  tergambar; muncul otomatis sekali saat pasien menggulir sampai akhir (bila belum
  selesai). Modul baru tercatat setelah tombol "Tandai selesai" ditekan. Setelah
  tersimpan: "Lanjut ke Materi n" / "Kerjakan kuis" (modul 4) atau kembali ke daftar.

#### 3.5 LearningRepository — kode selesai, menunggu uji HP

- `GET learning_progress?user_id=eq.<id>` dan `POST learning_progress`
  (`{"user_id","module_id"}`; `completed_at` diisi server). 409 (sudah ada) dianggap
  berhasil. Cache progres dibersihkan saat keluar.
- `LearningRepositoryTest` (5 uji, MockEngine). Tidak ada penulisan ke database
  sungguhan.

#### Hasil

- `assembleDebug`, `testDebugUnitTest`, `lintDebug` → `BUILD SUCCESSFUL`.
  63 uji, 0 gagal. Lint: 0 errors, 31 warnings (versi lebih baru, ikon, bitmap di
  folder tanpa densitas, `allowBackup`); peringatan "sumber daya tidak dipakai" hilang
  karena semua ilustrasi kini dipakai.
- Roborazzi: 14 gambar `materi_*.png` diperiksa (Panduan, Beranda biasa/penuh/font
  1,3, Daftar Materi biasa/galat di layar kecil, keempat modul penuh, modul 2 font 1,3,
  pop-up siap/galat/tersimpan). Perbaikan dari pemeriksaan: navigasi bawah dibuat
  pekat dengan tirai krem (sebelumnya teks tembus samar); teks kartu progres saat galat.

### 2026-12-12 — Tahap 4: Kuis (dengan desain premium)

Lingkungan dicek ulang di awal sesi: branch `opencode` bersih di `ddd02bc`, JDK 17,
Android SDK, skrip mirror, dan `local.properties` masih ada.

#### 4.1 SkorKuis.kt — selesai

- `domain/SkorKuis.kt` (Kotlin murni): `skor(benar) = (benar × 100 + 7) ÷ 14` (bilangan
  bulat, sama dengan `round(correct_count * 100.0 / 14)` di database), `kategori(skor)`
  Baik ≥ 76 / Cukup 56–75 / Kurang < 56, dan `nilai(jawaban)` memakai kunci di
  `BankSoal`. Jawaban wajib lengkap 14.

#### 4.2 SkorKuisTest — selesai

- 8 uji sesuai daftar plan: 0 benar (0, Kurang), 11 (79, Baik), 8 (57, Cukup), 7 (50,
  Kurang), batas 55/56/75/76, seluruh 0–14 dibandingkan dengan rumus pembulatan
  Postgres dan tabel harapan, penilaian memakai kunci (semua "Benar" = 11 benar),
  jawaban tidak lengkap ditolak.

#### 4.3 Layar Quiz, QuizResult, QuizHistory — selesai

- Komponen baru: `BenarSalahPill` (pilihan terisi gradasi dengan centang berpegas dan
  getar; kunci tidak ditampilkan), `ProgressRing` (busur gradasi bergerak),
  `ChipKategori` (Baik hijau, Cukup kuning madu dengan latar turunan `LatarCukup`
  #F8ECD6, Kurang anggur), `KeadaanKosong`, `TombolAksiBundar`.
- Kuis: judul "Kuis Kanker Payudara", "Tombol jawaban: Benar atau Salah.", catatan
  "Kerjakan setelah membaca keempat modul." beserta jumlah materi selesai, pita progres
  "x/14 terjawab" yang menempel saat digulir, 14 kartu pernyataan, tombol Selesai aktif
  hanya bila semua terjawab, sumber soal Sugiharto (2014), tombol Riwayat di bilah atas.
- Hasil: skor berhitung naik di dalam lingkar, chip kategori, rincian jumlah benar/salah,
  rumus "Skor = (jumlah jawaban benar ÷ 14) × 100 = (n ÷ 14) × 100 = x%", daftar kategori
  bergaya kotak centang seperti formulir di dokumen, catatan "bukan alat diagnosis".
- Riwayat: tanggal (zona waktu HP), skor, kategori, jumlah benar; pengerjaan pertama
  diberi label "Pengerjaan pertama". Keadaan memuat (kilau), galat + Coba lagi, kosong.

#### 4.4 Kirim dan baca hasil kuis — kode selesai, menunggu uji HP

- `POST quiz_attempts` berisi `id` (UUID dibuat di HP), `user_id`, `correct_count`,
  `wrong_count`, `score_percent`, `category`, `answers`, `completed_at` (waktu HP, UTC).
  `answers` = 14 objek `{"item", "answer": "Benar"/"Salah", "correct"}`.
- Pengiriman ulang setelah gagal memakai id yang sama; 409 dianggap sudah tersimpan,
  jadi satu pengerjaan tidak tercatat dua kali (diuji `QuizViewModelTest`).
- `GET quiz_attempts?user_id=eq.<id>&order=completed_at.desc` untuk riwayat.
- Uji: `KuisRepositoryTest` (4, termasuk isi baris lolos pemeriksaan database),
  `FormattersTest` (3, pembaca waktu ISO Supabase), `QuizViewModelTest` (1).

#### Perbaikan kehalusan gerak

- Lint menandai pembacaan posisi gulir di dalam komposisi dan `offset` tanpa lambda
  (layar digambar ulang di setiap piksel guliran). Diperbaiki dengan `derivedStateOf`
  (fungsi bantu `ScrollState.tergulirLebihDari`) di semua layar, dan
  `Modifier.offset { }` pada penanda navigasi bawah.

#### Hasil

- `assembleDebug`, `testDebugUnitTest`, `lintDebug` → `BUILD SUCCESSFUL`. 91 uji,
  0 gagal. Lint: 0 errors, 30 warnings (versi lebih baru, ikon, bitmap tanpa densitas,
  `allowBackup`; tidak ada peringatan dari kode).
- Roborazzi: 12 gambar `kuis_*.png` diperiksa (kuis awal, sebagian, lengkap + galat,
  layar kecil font 1,3, hasil Baik/Cukup/Kurang font 1,3, hasil tidak tersedia,
  riwayat, kosong, memuat, galat).

### 2026-12-12 — Tahap 5: Profil dan progress (dengan desain premium)

#### 5.1 Layar Progress — selesai

- `domain/Progres.kt`: 5 bagian dari dokumen revisi (4 materi + Kuis); materi selesai
  bila ditandai di pop-up, kuis selesai bila sudah dikerjakan sekali; persen keseluruhan
  dibulatkan, persen tiap bagian 0 atau 100. `ProgresTest` (4 uji); `MateriTest`
  memastikan nama kelima bagian sama dengan dokumen.
- Layar: kartu sorotan dengan lingkar progres ("x dari 5 sudah selesai"), daftar tiap
  bagian dengan bilah dan chip Selesai/Belum, catatan cara penghitungan. Keadaan memuat
  (kilau) dan galat + Coba lagi. Data dari `learning_progress` dan `quiz_attempts`.

#### 5.2 Layar Profile, About, Sources — selesai

- Profil: data diri (avatar inisial bergradasi, nama, email, peran), "Riwayat
  pembelajaran" (Progress, Riwayat kuis, Ekspor PDF), "Bantuan" (tata cara yang bisa
  dibuka-tutup, kontak peneliti), "Tentang" (Tentang aplikasi, Sumber), tombol Keluar.
  Komponen baru `BarisMenu`, `AvatarInisial`.
- Tentang: ikon, nama, versi (`BuildConfig.VERSION_NAME`), tujuan aplikasi (disalin dari
  teks persetujuan), isi aplikasi, "PAKAR adalah media edukasi, bukan alat diagnosis.",
  teks "Sumber & catatan" sebagai disclaimer, pemegang hak cipta, lisensi huruf, logo.
- Sumber: teks "Sumber & catatan" dan 8 rujukan persis dari dokumen (`domain/Sumber.kt`,
  dijaga `MateriTest`).

#### 5.3 Ekspor PDF hasil kuis — kode selesai, menunggu uji HP

- `util/PdfExporter.kt` dengan `PdfDocument` bawaan: A4, pita kepala bergradasi anggur,
  logo UMPKU, data diri, ringkasan pengerjaan pertama, tabel semua pengerjaan (pindah
  halaman bila panjang), rumus, sumber soal, disclaimer, nomor halaman. Huruf PAKAR
  (Fraunces, Plus Jakarta Sans). Berkas di `cache/ekspor/`, dibagikan lewat
  `FileProvider` (`${applicationId}.berkas`, hanya folder `ekspor/`) dan share sheet.
- `PdfExporterTest`: pembagian halaman diuji; halaman pertama digambar ke gambar
  `pdf_hasil_kuis_halaman1.png` dan diperiksa (perbaikan: kolom tanggal digeser karena
  "1 (pertama)" menempel). Penulisan `PdfDocument` gagal di Robolectric ("document is
  closed!", dokumen native tidak dibuat di JVM), sehingga berkas PDF sungguhan belum teruji.

#### 5.4 Tombol Keluar — selesai

- Lembar konfirmasi (bukan AlertDialog) dengan teks dari persetujuan: "Keluar hanya
  mengakhiri sesi di HP. Data yang sudah terkirim tetap tersimpan." Keluar memanggil
  `/auth/v1/logout` bila bisa, selalu menghapus sesi dan cache progres di HP, lalu ke
  Masuk dengan tumpukan layar dibersihkan. Data di server tidak dihapus (diuji di
  `AuthRepositoryTest.keluarSelaluMenghapusSesiMeskiTanpaKoneksi`).

#### Hasil

- `assembleDebug`, `testDebugUnitTest`, `lintDebug` → `BUILD SUCCESSFUL`. 109 uji,
  0 gagal. Lint: 0 errors, 30 warnings (tidak ada dari kode; dua peringatan baru
  `ModifierParameter` dan `UseKtx` sudah diperbaiki).
- Roborazzi: 9 gambar `profil_*.png` dan halaman PDF diperiksa (Profil penuh, galat
  ekspor, layar kecil font 1,3 saat mengekspor, Progress, Progress font 1,3, memuat,
  Tentang, Sumber, konfirmasi Keluar).

### 2026-12-12 — Tata cara 4 langkah dan Tahap 6: Dashboard admin

#### Keputusan pemilik: tata cara 4 langkah

- Langkah ke-4 "Pantau progress — Lihat materi dan kuis yang sudah kamu selesaikan di menu
  Profil." ditambahkan ke `TataCara` (tampil di Panduan, Beranda, dan Bantuan).
- `docs/revisi_materi.txt` **tidak** diubah (salinan dokumen tervalidasi). Tambahan dicatat
  di `plan.md` bagian 1 dan sebagai satu-satunya pengecualian tertulis di `MateriTest`,
  yang juga memastikan jumlah langkah = 4.

#### 6.1 AdminRepository — selesai

- Membaca `admin_overview`, `admin_module_progress`, `admin_patients` (bersamaan) dan, untuk
  detail, `admin_patients?id=eq`, `learning_progress?user_id=eq`,
  `quiz_attempts?user_id=eq&order=completed_at.asc,created_at.asc` (pertama dulu, sama
  dengan urutan "pengerjaan pertama" di view).
- Bila view kosong untuk detail (akun bukan admin atau pasien tidak ada): pesan "Data pasien
  tidak ditemukan atau akun ini bukan admin."
- `AdminRepositoryTest` (4 uji, MockEngine).

#### 6.2 AdminDashboard — selesai

- Kartu sorotan jumlah pasien (angka berhitung naik), 4 `StatTile` (sudah kuis, mengulang,
  rata-rata skor pertama dengan 1 desimal, belum kuis; tinggi ubin disamakan), sebaran
  kategori pengerjaan pertama (`BilahBertumpuk`), modul diselesaikan, tombol Ekspor CSV,
  daftar pasien dengan `KolomCari` dan `DeretChipFilter` (Semua, Belum kuis, Baik, Cukup,
  Kurang, Mengulang), tarik-untuk-muat-ulang, tombol Keluar (lembar konfirmasi).
- Keadaan memuat (kilau), galat + Coba lagi, belum ada pasien, tidak ada yang cocok.
- `SaringPasienTest` (3 uji).

#### 6.3 AdminPatientDetail — selesai

- Data pasien (terdaftar, waktu persetujuan, panduan, modul, jumlah kuis), progres tiap
  modul dengan waktu selesai, semua pengerjaan kuis (pertama ditandai "untuk analisis"),
  tiap pengerjaan bisa dibuka untuk melihat 14 jawaban, kunci, dan tanda sesuai/tidak.

#### 6.4 CsvExporter — kode selesai, menunggu uji HP

- Satu baris per pasien: id, nama, tanggal daftar, waktu persetujuan, panduan, modul
  selesai, jumlah kuis, skor/kategori/waktu pertama dan terakhir, zona waktu. UTF-8 dengan
  BOM, koma, CRLF, kutip RFC 4180, dan pencegahan formula injection (awalan `'` untuk nilai
  yang diawali = + - @). Dibagikan lewat FileProvider yang sama dengan PDF.
- `CsvExporterTest` (3 uji).
- Lint sempat menemukan **1 error** `ByteOrderMark`: karakter BOM tertulis langsung di
  kode sumber. Diganti konstanta escape `'\uFEFF'` (juga di berkas uji).

#### Pembersihan

- Semua 17 layar di `plan.md` 4.6 kini punya layar sungguhan; `LayarSementara`,
  `LayarAkunSementara`, dan uji tangkapan layarnya dihapus.

#### Hasil

- `assembleDebug`, `testDebugUnitTest`, `lintDebug` → `BUILD SUCCESSFUL`. 128 uji,
  0 gagal. Lint: 0 errors, 30 warnings (tidak ada dari kode).
- Roborazzi: 10 gambar `admin_*.png` diperiksa (dashboard penuh/atas/disaring/memuat/
  galat/kosong/layar kecil font 1,3, detail penuh dengan jawaban, detail belum kuis,
  detail memuat).

### 2026-12-12 — Tahap 7: Penyempurnaan

#### 7.1 Tangkapan layar seluruh layar — selesai

- `ui/audit/AuditLayarTest`: satu komposisi berganti ke 25 tampilan (17 layar + keadaan
  galat, pop-up, lembar Keluar) dengan data terburuk (nama 4 kata, email panjang, pesan
  galat). Setiap tampilan diperiksa otomatis dan uji GAGAL bila ada:
  1. teks dipotong "…", lebih lebar, atau lebih tinggi dari wadahnya;
  2. elemen keluar layar ke samping (kecuali di deret yang bisa digeser);
  3. elemen yang bisa ditekan di bawah 48 × 48 dp.
- Uji negatif `auditMendeteksiMasalahSungguhan`: teks yang sengaja dipotong dan tombol
  30 dp benar terdeteksi, jadi hasil "0 masalah" bermakna.
- Catatan jujur: percobaan pertama memakai `hasVisualOverflow` dan menghasilkan ratusan
  laporan palsu (paragraf teks yang lebarnya mengikuti isi selalu ditata selebar batas).
  Diganti pengukuran per baris. Percobaan pertama juga tertinggal satu layar karena
  pergantian layar belum diterapkan; diperbaiki dengan `Snapshot.withMutableSnapshot`.

#### 7.2 Perbaikan tampilan — selesai

Dari audit dan pemeriksaan:
- Tombol tampilkan/sembunyikan kata sandi dan tombol hapus pencarian 40 → 48 dp.
- Tautan teks ("Batal", "Masuk", "Daftar") lebar minimum 48 dp.
- Chip filter admin 40 → 48 dp.
- Judul bilah atas Detail pasien: nama panjang terpotong "…" → judul "Detail pasien",
  nama lengkap utuh di kartu data.
- Beranda: bila progres gagal dimuat, kini tampil "Progres belum bisa dimuat", banner galat
  dan "Coba lagi" (sebelumnya kilau memuat berputar terus). Detail Materi dan Daftar Materi:
  status modul disembunyikan bila tidak diketahui (sebelumnya kilau terus / "Belum dibaca"
  yang belum tentu benar).
- Ikon status bar dan navigasi selalu gelap (`SystemBarStyle.light`), karena latar PAKAR
  selalu krem; sebelumnya di HP mode gelap ikon bisa putih di atas krem.
- Tablet: isi layar di tengah dengan lebar maksimum 640 dp (`PAKARBackground`,
  navigasi bawah); HP tidak terpengaruh.

#### 7.3 Dua ukuran layar dan font besar — selesai

- Audit dijalankan pada: 411×891 dp, 360×640 dp, 360×640 dp font 1,3, tablet 800×1280 dp,
  dan 360×7000 dp font 1,3 (agar semua isi daftar ikut terbentuk). Hasil: **0 masalah di
  kelima konfigurasi**. 100 tangkapan layar di `app/build/outputs/roborazzi/audit/`
  diperiksa lewat lembar kontak: teks panjang membungkus, nama 3 baris utuh, isian panjang
  bergulir di dalam kolom, tablet rapi di tengah.

#### 7.4 Semua keadaan di 4.7 — selesai

| Layar | Memuat | Gagal / tanpa koneksi | Kosong | Berhasil |
|---|---|---|---|---|
| Splash | titik berdenyut | pesan + Coba lagi | – | lanjut ke layar tujuan |
| Masuk / Daftar | tombol memuat | banner galat (pesan koneksi terpisah) | – | pindah layar |
| Panduan | tombol memuat | banner galat | – | ke Beranda |
| Beranda | kilau di chip | banner + Coba lagi (diperbaiki) | – | – |
| Daftar / Detail Materi | kilau | banner + Coba lagi / status disembunyikan | – | pop-up "Tersimpan" |
| Kuis / Hasil / Riwayat | tombol memuat / kilau | banner + Coba lagi | hasil/riwayat kosong | ke layar Hasil |
| Progress | kilau | banner + Coba lagi | – | – |
| Profil (ekspor PDF) | indikator di baris | banner galat | belum ada kuis | share sheet |
| Dashboard / Detail admin | kilau | banner + Coba lagi | belum ada pasien / tidak cocok | share sheet CSV |

- Pesan berhasil memakai perubahan di layar itu sendiri (pop-up tersimpan, pindah ke layar
  hasil, share sheet), jadi Snackbar belum diperlukan.

#### 7.5 Audit premium — sebagian (menunggu HP)

- Daftar periksa 4.10: komponen PAKAR di semua layar, judul serif, isi muncul berurutan,
  umpan balik tekan, keadaan 4.7, tangkapan layar 3 ukuran — terpenuhi.
- "Hapus animasi": `KurangiGerakLayarTest` (5 uji) membandingkan gambar frame pertama dan
  setelah 3 detik secara piksel: identik bila kurangi gerak menyala (Beranda, Detail
  Materi, Hasil Kuis, Dashboard admin), berbeda bila animasi normal (pembanding). Catatan:
  `captureToImage` Compose macet di Robolectric, jadi dipakai perekaman Roborazzi.
- Kehalusan gerak (tanpa patah-patah), getar, dan bayangan hanya bisa dinilai di HP.

#### Hasil

- `assembleDebug`, `testDebugUnitTest`, `lintDebug` → `BUILD SUCCESSFUL`. 139 uji, 0 gagal.
  Lint: 0 errors, 30 warnings (tidak ada dari kode). APK debug 28.265.298 byte.

### 2026-12-12 — Tahap 8: Rilis dan serah terima

#### 8.1 Konfigurasi tanda tangan — konfigurasi selesai (keystore oleh pemilik)

- `app/build.gradle.kts`: `signingConfigs.release` dibaca dari variabel lingkungan
  (`PAKAR_KEYSTORE_FILE`, `PAKAR_KEYSTORE_PASSWORD`, `PAKAR_KEY_ALIAS`, `PAKAR_KEY_PASSWORD`)
  atau `keystore.properties` di akar repo (diabaikan git, sama seperti `*.jks`). Tanpa
  keystore, build rilis menghasilkan APK tanpa tanda tangan.
- `docs/RILIS.md`: membuat keystore (`keytool` atau Android Studio), menyimpan dan
  mencadangkannya, membangun, memeriksa dengan `apksigner`, memasang, pembaruan versi.
- Diuji dengan keystore **sekali pakai** di folder sementara (CN "UJI SEKALI PAKAI BUKAN
  RILIS", berlaku 1 hari): `assembleRelease` → `app-release.apk` terverifikasi
  `apksigner`. Keystore uji dan APK-nya langsung dihapus; tidak ada keystore di repo.

#### 8.2 Build rilis — sebagian

- `assembleRelease` dengan R8 (`isMinifyEnabled`, `isShrinkResources`) berhasil tanpa
  kelas hilang; APK rilis ±8,0 MB (debug ±28 MB).
- APK rilis diperiksa: `debuggable` tidak ada, `allowBackup=false`,
  `usesCleartextTraffic=false`, `dataExtractionRules` terpasang.
- Baru: `res/xml/data_extraction_rules.xml` dan `backup_rules.xml` (sesi/token tidak ikut
  cadangan cloud maupun pindah perangkat). Peringatan lint `DataExtractionRules` hilang.
- Belum bisa: build bertanda tangan keystore pemilik dan uji di HP. Perilaku R8 saat
  berjalan (serialisasi, Ktor) hanya bisa dibuktikan di HP.

#### 8.3 Daftar periksa uji manual — selesai

- `docs/UJI_MANUAL.md`: 8 kelompok (pemasangan, akun, beranda/materi, kuis, profil,
  dashboard admin dan pembatas akses, tampilan/gerak/aksesibilitas, pembersihan akun uji),
  menggabungkan semua uji HP yang tertunda di `flaky.md`.

#### 8.4 Bahan hak cipta — draf siap

- `docs/hak-cipta/MANUAL_PENGGUNAAN.md`: manual pasien dan peneliti (10 bagian).
- `docs/hak-cipta/tangkapan-layar/`: 17 tangkapan layar sementara (render Roborazzi,
  data contoh), JPEG 720 px, total 1,6 MB. **Ganti dengan tangkapan layar HP.**
- `docs/hak-cipta/buat_contoh_ciptaan.py`: pembuat PDF contoh ciptaan (sampul dengan logo
  kampus dan ikon, uraian, tangkapan layar berketerangan, 110 baris kode awal dan 110 baris
  akhir dari seluruh kode Kotlin berurutan — MainActivity di awal, SkorKuis di akhir —,
  manual). Menolak bila PDF > 20 MB.
- `docs/hak-cipta/contoh_ciptaan_PAKAR_DRAF.pdf`: 16 halaman A4, 2,38 MB, nama
  pencipta/pemegang masih `[NAMA LENGKAP …]`. Diperiksa per halaman; dua cacat diperbaiki
  (urutan berkas kode awal, baris lanjutan butir di manual).

#### Hasil

- `assembleDebug`, `assembleRelease`, `testDebugUnitTest`, `lintDebug` → `BUILD SUCCESSFUL`.
  139 uji, 0 gagal. Lint: 0 errors, 29 warnings (versi lebih baru, ikon peluncur, bitmap
  tanpa densitas).

### 2026-12-12 — Akun admin peneliti dibuat (permintaan pemilik)

Atas perintah langsung pemilik, ini satu-satunya penulisan ke database sejauh ini
(pengecualian dari aturan awal "jangan menulis ke database"). Email, nama, id akun, dan
kata sandi sengaja **tidak** dicatat di repo publik ini; lihat dashboard Supabase.

1. Dicek dulu (baca saja): email belum terdaftar; tabel `profiles` masih kosong.
2. Akun dibuat lewat `POST /auth/v1/signup` (kunci anon, jalur yang sama dengan aplikasi);
   langsung terkonfirmasi.
3. Baris `profiles` dibuat lewat SQL Management API dengan `role = admin`,
   `onboarding_completed = true`, `consent_given_at` kosong (akun peneliti, bukan
   responden; view admin hanya menghitung `role = patient`).
4. Verifikasi: masuk berhasil, profil terbaca `admin`, `admin_overview` terbuka (0 pasien),
   sesi uji diakhiri (`/auth/v1/logout` → 204).

### 2026-12-12 — 10 akun pasien contoh dan data contoh (permintaan pemilik)

Atas perintah langsung pemilik (penulisan database kedua). Alamat email dan kata sandi
tidak dicatat di repo publik; akun memakai alias Gmail milik akun admin peneliti.

- 10 akun dibuat lewat `POST /auth/v1/signup` (jalur aplikasi), lalu dalam satu transaksi
  SQL: 10 baris `profiles` (`role = patient`, tanggal daftar dan persetujuan tersebar
  20 Nov–10 Des 2026 WIB), 28 baris `learning_progress`, 12 baris `quiz_attempts`
  (jawaban 14 item konsisten dengan jumlah benar; skor/kategori lolos check database).
- Skenario beragam: baru daftar tanpa panduan (1), 1 modul (1), 2 modul + kuis sebelum
  materi selesai (2), 3 modul (1), 4 modul (5); kuis 0×, 1×, 2×, 3×; kategori pertama
  Baik 3, Cukup 3, Kurang 2.
- Verifikasi sebagai admin: `admin_overview` = 10 pasien, 8 sudah kuis, 3 mengulang,
  rata-rata skor pertama 69,6, Baik/Cukup/Kurang 3/3/2; `admin_module_progress` =
  9/8/6/5 dari 10; `admin_patients` sesuai skenario per pasien.
- Uji pembatas akses sebagai pasien contoh 01: hanya melihat profil, 2 kuis, dan 4 progres
  miliknya; `admin_patients` kosong dan `admin_overview` nol. (Sebagian syarat 6.4.)
- Catatan: `auth.users.created_at` tetap waktu pembuatan sebenarnya; tanggal daftar yang
  dipakai aplikasi dan view adalah `profiles.created_at` (dimundurkan untuk data contoh).

### 2026-12-12 — Layar Tentang: kartu hak cipta dihapus (permintaan pemilik)

- Kartu "Hak cipta dan lisensi" (pemegang hak cipta dan lisensi huruf) dihapus dari layar
  Tentang. Lisensi huruf OFL tetap dipenuhi lewat `assets/licenses/` di dalam APK.
- Audit tampilan tetap 0 masalah di kelima konfigurasi; build, uji, lint berhasil.

### 2026-12-12 — Tahap 9: fitur dasar tambahan (permintaan pemilik)

- **Ganti kata sandi** (`AkunScreen.kt`, rute `account/password`): pasien dari Profil →
  Akun, admin dari tombol kunci di dashboard. Kata sandi saat ini diperiksa dulu dengan
  masuk ulang (`grant_type=password`), sesi baru disimpan, lalu `PUT /auth/v1/user`.
  Pesan: "Kata sandi saat ini salah." di bawah kolom pertama; `same_password` →
  "Kata sandi baru harus berbeda…". Konfigurasi Auth project dibaca (tanpa diubah):
  ganti kata sandi tidak mewajibkan verifikasi ulang lewat email.
- **Ubah nama** (rute `profile/name`): `PATCH profiles.full_name` dengan
  `return=representation`; jawaban kosong (RLS menolak diam-diam) dianggap gagal. Nama di
  sesi diperbarui sehingga Beranda, Profil, dan PDF langsung memakai nama baru.
- **Konfirmasi tinggalkan kuis**: `BackHandler` aktif hanya bila ada jawaban yang belum
  dikirim → lembar "Tinggalkan kuis?" (tombol utama "Tinggalkan kuis", tombol teks
  "Lanjutkan mengerjakan"). Jawaban dan id pengerjaan disimpan di `SavedStateHandle`
  (helper baru `pakarViewModelTersimpan`), jadi bertahan saat Android menutup aplikasi di
  latar belakang dan kirim ulang tetap tidak ganda. Pindah tab tidak ditanya karena
  keadaan tab memang disimpan.
- **Tekan sekali lagi untuk keluar** (`TekanLagiUntukKeluar.kt`): aktif di Beranda dan
  Dashboard admin; tekan pertama memunculkan pil gelap melayang di atas navigasi bawah,
  tekan kedua dalam 2 detik diteruskan ke sistem. Menghormati "Hapus animasi".
- `LembarKonfirmasi` mendapat parameter `labelBatal`.
- Atas koreksi pemilik, layar Ubah nama dan Ganti kata sandi tidak memakai judul besar:
  judul cukup sekali di bilah atas, di bawahnya langsung keterangan.
- Uji baru: 5 AuthRepository (ubah nama, ganti sandi benar/salah/sama), 2 validasi,
  4 QuizViewModel (pemulihan jawaban, id pengerjaan, mulai ulang, larik), 5 tombol kembali
  (Robolectric, termasuk lembar kuis sungguhan), 8 tangkapan layar; audit tampilan kini
  31 layar × 5 konfigurasi, 0 masalah.

### 2026-12-12 — Audit akhir menyeluruh (permintaan pemilik)

- **Backend (Supabase hidup).** Kebijakan RLS, hak tabel/kolom, view `security_invoker`,
  dan Security/Performance Advisor dibaca (baca saja). 22 uji REST lulus: anon ditolak;
  pasien hanya melihat datanya sendiri, tidak bisa menjadikan diri admin, tidak bisa
  menghapus kuis, tidak bisa mengubah nama orang lain; view admin kosong untuk pasien;
  admin melihat 10 pasien dengan angka ringkasan benar; `PUT /auth/v1/user` memberi
  `same_password`. Temuan: lihat flaky 51 dan 52.
- **Kode aplikasi vs server sungguhan.** Repository asli (Auth, Learning, Admin)
  dijalankan terhadap Supabase memakai akun contoh: masuk, Splash, progres, riwayat kuis
  (skor dihitung ulang cocok), tandai panduan, ubah nama (nama sama), ganti sandi
  (salah/sama ditolak), dashboard dan detail admin. Uji ini sementara dan tidak dikomit
  karena butuh kredensial.
- **Perbaikan penting:** PATCH gagal lewat mesin `ktor-client-android` di JVM → mesin
  diganti ke OkHttp (flaky 50). Setelahnya 13/13 lulus.
- **Tampilan.** Audit otomatis ditambah mode mendatar (891×411) dan font 200 %
  (terbesar di Android 14). Temuan font 200 %: angka di lencana bernomor terpotong,
  label navigasi bawah terpotong, legenda kategori di dashboard meluber. Diperbaiki:
  lencana ikut membesar (tetap bulat), label navigasi dibatasi 130 %, legenda memakai
  FlowRow. Kini 31 layar × 7 konfigurasi, 0 masalah.
- **Rilis.** Peta R8 diperiksa: serializer ke-21 kelas DTO tetap ada.

### 2026-12-12 — Kunci waktu persetujuan dan animasi geser (permintaan pemilik)

- **Database:** migration `20261212032627_lock_consent_given_at` (via Management API,
  tercatat di riwayat migration; berkas yang sama ada di `supabase/migrations/`).
  Pasien tidak bisa lagi mengubah `consent_given_at`; diuji langsung (403), fitur lain
  tetap jalan.
- **Animasi:** keluhan pemilik "flicker / tiba-tiba ganti". Penyebab: pindah tab memakai
  pudar keluar cepat lalu pudar masuk dengan jeda 90 ms (sesaat kosong), perpindahan
  layar hanya geser 8 % + pudar dengan kurva yang 70 % selesai dalam 64 ms, isi layar
  mulai dari tak terlihat, dan navigasi bawah memudar transparan di atas layar baru.
  Perbaikan (`Transisi.kt`): geser penuh tanpa pudar (maju/kembali dengan paralaks 25 %,
  tab seperti membalik halaman sesuai urutan), kurva geser baru (0.3, 0, 0.1, 1) 420 ms,
  isi mulai dari 40 %, navigasi bawah turun/naik tanpa pudar, pergantian formulir →
  berhasil ikut bergeser. "Hapus animasi" tetap dihormati.
- Uji baru: `TransisiScreenshotTest` merekam 7 bingkai (0–480 ms) dari NavHost
  sungguhan untuk 4 perpindahan; `ArahTabTest`.

### 2026-12-12 — CI dan rilis otomatis (permintaan pemilik)

- Keystore rilis dibuat (PKCS12, RSA 4096, alias `pakar`, berlaku sampai 2054, SHA-256
  `f687a22f…1e3822`) di luar repo dan diserahkan ke pemilik beserta nilai secret.
- `.github/workflows/ci.yml`: unit test, lint, build debug di setiap push/PR.
- `.github/workflows/rilis.yml`: dipicu tag `vX.Y.Z` atau tombol Run workflow; menguji,
  membangun APK bertanda tangan dari secret, memeriksa dengan `apksigner`, lalu membuat
  GitHub Release berisi `PAKAR-vX.Y.Z.apk` + SHA-256. Versi dari tag (kode X·10000+Y·100+Z).
- `app/build.gradle.kts` membaca `PAKAR_VERSION_NAME`/`PAKAR_VERSION_CODE`.
- Diverifikasi lokal: `actionlint` bersih; langkah versi (termasuk masukan salah),
  dekode keystore, build rilis bertanda tangan, dan `apksigner` dijalankan persis seperti
  di workflow. Secret belum bisa diisi pengembang (API diblokir, flaky 53).


### 2026-12-12 — Revisi branch muse: R0 server + R1 arah kode (permintaan pemilik)

- **R0 selesai.** Server tujuan pakar-muse direset atas konfirmasi pemilik: cadangan
  ekspor dibuat dulu, skema lama dihapus, dipasang dua migration proyek pakar plus
  migration revisi `20261212143000_revisi_next_next_google` (progres per bagian
  17 section_id, skor kuis dihitung ulang server dari answers boolean maupun objek,
  client_attempt_id idempoten, consent_version, auth_provider, view admin termasuk
  admin_section_progress). Isi disamakan proyek pakar: 1 admin + 10 pasien alias,
  32 modul selesai diterjemahkan 134 bagian, 13 hasil kuis. Auth: konfirmasi email
  mati, provider Google aktif, redirect pakar://reset-password dan
  pakar://auth-callback. Terverifikasi: 7 policy RLS, RLS di 3 tabel, anon tanpa
  akses, skor palsu 100 dikoreksi server jadi 21 Kurang, login admin dan pasien
  berhasil setelah kata sandi diatur pemilik.
- **R1 mulai.** Branch `muse` dari opencode 2f65dc1. CI kini jalan di branch muse
  dan mengunggah golden Roborazzi. URL dan anon key Supabase dibaca dari
  local.properties atau secret CI PAKAR_SUPABASE_URL/PAKAR_SUPABASE_ANON_KEY,
  tidak masuk git. Perbaikan UI: GarisLangkah SADARI memanjang sampai bawah karena
  IntrinsicSize.Min + fillMaxHeight + weight di layar gulir; tinggi garis kini
  diukur dari teks langkahnya. Verifikasi golden menyusul dari CI.

### 2026-12-12 — Revisi branch muse: R2 materi next-next 17 bagian

- **R1 terverifikasi:** CI branch `muse` commit `65d75e0` sukses (run
  48948542345), golden terunggah.
- **R2 dikerjakan:** materi dipecah 17 bagian (3/5/5/4) dengan section_id sama
  persis migration revisi R0 (`m1-apa-itu` … `m4-istirahat`). Teks isi tetap
  verbatim dokumen revisi, hanya dipecah per bagian; judul/ringkasan bagian
  adalah teks antarmuka. Route baru `materials/{modulId}/{sectionId}`:
  overview modul (banner, progres x dari y bagian, Lanjut Membaca ke bagian
  pertama belum selesai, kartu bagian berstatus) dan detail satu bagian per
  layar ("Bagian x dari y", bilah posisi, ilustrasi, isi, sitasi, Pilihan Lain
  dalam Materi Ini, bilah bawah Kembali dan Selesai & Lanjut). Selesai & Lanjut
  mencatat bagian ke server lalu maju ke bagian berikutnya yang belum selesai;
  pop-up "Materi sudah selesai dibaca" hanya setelah bagian terakhir modul
  tuntas. Lembar info gen BRCA1/BRCA2/TP53 (di bagian gen dan faktor risiko)
  dan akordeon 7 tanda gejala dikembalikan. Progres per bagian kini dipakai
  Beranda, daftar materi, Progress (persen tiap materi dari bagian), kuis
  (modul tuntas), dan detail admin (modul selesai = bagian terakhir tercatat).
- Uji: MateriTest menjaga 17 section_id, akordeon 7, dan logika bagian
  berikutnya; ProgresTest persen per bagian; LearningRepositoryTest kirim
  section_id; golden baru overview, bagian gen, akordeon terbuka, SADARI,
  bagian terakhir, lembar info gen; audit layar ditambah overview dan detail
  bagian. Verifikasi CI dan pembacaan golden menyusul di run ini.
- **R2 terverifikasi 2026-12-12:** commit `037008f` + perbaikan import basi
  `2e33b14`; CI branch `muse` run 48952646066 sukses (unit test, lint, build
  debug, audit layar). Golden dibaca dan dinilai: overview modul 2 (2 dari 5
  bagian, Lanjut Membaca, kartu berstatus), bagian gen (Bagian 2 dari 3, tombol
  info gen, Pilihan Lain, bilah Kembali/Selesai & Lanjut), akordeon 7 tanda
  gejala (butir pertama terbuka, chevron berputar), SADARI (garis langkah
  normal), bagian terakhir modul 4 (tombol Selesai), lembar info gen. Tidak ada
  teks terpotong; konsisten dengan desain premium. Berikutnya R3 kuis
  satu-satu. Uji HP tetap penunggu pemilik.

### 2026-12-12 — Revisi branch muse: R3 kuis satu-satu dimulai

- Kuis kini satu pernyataan per layar: strip nomor 1–14 bisa digeser/diketuk
  dengan penanda terjawab, "Soal x dari 14", bilah progres, kartu pernyataan
  bergeser searah navigasi (kurangi gerak: pudar), bilah bawah Sebelumnya /
  Selanjutnya, di soal terakhir menjadi Selesai Kuis.
- Selesai saat belum lengkap: lembar peringatan menyebut soal kosong pertama
  dan tombolnya melompat ke soal itu. Lengkap: lembar konfirmasi kirim.
  Konfirmasi tinggalkan kuis dan pemulihan jawaban dipertahankan; soal yang
  sedang tampil kini ikut bertahan rotasi/proses mati (SavedStateHandle).
- Layar hasil ditambah Lihat Jawaban Saya (lembar jawaban 14 soal: jawaban,
  kunci, tepat/belum tepat, rute `quiz/answers`), Ulangi Kuis, dan Unduh PDF
  langsung dari hasil memakai pengekspor PDF yang sudah ada (PDF gaya lama ke
  Downloads menyusul R5, flaky butir 55).
- Kiriman kuis kini menyertakan `client_attempt_id` sama dengan id pengerjaan
  (unik per pasien di server R0), jadi kirim ulang tidak menggandakan; skor
  tetap dihitung ulang server, skor pengerjaan pertama untuk analisis.
- Uji: soalKini bertahan + soal kosong pertama, client_attempt_id di badan
  kiriman, golden kuis awal/soal 6/terakhir/lembar jawaban, audit layar
  ditambah lembar jawaban. Verifikasi CI dan pembacaan golden menyusul.
- **R3 terverifikasi 2026-12-12:** commit `870cf6f` + perbaikan font besar
  `a3fc776` (tombol Sebelumnya/Selanjutnya menumpuk di font sistem besar,
  strip menyisakan dua soal sebelumnya) + `1d4b813` (chip lembar jawaban
  membungkus di font 2,0); CI branch `muse` run 48955119822 sukses (177 tes
  unit termasuk audit layar, lint, build debug). CI 48953589215 sempat gagal
  resolusi plugin Roborazzi dari repositori (sesaat, bukan kode), CI
  48953775731 gagal 3 tes audit/tombol-kembali yang diperbaiki di atas.
  Golden dibaca dan dinilai: kuis awal (strip nomor, Soal 1 dari 14, kartu
  pernyataan, Sebelumnya nonaktif/Selanjutnya), soal 6 (5/14 terjawab, bilah
  progres), soal 14 lengkap + banner galat (strip hijau bercentang, Jawabanmu:
  Benar), hasil Baik (Lihat Jawaban Saya/Ulangi Kuis/Unduh PDF), lembar
  jawaban (jawaban, kunci, Tepat). Tidak ada teks terpotong; konsisten desain
  premium. Berikutnya R4 login Google, hapus hubungi peneliti, reset kata
  sandi membuka aplikasi. Uji HP tetap penunggu pemilik.

### 2026-12-12 — Revisi branch muse: R4 bagian pertama (reset kata sandi, hapus hubungi peneliti, sitasi gen)

- Arahan pemilik 15:42 WIB diterapkan: teks materi tidak disempurnakan sekarang
  (pemilik aplikasi nanti mengirim teks ringkasan; struktur `domain/Materi.kt`
  satu tempat agar mudah diganti). Lembar info gen kini memuat baris
  "Sitasi: National Cancer Institute (2024); MedlinePlus (2020)." dan tombol
  Tutup seperti aplikasi lama; sitasi disimpan di `Materi.sitasiInfoGen`.
- Semua teks "Hubungi peneliti" dihapus dari aplikasi (menu Bantuan Profil,
  catatan Masuk, catatan Ganti kata sandi, pesan galat akun; dibuktikan
  pencarian kode kosong). Penggantinya fungsi sungguhan: tautan "Lupa kata
  sandi?" di layar Masuk membuka layar lupa kata sandi yang sebelumnya tidak
  terjangkau.
- Reset kata sandi membuka aplikasi: permintaan pemulihan memakai
  `redirect_to=pakar://reset-password`, manifest mendaftarkan deep link
  `pakar://reset-password` dan `pakar://auth-callback` (singleTop), parser
  murni `bacaTautanAuth` membaca token fragment `type=recovery` dan keadaan
  kedaluwarsa, layar kata sandi baru menyimpan lewat `PUT /auth/v1/user` lalu
  menghapus sesi lokal agar masuk ulang. Token tautan tidak disimpan ke
  disk/bundle; rotasi mengambil ulang dari intent.
- Uji: TautanAuthTest (sah/kedaluwarsa/bukan), MateriTest mengunci sitasi gen,
  RouteTest 22 route, golden kata sandi baru + kedaluwarsa, audit layar
  ditambah kata sandi baru galat.
- **R4 bagian pertama terverifikasi 2026-12-12:** commit `fefafc3`; CI branch
  `muse` run 48956074950 sukses (unit test, lint, build debug, audit layar),
  golden terunggah. Golden dibaca dan dinilai: lembar info gen (baris Sitasi
  National Cancer Institute 2024 dan MedlinePlus 2020 tampil, tombol Tutup
  penuh di bawah), layar Masuk (tautan Lupa kata sandi? di dalam kartu),
  kata sandi baru (dua isian kunci, catatan masuk ulang, tombol simpan).
  Tidak ada teks terpotong; konsisten desain premium.
  Berikutnya R4 bagian kedua: login Google (Credential Manager + tukar ID
  token ke Supabase, persetujuan/panduan pasien Google baru, uji penautan
  email sama). Uji email reset sungguhan dan login Google di HP tetap
  penunggu pemilik.

### 2026-12-12 — Modul 1 empat bagian revisi Udin (keputusan pemilik 16:14 WIB)

- Modul 1 menjadi 4 bagian (total 18 bagian 4/5/5/4): 1 Apa itu kanker
  payudara, 2 Mengapa penting, 3 Proses terjadinya, 4 Dampak kualitas
  hidup. Teks dan sitasi bagian 1–3 persis `docs/revisi-teks-udin-20261212.md`
  (kini ikut repo); section_id `m1-apa-itu`, `m1-mengapa-penting`,
  `m1-proses-terjadinya`, `m1-kualitas-hidup`; gen tetap lembar info di
  dalam bagian 1. Bagian 4 ringkasannya belum dikirim, teks lama
  dipertahankan sebagai butir-butir (flaky butir 57).
- Konteks tangkapan layar aplikasi lama disamakan: kepala layar panah
  kembali, teks kecil merah muda "Bagian x dari 4", judul modul di
  bawahnya, bilah progres, judul bagian; kartu ilustrasi berchip
  "Ilustrasi Medis 3D" dengan keterangan di sampingnya (bagian 1 dan 3);
  isi kartu butir-butir (langkah bernomor di bagian 3); baris Sitasi
  sebagai pil merah muda di dalam kartu isi; Pilihan Lain dalam Materi
  Ini; tombol Kembali dan Selesai & Lanjut di bawah.
- Lembar gen: judul "Mengenal Gen BRCA1, BRCA2, dan TP53", butir-butir
  dengan sitasi di dalam teks, kotak Catatan, baris Sitasi pil, tombol
  Tutup penuh.
- Migration baru `20261212163000_modul1_empat_bagian.sql`: daftar 18
  section_id, view admin_section_progress 18 baris, data progres contoh
  `m1-gen-penyebab` dipetakan ke dua bagian pengganti lalu dihapus.
  Penerapan live menunggu akses sah di run (flaky butir 57); SQL siap jalan.
- Uji: MateriTest menjaga 18 section_id dan teks modul 1 ke dokumen
  revisi Udin, ProgresTest persen per empat, golden baru keempat bagian
  modul 1. Verifikasi CI dan pembacaan golden menyusul di run ini.
- **Modul 1 empat bagian terverifikasi 2026-12-12:** commit `08d276b` +
  perbaikan anotasi tes `08837c6`; CI branch `muse` run 48957828000 sukses
  setelah satu rerun (Maven Central 429 sesaat, bukan kode). Golden dibaca
  dan dinilai terhadap konteks tangkapan layar pemilik: keempat bagian
  (Bagian 1–4 dari 4, judul modul, bilah progres, chip Ilustrasi Medis 3D +
  keterangan di bagian 1 dan 3, kartu butir/langkah, pil Sitasi di dalam
  kartu, Pilihan Lain, Kembali/Selesai & Lanjut, Selesai di bagian 4) dan
  lembar gen (judul, butir bersitasi, kotak Catatan, pil Sitasi, Tutup
  penuh) tampil rapi tanpa teks terpotong, konsisten desain premium.
  Berikutnya R4 bagian kedua: login Google. Migration modul 1 dan uji HP
  tetap penunggu (flaky butir 57).

### 2026-12-12 — Revisi branch muse: R4 bagian kedua (login Google)

- Tombol "Masuk dengan Google" di layar Masuk dan "Daftar dengan Google" di
  layar Daftar memakai Credential Manager (`GetSignInWithGoogleOption`),
  ID token ditukar ke Supabase `grant_type=id_token`. Web Client ID dibaca
  dari konfigurasi build (`PAKAR_GOOGLE_WEB_CLIENT_ID` di CI/rilis,
  `google.webClientId` di local.properties), tidak ditulis di repo.
- Pasien Google baru dari Masuk diarahkan ke layar Persetujuan data (route
  `consent`, total 23 route): nama dari akun Google bisa diubah, profil baru
  dibuat hanya setelah kotak persetujuan dicentang, dengan
  `auth_provider=google` dan `consent_version=1`, lalu lanjut ke panduan.
  Dari Daftar, tombol Google hanya aktif setelah persetujuan dicentang.
  Splash mengarahkan sesi Google tanpa profil ke layar persetujuan, bukan
  menghapus sesi; tombol batal keluar dari akun itu.
- Email sama: profil yang sudah ada dipakai apa adanya, tidak dibuat profil
  kedua. Peran admin ditolak masuk lewat Google (admin tetap email + kata
  sandi) dan sesinya dihapus. Galat token Google diberi pesan Google, bukan
  pesan email/kata sandi.
- Uji: 6 tes AuthRepository Google (baru perlu persetujuan, persetujuan
  membuat profil provider google, email sama, daftar sudah setuju, admin
  ditolak, token rusak), golden persetujuan Google, audit layar ditambah
  persetujuan Google galat. Verifikasi CI dan pembacaan golden menyusul.
- Penunggu: secret `PAKAR_GOOGLE_WEB_CLIENT_ID` di GitHub dan
  `google.webClientId` lokal harus diisi pemilik agar tombol Google bekerja
  di APK CI/rilis; uji HP sungguhan (termasuk penautan email sama dan SHA-1
  debug) tetap penunggu pemilik (flaky butir 58).
- **R4 bagian kedua terverifikasi 2026-12-12:** commit `ca7a387` + perbaikan
  parameter `f3132a3` + arah persetujuan `691a52d`; CI branch `muse` run
  48960531437 sukses (192 tes unit termasuk audit layar, lint, build debug).
  CI 48959503662 gagal kompilasi nama parameter dan 48959923325 gagal 1 tes
  lama yang ekspektasinya berubah oleh perilaku persetujuan baru; keduanya
  diperbaiki di atas. Golden dibaca dan dinilai: Masuk (tombol putih Masuk
  dengan Google berlogo G empat warna, pemisah "atau", tombol Masuk anggur),
  Daftar (Daftar dengan Google nonaktif sebelum persetujuan dicentang),
  Persetujuan data pasien Google (nama terisi, kartu persetujuan, Setuju dan
  Lanjut nonaktif, batal keluar). Tidak ada teks terpotong; konsisten desain
  premium. R4 kode tuntas; berikutnya R5 (bagikan aplikasi, PDF gaya lama,
  sumber 13 + pencarian, riwayat lengkap). Uji HP Google/reset email,
  secret Web Client ID, dan migration modul 1 live tetap penunggu
  (flaky butir 57–58).

### 2026-12-12 — Revisi branch muse: R5 bagian pertama (Sumber 13 + pencarian, Bagikan Aplikasi)

- Sumber kembali 13 rujukan aplikasi lama urut alfabetis (keputusan pemilik
  2026-12-12): 8 dari dokumen revisi + Futriani & Irsadi (2025), Galesha
  (2022), MedlinePlus (2020), National Cancer Institute (2024), Susanti et
  al. (2024). Kolom pencarian penulis/tahun dengan keadaan kosong; nomor
  lencana tetap nomor daftar penuh. Keterangan menu Profil menjadi
  "13 rujukan materi dan kuis".
- Bagikan Aplikasi di menu Profil membuka lembar bawah empat jalan seperti
  aplikasi lama: bagikan berkas APK terpasang (disalin ke cache ekspor,
  FileProvider yang sama), simpan ke folder/Drive lewat pemilih folder
  (SAF), simpan ke Unduhan/PAKAR lewat MediaStore (Android 9 ke bawah
  memakai pemilih folder), dan bagikan pesan teks. Catatan izin memasang
  dari sumber tidak dikenal tampil di lembar; status tersimpan/galat
  ditampilkan, bukan gagal diam-diam.
- Uji: MateriTest menjaga 13 sumber (8 dokumen revisi persis + 5 tambahan)
  dan pencarian; golden sumber, sumber cari 2024, sumber cari kosong,
  lembar bagikan; audit layar ditambah lembar bagikan dan sumber cari.
  Verifikasi CI dan pembacaan golden menyusul di run ini.
- Berikutnya R5 bagian kedua: PDF hasil gaya lama ke Downloads/PAKAR dan
  riwayat pembelajaran lengkap (status per modul, tanggal terakhir dibaca,
  unduh ulang PDF per pengerjaan).
- **R5 bagian pertama terverifikasi 2026-12-12:** commit `bd2c4ee` +
  perbaikan lembar bisa digulir `830fde1` (audit layar kecil/mendatar) +
  anotasi RequiresApi MediaStore `8ca11a4`; CI branch `muse` run
  48963181387 sukses (195 tes unit termasuk audit layar, lint, build
  debug). Golden dibaca dan dinilai: Sumber (13 rujukan alfabetis, kolom
  cari), cari "2024" (3 dari 13, nomor lencana tetap nomor penuh), cari
  kosong (keadaan Tidak ditemukan), lembar Bagikan aplikasi (empat jalan,
  status tersimpan, catatan izin sumber tidak dikenal, Tutup). Tidak ada
  teks terpotong; konsisten desain premium. Berikutnya R5 bagian kedua:
  PDF gaya lama ke Downloads/PAKAR + riwayat pembelajaran lengkap. Uji HP
  bagikan APK (pasang di HP lain) tetap penunggu pemilik (flaky butir 59).

### 2026-12-12 — Revisi branch muse: R5 bagian kedua (PDF gaya lama, riwayat lengkap)

- PDF hasil satu pengerjaan seperti aplikasi lama: A4 dua halaman, halaman 1
  data diri + ringkasan skor/kategori + tabel pernyataan 1–7, halaman 2
  pernyataan 8–14 + catatan rumus/sumber/disclaimer. Tabel berisi pernyataan,
  jawabanmu, kunci, nilai Tepat/Belum tepat. Nama berkas deterministik per
  pengerjaan (tanggal + potongan id, tanpa nama peserta) sehingga unduh ulang
  menimpa berkas yang sama.
- Unduh PDF di layar hasil dan tombol Unduh PDF pengerjaan ini di tiap kartu
  Riwayat kuis menyimpan ke Unduhan/PAKAR lewat MediaStore (Android 10+),
  lalu tampil status lokasi serta tombol Buka PDF dan Bagikan PDF. Android 9
  ke bawah memakai share sheet agar bisa disimpan dari sana tanpa izin
  penyimpanan lama (flaky butir 60). PDF ringkasan semua pengerjaan di Profil
  dipertahankan terpisah.
- Riwayat pembelajaran lengkap di Progress belajar: status per modul
  (Selesai/Sedang dibaca/Belum), jumlah bagian selesai, tanggal terakhir
  dibaca dari waktu selesai bagian terakhir, dan baris Kuis dengan tanggal
  pengerjaan terakhir. Data waktu diambil dari `learning_progress.completed_at`
  yang sudah ada; tidak ada perubahan skema server.
- Kartu Riwayat kuis menandai pengerjaan pertama "untuk analisis" dan
  keterangan skor pertama untuk analisis.
- Uji: ProgresTest status/tanggal terakhir (termasuk waktu tidak terbaca),
  PdfExporterTest nama berkas deterministik dan render dua halaman PDF hasil,
  golden progres dengan tanggal dan riwayat dengan tombol PDF. Verifikasi CI
  dan pembacaan golden menyusul di run ini.
- **R5 bagian kedua terverifikasi 2026-12-12:** commit `3a1afa6`; CI branch
  `muse` run 48964431089 sukses (unit test termasuk audit layar, lint, build
  debug). Golden dibaca dan dinilai: PDF hasil halaman 1 (kepala anggur, data
  diri, skor pengerjaan pertama 79% Baik, tabel pernyataan 1–7 dengan
  Jawabanmu/Kunci/Nilai Tepat) dan halaman 2 (pernyataan 8–14, Belum tepat
  anggur tua, catatan rumus/sumber/disclaimer), Progress belajar (modul 1
  Selesai 4 dari 4 + tanggal, modul 2 Sedang dibaca 2 dari 5 + terakhir
  dibaca, modul 3–4 Belum dibaca), Riwayat kuis (pengerjaan pertama untuk
  analisis, tombol Unduh PDF pengerjaan ini di tiap kartu). Tidak ada teks
  terpotong; konsisten desain premium. R5 tuntas; berikutnya R6 verifikasi
  admin dan data contoh. Uji HP PDF/Unduhan tetap penunggu pemilik
  (flaky butir 60).

### 2026-12-12 — Revisi branch muse: R6 verifikasi admin dan data dimulai

- Celah ditemukan: view admin server sudah menyediakan `auth_provider`,
  `consent_version`, dan `sections_completed`, tetapi aplikasi belum
  membacanya; CSV dan detail pasien belum menunjukkan cara masuk
  (email/Google), versi persetujuan, dan progres per bagian.
- Diperbaiki: DTO/model admin membaca ketiga kolom itu; kartu pasien
  dashboard menampilkan Bagian x/18 dan cara masuk; detail pasien
  menampilkan versi persetujuan, cara masuk, bagian selesai x dari 18, dan
  progres materi per bagian (18 bagian dengan status dan waktu selesai,
  chip Selesai/Sedang dibaca/Belum per modul); CSV menambah kolom
  `versi_persetujuan`, `cara_masuk`, dan `bagian_selesai`.
- `docs/CLEANUP_DATA_CONTOH.md`: langkah menghapus 10 akun contoh sebelum
  responden pertama (pola alias saja; alamat persis tidak di repo publik).
- Uji: AdminRepositoryTest (cara masuk/bagian/versi + peta bagian detail),
  CsvExporterTest (17 kolom), golden dashboard/detail diperbarui.
  Verifikasi CI dan pembacaan golden menyusul di run ini. Angka dashboard
  live terhadap 10 pasien contoh tetap menunggu akses admin/HP pemilik;
  migration modul 1 live juga tetap penunggu (flaky butir 57, 61).
- **R6 kode terverifikasi 2026-12-12:** commit `4a91b17` + fixture
  `2bd0b6e`; CI branch `muse` run 48966369118 sukses (unit test termasuk
  audit layar, lint, build debug). Golden dibaca dan dinilai: dashboard
  (kartu pasien memuat Bagian x/18 dan cara masuk Google/Email), detail
  pasien (versi persetujuan 1, cara masuk Google, bagian 11 dari 18,
  progres per bagian modul 1 empat bagian selesai dengan waktu, chip
  Selesai). Tidak ada teks terpotong; konsisten desain premium.
  Berikutnya R7 APK rilis, uji HP, contoh ciptaan. Angka admin live,
  migration modul 1 live, dan cleanup akun contoh tetap penunggu
  pemilik (flaky butir 57, 61).

### 2026-12-12 — Revisi branch muse: R7 persiapan rilis dimulai

- Sisa flaky butir 58 diperbaiki: sesi kini menyimpan `auth_provider` dari
  profil (bertahan saat token disegarkan), dan menu Ganti kata sandi di Profil
  disembunyikan untuk pasien Google yang tidak punya kata sandi aplikasi.
  Golden baru `profil_google`; tes AuthRepository memastikan sesi pasien Google
  berprovider `google`.
- `docs/UJI_MANUAL.md` ditulis ulang mengikuti revisi R2–R6 (Google, reset kata
  sandi deep link, materi next-next 18 bagian, kuis satu per layar, PDF
  Unduhan/PAKAR, bagikan aplikasi, sumber 13 + pencarian, admin per bagian/cara
  masuk, cleanup, rotasi secret, tangkapan layar DJKI). Daftar lama yang masih
  menyebut hubungi peneliti, materi satu halaman, dan 8 rujukan tidak dipakai lagi.
- `docs/RILIS.md` diselaraskan: tujuh secret termasuk
  `PAKAR_GOOGLE_WEB_CLIENT_ID`, CI branch `muse`, dan build revisi memakai versi
  mulai `1.2.0` karena `1.0.0`/`1.1.x` sudah terbit dari branch lain.
- Manual contoh ciptaan (`docs/hak-cipta/MANUAL_PENGGUNAAN.md`) diperbarui ke
  perilaku revisi. Tangkapan layar contoh ciptaan dan PDF draf diperbarui dari
  golden build final setelah CI hijau; tangkapan HP sungguhan tetap penunggu
  pemilik untuk DJKI.
- Berikutnya: verifikasi CI + golden profil Google, perbarui tangkapan layar
  contoh ciptaan, lalu terbitkan APK rilis branch `muse` versi `1.2.0` lewat
  workflow Rilis APK dan verifikasi ukuran/tanda tangan/checksum. Uji HP, DJKI,
  merge main, migration modul 1 live, dan cleanup akun contoh tetap penunggu
  pemilik (flaky butir 57, 58, 61).
- **R7 persiapan terverifikasi 2026-12-12:** commit `d7df9d7`; CI branch `muse`
  run 48967220270 sukses (unit test termasuk audit layar, lint, build debug).
  Golden `profil_google` dibaca: menu Ganti kata sandi tidak tampil untuk pasien
  Google, layout rapi tanpa teks terpotong. Tangkapan layar contoh ciptaan
  diganti 25 layar golden build ini (720 px, layar panjang dipotong setinggi
  layar HP) dan PDF draf contoh ciptaan dibuat ulang: 22 halaman, 3,66 MB,
  versi 1.2.0, nama pencipta/pemegang tetap placeholder. Berikutnya menerbitkan
  APK rilis `1.2.0` dari branch `muse`.
- **R7 APK rilis terverifikasi 2026-12-12:** workflow Rilis APK run 48969017760
  dari branch `muse` commit `aa12264` sukses menerbitkan **PAKAR v1.2.0**
  (https://github.com/seseegy/pakar/releases/tag/v1.2.0): APK 9.056.303 byte,
  checksum SHA-256 cocok setelah diunduh ulang, blok tanda tangan APK ada,
  package `id.snr.pakar`, sidik jari sertifikat
  `f687a22f…1e3822` sama dengan keystore rilis sebelumnya sehingga bisa dipasang
  di atas versi lama. Secret Google ternyata sudah terisi pemilik (workflow
  lolos pemeriksaan secret). R0–R7 selesai dari sisi kode dan bukti CI/golden/
  APK. Yang tersisa murni penunggu manusia: uji HP sesuai `docs/UJI_MANUAL.md`
  (termasuk Google, reset email, bagikan APK, PDF Unduhan), menerapkan migration
  modul 1 live, cleanup 10 akun contoh, rotasi secret/token lama, tangkapan
  layar HP + DJKI, dan keputusan merge main. Interval pemantauan belum
  dinyatakan siap dimatikan sampai uji HP dan migration live terbukti.

### 2026-12-12 19:08 WIB — Pemantauan: CI hijau, rilis Latest bergeser

- CI branch `muse` terakhir run 48969640888 sukses di commit `b15f00b`
  (catatan sofar R7). Tidak ada kegagalan CI baru; R0–R7 kode tetap tuntas.
- Peringatan: rilis **v1.1.3** dari branch lain terbit 19:03 WIB, setelah
  v1.2.0, sehingga label "Latest" GitHub kini menunjuk v1.1.3, bukan
  **PAKAR v1.2.0** branch `muse`. Unduhan "Latest" akan memberi APK build
  lain (materi lama, server lain). Untuk uji HP revisi ini unduh langsung
  tag `v1.2.0`. Branch/rilis lain tidak disentuh sesuai batas kerja;
  keputusan menandai ulang Latest ada di pemilik (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge main.
  Interval belum siap dimatikan sampai uji HP dan migration live terbukti.

### 2026-12-12 19:43 WIB — Pemantauan: CI hijau, Latest bergeser ke v1.1.4

- CI branch `muse` terakhir run 48972460168 sukses di commit `b5d0653`
  (catatan pemantauan 19:08). Tidak ada kegagalan CI baru; R0–R7 kode
  tetap tuntas, APK rilis revisi tetap **PAKAR v1.2.0** tag `v1.2.0`.
- Rilis **v1.1.4** dari branch lain terbit 19:37 WIB, sesudah v1.1.3,
  sehingga label "Latest" GitHub kini menunjuk v1.1.4, tetap bukan
  v1.2.0. Untuk uji HP revisi ini unduh langsung tag `v1.2.0`, jangan
  "Latest". Branch/rilis lain tidak disentuh (flaky butir 62 diperbarui).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-12 19:48 WIB — Pemantauan: CI flaky Maven, rerun hijau

- CI branch `muse` run 48975714856 (commit dokumentasi `6d7e7e7`) sempat
  gagal: 13 kelas tes Robolectric gagal di `MavenArtifactFetcher`
  (unduhan artefak Maven), bukan kegagalan kode — commit hanya catatan
  sofar. Rerun job gagal pada run yang sama selesai **sukses**, jadi
  R0–R7 tetap tuntas terverifikasi dan APK rilis revisi tetap
  **PAKAR v1.2.0** tag `v1.2.0` (unduh dari tag, bukan "Latest" yang
  masih v1.1.4 dari branch lain).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-12 20:03 WIB — Pemantauan: flaky Maven berulang, diperbaiki tahan lama

- CI branch `muse` run 48977071149 (commit dokumentasi `e18adad`) gagal
  lagi dengan pola sama: 13 kelas Robolectric gagal di
  `MavenArtifactFetcher` saat mengunduh citra android-all dari Maven
  Central; bukan kegagalan kode.
- Perbaikan tahan lama, bukan sekadar rerun: uji Robolectric kini
  mengunduh dari mirror resmi Maven Central milik Google
  (`robolectric.dependency.repo.url` di `app/build.gradle.kts`), dan CI
  menyimpan cache `~/.m2/repository/org/robolectric` antar-run
  (`.github/workflows/ci.yml`). Verifikasi CI menyusul di run ini.
- R0–R7 kode tetap tuntas, APK rilis revisi tetap **PAKAR v1.2.0** tag
  `v1.2.0` (unduh dari tag, bukan "Latest" v1.1.4 dari branch lain).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.
- **Terverifikasi 2026-12-12:** commit `a497ce5`; CI branch `muse` run
  48977635180 sukses (unit test termasuk Robolectric/golden, lint, build
  debug) dengan mirror Maven Google dan cache citra Robolectric aktif.

### 2026-12-12 20:23 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` terakhir run 48978331581 sukses di commit `05d76e2`
  (catatan pemantauan 20:03, perbaikan flaky Maven). Tidak ada kegagalan
  CI baru; R0–R7 kode tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`;
  label "Latest" GitHub masih v1.1.4 dari branch lain, jadi unduhan uji
  revisi tetap langsung dari tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-12 20:38 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` terakhir run 48979454395 sukses di commit `e497331`
  (catatan pemantauan 20:23). Tidak ada kegagalan CI baru; R0–R7 kode
  tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`;
  label "Latest" GitHub masih v1.1.4 dari branch lain, jadi unduhan uji
  revisi tetap langsung dari tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-12 20:43 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` terakhir run 48980851768 sukses di commit `9e628fd`
  (catatan pemantauan 20:38). Tidak ada kegagalan CI baru; R0–R7 kode
  tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`;
  label "Latest" GitHub masih v1.1.4 dari branch lain, jadi unduhan uji
  revisi tetap langsung dari tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-12 20:48 WIB — Pemantauan: CI gagal 429 Maven, mirror Gradle dipasang

- CI branch `muse` run 48981531144 (commit dokumentasi `c9311a4`) gagal:
  `Could not download nativeruntime-dist-compat-1.0.18.jar` — HTTP 429 dari
  `repo.maven.apache.org` saat resolusi dependensi Gradle, bukan kegagalan
  kode. Perbaikan 20:03 hanya mencakup unduhan citra Robolectric saat uji.
- Perbaikan tahan lama: mirror resmi Maven Central milik Google dipasang
  sebelum `mavenCentral()` di `settings.gradle.kts` (pluginManagement dan
  dependencyResolutionManagement). Verifikasi CI menyusul di run ini.
- R0–R7 kode tetap tuntas, APK rilis revisi tetap **PAKAR v1.2.0** tag
  `v1.2.0` (unduh dari tag, bukan "Latest" v1.1.4 dari branch lain).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.
- **Terverifikasi 2026-12-12:** commit `cddb72f`; CI branch `muse` run
  48981946806 sukses (unit test termasuk Robolectric/golden, lint, build
  debug) dengan mirror Maven Google di `settings.gradle.kts`.

### 2026-12-12 21:03 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` terakhir run 48982700396 sukses di commit `73f833b`
  (catatan verifikasi mirror Maven Gradle). Tidak ada kegagalan CI baru;
  R0–R7 kode tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`;
  label "Latest" GitHub masih v1.1.4 dari branch lain, jadi unduhan uji
  revisi tetap langsung dari tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-12 21:13 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` terakhir run 48983386382 sukses di commit `78acd2a`
  (catatan pemantauan 21:03). Tidak ada kegagalan CI baru; R0–R7 kode
  tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`;
  label "Latest" GitHub masih v1.1.4 dari branch lain, jadi unduhan uji
  revisi tetap langsung dari tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-12 21:19 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 48984034730 sukses di commit `dc7f511`
  (catatan pemantauan 21:13). Tidak ada kegagalan CI baru; R0–R7 kode
  tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-12 21:28 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 48984751535 sukses di commit `e822bd9`
  (catatan pemantauan 21:19). Tidak ada kegagalan CI baru; R0–R7 kode
  tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-12 21:35 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 48985606279 sukses di commit `e65c8a0`
  (catatan pemantauan 21:28). Tidak ada kegagalan CI baru; R0–R7 kode
  tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-12 21:43 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 48986326610 sukses di commit `a039588`
  (catatan pemantauan 21:35). Tidak ada kegagalan CI baru; R0–R7 kode
  tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-12 21:50 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 48987060549 sukses di commit `01cf82b`
  (catatan pemantauan 21:43). Tidak ada kegagalan CI baru; R0–R7 kode
  tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-12 21:56 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 48987715039 sukses di commit `562d9d3`
  (catatan pemantauan 21:50). Tidak ada kegagalan CI baru; R0–R7 kode
  tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-12 22:04 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 48988454871 sukses di commit `b0cab49`
  (catatan pemantauan 21:56). Tidak ada kegagalan CI baru; R0–R7 kode
  tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-12 22:12 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 48989204315 sukses di commit `a74fc4c`
  (catatan pemantauan 22:04). Tidak ada kegagalan CI baru; R0–R7 kode
  tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-12 22:19 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 48990089741 sukses di commit `c355872`
  (catatan pemantauan 22:12). Tidak ada kegagalan CI baru; R0–R7 kode
  tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-12 22:25 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 48990686464 sukses di commit `7b2bfb8`
  (catatan pemantauan 22:19). Tidak ada kegagalan CI baru; R0–R7 kode
  tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-12 22:31 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 48991314529 sukses di commit `cc9bed5`
  (catatan pemantauan 22:25). Tidak ada kegagalan CI baru; R0–R7 kode
  tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-12 22:39 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 48991995840 sukses di commit `80ef7eb`
  (catatan pemantauan 22:31). Tidak ada kegagalan CI baru; R0–R7 kode
  tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-12 22:45 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 48992708350 sukses di commit `c4a37b9`
  (catatan pemantauan 22:39). Tidak ada kegagalan CI baru; R0–R7 kode
  tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-12 22:51 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 48993401763 sukses di commit `46e7564`
  (catatan pemantauan 22:45). Tidak ada kegagalan CI baru; R0–R7 kode
  tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-12 22:59 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 48993959332 sukses di commit `27697fe`
  (catatan pemantauan 22:51). Tidak ada kegagalan CI baru; R0–R7 kode
  tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-12 23:04 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 48994731374 sukses di commit `36439b4`
  (catatan pemantauan 22:59). Tidak ada kegagalan CI baru; R0–R7 kode
  tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-12 23:12 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 48995245845 sukses di commit `92bf331`
  (catatan pemantauan 23:04). Tidak ada kegagalan CI baru; R0–R7 kode
  tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-12 23:20 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 48996085111 sukses di commit `758751e`
  (catatan pemantauan 23:12). Tidak ada kegagalan CI baru; R0–R7 kode
  tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-12 23:26 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 48996831898 sukses di commit `62d17ee`
  (catatan pemantauan 23:20). Tidak ada kegagalan CI baru; R0–R7 kode
  tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-12 23:34 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 48997605602 sukses di commit `f0ee4f7`
  (catatan pemantauan 23:26). Tidak ada kegagalan CI baru; R0–R7 kode
  tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-12 23:43 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 48998431042 sukses di commit `7385c05`
  (catatan pemantauan 23:34). Tidak ada kegagalan CI baru; R0–R7 kode
  tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-12 23:53 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 48999361831 sukses di commit `52d9d8f`
  (catatan pemantauan 23:43). Tidak ada kegagalan CI baru; R0–R7 kode
  tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 00:03 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 49000230829 sukses di commit `02b457f`
  (catatan pemantauan 23:53). Tidak ada kegagalan CI baru; R0–R7 kode
  tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 00:13 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 49001378495 sukses di commit `2695cfb`
  (catatan pemantauan 00:03). Tidak ada kegagalan CI baru; R0–R7 kode
  tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 00:23 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 49002435044 sukses di commit `c2d99a5`
  (catatan pemantauan 00:13). Tidak ada kegagalan CI baru; R0–R7 kode
  tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 00:28 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 49003226530 sukses di commit `550c249`
  (catatan pemantauan 00:23). Tidak ada kegagalan CI baru; R0–R7 kode
  tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 00:35 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 49003968262 sukses di commit `eefdc92`
  (catatan pemantauan 00:28). Tidak ada kegagalan CI baru; R0–R7 kode
  tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 00:42 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 49004701173 sukses di commit `66509f4`
  (catatan pemantauan 00:35). Tidak ada kegagalan CI baru; R0–R7 kode
  tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 00:48 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 49005419056 sukses di commit `20eff03`
  (catatan pemantauan 00:42). Tidak ada kegagalan CI baru; R0–R7 kode
  tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 00:57 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 49006033356 sukses di commit `1770f41`
  (catatan pemantauan 00:48). Tidak ada kegagalan CI baru; R0–R7 kode
  tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 01:03 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 49006961585 sukses di commit `ab08df9`
  (catatan pemantauan 00:57). Tidak ada kegagalan CI baru; R0–R7 kode
  tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 01:14 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 49007851654 sukses di commit `7468ded`
  (catatan pemantauan 01:03). Tidak ada kegagalan CI baru; R0–R7 kode
  tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 01:18 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 49008728181 sukses di commit `9700822`
  (catatan pemantauan 01:14). Tidak ada kegagalan CI baru; R0–R7 kode
  tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 01:31 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 49009593192 sukses di commit `5719733`
  (catatan pemantauan 01:18). Tidak ada kegagalan CI baru; R0–R7 kode
  tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 01:38 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 49010507804 sukses di commit `b8203dc`
  (catatan pemantauan 01:31). Tidak ada kegagalan CI baru; R0–R7 kode
  tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 01:45 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 49011272168 sukses di commit `6e893f1`
  (catatan pemantauan 01:38). Tidak ada kegagalan CI baru; R0–R7 kode
  tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 01:48 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 49011272168 sukses di commit `6e893f1`
  (catatan pemantauan 01:38); run berikutnya 49011978484 di commit
  `ecebb86` (catatan 01:45) masih berjalan saat dicek, belum ada
  kegagalan. R0–R7 kode tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 01:53 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 49012226615 sukses di commit `ee8754a`
  (catatan pemantauan 01:48); run 49011978484 di `ecebb86` batal
  (tergantikan push berikutnya), bukan kegagalan kode. R0–R7 kode
  tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 02:03 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 49012226615 sukses di commit `ee8754a`
  (catatan pemantauan 01:53); run 49013012874 di `b62fa66`
  (catatan 01:56) masih berjalan saat dicek, belum ada kegagalan.
  R0–R7 kode tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 02:08 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 49013012874 sukses di commit `b62fa66`
  (catatan pemantauan 01:56); run 49013888360 di `3d2269b`
  (catatan 02:03) masih berjalan saat dicek, belum ada kegagalan.
  R0–R7 kode tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 02:13 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 49013012874 sukses di commit `b62fa66`
  (catatan pemantauan 01:56); run 49013888360 di `3d2269b` batal
  (tergantikan push berikutnya), bukan kegagalan kode; run
  49014356089 di `5974efb` (catatan 02:08) masih berjalan saat
  dicek, belum ada kegagalan. R0–R7 kode tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 02:18 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 49013012874 sukses di commit `b62fa66`
  (catatan pemantauan 01:56); run 49014356089 di `5974efb` batal
  (tergantikan push berikutnya), bukan kegagalan kode; run
  49014886305 di `2e81abb` (catatan 02:13) masih berjalan saat
  dicek, belum ada kegagalan. R0–R7 kode tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 02:23 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 49013012874 sukses di commit `b62fa66`
  (catatan pemantauan 01:56); run 49013888360, 49014356089, dan
  49014886305 batal (tergantikan push berikutnya), bukan kegagalan
  kode; run 49015368604 di `d42dc60` (catatan 02:18) masih berjalan
  saat dicek, belum ada kegagalan. R0–R7 kode tetap tuntas
  terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 02:28 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 49015368604 sukses di commit `d42dc60`
  (catatan pemantauan 02:18); run 49015942731 di `8c749bb`
  (catatan 02:23) masih berjalan saat dicek, belum ada kegagalan.
  R0–R7 kode tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 02:33 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 49015368604 sukses di commit `d42dc60`
  (catatan pemantauan 02:18); run 49015942731 di `8c749bb` batal
  (tergantikan push berikutnya), bukan kegagalan kode; run
  49016394238 di `6840bf1` (catatan 02:28) masih berjalan saat
  dicek, belum ada kegagalan. R0–R7 kode tetap tuntas
  terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 02:38 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 49015368604 sukses di commit `d42dc60`
  (catatan pemantauan 02:18); run 49015942731 dan 49016394238 batal
  (tergantikan push berikutnya), bukan kegagalan kode; run
  49016958497 di `854b953` (catatan 02:33) masih berjalan saat
  dicek, belum ada kegagalan. R0–R7 kode tetap tuntas
  terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 02:43 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 49015368604 sukses di commit `d42dc60`
  (catatan pemantauan 02:18); run 49015942731, 49016394238, dan
  49016958497 batal (tergantikan push berikutnya), bukan kegagalan
  kode; run 49017414346 di `ba1fb7d` (catatan 02:38) masih berjalan
  saat dicek, belum ada kegagalan. R0–R7 kode tetap tuntas
  terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 02:53 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 49017979456 sukses di commit `99b4934`
  (catatan pemantauan 02:43); tidak ada run gagal atau perubahan kode
  baru sejak itu. R0–R7 kode tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 03:03 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 49019007805 sukses di commit `3b11b59`
  (catatan pemantauan 02:53); tidak ada run gagal atau perubahan kode
  baru sejak itu. R0–R7 kode tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 03:08 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 49019947591 sukses di commit `a403485`
  (catatan pemantauan 03:03; job `uji` sukses); tidak ada run gagal
  atau perubahan kode baru sejak itu. R0–R7 kode tetap tuntas
  terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 03:13 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 49019947591 sukses di commit `a403485`
  (catatan pemantauan 03:03); run 49020718191 di `06a75fd`
  (catatan 03:08) masih berjalan saat dicek, belum ada kegagalan.
  R0–R7 kode tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 03:20 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 49020955885 sukses di commit `24604e5`
  (catatan pemantauan 03:13); run 49020718191 batal (tergantikan
  push berikutnya), bukan kegagalan kode; tidak ada perubahan kode
  baru sejak itu. R0–R7 kode tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 03:23 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 49020955885 sukses di commit `24604e5`
  (catatan pemantauan 03:13); run 49021609902 di `49bc674`
  (catatan 03:20) masih berjalan saat dicek, belum ada kegagalan.
  R0–R7 kode tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`;
  label "Latest" GitHub masih v1.1.4 dari branch lain, jadi unduhan
  uji revisi tetap langsung dari tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 03:28 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 49020955885 sukses di commit `24604e5`
  (catatan pemantauan 03:13); run 49021609902 di `49bc674` batal
  (tergantikan push berikutnya), bukan kegagalan kode; run
  49022012909 di `140f275` (catatan 03:23) masih berjalan saat
  dicek, belum ada kegagalan. R0–R7 kode tetap tuntas
  terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`;
  label "Latest" GitHub masih v1.1.4 dari branch lain, jadi unduhan
  uji revisi tetap langsung dari tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 03:33 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 49020955885 sukses di commit `24604e5`
  (catatan pemantauan 03:13); run 49021609902 dan 49022012909 batal
  (tergantikan push berikutnya), bukan kegagalan kode; run
  49022491856 di `65280f9` (catatan 03:28) masih berjalan saat
  dicek, belum ada kegagalan. R0–R7 kode tetap tuntas
  terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`;
  label "Latest" GitHub masih v1.1.4 dari branch lain, jadi unduhan
  uji revisi tetap langsung dari tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 03:38 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 49020955885 sukses di commit `24604e5`
  (catatan pemantauan 03:13); run 49021609902, 49022012909, dan
  49022491856 batal (tergantikan push berikutnya), bukan kegagalan
  kode; run 49023016020 di `bc7d23d` (catatan 03:33) masih berjalan
  saat dicek, belum ada kegagalan. R0–R7 kode tetap tuntas
  terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 03:43 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 49020955885 sukses di commit `24604e5`
  (catatan pemantauan 03:13); run 49021609902, 49022012909,
  49022491856, dan 49023016020 batal (tergantikan push berikutnya),
  bukan kegagalan kode; run 49023502342 di `232fedb` (catatan 03:38)
  masih berjalan saat dicek, belum ada kegagalan. R0–R7 kode tetap
  tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 03:48 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 49020955885 sukses di commit `24604e5`
  (catatan pemantauan 03:13); run 49021609902, 49022012909,
  49022491856, 49023016020, dan 49023502342 batal (tergantikan
  push berikutnya), bukan kegagalan kode; run 49024025704 di
  `53b33af` (catatan 03:43) masih berjalan saat dicek, belum ada
  kegagalan. R0–R7 kode tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 03:53 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 49020955885 sukses di commit `24604e5`
  (catatan pemantauan 03:13); run 49021609902, 49022012909,
  49022491856, 49023016020, 49023502342, dan 49024025704 batal
  (tergantikan push berikutnya), bukan kegagalan kode; run
  49024543586 di `dc44bd8` (catatan 03:48) masih berjalan saat
  dicek, belum ada kegagalan. R0–R7 kode tetap tuntas
  terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 03:58 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 49020955885 sukses di commit `24604e5`
  (catatan pemantauan 03:13); run 49021609902, 49022012909,
  49022491856, 49023016020, 49023502342, 49024025704, dan
  49024543586 batal (tergantikan push berikutnya), bukan kegagalan
  kode; run 49025053262 di `090a063` (catatan 03:53) masih berjalan
  saat dicek, belum ada kegagalan. R0–R7 kode tetap tuntas
  terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 04:03 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 49020955885 sukses di commit `24604e5`
  (catatan pemantauan 03:13); run 49021609902, 49022012909,
  49022491856, 49023016020, 49023502342, 49024025704, 49024543586,
  dan 49025053262 batal (tergantikan push berikutnya), bukan
  kegagalan kode; run 49025561049 di `5211e23` (catatan 03:58)
  masih berjalan saat dicek, belum ada kegagalan. R0–R7 kode tetap
  tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 04:08 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 49020955885 sukses di commit `24604e5`
  (catatan pemantauan 03:13); run catatan berikutnya batal
  (tergantikan push berikutnya), bukan kegagalan kode; run
  49026047624 di `10f5807` (catatan 04:03) masih berjalan saat
  dicek, belum ada kegagalan. R0–R7 kode tetap tuntas
  terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 04:13 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 49020955885 sukses di commit `24604e5`
  (catatan pemantauan 03:13); run catatan berikutnya batal
  (tergantikan push berikutnya), bukan kegagalan kode; run
  49026555048 di `c3ada5e` (catatan 04:08) masih berjalan saat
  dicek, belum ada kegagalan. R0–R7 kode tetap tuntas
  terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 04:18 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 49020955885 sukses di commit `24604e5`
  (catatan pemantauan 03:13); run catatan berikutnya batal
  (tergantikan push berikutnya), bukan kegagalan kode; run
  49027056161 di `05cb74f` (catatan 04:13) masih berjalan saat
  dicek, belum ada kegagalan. R0–R7 kode tetap tuntas
  terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 04:23 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 49020955885 sukses di commit `24604e5`
  (catatan pemantauan 03:13); run catatan berikutnya batal
  (tergantikan push berikutnya), bukan kegagalan kode; run
  49027580840 di `96cc09d` (catatan 04:18) masih berjalan saat
  dicek, belum ada kegagalan. R0–R7 kode tetap tuntas
  terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 04:38 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 49028085176 sukses di commit `9ddce44`;
  run catatan sebelumnya batal (tergantikan push berikutnya), bukan
  kegagalan kode. R0–R7 kode tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 04:43 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 49028085176 sukses di commit `9ddce44`;
  run 49029633292 di `c97f04d` (catatan 04:38) masih berjalan saat
  dicek, belum ada kegagalan. R0–R7 kode tetap tuntas
  terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 04:48 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 49028085176 sukses di commit `9ddce44`;
  run 49029633292 di `c97f04d` batal (tergantikan push berikutnya),
  bukan kegagalan kode; run 49030111999 di `8e8e9b2` (catatan
  04:43) masih berjalan saat dicek, belum ada kegagalan. R0–R7 kode
  tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 04:53 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 49028085176 sukses di commit `9ddce44`;
  run 49030111999 di `8e8e9b2` batal (tergantikan push berikutnya),
  bukan kegagalan kode; run 49030597769 di `67d4f92` (catatan
  04:48) masih berjalan saat dicek, belum ada kegagalan. R0–R7 kode
  tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 04:58 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 49028085176 sukses di commit `9ddce44`;
  run 49030597769 di `67d4f92` batal (tergantikan push berikutnya),
  bukan kegagalan kode; run 49031116772 di `db3146e` (catatan
  04:53) masih berjalan saat dicek, belum ada kegagalan. R0–R7 kode
  tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 05:03 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 49028085176 sukses di commit `9ddce44`;
  run 49031116772 di `db3146e` batal (tergantikan push berikutnya),
  bukan kegagalan kode; run 49031615853 di `9ada8f6` (catatan
  04:58) masih berjalan saat dicek, belum ada kegagalan. R0–R7 kode
  tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 05:08 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 49028085176 sukses di commit `9ddce44`;
  run 49031615853 di `9ada8f6` batal (tergantikan push berikutnya),
  bukan kegagalan kode; run 49032106799 di `01172f5` (catatan
  05:03) masih berjalan saat dicek, belum ada kegagalan. R0–R7 kode
  tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.
### 2026-12-13 05:13 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 49028085176 sukses di commit `9ddce44`;
  run 49032106799 di `01172f5` batal (tergantikan push berikutnya),
  bukan kegagalan kode; run 49032557581 di `7946a32` (catatan
  05:08) masih berjalan saat dicek, belum ada kegagalan. R0–R7 kode
  tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.


### 2026-12-13 05:23 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 49033083900 sukses di commit `0a8075d`
  (catatan pemantauan 05:13); run catatan sebelumnya batal
  (tergantikan push berikutnya), bukan kegagalan kode. R0–R7 kode
  tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 05:33 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 49034072380 sukses di commit `90480bc`
  (catatan pemantauan 05:23); run catatan sebelumnya batal
  (tergantikan push berikutnya), bukan kegagalan kode. R0–R7 kode
  tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 05:38 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 49034072380 sukses di commit `90480bc`
  (catatan pemantauan 05:23); run 49035053563 di `69a5deb`
  (catatan 05:33) masih berjalan saat dicek, belum ada kegagalan.
  R0–R7 kode tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 05:43 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 49034072380 sukses di commit `90480bc`
  (catatan pemantauan 05:23); run 49035053563 di `69a5deb` batal
  (tergantikan push berikutnya), bukan kegagalan kode; run
  49035571669 di `8504577` (catatan 05:38) masih berjalan saat
  dicek, belum ada kegagalan. R0–R7 kode tetap tuntas
  terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 05:48 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 49034072380 sukses di commit `90480bc`
  (catatan pemantauan 05:23); run 49035571669 di `8504577` batal
  (tergantikan push berikutnya), bukan kegagalan kode; run
  49036183925 di `26cd6ac` (catatan 05:43) masih berjalan saat
  dicek, belum ada kegagalan. R0–R7 kode tetap tuntas
  terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 05:53 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 49034072380 sukses di commit `90480bc`
  (catatan pemantauan 05:23); run 49036183925 di `26cd6ac` batal
  (tergantikan push berikutnya), bukan kegagalan kode; run
  49036505935 di `0b83755` (catatan 05:48) masih berjalan saat
  dicek, belum ada kegagalan. R0–R7 kode tetap tuntas
  terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 06:03 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 49037020090 sukses di commit `e1e77ba`
  (catatan pemantauan 05:53); run catatan sebelumnya batal
  (tergantikan push berikutnya), bukan kegagalan kode. R0–R7 kode
  tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 06:08 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 49037020090 sukses di commit `e1e77ba`
  (catatan pemantauan 05:53); run 49038091060 di `0b956ff`
  (catatan 06:03) masih berjalan saat dicek, belum ada kegagalan.
  R0–R7 kode tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.
### 2026-12-13 06:13 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 49037020090 sukses di commit `e1e77ba`
  (catatan pemantauan 05:53); run 49038091060 di `0b956ff` batal
  (tergantikan push berikutnya), bukan kegagalan kode; run
  49038552371 di `6079547` (catatan 06:08) masih berjalan saat
  dicek, belum ada kegagalan. R0–R7 kode tetap tuntas
  terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 06:28 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 49039037223 sukses di commit `6056de9`
  (catatan pemantauan 06:13); run 49038552371 di `6079547` batal
  (tergantikan push berikutnya), bukan kegagalan kode. R0–R7 kode
  tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.


### 2026-12-13 06:33 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 49039037223 sukses di commit `6056de9`
  (catatan pemantauan 06:13); run 49040361081 di `d0c8dec`
  (catatan 06:28) masih berjalan saat dicek, belum ada kegagalan.
  R0–R7 kode tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 06:38 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 49039037223 sukses di commit `6056de9`
  (catatan pemantauan 06:13); run 49040361081 di `d0c8dec` batal
  (tergantikan push berikutnya), bukan kegagalan kode; run
  49040859720 di `45f560f` (catatan 06:33) masih berjalan saat
  dicek, belum ada kegagalan. R0–R7 kode tetap tuntas
  terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 06:43 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 49039037223 sukses di commit `6056de9`
  (catatan pemantauan 06:13); run 49040859720 di `45f560f` batal
  (tergantikan push berikutnya), bukan kegagalan kode; run
  49041297446 di `054237b` (catatan 06:38) masih berjalan saat
  dicek, belum ada kegagalan. R0–R7 kode tetap tuntas
  terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 06:48 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 49039037223 sukses di commit `6056de9`
  (catatan pemantauan 06:13); run 49041297446 di `054237b` batal
  (tergantikan push berikutnya), bukan kegagalan kode; run
  49041752290 di `4ce07cc` (catatan 06:43) masih berjalan saat
  dicek, belum ada kegagalan. R0–R7 kode tetap tuntas
  terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 06:53 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 49039037223 sukses di commit `6056de9`
  (catatan pemantauan 06:13); run 49041752290 di `4ce07cc` batal
  (tergantikan push berikutnya), bukan kegagalan kode; run
  49042207996 di `7fed9e7` (catatan 06:48) masih berjalan saat
  dicek, belum ada kegagalan. R0–R7 kode tetap tuntas
  terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 06:58 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 49039037223 sukses di commit `6056de9`
  (catatan pemantauan 06:13); run 49042207996 di `7fed9e7` batal
  (tergantikan push berikutnya), bukan kegagalan kode; run
  49042671882 di `d1eaa6c` (catatan 06:53) masih berjalan saat
  dicek, belum ada kegagalan. R0–R7 kode tetap tuntas
  terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 07:03 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 49039037223 sukses di commit `6056de9`
  (catatan pemantauan 06:13); run 49042671882 di `d1eaa6c` batal
  (tergantikan push berikutnya), bukan kegagalan kode; run
  49043195411 di `7b0fab2` (catatan 06:58) masih berjalan saat
  dicek, belum ada kegagalan. R0–R7 kode tetap tuntas
  terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 07:08 WIB — Pemantauan: CI hijau, tidak ada perubahan baru

- CI branch `muse` run 49039037223 sukses di commit `6056de9`
  (catatan pemantauan 06:13); run 49043195411 di `7b0fab2` batal
  (tergantikan push berikutnya), bukan kegagalan kode; run
  49043601715 di `9048b7a` (catatan 07:03) masih berjalan saat
  dicek, belum ada kegagalan. R0–R7 kode tetap tuntas
  terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 07:13 WIB — Pemantauan: CI hijau di head terbaru

- CI branch `muse` run 49044071399 sukses di commit `5b3fbc8`
  (catatan pemantauan 07:08); run ini menunggu CI itu selesai
  sebelum mencatat, agar push catatan tidak membatalkannya.
  R0–R7 kode tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 07:30 WIB — Pemantauan: CI hijau di head terbaru

- CI branch `muse` run 49045297278 sukses di commit `c0b34d1`
  (catatan pemantauan 07:13); run ini menunggu CI itu selesai
  sebelum mencatat, agar push catatan tidak membatalkannya.
  R0–R7 kode tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 07:37 WIB — Pemantauan: CI hijau di head terbaru

- CI branch `muse` run 49046037840 sukses di commit `4ae601f`
  (catatan pemantauan 07:30); run ini menunggu CI itu selesai
  sebelum mencatat, agar push catatan tidak membatalkannya.
  R0–R7 kode tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 07:43 WIB — Pemantauan: CI hijau di head terbaru

- CI branch `muse` run 49046694514 sukses di commit `92d09c2`
  (catatan pemantauan 07:37); run ini menunggu CI itu selesai
  sebelum mencatat, agar push catatan tidak membatalkannya.
  R0–R7 kode tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.

### 2026-12-13 07:48 WIB — Pemantauan: CI hijau di head terbaru

- CI branch `muse` run 49047233901 sukses di commit `43b9cb9`
  (catatan pemantauan 07:43); tidak ada kegagalan baru.
  R0–R7 kode tetap tuntas terverifikasi.
- Rilis tidak berubah: APK revisi tetap **PAKAR v1.2.0** tag `v1.2.0`
  (`PAKAR-v1.2.0.apk` 9.056.303 byte); label "Latest" GitHub masih
  v1.1.4 dari branch lain, jadi unduhan uji revisi tetap langsung dari
  tag `v1.2.0` (flaky butir 62).
- Penunggu manusia tidak berubah: uji HP `docs/UJI_MANUAL.md`, migration
  modul 1 live, cleanup akun contoh, rotasi secret/token, DJKI, merge
  main. Interval belum siap dimatikan sampai uji HP dan migration live
  terbukti.
