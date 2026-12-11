# plan-ui-ux.md — Rencana peningkatan UI/UX PAKAR

Rencana menghidupkan seluruh UI/UX PAKAR: desain, layout, animasi, dan semua
komponen tanpa terkecuali, mengganti yang masih standar. Format mengikuti
`plan.md`. Dasar riset repo bintang >= 10k ada di `ui-ux-repos.md`.

Dokumen pendamping yang hidup selama pengerjaan:

- `docs/sofar.md` — catatan apa saja yang sudah dikerjakan. Diperbarui setiap
  menyelesaikan satu langkah plan, sebelum lanjut ke langkah berikutnya.
- `docs/flaky.md` — hal yang masih membingungkan atau meragukan. Dicatat lalu
  dilewati memakai keputusan bawaan di plan ini, supaya pengerjaan tidak macet.
- `docs/ui-ux-repos.md` — bukti riset repo dan alasan memilih/menolak.

Aturan kerja:

1. Tidak push langsung ke `main`. Seluruh pengerjaan di branch
   `plan/pembangunan-ulang`, digabung ke main hanya atas keputusan pemilik repo.
2. Selesai satu langkah: perbarui `sofar.md`. Ragu di tengah jalan: catat di
   `flaky.md`, ambil keputusan bawaan, lanjut.
3. Setiap fase punya kriteria selesai yang bisa diuji. Fase berikutnya tidak
   mulai sebelum kriteria fase ini terpenuhi, kecuali dicatat alasannya.
4. Tanpa subagent. Semua dikerjakan langsung.
5. Build, tes, dan render golden lewat CI GitHub Actions repo pakar saja.
6. Setiap fase selesai, semua layar yang berubah dirender ulang golden-nya
   dan dikirim untuk ditinjau.
7. Batas ukuran APK release di bawah 10 MB. Selama di bawah itu aman,
   kualitas visual dan kelancaran lebih diutamakan daripada menghemat byte.

## 1. Tujuan dan prinsip

Tujuan akhir:

1. Tidak ada komponen yang terasa bawaan template. Semua komponen punya
   identitas PAKAR yang konsisten: warna, bentuk, ikon, gerak, dan rasa sentuh.
2. Semua komponen hidup: ada animasi masuk, umpan balik sentuh, transisi
   keadaan, dan micro-interaction yang halus, tanpa mengganggu pasien.
3. Berjalan normal dan smooth di HP pasien kelas menengah ke bawah:
   60 fps untuk animasi utama, tidak ada jank saat gulir dan transisi.
4. Isi, logika, dan backend tidak berubah. Ini murni lapisan tampilan dan
   gerak; data penelitian tetap sama persis.

Prinsip:

- Konsisten: satu token untuk warna, radius, bayangan, spacing, tipografi,
  durasi, dan easing. Tidak ada nilai ajaib tersebar di layar.
- Urut dan teratur: komponen dibangun dari fondasi token ke komponen dasar,
  lalu ke layar, tidak melompat.
- Hidup tapi sopan: gerak membantu memahami, bukan pamer. Pasien kanker
  adalah pengguna utama, kejelasan di atas kemeriahan.
- Spring alami ala Motion dan react-spring untuk sentuh dan indikator,
  stagger ala GSAP untuk daftar, katalog Animate.css untuk animasi masuk.
- Semua gerak menghormati reduced-motion: bila aktif, animasi diganti pudar
  singkat atau langsung tampil.
- Aksesibilitas tidak turun: target sentuh >= 48 dp, kontras terjaga,
  contentDescription bermakna, huruf besar sistem tetap rapi.

Keputusan bawaan agar tidak macet:

- Ikon Lucide, hanya ikon yang dipakai, dikonversi ke vector drawable.
- Gambar Coil dengan crossfade dan placeholder pastel.
- Animasi vektor Lottie untuk splash, sukses, kosong, dan loading.
  Aset Lottie dibuat sendiri sederhana atau dari sumber berlisensi bebas,
  dicatat asal dan lisensinya di sofar.md.
- Token desain mengikuti pola shadcn dan skala Tailwind, warna tetap pink
  PAKAR yang sudah dikenal pasien.
- Grafik progress digambar canvas Compose sendiri dengan animasi spring,
  bukan MPAndroidChart yang berat dan berbasis View.

## 2. Struktur komponen masa depan

