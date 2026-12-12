# Rilis PAKAR: keystore dan APK bertanda tangan

> **Cara utama sekarang: rilis otomatis lewat GitHub Actions (bagian 0).** Bagian 1–6
> tetap berlaku bila ingin membangun APK rilis di komputer sendiri.

## 0. Rilis otomatis ke GitHub Releases

Keystore rilis sudah dibuat pengembang (RSA 4096, alias `pakar`, berlaku sampai 2054,
sidik jari SHA-256 `f687a22f…1e3822`) dan diserahkan ke pemilik **di luar repo**, beserta
berkas berisi nilai secret. Keystore dan kata sandinya **tidak ada** di repo ini.

### 0.1 Mengisi secret (sekali saja)

GitHub → repo `pakar` → **Settings → Secrets and variables → Actions → New repository
secret**. Buat enam secret berikut, nilainya disalin dari berkas yang diserahkan:

| Nama secret | Isi |
|---|---|
| `PAKAR_KEYSTORE_BASE64` | Isi keystore dalam bentuk base64 (satu baris panjang) |
| `PAKAR_KEYSTORE_PASSWORD` | Kata sandi keystore |
| `PAKAR_KEY_ALIAS` | `pakar` |
| `PAKAR_KEY_PASSWORD` | Kata sandi kunci (sama dengan kata sandi keystore) |
| `SUPABASE_URL` | URL project Supabase |
| `SUPABASE_ANON_KEY` | Kunci anon Supabase |

### 0.2 Menerbitkan rilis

Pilih salah satu:

- **Dari GitHub:** tab **Actions → Rilis APK → Run workflow**, pilih branch, isi versi
  (misalnya `1.0.0`), lalu **Run workflow**.
- **Dari terminal:** `git tag v1.0.0 && git push origin v1.0.0`.

Workflow (`.github/workflows/rilis.yml`) menjalankan unit test dan lint, membangun APK
rilis bertanda tangan, memeriksa tanda tangannya, lalu membuat rilis `PAKAR v1.0.0`
berisi `PAKAR-v1.0.0.apk` dan checksum SHA-256-nya. Kode versi dihitung dari nomor
versi (`1.2.3` → `10203`), sehingga setiap rilis baru bisa dipasang di atas versi lama.
Bila ada secret yang belum diisi, workflow berhenti dengan pesan nama secret-nya.

**Perhatian:** repo ini publik, jadi halaman rilis juga publik. Siapa pun yang tahu
tautannya bisa mengunduh APK dan mendaftar. Bagikan tautan hanya ke responden, dan
periksa daftar pasien di dashboard admin.

### 0.3 Pemeriksaan otomatis

`.github/workflows/ci.yml` berjalan di setiap push ke `opencode`/`main` dan setiap pull
request: unit test, lint, dan build debug (tanpa secret).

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

Lewat GitHub Actions: cukup terbitkan versi yang lebih tinggi (bagian 0.2). Untuk build
di komputer sendiri, isi `PAKAR_VERSION_NAME` (misalnya `1.0.1`) dan
`PAKAR_VERSION_CODE` (misalnya `10001`) sebagai variabel lingkungan, lalu ulangi langkah 3
dengan keystore yang sama.

## Catatan uji jalur tanda tangan

Pengembang menguji konfigurasi ini dengan keystore **sekali pakai** (bukan keystore
rilis) pada 2026-12-12: APK bertanda tangan terverifikasi `apksigner`, `debuggable`
tidak ada, `allowBackup=false`, `usesCleartextTraffic=false`. Keystore uji dan APK-nya
langsung dihapus.

## Google Sign-In dan SHA-1 (2026-12-12)

- Android OAuth client yang terdaftar memakai **SHA-1 keystore rilis CI** dan package
  `id.snr.pakar`; build rilis dari GitHub Actions bisa memakai Google Sign-In.
- Build **debug** memakai keystore debug mesin pengembang:
  `A0:9B:BC:4C:A1:3F:DA:47:83:52:2E:7F:48:19:AA:93:78:D7:2D:DD`.
  Bila ingin menguji Google Sign-In di build debug, buat Android OAuth client tambahan
  dengan package `id.snr.pakar` dan SHA-1 tersebut. Build rilis tidak terpengaruh.
- Web client ID yang dipakai aplikasi ada di `res/values/strings.xml`
  (`google_web_client_id`); client secret hanya disimpan di pengaturan Supabase Auth,
  tidak pernah masuk repo.
