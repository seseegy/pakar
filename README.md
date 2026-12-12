# PAKAR — Platform Aplikasi Kanker

Aplikasi edukasi kanker payudara untuk penelitian skripsi, Universitas Muhammadiyah
PKU Surakarta. Dibangun dengan Android (Kotlin + Jetpack Compose) dan server
Supabase.

- **Pasien** belajar materi kanker payudara (4 modul) dan mengerjakan kuis
  pengetahuan 14 pernyataan Benar/Salah.
- **Pemilik/peneliti** melihat seluruh data pasien dari dashboard admin di dalam
  aplikasi yang sama, dan mengekspornya ke CSV untuk analisis.

PAKAR adalah media edukasi, bukan alat diagnosis.

## Keadaan proyek

**Tahap pembangunan.** Tahap 0–8 sudah dikerjakan sejauh bisa tanpa HP dan keystore; Tahap 0–6 dengan desain premium dan diuji
otomatis (unit test + tangkapan layar Roborazzi). Beberapa langkah menunggu uji pemilik
di HP; rinciannya di [`sofar.md`](sofar.md) dan [`flaky.md`](flaky.md).

| Bagian | Keadaan |
|---|---|
| Rencana kerja | `plan.md`, `sofar.md`, `flaky.md` |
| Skema database Supabase | Terpasang dan pembatas aksesnya sudah diuji |
| Akun (daftar, masuk, keluar, Google, reset) | Dibangun; menunggu uji HP |
| Materi per bagian, Panduan, Beranda | Dibangun; menunggu uji HP untuk pencatatan progres |
| Kuis, hasil, riwayat | Dibangun; menunggu uji HP |
| Profil, Progress, Tentang, Sumber, ekspor PDF | Dibangun; ekspor PDF menunggu uji HP |
| Dashboard admin (per bagian) dan ekspor CSV | Dibangun; menunggu uji HP dengan akun admin |
| APK rilis | Konfigurasi siap; butuh keystore pemilik (`docs/RILIS.md`) |
| Uji manual di HP | Daftar periksa di `docs/UJI_MANUAL.md` |
| Bahan hak cipta | Draf di `docs/hak-cipta/` |

## Dari mana mulai membaca

| Berkas | Isi |
|---|---|
| [`plan.md`](plan.md) | **Mulai dari sini.** Keputusan, struktur proyek, panduan backend, panduan UI/UX, dan urutan pengerjaan 40 langkah |
| [`sofar.md`](sofar.md) | Catatan kemajuan: apa saja yang sudah dikerjakan |
| [`flaky.md`](flaky.md) | Hal yang masih ragu atau menunggu keputusan pemilik |
| [`PROJECT.md`](PROJECT.md) | Ringkasan proyek: tujuan, skema database, keamanan, hak cipta, risiko |

Dokumen sumber ada di folder [`docs/`](docs/). Acuan isi aplikasi (materi, soal,
kunci jawaban, teks layar) adalah [`docs/revisi_materi.txt`](docs/revisi_materi.txt).

## Struktur repo

```
pakar/
├── plan.md, sofar.md, flaky.md   rencana, kemajuan, hal yang ragu
├── PROJECT.md                    ringkasan proyek
├── docs/                         dokumen sumber dan analisis
├── supabase/migrations/          skema database
└── app/                          aplikasi Android (Kotlin + Compose)
```

Rincian struktur proyek yang akan datang ada di [`plan.md`](plan.md) bagian 2.

## Cara membuka proyek

1. Pasang Java 17 dan Android SDK (platform `android-36`, build-tools, platform-tools).
2. Buat berkas `local.properties` di akar repo (tidak masuk git), minimal berisi:
   ```
   sdk.dir=/lokasi/android-sdk
   ```
   Kunci Supabase (URL project dan kunci anon) juga disimpan di berkas ini mulai
   Tahap 2. Jangan pernah menaruh kunci di berkas yang masuk git.
3. Buka folder repo di Android Studio (**File → Open**), tunggu sinkronisasi Gradle.
4. Dari terminal:
   ```
   ./gradlew assembleDebug        # APK debug di app/build/outputs/apk/debug/
   ./gradlew lintDebug            # laporan di app/build/reports/
   ./gradlew testDebugUnitTest    # unit test dan tangkapan layar Roborazzi
   ```

## Teknologi

| Lapisan | Teknologi |
|---|---|
| Aplikasi | Kotlin, Jetpack Compose, Material 3, Navigation Compose |
| Package | `id.snr.pakar` (minSdk 24, targetSdk 36) |
| Server | Supabase: Postgres, Auth, Row Level Security |
| Koneksi aplikasi | Online saja; REST langsung lewat Ktor |

Nomor versi tercantum di [`plan.md`](plan.md) bagian 5.

## Kontribusi

- Pemilik sekaligus pemegang hak cipta: SNR
- Isi materi, soal, dan kunci jawaban dikunci dari `docs/revisi_materi.txt`.
  Perubahan isi setelah validasi ahli memerlukan validasi ulang.
