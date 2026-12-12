# Daftar periksa uji manual PAKAR (di HP)

Untuk pemilik (plan.md langkah 8.3). Centang `[x]` setiap butir yang sesuai harapan.
Bila tidak sesuai, catat nomor butir, merek/tipe HP, versi Android, dan tangkapan layar.

Siapkan: APK rilis (`docs/RILIS.md`), dua email untuk dua akun pasien, satu akun
peneliti/admin, akses dashboard Supabase.

## A. Pemasangan dan pembukaan

- [ ] A1. APK terpasang tanpa peringatan tanda tangan; ikon PAKAR (pita merah muda di
      latar anggur) tampil rapi di peluncur, termasuk bentuk bulat/kotak peluncur HP.
- [ ] A2. Splash: logo UMPKU di atas, ilustrasi, tulisan PAKAR, titik memuat; lalu pindah
      ke Masuk.
- [ ] A3. Matikan internet, buka ulang aplikasi setelah pernah masuk: Splash menampilkan
      "Tidak ada koneksi internet…" dan tombol Coba lagi; nyalakan internet → Coba lagi
      berhasil.
- [ ] A4. Ikon jam/baterai di status bar terlihat jelas (gelap), juga bila HP memakai mode
      gelap.

## B. Akun (langkah 2.5)

- [ ] B1. Daftar: tombol Daftar abu-abu sampai kotak persetujuan dicentang.
- [ ] B2. Daftar dengan email salah format / kata sandi < 6: pesan galat di bawah kolom.
- [ ] B3. Daftar berhasil → layar "Tata Cara Penggunaan" (4 langkah) → Lanjut ke Beranda.
- [ ] B4. Di dashboard Supabase, tabel `profiles` punya baris baru: `full_name` benar,
      `role = patient`, `consent_given_at` terisi, `onboarding_completed = true` setelah B3.
- [ ] B5. Keluar (Profil → Keluar → lembar konfirmasi) → kembali ke Masuk; tombol kembali
      HP tidak membuka layar pasien lagi.
- [ ] B6. Masuk dengan kata sandi salah → "Email atau kata sandi salah."
- [ ] B7. Masuk lagi → langsung ke Beranda (panduan tidak muncul lagi).
- [ ] B8. Daftar dengan email yang sama dua kali → "Email ini sudah terdaftar. Silakan masuk."
- [ ] B9. Tutup aplikasi lalu buka lagi keesokan harinya: tetap masuk (sesi tersimpan).
- [ ] B10. Layar Masuk menulis "Lupa kata sandi? Hubungi peneliti…" (tidak ada tautan).

## C. Beranda dan Materi (langkah 3.5)

- [ ] C1. Beranda: logo UMPKU, "Halo, {nama lengkap}", kartu progres, tata cara 4 langkah,
      tombol Mulai Belajar, pilihan materi, Sumber & catatan.
- [ ] C2. Mulai Belajar membuka materi pertama yang belum selesai.
- [ ] C3. Buka Materi 1, gulir sampai akhir → pop-up "Materi sudah selesai dibaca" muncul
      sekali → Tandai selesai → "Tersimpan di progres belajarmu".
- [ ] C4. Tabel `learning_progress` punya baris `module_id = 1` untuk akun itu.
- [ ] C5. Chip "Selesai dibaca" tampil di Beranda dan daftar Materi.
- [ ] C6. Pop-up → "Baca lagi": pop-up tertutup, materi belum tercatat; tombol "Tandai
      materi selesai" di akhir materi membuka pop-up lagi.
- [ ] C7. Isi keempat modul sama dengan `docs/revisi_materi.txt`; ilustrasi tampil utuh
      (tidak terpotong).
- [ ] C8. Matikan internet → Tandai selesai → pesan tanpa koneksi + Coba lagi.

## D. Kuis (langkah 4.4)

- [ ] D1. Tab Kuis: catatan "Kerjakan setelah membaca keempat modul", pita "x/14 terjawab".
- [ ] D2. Tombol Selesai baru aktif setelah 14 pernyataan dijawab.
- [ ] D3. Kirim → Hasil: jumlah benar, rumus terisi, skor, kategori sesuai ambang
      (Baik 76–100, Cukup 56–75, Kurang < 56).
