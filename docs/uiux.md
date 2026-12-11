# uiux.md — UI/UX PAKAR versi sebelumnya, lengkap dari source

Seluruh tampilan, logika interaksi, layout, animasi, dan desain aplikasi lama,
diinventarisasi dari kode. Ditulis sebagai acuan pembangunan ulang: yang baik
dipertahankan, yang bermasalah dicatat di `wrong.md`.

## 1. Sistem desain

### Warna (tema terang saja, tidak ada mode gelap)

| Token | Nilai | Peran |
|---|---|---|
| PinkPrimary | #C2185B | aksi utama, ikon aktif, progress |
| PinkPrimaryDark | #8C0032 | judul aksen, teks di atas pastel |
| PinkAccent | #EC407A | secondary |
| PinkSoft | #F48FB1 | gradasi avatar, aksen lembut |
| PinkPastel | #FCE4EC | chip, indikator navigasi, latar kartu aksen |
| PinkPastelLight | #FFF5F8 | latar gradasi, kartu catatan |
| PinkBackground | #FFFBFD | latar layar |
| PinkSurfaceVariant | #FDF0F5 | secondaryContainer |
| PinkOutline | #F1C5D5 | border kartu dan field |
| TextPrimary | #2D1622 | teks utama |
| TextSecondary | #6D4C5D | teks pendukung |
| SuccessGreen / Pastel | #2E7D32 / #E8F5E9 | selesai, kategori Baik, benar |
| WarningAmber / Pastel | #B26A00 / #FFF3E0 | kategori Cukup, peringatan kuis belum lengkap |
| ErrorRed / Pastel | #C62828 / #FFEBEE | kategori Kurang, salah, keluar, error |

Skema Material3 `lightColorScheme` dipetakan penuh dari token di atas. Warna di
`res/values/colors.xml` masih ungu/teal bawaan template dan tidak dipakai.

### Tipografi

- Judul: Poppins. Isi: Inter. Keduanya file TTF lokal di `res/font`.
- Satu file font dipetakan ke beberapa bobot sekaligus (Poppins Normal/Medium/
  SemiBold/Bold dari file yang sama, Inter Normal/Medium/SemiBold), sehingga bobot
  tebal adalah hasil sintesis, bukan font asli.
- Skala: displaySmall 30/38 Bold, headlineMedium 24/32 Bold, headlineSmall 20/28
  SemiBold, titleLarge 18/26, titleMedium 16/22, titleSmall 14/20, bodyLarge 16/24,
  bodyMedium 14/21, bodySmall 12/18, labelLarge 14/20, labelMedium 12/16,
  labelSmall 11/14.

### Bentuk dan permukaan

- Radius tema: small 12, medium 16, large 22, extraLarge 28 dp. Di layar dipakai
  konsisten 14–24 dp untuk kartu, 99 dp untuk chip/pill, lingkaran untuk ikon.
- Kartu putih, border 1 dp PinkOutline, shadowElevation 1–4 dp. Kartu selesai
  berganti border hijau transparan dan ikon centang hijau.
- Latar layar bergradasi vertikal pink pastel ke putih di splash, panduan, dan auth;
  layar utama polos PinkBackground dengan kartu gradasi sesekali.
- Tombol utama pink penuh tinggi 50–56 dp radius 14–18 dp, teks SemiBold + ikon
  panah. Tombol sekunder outlined border pink. Target sentuh umumnya >= 48 dp.

### Ilustrasi dan branding

- 8 tipe ilustrasi (`IllustrationType`) dipetakan ke 8 gambar clay 3D: anatomi medis,
  kenali kondisimu, SADARI, konsultasi perawatan, nutrisi, aktivitas, stres, istirahat.
  Ditambah gambar splash/beranda dan gambar panduan.
- Kartu ilustrasi: gambar `ContentScale.Fit` rasio 16:9 (anatomi 4:3), di bawahnya
  baris badge kategori + caption satu kalimat. SADARI punya varian khusus dengan
  3 kartu mini langkah 1-2, 3-4, 5.
- Badge merek: ikon aplikasi dalam kotak radius 14 dp + "PAKAR / Platform Aplikasi
  Kanker". Logo UM PKU dalam kartu putih rasio asli 1280:388, lebar 196 dp (compact)
  atau 264 dp. Footer institusi muncul di splash, auth, beranda, hasil kuis, profil,
  sumber.