```
app/src/main/java/id/ac/umpku/pakar/core/designsystem/
  Tokens.kt          warna, radius, bayangan, spacing, durasi, easing
  Theme.kt           tema dari token
  PakarIcons.kt      ikon Lucide yang dipakai
  PakarButton.kt     tombol utama, sekunder, teks, ikon
  PakarCard.kt       kartu dasar, kartu modul, kartu pilihan
  PakarInput.kt      kolom teks, password, pencarian
  PakarTopBar.kt     header layar detail
  PakarBottomBar.kt  navigasi bawah pill meluncur
  PakarProgress.kt   cincin, batang, angka berjalan
  PakarDialog.kt     dialog dan bottom sheet
  PakarStates.kt     loading shimmer, kosong, error, tidak ada koneksi
  PakarMotion.kt     animasi masuk, stagger, transisi layar, spring bersama
  PakarImage.kt      gambar Coil dengan crossfade
  PakarLottie.kt     pembungkus animasi Lottie
```

Aturan struktur: layar hanya menyusun komponen designsystem, tidak membuat
gaya sendiri. Nilai visual hanya hidup di `Tokens.kt`. Komponen tidak tahu
soal data dan navigasi.

## 3. Stack tambahan

- `com.airbnb.android:lottie-compose` untuk animasi vektor.
- `io.coil-kt.coil3:coil-compose` untuk gambar.
- Ikon Lucide sebagai vector drawable lokal, tanpa dependensi ikon besar.
- Versi dikunci di katalog, dicatat di sofar.md, tidak diganti di tengah
  jalan tanpa alasan.
- Anggaran ukuran: APK release di bawah 10 MB. Diukur di CI setiap fase,
  dicatat di sofar.md. Melewati batas berarti fase berhenti dan diringankan.

## 4. Panduan desain dan gerak

### 4.1 Token

- Warna pink PAKAR dipertahankan, ditambah gradasi lembut untuk hero dan
  header, permukaan berlapis dengan bayangan halus ala shadcn.
- Radius satu skala: kecil 12, sedang 16, besar 24, pill 99 dp.
- Spacing skala 4 dp: 4, 8, 12, 16, 24, 32.
- Tipografi Poppins dan Inter dipertahankan, skala dipertegas hierarkinya.
- Durasi satu skala: cepat 150, normal 300, lambat 500 ms.
- Easing dan spring satu set: spring sentuh, spring indikator, easing
  masuk, easing keluar. Tidak ada kurva acak per layar.

### 4.2 Gerak per jenis komponen

- Tombol: skala turun halus saat ditekan, kembali dengan spring, keadaan
  loading berubah bentuk tanpa melompat.
- Kartu: masuk dengan pudar dan naik berurutan, ditekan memberi umpan balik.
- Input: label dan garis fokus beranimasi, error masuk dengan getar sangat
  halus satu kali, ikon mata berputar kecil saat berganti.
- Navigasi bawah: pill indikator meluncur dengan spring, ikon aktif naik
  dan membesar, label aktif menebal.
- Progress: cincin dan batang terisi dengan spring, persen berjalan naik.
- Kuis: kartu Benar/Salah membesar dan berwarna saat dipilih, soal bergeser,
  indikator nomor bergerak, hasil dirayakan Lottie seperlunya.
- Daftar: stagger masuk, shimmer saat memuat, keadaan kosong beranimasi.
- Dialog dan sheet: masuk dari bawah dengan spring, latar meredup halus,
  pegangan sheet jelas.
- Transisi layar: geser dan pudar konsisten arah maju dan mundur, ilustrasi
  modul berlanjut dari hub ke detail.
- Splash: logo dan ilustrasi masuk berurutan, tagline menyusul, tombol
  muncul terakhir.
- Toast dan banner: masuk dari atas atau bawah, tidak menutupi aksi utama.

### 4.3 Kelancaran

- Animasi hanya mengubah transform dan alpha, bukan layout.
- Gambar WebP tetap, Coil mengecilkan sesuai ukuran tampil.
- Lottie hanya di layar yang perlu, dihentikan saat tidak terlihat.
- Daftar panjang memakai lazy list dengan kunci stabil.
- Diuji lewat golden dan daftar uji manual di HP: gulir materi, transisi
  tab, kuis penuh, huruf besar, layar kecil dan lebar.

## 5. Inventaris komponen, semua tanpa terkecuali

Setiap butir wajib disentuh dan diverifikasi render-nya:

1. Splash: logo, ilustrasi, judul, tagline, tombol, footer institusi.
2. Login: header, email, password, mata, error, tombol, tautan daftar dan
   lupa password.
3. Daftar: nama, email, password, konfirmasi, kekuatan password, consent,
   tombol, tautan login.
4. Lupa password dan cek email: input, keadaan terkirim, tombol kembali.
5. Panduan: langkah 1-4, ilustrasi, tombol mulai, indikator langkah.
6. Beranda: sapaan, hero, tombol mulai belajar, kartu kemajuan, kartu modul,
   kartu kuis, ringkasan tata cara, sumber dan catatan, footer.