- [ ] D4. Riwayat kuis menampilkan pengerjaan dengan tanggal yang benar (zona waktu HP).
- [ ] D5. Tabel `quiz_attempts`: satu baris baru, `answers` berisi 14 item.
- [ ] D6. Matikan internet sebelum Selesai → pesan galat; nyalakan → Selesai lagi →
      hanya **satu** baris tercatat di `quiz_attempts`.
- [ ] D7. Kerjakan kuis kedua kali: riwayat menandai pengerjaan pertama.

## E. Profil (langkah 5.x)

- [ ] E1. Progress belajar: persentase dan "x dari 5" sesuai materi + kuis yang sudah dikerjakan.
- [ ] E2. Ekspor hasil kuis (PDF) → share sheet terbuka → simpan → PDF terbuka; isinya
      (nama, pengerjaan pertama, tabel) sesuai riwayat (langkah 5.3).
- [ ] E3. Bantuan → Tata cara bisa dibuka-tutup; kontak peneliti tampil.
- [ ] E4. Tentang aplikasi dan Sumber (13 rujukan) tampil lengkap.

## F. Dashboard admin dan pembatas akses (langkah 6.4)

- [ ] F1. Di Supabase, ubah `role` akun peneliti menjadi `admin`; masuk → langsung
      Dashboard admin (tidak ada menu bawah pasien).
- [ ] F2. Angka ringkasan sama dengan isi tabel (jumlah pasien, sudah kuis, rata-rata skor
      pertama, sebaran kategori, modul selesai).
- [ ] F3. Cari nama dan filter (Belum kuis, Baik, Cukup, Kurang, Mengulang) bekerja.
- [ ] F4. Buka satu pasien: progres modul dan 14 jawaban pengerjaan pertama sesuai.
- [ ] F5. Ekspor CSV → buka di Google Sheets/Excel: satu baris per pasien, kolom benar
      (lihat flaky.md butir 40 untuk Excel berbahasa Indonesia).
- [ ] F6. Tarik layar ke bawah memuat ulang data.
- [ ] F7. Masuk sebagai pasien biasa: yang tampil Beranda pasien, bukan dashboard; pasien
      tidak dapat melihat data pasien lain.

## G. Tampilan, gerak, aksesibilitas (langkah 7.5)

- [ ] G1. Perpindahan layar bergeser penuh tanpa kedip (maju dari kanan, kembali ke
      kanan); pindah tab bawah bergeser ke kiri/kanan seperti membalik halaman; isi muncul berurutan; tombol mengecil
      berpegas saat ditekan; getar halus saat Masuk/Daftar/pilih jawaban/Tandai selesai.
- [ ] G2. Pengaturan → Aksesibilitas → "Hapus animasi" aktif: aplikasi tampil tanpa
      animasi masuk.
- [ ] G3. Ukuran font HP diperbesar: tidak ada teks terpotong atau bertumpuk.
- [ ] G4. Tidak ada layar yang terasa patah-patah saat digulir (Materi 2, Kuis, Dashboard).

## I. Fitur akun dan tombol kembali (Tahap 9)

- [ ] I1. Profil → Ubah nama → ganti nama → Simpan → "Nama tersimpan". Beranda menyapa
      dengan nama baru; di Supabase `profiles.full_name` ikut berubah; dashboard admin dan
      CSV memakai nama baru.
- [ ] I2. Ubah nama: tombol Simpan abu-abu selama nama belum diubah; nama kosong → pesan
      "Nama lengkap wajib diisi."
- [ ] I3. Profil → Ganti kata sandi dengan kata sandi saat ini salah → "Kata sandi saat
      ini salah." di bawah kolom pertama; kata sandi tidak berubah.
- [ ] I4. Ganti kata sandi dengan benar → "Kata sandi diganti" → Keluar → masuk dengan
      kata sandi **lama** ditolak, dengan kata sandi **baru** berhasil.
- [ ] I5. Masuk sebagai admin → tombol kunci di kanan atas dashboard → ganti kata sandi
      admin (disarankan, karena kata sandi admin pernah ditulis di chat).
- [ ] I6. Kuis: jawab beberapa pernyataan → tombol kembali HP → lembar "Tinggalkan kuis?"
      → "Lanjutkan mengerjakan" menutup lembar dan jawaban tetap; "Tinggalkan kuis" kembali
      ke Beranda dan jawaban hilang.
