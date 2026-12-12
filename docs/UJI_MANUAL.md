# Daftar periksa uji manual PAKAR (di HP)

Untuk pemilik (revisi R7). Centang `[x]` setiap butir yang sesuai harapan.
Bila tidak sesuai, catat nomor butir, merek/tipe HP, versi Android, dan tangkapan layar.

Siapkan: APK rilis dari branch `muse` (`docs/RILIS.md`), dua email untuk dua akun
pasien, satu akun Google, satu akun peneliti/admin, akses dashboard Supabase.
Catatan: migration modul 1 empat bagian
(`supabase/migrations/20261212163000_modul1_empat_bagian.sql`) harus sudah diterapkan
di proyek pakar-muse sebelum uji materi, kalau tidak penandaan bagian modul 1 ditolak
server.

## A. Pemasangan dan pembukaan

- [ ] A1. APK terpasang tanpa peringatan tanda tangan; ikon PAKAR tampil rapi di
      peluncur, termasuk bentuk bulat/kotak peluncur HP. Versi di Tentang sesuai
      versi rilis.
- [ ] A2. Splash: logo UMPKU di atas, ilustrasi, tulisan PAKAR, titik memuat; lalu
      pindah ke Masuk.
- [ ] A3. Matikan internet, buka ulang aplikasi setelah pernah masuk: Splash
      menampilkan pesan tanpa koneksi dan tombol Coba lagi; nyalakan internet →
      Coba lagi berhasil.
- [ ] A4. Ikon jam/baterai di status bar terlihat jelas (gelap), juga bila HP memakai
      mode gelap.

## B. Akun email, Google, dan reset kata sandi (R4)

- [ ] B1. Daftar: tombol Daftar dan Daftar dengan Google nonaktif sampai kotak
      persetujuan dicentang.
- [ ] B2. Daftar dengan email salah format / kata sandi < 6: pesan galat di bawah kolom.
- [ ] B3. Daftar berhasil → layar "Tata Cara Penggunaan" (4 langkah) → Lanjut ke Beranda.
- [ ] B4. Di dashboard Supabase, tabel `profiles` punya baris baru: `full_name` benar,
      `role = patient`, `consent_given_at` terisi, `consent_version = 1`,
      `auth_provider = email`, `onboarding_completed = true` setelah B3.
- [ ] B5. Keluar (Profil → Keluar → lembar konfirmasi) → kembali ke Masuk; tombol
      kembali HP tidak membuka layar pasien lagi.
- [ ] B6. Masuk dengan kata sandi salah → "Email atau kata sandi salah."
- [ ] B7. Masuk lagi → langsung ke Beranda (panduan tidak muncul lagi).
- [ ] B8. Daftar dengan email yang sama dua kali → pesan email sudah terdaftar.
- [ ] B9. Tutup aplikasi lalu buka lagi keesokan harinya: tetap masuk (sesi tersimpan).
- [ ] B10. Masuk dengan Google (akun baru): pilih akun → layar Persetujuan data dengan
      nama dari Google (bisa diubah) → centang → Setuju dan Lanjut → panduan → Beranda.
      Di `profiles`: `auth_provider = google`, satu baris saja.
- [ ] B11. Keluar, lalu Masuk dengan Google lagi: langsung Beranda, tidak ada profil
      kedua. Profil pasien Google **tidak** menampilkan menu Ganti kata sandi.
- [ ] B12. Email sama: daftar email+kata sandi, keluar, lalu Masuk dengan Google memakai
      email yang sama → tetap satu pasien di dashboard admin (tidak jadi dua baris).
- [ ] B13. Akun admin tidak bisa masuk lewat Google; admin tetap email + kata sandi.
- [ ] B14. Lupa kata sandi: Masuk → "Lupa kata sandi?" → kirim email → buka tautan di
      email HP → aplikasi terbuka ke layar kata sandi baru → simpan → masuk dengan
      kata sandi baru berhasil, kata sandi lama ditolak.
- [ ] B15. Tidak ada teks "Hubungi peneliti" di seluruh aplikasi (Masuk, Profil →
      Bantuan, Ganti kata sandi).

## C. Beranda dan Materi next-next (R2, modul 1 empat bagian)