- Avatar profil: lingkaran gradasi radial pink dengan sorotan putih dan inisial nama.

## 2. Kerangka navigasi dan logika gerbang

`PakarAppRoot` adalah satu-satunya penentu layar, tiga lapis:

1. Gerbang sesi (`SessionGateState`): Loading (spinner pink di latar pastel),
   Error (pesan + tombol "Kembali ke Login" yang sebenarnya sign out),
   Unauthenticated, Authenticated. Perpindahan antar keadaan memakai `Crossfade`.
2. Belum masuk: tahap manual Splash -> Login <-> Register, bukan NavHost. Tombol
   back dari login kembali ke splash, dari register kembali ke login.
3. Sudah masuk: bila `guidePendingForSession` benar, layar Panduan tampil penuh dan
   menahan seluruh aplikasi sampai "Mulai Belajar" ditekan. Setelah itu NavHost
   dengan 12 rute.

Rute: `home`, `materials`, `progress`, `profile` (tab utama),
`module_overview/{moduleId}`, `material_detail/{moduleId}/{optionId}`, `quiz`,
`quiz_result`, `history`, `guide_review`, `about`, `references`.

- Tab utama: Beranda (Home), Materi (MenuBook), Progress (InsertChart), Profil
  (Person). Ikon terpilih versi Rounded, tidak terpilih Outlined, indikator pastel.
  Navigasi tab memakai `popUpTo(home) saveState + launchSingleTop + restoreState`.
- Layar lebar >= 600 dp: bottom bar diganti NavigationRail di kiri.
- Bottom bar/rail hanya tampil di 4 tab utama. Layar detail memakai header sendiri
  dengan tombol back 48 dp dan bilah aksi lengket di bawah.
- Snackbar global untuk toast viewmodel dan banner error progress/riwayat.
- Dialog modul selesai dan status PDF hidup di viewmodel sesi, tampil di atas rute
  mana pun yang sedang aktif.

## 3. Layar demi layar

### Splash

Gradasi pastel, badge merek + logo kampus di atas, kartu putih berisi ilustrasi
4:3, chip tagline "Edukasi hari ini, untuk kesehatan esok.", judul ajakan, teks
institusi. Tombol "Mulai" 56 dp di bawah. Seluruh layar bisa digulir, lebar maks
560 dp. Tidak ada auto-advance; splash adalah layar sambutan manual.

### Masuk (Login)

Kartu form lebar maks 520 dp: judul, penjelasan, banner feedback (error merah /
sukses hijau, muncul dengan AnimatedVisibility), field username (ikon Person,
keyboard ASCII), field password (ikon Lock, tombol mata, label menyebut min. 8),
tautan "Lupa Password?" rata kanan, tombol "Masuk" dengan spinner saat loading,
pemisah "atau", tombol outlined "Masuk dengan Google" (ikon AccountCircle, bukan
logo Google), tautan daftar. Footer institusi di bawah kartu.
Dialog lupa password: username + nama lengkap + password baru + konfirmasi.

### Daftar (Register)

Sama seperti login, field nama lengkap (ikon Badge), username dengan contoh
"siti_umpku", password, konfirmasi password, masing-masing tombol mata. Tombol
"Daftar", pemisah, "Daftar dengan Google", tautan masuk. Tidak ada persetujuan
data, tidak ada indikator kekuatan password, validasi baru berjalan saat submit.

### Panduan (Guide)

Judul "Tata Cara Penggunaan", subjudul "4 langkah mudah", kartu ilustrasi 16:9,
4 kartu langkah bernomor lingkaran pink. Judul dan isi langkah dipecah dari satu
string dengan pemisah ". ". Tombol "Mulai Belajar" di bawah. Versi tinjauan dari
profil menambah tombol back dan tombol yang sama mengantar ke beranda.

### Beranda (Home)

