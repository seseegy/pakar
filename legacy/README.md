# Aplikasi PAKAR versi lama (referensi)

Folder ini adalah **salinan kode sumber aplikasi PAKAR versi lama**, disimpan
sebagai referensi. Aplikasi ini bukan produk yang sedang dibangun. Proyek baru
dikembangkan terpisah dengan Android + Supabase (lihat `plan.md`).

## Apa isinya

- Aplikasi Android buatan Google AI Studio, package `com.aistudio.pakar.umpkuw`,
  versi 1.0 (versionCode 1), minSdk 24, targetSdk 36.
- Kode Kotlin + Jetpack Compose di `app/src/main/java/com/example/`.
- Penyimpanan: Room (lokal) dan Firestore (cloud), masuk lewat Google Sign-In.
- Aturan Firestore (`firestore.rules`), pengujian aturan (`firestore.test.js`),
  dan rancangan data (`firebase-blueprint.json`).
- Gambar asli: ilustrasi, splash, ikon, dan logo UM PKU di
  `app/src/main/res/drawable/`, serta font Inter dan Poppins di `res/font/`.

## Yang sengaja tidak disertakan

| Berkas | Alasan |
|---|---|
| `app/google-services.json` | Berisi kunci API Firebase, client ID OAuth, dan sidik jaring keystore milik project Firebase. Repo ini publik, jadi berkas itu tidak disimpan |
| `.aistudio/` | Catatan internal AI Studio, bukan kode aplikasi |
| `.env.example` | Hanya contoh, tanpa kunci |

Karena `google-services.json` tidak ada, **proyek lama di folder ini tidak bisa
langsung dibangun**. Agar bisa dibangun, salin `google-services.json.example`
menjadi `app/google-services.json` dan isi dengan nilai dari project Firebase
Anda sendiri. Jangan menyimpan berkas aslinya ke repo.

`app/src/main/res/values/firebase_applet_config.xml` hanya memuat nama database
Firestore, bukan kunci.

## Catatan

- Kode di sini apa adanya dari arsip yang dikirim pemilik. Tidak ada yang diubah.
  Dari 89 berkas di arsip, 82 disimpan di sini dan 7 tidak disertakan (daftarnya
  di bagian atas). Dua berkas tambahan yang bukan dari arsip: `README.md` ini dan
  `app/google-services.json.example`.
- Isi materi dan soal di `data/content/PakarContent.kt` adalah versi lama.
  Acuan isi aplikasi baru adalah `docs/revisi_materi.txt`.
- Folder ini tidak ikut dibangun. `settings.gradle.kts` di root repo hanya
  memuat modul `:app` proyek baru.
