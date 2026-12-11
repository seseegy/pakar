# plan.md — Rencana pembangunan ulang PAKAR dari nol

Rencana lengkap merevisi seluruh source lama menjadi APK baru yang proper, bagus,
dan stabil: semua fungsi, UI/UX, logika, dan backend normal, server memakai
Supabase. Isi materi dan kuis mengikuti dokumen revisi. Gambar ilustrasi dan gambar
lain memakai yang sudah ada, tidak diganti.

Dokumen pendamping yang hidup selama pengerjaan:

- `docs/sofar.md` — catatan apa saja yang sudah dikerjakan. Diperbarui setiap
  menyelesaikan satu langkah plan, sebelum lanjut ke langkah berikutnya.
- `docs/flaky.md` — hal yang masih membingungkan atau meragukan. Dicatat lalu
  dilewati memakai keputusan bawaan di plan ini, supaya pengerjaan tidak macet.
  Ditinjau ulang saat jawaban dari Udin/dosen datang.
- Analisis source lama ada di branch `analisis/source-lama`
  (`info.md`, `uiux.md`, `backend.md`, `wrong.md`, `flaky.md`). Plan ini adalah
  jawaban atas temuan-temuan di sana, terutama 44 butir `wrong.md`.

Aturan kerja:

1. Tidak push langsung ke `main`. Seluruh pengerjaan sampai selesai di branch
   `plan/pembangunan-ulang`, digabung ke main hanya atas keputusan pemilik repo.
2. Selesai satu langkah: perbarui `sofar.md`. Ragu di tengah jalan: catat di
   `flaky.md`, ambil keputusan bawaan, lanjut.
3. Setiap fase punya kriteria selesai yang bisa diuji. Fase berikutnya tidak mulai
   sebelum kriteria fase ini terpenuhi, kecuali dicatat alasannya di `sofar.md`.
4. Tanpa subagent. Semua dikerjakan langsung.
5. Build dan tes lewat CI GitHub Actions, karena sandbox tidak bisa Gradle.

## 1. Tujuan dan prinsip

Tujuan akhir:

1. Pasien belajar 4 modul materi dan mengerjakan kuis 14 pernyataan, datanya
   tercatat di server sejak pendaftaran.
2. Pemilik melihat seluruh data pasien dari dashboard Supabase dan mengekspornya
   untuk analisis skripsi.
3. APK final bertanda tangan release milik pemilik, package resmi, siap dicatatkan
   hak ciptanya di DJKI oleh pemilik.

Prinsip perbaikan dari versi lama:

- Satu jalur akun resmi di server, aplikasi online only. Tidak ada akun lokal
  murni dan tidak ada mode offline; semua data langsung tercatat di Supabase.
- Pemilik adalah admin sejak desain awal, bukan tempelan. RLS membedakan pasien
  dan admin.
- Isi dikunci dari dokumen revisi. Penyimpangan lama (referensi 13 vs 8, tata cara
  tidak di beranda, ilustrasi dipakai ulang) diputuskan eksplisit di plan ini atau
  dicatat di `flaky.md`, tidak dibiarkan menggantung.
- Keamanan data pasien: consent saat daftar, backup dimatikan, tidak ada data
  pribadi di log, pesan error ramah dan berbahasa Indonesia.
- Rekayasa bersih: package resmi, dependensi seimbang dan hanya yang dipakai,
  minify + shrink di release, tes perilaku, CI hijau.

Keputusan bawaan agar tidak macet (boleh diubah pemilik, catat di `flaky.md`):

- Package `id.ac.umpku.pakar`, versi awal 1.0.0, minSdk 24, targetSdk 36.
- Login hanya email + password lewat Supabase Auth. Tidak ada Google Sign-In,
  tidak ada username.
- Aplikasi online only: tanpa koneksi, aplikasi menampilkan keadaan tidak ada
  koneksi dan meminta pasien mencoba lagi. Materi tetap statis di aplikasi,
  tetapi sesi, progress, dan kuis selalu ke server.
- Kuis bisa dikerjakan kapan saja dan berulang kali. Untuk analisis penelitian
  dipakai skor pengerjaan pertama setiap pasien; pengerjaan berikutnya tercatat
  sebagai riwayat belajar.
- Data yang dikumpulkan hanya: nama, email, waktu selesai modul, jawaban dan
  skor kuis. Tidak mengumpulkan data lain di luar itu.
- Dashboard pemilik memakai bawaan Supabase dulu. Halaman admin khusus hanya bila
  dosen memintanya.