LazyColumn maks 720 dp. Sapaan "Halo, {nama lengkap}" + "Selamat datang di PAKAR".
Kartu hero pastel: ilustrasi splash dipakai ulang rasio 16:10, judul "Jangan takut,
kamu tidak sendiri", teks dukungan, tombol "Mulai Belajar" yang melompat ke modul
pertama yang belum tuntas. Kartu "Kemajuan Belajar": persen besar dalam chip,
"x dari 5 bagian selesai", progress bar 10 dp. Daftar "Pilihan Materi & Kuis":
4 kartu modul berikon (Favorite, HealthAndSafety, MedicalServices, SelfImprovement)
dengan subjudul "n/m bagian selesai", lalu kartu kuis dengan skor terakhir bila ada.
Kartu selesai beraksen hijau dan ikon centang. Footer institusi.

### Hub Materi

Judul "Materi Edukasi", 4 kartu modul besar: label "Materi n", judul, intro banner,
progress bar per modul, status "Selesai/Belum selesai". Ketuk masuk overview.

### Overview Modul

Header back + judul modul. Kartu banner: ilustrasi modul, intro, hitungan bagian,
progress bar. Daftar kartu bagian: ikon buku/centang, judul, ringkasan maks 2 baris.
Bilah bawah lengket: tombol "Lanjut Membaca" menuju bagian pertama yang belum
dibaca, atau bagian pertama bila semua selesai.

### Detail Bagian Materi

Header putih: back, "Bagian n dari m", judul modul, progress bar posisi bagian.
Isi: judul bagian, kartu ilustrasi, kartu isi berisi paragraf pembuka, poin bullet
pink, langkah bernomor lingkaran pastel, kotak catatan berikon Info, chip sitasi.
Khusus bagian gen: tombol outlined membuka ModalBottomSheet info BRCA1/BRCA2/TP53.
Khusus tanda gejala: 7 kartu akordeon yang membuka penjelasan dengan
AnimatedVisibility, border menguat saat terbuka.
Di bawah isi: "Pilihan Lain dalam Materi Ini" berisi kartu bagian lain, dan banner
hijau "Bagian ini sudah kamu baca" bila sudah. Bilah bawah: "Kembali" dan
"Selesai & Lanjut" (bobot 1 : 1,5). Menekan Selesai menandai bagian terbaca lalu
maju ke bagian berikutnya yang belum selesai; bila modul tuntas, dialog
"Materi sudah selesai dibaca." muncul dan tombol "Baik" kembali ke overview.

### Kuis

Header putih: back, judul, "Soal n dari 14 • m terjawab", progress bar jawaban.
Strip indikator nomor 1–14 bisa digeser horizontal: lingkaran 40 dp, soal aktif
pink penuh, terjawab pastel berborder pink, belum putih. Kartu pernyataan dengan
chip "Pernyataan n" dan teks besar. Dua kartu jawaban Benar/Salah tinggi 64 dp,
terpilih pastel border 2 dp dan ikon centang pink. Bilah bawah: "Sebelumnya"
(nonaktif di soal 1) dan "Selanjutnya"; di soal terakhir menjadi "Selesai Kuis"
berwarna pink lebih pucat bila belum semua terjawab. Menekan selesai saat belum
lengkap memunculkan kartu peringatan kuning yang bisa diketuk untuk melompat ke
soal kosong pertama. Bila lengkap, dialog konfirmasi "Selesaikan Kuis?" dengan
pilihan "Periksa Lagi" dan "Ya, Selesaikan". Jawaban bisa diubah bebas sebelum
submit. Tidak ada timer, tidak ada konfirmasi keluar; back langsung meninggalkan
kuis.

### Hasil Kuis

Judul "Hasil Kuis". Kartu skor: chip kategori berwarna (Baik hijau, Cukup kuning,
Kurang merah), persen besar 30 sp pink, kalimat jumlah benar, pill Benar/Salah.
Kartu ringkasan: nama, username, tanggal-waktu format Indonesia. Kotak catatan
penelitian dan sumber soal. Bila PDF jadi: kartu hijau berisi nama file dan tombol
"Buka PDF" serta "Bagikan". Empat tombol aksi: "Unduh Hasil Kuis PDF" (utama),
"Lihat Jawaban Saya" (outlined), lalu sebaris "Ulangi Kuis" dan "Kembali ke
Beranda". Lembar jawaban ModalBottomSheet: daftar 14 soal setinggi tetap 420 dp,
kartu hijau/merah muda per soal, "Nilai: 1/0", jawaban pengguna vs kunci.

