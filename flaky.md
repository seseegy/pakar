# PAKAR — Hal yang masih ragu (`flaky.md`)

Daftar hal yang belum jelas, berada di luar kendali pengembang, atau berdampak
luas. Tujuannya agar pengerjaan tidak macet: butir di sini **boleh dilewati dulu**,
dan pemilik menjawab bila ada waktu.

Tingkat dampak:

- **Tahan** = langkah lain tidak bisa jalan sebelum dijawab.
- **Lewati** = bisa lanjut dulu, nanti disesuaikan.
- **Info** = tidak perlu jawaban, hanya perlu diketahui.

---

## Perlu jawaban pemilik

### 1. Lisensi Android SDK — Tahan (untuk langkah 0.3 dan 0.4)

- **Masalah:** build APK butuh persetujuan lisensi Android SDK. Ini kesepakatan
  hukum atas nama pemilik, jadi tidak diterima tanpa izin.
- **Dampak:** tanpa ini tidak ada satu pun APK yang bisa dibangun.
- **Yang perlu dijawab:** "boleh terima lisensi SDK" atau "jangan dulu".
- **Catatan:** versi `sdkmanager` terbaru di mesin ini sudah tidak memakai
  `--licenses`; penggantinya adalah perintah `android`, yang harus mengunduh
  berkas dari `dl.google.com` (terblokir di jaringan ini). Perlu dicari jalan
  lain setelah pemilik setuju.

### 2. Nama dan kontak peneliti pada teks persetujuan — Lewati (langkah 2.3)

- **Masalah:** teks persetujuan di `PROJECT.md` bagian 7 memuat placeholder
  `[nama peneliti, nomor yang dapat dihubungi]`.
- **Sementara:** teks ditampilkan apa adanya dengan placeholder, dan diingatkan
  lagi sebelum rilis.
- **Yang perlu dijawab:** nama peneliti dan kontak yang boleh dicantumkan.
- **Terkait:** apakah teks persetujuan harus sama persis dengan formulir di
  proposal. Jika ya, kirim teksnya.

### 3. Email untuk akun admin — Lewati (langkah 6)

- **Masalah:** akun admin dibuat dengan mendaftar lewat aplikasi, lalu pemilik
  mengubah `role` di dashboard Supabase.
- **Yang perlu dijawab:** kapan akun admin akan dibuat (bisa setelah aplikasi
  jadi), dan email apa yang dipakai.

### 4. Google Sign-In — Lewati (tidak ada di urutan langkah)

- **Masalah:** ditunda sesuai keputusan pemilik. Kalau nanti diaktifkan, butuh
  akun Google Cloud atas nama pemilik dan pendaftaran SHA-1 keystore.
- **Yang perlu dijawab:** apakah benar-benar ditinggalkan, atau diaktifkan
  menjelang rilis.

### 5. Ilustrasi yang kurang sesuai — Lewati (langkah 3.1)

- **Masalah:** dokumen revisi menyebut ilustrasi modul Kenali Kondisimu dan
  Perawatan dan Dukungan belum sesuai. Pemilik memutuskan memakai gambar lama.
- **Catatan:** gambar Perawatan dan Dukungan memperlihatkan diagram organ perut
  di layar tablet. Gambar Istirahat Cukup dan Panduan punya bagian tepi yang
  tampak terpotong.
- **Yang perlu dijawab (nanti):** apakah dibiarkan, atau dibuat baru di akhir.

## Keputusan kerja (dikunci)

- **Jangan mengganggu branch lain.** Seluruh pekerjaan pengembang hanya di branch
  `opencode`. Branch lain di repo (misalnya `main` dan `plan/pembangunan-ulang`)
  tidak disentuh, tidak digabungkan, dan tidak diubah tanpa perintah pemilik.
  Keputusan pemilik, 2026-12-12.

## Perlu dicek teknis (tidak perlu pemilik)

### 6. Kombinasi versi belum pernah berhasil dibangun — Tahan (langkah 0.4, 1.1)

- **Masalah:** daftar versi di `plan.md` bagian 5 dipilih dari versi stabil yang
  tersedia, tetapi **belum pernah** dibangun bersama di mesin ini. Build uji
  dulu gagal karena lisensi.
- **Rencana:** begitu lisensi ada, bangun aplikasi kosong lebih dulu. Kalau
  gagal, sesuaikan satu per satu versinya dan catat hasilnya di `sofar.md`.
- **Rincian yang belum pasti:**
  - AGP 8.13.2 dengan Gradle 8.14.3 dan Java 17.
  - Compose BOM 2025.10.01 bersama Lifecycle 2.11.1 dan Navigation 2.10.2.
    Bisa saja perlu disamakan lebih tua atau lebih baru.
  - Roborazzi 1.81.0 belum pernah dicoba di mesin ini.

### 7. Supabase SDK untuk Kotlin belum terverifikasi — Lewati (sudah dihindari)

- **Masalah:** repositori SDK resmi Supabase Kotlin tidak ditemukan dari mesin ini.
- **Keputusan sementara:** aplikasi memakai Ktor memanggil REST langsung
  (`plan.md` bagian 3.5). Tidak menghambat.

### 8. Tangkapan layar tanpa emulator — Lewati (langkah 1.6, 7.x)

- **Masalah:** Roborazzi merender Compose di JVM, tapi beberapa hal (font
  sistem tertentu, status bar, keyboard) tidak tampak. Hasilnya cukup untuk
  memeriksa tata letak, bukan ganti uji di HP.
- **Catatan:** butuh unduhan pustaka tambahan saat pertama kali dipakai.

### 9. Ekspor PDF dan CSV — Lewati (langkah 5.3, 6.4)

- **Masalah:** PDF di Android dibuat lewat `PdfDocument` bawaan, CSV cukup
  sebagai berkas teks. Keduanya berbagi lewat share sheet Android.
- **Belum pasti:** apakah PDF perlu bertanda resmi (misalnya stempel atau kop).
  Sementara dibuat polos.

### 10. Keystore release — Tahan (langkah 8.1, 8.2)

- **Masalah:** keystore harus dibuat dan disimpan pemilik. Kalau hilang,
  aplikasi tidak bisa diperbarui dengan identitas yang sama.
- **Sementara:** pengembangan memakai build debug. Build release menunggu
  keystore.
- **Yang perlu dijawab nanti:** siapa yang membuat dan menyimpan keystore.

## Info (tidak perlu jawaban)

- Password minimal di project Supabase masih 6 karakter (bawaan). Untuk akun
  admin sebaiknya dipakai password yang jauh lebih panjang.
- Konfirmasi email dimatikan, jadi satu orang bisa mendaftar beberapa akun
  dengan email berbeda. Perlu diperhatikan saat rekrut responden.
- Project Supabase gratis tertidur setelah sekitar 7 hari tanpa aktivitas.
- Angka "meningkatkan risiko hingga 7,8 kali" dan sejenisnya di materi belum
  diverifikasi pengembang. Materi tidak diubah; pastikan sudah divalidasi ahli.
- Supabase tidak membuat baris `profiles` otomatis saat daftar. Aplikasi membuat
  baris itu sendiri (langkah 2.4).
