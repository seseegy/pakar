# info.md — PAKAR versi sebelumnya: sampai mana, isinya apa, dependensinya apa

Analisis source PAKAR hasil ekspor AI Studio (zip yang diterima 2026-12-12), dibaca
seluruhnya secara bertahap: build config, data layer, repository, viewmodel, semua
layar, util, rules, dan tes. APK pendampingnya versi 1.0 (versionCode 1), package
`com.aistudio.pakar.umpkuw`, namespace `com.example`, ditandatangani sertifikat debug.

## 1. Ringkasan keadaan

- Aplikasi pasien sudah berfungsi utuh di permukaan: splash, daftar/masuk lokal,
  masuk Google, panduan, beranda, 4 modul materi (17 bagian), kuis 14 pernyataan,
  hasil + kunci jawaban, progress, riwayat, profil, tentang, sumber, ekspor PDF,
  bagikan file APK.
- Belum ada sisi pemilik/admin sama sekali. Tidak ada dashboard, tidak ada peran
  admin, tidak ada cara resmi melihat data semua pasien dari aplikasi.
- Data terbagi dua dunia: akun lokal hanya di HP (Room), akun Google di Firestore.
  Ini akar masalah kebutuhan dosen soal server.
- Belum siap rilis: package masih bawaan AI Studio, sertifikat debug, minify mati,
  versi 1.0, tidak ada CI, tidak ada mekanisme update.
- Isi materi dan kuis sudah sesuai dokumen revisi pada pokoknya, dengan beberapa
  penyimpangan yang dicatat di `wrong.md`.

## 2. Struktur proyek

Satu modul `:app`, Kotlin + Jetpack Compose, MVVM sederhana tanpa DI framework.
31 file Kotlin, sekitar 8.900 baris.

```
app/src/main/java/com/example/
  MainActivity.kt                  20 baris, edge-to-edge, PakarTheme + PakarAppRoot
  data/content/PakarContent.kt     426  seluruh isi: modul, kuis, referensi, panduan
  data/local/PakarDatabase.kt      116  Room: 3 entity + DAO
  data/local/PasswordHasher.kt      45  PBKDF2WithHmacSHA256
  data/local/SessionPreferences.kt  59  DataStore sesi
  data/remote/FirestoreModels.kt    48  3 model dokumen Firestore
  data/remote/FirestoreSyncRepository.kt 300  baca/tulis Firestore
  data/remote/FirestoreErrorHandler.kt    53  log error JSON
  data/repository/PakarRepository.kt      506  cabang LOCAL vs GOOGLE di semua operasi
  ui/PakarAppRoot.kt               645  gerbang sesi, navigasi, bottom bar/rail
  ui/auth/GoogleAuthHelper.kt      115  Credential Manager + Firebase Auth
  ui/components/PakarBranding.kt   450  badge, logo kampus, avatar, kartu ilustrasi
  ui/screens/AuthScreens.kt        794  masuk, daftar, lupa password
  ui/screens/GuideScreen.kt        208  tata cara 4 langkah
  ui/screens/HomeScreen.kt         360  beranda
  ui/screens/MaterialsScreens.kt   927  hub materi, overview modul, detail bagian
  ui/screens/QuizScreens.kt        915  kuis + hasil + lembar jawaban
  ui/screens/ProgressAndHistoryScreens.kt 554 progress + riwayat
  ui/screens/ProfileAndInfoScreens.kt     867 profil, tentang, sumber, bagikan APK
  ui/theme/Color.kt Theme.kt Type.kt      palet pink, skema terang, Poppins + Inter
  ui/viewmodel/AuthViewModel.kt    168  gerbang sesi + feedback form
  ui/viewmodel/UserSessionViewModel.kt 240 progress, kuis, PDF, dialog selesai
  util/AppFileSharer.kt            195  salin/bagikan/simpan file APK sendiri
  util/PdfQuizExporter.kt          590  PDF A4 2 halaman hasil kuis
```

Di luar `app/`: `firestore.rules`, `firestore.test.js` (tes rules 199 baris),
`firebase.json` (database bernama khusus + emulator), `firebase-blueprint.json`
(skema entitas), `metadata.json` (deklarasi kemampuan Gemini, tidak dipakai),
`.env.example` (GEMINI_API_KEY terkomentar), `public/assets` (sisa AI Studio),
README bawaan AI Studio.

Resource: 10 ilustrasi JPG gaya clay 3D (396–648 KB per file), logo UM PKU PNG,
ikon aplikasi JPG, font `poppins.ttf` (16 KB) dan `inter.ttf` (68 KB), ikon launcher
mipmap semua densitas. Total APK sekitar 31 MB.

## 3. Fitur: sudah ada vs belum

Sudah ada dan terhubung:

- Auth lokal username/password (daftar, masuk, atur ulang password).
- Auth Google via Credential Manager, profil dibuat otomatis di Firestore.
- Panduan tata cara yang muncul setelah masuk, bisa dibuka lagi dari profil.
- Materi 4 modul, 17 bagian, ilustrasi per bagian, kartu gejala yang bisa dibuka,
  lembar info gen BRCA1/BRCA2/TP53, sitasi per bagian, pop-up materi selesai.
