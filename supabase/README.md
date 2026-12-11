# Supabase PAKAR — panduan pemilik

Server PAKAR memakai Supabase. Aplikasi online only: sesi, progress materi,
dan kuis selalu tercatat di sini. Data yang dikumpulkan hanya nama, email,
waktu selesai modul, jawaban dan skor kuis.

## Status dan yang masih harus dilakukan pemilik

Project `pakar-muse` sudah dibuat dan migration awal sudah diterapkan serta
teruji langsung di database (lihat `docs/sofar.md`). Untuk project baru,
jalankan isi `migrations/20261212024800_init_pakar.sql` sekali di SQL Editor
(atau `supabase db push` bila memakai CLI).

Pemilik tetap harus memastikan akun dashboard atas emailnya sendiri dan
menetapkan akun aplikasinya sebagai admin. Daftar lewat aplikasi memakai
email pemilik, lalu jalankan di SQL Editor:

   ```sql
   update public.profiles set role = 'admin'
   where id = (select id from auth.users where email = 'EMAIL-PEMILIK');
   ```

Project URL dan anon/publishable key boleh ada di aplikasi karena dibatasi
RLS. **Service role key tidak pernah** masuk aplikasi, repo, atau chat.

## Melihat dan mengekspor data pasien

- Table Editor: tabel `profiles`, `learning_progress`, `quiz_attempts`.
- Rekap siap pakai untuk tabel skripsi: `queries/rekap.sql`, jalankan di
  SQL Editor. Skor analisis adalah pengerjaan kuis pertama tiap pasien
  (view `quiz_first_attempts`); pengerjaan berikutnya riwayat belajar.
- Ekspor: hasil query atau Table Editor dapat diunduh sebagai CSV.

## Keamanan yang sudah dipasang migration

- RLS aktif di semua tabel: pasien hanya membaca/menulis barisnya sendiri,
  admin membaca semua, anon tidak bisa apa-apa.
- Pasien tidak bisa menaikkan role-nya sendiri; admin hanya ditetapkan
  manual oleh pemilik project.
- Skor dan kategori kuis dihitung ulang server dari jawaban; nilai kiriman
  aplikasi diabaikan. Pengerjaan kuis tidak bisa diubah/dihapus dari aplikasi.
- `seed.sql` hanya data contoh untuk uji lokal/CI. Jangan dijalankan di
  project penelitian.

## Peringatan paket gratis

Project gratis tertidur setelah sekitar 7 hari tanpa aktivitas. Selama masa
penelitian, buka dashboard secara berkala atau naik paket, supaya aplikasi
pasien tidak gagal terhubung.
