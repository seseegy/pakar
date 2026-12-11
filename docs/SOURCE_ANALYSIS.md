# Bedah Source PAKAR

Source: `~/workspace/user/files/pakar_0_zrzf.zip` (7.556.819 byte, SHA-256
`8d2816af861f01e22ead309186e047a162bd7ab07013d2d2e6e0450f997df159`), ekspor AI Studio,
136 file, diekstrak ke `source/` di folder analisis ini. Analisis statis 2026-12-12,
tanpa build (sandbox tidak bisa Gradle). Hasil analisis APK di `SUMMARY.md` tidak diubah.

Konteks: aplikasi skripsi pacar Udin (Universitas Muhammadiyah PKU Surakarta). Dosen
meminta (1) server agar pemilik bisa melihat semua data pasien, (2) pencatatan hak cipta
DJKI kategori Program Komputer (lihat `HAK_CIPTA_RESEARCH.md`).

## Struktur dan fitur

- Android Kotlin + Jetpack Compose, MVVM, Navigation Compose. 32 file Kotlin, seluruh
  kode aplikasi di package `com.example`.
- Layar: Splash, Auth (Google Sign-In + akun lokal username/password), Guide/onboarding,
  Home, Materi, Progress, Profil, Kuis, Hasil Kuis, Riwayat, Tentang, Referensi.
- Konten hardcode di `PakarContent.kt`: 4 modul materi (1 Kenali Kanker Payudara,
  2 Kenali Kondisimu, 3 Perawatan dan Dukungan, 4 Gaya Hidup dan Kesejahteraan),
  info gen BRCA1/BRCA2/TP53, gejala expandable, referensi, dan kuis 14 soal benar/salah.
  Kategori skor: Baik >= 76, Cukup >= 56, Kurang < 56.
- Ekspor hasil kuis ke PDF + share (FileProvider). Logo UM PKU Surakarta di `public/`.
- Gemini API dinyatakan di `metadata.json` (MAJOR_CAPABILITY_SERVER_SIDE_GEMINI_API)
  tetapi tidak dipakai di kode: `firebase.ai` dikomentari, `GEMINI_API_KEY` di
  `.env.example` dikomentari, tidak ada panggilan Gemini. Retrofit/OkHttp juga dikomentari.
- Tes: unit test + Robolectric + instrumented test contoh, `firestore.test.js` untuk rules.

## Data lokal vs cloud

Lokal (Room `pakar_education_db` v1 + DataStore sesi):

- `local_users`: userId, fullName, username, usernameLower (unik), passwordHash,
  passwordSalt (PBKDF2), authProvider, onboardingCompleted, createdAtMillis.
- `learning_progress`: userId+optionId, moduleId, completed, completedAtMillis.
- `quiz_attempts`: attemptId, userId, fullName, username, correctCount, wrongCount,
  scorePercent, category, answersCsv, completedAtMillis.

Cloud (Firestore, database bernama `ai-studio-android-pakar-7654016f-...`, bukan default):

- `users/{uid}`: userId, fullName, username, authProvider (harus "GOOGLE"),
  onboardingCompleted, createdAt, updatedAt.
- `users/{uid}/learning_progress/{optionId}`: userId, moduleId (1-4), optionId,
  completed, completedAt, updatedAt.
- `users/{uid}/quiz_attempts/{attemptId}`: userId, fullName, username, correctCount,
  wrongCount (jumlah harus 14), scorePercent, category (Baik/Cukup/Kurang),
  answers (14 item), completedAtMillis, createdAt.

`google-services.json` menunjuk project yang sama dengan APK:
`gen-lang-client-0443375992`, client package `com.aistudio.pakar.umpkuw`.
Nilai API key tidak dicatat di sini.

## Temuan kunci untuk kebutuhan "server"

Sinkronisasi hanya untuk akun Google. Di `PakarRepository.kt` semua penulisan bercabang:
`AuthProvider.GOOGLE` -> Firestore, `AuthProvider.LOCAL` -> Room saja. Akun lokal
(username/password) tidak pernah mengunggah profil, progress, maupun hasil kuis.
Pasien yang daftar pakai akun lokal tidak terlihat sama sekali oleh pemilik.

`firestore.rules` ketat owner-only: `users/{userId}` hanya bisa di-get pemiliknya,
`list` dilarang untuk semua, subcollection hanya pemilik, default deny. Artinya dashboard
web biasa dengan client SDK tidak bisa menampilkan semua pasien. Jalur yang bisa:

1. Firebase Console dengan akun pemilik project (data mentah, tanpa bangun apa pun).
2. Backend kecil dengan Firebase Admin SDK + service account (melewati rules), dashboard
   membaca lewat backend itu.
3. Ubah rules: tambah pengecualian admin (custom claim atau email pemilik) untuk
   read/list, lalu dashboard web login sebagai admin. Perlu deploy rules ke project.
4. Semua jalur butuh akses pemilik project `gen-lang-client-0443375992`. Tanpa itu,
   tidak ada data yang bisa diambil.

Kesimpulan: dashboard admin web di atas Firestore yang sudah ada itu cukup, tidak perlu
server/database baru. Tetapi dua hal harus dibereskan: (a) akses pemilik project +
jalur admin (rules/Admin SDK/console), termasuk menyebut named database-nya di
konfigurasi dashboard; (b) pasien akun lokal — pilihannya arahkan pasien login Google
saja, atau ubah aplikasi agar akun lokal ikut sinkron (mis. Firebase Auth email/password
atau anonymous + unggah data lokal). Data yang sudah tersedia untuk ditampilkan ke
pemilik (pengguna Google): nama lengkap, username, status onboarding, tanggal daftar,
progress per materi, dan seluruh riwayat kuis (skor, kategori, jawaban per soal, waktu).

## Yang harus dibereskan untuk versi final / hak cipta

- `applicationId` masih `com.aistudio.pakar.umpkuw`, namespace `com.example`. Ganti ke
  package resmi (mis. `id.ac.umpku.pakar`): perlu daftarkan app baru di Firebase,
  `google-services.json` baru, dan SHA-1 keystore release untuk Google Sign-In.
- Signing: belum ada keystore di source. Config release mengharapkan
  `my-upload-key.jks` + password dari environment (template AI Studio); APK kemarin
  ditandatangani debug. Buat keystore release milik sendiri dan simpan baik-baik.
- `buildTypes.release`: `isMinifyEnabled = false`, shrink belum aktif. Untuk rilis
  nyalakan minify + shrinkResources; debuggable otomatis mati di release.
- `allowBackup = true` di manifest: pertimbangkan `false` untuk data pasien.
- Naikkan versionCode/versionName dari 1 / 1.0 untuk versi final yang dicatatkan.
- Bahan contoh ciptaan (PDF cover + program + manual, maks 20 MB) bisa disusun dari
  source ini: cover judul PAKAR + nama pencipta + logo kampus, potongan kode awal-akhir
  (mis. `MainActivity.kt`, `PakarContent.kt`, `PakarDatabase.kt`), manual penggunaan
  dari alur Guide + layar-layar aplikasi. Screenshot tampilan perlu diambil dari HP.