- Kuis 14 pernyataan, navigasi soal bebas, indikator nomor, konfirmasi selesai,
  skor persen, kategori, lembar jawaban + kunci, ulangi kuis.
- Progress keseluruhan dari 5 bagian dan per modul, riwayat materi dan kuis.
- Ekspor hasil kuis PDF A4 2 halaman, tersimpan ke Downloads/PAKAR, bisa dibagikan.
- Profil: ganti nama, bantuan, tentang, sumber dengan pencarian, bagikan APK, keluar.
- Tata letak adaptif: bottom navigation di HP, navigation rail di layar lebar.

Belum ada:

- Sisi pemilik/admin, daftar pasien, rekap, ekspor data penelitian.
- Sinkronisasi akun lokal ke server dalam bentuk apa pun.
- Persetujuan penggunaan data penelitian (informed consent) di aplikasi.
- Hapus akun, hapus data, unduh data pribadi.
- Notifikasi, pengingat kontrol, mode gelap, pilihan ukuran huruf.
- Analitik, crash reporting, remote config, update aplikasi.
- Tes UI/instrumentasi yang nyata (hanya template contoh).

## 4. Dependensi dan kestabilannya

Toolchain: Gradle 9.3.1, AGP 9.1.1, Kotlin 2.4.21, KSP 2.3.5, compileSdk 36.1,
targetSdk 36, minSdk 24, Java 11. Ini kombinasi sangat baru; AGP 9 dan Kotlin 2.4
bukan pasangan yang lazim teruji lama di lapangan.

| Dependensi | Versi | Dipakai | Penilaian |
|---|---|---|---|
| Compose BOM | 2024.09.00 | ya | Tertinggal jauh dibanding Kotlin/AGP-nya. Material3 dan UI dari BOM lama dipasangkan compiler Compose Kotlin 2.4.21. Rawan ketidakcocokan halus. |
| Navigation Compose | 2.8.9 | ya | Stabil, jalur umum. |
| Lifecycle | 2.8.7 | ya | Stabil. |
| Activity Compose | 1.10.1 | ya | Stabil. |
| Room | 2.7.0 | ya | Stabil. `exportSchema=false`, tanpa migrasi. |
| DataStore Preferences | 1.1.7 | ya | Stabil. |
| Coroutines | 1.10.2 | ya | Stabil. |
| Firebase BOM | 35.1.0 | Auth + Firestore | Baru. AppCheck dan Firebase AI ada di katalog tetapi terkomentar, tidak dipakai. |
| Credentials + Google ID | 1.5.0 / 1.1.1 | ya | Jalur resmi pengganti Google Sign-In lama. Butuh SHA-1 yang benar. |
| Material Icons Extended | dari BOM | ya | Sangat besar untuk kebutuhan belasan ikon; menggemukkan APK, minify mati jadi tidak terpangkas. |
| Coil, Retrofit, OkHttp, Moshi, CameraX, Location, Accompanist | berbagai | tidak, terkomentar | Sisa template AI Studio. Tidak masuk APK, tetapi mengotori katalog dan membingungkan pembaca. |
| Secrets Gradle Plugin | 2.0.1 | terpasang | Tidak ada secret yang benar-benar dipakai. Sisa template. |
| Robolectric | 4.16.1 | tes | Ada, tetapi tesnya hanya contoh template. |
| JUnit, Espresso | 4.13.2 / 3.7.0 | tes | Standar. |

Kesimpulan kestabilan: pustaka intinya jalur resmi dan stabil, tetapi kombinasinya
tidak seimbang. Toolchain paling baru, Compose BOM tertua di antara semuanya.
Untuk pembangunan ulang, samakan generasi versinya dan buang katalog sisa template.

## 5. Tes yang ada

- `PakarUnitTest` (81 baris, 4 tes): jumlah modul/bagian, 14 soal dan kuncinya,
  perhitungan skor dan kategori, 13 referensi alfabetis. Ini tes isi yang berguna.
- `ExampleUnitTest`, `ExampleRobolectricTest`, `ExampleInstrumentedTest`: template.
- `firestore.test.js`: tes rules dengan emulator, skenario pemilik vs bukan pemilik.
  Tidak diketahui pernah dijalankan terhadap project aslinya atau tidak.
- Tidak ada tes repository, viewmodel, navigasi, PDF, atau UI. Tidak ada CI.

## 6. Keadaan rilis

- `isMinifyEnabled=false`, shrink tidak aktif, `allowBackup=true` dengan aturan
  backup kosong bawaan template.
- Signing release menunjuk `my-upload-key.jks` dari environment, file-nya tidak ada
  di source. Debug memakai `debug.keystore` di root proyek.
- APK yang beredar adalah build debug. Fitur "Bagikan Aplikasi" menyalin APK yang
  sedang terpasang, jadi yang menyebar ke pasien adalah build debug yang sama.
- Tidak ada versioning lanjutan, changelog, atau saluran update. Pasien yang sudah
  memasang versi ini tidak bisa diperbarui rapi ke versi final karena package dan
  sertifikatnya akan berbeda.