- Panduan tata cara tampil sekali setelah daftar, dan ringkasannya ada di beranda
  sesuai revisi. Tidak muncul di setiap login.
- Progress dihitung dari bagian yang selesai, bukan modul yang tuntas saja, tetap
  dilaporkan dalam kerangka 5 bagian (4 materi + kuis).
- Referensi mengikuti dokumen revisi (8), sitasi tambahan lama dicatat di
  `flaky.md` menunggu kepastian validasi.
- Ilustrasi memakai gambar lama apa adanya, termasuk pemetaan ulang topiknya
  dibenahi sebisa mungkin tanpa gambar baru.

## 2. Struktur proyek masa depan

```
pakar/
  README.md
  PROJECT.md
  docs/
    plan.md  sofar.md  flaky.md
    BREAKDOWN.md  SUMMARY.md  SOURCE_ANALYSIS.md
    REVISI_MATERI_ANALYSIS.md  HAK_CIPTA_RESEARCH.md  revisi_materi.txt
  supabase/
    migrations/            SQL skema + RLS, berurutan dan bisa diulang
    seed.sql               data contoh untuk uji (bukan data pasien)
    queries/rekap.sql      query rekap skripsi siap pakai
  app/
    build.gradle.kts
    src/main/
      AndroidManifest.xml
      java/id/ac/umpku/pakar/
        MainActivity.kt
        PakarApplication.kt
        core/
          designsystem/    tema, warna, tipografi, komponen bersama
          ui/              keadaan layar bersama (loading, kosong, error)
          util/            tanggal, format, hasil operasi
        data/
          content/         PakarContent: modul, kuis, referensi, panduan
          remote/          klien Supabase: auth, profil, progress, kuis
          repository/      satu-satunya pintu data untuk UI
        feature/
          auth/            splash, masuk, daftar, consent, lupa password
          guide/           tata cara penggunaan
          home/            beranda
          materials/       hub, overview modul, detail bagian
          quiz/            kuis, hasil, lembar jawaban
          progress/        progress dan riwayat
          profile/         profil, data diri, bantuan, tentang, sumber
        navigation/        rute dan kerangka tab/rail
      res/                 string, tema, ikon, ilustrasi lama, font
    src/test/              tes unit: isi, skor, repository, viewmodel
    src/androidTest/       tes UI alur utama
  .github/workflows/
    ci.yml                 build + tes unit + lint pada setiap branch/PR
    release.yml            APK/AAB release bertanda tangan, manual dispatch
  gradle/libs.versions.toml
  build.gradle.kts  settings.gradle.kts  gradle.properties
```

Aturan struktur: fitur tidak saling mengimpor layar fitur lain; komunikasi lewat
navigasi dan repository. `core` tidak tahu soal fitur. Isi materi hanya hidup di
`data/content`, tidak tersebar di layar.

## 3. Stack dan versi

- Kotlin + Jetpack Compose + Material3, Navigation Compose, MVVM dengan StateFlow.
- Versi disamakan generasinya saat fondasi dibuat: AGP, Kotlin, Compose BOM,
  Lifecycle dan Navigation dipilih sebagai satu set yang saling mendukung dan
  dicatat di `sofar.md`. Tidak mengulang ketimpangan versi lama.
- Tanpa Room dan tanpa cache offline, karena aplikasi online only. DataStore
  hanya untuk preferensi ringan bila perlu. Sesi dipegang Supabase Auth.
- Supabase Kotlin client (auth + postgrest) atau REST langsung bila client
  bermasalah; keputusan dicatat saat fase fondasi dengan alasan.
- Ikon: hanya ikon yang dipakai, bukan Material Icons Extended utuh.
- Font Poppins + Inter dengan file bobot asli, atau satu keluarga font bila bobot
  asli tidak tersedia. Tidak ada sintesis bobot dari satu file.
- Tes: JUnit + coroutines-test untuk unit, Compose UI test untuk alur utama.
- Render golden Compose lewat CI GitHub Actions memakai Roborazzi, karena
  sandbox tidak bisa menjalankan Gradle. Workflow punya mode record untuk
  merekam golden dan mengunggahnya sebagai artifact, mode verify untuk
  membandingkan pada CI biasa. Cara ini sudah terbukti di proyek wisp-orb.

## 4. Panduan backend (Supabase)

### 4.1 Project dan kepemilikan

- Project Supabase dibuat atas akun pemilik (pacar Udin), region Singapore.
- Anon key boleh di aplikasi karena dibatasi RLS. Service role key tidak pernah
  masuk aplikasi, repo, atau chat.
- Skema dikelola sebagai migration SQL di `supabase/migrations/`, bukan klik
  manual yang tidak tercatat.

