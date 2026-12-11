# PAKAR — Platform Aplikasi Kanker

Aplikasi edukasi kanker payudara untuk penelitian skripsi, Universitas Muhammadiyah
PKU Surakarta. Dibangun ulang dari nol: Android + Supabase, isi materi mengikuti dokumen
revisi yang sudah divalidasi, pemilik dapat melihat seluruh data pasien dari server,
versi final dicatatkan hak ciptanya di DJKI oleh pemilik.

Dokumen terkait (folder analisis aplikasi lama):
`~/workspace/analysis/com.aistudio.pakar.umpkuw-1.0/` — `SUMMARY.md` (bedah APK),
`SOURCE_ANALYSIS.md` (bedah source AI Studio), `REVISI_MATERI_ANALYSIS.md`,
`HAK_CIPTA_RESEARCH.md`, `BREAKDOWN.md`.

## 1. Tujuan

1. Pasien belajar materi kanker payudara dan mengerjakan kuis pengetahuan 14 pernyataan.
2. Pemilik/peneliti melihat seluruh data pasien dari server dan mengekspornya untuk
   analisis skripsi.
3. Versi final siap dicatatkan hak ciptanya (DJKI, Program Komputer) atas nama pemilik.

Bukan alat diagnosis. Disclaimer edukasi ditampilkan di aplikasi. Isi materi, soal, dan
kunci jawaban dikunci sesuai dokumen revisi; perubahan isi setelah validasi ahli
memerlukan validasi ulang.

## 2. Stack

- Android: Kotlin, Jetpack Compose, Material 3, Navigation Compose, MVVM.
- Package: `id.ac.umpku.pakar` (menunggu konfirmasi). minSdk 24, targetSdk 36,
  compileSdk 36. Versi awal 1.0.0 (versionCode 1).
- Lokal: Room (cache + antrean sinkronisasi offline), DataStore (sesi/preferensi).
- Server: Supabase — Postgres, Auth, Row Level Security, REST. Region Singapore.
  Project dibuat atas akun pemilik. Anon key boleh ada di aplikasi (dibatasi RLS);
  service role key tidak pernah masuk aplikasi atau repo.
- Build: Gradle wrapper, GitHub Actions untuk build dan tes (sandbox tidak bisa
  Gradle). Artifact APK debug untuk uji, AAB/APK release bertanda tangan untuk final.
- Signing: keystore release milik pemilik, password dari environment/secret CI,
  file keystore tidak masuk repo.

## 3. Arsitektur

```
Aplikasi pasien (Android)
  UI Compose -> ViewModel -> Repository
                              |- Room (cache lokal, offline-first)
                              '- Supabase client (Auth + Postgres REST)
                                        |
                              Supabase Postgres + RLS
                                        |
Pemilik -> Dashboard Supabase (Table Editor, SQL, ekspor CSV)
```

- Offline-first: materi statis di aplikasi; progress dan kuis disimpan lokal dulu,
  diunggah saat koneksi tersedia, status sinkron ditandai per baris.
- Semua akun tercatat di server. Tidak ada akun lokal murni.
- Peran: `patient` dan `admin` di tabel `profiles`. Admin ditetapkan manual oleh
  pemilik project; tidak ada pendaftaran admin dari aplikasi.

## 4. Skema database

