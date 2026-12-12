# PAKAR — Platform Aplikasi Kanker

Aplikasi edukasi kanker payudara untuk penelitian skripsi, Universitas Muhammadiyah
PKU Surakarta. Dibangun ulang dari nol: Android + Supabase, isi materi mengikuti dokumen
revisi yang sudah divalidasi, pemilik dapat melihat seluruh data pasien dari dashboard
admin di dalam aplikasi, versi final dicatatkan hak ciptanya di DJKI oleh pemilik.

Dokumen pendukung ada di folder `docs/`. Acuan utama isi materi, soal, dan teks aplikasi
adalah `docs/revisi_materi.txt`.

## 1. Tujuan

1. Pasien belajar materi kanker payudara dan mengerjakan kuis pengetahuan 14 pernyataan.
2. Pemilik/peneliti melihat seluruh data pasien dari dashboard admin dan mengekspornya
   untuk analisis skripsi.
3. Versi final siap dicatatkan hak ciptanya (DJKI, Program Komputer) atas nama pemilik.

Bukan alat diagnosis. Disclaimer edukasi ditampilkan di aplikasi. Isi materi, soal, dan
kunci jawaban dikunci sesuai dokumen revisi; perubahan isi setelah validasi ahli
memerlukan validasi ulang.

## 2. Stack

- Android: Kotlin, Jetpack Compose, Material 3, Navigation Compose, MVVM.
- Package: `id.snr.pakar` (bisa diubah sebelum rilis/hak cipta). minSdk 24,
  targetSdk 36, compileSdk 36. Versi awal 1.0.0 (versionCode 1).
- Lokal: DataStore (sesi). Aplikasi online; tidak ada cache/antrean offline (keputusan
  pemilik 2026-12-11).
- Server: Supabase — Postgres, Auth, Row Level Security, REST. Region Tokyo
  (ap-northeast-1). Project ref: `hepumyvijtveebtxgexs`.
  Skema database disimpan sebagai migration di folder `supabase/migrations/` dan
  diterapkan lewat Supabase CLI. Anon key boleh ada di aplikasi (dibatasi RLS);
  service role key tidak pernah masuk aplikasi atau repo.
- Build: Gradle wrapper. Build dan tes dijalankan di mesin pengembang.
- Signing: keystore release milik pemilik, password dari environment, file keystore
  tidak masuk repo.

## 3. Arsitektur

```
Aplikasi Android (satu APK untuk pasien dan pemilik)
  UI Compose -> ViewModel -> Repository
                              '- Supabase client (Auth + Postgres REST)
                                        |
                              Supabase Postgres + RLS
                                        |
Pemilik -> Dashboard admin di dalam aplikasi (peran admin)
```

- Online: materi statis di aplikasi; progres per bagian dan hasil kuis langsung
  dikirim ke Supabase. Tanpa internet, layar menampilkan pesan dan tombol coba lagi.
- Semua akun tercatat di server. Tidak ada akun lokal murni.
- Peran: `patient` dan `admin` di tabel `profiles`. Admin ditetapkan manual oleh
  pemilik project; tidak ada pendaftaran admin dari aplikasi.
- Login pasien: email/password dan Google Sign-In (Credential Manager). Akun admin
  masuk dengan email/password. Akun Google tetap melewati persetujuan data dan panduan.

## 3.1 Alur belajar dan kuis

Mengikuti dokumen revisi:

1. Pasien mendaftar (nama lengkap, email, kata sandi) dan menyetujui penggunaan data.
2. Pasien membaca materi (4 modul).
3. Setelah membaca, pasien mengerjakan kuis 14 pernyataan.

Kuis tidak dikunci dan dapat dikerjakan kapan saja, sama seperti aplikasi lama. Di layar
kuis ada catatan "Kerjakan setelah membaca keempat modul". Pasien yang mengerjakan
kuis tanpa membaca terlihat dari jumlah modul selesai di dashboard admin.

Setiap pengerjaan kuis tercatat sebagai riwayat. Untuk analisis penelitian dipakai
hasil pengerjaan pertama.

## 4. Skema database

Skema lengkap ada di `supabase/migrations/20261211220000_init_schema.sql`.