### 4.2 Skema

```sql
profiles(
  id uuid PK -> auth.users, full_name, role patient|admin,
  onboarding_completed bool, consent_at timestamptz,
  created_at, updated_at)

learning_progress(
  id uuid PK, user_id -> profiles, module_id 1..4, option_id,
  completed bool, completed_at, updated_at,
  unik(user_id, option_id))

quiz_attempts(
  id uuid PK, user_id -> profiles, correct_count, wrong_count,
  score_percent, category Baik|Cukup|Kurang, answers jsonb 14 item,
  completed_at, created_at,
  check(correct_count + wrong_count = 14))
```

- Skor dan kategori dihitung ulang di server (trigger atau fungsi) dari `answers`,
  bukan dipercaya dari klien. Ini menutup lubang pemalsuan skor versi lama.
- Waktu pengerjaan memakai waktu server untuk `created_at`; waktu perangkat hanya
  keterangan tambahan bila diperlukan.
- Email adalah identitas pasien, dipegang Supabase Auth. Tidak ada username.
- Waktu selesai modul diturunkan dari progress bagian: modul selesai saat seluruh
  bagiannya selesai, waktunya adalah waktu penyelesaian bagian terakhir.

### 4.3 RLS dan peran

- RLS aktif di semua tabel, default deny.
- Pasien: baca/tulis hanya baris miliknya. Tidak bisa mengubah `role`.
- Admin: baca semua profil, progress, dan kuis. Admin ditetapkan manual oleh
  pemilik project di tabel `profiles`.
- `quiz_attempts` tidak bisa diubah/dihapus dari aplikasi.
- Tes RLS ditulis sebagai SQL/skrip uji: pasien A tidak bisa membaca pasien B,
  admin bisa membaca semua, anon tidak bisa apa-apa.

### 4.4 Auth dan consent

- Daftar email + password, verifikasi email mengikuti pengaturan project.
- Layar persetujuan penggunaan data penelitian sebelum akun dibuat; waktu
  persetujuan disimpan di `profiles.consent_at`.
- Lupa password lewat email Supabase.
- Hapus akun: jalur permintaan ke pemilik untuk rilis pertama, fungsi mandiri
  menyusul bila dosen/etik memintanya. Dicatat di `flaky.md`.

### 4.5 Online only

- Aplikasi mensyaratkan koneksi internet. Tanpa koneksi tampil layar keadaan
  tidak ada koneksi dengan tombol coba lagi, bukan data kosong atau data basi.
- Progress dan kuis ditulis langsung ke Supabase. Gagal kirim ditampilkan sebagai
  error yang bisa dicoba lagi, tidak disimpan diam-diam di perangkat.
- Kuis bersifat tambah-saja. Pengerjaan pertama setiap pasien adalah skor
  analisis; pengerjaan berikutnya riwayat belajar.

### 4.6 Sisi pemilik

- Dashboard Supabase: Table Editor untuk melihat pasien/progress/kuis, ekspor CSV.
- `supabase/queries/rekap.sql`: jumlah pasien, distribusi kategori skor
  pengerjaan pertama,
  rata-rata skor, progress per modul, daftar pasien belum mengerjakan kuis.
- Paket gratis tertidur setelah sekitar 7 hari tanpa aktivitas: selama penelitian
  jaga aktivitas berkala atau naik paket. Diingatkan di `sofar.md` saat serah terima.

## 5. Panduan UI/UX, desain, dan layout

Mempertahankan identitas versi lama yang sudah dikenal pasien, diperbaiki
konsistensinya. Rincian inventaris lama ada di `uiux.md` branch analisis.

### 5.1 Desain

- Palet pink yang sama: primary #C2185B, primaryDark #8C0032, pastel #FCE4EC,
  latar #FFFBFD, teks #2D1622/#6D4C5D, hijau sukses, kuning peringatan, merah error.
- Tema terang dulu. Mode gelap hanya bila sempat dan teruji, bukan setengah jadi.
- Radius kartu 16–24 dp, chip 99 dp, tombol utama tinggi 52 dp. Border kartu
  1 dp outline pink, kartu selesai beraksen hijau.
- Tipografi Poppins untuk judul, Inter untuk isi, skala sama seperti lama.
- Ilustrasi lama dipakai apa adanya, dikonversi lokal ke WebP kualitas 80
  (uji 2026-12-12: 12 gambar 5.460 KB menjadi 392 KB, 93% lebih kecil).
  Pemetaan gambar ke bagian ditinjau agar
  sedekat mungkin dengan topik; pengulangan yang tidak terhindarkan dicatat.
