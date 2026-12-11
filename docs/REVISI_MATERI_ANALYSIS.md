# Bedah Dokumen Revisi Materi PAKAR

Dokumen: `~/workspace/user/files/revisi_materi_pakar_1_j2pz.docx` (1.411.312 byte,
SHA-256 `b54a80ae09358e87a02e2991a54e15700772f7aa64de0dc80667f239a555c79a`).
Metadata penulis: syahla nabila, dibuat 2026-11-24. 15 halaman, 1.456 kata, 13 gambar,
7 tabel. Teks hasil ekstraksi: `revisi-materi/revisi_materi.txt`. Dibaca 2026-12-12.

## Isi dokumen

Judul "Isi Aplikasi PAKAR" — dokumen spesifikasi isi + catatan revisi, bukan naskah materi
lepas. Isinya:

- 0. Layar awal: Masuk dan mulai, Beranda, Tata cara penggunaan, dengan catatan revisi:
  gambar ilustrasi kepotong dan ada yang belum sesuai (Perawatan dan Dukungan, Kenali
  Kondisimu); tata cara penggunaan di beranda dengan tombol mulai belajar di bawahnya;
  tambah logo UM PKU; ganti teks "Sumber & catatan" (teks lama menyebut "dokumen materi
  pakar final (1).docx" dan tanda [cek]) dengan teks baru yang bersih.
- Tabel materi 4 modul: Kenali Kanker Payudara (pengertian, dampak ke kualitas hidup),
  Kenali Kondisimu (faktor risiko dengan kelipatan risiko, tanda dan gejala, langkah
  SADARI, kapan konsultasi, pop-up "Materi sudah selesai dibaca"), Perawatan dan
  Dukungan (jenis pengobatan, jadwal/kontrol, komunikasi, dukungan keluarga, sumber),
  Gaya Hidup dan Kesejahteraan (pola makan, aktivitas fisik, mengelola stres, istirahat,
  sumber). Sapaan "Halo, user" di atas kalimat selamat datang.
- Tabel Tata Cara Penggunaan: 4 langkah mudah belajar bersama PAKAR (di tabel tertulis
  3 langkah: mulai dari beranda, baca materi, kerjakan kuis).
- 6. Kuis Kanker Payudara: 14 pernyataan Benar/Salah sama dengan kuesioner, rumus skor
  (benar/14 x 100), kategori Baik 76-100%, Cukup 56-75%, Kurang <56%, kunci jawaban
  favorable item 1,3,4,5,6,7,8,10,11,13,14 dan unfavorable item 2,9,12, sumber soal
  diadaptasi dari Sugiharto (2014). Tabel kuesioner 15x5 berisi 14 pertanyaan.
- 7. Progress dan Profil: progress dari 5 bagian (4 materi + kuis), isi profil.
- 8. Halaman Sumber: 8 referensi (Khaerunnisa et al. 2023; Samad et al. 2025; Khayati
  et al. 2021; Xiong et al. 2025; Sofa et al. 2024; Winarti et al. 2026; Muna et al.
  2025; Sugiharto 2014).
- 13 gambar JPEG, tampaknya tangkapan layar/ilustrasi layar aplikasi.

## Hubungan dengan aplikasi (source yang dikirim sebelumnya)

Dokumen ini pada dasarnya sudah diterapkan di source PAKAR yang diterima:

- 14 soal kuis, kunci jawaban, rumus, dan kategori skor identik dengan
  `PakarContent.kt`.
- Teks "Sumber & catatan" versi baru sudah persis ada di `strings.xml`
  (`sources_and_notes_text`); teks lama bertanda [cek] tidak ada di source.
- Pop-up "Materi sudah selesai dibaca." ada di `MaterialsScreens.kt`.
- Sapaan "Halo, {nama}" ada di `HomeScreen.kt`; tombol "Mulai Belajar" ada di Guide dan
  Home; guide 4 langkah ada di `PakarContent.guideSteps` (langkah ke-4 "Pantau
  Progress" tidak tertulis di tabel dokumen).
- Logo UM PKU sudah ada (`logo_umpku_official.png`, dipakai di branding/auth/profil/PDF).
- Progress dihitung dari 5 bagian (`TOTAL_SECTIONS = 5`).
- Sitasi per materi di `PakarContent.kt` cocok dengan sumber di dokumen.
- Ilustrasi: source sudah punya beberapa gambar clay per topik (kenali kondisi, SADARI,
  gaya hidup, guide, splash). Keluhan "ilustrasi kepotong/belum sesuai" adalah soal
  tampilan visual; tidak bisa dipastikan beres dari kode saja, perlu cek di HP.

Jadi dokumen ini adalah acuan isi final yang sebagian besar sudah masuk aplikasi, bukan
materi baru yang belum diterapkan. Sisa yang perlu verifikasi visual: kerapian dan
kesesuaian ilustrasi, serta penempatan tata cara penggunaan (dokumen menyebut "di
beranda" dan juga "sebelum ke beranda"; aplikasi punya layar Guide terpisah plus tombol
di Home).

## Untuk contoh ciptaan hak cipta

Dokumen ini bisa dipakai sebagai bahan, tetapi belum cukup sendirian. Contoh ciptaan
program komputer di DJKI adalah satu PDF berisi cover, program, dan manual penggunaan
(maks 20 MB). Dari dokumen ini yang bisa diambil: isi materi, tata cara penggunaan,
kuis dan kuncinya, daftar sumber, dan gambar layar. Yang masih kurang: halaman cover
dengan judul dan nama pencipta, potongan source code awal-akhir, dan manual penggunaan
yang utuh. Susunan yang disarankan: gabungkan dokumen ini (materi + tata cara) dengan
potongan kode dari source dan screenshot aplikasi menjadi satu PDF contoh ciptaan.
