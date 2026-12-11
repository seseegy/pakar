# rilis-dan-hak-cipta.md — Panduan Fase 9 untuk pemilik

Semua yang bisa disiapkan dari sisi pembangunan sudah siap. Yang tersisa
membutuhkan tangan pemilik: keystore, uji di HP, dan pengajuan hak cipta.
Dokumen ini urutan kerjanya.

## 1. Keystore release (sekali, milik pemilik)

Keystore adalah kunci tanda tangan aplikasi. Siapa memegangnya bisa membuat
update resmi PAKAR. Buat sendiri di komputer pemilik, jangan dikirim lewat
chat, dan simpan cadangannya di dua tempat aman. Bila hilang, aplikasi tidak
bisa di-update dengan identitas yang sama.

```bash
keytool -genkeypair -v -keystore pakar-release.jks -alias pakar \
  -keyalg RSA -keysize 2048 -validity 10000
```

Isi nama/organisasi sesuai pemilik. Catat password keystore dan password
kunci di pengelola password, bukan di berkas repo.

## 2. Masukkan ke secret GitHub

Repo `seseegy/pakar` > Settings > Secrets and variables > Actions >
New repository secret, empat secret:

| Secret | Isi |
| --- | --- |
| `PAKAR_KEYSTORE_BASE64` | hasil `base64 -w0 pakar-release.jks` |
| `PAKAR_KEYSTORE_PASSWORD` | password keystore |
| `PAKAR_KEY_ALIAS` | `pakar` |
| `PAKAR_KEY_PASSWORD` | password kunci |

## 3. Build release bertanda tangan

Jalankan workflow **Release** (Actions > Release > Run workflow pada branch
`plan/pembangunan-ulang`), atau push commit berpenanda `[release]`.
Hasilnya artifact `pakar-release-apk` (untuk dibagikan ke pasien) dan
`pakar-release-aab` (bila kelak masuk Play Store), lengkap dengan SHA-256
di log untuk memastikan berkas yang dibagikan sama dengan hasil build.

Package `id.ac.umpku.pakar`, versionCode 1, versionName 1.0.0. Setiap rilis
berikutnya naikkan versionCode dan versionName di `app/build.gradle.kts`.

## 4. Uji di HP sebelum dibagikan

Pasang APK release di HP contoh, lalu centang daftar uji manual di
`docs/sofar.md` (Fase 8): daftar + verifikasi email, panduan sekali, mode
pesawat, selesaikan modul, kuis dua kali, PDF, huruf terbesar, keluar-masuk.
Pastikan data akun contoh muncul di dashboard Supabase (panduan
`supabase/README.md`), lalu hapus data contoh itu.

Distribusi ke pasien memakai APK release resmi ini. Jangan membagikan APK
debug dan jangan memakai fitur bagikan salinan APK terpasang.

## 5. Bahan contoh ciptaan untuk DJKI

Siapkan satu PDF contoh ciptaan berisi:

1. Cover: judul "PAKAR — Aplikasi Edukasi Kanker Payudara", nama pencipta,
   institusi, tahun.
2. Deskripsi singkat: tujuan, fitur utama (4 modul materi, kuis 14
   pernyataan, progress dan skor tercatat di server), teknologi.
3. Screenshot layar kunci: splash, masuk, beranda, materi, detail bagian,
   kuis, hasil kuis, progress, profil. Screenshot render resmi ada di
   `app/screenshots/` pada branch pengerjaan.
4. Potongan program: bagian awal dan akhir kode sumber utama
   (`MainActivity.kt`, `PakarContent.kt`, skema Supabase), secukupnya
   sebagai contoh, bukan seluruh source.
5. Manual penggunaan singkat: cara daftar, masuk, belajar modul, mengerjakan
   kuis, melihat hasil dan mengunduh PDF.
6. Pernyataan keaslian sesuai formulir DJKI.

Pengajuan dilakukan pemilik lewat e-Hak Cipta DJKI (atau Sentra KI/LPPM
kampus bila diputuskan begitu, lihat `docs/flaky.md` butir 2) dengan akun
atas nama pemegang hak. Surat pencatatan yang terbit disimpan bersama
keystore dan APK release final.

## 6. Setelah rilis

- Gabungkan branch `plan/pembangunan-ulang` ke `main` hanya atas keputusan
  pemilik repo.
- Selama penelitian, jaga project Supabase gratis tidak tertidur
  (aktivitas berkala) atau naik paket; lihat `supabase/README.md`.
- Keputusan yang masih menunggu dosen/pemilik tercatat di `docs/flaky.md`.