- Semua teks di `strings.xml`. Sapaan satu suara: "kamu" untuk pasien.
- Aksesibilitas: target sentuh >= 48 dp, contentDescription bermakna, kontras teks
  pendukung diperiksa, ukuran huruf mengikuti pengaturan sistem, tidak ada informasi
  yang hanya disampaikan warna.

### 5.2 Navigasi dan kerangka

- Gerbang sesi: memuat, belum masuk, sudah masuk. Layar error punya tombol coba
  lagi, bukan hanya keluar.
- Belum masuk: Splash -> Masuk <-> Daftar (+ consent). Sudah masuk pertama kali:
  Panduan sekali, lalu kerangka utama.
- Tab utama Beranda, Materi, Progress, Profil. Layar lebar memakai navigation rail.
- Layar detail: header dengan back, isi gulir, bilah aksi bawah lengket.
- Back dari detail materi kembali ke tempat yang masuk akal, keluar kuis di tengah
  pengerjaan meminta konfirmasi.
- Setiap layar punya keadaan memuat, kosong, dan error yang jelas. Keadaan memuat
  tidak ditampilkan sebagai data kosong.

### 5.3 Layar

1. Splash: merek, logo kampus, tagline, ilustrasi lama, tombol Mulai.
2. Masuk: email, password dengan tombol mata, lupa password, tautan daftar.
   Error ramah, tidak meneruskan pesan mentah server.
3. Daftar: nama lengkap, email, password, konfirmasi, persetujuan data.
   Validasi per field saat mengetik dan saat submit, indikator kekuatan password
   sederhana.
4. Panduan: 4 langkah tata cara, tombol Mulai Belajar. Ringkasan tata cara juga
   tampil di beranda sesuai revisi.
5. Beranda: sapaan nama, hero dukungan, tombol Mulai Belajar ke bagian berikutnya
   yang belum selesai, kartu kemajuan yang jujur (bagian selesai dari total),
   daftar modul + kuis, ringkasan tata cara, teks Sumber & catatan versi revisi,
   footer institusi.
6. Hub Materi: kartu 4 modul dengan progress per modul.
7. Overview Modul: banner ilustrasi lama, intro, daftar bagian, tombol lanjut.
8. Detail Bagian: judul, ilustrasi, isi poin/langkah/catatan/sitasi, akordeon
   gejala, lembar info gen, pilihan bagian lain, tombol Selesai & Lanjut.
   Menandai selesai mensyaratkan isi sudah digulir sampai bawah.
9. Kuis: indikator nomor, kartu pernyataan, Benar/Salah, sebelum/selanjutnya,
   peringatan soal kosong yang bisa diketuk, konfirmasi selesai. Kuis bisa
   dikerjakan kapan saja dan berulang kali; skor analisis adalah pengerjaan
   pertama, hasil dan pembahasan tampil setelah submit.
10. Hasil Kuis: kategori, persen, benar/salah, ringkasan peserta, unduh PDF,
    lihat jawaban, ulangi, kembali ke beranda.
11. Progress: persen keseluruhan dan per modul, status kuis, jalan ke riwayat.
12. Riwayat: status materi per modul, daftar pengerjaan kuis, unduh ulang PDF.
13. Profil: identitas, data diri, riwayat, tata cara, bantuan, tentang, sumber,
    keluar dengan konfirmasi. Bagikan aplikasi hanya bila diputuskan perlu, dan
    yang dibagikan adalah build release resmi, bukan salinan APK terpasang.
14. Tentang dan Sumber: teks tentang + disclaimer, daftar referensi sesuai revisi
    dengan pencarian, kartu Sumber dan Catatan.

### 5.4 Gerak

- Transisi antar layar halus dan singkat, animasi masuk kartu seperlunya,
  AnimatedVisibility untuk banner dan akordeon, dialog dan bottom sheet bawaan
  Material3. Menghormati reduced-motion sebisa Compose. Tidak ada animasi yang
  menghalangi pasien lanjut.

## 6. Rencana pengerjaan berurutan

Semua fase dikerjakan di branch `plan/pembangunan-ulang`. Selesai satu fase -> perbarui `sofar.md`, ragu -> catat
`flaky.md` lalu lanjut dengan keputusan bawaan.

### Fase 0 — Fondasi proyek

- Struktur folder sesuai bagian 2, package `id.ac.umpku.pakar`.
- Set versi dependensi yang seimbang, katalog bersih hanya yang dipakai.
- Tema, warna, tipografi, komponen dasar, string resource.
- CI: build debug, tes unit, lint pada push branch dan PR.
- Selesai bila: aplikasi kosong bertema PAKAR ter-build hijau di CI.

