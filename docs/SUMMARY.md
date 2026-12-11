# PAKAR — com.aistudio.pakar.umpkuw 1.0

APK: `~/workspace/user/files/base_0_1zc1.apk`, 31.156.585 byte,
SHA-256 `a4f96b8badecaab08cbc86a5bbbd0e92cf691b45d345f732c0761679b9f57ce0`.
Analisis statis 2026-12-11 (apktool 3.0.3, jadx 1.5.6, analyzer v3). Tidak diinstall,
tidak dijalankan.

## Identitas

- Label: PAKAR (Platform Aplikasi Kanker) — aplikasi edukasi kanker payudara dari
  Universitas Muhammadiyah PKU Surakarta. Tagline: "Edukasi hari ini, untuk kesehatan esok."
  Disclaimer di about: bersifat edukasi, tidak menggantikan konsultasi tenaga kesehatan.
- Package `com.aistudio.pakar.umpkuw`, versionName 1.0, versionCode 1.
- minSdk 24, targetSdk 36, compileSdk 36, AGP 9.1.1, launcher `com.example.MainActivity`.
- Indikasi kuat hasil generate Google AI Studio: package `com.aistudio.*` + suffix acak,
  Firebase project `gen-lang-client-0443375992`, seluruh kode aplikasi di `com.example`.

## Isi / fitur (dari struktur kode `com.example`, 60 class non-sintetik)

- Auth: Google Sign-In, Firebase Auth, akun lokal (Room + PasswordHasher PBKDF2+salt),
  biometrik (USE_BIOMETRIC/USE_FINGERPRINT), sesi DataStore.
- Materi edukasi: modul materi, gejala yang bisa di-expand, info gen, referensi.
- Kuis: soal, sesi kuis, riwayat attempt, ekspor hasil kuis ke PDF.
- Progress belajar + riwayat, panduan (guide), profil, splash, home.
- Sinkron cloud: Firestore (profil user, progress, attempt kuis) via FirestoreSyncRepository.
- UI Jetpack Compose, MVVM (AuthViewModel, UserSessionViewModel), Room, DataStore.
- Komponen: 10 activity, 4 service, 1 receiver, 3 provider. Exported: MainActivity,
  Firebase GenericIdpActivity + RecaptchaActivity, ComponentActivity,
  Compose PreviewActivity (sisa debug), GMS RevocationBoundService, ProfileInstallReceiver.
- Izin (6, tidak ada yang berbahaya): INTERNET, ACCESS_NETWORK_STATE, USE_BIOMETRIC,
  USE_FINGERPRINT, READ_GSERVICES, DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION (signature).
- Native: hanya libandroidx.graphics.path + libdatastore_shared_counter, 4 ABI.
- Tidak ada URL hardcode di kode aplikasi; jaringan lewat Firebase/Firestore SDK.

## Pipeline

- apktool decode exit 0: 12 dex, 39.724 file smali, decode 670 MB.
- jadx exit 3 (parsial, normal): 21.293 class, 270 error, 226 method di 144 class gagal.
- Analyzer v3 exit 0 dalam 102,9 dtk: 6 temuan. Call graph lengkap 39.724 class smali
  (2.286 aplikasi), 46.739 edge. Ghidra dilewati (tidak ada GHIDRA_HOME); native hanya
  library AndroidX standar.
- Obfuscation: tidak ada (R8 tidak terdeteksi, rasio nama pendek 0,4%). Kode terbaca penuh.

## Temuan keamanan

- HIGH `signing.debug_cert`: ditandatangani sertifikat Android Debug (V2 saja) dan
  `debuggable=true` (BuildConfig BUILD_TYPE=debug). Ini build debug, bukan rilis:
  siapa pun yang pegang APK bisa inspect/debug. Jangan distribusi ke publik apa adanya;
  untuk rilis perlu keystore sendiri + build release.
- MEDIUM `secret.google_api_key` + `secret.hardcoded_credential` (duplikat aturan yang sama):
  Google API key Firebase di `res/values/strings.xml`. Itu pola standar Firebase; risiko
  sebenarnya tergantung pembatasan API key dan Firestore Security Rules, yang tidak bisa
  dicek dari APK. Nilai kunci tidak dicatat di sini.
- `allow_backup=true`: data aplikasi bisa ikut backup/adb backup.
- Compose `PreviewActivity` ikut terbawa (sisa tooling debug).
- INFO: 8 library native standar; 226 method gagal didekompilasi; "private key PEM" di
  gRPC CertificateUtils adalah false positive (string parser sertifikat).
- Positif: PasswordHasher pakai PBKDF2 + salt + iterasi (bukan hash polos); tidak ada
  network security config dan cleartext mati secara default di targetSdk 36; tidak ada
  izin berbahaya.

## Lokasi hasil

- `work/apktool/` decode, `work/jadx/` sumber Java, `work/manifest.json`,
  `work/index/` (findings.jsonl, summary.json, index.sqlite), `work/logs/`.