- [ ] C1. Beranda: logo UMPKU, sapaan nama, kartu progres, tata cara 4 langkah,
      tombol Mulai Belajar, pilihan materi, Sumber & catatan.
- [ ] C2. Mulai Belajar / Lanjut Membaca membuka bagian pertama yang belum selesai.
- [ ] C3. Modul 1 punya 4 bagian: Apa itu kanker payudara, Mengapa penting, Proses
      terjadinya, Dampak kualitas hidup. Kepala layar: "Bagian x dari 4", judul modul,
      bilah progres; kartu ilustrasi berchip "Ilustrasi Medis 3D" (bagian 1 dan 3);
      isi kartu butir-butir; baris Sitasi sebagai pil di dalam kartu isi; Pilihan Lain
      dalam Materi Ini; tombol Kembali dan Selesai & Lanjut.
- [ ] C4. Tombol info gen di bagian 1 membuka lembar "Mengenal Gen BRCA1, BRCA2, dan
      TP53": butir bersitasi, kotak Catatan, baris Sitasi, tombol Tutup penuh.
- [ ] C5. Selesai & Lanjut mencatat bagian lalu maju ke bagian berikutnya yang belum
      selesai. Pilihan Lain dan Kembali **tidak** menandai bagian selesai.
- [ ] C6. Bagian terakhir modul: tombol Selesai, lalu pop-up "Materi sudah selesai
      dibaca" hanya setelah modul tuntas.
- [ ] C7. Di Supabase, `learning_progress` berisi satu baris per bagian selesai
      (`section_id` misalnya `m1-apa-itu`); total 18 bagian (4/5/5/4). Keluar-masuk:
      status bagian tetap terbaca.
- [ ] C8. Modul 2: akordeon 7 tanda gejala bisa dibuka-tutup; langkah SADARI tampil
      berurutan. Ilustrasi semua modul tampil utuh, tidak terpotong.
- [ ] C9. Matikan internet → Selesai & Lanjut → pesan tanpa koneksi, bagian tidak
      tercatat palsu; nyalakan internet → berhasil.

## D. Kuis satu per layar (R3)

- [ ] D1. Tab Kuis: satu pernyataan per layar, strip nomor 1–14 bisa digeser dan
      diketuk, penanda terjawab, "Soal x dari 14", bilah progres.
- [ ] D2. Sebelumnya/Selanjutnya berpindah soal; jawaban bertahan saat rotasi, pindah
      tab, dan aplikasi ditutup Android di latar belakang.
- [ ] D3. Soal terakhir: tombol Selesai Kuis. Bila ada soal kosong: peringatan menyebut
      soal kosong pertama dan tombolnya melompat ke soal itu. Bila lengkap: dialog
      konfirmasi kirim.
- [ ] D4. Hasil: skor, kategori (Baik ≥ 76, Cukup 56–75, Kurang < 56), jumlah
      benar/salah, rumus. Lihat Jawaban Saya menampilkan 14 soal, jawaban, dan kunci.
- [ ] D5. Di Supabase, `quiz_attempts` satu baris baru; skor dihitung server. Kerjakan
      lagi: pengerjaan pertama tetap ditandai "untuk analisis" di riwayat dan admin.
- [ ] D6. Matikan internet sebelum kirim → pesan galat; nyalakan → kirim lagi → hanya
      **satu** baris tercatat.
- [ ] D7. Jawab beberapa soal → tombol kembali HP → lembar "Tinggalkan kuis?".

## E. Profil, PDF, bagikan, sumber (R5)

- [ ] E1. Progress belajar: status per modul (Selesai/Sedang dibaca/Belum), jumlah
      bagian selesai, tanggal terakhir dibaca, baris Kuis dengan tanggal terakhir.
- [ ] E2. Riwayat kuis: tiap pengerjaan ada tombol Unduh PDF pengerjaan ini. PDF
      tersimpan di Unduhan/PAKAR (Android 10+), bisa dibuka dan dibagikan; isinya
      A4 dua halaman: data diri, ringkasan, tabel pernyataan/jawaban/kunci/nilai.
      Unduh PDF dari layar hasil juga bekerja.