- [ ] I7. Kuis tanpa jawaban → tombol kembali langsung ke Beranda tanpa pertanyaan.
- [ ] I8. Kuis setengah terisi → pindah tab Materi lalu kembali ke tab Kuis: jawaban masih ada.
- [ ] I9. (Opsional) Opsi pengembang → "Jangan simpan aktivitas" aktif → isi kuis
      setengah → tombol Home → buka lagi PAKAR: jawaban masih ada.
- [ ] I10. Beranda → tombol kembali → pil "Tekan sekali lagi untuk keluar" → tekan lagi
      dalam 2 detik → aplikasi tertutup. Tunggu lebih dari 2 detik → pil hilang dan tekan
      berikutnya memunculkan pil lagi. Sama di Dashboard admin.

## J. Revisi 2026-12-12 (materi per bagian, kuis per layar, Google, PDF, APK)

- [ ] J1. Materi: buka salah satu modul → layar gambaran modul dengan "x dari y bagian
      selesai" → Mulai/Lanjut Membaca membuka satu bagian. Judul atas "Bagian x dari y".
- [ ] J2. Di bagian non-terakhir: "Selesai & Lanjut" menandai bagian selesai dan pindah ke
      bagian berikutnya. Di bagian terakhir: "Selesai" memunculkan pop-up "Materi sudah
      selesai dibaca"; "Kerjakan kuis" membuka tab Kuis.
- [ ] J3. Kembali dari satu bagian ke gambaran modul; waktu "Terakhir dibaca" muncul dan
      tersimpan setelah aplikasi dibuka ulang. Di Supabase, `learning_progress` punya baris
      per `section_id` dan `completed_at` hanya terisi sekali.
- [ ] J4. Kuis: satu pernyataan per layar; strip nomor 1–14 bisa diketuk; Sebelumnya/
      Selanjutnya bekerja; jawaban bertahan saat pindah tab.
- [ ] J5. Tekan Selesai saat masih ada yang belum dijawab → peringatan dan lompat ke soal
      pertama yang kosong. Saat semua terjawab → lembar "Selesaikan kuis?" → kirim.
- [ ] J6. Hasil: "Lihat Jawaban Saya" menampilkan 14 pernyataan, jawaban, kunci, dan
      benar/salah. "Ulangi Kuis" membuka kuis kosong. "Unduh PDF" menyimpan PDF dua halaman
      di Downloads/PAKAR (Android 10+) atau membuka share sheet.
- [ ] J7. Riwayat kuis: setiap pengerjaan punya tombol "Unduh PDF"; isinya sesuai pengerjaan
      itu (bukan selalu yang pertama).
- [ ] J8. Login Google di APK rilis: pilih akun Google → jika akun baru, layar persetujuan
      data muncul (nama terisi) → centang setuju → panduan → Beranda. Jika akun sudah punya
      profil, langsung ke Beranda/Dashboard.
- [ ] J9. Akun Google dengan email yang sama dengan akun email/password tidak menjadi dua
      baris pasien di dashboard (lihat flaky butir 56).
- [ ] J10. Lupa kata sandi: Masuk → "Lupa kata sandi?" → isi email → cek email → tautan
      membuka aplikasi ke layar "Kata sandi baru" → simpan → masuk dengan sandi baru.
- [ ] J11. Profil → Bagikan aplikasi: bagikan APK, simpan ke Drive/folder, simpan ke
      Unduhan (Android 10+), dan bagikan pesan teks.
- [ ] J12. Sumber: 13 rujukan; cari "2025" menampilkan 4 hasil; cari nama penulis bekerja.
- [ ] J13. Materi 1: tombol info gen membuka lembar BRCA1/BRCA2/TP53. Materi 2: akordeon
      7 tanda/gejala bisa dibuka-tutup.
- [ ] J14. Tidak ada lagi teks "Hubungi peneliti" di Masuk, Profil, atau Ganti kata sandi.

## H. Setelah uji

- [ ] H1. Hapus akun-akun uji dari Supabase (Authentication → Users) sebelum responden
      sungguhan mulai, agar data penelitian bersih.
