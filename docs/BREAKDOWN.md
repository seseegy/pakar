# Breakdown — PAKAR dari Nol (Android + Supabase)

Disusun 2026-12-12. Konteks: aplikasi edukasi kanker payudara untuk skripsi pacar Udin
(Universitas Muhammadiyah PKU Surakarta). Dosen meminta (1) server agar pemilik bisa
melihat semua data pasien, (2) pencatatan hak cipta DJKI kategori Program Komputer,
diajukan sendiri oleh pemilik. Keputusan: bangun ulang dari nol, server memakai
Supabase, isi materi memakai dokumen revisi yang sudah divalidasi.

## 1. Tujuan dan batasan

- Aplikasi pasien: edukasi kanker payudara, 4 modul materi, kuis pengetahuan 14
  pernyataan Benar/Salah, progress belajar, profil, halaman sumber.
- Pemilik (peneliti) bisa melihat seluruh data pasien: identitas dasar, progress,
  hasil kuis, dan mengekspornya untuk analisis skripsi.
- Versi final siap dicatatkan hak ciptanya di DJKI atas nama pemilik.
- Bukan alat diagnosis; disclaimer edukasi tetap ditampilkan.
- Materi dan soal tidak diubah dari dokumen revisi (sudah divalidasi ahli).

## 2. Arsitektur

- Android: Kotlin + Jetpack Compose, MVVM, Navigation Compose.
  Package usulan: `id.ac.umpku.pakar`. minSdk 24, targetSdk 36.
- Lokal: Room untuk cache materi/progress/kuis dan antrean sinkronisasi offline.
- Server: Supabase (Postgres + Auth + Row Level Security + REST/Realtime).
  Region terdekat: Singapore. Project dibuat atas akun pemilik (pacar Udin).
- Admin: dashboard Supabase (Table Editor, SQL Editor, ekspor CSV) untuk pemilik.
  Dashboard web khusus hanya bila dosen meminta tampilan admin tersendiri.
- Signing: keystore release milik pemilik, disimpan aman, tidak masuk repo.
- Build/CI: GitHub Actions (sandbox tidak bisa Gradle), artifact APK/AAB + golden test.

## 3. Skema database (Supabase/Postgres)

- `profiles`: id (uuid, FK auth.users), full_name, username unik, role
  (`patient`/`admin`), onboarding_completed, created_at, updated_at.
- `learning_progress`: id, user_id FK profiles, module_id (1-4), option_id,
  completed, completed_at, updated_at. Unik per (user_id, option_id).
- `quiz_attempts`: id, user_id FK profiles, correct_count, wrong_count (jumlah 14),
  score_percent, category (Baik/Cukup/Kurang), answers (jsonb 14 item),
  completed_at, created_at. Tidak bisa diubah setelah tersimpan.
- Materi dan soal statis di aplikasi (sesuai dokumen revisi), tidak perlu tabel konten,
  kecuali nanti ingin bisa diubah tanpa update aplikasi.
- RLS: pasien hanya bisa membaca/menulis baris miliknya; admin bisa membaca semua.
  Peran admin ditetapkan manual di tabel profiles oleh pemilik project.
- Query rekap skripsi disiapkan sebagai view/SQL: jumlah pasien, distribusi kategori
  skor, rata-rata skor, progress per modul, ekspor CSV.

## 4. Fitur aplikasi pasien

- Auth: email + password (utama), Google Sign-In (opsional tahap dua).
  Semua akun tercatat di server, tidak ada akun lokal murni.
- Guide/onboarding: tata cara penggunaan 4 langkah, logo UM PKU.
- Beranda: sapaan nama, tombol Mulai Belajar, pilihan materi, teks Sumber & catatan
  versi revisi.
- Materi: 4 modul sesuai dokumen revisi, ilustrasi yang benar dan tidak kepotong,
  pop-up "Materi sudah selesai dibaca", info gen BRCA1/BRCA2/TP53.