```sql
create table public.profiles (
  id uuid primary key references auth.users (id) on delete cascade,
  full_name text not null check (char_length(full_name) between 1 and 80),
  role text not null default 'patient' check (role in ('patient', 'admin')),
  onboarding_completed boolean not null default false,
  consent_given_at timestamptz,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create table public.learning_progress (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references public.profiles (id) on delete cascade,
  module_id int not null check (module_id between 1 and 4),
  section_id text not null references public.module_sections (module_id, section_id),
  completed_at timestamptz,
  last_read_at timestamptz not null default now(),
  created_at timestamptz not null default now(),
  unique (user_id, module_id, section_id)
);

create table public.quiz_attempts (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references public.profiles (id) on delete cascade,
  correct_count int not null check (correct_count between 0 and 14),
  wrong_count int not null check (wrong_count between 0 and 14),
  score_percent int not null check (score_percent between 0 and 100),
  category text not null check (category in ('Baik', 'Cukup', 'Kurang')),
  answers jsonb not null,
  completed_at timestamptz not null,
  created_at timestamptz not null default now(),
  check (correct_count + wrong_count = 14)
);
```

Pembatas akses (RLS aktif di ketiga tabel):

- Fungsi `is_admin()` membaca `profiles.role` milik pengguna yang sedang masuk.
- `profiles`: pasien membaca dan mengubah baris sendiri; admin membaca semua.
  Penambahan baris hanya untuk diri sendiri saat pendaftaran. Kolom `role` tidak dapat
  ditulis dari aplikasi.
- `learning_progress`, `quiz_attempts`: pasien membaca dan menambah baris sendiri;
  admin membaca semua. Tidak ada pengubahan atau penghapusan dari aplikasi.
- Pengguna yang belum masuk (anon) tidak punya akses ke tabel data.

View untuk dashboard admin (hanya admin):

- `admin_patients`: satu baris per pasien, berisi tanggal daftar, jumlah modul
  selesai, jumlah pengerjaan kuis, skor dan kategori pengerjaan pertama, serta skor
  dan kategori pengerjaan terakhir.
- `admin_overview`: jumlah pasien, jumlah yang sudah mengerjakan kuis, jumlah yang
  mengerjakan lebih dari sekali, rata-rata skor pengerjaan pertama, dan sebaran
  kategori skor pengerjaan pertama.
- `admin_module_progress`: jumlah pasien yang menyelesaikan tiap modul, jumlah bagian
  selesai, dan total bagian per modul.

## 5. Isi aplikasi (dikunci dari dokumen revisi)

Modul materi:

1. Kenali Kanker Payudara — pengertian, mengapa penting, proses terjadinya, dampak
   terhadap kualitas hidup. Info gen BRCA1, BRCA2, TP53.
2. Kenali Kondisimu — faktor risiko, riwayat medis dan hormon, gaya hidup, tanda dan
   gejala, SADARI, kapan perlu konsultasi.
3. Perawatan dan Dukungan — jenis pengobatan, jadwal dan kontrol rutin, komunikasi
   dengan tenaga kesehatan, dukungan keluarga.
4. Gaya Hidup dan Kesejahteraan — pola makan, aktivitas fisik, mengelola stres,
   istirahat cukup.

Kuis: 14 pernyataan Benar/Salah, sama dengan kuesioner penelitian, diadaptasi dari
Sugiharto (2014). Kunci Benar (favorable): 1, 3, 4, 5, 6, 7, 8, 10, 11, 13, 14.
Kunci Salah (unfavorable): 2, 9, 12. Skor = benar / 14 x 100. Kategori: Baik 76-100,
Cukup 56-75, Kurang di bawah 56. Ambang ini mengikuti dokumen revisi dan tidak diubah.

Layar:

- Splash, Masuk, Daftar, Panduan (tata cara 4 langkah).
- Beranda: sapaan "Halo, {nama}", tombol Mulai Belajar, pilihan materi, teks Sumber &
  catatan versi revisi, logo UM PKU.
- Materi (daftar 4 modul), Detail Materi (pop-up "Materi sudah selesai dibaca").
- Persetujuan data akun Google, Kata sandi baru (dari tautan email).
- Kuis satu pernyataan per layar, Hasil Kuis (jawaban/kunci, ulangi, PDF), Riwayat
  (unduh PDF per pengerjaan).
- Progress per bagian (14 bagian + kuis) dengan waktu terakhir dibaca, Profil
  (termasuk Bagikan aplikasi), Tentang, Sumber (13 referensi + pencarian), ekspor PDF
  dua halaman per pengerjaan ke Downloads/PAKAR.
- Dashboard admin (lihat bagian 6).

Referensi halaman Sumber: 13 rujukan seperti APK lama (Futriani & Irsadi 2025;
Galesha 2022; Khaerunnisa et al. 2023; Khayati et al. 2021; MedlinePlus 2020;
Muna et al. 2025; National Cancer Institute 2024; Samad et al. 2025; Sofa et al.
2024; Sugiharto 2014; Susanti et al. 2024; Winarti et al. 2026; Xiong et al. 2025).

