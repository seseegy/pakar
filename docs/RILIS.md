# Rilis PAKAR: keystore dan APK bertanda tangan

> **Cara utama sekarang: rilis otomatis lewat GitHub Actions (bagian 0).** Bagian 1–6
> tetap berlaku bila ingin membangun APK rilis di komputer sendiri.

## 0. Rilis otomatis ke GitHub Releases

Keystore rilis sudah dibuat pengembang (RSA 4096, alias `pakar`, berlaku sampai 2054,
sidik jari SHA-256 `f687a22f…1e3822`) dan diserahkan ke pemilik **di luar repo**, beserta
berkas berisi nilai secret. Keystore dan kata sandinya **tidak ada** di repo ini.

### 0.1 Mengisi secret (sekali saja)

GitHub → repo `pakar` → **Settings → Secrets and variables → Actions → New repository
secret**. Buat tujuh secret berikut, nilainya disalin dari berkas yang diserahkan:

| Nama secret | Isi |
|---|---|
| `PAKAR_KEYSTORE_BASE64` | Isi keystore dalam bentuk base64 (satu baris panjang) |
| `PAKAR_KEYSTORE_PASSWORD` | Kata sandi keystore |
| `PAKAR_KEY_ALIAS` | `pakar` |
| `PAKAR_KEY_PASSWORD` | Kata sandi kunci (sama dengan kata sandi keystore) |
| `SUPABASE_URL` | URL project Supabase pakar-muse |
| `SUPABASE_ANON_KEY` | Kunci anon/publishable Supabase pakar-muse |
| `PAKAR_GOOGLE_WEB_CLIENT_ID` | Web Client ID Google (Login Google, revisi R4) |

### 0.2 Menerbitkan rilis

Pilih salah satu:

- **Dari GitHub:** tab **Actions → Rilis APK → Run workflow**, pilih branch `muse`
  untuk build revisi, isi versi (misalnya `1.2.0`), lalu **Run workflow**.
- **Dari terminal:** `git tag v1.2.0 && git push origin v1.2.0` (tag menunjuk commit
  branch `muse`).

Versi `1.0.0` dan `1.1.x` sudah terbit dari branch lain; build revisi branch `muse`
memakai versi di atasnya (mulai `1.2.0`) agar tidak tertukar dan bisa dipasang di atas
versi lama. Jangan menerbitkan dua build berbeda dengan nomor versi yang sama.

Workflow (`.github/workflows/rilis.yml`) menjalankan unit test dan lint, membangun APK
rilis bertanda tangan, memeriksa tanda tangannya, lalu membuat rilis `PAKAR v1.2.0`
berisi `PAKAR-v1.2.0.apk` dan checksum SHA-256-nya. Kode versi dihitung dari nomor
versi (`1.2.3` → `10203`), sehingga setiap rilis baru bisa dipasang di atas versi lama.
Bila ada secret yang belum diisi, workflow berhenti dengan pesan nama secret-nya.

**Perhatian:** repo ini publik, jadi halaman rilis juga publik. Siapa pun yang tahu
tautannya bisa mengunduh APK dan mendaftar. Bagikan tautan hanya ke responden, dan
periksa daftar pasien di dashboard admin.

### 0.3 Pemeriksaan otomatis

`.github/workflows/ci.yml` berjalan di setiap push ke `opencode`/`main`/`muse` dan
setiap pull request: unit test, lint, dan build debug. Konfigurasi server dan Web
Client ID Google dibaca dari secret `PAKAR_SUPABASE_URL`, `PAKAR_SUPABASE_ANON_KEY`,
dan `PAKAR_GOOGLE_WEB_CLIENT_ID`; nilainya tidak ditulis ke repo.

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

`local.properties` juga harus berisi `sdk.dir`, `supabase.url`, `supabase.anonKey`,
dan `google.webClientId` (Login Google);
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

Lewat GitHub Actions: cukup terbitkan versi yang lebih tinggi (bagian 0.2). Untuk build
di komputer sendiri, isi `PAKAR_VERSION_NAME` (misalnya `1.0.1`) dan
`PAKAR_VERSION_CODE` (misalnya `10001`) sebagai variabel lingkungan, lalu ulangi langkah 3
dengan keystore yang sama.

## Catatan uji jalur tanda tangan

Pengembang menguji konfigurasi ini dengan keystore **sekali pakai** (bukan keystore
rilis) pada 2026-12-12: APK bertanda tangan terverifikasi `apksigner`, `debuggable`
tidak ada, `allowBackup=false`, `usesCleartextTraffic=false`. Keystore uji dan APK-nya
langsung dihapus.