- Kuis: 14 pernyataan, kunci favorable 1,3,4,5,6,7,8,10,11,13,14 dan unfavorable
  2,9,12, skor persen, kategori Baik >=76, Cukup >=56, Kurang <56.
- Progress: persen keseluruhan dari 5 bagian (4 materi + kuis), per materi.
- Profil: data diri, riwayat kuis, bantuan, tentang, keluar.
- Sumber: 8 referensi sesuai dokumen revisi.
- Ekspor hasil kuis ke PDF dan bagikan.
- Offline: materi dan kuis jalan tanpa internet, data naik saat koneksi kembali.

## 5. Sisi pemilik / admin

- Akses dashboard Supabase dengan akun pemilik project.
- Lihat semua pasien, progress, dan hasil kuis; filter dan ekspor CSV/Excel.
- Query rekap siap pakai untuk tabel hasil penelitian.
- Catatan paket gratis: project tidur setelah sekitar 7 hari tanpa aktivitas.
  Mitigasi: aktivitas berkala selama penelitian atau naik paket berbayar.

## 6. Keamanan dan privasi

- RLS aktif di semua tabel; anon key di aplikasi aman karena dibatasi RLS,
  service role key tidak pernah masuk aplikasi.
- Data yang dikumpulkan seminimal mungkin: nama, username/email, progress, skor.
  Tidak mengumpulkan data medis sensitif di luar kebutuhan penelitian.
- Persetujuan penggunaan data penelitian ditampilkan saat pendaftaran, mengikuti
  ketentuan etik/proposal.
- allowBackup dimatikan; password tidak pernah disimpan di aplikasi (dipegang
  Supabase Auth).

## 7. Hak cipta

- Versi yang dicatatkan adalah build release final (package resmi, keystore sendiri).
- Contoh ciptaan PDF (maks 20 MB): cover judul + nama pencipta + logo kampus,
  potongan source code awal-akhir, screenshot tampilan, manual penggunaan.
  Bahan materi/manual diambil dari dokumen revisi.
- Pengajuan online di hakcipta.dgip.go.id oleh pemilik sendiri: KTP, NPWP, surat
  pernyataan bermeterai, contoh ciptaan, bukti publikasi, bayar PNBP Rp200.000,
  surat pencatatan terbit otomatis hitungan menit setelah pembayaran.
- Perlu kepastian dosen: mandiri atau lewat Sentra KI/LPPM kampus, pemegang hak
  atas nama siapa.

## 8. Tahapan kerja

1. Fondasi: package, repo, project Supabase milik pemilik, skema + RLS, CI build.
2. Aplikasi pasien: auth, guide, beranda, materi, kuis, progress, profil, sumber,
   ekspor PDF, sinkronisasi offline.
3. Sisi pemilik: verifikasi dashboard, query rekap, ekspor data, uji end-to-end
   dengan akun pasien contoh.
4. Finalisasi: build release bertanda tangan, uji di HP, susun PDF contoh ciptaan,
   pemilik mengajukan hak cipta.

## 9. Keputusan yang masih terbuka

- Nama package final (usulan `id.ac.umpku.pakar`).
- Login: email/password saja, atau tambah Google.
- Akun Supabase dibuat atas email pemilik; siapa yang memegang akses dashboard.
- Dashboard cukup bawaan Supabase, atau dosen meminta halaman admin tersendiri.
- Hak cipta mandiri atau lewat kampus; pemegang hak atas nama siapa.
- Ilustrasi materi: pakai gambar yang ada, atau buat baru yang sesuai tiap modul.

## 10. Risiko

- Project Supabase gratis tertidur di tengah penelitian bila tidak ada aktivitas.
- Google Sign-In butuh konfigurasi SHA-1 keystore release; salah konfigurasi membuat
  login gagal di build final.
- Perubahan materi setelah validasi ahli memaksa validasi ulang; kunci isi materi
  sebelum pembangunan dimulai.
- Data pasien adalah data kesehatan; kebocoran akses admin berdampak etik dan hukum,
  akses dashboard dibatasi hanya pemilik.