Ilustrasi: tetap memakai gambar yang sudah ada dari aplikasi lama (keputusan pemilik).
Keempat belas berkas tersalin ke `app/src/main/res/drawable/`: ilustrasi tiap topik,
gambar splash, ikon aplikasi, dan logo UM PKU. Gambar berukuran 1376x768 atau 1200x896
piksel dan ditampilkan utuh (ContentScale.Fit) pada bingkai dengan rasio yang sama
dengan gambar, agar tidak menempel di tepi dan tidak tampak terpotong. Palet warna
aplikasi disamakan dengan ilustrasi. Catatan: dokumen revisi menyebut ilustrasi modul
Kenali Kondisimu serta Perawatan dan Dukungan kurang sesuai; gambar itu tetap dipakai.

## 6. Sisi pemilik

- Dashboard admin ada di dalam aplikasi Android (satu APK untuk pasien dan pemilik).
  Tidak ada website atau hosting terpisah.
- Setelah masuk, aplikasi memeriksa peran akun di server: `patient` masuk ke layar
  pasien, `admin` masuk ke dashboard admin.
- Peran admin tidak dapat dibuat dari aplikasi. Pemilik mendaftar lewat aplikasi,
  lalu mengubah kolom `role` menjadi `admin` pada barisnya di tabel `profiles` di
  dashboard Supabase (sekali saja).
- Dashboard admin berisi: ringkasan (jumlah pasien, jumlah yang sudah mengerjakan
  kuis, rata-rata skor, sebaran kategori), daftar pasien, detail tiap pasien
  (progress modul dan jawaban kuis), filter, dan ekspor data ke file CSV.
- Ekspor menghasilkan CSV satu baris per pasien: nama, tanggal daftar, jumlah modul
  selesai, jumlah pengerjaan kuis, skor dan kategori pengerjaan pertama, skor dan
  kategori pengerjaan terakhir. CSV terbuka di Excel atau Google Sheets; bukan file
  Excel asli.
- Pembatasan akses diatur di server (RLS), bukan hanya di tampilan.
- Paket gratis Supabase tertidur setelah sekitar 7 hari tanpa aktivitas: selama
  penelitian jaga aktivitas berkala atau naik paket berbayar.

## 7. Keamanan dan privasi

- Data yang dikumpulkan: nama lengkap, email, persetujuan penggunaan data, waktu
  selesai tiap modul, jawaban dan skor kuis. Tidak ada data medis lain.
- Persetujuan penggunaan data penelitian ditampilkan saat pendaftaran. Kotak centang
  wajib dicentang sebelum akun dibuat, dan waktunya dicatat di `consent_given_at`.
- Teks persetujuan (usulan pengembang; cocokkan dengan formulir persetujuan di
  proposal sebelum penelitian dimulai):

  > **Persetujuan penggunaan data**
  >
  > Aplikasi PAKAR adalah media edukasi kanker payudara untuk penelitian di
  > Universitas Muhammadiyah PKU Surakarta. Sebelum mendaftar, baca penjelasan ini.
  >
  > **Data yang dikumpulkan:** nama lengkap, email, waktu kamu menyelesaikan setiap
  > modul, serta jawaban dan skor kuis.
  >
  > **Penggunaan data:** data hanya dipakai untuk keperluan penelitian dan hanya dapat
  > dilihat oleh peneliti. Hasil penelitian disajikan dalam bentuk ringkasan, tanpa
  > mencantumkan nama kamu.
  >
  > **Penyimpanan:** data disimpan di server milik proyek penelitian ini. Data tidak
  > diberikan kepada pihak lain.
  >
  > **Keluar dari akun:** keluar hanya mengakhiri sesi di HP. Data yang sudah terkirim
  > tetap tersimpan.
  >
  > **Menghentikan partisipasi:** kamu boleh berhenti menggunakan aplikasi kapan saja
  > tanpa penjelasan. Karena data penelitian tidak dapat dihapus dari aplikasi, sampaikan
  > ke peneliti bila kamu ingin data kamu dihapus.
  >
  > **Yang tidak dikumpulkan:** aplikasi tidak meminta diagnosis, riwayat penyakit,
  > usia, alamat, atau nomor telepon.
  >
  > **Kontak peneliti:** [nama peneliti, nomor yang dapat dihubungi]
  >
  > Dengan mencentang kotak ini, kamu menyetujui hal-hal di atas.