### Fase 1 — Supabase dan skema

- Migration `profiles`, `learning_progress`, `quiz_attempts`, fungsi hitung skor,
  RLS pasien/admin, tes RLS.
- Query rekap awal. Seed data contoh untuk uji.
- Selesai bila: tes RLS lulus, admin bisa membaca semua, pasien terisolasi,
  skor palsu dari klien terkoreksi server.

### Fase 2 — Auth, consent, dan gerbang sesi

- Splash, masuk, daftar + consent, lupa password, keluar.
- Profil dibuat saat daftar, panduan sekali setelah daftar.
- Selesai bila: alur daftar -> panduan -> beranda kosong berjalan, login ulang
  tidak memunculkan panduan, error tampil ramah.

### Fase 3 — Materi

- `PakarContent` dari dokumen revisi: 4 modul, 17 bagian, gejala, info gen,
  sitasi, referensi 8, panduan, teks sumber-catatan.
- Beranda, hub, overview, detail, akordeon, lembar gen, dialog selesai modul.
- Progress bagian tersimpan langsung ke Supabase, waktu selesai modul tercatat.
- Selesai bila: progress dan waktu selesai modul tampil benar di dashboard,
  tata cara dan teks sumber-catatan ada di beranda.

### Fase 4 — Kuis

- 14 pernyataan dan kunci dari revisi, navigasi soal, konfirmasi, hasil, kategori,
  lembar jawaban, riwayat pengerjaan.
- Submit langsung ke Supabase, skor diverifikasi server. Kuis bisa diulang
  kapan saja; pengerjaan pertama ditandai sebagai skor analisis.
- Selesai bila: skor cocok hitungan server, riwayat tampil benar, rekap
  mengambil pengerjaan pertama.

### Fase 5 — Progress, riwayat, profil, info

- Progress keseluruhan dan per modul yang jujur, riwayat materi dan kuis.
- Profil, ganti nama, bantuan, tentang, sumber dengan pencarian, keluar.
- Selesai bila: angka progress cocok dengan data server untuk akun contoh.

### Fase 6 — PDF dan berkas

- PDF hasil kuis A4 dari data pengerjaan, simpan ke Downloads, bagikan.
- Nama panjang dan teks panjang tidak merusak tata letak, unduh ulang tidak
  menumpuk salinan tanpa kendali.
- Selesai bila: PDF dua halaman rapi untuk nama pendek dan panjang, teruji visual.

### Fase 7 — Sisi pemilik dan rekap

- Verifikasi dashboard: semua pasien, progress, kuis terlihat dan bisa diekspor.
- Query rekap final sesuai kebutuhan tabel skripsi.
- Panduan singkat pemilik: masuk dashboard, melihat data, ekspor, menetapkan admin,
  menjaga project tidak tertidur.
- Selesai bila: akun pasien contoh yang baru daftar dan mengerjakan kuis muncul
  lengkap di dashboard dan hasil ekspor.

### Fase 8 — Pengujian dan pengerasan

- Tes unit isi/skor/repository/viewmodel, tes UI alur utama, golden layar kunci
  dirender dan diverifikasi lewat CI GitHub Actions (Roborazzi).
- Uji tanpa koneksi, jaringan putus di tengah submit, login kedaluwarsa, data kosong,
  huruf besar sistem, layar kecil dan lebar.
- `allowBackup=false`, tidak ada data pribadi di log, pesan error bersih,
  minify + shrink release teruji tidak merusak.
- Selesai bila: CI hijau penuh dan daftar uji manual di `sofar.md` tercentang.

### Fase 9 — Rilis dan hak cipta

- Keystore release milik pemilik, signing lewat secret CI, versionCode/name jelas.
- Build release diuji di HP, distribusi ke pasien diputuskan (file resmi, bukan
  salinan APK debug).
- PDF contoh ciptaan: cover, potongan program awal-akhir, screenshot, manual.
- Pemilik mengajukan hak cipta di DJKI, surat pencatatan terbit.
- Selesai bila: APK release terpasang dan berjalan di HP pasien contoh, data masuk
  ke dashboard pemilik, bahan hak cipta siap diajukan.

## 7. Di luar cakupan rilis pertama

- Gambar ilustrasi baru, mode gelap, notifikasi, fitur AI/Gemini, biometrik,
  halaman admin khusus, hapus akun mandiri. Semuanya hanya masuk
  bila diminta eksplisit dan dicatat sebagai fase tambahan di plan ini.