7. Hub materi: kartu 4 modul, progress per modul, ilustrasi, chevron.
8. Overview modul: banner, intro, daftar bagian, tanda selesai, tombol lanjut.
9. Detail materi: header, ilustrasi, poin, langkah, catatan, sitasi,
   akordeon gejala, lembar info gen, pilihan bagian lain, tombol selesai.
10. Kuis: indikator nomor, kartu pernyataan, Benar, Salah, sebelum,
    selanjutnya, peringatan soal kosong, konfirmasi kirim dan keluar.
11. Hasil kuis: kategori, persen, benar, salah, ringkasan, unduh PDF,
    lihat jawaban, ulangi, beranda.
12. Lembar jawaban: tiap butir, jawaban pasien, kunci, pembahasan, tanda
    benar dan salah.
13. Riwayat kuis dan riwayat materi: daftar pengerjaan, status bagian,
    unduh ulang PDF.
14. Progress: persen keseluruhan, cincin, per modul, waktu selesai modul,
    status kuis.
15. Profil: identitas, ganti nama, menu riwayat, tata cara, bantuan,
    tentang, sumber, keluar.
16. Bantuan, tentang, sumber: kartu isi, pencarian referensi, hasil kosong.
17. Navigasi: tab bawah, rail layar lebar, header detail, tombol back.
18. Keadaan: loading shimmer, kosong, error, tidak ada koneksi, banner
    error, dialog konfirmasi, bottom sheet.
19. PDF hasil kuis: tata letak dipertahankan, diselaraskan token warna dan
    tipografi barunya.

## 6. Rencana pengerjaan berurutan

Semua fase dikerjakan di branch `plan/pembangunan-ulang`. Selesai satu fase,
perbarui `sofar.md` dan kirim render layar yang berubah. Ragu, catat di
`flaky.md` lalu lanjut dengan keputusan bawaan.

### Fase U0 — Token dan fondasi gerak

- `Tokens.kt` dan `PakarMotion.kt`: warna, radius, bayangan, spacing,
  durasi, easing, spring bersama, dukungan reduced-motion.
- Dependensi Lottie dan Coil masuk katalog, ukuran APK diukur.
- Selesai bila: CI hijau, APK release di bawah 10 MB, tema lama tampil sama
  atau lebih rapi di golden.

### Fase U1 — Ikon dan gambar

- Ikon Lucide yang dipakai dikonversi dan menggantikan Material Icons.
- `PakarImage` Coil dengan crossfade dan placeholder untuk semua ilustrasi.
- Selesai bila: tidak ada ikon Material tersisa di layar, golden semua layar
  utama ter-render ulang dan dikirim.

### Fase U2 — Komponen dasar hidup

- Tombol, kartu, input, header, dialog, sheet, banner, keadaan loading,
  kosong, dan error sesuai panduan gerak.
- Selesai bila: komponen dipakai di layar auth dan panduan, golden login,
  daftar, lupa password, cek email, panduan, loading, dan error dikirim.

### Fase U3 — Navigasi dan beranda

- Navigasi bawah pill meluncur, rail layar lebar, transisi antar tab.
- Beranda: hero, kartu kemajuan beranimasi, kartu modul dan kuis stagger.
- Selesai bila: golden beranda kecil, biasa, dan lebar dikirim, transisi
  tab teruji manual di daftar uji.

### Fase U4 — Materi

- Hub, overview, detail, akordeon, lembar gen, dialog selesai modul,
  ilustrasi berlanjut hub ke detail.
- Selesai bila: golden hub, overview, detail dikirim, gulir detail halus.

### Fase U5 — Kuis dan hasil

- Kartu Benar/Salah hidup, transisi soal, indikator nomor, konfirmasi,
  hasil dengan Lottie, lembar jawaban, riwayat.
- Selesai bila: golden kuis, hasil, lembar, riwayat dikirim, alur kuis
  penuh tidak berubah perilakunya.

### Fase U6 — Progress, profil, info

- Cincin dan batang progress spring, angka berjalan, profil dan menu,
  bantuan, tentang, sumber dengan pencarian.
- Selesai bila: golden progress, riwayat, profil, bantuan, tentang, sumber
  dikirim.

### Fase U7 — Splash, PDF, dan penyelarasan akhir

- Splash beranimasi masuk, PDF diselaraskan token baru.
- Audit konsistensi: tidak ada nilai visual di luar token, tidak ada
  komponen standar tersisa, semua inventaris bagian 5 tercentang.
- Selesai bila: seluruh 28+ layar dirender ulang dan dikirim, CI hijau,
  APK release di bawah 10 MB, daftar uji manual HP siap dicentang pemilik.

## 7. Di luar cakupan

- Mengubah isi materi, soal, kunci, skema database, atau alur penelitian.
- Mode gelap, ilustrasi baru, dan fitur baru di luar tampilan dan gerak.
- Animasi yang menghalangi pasien lanjut atau memperlambat HP kelas bawah.