- Kotak centang: "Saya telah membaca dan menyetujui penggunaan data saya untuk
  penelitian."
- Pendaftaran tanpa mencentang kotak tidak dapat dilanjutkan; tombol Daftar tetap
  nonaktif sampai kotak dicentang.
- Nama dan kontak peneliti di dalam teks belum diisi; harus dilengkapi pemilik.
- Pasien tidak dapat menghapus akun atau data penelitian dari aplikasi. Penghapusan
  hanya dapat dilakukan pemilik di dashboard Supabase bila diminta pasien.
- Email: konfirmasi email dimatikan di Supabase agar pasien dapat masuk langsung.
  Konsekuensinya, aplikasi tidak memastikan alamat email sungguhan. Untuk penelitian
  ini dapat diterima karena pasien dihubungi langsung oleh peneliti.
- Password dipegang Supabase Auth, tidak disimpan di aplikasi. `allowBackup=false`.
- Lupa kata sandi mandiri memakai tautan email Supabase ke `pakar://auth-callback`.
  Email bawaan Supabase dibatasi 2/jam sampai SMTP kustom diisi.
- Google Sign-In: provider Google aktif di Supabase dan Android OAuth client untuk
  package `id.snr.pakar` memakai SHA-1 keystore rilis CI. Build debug butuh SHA-1
  debug terpisah bila ingin diuji di mesin pengembang.
- Akses dashboard admin hanya pemilik. Password admin jangan dibagikan.

## 8. Hak cipta

- Pemegang hak cipta: pemilik aplikasi (SNR). Pengurusannya dilakukan pihak lain;
  tugas pengembang hanya menyediakan bahan (APK release dan contoh ciptaan).
- Yang dicatatkan: build release final, package resmi, keystore sendiri.
- Contoh ciptaan satu PDF maksimum 20 MB: cover (judul, nama pencipta, logo kampus),
  potongan source code awal dan akhir, tangkapan layar tampilan (termasuk dashboard
  admin), manual penggunaan.
- Tangkapan layar diambil dari HP karena emulator tidak dapat berjalan di mesin
  pengembang.
- Pengajuan oleh pemilik di hakcipta.dgip.go.id, kategori Program Komputer. Rincian
  syarat dan biaya ada di `docs/HAK_CIPTA_RESEARCH.md`.

## 9. Pengujian

Mesin pengembang tidak dapat menjalankan emulator Android (tanpa akselerasi
hardware). Karena itu pengujian dibagi dua:

Di mesin pengembang (otomatis):

- Build APK debug dan release.
- Unit test: perhitungan skor, kategori, progress, dan riwayat kuis.
- Render tangkapan layar tiap layar dengan Roborazzi, untuk memeriksa tata letak,
  teks terpotong, dan tampilan pada beberapa ukuran layar.

Manual di HP (oleh pemilik, dengan daftar periksa):

- Daftar, masuk, keluar, pemulihan password lewat email, dan masuk dengan Google.
- Google Sign-In.
- Alur lengkap: membaca tiap bagian, kuis satu per satu, hasil (jawaban/kunci),
  riwayat, PDF, bagikan APK.
- Dashboard admin: ringkasan, daftar pasien, detail, filter, ekspor dan pembukaan CSV.
- Uji pembatas akses: akun pasien tidak dapat membaca data pasien lain.

## 10. Tahapan dan checklist

Status terbaru ada di `sofar.md`; daftar di bawah adalah rencana awal dan sebagian
sudah usang (misalnya butir "luring").
- [x] Alat build siap di mesin pengembang (Java, Android SDK, Gradle)
- [ ] Persetujuan lisensi Android SDK dari pemilik (belum diberikan; belum ada lisensi
      yang diterima di mesin pengembang)
- [ ] Struktur proyek Android `id.snr.pakar` dan build APK pertama (ditunda sampai
      pemilik meminta; gambar lama sudah tersedia di `app/src/main/res/drawable/`)
- [x] Skema Supabase diterapkan ke project dan pembatas aksesnya diuji
- [x] Pengaturan Auth Supabase (konfirmasi email dimatikan, lewat CLI pada 2026-12-11)
- [ ] Keystore release dibuat dan disimpan aman oleh pemilik

Tahap 2 — Aplikasi pasien
- [ ] Daftar (dengan persetujuan data), masuk, profil, panduan, beranda
- [ ] Materi 4 modul + ilustrasi + penanda selesai
- [ ] Kuis setelah membaca materi, hasil, riwayat
- [ ] Progress, profil, tentang, sumber, ekspor PDF
- [x] Aplikasi online (tanpa mode luring)
- [x] Google Sign-In (native, uji HP menunggu)
- [ ] Render tangkapan layar semua layar diperiksa