### Progress

Kartu persentase keseluruhan, kartu per modul dengan chip status dan persen,
progress bar, tombol "Lanjutkan/Baca Ulang", kartu kuis dengan skor terakhir dan
tombol kerjakan, tombol outlined "Riwayat Pembelajaran & Unduh Ulang PDF".

### Riwayat

Header back + judul. Kartu PDF siap bila baru dibuat. "Status Materi Edukasi":
per modul ikon centang/jadwal, hitungan bagian, tanggal terakhir dibaca.
"Riwayat Kuis": kartu per pengerjaan berisi skor, kategori, benar n/14, tanggal,
tombol "Unduh Ulang Hasil Kuis PDF". Keadaan kosong diberi kartu penjelasan.

### Profil

Kartu identitas: avatar inisial, nama, chip @username. Menu baris berikon:
Data Diri (dialog ganti nama), Riwayat Pembelajaran, Tata Cara Penggunaan,
Bantuan (dialog 4 poin), Tentang Aplikasi, Sumber Referensi (subjudul menyebut
13 rujukan), Bagikan Aplikasi. Tombol "Keluar" outlined merah dengan dialog
konfirmasi. Dialog bagikan berisi 4 jalan: bagikan file .apk, simpan ke
Drive/pilih folder (SAF), simpan ke Unduhan, bagikan pesan teks, lengkap dengan
status persiapan dan catatan izin sumber tidak dikenal.

### Tentang dan Sumber

Tentang: badge merek, logo kampus besar, kartu teks tentang + disclaimer + versi,
tombol ke sumber. Sumber: judul kapital "SUMBER REFERENSI", kolom pencarian penulis/
tahun, daftar 13 sitasi bernomor dengan latar bergantian pastel/putih, kartu
"Sumber dan Catatan", footer institusi.

## 4. Animasi dan gerak

Yang ada, seluruhnya:

- `Crossfade` antar keadaan gerbang sesi (loading, auth, aplikasi).
- `AnimatedVisibility` banner feedback auth dan isi akordeon gejala.
- Progress bar Material3 yang beranimasi bawaan saat nilai berubah.
- Spinner loading di tombol dan layar gerbang.
- Dialog dan ModalBottomSheet dengan animasi bawaan Material3.
- Ripple sentuh bawaan Compose.

Yang tidak ada: transisi antar rute NavHost (langsung berganti), animasi masuk
daftar/kartu, shared element, animasi angka persen, animasi perayaan selesai,
gerak ilustrasi, haptic, dan penghormatan reduced-motion. Pengalaman geraknya
datar dan fungsional; satu-satunya momen "hidup" adalah dialog selesai modul.

## 5. Pola layout dan responsif

- Lebar konten dibatasi: auth 520 dp, splash 560 dp, panduan 620 dp, hasil 680 dp,
  layar utama 720 dp, semua rata tengah. Di tablet tidak melebar tanpa batas.
- Padding horizontal 20–24 dp, jarak antar kartu 12–16 dp, konsisten.
- Layar detail memakai pola header putih tetap + isi gulir + bilah aksi bawah lengket.
- Edge-to-edge aktif; status bar dan navigation bar ditangani manual per layar
  (sebagian layar tab mengandalkan padding Scaffold, layar detail menambah sendiri).
- Keyboard: `adjustResize` + `imePadding` di auth. Field berikutnya lewat IME Next,
  tetapi tombol Done di password tidak men-submit form.
- testTag terpasang luas di tombol, field, kartu, dan indikator kuis. Ini modal
  bagus untuk tes UI yang belum ditulis.

## 6. Bahasa dan nada

- Antarmuka Bahasa Indonesia, tetapi sapaan campur: "kamu" di materi, panduan, kuis;
  "Anda" di auth, daftar, dialog bagikan. Belum satu suara.
- Hampir semua teks hardcoded di composable. `strings.xml` hanya berisi nama
  aplikasi, tagline, institusi, teks tentang, dan teks sumber-catatan.
- Pesan error validasi berbahasa Indonesia dan jelas. Pesan error sistem meneruskan
  pesan exception mentah, bisa berbahasa Inggris dan teknis.
