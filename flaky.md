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

### 1. Lisensi Android SDK — SELESAI (dijawab pemilik, 2026-12-11)

- **Jawaban pemilik:** lisensi Android SDK boleh diterima. Dipindahkan ke bagian
  "Keputusan kerja (dikunci)".
- **Yang terjadi:** `sdkmanager --licenses` (cmdline-tools 24.0) menolak opsi itu
  dengan pesan `Warning: The --licenses option is no longer needed.` dan beralih ke
  Android CLI baru (`android`, versi 1.1.17123800). Teks lisensi
  `android-sdk-license` (versi 16 Januari 2019) dibaca utuh dari manifest resmi
  `dl.google.com/android/repository/repository2-3.xml`, lalu paket SDK dipasang
  dengan `android sdk install`. Alat resmi itu sendiri yang menulis
  `/opt/android-sdk/licenses/android-sdk-license`. Rincian di `sofar.md`.

### 2. Nama dan kontak peneliti pada teks persetujuan — Lewati (langkah 2.3)

- **Masalah:** teks persetujuan di `PROJECT.md` bagian 7 memuat placeholder
  `[nama peneliti, nomor yang dapat dihubungi]`.
- **Sementara:** teks ditampilkan apa adanya dengan placeholder, dan diingatkan
  lagi sebelum rilis.
- **Yang perlu dijawab:** nama peneliti dan kontak yang boleh dicantumkan.
- **Terkait:** apakah teks persetujuan harus sama persis dengan formulir di
  proposal. Jika ya, kirim teksnya.

### 3. Email untuk akun admin — SELESAI (akun dibuat 2026-12-12)

- **Masalah:** akun admin dibuat dengan mendaftar lewat aplikasi, lalu pemilik
  mengubah `role` di dashboard Supabase.
- **Selesai:** akun admin peneliti dibuat atas permintaan pemilik (rincian di
  `sofar.md`; email dan id tidak dicatat di repo publik). Karena kata sandinya sempat
  ditulis di percakapan, sebaiknya diganti setelah masuk pertama kali.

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

