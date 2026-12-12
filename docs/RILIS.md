# Rilis PAKAR: keystore dan APK bertanda tangan

Panduan untuk pemilik (plan.md langkah 8.1 dan 8.2). Keystore adalah "stempel" aplikasi.
Semua pembaruan PAKAR berikutnya **harus** ditandatangani dengan keystore yang sama;
bila keystore atau kata sandinya hilang, aplikasi tidak bisa diperbarui dengan identitas
yang sama. Keystore **tidak pernah** dimasukkan ke repo (repo ini publik).

## 1. Membuat keystore (sekali saja)

Di komputer pemilik, dengan Java terpasang (`keytool` ikut Java):

```
keytool -genkeypair -v -keystore pakar-rilis.jks -alias pakar \
  -keyalg RSA -keysize 4096 -validity 10000
```

- Isi kata sandi yang kuat dan catat. Isian nama/organisasi boleh nama pemilik (SNR).
- Atau lewat Android Studio: **Build → Generate Signed App Bundle / APK → APK →
  Create new…**
- Simpan `pakar-rilis.jks` **di luar folder repo**, misalnya `~/kunci/pakar-rilis.jks`.
- Buat **dua cadangan** di tempat berbeda (misalnya flashdisk dan penyimpanan cloud
  pribadi), dan simpan kata sandinya di pengelola kata sandi.

## 2. Memberi tahu build di mana keystore berada

Pilih salah satu.

**a. Berkas `keystore.properties`** di akar repo (sudah diabaikan git):

```
storeFile=/home/nama/kunci/pakar-rilis.jks
storePassword=KATA_SANDI_KEYSTORE
keyAlias=pakar
keyPassword=KATA_SANDI_KUNCI
```

**b. Variabel lingkungan** (cocok untuk satu kali build):

```
export PAKAR_KEYSTORE_FILE=/home/nama/kunci/pakar-rilis.jks
export PAKAR_KEYSTORE_PASSWORD=...
export PAKAR_KEY_ALIAS=pakar
export PAKAR_KEY_PASSWORD=...
```

`local.properties` juga harus berisi `sdk.dir`, `supabase.url`, dan `supabase.anonKey`;
tanpa dua yang terakhir, aplikasi menampilkan "Aplikasi belum terhubung ke server".

## 3. Membangun APK rilis

```
./gradlew assembleRelease
```

- Hasil: `app/build/outputs/apk/release/app-release.apk`.
- Bila yang muncul `app-release-unsigned.apk`, keystore tidak terbaca (periksa langkah 2).
- Build rilis memakai R8 (kode dan sumber daya dikecilkan, ±8 MB), tidak bisa di-debug,
  cadangan data mati, dan hanya memakai HTTPS.

## 4. Memeriksa tanda tangan

```
$ANDROID_HOME/build-tools/36.0.0/apksigner verify --print-certs app/build/outputs/apk/release/app-release.apk
```

Catat baris `certificate SHA-256 digest`. Sidik jari ini dipakai bila nanti Google
Sign-In diaktifkan, dan sebagai bukti identitas APK yang dicatatkan hak ciptanya.

## 5. Memasang di HP

1. Bila versi debug pernah dipasang, **hapus dulu** (tanda tangannya berbeda, Android
   menolak memasang di atasnya).
2. Kirim `app-release.apk` ke HP, buka, izinkan "pasang dari sumber ini".
3. Jalankan daftar periksa `docs/UJI_MANUAL.md`.

## 6. Pembaruan berikutnya

Naikkan `versionCode` (bilangan bulat, selalu bertambah) dan `versionName` (misalnya
`1.0.1`) di `app/build.gradle.kts`, lalu ulangi langkah 3 dengan keystore yang sama.

## Catatan uji jalur tanda tangan

Pengembang menguji konfigurasi ini dengan keystore **sekali pakai** (bukan keystore
rilis) pada 2026-12-12: APK bertanda tangan terverifikasi `apksigner`, `debuggable`
tidak ada, `allowBackup=false`, `usesCleartextTraffic=false`. Keystore uji dan APK-nya
langsung dihapus.