- [ ] E3. Ekspor hasil kuis (PDF) ringkasan di Profil tetap bekerja lewat share sheet.
- [ ] E4. Bagikan Aplikasi: empat jalan (bagikan berkas APK, simpan ke folder/Drive,
      simpan ke Unduhan, bagikan pesan teks) dan catatan izin sumber tidak dikenal.
      APK yang dibagikan bisa dipasang di HP lain.
- [ ] E5. Sumber: 13 rujukan; pencarian penulis/tahun menyaring daftar; pencarian
      tanpa hasil menampilkan keadaan tidak ditemukan.
- [ ] E6. Bantuan → Tata cara bisa dibuka-tutup. Tentang aplikasi tampil lengkap.

## F. Dashboard admin dan pembatas akses (R6)

- [ ] F1. Masuk sebagai admin → langsung Dashboard admin (tidak ada menu bawah pasien).
- [ ] F2. Angka ringkasan cocok dengan 10 pasien contoh: total pasien, sudah kuis,
      mengulang, rata-rata skor pertama, sebaran Baik/Cukup/Kurang, modul dan bagian
      selesai. Kartu pasien menampilkan Bagian x/18 dan cara masuk (Email/Google).
- [ ] F3. Cari nama dan filter (Belum kuis, Baik, Cukup, Kurang, Mengulang) bekerja.
- [ ] F4. Detail pasien: versi persetujuan, cara masuk, bagian selesai x dari 18,
      progres per bagian dengan waktu, semua pengerjaan kuis (pertama untuk analisis),
      14 jawaban per pengerjaan.
- [ ] F5. Ekspor CSV → buka di Google Sheets/Excel: satu baris per pasien, termasuk
      kolom `versi_persetujuan`, `cara_masuk`, `bagian_selesai` (lihat flaky.md
      butir 40 untuk Excel berbahasa Indonesia).
- [ ] F6. Tarik layar ke bawah memuat ulang data.
- [ ] F7. Masuk sebagai pasien biasa: yang tampil Beranda pasien, bukan dashboard;
      pasien tidak dapat melihat data pasien lain.

## G. Tampilan, gerak, aksesibilitas

- [ ] G1. Perpindahan layar dan tab halus; isi muncul berurutan; tombol mengecil
      berpegas; getar halus saat Masuk/Daftar/pilih jawaban/Selesai & Lanjut.
- [ ] G2. Pengaturan → Aksesibilitas → "Hapus animasi" aktif: aplikasi tampil tanpa
      animasi masuk.
- [ ] G3. Ukuran font HP diperbesar (termasuk paling besar): tidak ada teks terpotong
      atau bertumpuk, tombol bawah tetap bisa ditekan.
- [ ] G4. Tidak ada layar yang patah-patah saat digulir (Materi 2, Kuis, Dashboard).
- [ ] G5. Sinyal lemah: layar memuat menampilkan kilau, gagal menampilkan pesan dan
      Coba lagi, tidak macet.

## I. Fitur akun dan tombol kembali

- [ ] I1. Profil → Ubah nama → ganti nama → Simpan; Beranda, admin, dan CSV memakai
      nama baru.
- [ ] I2. Ganti kata sandi (pasien email): kata sandi saat ini salah → pesan di bawah
      kolom pertama; benar → keluar → kata sandi lama ditolak, baru berhasil.
- [ ] I3. Admin: tombol kunci di dashboard → ganti kata sandi admin (wajib setelah
      masuk pertama, karena kata sandi awal pernah ditulis di chat).
- [ ] I4. Beranda/Dashboard admin → tombol kembali → pil "Tekan sekali lagi untuk
      keluar" → tekan lagi dalam 2 detik → aplikasi tertutup.

## H. Setelah uji

- [ ] H1. Hapus 10 akun pasien contoh dan akun uji lain sebelum responden sungguhan
      mulai (`docs/CLEANUP_DATA_CONTOH.md`), agar data penelitian bersih.
- [ ] H2. Cabut token Supabase lama yang pernah terkirim di chat; rotasi Web Client
      Secret Google yang pernah terkirim di chat.
- [ ] H3. Ambil tangkapan layar HP untuk contoh ciptaan DJKI dari APK rilis final
      (hindari data pasien sungguhan), ganti `docs/hak-cipta/tangkapan-layar/`, lalu
      buat ulang PDF contoh ciptaan.
