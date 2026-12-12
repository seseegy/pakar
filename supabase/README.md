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

## Langkah pemilik, urut

1. Masuk dashboard Supabase dengan email pemilik, buka project `pakar-muse`.
2. Authentication → Users: daftar pasien yang sudah verifikasi email.
   Konfirmasi email saat ini aktif; pasien wajib membuka tautan email dulu.
   Bila dosen meminta daftar langsung masuk, matikan
   Authentication → Providers → Email → Confirm email (dicatat di
   `docs/flaky.md` butir 13).
3. Table Editor → `profiles`: nama, role, waktu persetujuan tiap pasien.
   `learning_progress`: bagian materi yang selesai beserta waktunya.
   `quiz_attempts`: seluruh pengerjaan kuis; skor analisis adalah
   pengerjaan pertama tiap pasien.
4. Tetapkan admin: daftar lewat aplikasi dengan email pemilik, verifikasi
   email, lalu jalankan query penetapan admin di atas sekali.
5. Rekap skripsi: SQL Editor → tempel satu query dari `queries/rekap.sql`
   (jalankan per nomor, bukan semuanya sekaligus) → Run → tombol unduh
   hasil sebagai CSV. Query 3 daftar pasien + skor pertama, query 4 waktu
   selesai modul, query 7 jawaban per item, query 8 ringkasan per item.
6. Selama penelitian: buka dashboard minimal seminggu sekali agar project
   gratis tidak tertidur, dan unduh CSV rekap secara berkala sebagai
   cadangan di luar Supabase.

## Memeriksa pasien contoh muncul lengkap

Daftar akun uji lewat aplikasi (email milik penguji), selesaikan satu
modul, kerjakan kuis sekali. Akun itu harus muncul di query 3 dengan
skor pertama terisi, di query 4 dengan waktu selesai modul, dan di
query 7 dengan 14 jawaban. Bila belum muncul, periksa verifikasi email
akun uji dan koneksi internet HP sebelum menyentuh database.

## Menghapus data satu pasien atas permintaannya

Jalur resmi saat ini lewat pemilik (belum ada hapus akun mandiri di
aplikasi). Di SQL Editor, ganti email lalu jalankan sekali; baris
profil, progress, dan kuis ikut terhapus berantai:

```sql
delete from auth.users where email = 'EMAIL-PASIEN';
```

Catat tanggal penghapusan di luar database untuk keperluan etik.

## Deep link email ke aplikasi (Fase A1, wajib sekali)

Aplikasi menerima tautan reset password dan verifikasi email lewat deep
link. Supabase hanya mengarahkan email ke aplikasi bila URL-nya diizinkan:

1. Dashboard → Authentication → URL Configuration → Redirect URLs.
2. Tambahkan `pakar://reset-password` dan `pakar://auth-callback`.
3. Simpan, lalu uji: Lupa password di aplikasi → buka tautan email di HP
   yang sama → aplikasi membuka layar password baru. Daftar akun uji →
   tautan verifikasi membuka aplikasi di layar masuk.

Tanpa langkah ini tautan email membuka Site URL bawaan dan alur reset
password di aplikasi tidak tercapai.

## Operasional selama penelitian (Fase A4)

Checklist pemilik, minimal seminggu sekali selama pengambilan data:

- [ ] Buka dashboard project `pakar-muse` (menjaga project gratis tidak
      tertidur setelah sekitar 7 hari tanpa aktivitas, P7). Bila pasien
      melapor aplikasi tidak bisa terhubung, periksa ini dulu.
- [ ] Unduh CSV cadangan: jalankan query 3, 4, 6, 7, 9 di
      `queries/rekap.sql`, unduh tiap hasil sebagai CSV, simpan dengan
      nama bertanggal di luar Supabase (P6). CSV adalah cadangan data
      penelitian bila project bermasalah.
- [ ] Periksa akun admin masih bisa masuk dan role-nya `admin` di
      tabel `profiles`. Jangan bagikan akun dashboard ke pasien.
- [ ] Periksa pasien baru muncul di query 3 dan tidak ada pengerjaan
      kuis ganda yang mencurigakan di query 6.

## Versi aplikasi dan versi minimum (P8)

Versi tampil di aplikasi: Profil → Tentang PAKAR, format
`Versi 1.0.0 (build 1)`. Bila APK lama harus berhenti dipakai (misalnya
perbaikan penting), naikkan versi minimum di SQL Editor:

```sql
update public.app_config
set min_version_code = 2,
    latest_version_name = '1.1.0',
    update_message = 'Minta APK PAKAR terbaru ke petugas ya.',
    updated_at = now()
where id = 1;
```

Pasien dengan build di bawah nilai itu melihat pemberitahuan perbarui
aplikasi setelah masuk. Pemberitahuan tidak mengunci aplikasi; pasien
tetap bisa belajar, jadi tetap sampaikan APK baru lewat petugas.
Migration `20261212090000_audit_a2.sql` dan
`20261212093000_audit_a4.sql` harus diterapkan live dulu (SQL Editor,
urut) agar idempoten kuis, consent_version, riwayat nama, label fase,
dan cek versi bekerja di server; aplikasi tetap jalan di skema lama
sebelumnya.