Tahap 3 — Sisi pemilik
- [ ] Dashboard admin: ringkasan, daftar pasien, detail, filter
- [ ] Ekspor CSV satu baris per pasien
- [ ] Uji pembatas akses dengan akun pasien contoh
- [ ] Uji end-to-end di HP: daftar, belajar, kuis, data muncul di dashboard

Tahap 4 — Finalisasi
- [ ] Build release bertanda tangan, uji di HP pasien contoh
- [ ] PDF contoh ciptaan tersusun
- [ ] Pemilik mengajukan hak cipta, surat pencatatan terbit

## 11. Keputusan rancangan

Setiap keputusan berikut dapat diubah, tetapi yang menyangkut skema database dan alur
kuis sebaiknya tidak diubah setelah pengumpulan data dimulai.

| Hal | Keputusan | Alasan |
|---|---|---|
| Alur kuis | Kuis dikerjakan setelah membaca materi, tanpa kuis sebelum dan sesudah | Mengikuti dokumen revisi, yang tidak memuat kuis sebelum dan sesudah |
| Skor untuk analisis | Hasil pengerjaan pertama | Pengerjaan pertama belum dipengaruhi mengetahui kunci jawaban dari hasil sebelumnya |
| Kuis dikunci | Tidak; kuis terbuka dengan catatan untuk dikerjakan setelah membaca | Dokumen revisi tidak memerintahkan penguncian; pasien tetap dapat mencoba kuis |
| Username | Dihapus | Sapaan memakai nama lengkap; username hanya menambah isian dan kegagalan pendaftaran |
| Materi dianggap selesai | Per bagian: menekan "Selesai" pada tiap bagian; modul selesai bila semua bagiannya selesai | Revisi pemilik 2026-12-12 agar waktu tiap bagian tercatat |
| Keluar dari aplikasi | Hanya keluar dari sesi; data penelitian tetap tersimpan | Data penelitian tidak boleh hilang karena pasien keluar |
| Ekspor admin | CSV satu baris per pasien | Bentuk ini langsung dapat dianalisis dan dibuka di Excel |
| Konfirmasi email | Dimatikan | Pasien dapat masuk langsung tanpa membuka tautan dari email |
| Ambang kategori skor | Baik 76-100, Cukup 56-75, Kurang di bawah 56 | Mengikuti dokumen revisi yang sudah divalidasi |
| Build dan tes | Di mesin pengembang | Sudah berjalan di mesin ini |
| Pengujian tampilan | Render tangkapan layar di mesin, sisanya manual di HP | Emulator tidak dapat berjalan di mesin ini |

Keputusan pemilik (2026-12-11):

- Nama package: `id.snr.pakar` (bisa diubah sampai sebelum rilis/hak cipta dicatatkan).
- Login: email/password + Google Sign-In.
- Halaman admin: dashboard admin di dalam APK, bukan website terpisah.
- Hak cipta: atas nama pemilik sendiri; pengurusan dilakukan pihak lain.
- Alur aplikasi: mengikuti dokumen revisi, tanpa kuis sebelum dan sesudah.
- Ilustrasi: tetap memakai gambar lama; palet warna UI disamakan dengan ilustrasi.

Masih terbuka (perlu jawaban pemilik atau dosen):

- Jumlah dan cara rekrut responden.
- SMTP kustom untuk email reset (opsional; email bawaan dibatasi 2/jam).
- Uji HP untuk Google, reset, PDF, dan bagikan APK.

## 12. Risiko

- Proposal meminta pengukuran lain (misalnya sebelum dan sesudah belajar) sehingga
  skema dan alur kuis perlu diubah.
- Project Supabase gratis tertidur di tengah penelitian.
- Google Sign-In build debug gagal bila SHA-1 debug belum didaftarkan (build rilis
  memakai SHA-1 yang sudah terdaftar).
- Isi materi berubah setelah validasi ahli sehingga perlu validasi ulang.
- Konfirmasi email dimatikan: satu orang dapat mendaftar beberapa akun dengan email
  berbeda-beda; kelola saat rekrutmen responden.
- Akses admin bocor: data pasien adalah data kesehatan.
- Keystore release hilang: aplikasi tidak dapat diperbarui dengan identitas yang sama.
- Pasien mengerjakan kuis sambil melihat materi atau berdiskusi dengan sesama
  responden; peneliti mendampingi saat pengisian.