```sql
create table public.profiles (
  id uuid primary key references auth.users (id) on delete cascade,
  full_name text not null check (char_length(full_name) between 1 and 80),
  username text not null unique check (username ~ '^[a-zA-Z0-9_.]{3,30}$'),
  role text not null default 'patient' check (role in ('patient', 'admin')),
  onboarding_completed boolean not null default false,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create table public.learning_progress (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references public.profiles (id) on delete cascade,
  module_id int not null check (module_id between 1 and 4),
  option_id text not null,
  completed boolean not null default true,
  completed_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  unique (user_id, option_id)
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

RLS (aktif di ketiga tabel):

- Fungsi `is_admin()` membaca `profiles.role` milik `auth.uid()`.
- `profiles`: pasien select/update baris sendiri; admin select semua.
  Insert hanya baris sendiri saat pendaftaran; role tidak bisa diubah dari aplikasi.
- `learning_progress`, `quiz_attempts`: pasien select/insert baris sendiri;
  admin select semua. `quiz_attempts` tanpa update/delete dari aplikasi.
- Tidak ada akses anon ke tabel data.

Query rekap skripsi (view/SQL siap pakai): jumlah pasien terdaftar, distribusi kategori
skor kuis terakhir, rata-rata skor, progress per modul, ekspor CSV per tabel.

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
Kunci Salah (unfavorable): 2, 9, 12. Skor = benar/14 x 100. Kategori: Baik 76-100,
Cukup 56-75, Kurang <56.

Layar: Splash, Masuk/Daftar, Panduan (tata cara 4 langkah), Beranda (sapaan nama,
tombol Mulai Belajar, teks Sumber & catatan versi revisi, logo UM PKU), Materi,
Detail Materi (pop-up "Materi sudah selesai dibaca"), Kuis, Hasil Kuis, Progress
(dari 5 bagian: 4 materi + kuis), Riwayat, Profil, Tentang, Sumber (8 referensi),
ekspor hasil kuis ke PDF.

Referensi halaman Sumber: Khaerunnisa et al. (2023); Samad et al. (2025); Khayati
et al. (2021); Xiong et al. (2025); Sofa et al. (2024); Winarti et al. (2026);
Muna et al. (2025); Sugiharto (2014).

Ilustrasi: tiap modul punya ilustrasi yang sesuai dan tidak kepotong; verifikasi visual
di HP sebelum final.

## 6. Sisi pemilik

- Login dashboard Supabase dengan akun pemilik project.
- Melihat semua pasien, progress, hasil kuis; filter; ekspor CSV/Excel.
- Menetapkan akun admin bila diperlukan halaman admin khusus di kemudian hari.
- Paket gratis Supabase tertidur setelah sekitar 7 hari tanpa aktivitas: selama
  penelitian jaga aktivitas berkala atau naik paket berbayar.

## 7. Keamanan dan privasi

- Data seminimal mungkin: nama, username/email, progress, skor kuis. Tanpa data medis
  sensitif di luar kebutuhan penelitian.
- Persetujuan penggunaan data penelitian ditampilkan saat pendaftaran, mengikuti
  ketentuan etik/proposal.
- Password dipegang Supabase Auth, tidak disimpan di aplikasi. `allowBackup=false`.
- Akses dashboard hanya pemilik. Kebocoran akses admin adalah risiko etik dan hukum.

## 8. Hak cipta

- Yang dicatatkan: build release final, package resmi, keystore sendiri.
- Contoh ciptaan satu PDF maks 20 MB: cover (judul, nama pencipta, logo kampus),
  potongan source code awal-akhir, screenshot tampilan, manual penggunaan.
  Bahan materi/manual dari dokumen revisi.
- Pengajuan oleh pemilik di hakcipta.dgip.go.id, kategori Program Komputer:
  KTP, NPWP, surat pernyataan bermeterai Rp10.000, contoh ciptaan, bukti publikasi,
  bayar PNBP Rp200.000 (kode billing, hari yang sama), surat pencatatan terbit
  otomatis hitungan menit setelah pembayaran.
- Kepastian yang dibutuhkan dari dosen: mandiri atau lewat Sentra KI/LPPM kampus,
  pemegang hak atas nama siapa.

## 9. Tahapan dan checklist

Tahap 1 — Fondasi
- [ ] Konfirmasi package dan keputusan terbuka (bagian 10)
- [ ] Repo + struktur proyek Android + CI build hijau
- [ ] Project Supabase atas akun pemilik, skema + RLS terpasang, uji policy
- [ ] Keystore release dibuat dan disimpan aman oleh pemilik

Tahap 2 — Aplikasi pasien
- [ ] Auth email/password, profil, panduan, beranda
- [ ] Materi 4 modul + ilustrasi + pop-up selesai
- [ ] Kuis 14 pernyataan + hasil + kategori + riwayat
- [ ] Progress, profil, tentang, sumber, ekspor PDF
- [ ] Offline-first dan sinkronisasi teruji

Tahap 3 — Sisi pemilik
- [ ] Dashboard: semua data pasien terlihat, ekspor CSV jalan
- [ ] Query rekap skripsi siap dan teruji dengan data contoh
- [ ] Uji end-to-end: daftar sebagai pasien, belajar, kuis, data muncul di dashboard

Tahap 4 — Finalisasi
- [ ] Build release bertanda tangan, uji di HP pasien contoh
- [ ] PDF contoh ciptaan tersusun
- [ ] Pemilik mengajukan hak cipta, surat pencatatan terbit

## 10. Keputusan terbuka

- Nama package final (usulan `id.ac.umpku.pakar`).
- Login email/password saja, atau tambah Google Sign-In.
- Email pemilik untuk akun Supabase dan pemegang akses dashboard.
- Dashboard cukup bawaan Supabase, atau dosen meminta halaman admin tersendiri.
- Hak cipta mandiri atau lewat kampus; pemegang hak atas nama siapa.
- Ilustrasi memakai gambar yang ada atau dibuat baru.

## 11. Risiko

- Project Supabase gratis tertidur di tengah penelitian.
- Google Sign-In salah konfigurasi SHA-1 pada build release membuat login gagal.
- Isi materi berubah setelah validasi ahli sehingga perlu validasi ulang.
- Akses admin bocor: data pasien adalah data kesehatan.
- Keystore release hilang: aplikasi tidak bisa diperbarui dengan identitas yang sama.
