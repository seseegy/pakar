# Manual Penggunaan PAKAR

PAKAR (Platform Aplikasi Kanker) versi 1.0.0 adalah aplikasi Android untuk edukasi kanker
payudara dalam penelitian di Universitas Muhammadiyah PKU Surakarta. Aplikasi memerlukan
koneksi internet. PAKAR adalah media edukasi, bukan alat diagnosis.

## 1. Memasang dan membuka aplikasi

1. Pasang berkas APK PAKAR di HP Android (versi 7.0 atau lebih baru).
2. Ketuk ikon PAKAR. Layar pembuka menampilkan logo Universitas Muhammadiyah PKU
   Surakarta, ilustrasi, dan nama aplikasi, lalu berpindah otomatis.
3. Bila tidak ada internet, layar pembuka menampilkan pesan dan tombol Coba lagi.

## 2. Mendaftar

1. Di layar Masuk, ketuk Daftar.
2. Isi nama lengkap, email, dan kata sandi (minimal 6 karakter).
3. Baca teks Persetujuan penggunaan data, lalu centang kotak "Saya telah membaca dan
   menyetujui penggunaan data saya untuk penelitian." Tombol Daftar aktif setelah kotak
   dicentang.
4. Ketuk Daftar. Akun dibuat dan aplikasi menampilkan Tata Cara Penggunaan.

## 3. Masuk dan keluar

1. Di layar Masuk, isi email dan kata sandi, lalu ketuk Masuk.
2. Untuk keluar, buka tab Profil, ketuk Keluar, lalu konfirmasi. Keluar hanya mengakhiri
   sesi di HP; data yang sudah terkirim tetap tersimpan.
3. Bila lupa kata sandi, hubungi peneliti untuk mengatur ulang.

## 4. Tata Cara Penggunaan

Ditampilkan sekali setelah mendaftar, dan dapat dibuka lagi dari Profil → Bantuan:

1. Mulai dari Beranda — ketuk "Mulai Belajar" atau pilih materi yang kamu butuhkan.
2. Baca materi — baca tiap materi sampai selesai. Kamu boleh membacanya berulang kali.
3. Kerjakan kuis — setelah membaca, kerjakan kuis 14 pernyataan Benar/Salah untuk menguji
   pemahamanmu.
4. Pantau progress — lihat materi dan kuis yang sudah kamu selesaikan di menu Profil.

## 5. Beranda

Beranda menampilkan sapaan "Halo, {nama}", kartu progres materi, tata cara penggunaan,
tombol Mulai Belajar, pilihan materi, teks Sumber & catatan, dan logo universitas.
Navigasi bawah berisi Beranda, Materi, Kuis, dan Profil.

## 6. Materi

1. Tab Materi menampilkan empat modul: Kenali Kanker Payudara, Kenali Kondisimu,
   Perawatan dan Dukungan, serta Gaya Hidup dan Kesejahteraan, beserta tanda
   "Selesai dibaca" atau "Belum dibaca".
2. Ketuk modul untuk membacanya. Gulir sampai akhir; pop-up "Materi sudah selesai dibaca"
   muncul.
3. Ketuk Tandai selesai agar modul tercatat selesai. Setelah itu dapat lanjut ke materi
   berikutnya, atau ke kuis setelah modul keempat.

## 7. Kuis

1. Tab Kuis berisi 14 pernyataan. Pilih Benar atau Salah untuk setiap pernyataan.
2. Tombol Selesai aktif setelah semua pernyataan dijawab.
3. Layar Hasil menampilkan jumlah jawaban benar, rumus
   Skor = (jumlah jawaban benar ÷ 14) × 100, skor, dan kategori:
   Baik (76–100%), Cukup (56–75%), Kurang (<56%).
4. Kuis dapat dikerjakan berulang kali. Riwayat kuis dapat dilihat dari tombol Riwayat di
   layar Kuis atau dari Profil.

## 8. Profil

- Data diri: nama, email, peran.
- Riwayat pembelajaran: Progress belajar (persentase dari 5 bagian: 4 materi dan kuis),
  Riwayat kuis, dan Ekspor hasil kuis (PDF) yang dapat disimpan atau dibagikan.
- Bantuan: tata cara penggunaan dan kontak peneliti.
- Tentang: Tentang aplikasi dan Sumber (8 rujukan).

## 9. Dashboard admin (khusus peneliti)

1. Akun peneliti dibuat dengan mendaftar seperti biasa, lalu pemilik project mengubah
   kolom `role` menjadi `admin` di dashboard Supabase. Setelah masuk, akun admin langsung
   membuka Dashboard admin.
2. Dashboard menampilkan jumlah pasien, jumlah yang sudah mengerjakan kuis, yang
   mengulang, rata-rata skor pengerjaan pertama, sebaran kategori pengerjaan pertama,
   dan jumlah pasien yang menyelesaikan tiap modul.
3. Daftar pasien dapat dicari menurut nama dan disaring (Belum kuis, Baik, Cukup, Kurang,
   Mengulang). Tarik layar ke bawah untuk memuat ulang.
4. Ketuk pasien untuk melihat data, waktu persetujuan, progres modul, dan setiap
   pengerjaan kuis beserta 14 jawabannya.
5. Ekspor CSV menghasilkan berkas satu baris per pasien untuk dibuka di Excel atau
   Google Sheets. Analisis penelitian memakai kolom pengerjaan pertama.

## 10. Data dan privasi

Data yang dikumpulkan: nama lengkap, email, waktu persetujuan, waktu menyelesaikan setiap
modul, serta jawaban dan skor kuis. Data disimpan di server proyek penelitian (Supabase)
dengan pembatas akses: pasien hanya dapat melihat datanya sendiri, dan hanya akun admin
yang dapat melihat data seluruh pasien.