- **Lisensi Android SDK boleh diterima.** Diterima lewat alat resmi Google.
  Keputusan pemilik, 2026-12-11 (menggantikan syarat "hanya setelah pemilik
  setuju" di `plan.md` langkah 0.3).
- **Pekerjaan dikerjakan satu per satu**, tidak paralel, dan berjalan terus sampai
  selesai. Keputusan pemilik, 2026-12-11.
- **Seluruh pekerjaan hanya di branch `opencode`.** Branch lain tidak diganggu.
  Keputusan pemilik, 2026-12-11.

- **Jangan mengganggu branch lain.** Seluruh pekerjaan pengembang hanya di branch
  `opencode`. Branch lain di repo (misalnya `main` dan `plan/pembangunan-ulang`)
  tidak disentuh, tidak digabungkan, dan tidak diubah tanpa perintah pemilik.
  Keputusan pemilik, 2026-12-12.

## Perlu dicek teknis (tidak perlu pemilik)

### 6. Kombinasi versi — SELESAI dicek, dengan 2 perubahan (langkah 0.4, 1.1)

- AGP 8.13.2 + Gradle 8.14.3 + Java 17 + Kotlin 2.2.21 + Compose BOM 2025.10.01 +
  Activity Compose 1.13.0 + Roborazzi 1.81.0: **berhasil dibangun**.
- kotlinx-serialization 1.13.0 (Tahap 2) juga tidak bisa: dibangun dengan Kotlin 2.4.
  Diganti 1.11.0.
- Lifecycle 2.11.1 dan Navigation 2.10.2 **tidak bisa** dipakai: keduanya
  mensyaratkan compileSdk 37 dan AGP 9.1.0. Diganti Lifecycle 2.10.0 dan
  Navigation 2.9.8 (rincian di `sofar.md`).
- **Perlu keputusan nanti (Lewati):** tetap di AGP 8.13.2 / compileSdk 36, atau
  pindah ke AGP 9.x + compileSdk 37 agar bisa memakai versi terbaru. Pindah AGP 9
  berdampak luas (DSL Kotlin bawaan AGP 9, penyesuaian build); saran: tunda sampai
  aplikasi berfungsi penuh.

### 7. Supabase SDK untuk Kotlin belum terverifikasi — Lewati (sudah dihindari)

- **Masalah:** repositori SDK resmi Supabase Kotlin tidak ditemukan dari mesin ini.
- **Keputusan sementara:** aplikasi memakai Ktor memanggil REST langsung
  (`plan.md` bagian 3.5). Tidak menghambat.

### 8. Tangkapan layar tanpa emulator — Lewati (langkah 1.6, 7.x)

- **Masalah:** Roborazzi merender Compose di JVM, tapi beberapa hal (font
  sistem tertentu, status bar, keyboard) tidak tampak. Hasilnya cukup untuk
  memeriksa tata letak, bukan ganti uji di HP.
- **Catatan:** butuh unduhan pustaka tambahan saat pertama kali dipakai.
- **Keadaan 2026-12-11:** berjalan. Lihat butir 15 dan 16.

### 9. Ekspor PDF dan CSV — Lewati (langkah 5.3, 6.4)

- **Masalah:** PDF di Android dibuat lewat `PdfDocument` bawaan, CSV cukup
  sebagai berkas teks. Keduanya berbagi lewat share sheet Android.
- **Belum pasti:** apakah PDF perlu bertanda resmi (misalnya stempel atau kop).
  Sementara dibuat polos.

### 10. Keystore release — Tahan (langkah 8.1, 8.2; panduan siap di docs/RILIS.md)

- **Masalah:** keystore harus dibuat dan disimpan pemilik. Kalau hilang,
  aplikasi tidak bisa diperbarui dengan identitas yang sama.
- **Sementara:** pengembangan memakai build debug. Build release menunggu
  keystore.
- **Yang perlu dijawab nanti:** siapa yang membuat dan menyimpan keystore.

### 11. Mesin kerja sesi 2026-12-11 berbeda dari catatan — Info (langkah 0.3, 0.4)

- **Masalah:** sesi ini berjalan di container cloud, bukan di mesin `rosdi`.
  Repo ada di `/home/user/pakar` (bukan `/home/rosdi/pakar`). Di awal sesi belum
  ada `/opt/android-sdk` maupun `/opt/jdk`; Java bawaan adalah 21. Skrip
  `/home/rosdi/.gradle/init.d/google-maven-mirror.gradle` tidak ada, dan
  `dl.google.com` **tidak** terblokir di sini.
- **Yang dilakukan:** memasang `openjdk-17-jdk-headless` (17.0.21) dari apt dan
  menautkannya ke `/opt/jdk`; mengunduh cmdline-tools 24.0 resmi (SHA-1 dicocokkan
  dengan manifest Google) ke `/opt/android-sdk/cmdline-tools/latest`; memasang
  `platforms/android-36`, `build-tools/35.0.0`, `build-tools/36.0.0`,
  `platform-tools` 37.0.3. Tidak ada skrip mirror yang dibuat atau diubah.
- **Dampak:** perintah di `sofar.md` tetap sama. Di mesin `rosdi`, lingkungan lama
  tetap dipakai apa adanya.

### 12. Pekerjaan belum dikomit di container yang bisa hilang — Tahan (pemilik)

- **Masalah:** sesuai perintah, tidak ada `git commit` dan `git push`. Container
  cloud ini sementara dan dihapus setelah tidak aktif, sehingga berkas yang belum
  dikomit akan hilang bersamanya.
- **Yang perlu dijawab:** apakah pekerjaan ini boleh dikomit dan di-push ke branch
  `opencode` setelah ditinjau.

### 13. Peringatan "SDK XML version 4" saat build — Info (langkah 0.4)

- AGP 8.13.2 mencetak `This version only understands SDK XML versions up to 3 but
  an SDK XML file of version 4 was encountered`, karena paket SDK dipasang oleh
  Android CLI yang lebih baru. Build tetap berhasil. Bisa diabaikan.

### 14. Tiga pasangan warna di bawah kontras 4,5:1 — Lewati (langkah 4.3, 7.x)

- Putih di atas terakota `#A26961`: 4,44. Hijau daun `#2E7D4F` di atas hijau muda
  `#E3F3E9`: 4,39. Kuning madu `#B7791F` di atas putih krem: 3,49.
- **Sementara:** terakota tidak dipakai sebagai latar teks; untuk teks sukses,
  peringatan, dan hasil kuis nanti perlu warna teks sedikit lebih gelap (misalnya
  varian hijau/kuning yang lebih tua) atau teks cokelat tua dengan ikon berwarna.
  Palet di `plan.md` 4.1 tidak diubah tanpa persetujuan.

### 15. Robolectric dijalankan dengan API 34 — Info (langkah 1.6)

- Robolectric 4.16 untuk API 35 ke atas butuh Java 21, sedangkan proyek memakai
  Java 17 (`plan.md` bagian 5). Uji tangkapan layar memakai citra API 34
  (`app/src/test/resources/robolectric.properties`). Tata letak Compose sama;
  hal yang khas Android 15+ (misalnya edge-to-edge wajib) tidak tampak di gambar.
- Robolectric sendiri tidak ada di daftar `plan.md`; ditambahkan karena Roborazzi
  membutuhkannya.

### 16. Mirror Maven Central khusus container — Info (langkah 1.6)

- Maven Central membalas 429 untuk berkas besar dari jaringan container ini.
  Dibuat `/root/.gradle/init.d/maven-central-gcs-mirror.gradle` (di luar repo,
  tidak dikomit) yang memakai mirror resmi Google
  `maven-central.storage-download.googleapis.com` untuk Gradle dan untuk unduhan
  Robolectric. Di mesin lain skrip ini tidak ada dan tidak diperlukan kecuali
  muncul 429 yang sama.

### 17. Token Supabase dibagikan lewat percakapan — Info (pemilik)

- Pada sesi 2026-12-11 pemilik menyertakan token akses penuh Supabase CLI di
  pesan perintah. Token **tidak** dipakai (tidak ada penulisan ke database pada
  Tahap 0–1) dan **tidak** ditulis ke berkas mana pun. Karena token akses penuh
  sudah tertulis di luar penyimpanan rahasia, sebaiknya pemilik mencabut token itu
  di dashboard Supabase dan membuat yang baru bila diperlukan.
- Pembaruan Tahap 2: atas izin pemilik ("gunakan untuk mengakses supabase"), token
  dipakai **hanya untuk membaca**: daftar kunci API (kunci anon disalin ke
  `local.properties`, diabaikan git) dan pengaturan Auth. Tidak ada penulisan.

### 18. Layar contoh Tahap 1 sementara — Info (langkah 2.5)

- `KerangkaScreen` (tujuan awal NavHost) dan `LayarSementara` hanya kerangka
  pengembang, bukan isi aplikasi. Teksnya bukan bagian materi. Diganti Splash dan
  layar sungguhan mulai Tahap 2.

### 19. Ikon adaptif perlu dilihat di HP — Lewati (langkah 8.3)

- Ikon adaptif memakai gambar 512×512 yang diperkecil ke 72 dp di tengah kanvas
  108 dp. Pita masih di dalam zona aman 66 dp menurut perhitungan, tetapi bentuk
  akhirnya tergantung peluncur HP. Mohon diperiksa pemilik di HP. Lint juga
  menyarankan ikon monokrom (Android 13 "themed icons"); belum dibuat.

### 20. Pilihan font dan arah desain premium — Lewati (pemilik)

- Revisi premium memakai **Fraunces** (serif) untuk judul dan **Plus Jakarta Sans**
  untuk teks lain, disertakan di APK (lisensi SIL OFL 1.1, bebas dipakai komersial;
  teks lisensi ikut di `assets/licenses/`). Ini menggantikan Roboto di `plan.md` 4.2
  lama.
- **Yang perlu dijawab:** apakah gaya ini sesuai selera pemilik (lihat tangkapan layar
  `app/build/outputs/roborazzi/kerangka_screen.png`). Mengganti font cukup di
  `Type.kt` dan `res/font/`.
- Untuk hak cipta: font pihak ketiga berlisensi OFL bukan ciptaan pemilik; sebutkan
  di manual bila diminta.

### 21. Bayangan, gerak, dan getar belum bisa dinilai dari tangkapan layar — Lewati (langkah 7.5)

- Robolectric merender bayangan sangat samar atau tidak sama sekali, dan gambar diam
  tidak menunjukkan kehalusan animasi, pegas tekan, perpindahan layar, maupun getar.
  Semua itu perlu dirasakan pemilik di HP (dimasukkan ke langkah 7.5).
- Bayangan berwarna anggur hanya tampil di Android 9 ke atas; di Android 7–8 bayangan
  tetap ada tetapi berwarna abu (keterbatasan sistem).

### 22. "Lupa kata sandi" — SELESAI (dijawab pemilik, 2026-12-11: disembunyikan)

- **Temuan (dibaca dari pengaturan Auth project):** `site_url` masih
  `http://localhost:3000`, daftar URL pengalihan kosong, dan tidak ada SMTP sendiri
  (`smtp_host` kosong, batas 2 email/jam). Akibatnya: tautan di email pemulihan
  membuka localhost di HP (gagal), dan layanan email bawaan Supabase hanya mengirim
  ke alamat anggota tim project, bukan ke pasien.
- **Layar sudah dibuat** sesuai plan (email → "Cek emailmu"), tetapi alurnya baru
  berguna setelah salah satu pilihan ini:
  1. Pasang SMTP (misalnya email kampus) dan buat halaman atur-ulang sandi (tautan
     balik ke aplikasi + layar "kata sandi baru"). Butuh langkah tambahan.
  2. Sembunyikan "Lupa kata sandi?" dan minta pasien menghubungi peneliti; peneliti
     mengatur ulang lewat dashboard Supabase. Paling sederhana.
- **Jawaban pemilik:** pilihan 2. Tautan disembunyikan; pasien menghubungi peneliti.
  Peneliti mengatur ulang kata sandi di dashboard Supabase (Authentication → Users).

### 23. Uji alur akun di HP (syarat selesai 2.5) — Tahan (pemilik)

- Diuji otomatis hanya dengan server tiruan. Mohon pemilik mencoba di HP:
  daftar akun baru (centang persetujuan) → muncul layar "Tata cara penggunaan"
  sementara dengan nama sendiri → Keluar → Masuk lagi → buka tabel `profiles` di
  dashboard: ada baris dengan `consent_given_at` terisi dan `role = patient`.
  Lalu ubah `role` akun peneliti menjadi `admin`, masuk lagi → "Dashboard admin".
- Yang perlu disiapkan: `local.properties` di mesin build berisi `supabase.url` dan
  `supabase.anonKey` (sudah diisi di container ini, tidak masuk git).

### 24. Waktu persetujuan memakai jam HP — Info (langkah 2.4)

- `consent_given_at` diisi waktu HP (UTC) saat tombol Daftar ditekan; kolom itu
  tidak punya nilai bawaan di server. Bila jam HP salah, waktunya ikut salah.
  `created_at` di server tetap akurat sebagai pembanding.

### 25. Layar sementara setelah masuk — SELESAI (diganti layar sungguhan di Tahap 3–6)

- Panduan, Beranda, dan Dashboard admin masih layar sementara berisi nama, peran,
  dan tombol Keluar, agar alur 2.5 bisa diuji. Tombol Keluar sungguhan ada di Profil
  (5.4). Akan diganti saat tahapnya dikerjakan.

### 26. Pengolahan bentuk teks materi — Info (langkah 3.1)

Isi tidak diubah. Yang diolah hanya bentuknya, dan semuanya dijaga `MateriTest`:
- Spasi ganda dirapatkan; spasi sebelum titik dihapus ("pola makan ." → "pola makan.").
- Daftar yang di dokumen dipisah koma ditampilkan sebagai butir; huruf pertama butir
  dikapitalkan ("penggunaan terapi sulih estrogen" → "Penggunaan ...").
- Paragraf pertama modul 1 dipecah dua di batas kalimat agar enak dibaca.
- Modul 3: di dokumen, "Komunikasi dengan tenaga kesehatan / Jangan ragu bertanya dan
  menyampaikan keluhan." tertulis dua kali berturut-turut (judul bagian, lalu kartu).
  Ditampilkan sekali sebagai judul bagian + kartu, tanpa paragraf yang sama persis.
- Kalimat pengantar "Perubahan payudara yang perlu diperhatikan:" dan "Segera temui
  tenaga Kesehatan ... bila kamu menemukan:" dijadikan judul kartu daftar.

### 27. "4 langkah" tetapi hanya 3 langkah — SELESAI (dijawab pemilik, 2026-12-12)

- Dokumen revisi menulis "4 langkah mudah belajar Bersama PAKAR" tetapi tabelnya hanya
  memuat 3 langkah (Mulai dari Beranda, Baca materi, Kerjakan kuis). Aplikasi lama punya
  langkah ke-4 "Pantau Progress" yang tidak ada di dokumen.
- **Sementara:** ditampilkan persis seperti dokumen (judul "4 langkah", 3 langkah).
- **Jawaban pemilik:** tetap 4 langkah; langkah ke-4 "Pantau progress — Lihat materi dan
  kuis yang sudah kamu selesaikan di menu Profil." (usulan pengembang, disetujui).
  `docs/revisi_materi.txt` tidak diubah; tambahan ini dicatat di `plan.md` bagian 1 dan
  sebagai pengecualian tertulis di `MateriTest`. Bila ada validasi ulang materi oleh ahli,
  sertakan langkah ini.

### 28. Salah ketik di dokumen materi — Lewati (pemilik/ahli)

Ditampilkan apa adanya karena isi terkunci. Bila pemilik/ahli setuju, cukup ubah di
`domain/Materi.kt` dan `docs/revisi_materi.txt` bersamaan (MateriTest akan menjaga):
- Modul 1: kalimat terakhir paragraf pertama tanpa titik; "nyeri dan kelelahan cemas"
  (koma hilang antara "kelelahan" dan "cemas").
- Modul 2: "Memiliki factor Risiko" (faktor risiko); "cairan dari putting" (puting);
  "tenaga Kesehatan" (huruf besar, 3 kali); "SADARI Adalah"; "dengan Gerakan memutar";
  "menemukan Langkah yang tepat"; beberapa kalimat catatan tanpa titik.
- Modul 3: "Jadwal pengobatan dan control rutin" (kontrol); kalimat pengantar tanpa titik.
- Modul 4: "Olahraga tingan" (ringan); "Mengelola stress" (stres); kalimat tanpa titik.
- Tata cara: "belajar Bersama PAKAR" (bersama).

### 29. Ilustrasi yang kurang pas dan usulan prompt — Lewati (pemilik)

- Pemilik meminta "generate gambar kalau ada yang kurang pas". Sesi ini tidak punya
  alat pembuat gambar, jadi gambar lama tetap dipakai. Yang kurang pas:
  1. `img_guide_support` (Panduan): ada kotak putih di dalam gambar di belakang tokoh.
  2. `img_care_consultation` (modul 3): layar tablet berisi diagram organ perut.
  3. `img_clay_kenali_kondisi` (modul 2): disebut kurang sesuai di dokumen revisi.
- Bila pemilik membuat gambar dengan alat AI, berikut prompt yang serasi dengan gaya
  lama (simpan JPG 1376×768, nama berkas sama, lalu cukup ganti berkasnya):
  - Gaya dasar (tambahkan ke semua prompt): "3D clay render, soft pastel pink and cream
    palette (#F9DDE9, #F7F1EB, accents #B91F55), gentle studio lighting, rounded cute
    characters, Indonesian woman wearing a soft pink hijab, clean minimal background,
    no text, no logos, 16:9".
  - Panduan: "a young woman holding a smartphone and smiling, standing in a calm pink
    room, upper body, centered".
  - Perawatan dan Dukungan: "a female doctor in a white coat talking warmly with a
    patient and her family member at a desk, the doctor holds a tablet showing a simple
    calendar and checklist (no anatomy)".
  - Kenali Kondisimu: "a woman sitting at a table reading a pink breast-cancer-awareness
    leaflet with a pink ribbon, a small mirror and a notebook with a checklist nearby".

### 30. Uji progres materi di HP (syarat selesai 3.5) — Tahan (pemilik)

- Di HP: masuk sebagai pasien → buka Materi 1 → gulir sampai akhir → pop-up muncul →
  "Tandai selesai" → di dashboard Supabase, tabel `learning_progress` punya baris
  `module_id = 1` untuk akun itu, dan chip di Beranda/Materi berubah "Selesai dibaca".
- Juga cek: panduan hanya tampil sekali (`profiles.onboarding_completed` menjadi true).

### 31. Teks antarmuka di luar dokumen — Info

- Beberapa teks pendek antarmuka dibuat pengembang karena dokumen tidak menyebutnya:
  "Selamat datang di PAKAR." (dokumen hanya menyebut ada kalimat selamat datang),
  "Lanjut ke Beranda", "Tandai selesai", "Baca lagi", "Akhir materi", judul layar, dan
  pesan galat. Semuanya bukan isi materi dan bisa diganti pemilik.

### 32. Bentuk kolom `answers` di quiz_attempts — Info (langkah 4.4, 6.3)

- Skema hanya menyebut jsonb. Dipakai: daftar 14 objek urut nomor,
  `{"item": 1, "answer": "Benar", "correct": true}`. `answer` = jawaban pasien,
  `correct` = sesuai kunci atau tidak. Dashboard admin dan CSV (Tahap 6) membaca bentuk
  ini. Bila peneliti butuh bentuk lain untuk analisis, sebaiknya diputuskan sebelum
  data responden pertama masuk.

### 33. Waktu selesai kuis memakai jam HP — Info (langkah 4.4)

- `completed_at` diisi waktu HP (UTC) saat tombol Selesai ditekan, karena kolom itu
  wajib diisi dan tidak punya nilai bawaan. "Pengerjaan pertama" di view admin diurutkan
  menurut kolom ini, lalu `created_at` (waktu server). Bila jam HP pasien sangat salah,
  urutannya bisa keliru; `created_at` tetap bisa dipakai pembanding.

### 34. Uji kuis di HP (syarat selesai 4.4) — Tahan (pemilik)

- Di HP: buka tab Kuis → jawab 14 pernyataan → Selesai → layar Hasil sesuai rumus →
  Lihat riwayat kuis → pengerjaan tampil. Di dashboard Supabase, `quiz_attempts` punya
  baris baru dengan `answers` 14 item. Coba juga matikan internet sebelum Selesai, lalu
  nyalakan dan tekan Selesai lagi: hanya satu baris yang tercatat.

### 35. Ekspor PDF belum teruji menulis berkas — Tahan (pemilik, uji HP)

- `PdfDocument` tidak berjalan di Robolectric, jadi yang teruji hanya isi halaman
  (digambar ke gambar). Mohon dicoba di HP: Profil → Ekspor hasil kuis (PDF) → share
  sheet terbuka → simpan atau kirim → PDF terbuka dan isinya sama dengan riwayat.

### 36. Rincian pustaka 8 sumber — Lewati (pemilik)

- Dokumen revisi hanya memuat nama penulis dan tahun ("Khaerunnisa et al. (2023)", dst.).
  Layar Sumber menampilkan apa adanya. Bila judul, jurnal, dan tautan dari Daftar Pustaka
  proposal tersedia, kirimkan agar bisa ditambahkan.

### 37. "Pemegang hak cipta: SNR" di layar Tentang — SELESAI (dihapus atas permintaan pemilik, 2026-12-12)

- Ditulis sesuai keputusan "hak cipta atas nama pemilik (SNR)". Untuk pencatatan DJKI
  biasanya dipakai nama lengkap; mohon konfirmasi tulisan yang diinginkan.

### 38. Arti persentase tiap bagian di Progress — Info (langkah 5.1)

- Dokumen meminta "persentase tiap materi". Karena selesai/belum dicatat per modul (bukan
  per halaman), tiap bagian bernilai 0% atau 100%. Kuis dihitung 100% setelah dikerjakan
  sekali, apa pun skornya. Bila ingin, misalnya, kuis dihitung dari skor, perlu keputusan.

### 39. Kontak peneliti di Bantuan — Lewati (pemilik, sama dengan butir 2)

- Profil → Bantuan menampilkan "Lupa kata sandi atau ada kendala? [nama peneliti, nomor
  yang dapat dihubungi]". Diganti bersama teks persetujuan begitu kontaknya diberikan.

### 40. Format CSV untuk Excel berbahasa Indonesia — Lewati (pemilik)

- CSV memakai koma (standar) dan UTF-8 dengan BOM. Google Sheets dan Excel berbahasa
  Inggris langsung membuka per kolom. Excel dengan pengaturan wilayah Indonesia memakai
  titik koma sebagai pemisah, sehingga bisa tampil dalam satu kolom; solusinya buka lewat
  Data → From Text/CSV dan pilih pemisah koma, atau minta saya beralih ke titik koma.
- Waktu ditulis `yyyy-MM-dd HH:mm` menurut zona waktu HP admin (kolom `zona_waktu`).

### 41. Uji dashboard admin di HP (syarat selesai Tahap 6) — Tahan (pemilik)

- Ubah `role` akun peneliti menjadi `admin` di tabel `profiles`, lalu masuk: muncul
  Dashboard admin dengan semua pasien; buka satu pasien; tekan Ekspor CSV dan buka berkasnya.
- Uji pembatas akses: masuk sebagai pasien biasa → yang tampil Beranda pasien, bukan
  dashboard; dan data pasien lain tidak bisa dilihat (dijaga RLS di server).

### 42. Jawaban per pernyataan di CSV — Lewati (pemilik)

- Sesuai PROJECT.md 6, CSV berisi ringkasan per pasien. Jawaban 14 pernyataan per pasien
  tersedia di layar Detail pasien dan di tabel `quiz_attempts.answers`. Bila analisis
  butuh kolom jawaban per item (misalnya untuk uji validitas), bisa ditambahkan kolom
  `jawaban_pertama_1` … `_14`.

### 43. Rasa gerak di HP (langkah 7.5) — Tahan (pemilik)

- Yang perlu dirasakan di HP: perpindahan layar geser-pudar, isi muncul berurutan, tombol
  mengecil berpegas, getar halus (Masuk, Daftar, pilih jawaban kuis, Tandai selesai),
  menu bawah dengan kapsul bergeser, angka berhitung naik. Bila terasa lambat atau
  berlebihan di HP tertentu, sebutkan layarnya; durasi diatur di satu tempat (`Motion.kt`).
- Coba juga Pengaturan → Aksesibilitas → "Hapus animasi": aplikasi harus langsung tampil
  tanpa animasi masuk.

### 44. Skala font di atas 1,3 — Info (langkah 7.3)

- Audit memakai skala font 1,3 sesuai plan. Android 14 mengizinkan sampai 2,0. Tata letak
  memakai pembungkusan teks sehingga seharusnya tetap utuh, tetapi belum diaudit di 2,0.

### 45. Nama pencipta dan pemegang hak cipta — SELESAI (dijawab pemilik, 2026-12-12)

- Pemilik memberikan nama pencipta; pemegang hak cipta diisi nama yang sama (cocok dengan
  inisial "SNR" di plan.md bagian 1). PDF final dibuat dan dikirim langsung ke pemilik,
  **tidak** disimpan di repo publik ini; draf di repo tetap berplaceholder.
- Untuk membuat ulang (misalnya setelah tangkapan layar HP siap):
  `python3 docs/hak-cipta/buat_contoh_ciptaan.py --pencipta "…" --pemegang "…" --keluaran docs/hak-cipta/contoh_ciptaan_PAKAR.pdf`
- Perlu dipastikan dengan dosen: jalur Sentra KI kampus (pemegang hak bisa menjadi
  universitas) atau mandiri (`docs/HAK_CIPTA_RESEARCH.md`).

### 46. Tangkapan layar contoh ciptaan dari HP — Tahan (pemilik, langkah 8.4)

- Folder `docs/hak-cipta/tangkapan-layar/` berisi render pengembang dengan data contoh.
  PROJECT.md 8 meminta tangkapan dari HP. Ambil 15–20 tangkapan dari APK rilis (termasuk
  dashboard admin), beri nama berurutan seperti yang ada (`05_beranda.jpg`), ganti isi
  folder, lalu buat ulang PDF. Hindari data pasien sungguhan di tangkapan layar.

### 47. Perilaku build rilis (R8) di HP — Tahan (pemilik, langkah 8.2)

- R8 berhasil membangun, tetapi pengecilan kode kadang memengaruhi serialisasi JSON saat
  berjalan. Uji alur lengkap `docs/UJI_MANUAL.md` memakai APK **rilis**, bukan debug.

### 48. Data contoh di database penelitian — Tahan (pemilik, sebelum rekrut)

- Ada 10 akun pasien contoh beserta progres dan hasil kuisnya di project Supabase yang
  sama dengan penelitian. **Hapus sebelum responden pertama**, agar ringkasan dan CSV
  hanya berisi data sungguhan: Supabase → Authentication → Users → hapus 10 akun contoh
  (alias Gmail akun admin, `…+pasien01` s.d. `…+pasien10`). Menghapus akun otomatis
  menghapus `profiles`, `learning_progress`, dan `quiz_attempts` miliknya (on delete
  cascade). Akun admin peneliti jangan ikut dihapus.

### 49. Ganti kata sandi dan sesi di HP lain — Info (Tahap 9)

- Setelah kata sandi diganti, HP lain yang sudah masuk ke akun yang sama kemungkinan tetap
  masuk sampai sesinya berakhir; aplikasi tidak memaksa keluar perangkat lain. Belum diuji
  dengan dua HP. Bila perlu, peneliti dapat mengakhiri semua sesi akun lewat dashboard
  Supabase (Authentication → Users → akun → Sign out / hapus sesi).
- Mengubah nama tidak mengubah `user_metadata.full_name` di Auth (hanya
  `profiles.full_name`, yang dipakai aplikasi, view admin, dan CSV).

### 50. Mesin HTTP diganti ke OkHttp — SELESAI (audit akhir)

- Audit dengan server sungguhan menemukan `PATCH` gagal lewat mesin `ktor-client-android`
  di JVM (`ProtocolException: Invalid HTTP method: PATCH`), dan galatnya tampil sebagai
  "Tidak ada koneksi internet". PATCH dipakai tombol **Lanjut** di Tata Cara (setiap
  pasien baru) dan **Ubah nama**. Di HP Android kemungkinan besar tetap jalan, tetapi
  belum pernah dibuktikan; risikonya pasien baru tertahan di Tata Cara.
- Diputuskan: mesin diganti ke `ktor-client-okhttp` (mesin yang dianjurkan Ktor untuk
  Android). OkHttp dikunci ke 5.4.0 karena 5.5.x menuntut compileSdk 37. Setelah diganti,
  kedua PATCH lulus terhadap server sungguhan.
- Tetap perlu dicoba di HP: daftar akun baru → Lanjut di Tata Cara → masuk Beranda (B3).

### 51. Pasien masih bisa mengubah `consent_given_at` miliknya — SELESAI (disetujui pemilik, 2026-12-12)

- Hak kolom `authenticated` di `profiles` mencakup UPDATE `consent_given_at`. Aplikasi
  tidak pernah mengubahnya setelah daftar, tetapi pasien yang paham API secara teori bisa
  mengubah waktu persetujuannya sendiri (bukan milik orang lain; RLS tetap membatasi).
- Usul (butuh persetujuan pemilik, karena mengubah skema): migration kecil
  `revoke update (consent_given_at) on public.profiles from authenticated;`.
- Dijalankan atas persetujuan pemilik sebagai migration
  `20261212032627_lock_consent_given_at.sql` (tercatat di riwayat migration project).
  Diuji: mengubah waktu persetujuan → 403; ubah nama dan tandai panduan tetap berhasil;
  pendaftaran tetap bisa mengisi waktu persetujuan (hak INSERT tidak diubah).

### 52. Peringatan Security Advisor Supabase — Info

- `rls_auto_enable()` dapat "dieksekusi" anon: fungsi ini *event trigger* bawaan
  dashboard (menyalakan RLS otomatis di tabel baru). Dicoba lewat API → ditolak
  (`cannot display a value of type event_trigger`). Aman.
- `is_admin()` dapat dieksekusi pengguna masuk: memang perlu untuk RLS dan hanya
  menjawab apakah dirinya admin. Aman.
- *Leaked password protection* (cek HaveIBeenPwned) mati; fitur ini hanya untuk paket
  Supabase berbayar.

### 53. Rilis otomatis GitHub — Tahan (pemilik mengisi secret)

- Sesi pengembang tidak diizinkan mengakses API secret/Actions GitHub (HTTP 403 dari
  proxy), jadi enam secret harus diisi pemilik sendiri (`docs/RILIS.md` bagian 0.1).
  Nilainya ada di berkas yang diserahkan bersama keystore, **bukan** di repo.
- Workflow belum pernah berjalan di GitHub. Isinya sudah dicek `actionlint`, dan langkah
  versi, dekode keystore, build bertanda tangan, serta `apksigner` sudah dijalankan
  persis di mesin pengembang dengan keystore rilis (hasil: tanda tangan v2 valid,
  versionCode 10000, versionName 1.0.0).
- Repo publik → halaman rilis publik; siapa pun bisa mengunduh APK dan mendaftar.
- **Keystore wajib disimpan pemilik** (dua cadangan + pengelola kata sandi). Pengembang
  tidak menyimpan salinan setelah sesi berakhir; secret GitHub tidak bisa dibaca ulang.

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

### 54. Teks antarmuka R2 di luar dokumen revisi — Lewati (pemilik/ahli)

- Judul dan ringkasan 17 bagian, penjelasan akordeon tanda gejala, dan isi
  lembar info gen BRCA1/BRCA2/TP53 adalah teks pendamping antarmuka paritas
  aplikasi lama, bukan teks verbatim dokumen revisi. Judul akordeon sendiri
  verbatim. MateriTest menjaga isi verbatim dan mengecualikan teks pendamping
  ini secara tertulis. Bila validasi ahli menuntut perubahan, ubah di
  `domain/Materi.kt` saja.
- "Selesai & Lanjut" maju ke bagian berikutnya yang belum selesai (sesuai
  plan revisi 5.1); bila yang tersisa hanya di belakang, kembali ke bagian
  itu. Pop-up selesai hanya di bagian terakhir saat modul tuntas.

### 55. Unduh PDF dari hasil kuis (R3) vs PDF gaya lama (R5) — Info

- R3 menambahkan tombol Unduh PDF di layar hasil memakai pengekspor PDF
  ringkasan yang sudah ada (share sheet, bisa disimpan ke Drive/Unduhan dari
  sana). PDF hasil gaya lama (A4 dua halaman, tabel pernyataan/jawaban/kunci/
  nilai, tersimpan langsung ke Downloads/PAKAR) adalah lingkup R5 dan belum
  dikerjakan; jangan dianggap selesai dari tombol R3 ini.

### 56. R4 dipecah dua; uji live email/Google penunggu HP — Info

- R4 bagian pertama (reset kata sandi deep link, hapus hubungi peneliti,
  sitasi gen) dikerjakan lebih dulu; login Google menyusul bagian kedua.
- Redirect allowlist server sudah memuat pakar://reset-password dan
  pakar://auth-callback sejak R0, tetapi kirim email reset sungguhan dan
  membuka tautannya di HP belum teruji di run ini (tidak ada HP/akses email
  pasien uji). Bila email Supabase bawaan lambat/terbatas, itu batas rate
  limit proyek gratis, bukan kode aplikasi.

### 57. Modul 1 empat bagian: teks bagian 4 dan migration live — Lewati

- Ringkasan bagian 4 (Dampak kualitas hidup) belum dikirim pemilik
  aplikasi; teks lama dipertahankan. Ganti di `domain/Materi.kt` saja
  begitu ringkasan berikutnya datang, MateriTest disesuaikan ke dokumennya.
- Migration `20261212163000_modul1_empat_bagian.sql` belum diterapkan live
  (akses server sah tidak tersedia di run ini). Sampai diterapkan, aplikasi
  baru yang menandai bagian `m1-mengapa-penting`/`m1-proses-terjadinya`
  akan ditolak batasan server lama; jalankan SQL itu di proyek pakar-muse
  sebelum APK ini dipakai pasien contoh.

### 58. Login Google: konfigurasi build dan uji live — Lewati (pemilik/HP)

- Kode R4 login Google selesai dan Web Client ID tidak ditulis di repo
  (keputusan konfigurasi). Secret GitHub `PAKAR_GOOGLE_WEB_CLIENT_ID` terbukti
  sudah terisi: workflow rilis v1.2.0 (run 48969017760) lolos pemeriksaan
  secret. `google.webClientId` di local.properties hanya perlu untuk build
  lokal.
- Belum teruji di HP sungguhan: memilih akun Google, pasien baru melewati
  persetujuan + panduan, dan penautan identitas email sama (akun email+kata
  sandi lalu Google email sama harus tetap satu pasien; kode memakai profil
  yang ada, tetapi penautan di sisi server hanya terbukti live). SHA-1 debug
  juga belum didaftarkan ke kredensial Android Google, jadi APK debug CI
  mungkin ditolak Google sampai SHA-1 debug ditambahkan atau memakai APK
  rilis bertanda tangan rilis.
- Pasien Google tidak punya kata sandi aplikasi; menu Ganti kata sandi di
  Profil kini disembunyikan untuk mereka (R7: `auth_provider` disimpan di
  sesi, golden `profil_google`).

### 59. Bagikan Aplikasi: split APK dan Android lama — Info

- Yang dibagikan adalah berkas APK yang sedang terpasang
  (`applicationInfo.sourceDir`). Bila terpasang sebagai split bundle
  (mis. dari Play Store), hanya APK dasar yang dibagikan dan mungkin tidak
  bisa dipasang di HP lain; lembar bagikan menampilkan catatan itu bila
  terdeteksi. APK CI/rilis PAKAR adalah APK tunggal, jadi jalan utama aman.
- Simpan ke Unduhan memakai MediaStore Downloads/PAKAR di Android 10+;
  Android 9 ke bawah (minSdk 24) diarahkan ke pemilih folder agar tidak
  perlu izin penyimpanan lama.
- Daftar Sumber 13 rujukan masih nama-tahun saja tanpa judul/jurnal/tautan
  (seperti aplikasi lama); rincian pustaka lengkap menunggu daftar pustaka
  proposal pemilik/dosen.

### 60. PDF hasil di Android lama dan penimpaan Unduhan — Info

- Simpan langsung ke Unduhan/PAKAR memakai MediaStore (Android 10+). Di
  Android 9 ke bawah (minSdk 24) PDF dibagikan lewat share sheet agar bisa
  disimpan ke Drive/Unduhan dari sana, tanpa meminta izin penyimpanan lama.
- Unduh ulang pengerjaan yang sama menimpa berkas lama bernama sama di
  Unduhan/PAKAR (salinan milik aplikasi dihapus dulu lewat MediaStore).
  Berkas yang sudah dipindah/diganti nama pengguna tidak ikut tertimpa.
- Uji HP tetap penunggu: unduh PDF dari hasil dan riwayat, buka dari
  Unduhan/PAKAR, bagikan, dan pastikan isinya sama dengan lembar jawaban.

### 61. Verifikasi angka admin live (R6) — Lewati (pemilik/akses)

- Kode R6 selesai di aplikasi, tetapi angka dashboard/CSV terhadap 10
  pasien contoh di server live belum dibuktikan di run ini: tidak ada
  akses admin sah di run (kata sandi admin tidak dicatat). Pemilik cukup
  masuk sebagai admin di HP, cocokkan total pasien, sebaran kategori
  skor pertama, modul/bagian selesai, lalu ekspor CSV dan cocokkan satu
  baris pasien. Sampai migration modul 1 diterapkan live (butir 57),
  bagian modul 1 contoh lama bisa tampil belum lengkap.
- Daftar cleanup akun contoh memakai pola alias, bukan alamat persis,
  karena repo publik; alamat persis ada di dashboard Supabase.

### 62. Label Latest GitHub menunjuk v1.1.3, bukan v1.2.0 — Lewati (pemilik)

- v1.1.3 (branch lain, commit `ee5b6e9`) terbit 2026-12-12 19:03 WIB,
  sesudah v1.2.0 branch `muse` (18:37 WIB), jadi endpoint rilis terbaru
  GitHub mengembalikan v1.1.3. Siapa pun mengunduh "Latest" mendapat build
  lama dengan server berbeda; data uji bisa terbelah bila dipasang untuk
  pengujian revisi.
- Run ini tidak mengubah rilis/branch lain (batas kerja). Pemilik bisa
  menandai v1.2.0 sebagai Latest di halaman rilis, atau membiarkannya
  selama perbandingan dua build masih berjalan, dengan catatan unduhan uji
  revisi selalu dari tag `v1.2.0`.

- Pembaruan 2026-12-12 19:43 WIB: v1.1.4 (branch lain) terbit 19:37 WIB;
  "Latest" kini v1.1.4. Peringatan yang sama berlaku: unduhan uji revisi
  selalu dari tag `v1.2.0`.

### 63. CI flaky unduhan Robolectric dari Maven Central — diperbaiki 2026-12-12

- Dua run CI branch `muse` (48975714856, 48977071149) gagal karena 13
  kelas Robolectric tidak bisa mengunduh citra android-all dari Maven
  Central (`MavenArtifactFetcher`, HTTP 429/IO), pada commit dokumentasi.
- Perbaikan: mirror resmi Maven Central milik Google untuk unduhan
  Robolectric (`app/build.gradle.kts`) + cache CI
  `~/.m2/repository/org/robolectric`. Bila masih gagal, rerun job gagal;
  jangan mengubah kode uji untuk kegagalan jaringan ini.
- Berulang 2026-12-12 20:48 WIB di jalur lain: run 48981531144 gagal
  resolusi dependensi Gradle (`nativeruntime-dist-compat`, 429 dari
  repo.maven.apache.org). Mirror Google yang sama kini juga dipasang
  sebelum `mavenCentral()` di `settings.gradle.kts`.
