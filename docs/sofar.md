# sofar.md — Yang sudah dikerjakan

Catatan berjalan pembangunan ulang PAKAR. Diperbarui setiap menyelesaikan satu
langkah `plan.md`, sebelum lanjut ke langkah berikutnya. Entri terbaru di atas.

## 2026-12-12 — Verifikasi penutup A1-A4, golden guide deterministik

- Golden `guide` sempat flaky sekali (flaky butir 16); tes kini
  memajukan jam 2,5 detik supaya bingkai akhir yang tertangkap.
- Bukti penutup: CI 48928034708 pada head 1b2a89f sukses penuh
  (supabase-test: migration, tes RLS, seed dua kali, rekap;
  build-test: build debug+release, tes unit, lint, golden, ukuran
  APK). Artifact APK release belum bertanda tangan 2.085.692 byte;
  APK release bertanda tangan terakhir 2.094.904 byte, jauh di
  bawah batas 10 MB. Record Goldens dan Release pada head ini
  ter-skip karena perubahan hanya tes dan dokumen.
- Fase A1-A4 plan-perbaikan-audit.md tuntas terverifikasi, bersama
  Fase 0-9 dan UI U0-U7. Jadwal pemantauan interval 5 menit siap
  dimatikan. Penunggu manusia: uji HP, pengajuan DJKI, keputusan
  dosen, merge branch `plan/pembangunan-ulang` ke main, hapus akun
  pasien contoh sebelum pengumpulan data sungguhan.

## 2026-12-12 — Gulir halus antar bagian, build disembunyikan

- Ketuk kartu Pilihan Lain kini menggulir halus ke atas
  (animateScrollTo), tidak lagi melompat tiba-tiba.
- Layar Tentang hanya menampilkan versi, tanpa nomor build.
- Bukti: perubahan ini (044a2bc) ikut terverifikasi CI 48923695876
  pada head 1ecc053 sukses penuh (supabase-test dan build-test:
  build debug+release, tes unit, lint, golden, ukuran APK).
  APK release bertanda tangan terakhir 2.094.904 byte (Release
  48922904830, di bawah 10 MB). A1-A4 tuntas terverifikasi; jadwal
  pemantauan interval 5 menit siap dimatikan. Penunggu manusia:
  uji HP, pengajuan DJKI, keputusan dosen, merge branch ke main,
  hapus akun pasien contoh sebelum pengumpulan data sungguhan.

## 2026-12-12 — Sumber dikembalikan ke 8 referensi awal

- Atas perintah pemilik, halaman Sumber kembali ke 8 referensi awal
  dokumen revisi: Khaerunnisa 2023, Samad 2025, Khayati 2021,
  Xiong 2025, Sofa 2024, Winarti 2026, Muna 2025, Sugiharto 2014.
- Daftar 13 hasil riset tetap terdokumentasi di
  docs/sumber-referensi-riset.md menunggu keputusan pemilik/dosen.
- CI 48921593788 pada 8bec019 (sebelum pengembalian sumber) hijau
  penuh. Record Goldens 48922059460 pada a801a8e gagal 1 dari 64 tes:
  `searchReferencesFiltersCaseInsensitively` masih mengharap format
  "Sugiharto, S. (2014)" dari daftar 13; diperbaiki ke
  "Sugiharto (2014)". Release 48922059499 gagal resolusi plugin
  Kotlin Compose 2.4.21 dari Maven (sesaat, bukan kode). Push
  perbaikan ini merekam ulang golden Sumber dan release bertanda
  tangan; bukti dicatat setelah hijau.
- Bukti hijau pada head 902e668: CI 48922904838 sukses penuh,
  Record Goldens 48922904816 sukses (golden Sumber 8 referensi
  diperiksa visual: rapi), Release 48922904830 sukses, APK release
  bertanda tangan 2.094.904 byte (di bawah 10 MB), AAB 4.747.190
  byte. Fase A1-A4 tuntas terverifikasi; jadwal pemantauan interval
  5 menit siap dimatikan. Penunggu manusia: uji HP, pengajuan DJKI,
  keputusan dosen, merge branch ke main, hapus akun pasien contoh
  sebelum pengumpulan data sungguhan.

## 2026-12-12 — Akun admin, 10 pasien mock, migration live

- Migration audit A2 dan A4 diterapkan live ke proyek pakar-muse.
- Redirect allowlist deep link reset password diatur.
- Akun admin pemilik dibuat terkonfirmasi dengan role admin.
- Sepuluh akun pasien contoh terkonfirmasi, consent v2, progres
  materi dan kuis mock beragam untuk uji rekap. Akun contoh wajib
  dihapus sebelum pengumpulan data penelitian sungguhan.

## 2026-12-12 — Verifikasi akhir perbaikan audit A1-A4

- Record Goldens 48919264166 sukses (36 render); golden bantuan
  (kartu hapus data), hasil kuis (teks perayaan Baik), dan daftar
  (teks consent baru) ter-commit dan diperiksa visual: rapi.
- Release 48919264164 sukses: APK bertanda tangan 2.095.052 byte
  (di bawah batas 10 MB), AAB 4.745.879 byte.
- Job supabase-test CI 48919264187 sukses: migration A2+A4, tes RLS
  P2/P3/P5/K4/P8, seed, rekap. Build-test gagal hanya 3 golden yang
  memang berubah sebelum golden baru ter-commit.
- CI verifikasi ulang 48919944114 pada head 5a8b051 sukses penuh:
  supabase-test dan build-test (build debug+release, tes unit, lint,
  golden final, ukuran APK) keduanya hijau. A1-A4 tuntas terverifikasi.
- Seluruh temuan audit Fase A1-A4 selesai dikerjakan: K1 deep link
  reset + layar password baru, K2 kirim ulang verifikasi, K3
  rememberSaveable, P9 splash otomatis, P2 idempoten kuis, P5
  consent_version, P3 riwayat nama, K5 selesai setelah gulir akhir,
  K4 label fase rekap, P1 token Keystore, P4 hapus data + kontak
  petugas, P10 perayaan per kategori, P6/P7/P8 operasional pemilik.
- Penunggu manusia: uji HP, pengajuan DJKI, keputusan dosen, merge
  branch ke main, penerapan migration A2+A4 live, dan redirect
  allowlist deep link di dashboard Supabase (flaky butir 15).
  Jadwal pemantauan interval 5 menit siap dimatikan.

## 2026-12-12 — Fase A4 operasional pemilik dimulai

- Bukti A2/A3 sementara: Release 48918557712 sukses APK bertanda
  tangan 2.089.543 byte (A2), Release 48918813724 sukses (A3).
  Record Goldens 48918813713 gagal hanya tes enkripsi token:
  android.util.Base64 adalah stub di unit test murni; format simpan
  diganti hex murni JVM. Push ini merekam ulang golden bantuan dan
  hasil kuis serta memicu CI verifikasi A2+A3+A4.
- P6/P7: checklist operasional pemilik seminggu sekali di
  `supabase/README.md` (dashboard tetap aktif, CSV cadangan query
  3/4/6/7/9 bertanggal di luar Supabase, akun admin, cek pasien baru).
- P8: versi tampil `Versi 1.0.0 (build 1)` di Tentang; tabel
  `app_config` (migration 20261212093000) berisi min_version_code
  yang dibaca aplikasi setelah masuk; build lama melihat dialog
  perbarui aplikasi (tidak mengunci). Pemilik menaikkan nilai lewat
  SQL Editor, panduan di README. Aplikasi diam saja bila tabel belum
  ada live.
- Migration A2 dan A4 menunggu penerapan live pemilik (akses
  dashboard/CLI tidak tersedia di run); urutan dan SQL siap jalan di
  README. Deep link email juga menunggu redirect allowlist (flaky 15).
- Setelah CI/golden/release hijau penuh: A1-A4 tuntas terverifikasi,
  ringkasan akhir dan interval siap dimatikan. Penunggu manusia:
  uji HP, DJKI, keputusan dosen, merge main, migration live,
  redirect allowlist Supabase.

## 2026-12-12 — Fase A3 keamanan dan privasi dimulai

- Bukti A2 sementara: job supabase-test CI 48918557777 sukses penuh
  (migration A2, tes RLS P2/P3/P5/K4, seed, rekap query baru);
  build-test gagal resolusi plugin Kotlin Compose dari Maven
  (sesaat, sama seperti release sebelumnya), bukan kode. Push ini
  memicu CI ulang untuk A2+A3 sekaligus.
- P1: refresh token terenkripsi AES-256-GCM Android Keystore
  (`SessionTokenStore`); SharedPreferences hanya IV+ciphertext.
  Token teks biasa lama dimigrasi sekali lalu dihapus. Keystore gagal
  berarti token tidak disimpan (masuk lagi), bukan teks biasa.
  Enkripsi murni teruji unit (round-trip, IV acak, tag GCM menolak
  ciphertext diubah).
- P4: kartu Hapus data dan kontak petugas paling atas di Bantuan
  (langkah, data yang ikut terhapus, kontak petugas pendamping;
  nomor/email petugas tidak dikarang karena belum ada data resmi),
  tanya-jawab hapus data diperjelas, teks consent menyebut hak minta
  hapus sehingga CONSENT_VERSION naik ke v2-2026-12-12.
- P10: perayaan hasil per kategori: Baik Lottie penuh + pujian,
  Cukup Lottie lebih kecil + ajakan baca lagi, Kurang tanpa Lottie
  perayaan, ikon hati dan teks penyemangat.
- Golden bantuan dan hasil kuis berubah; direkam ulang run ini.
- Berikutnya: Fase A4 operasional pemilik (P6 backup CSV + admin,
  P7 pengingat Supabase aktif, P8 versi aplikasi + cek versi minimum).

## 2026-12-12 — Fase A2 keutuhan data dimulai; bukti Fase A1

- Bukti A1: Record Goldens 48917828624 sukses (36 render, golden
  new-password baru dan check-email dengan tombol kirim ulang ter-commit
  dan diperiksa visual: rapi, tanpa tumpang tindih). Release
  48917490519 sukses, APK bertanda tangan 2.087.430 byte, AAB 4.728.548
  byte. CI 48917828708 gagal hanya 2 golden yang memang berubah/baru
  sebelum golden baru ter-commit; push ini memicu verifikasi ulang.
  Release 48917828631 gagal resolusi plugin Kotlin Compose dari Maven
  (sesaat, bukan kode). Panggilan posisional LoginScreen di tes sempat
  patah oleh parameter baru, diperbaiki urutannya (013efa7).
- P2: `client_attempt_id` UUID per sesi pengerjaan (rememberSaveable di
  MainShell), indeks unik server (user_id, client_attempt_id), duplikat
  409/23505 dikembalikan sebagai baris yang sudah tercatat.
- P5: `consent_version` (v1-2026-12-12) dikirim metadata daftar dan
  disimpan trigger server; tidak bisa diubah pasien sesudah terisi.
- P3: riwayat perubahan nama `profile_name_history` lewat trigger,
  RLS hanya pemilik/admin, rekap query 9. Nama tetap boleh diperbaiki.
- K4: label fase dihitung server saat submit
  (`sections_completed_before`, `materials_completed_before` dari 17
  bagian), tampil di layar hasil dan rekap query 3/6; skor analisis
  pengerjaan pertama tidak berubah.
- K5: posisi gulir dan tanda mencapai akhir per bagian
  (rememberSaveable per optionId, latch setelah akhir tercapai), tidak
  lagi bocor dari bagian sebelumnya; tombol selesai tetap nonaktif
  sebelum akhir tercapai.
- Migration `20261212090000_audit_a2.sql` ter-commit dan teruji CI
  (tes RLS ditambah P2/P3/P5/K4). Penerapan live penunggu akses
  dashboard/CLI pemilik; aplikasi toleran skema lama (fallback kolom
  belum ada) supaya kuis/profil tidak patah sebelum migration live.
- Berikutnya: Fase A3 keamanan privasi (P1 token terenkripsi Keystore,
  P4 hapus data + kontak petugas, P10 perayaan per kategori).

## 2026-12-12 — Fase A1 keselamatan alur pasien dimulai

- K1: deep link `pakar://reset-password` (intent-filter VIEW/BROWSABLE,
  singleTop, `onNewIntent`) membuka layar password baru; token fragment
  Supabase `type=recovery` dibaca parser murni `parseAuthDeepLink`
  (teruji unit), password disimpan lewat `PUT /auth/v1/user`, lalu sesi
  tautan dibuang dan pasien masuk ulang. Tautan kedaluwarsa/sudah dipakai
  menampilkan pesan ramah, bukan layar buntu. Email reset kini meminta
  `redirect_to=pakar://reset-password`; verifikasi email
  `pakar://auth-callback` yang membuka layar masuk dengan pemberitahuan.
  Penunggu pemilik: tambahkan kedua URL itu ke Supabase Auth redirect
  allowlist (panduan di `supabase/README.md`, flaky butir 15), tanpa itu
  Supabase mengabaikan redirect dan memakai Site URL.
- K2: tombol Kirim Ulang Email Verifikasi di layar cek email
  (`POST /auth/v1/resend` type signup) dengan keadaan memuat, banner
  terkirim, dan banner error ramah.
- K3: rememberSaveable jawaban+indeks+dialog kuis (kode Int per jawaban),
  tab dan rute MainShell (rute dikode teks, termasuk rute kembali lembar
  jawaban), kunci sesi kuis, nama/email/consent formulir auth, nama profil,
  pencarian sumber. Password sengaja tidak disimpan ke saved state agar
  tidak tertulis di bundle sistem.
- P9: splash lanjut otomatis 1,8 detik (0,6 detik reduced-motion) hanya
  pada pembukaan pertama; tombol Mulai tetap ada, kembali dari layar
  masuk tidak memicu putaran splash.
- Golden baru layar password baru; golden cek email kini dengan tombol
  kirim ulang. Bukti CI/golden/APK dicatat setelah run hijau.
- Berikutnya: Fase A2 keutuhan data (P2 idempoten kuis, P5
  consent_version, P3 nama terkunci/riwayat, K5 selesai setelah gulir
  akhir, K4 label fase kuis di rekap).

## 2026-12-12 — Perbaikan semua temuan audit dimulai

- Pemilik memerintahkan semua temuan audit diperbaiki.
- `docs/plan-perbaikan-audit.md` dibuat: Fase A1 keselamatan alur,
  A2 keutuhan data, A3 keamanan privasi, A4 operasional pemilik.
- Interval pemantauan 5 menit diperbarui mengikuti plan ini.

## 2026-12-12 — Audit seluruh fungsi UI/UX/backend

- Laporan di `docs/audit-fungsi-ui-ux-backend.md`: inventaris fungsi,
  6 temuan kritis/penting utama, 10 temuan prioritas, 20 what-if dosen,
  20 what-if pasien, urutan perbaikan.
- Kritis: reset password belum ada deep link dan layar password baru;
  verifikasi email gesekan onboarding; jawaban kuis hilang saat rotasi
  atau proses mati; urutan pre/post tidak ditegakkan; selesai modul
  bisa diklaim tanpa membaca; online only di RS.
- Tidak ditemukan kebocoran kunci, akses data pasien lain, atau
  manipulasi skor dari klien.

## 2026-12-12 — Verifikasi akhir setelah 13 sumber final hijau penuh

- CI run 48915897775 sukses penuh pada head c211149 (job supabase-test
  dan build-test, termasuk verifyRoborazziDebug golden halaman Sumber
  baru). Record Goldens 48915897785 juga sukses pada head yang sama.
- APK release bertanda tangan terakhir 2.079.490 byte (Release run
  48915258716, jauh di bawah batas 10 MB); perubahan sesudahnya hanya
  golden dan dokumen, kode aplikasi tidak berubah.
- Seluruh Fase 0-9 dan UI/UX U0-U7 selesai dan terverifikasi, termasuk
  daftar 13 sumber final. Sisa menunggu manusia: uji APK di HP,
  pengajuan DJKI oleh pemilik, keputusan dosen (termasuk sitasi
  Winata & Winarti 2026), merge branch `plan/pembangunan-ulang` ke main.
  Jadwal pemantauan interval 5 menit siap dimatikan.

## 2026-12-12 — Golden halaman Sumber direkam ulang

- CI verifikasi gagal hanya pada golden sources setelah daftar sumber
  final diterapkan. Release sukses, APK bertanda tangan 2.079.490 byte.
- Record golden diulang, lalu CI verifikasi diulang.

## 2026-12-12 — Daftar sumber final diterapkan ke aplikasi

- Atas keputusan pemilik, 13 sumber final APA 7 masuk PakarContent:
  ACS, Globocan/IARC, Kemenkes x2, Khaerunnisa, Khayati, MedlinePlus,
  NCI, Sofa, Sugiharto, Winata & Winarti (koreksi nama), WHO, Xiong.
- Samad 2025 dan Muna 2025 dihapus (tidak terverifikasi).
- Tes ContentTest diperbarui 8 menjadi 13 referensi.
- Catatan: Winata & Winarti 2026 terbit Mar-Apr 2026; bila dokumen
  revisi dibuat sebelum itu, sitasi ini perlu dibahas dengan dosen.
- CI pertama perubahan ini: Record Goldens 48914942976 gagal satu tes
  `searchReferencesFiltersCaseInsensitively` yang masih mengharap
  8 referensi lama; tes diperbaiki ke 13 sumber final. Release
  48914942991 gagal resolusi plugin Kotlin Compose 2.4.21 dari
  repositori (sesaat, bukan kode). Push perbaikan memicu CI, record
  golden layar Sumber, dan release bertanda tangan ulang.
- Bukti perbaikan (697b621): Release 48915258716 sukses, APK release
  bertanda tangan 2.079.490 byte (di bawah batas 10 MB), AAB
  4.705.678 byte. Record Goldens 48915258872 sukses, golden layar
  Sumber baru ter-commit (head 9d21a73) dan diperiksa visual: kartu
  referensi APA 7 bernomor tampil rapi tanpa tumpang tindih. CI
  48915258869 gagal hanya golden `sources` lama yang memang berubah;
  push catatan ini memicu CI verifikasi ulang pada golden baru.

## 2026-12-12 — Riset mendalam sumber/referensi

- Hasil di `docs/sumber-referensi-riset.md`. Terverifikasi kuat:
  Khaerunnisa 2023, Khayati 2021, Xiong 2025, Sofa 2024, Sugiharto 2014
  (kuesioner 14 item persis kuis PAKAR).
- Winarti 2026 nyata tetapi salah nama: Winata & Winarti 2026, terbit
  Mar-Apr 2026, sah hanya bila dokumen revisi dibuat setelah itu.
- Samad 2025 dan Muna 2025 tidak terverifikasi, disarankan hapus sampai
  ada dokumen asli. Susanti dan Futriani ambigu, hapus/ganti.
- Galesha ternyata artikel Kemenkes 2022. NCI dan MedlinePlus layak.
- Modul gejala dan gaya hidup perlu ditopang WHO/NCI/ACS/Kemenkes.
  Daftar final APA 7 siap tempel ada di laporan bagian 4.
- Menunggu keputusan pemilik/dosen sebelum daftar sumber di aplikasi diubah.

## 2026-12-12 — Verifikasi akhir U0-U7 hijau penuh

- CI run 48907457429 sukses penuh pada 8c84a04 (job supabase-test dan
  build-test, termasuk verifyRoborazziDebug 35 golden). Release run
  48908333921 sukses pada head yang sama: APK release bertanda tangan
  2.078.729 byte (di bawah batas 10 MB), AAB 4.705.001 byte.
- Seluruh Fase 0-9 dan UI/UX U0-U7 selesai dan terverifikasi. Sisa
  menunggu manusia: uji APK di HP, pengajuan DJKI oleh pemilik,
  keputusan dosen, merge branch `plan/pembangunan-ulang` ke main.
  Jadwal pemantauan interval 5 menit siap dimatikan.

## 2026-12-12 — Fase U7 selesai, seluruh plan UI/UX U0-U7 tuntas

- Bukti: Release run 48903729569 sukses pada 162ae2f, APK release
  bertanda tangan 2.083.343 byte (jauh di bawah batas 10 MB), AAB
  4.717.021 byte. Record Goldens 48904358741 sukses dan golden baru
  ter-commit ke branch (head 0d289ab, total 35 render). CI 48903729706
  gagal hanya golden splash yang memang berubah (59 dari 60 tes lulus);
  Record pertama 48903729529 gagal Maven Central 429, bukan kode.
  CI verifikasi 48905175868 gagal hanya golden `quizResult` yang flaky
  lagi (komposisi Lottie async, flaky butir 14); `PakarLottie` kini
  memuat aset sinkron, Record Goldens 48906901099 merekam ulang golden
  hasil kuis dengan titik perayaan tampil penuh (head fa189b4), dan
  push catatan ini memicu CI verifikasi ulang.
- Render splash, PDF hasil halaman 1-2, beranda, hub materi, dan
  navigasi bawah diperiksa visual: splash gradasi lembut logo-ilustrasi-
  judul-tagline-tombol-footer rapi di tengah, PDF berpita gradasi merek
  dan latar token, beranda dan hub tidak berubah rusak oleh audit token.
- Inventaris plan-ui-ux.md bagian 5 tercentang semua: splash (U7),
  login/daftar/lupa password/cek email/panduan (U2), beranda dan
  navigasi (U3), hub/overview/detail/akordeon/lembar gen (U4), kuis,
  hasil Lottie, lembar jawaban, riwayat (U5), progress, profil,
  bantuan, tentang, sumber (U6), keadaan loading/kosong/error/banner/
  dialog/sheet (U2), PDF selaras token (U7). Ikon Lucide dan gambar
  Coil di semua layar (U1), satu token dan satu fondasi gerak (U0).
- Daftar uji manual HP siap dicentang pemilik (belum tercentang):
  [ ] daftar + verifikasi email + panduan sekali; [ ] login ulang tanpa
  panduan; [ ] mode pesawat saat membuka aplikasi dan saat kirim kuis;
  [ ] selesaikan 4 modul, waktu selesai tampil di dashboard; [ ] kuis
  dua kali, skor pertama jadi analisis; [ ] unduh + bagikan PDF;
  [ ] huruf sistem terbesar; [ ] gulir materi dan transisi tab halus;
  [ ] keluar lalu masuk lagi.
- Sisa murni menunggu manusia: uji APK release di HP, pengajuan hak
  cipta DJKI oleh pemilik, keputusan dosen (flaky), dan keputusan
  menggabungkan branch `plan/pembangunan-ulang` ke main. Pembangunan
  Fase 0-9 dan peningkatan UI/UX U0-U7 selesai; jadwal pemantauan
  interval 5 menit siap dimatikan atas keputusan pengguna.

## 2026-12-12 — Fase U7 splash, PDF, penyelarasan akhir dimulai

- Bukti awal: CI run 48902499893 dan Record Goldens 48902499964 hijau
  pada d484160 (verifikasi U6), APK release bertanda tangan terakhir
  2.088.052 byte.
- Splash ditulis ulang dari komponen designsystem saja: latar gradasi
  lembut token, logo, ilustrasi membesar spring, judul, tagline, tombol
  utama berikon panah, dan footer institusi masuk berurutan tanpa
  menggeser layout, bisa digulir di layar kecil, reduced-motion dihormati.
  `Button` standar terakhir di layar hilang.
- PDF hasil kuis: warna tidak lagi salinan hex, diambil langsung dari
  `PakarTokens`; latar halaman token Background dan pita gradasi merek
  di tepi atas. Isi, paginasi, dan nama berkas tidak berubah.
- Audit konsistensi: `Scaffold` standar di MainShell diganti susunan
  Column sendiri; tidak ada komponen Material standar di luar
  designsystem, tidak ada `Color(0x…)` di luar `Tokens.kt`, tidak ada
  Material Icons. Ukuran berulang (lebar isi layar/auth/hero/logo, titik
  layar lebar, lencana ikon, batang kemajuan, garis tepi) menjadi token
  baru dengan nilai sama persis. Sisa 12 nilai dp di layar adalah ukuran
  khusus satu komponen (avatar, cincin skor/progress, Lottie perayaan,
  tinggi ilustrasi/kartu pilihan, titik poin materi, titik loading, jarak
  langkah panduan), bukan nilai bersama.
- Bukti CI, render seluruh layar, dan ukuran APK release dicatat setelah
  run hijau.

## 2026-12-12 — Fase U6 progress, profil, info selesai

- Bukti: Record Goldens run 48899835664 dan Release run 48899835812
  sukses pada commit a629ba8; APK release bertanda tangan 2.088.052
  byte, jauh di bawah batas 10 MB. Golden baru ter-commit ke branch
  oleh workflow record (total 35 layar), push catatan ini memicu CI
  verifikasi ulang.
- Render progress, progress kosong, riwayat, profil, bantuan, tentang,
  dan sumber diperiksa visual: cincin 23% dan batang kemajuan, pill
  waktu selesai, avatar inisial gradasi, menu ber-lencana ikon, kartu
  bantuan, pill versi, dan kartu referensi bernomor tampil rapi tanpa
  tumpang tindih. Pill waktu selesai sempat menjepit judul modul di
  riwayat, diperbaiki ditumpuk di bawah judul sebelum golden final.
- CI verifikasi 48900503907 sempat gagal hanya golden `quizResult`
  yang flaky (bingkai Lottie, dicatat flaky butir 14); tes diperbaiki
  deterministik dan Record Goldens 48901262990 sukses. CI pada commit
  perbaikan gagal karena Maven Central 429 saat unduh Robolectric,
  bukan kode; push catatan ini memicu verifikasi ulang.
- Berikutnya: Fase U7 splash beranimasi, PDF selaras token, audit
  konsistensi akhir, render ulang seluruh layar, dan daftar uji
  manual HP.

## 2026-12-12 — Fase U6 progress, profil, info dimulai

- Bukti awal: CI run 48898507432 hijau penuh pada fb09d2f (verifikasi
  U5, kedua job sukses), APK release bertanda tangan terakhir
  2.093.966 byte.
- `ProgressScreens.kt` ditulis ulang dari komponen designsystem saja,
  tanpa Card/Button/LinearProgressIndicator standar: kartu keseluruhan
  pastel dengan cincin dan batang spring serta persen berjalan, kartu
  modul stagger dengan lencana ikon, persen berjalan, batang kemajuan,
  dan pill waktu selesai; kartu kuis dengan pill kategori; riwayat
  kartu modul/bagian stagger, pill selesai/belum, pill skor analisis
  dan kategori, keadaan kosong kuis `PakarEmptyState`.
- `ProfileScreens.kt` ditulis ulang dari komponen designsystem saja,
  tanpa Card/Button/OutlinedTextField/CircularProgressIndicator
  standar: identitas avatar gradasi inisial, email dan persetujuan
  berikon, ganti nama `PakarTextField` dengan banner error/sukses dan
  tombol utama ber-loading titik, menu kartu stagger ber-lencana ikon,
  keluar tombol sekunder. Bantuan kartu tanya-jawab stagger, tentang
  kartu pastel berlencana pita dan pill versi, sumber pencarian pill
  `PakarSearchField`, kartu referensi bernomor stagger, keadaan kosong
  pencarian, dan kartu Sumber & catatan.
- Isi, teks, validasi, data, dan alur tidak berubah. Bukti CI, golden
  progress/riwayat/profil/bantuan/tentang/sumber, dan ukuran APK
  release dicatat setelah run hijau.

## 2026-12-12 — Fase U5 kuis dan hasil selesai

- Bukti: Record Goldens run 48896990857 dan 48897860458 serta Release
  run 48896990940 sukses; APK release bertanda tangan 2.093.966 byte
  (Lottie kini terpakai), jauh di bawah batas 10 MB. CI run 48896990942
  gagal hanya pada 6 tes golden kuis yang memang berubah/baru; golden
  baru sudah direkam dan ter-commit ke branch (total 35 layar), push
  catatan ini memicu CI verifikasi ulang. Tes alur kuis penuh
  (peringatan kosong, 14 jawaban terkirim, error kirim mempertahankan
  jawaban) hijau, jadi perilaku kuis tidak berubah.
- Render kuis, kuis terjawab, hasil, lembar jawaban, riwayat, dan
  riwayat kosong diperiksa visual: indikator nomor, kartu Benar terpilih
  pastel berbingkai, Lottie titik perayaan mengelilingi pita, cincin
  78% dan persen persis 78,57%, kartu tepat/belum tepat, pill skor
  analisis tampil rapi. Label Sebelumnya sempat terpotong, diperbaiki
  padding isi tombol designsystem; judul kuis kini satu baris.
- Berikutnya: Fase U6 progress, profil, info (cincin/batang spring,
  angka berjalan, menu profil, bantuan, tentang, sumber pencarian).

## 2026-12-12 — Fase U5 kuis dan hasil dimulai

- Bukti awal: CI run 48895871672 kedua job sukses pada ab239e2
  (verifikasi U4), APK release unsigned 2.015.133 byte, bertanda tangan
  2.024.191 byte dari run 48894776199.
- `QuizScreens.kt` ditulis ulang dari komponen designsystem saja, tanpa
  Card/Button/AlertDialog/LinearProgressIndicator standar: indikator
  nomor membesar spring dan berwarna saat ini/terjawab, batang kemajuan
  gradasi, kartu pernyataan bergeser searah navigasi (AnimatedContent,
  reduced-motion pudar), kartu Benar/Salah `PakarChoiceCard` membesar
  dan berwarna saat dipilih dengan semantics selected, banner error,
  tombol sebelum/selanjutnya/selesai ber-loading titik, dialog
  peringatan kosong (chip nomor bisa diketuk), konfirmasi kirim, dan
  konfirmasi keluar memakai `PakarDialog`.
- Hasil: Lottie perayaan `res/raw/lottie_celebration.json` dibuat
  sendiri (titik pink mekar lalu menetap, tanpa lisensi pihak ketiga)
  lewat `PakarLottie.kt` berhingga sekali jalan dan menghormati
  reduced-motion, pill kategori berwarna, cincin persen spring, persen
  persis, kartu catatan pengerjaan pertama/ulangan. Lembar jawaban
  kartu pastel tepat/belum tepat stagger dengan pill jawabanmu/kunci.
  Riwayat kartu stagger, pill skor analisis dan kategori, keadaan
  kosong `PakarEmptyState`. Unduh/bagikan PDF tombol sekunder token,
  umpan balik banner info. Isi soal, kunci, alur, dan skor tidak berubah.
- Komponen dasar disesuaikan seperlunya: `PakarChoiceCard` merge
  semantics, tombol utama ikon bisa di akhir, `PakarDialog` slot isi.
- Golden baru quiz-answered dan quiz-history-empty. Bukti CI, golden,
  dan ukuran APK release dicatat setelah run hijau.

## 2026-12-12 — Fase U4 materi selesai

- Bukti: Record Goldens run 48894776222 dan Release run 48894776199
  sukses pada commit 89dad6a; APK release bertanda tangan 2.024.191 byte,
  jauh di bawah batas 10 MB. CI run 48894776160 gagal pada golden layar
  materi yang memang berubah; golden baru sudah direkam dan ter-commit
  ke branch (total 33 layar), push catatan ini memicu CI verifikasi ulang.
- Render hub, overview, detail SADARI, dan detail akordeon terbuka
  diperiksa visual: kartu modul berilustrasi, pill label, banner pastel,
  akordeon pastel chevron berputar, bilah aksi bawah tampil rapi tanpa
  tumpang tindih.
- Berikutnya: Fase U5 kuis dan hasil (kartu Benar/Salah hidup, transisi
  soal, indikator nomor, konfirmasi, hasil dengan Lottie, lembar
  jawaban, riwayat).

## 2026-12-12 — Fase U4 materi dimulai

- Bukti awal: CI run 48893150329 hijau pada aa2c3e9 (verifikasi U3),
  APK release unsigned 2.013.810 byte.
- `MaterialsScreens.kt` ditulis ulang dari komponen designsystem saja,
  tanpa Card/Button/LinearProgressIndicator standar: hub kartu modul
  berilustrasi dengan pill label, batang kemajuan spring, dan status;
  overview banner pastel ilustrasi yang sama, daftar bagian stagger,
  tombol lanjut/baca lagi; detail pill posisi, batang posisi, kartu isi
  (poin titik gradasi, langkah lencana nomor, sitasi berikon), kartu
  catatan, banner sudah dibaca, pilihan bagian lain, bilah aksi bawah
  dengan petunjuk gulir dan tombol selesai ber-loading titik.
- Akordeon gejala: kotak pastel, chevron berputar spring, isi membuka
  expand+fade, semantics keadaan terbuka/tertutup. Lembar info gen:
  kartu per gen dengan pill nama gen. Dialog selesai modul sudah
  `PakarDialog` sejak U2. Ilustrasi berlanjut hub ke overview ke detail
  memakai gambar Coil yang sama dengan `pakarImageEnter` membesar spring
  di `PakarMotion.kt` (bukan shared-element, dicatat apa adanya).
- Golden baru material-detail-accordion (akordeon pertama dibuka).
  Bukti CI, golden, dan ukuran APK release dicatat setelah run hijau.

## 2026-12-12 — Fase U3 navigasi dan beranda selesai

- Bukti: Record Goldens run 48891120697 dan Release run 48891120758
  sukses pada commit 5e444a8; APK release bertanda tangan 2.022.778 byte,
  jauh di bawah batas 10 MB. CI run 48891120691 dan verifikasi
  48892003151 gagal pada golden layar yang memang berubah dan satu
  error lint UnusedBoxWithConstraintsScope di rail; golden baru sudah
  direkam dan ter-commit ke branch (total 32 layar), rail diganti Box
  biasa, push perbaikan ini memicu CI verifikasi ulang.
- Render beranda, beranda kecil kosong, navigasi bawah, dan rail
  diperiksa visual: hero gradasi, cincin 17% dan batang kemajuan, kartu
  modul tuntas hijau, pill Materi pastel dengan label menebal tampil rapi
  tanpa tumpang tindih.
- Berikutnya: Fase U4 materi (hub, overview, detail, akordeon, lembar
  gen, dialog selesai modul, ilustrasi berlanjut hub ke detail).

## 2026-12-12 — Fase U3 navigasi dan beranda dimulai

- Bukti awal: CI run 48889934567 hijau pada 57f72ad (verifikasi U2),
  APK release unsigned 2.017.278 byte.
- `PakarBottomBar.kt`: navigasi bawah pill pastel meluncur spring, ikon
  aktif naik dan membesar, label aktif menebal; rail layar lebar pill
  vertikal yang sama. Layar detail meredupkan pill tab asal. Mengganti
  NavigationBar/NavigationRail standar. Transisi antar tab geser+pudar
  searah urutan tab, reduced-motion pudar singkat.
- `PakarProgress.kt`: batang gradasi dan cincin canvas terisi spring,
  persen berjalan naik, semantics progress. Beranda hidup: sapaan dengan
  lencana pita, hero gradasi tombol putih, kartu kemajuan cincin+batang,
  kartu modul/kuis/tata cara/sumber dari komponen designsystem masuk
  berurutan tanpa geser layout (`pakarStaggerEnter`). Isi dan alur tetap.
- Golden baru navigation-bottom dan navigation-rail; beranda kecil,
  biasa, lebar dirender ulang. Bukti CI, golden, dan ukuran APK release
  dicatat setelah run hijau.

## 2026-12-12 — Fase U2 komponen dasar hidup selesai

- Bukti: Record Goldens run 48888759659 dan Release run 48888759742
  sukses pada commit ac10072; APK release bertanda tangan 2.026.283 byte,
  jauh di bawah batas 10 MB. CI run 48888759754 gagal hanya pada 10 tes
  golden layar yang memang berubah/baru (login, daftar, panduan, lupa
  password, cek email, loading, error sesi, login-error, empty-state,
  login huruf besar); golden baru sudah direkam dan ter-commit ke branch
  (total 30 layar), push catatan ini memicu CI verifikasi ulang.
- Render login, daftar, panduan, loading, login-error, empty-state, cek
  email, lupa password, dan error sesi diperiksa visual: merek gradasi,
  input radius token, kartu consent pastel, indikator langkah panduan,
  shimmer loading, dan banner error tampil rapi tanpa tumpang tindih.
- Berikutnya: Fase U3 navigasi bawah pill meluncur, rail layar lebar,
  transisi tab, dan beranda hidup.

## 2026-12-12 — Fase U2 komponen dasar hidup dimulai

- Komponen designsystem baru dari token U0: `PakarButton.kt` (utama,
  sekunder, teks, ikon, kembali; skala spring saat ditekan, loading titik
  beranimasi tanpa melompat), `PakarCard.kt` (kartu, kartu pilihan
  terpilih membesar, lencana ikon, kartu info), `PakarInput.kt` (teks,
  password dengan mata berputar, pencarian, meter kekuatan segmen,
  baris persetujuan; error getar halus satu kali), `PakarTopBar.kt`
  (merek gradasi, header layar, header detail, indikator langkah),
  `PakarDialog.kt` (dialog membesar spring, lembar bawah pegangan jelas),
  `PakarStates.kt` (loading shimmer dan titik, banner, kosong/error/tidak
  ada koneksi satu susunan). Animasi loading berdenyut terbatas lalu diam
  supaya tes golden waitForIdle tidak menggantung; reduced-motion dihormati.
- Dipakai di login, daftar, lupa password, cek email, panduan, loading,
  dan error sesi; dialog keluar/selesai modul dan lembar info gen ikut
  memakai komponen baru. Isi, validasi, teks, dan alur tidak berubah.
- Golden baru login-error dan empty-state. Bukti CI, golden, dan ukuran
  APK release dicatat setelah run hijau.

## 2026-12-12 — Fase U1 ikon Lucide dan gambar Coil selesai

- Bukti: Release run 48884738687 sukses, APK release bertanda tangan
  1.998.031 byte (Coil kini benar-benar terpakai, tetap jauh di bawah
  batas 10 MB). Record Goldens run 48885482618 dan 48886249570 sukses,
  28 layar ter-render ulang dan ter-commit ke branch (head 018f892);
  render beranda, login, kuis, profil diperiksa visual: ikon Lucide
  tampil bersih, ilustrasi Coil tampil sama seperti sebelumnya.
- Tes FlowUiTest yang mengassert teks "✓ Benar" diperbarui: kartu jawaban
  kuis kini punya semantics selected dan tes mengassert keadaan terpilih.
  Label Sebelumnya/Selanjutnya dibuat satu baris setelah ikon membuatnya
  membungkus di render kuis.
- Berikutnya: Fase U2 komponen dasar hidup (tombol, kartu, input, header,
  dialog, sheet, banner, loading/kosong/error) dipakai di auth dan panduan.

## 2026-12-12 — Fase U1 ikon Lucide dan gambar Coil dimulai

- Audit awal: aplikasi ternyata belum punya ikon sama sekali (tab memakai
  huruf pertama, tombol kembali dan status memakai karakter teks, mata
  password memakai teks). U1 memasang ikon sungguhan, bukan mengganti
  Material Icons.
- 32 ikon Lucide yang dipakai (ISC, diambil dari SVG resmi
  lucide-icons/lucide lewat GitHub API) dikonversi ke vector drawable
  lokal `ic_lucide_*`; `PakarIcons.kt` satu-satunya pintu ikon, ukuran
  dan warna dari token. Terpasang di tab/rail, tombol kembali, kolom
  email/password/nama/pencarian, mata password, banner error, consent,
  cek email, tidak ada koneksi, kartu modul/kuis/bagian, akordeon, info
  gen, Benar/Salah kuis, unduh/bagikan PDF, hasil, lembar jawaban,
  riwayat, progress, menu profil, keluar, dan splash. Karakter teks
  ✓/←/‹/›/+/− sebagai ikon dihapus.
- `PakarImage.kt`: semua 7 pemakaian ilustrasi/logo kini Coil AsyncImage
  crossfade durasi token di atas latar pastel, dikecilkan sesuai ukuran
  tampil. Placeholder memakai ilustrasi itu sendiri agar tampil seketika
  dan golden Roborazzi menangkap gambar yang sama seperti di HP.
- CI run 48883947149 pada commit docs U0 gagal karena Maven Central
  membalas 429 saat unduh Robolectric, bukan karena kode; push U1 ini
  memicu CI, record golden, dan release bertanda tangan sekaligus.
  Ukuran APK release dan golden baru dicatat setelah CI hijau.

## 2026-12-12 — Fase U0 selesai terverifikasi

- CI run 48883094509 hijau penuh, Release run 48883094463 sukses.
- APK release 1.872.065 byte, jauh di bawah batas 10 MB. Lottie dan Coil
  belum terpakai di layar sehingga R8 membuangnya; ukuran nyata diukur lagi
  setelah Fase U1-U2 memakai keduanya.
- Berikutnya: Fase U1 ikon Lucide dan gambar Coil.

## 2026-12-12 — Fase U0 token dan fondasi gerak dimulai

- Interval pemantauan 5 menit diperbarui mengikuti plan-ui-ux.md U0-U7.
- `Tokens.kt`: satu sumber warna, gradasi, radius, spacing, bayangan,
  ukuran sentuh, dan durasi. `PakarColors` menjadi alias token.
- `PakarMotion.kt`: easing dan spring satu set, transisi layar maju/mundur,
  stagger masuk, umpan balik sentuh skala spring, reduced-motion dihormati.
- Dependensi Lottie Compose 6.7.1 dan Coil Compose 3.6.3 (3.7.0 menuntut compileSdk 37.1) masuk katalog
  (versi diverifikasi Maven Central). Ukuran APK release diukur di CI,
  batas di bawah 10 MB.

## 2026-12-12 — Plan peningkatan UI/UX dibuat

- Riset repo UI/UX bintang >= 10k diverifikasi GitHub API, dicatat di
  `docs/ui-ux-repos.md`: Lottie, Coil, Lucide, Material 3, compose-samples,
  referensi shadcn/Tailwind/Motion/GSAP.
- `docs/plan-ui-ux.md` dibuat dengan format sama seperti `plan.md`:
  token dan fondasi gerak, ikon dan gambar, komponen dasar, navigasi dan
  beranda, materi, kuis, progress/profil, splash/PDF/penyelarasan akhir.
- Batas ukuran APK release di bawah 10 MB. Semua komponen di inventaris
  wajib disentuh, konsisten satu token, urut teratur, normal dan smooth.
- Berikutnya: Fase U0 token dan fondasi gerak.

## 2026-12-12 — Keystore release dibuat atas perintah pengguna

- Keystore `pakar-release.jks` dibuat di luar repo: alias `pakar`, RSA 2048,
  berlaku 10.000 hari sampai 2054, DN Universitas Muhammadiyah PKU Surakarta.
  SHA-256 sertifikat `1D:94:E9:1D:5F:11:92:FE:EA:52:A0:DE:9D:16:69:34:DE:58:8D:C9:C2:F2:24:C0:D0:8F:93:2E:E5:18:37:31`.
- Empat secret GitHub Actions terisi: PAKAR_KEYSTORE_BASE64,
  PAKAR_KEYSTORE_PASSWORD, PAKAR_KEY_ALIAS, PAKAR_KEY_PASSWORD.
  Keystore dan password tidak masuk repo.
- Build release bertanda tangan terverifikasi: workflow Release run
  48880243753 sukses penuh pada commit 555ccaf (secret terbaca, APK+AAB
  ter-build dan terunggah), artifact `pakar-release-apk` 1.873.435 byte
  dan `pakar-release-aab` 4.206.717 byte. Release kedua run 48880313735
  pada commit 757b516 juga sukses. Sisa Fase 9: uji APK release di HP,
  pengajuan DJKI oleh pemilik, keputusan dosen, dan keputusan
  menggabungkan branch ke main.

## 2026-12-12 — Fase 9 persiapan rilis dan hak cipta (menunggu manusia)

- Signing release disiapkan tanpa keystore di repo: `app/build.gradle.kts`
  membaca keystore dari env secret CI, workflow `.github/workflows/release.yml`
  (dispatch manual atau penanda `[release]`) membangun APK+AAB bertanda
  tangan dan berhenti dengan pesan jelas bila secret pemilik belum diisi.
  CI run 48878164306 hijau penuh pada commit 0b3ddae membuktikan konfigurasi
  ini tidak merusak build biasa (termasuk `verifyRoborazziDebug` pertama),
  artifact release belum bertanda tangan 1.867.099 byte.
- Panduan pemilik `docs/rilis-dan-hak-cipta.md`: membuat keystore sendiri,
  empat secret GitHub, build release, uji HP, distribusi APK resmi, bahan
  DJKI, dan langkah setelah rilis.
- PDF contoh ciptaan dibuat: cover, deskripsi, fitur, 12 screenshot layar
  kunci dari golden resmi, manual singkat, potongan awal-akhir program
  utama dan skema Supabase (12 halaman). Nama pencipta dan institusi masih
  placeholder untuk diisi pemilik. Berkas di dokumen goal
  `contoh-ciptaan-pakar.pdf`, tidak di-commit ke repo publik.
- Sisa Fase 9 murni menunggu manusia: keystore + secret pemilik, uji APK
  release di HP dan centang daftar uji manual Fase 8, pengajuan DJKI oleh
  pemilik, keputusan dosen (flaky), dan keputusan menggabungkan branch ke
  main. Tidak ada lagi pekerjaan pembangunan yang bisa dikerjakan tanpa
  hal-hal itu; jadwal pemantauan 5 menit siap dimatikan atas keputusan
  pengguna.

## 2026-12-12 — Fase 8 pengujian dan pengerasan

- Sesi kedaluwarsa di tengah pemakaian ditangani: panggilan server yang
  ditolak 401 (token akses habis) ditukar refresh token sekali lalu diulang
  otomatis (`withFreshSession` di MainShell: muat data, tandai selesai,
  kirim kuis, ganti nama). Permintaan 401 belum diproses server sehingga
  pengulangan tidak menggandakan data. Refresh token yang juga ditolak
  mengembalikan pasien ke layar masuk dengan pesan jelas dan sesi lokal
  dibersihkan. Kegagalan jaringan tidak diulang otomatis (hasil kiriman
  tidak diketahui); jawaban kuis tetap terpilih di layar untuk kirim ulang
  manual, dan pengerjaan pertama tetap skor analisis bila kiriman pertama
  ternyata sampai.
- Tes baru: `HardeningTest` (klasifikasi sesi kedaluwarsa vs 403 vs jaringan
  vs password salah, pesan error tidak membocorkan kode server, data kosong
  = 0% jujur), `FlowUiTest` (alur masuk, kuis: peringatan soal kosong lalu
  14 jawaban terkirim, error kirim mempertahankan jawaban),
  `ResponsiveScreenshotTest` (beranda layar kecil 320dp data kosong,
  beranda lebar 900dp, login huruf sistem 1,5x, progress kosong).
- CI kini juga `assembleRelease` dan `verifyRoborazziDebug`: minify+shrink
  R8 teruji, golden terverifikasi setiap push, bukan hanya direkam.
  Bukti: CI run 48877049805 hijau penuh pada commit f889566, artifact
  `pakar-debug-apk` 13.220.398 byte dan `pakar-release-unsigned-apk`
  1.867.099 byte; golden responsif direkam run 48877049739.
- Sudah terpasang sejak fase sebelumnya dan diaudit ulang run ini:
  `allowBackup=false`, tidak ada log data pribadi (tidak ada logging sama
  sekali di kode aplikasi), pesan error ramah tanpa teks mentah server,
  layar tanpa koneksi dengan tombol coba lagi.
- Daftar uji manual di HP (menunggu perangkat/pemilik, belum tercentang):
  [ ] daftar + verifikasi email + panduan sekali; [ ] login ulang tanpa
  panduan; [ ] mode pesawat saat membuka aplikasi dan saat kirim kuis;
  [ ] selesaikan 4 modul, waktu selesai tampil di dashboard; [ ] kuis dua
  kali, skor pertama jadi analisis; [ ] unduh + bagikan PDF; [ ] huruf
  sistem terbesar; [ ] keluar lalu masuk lagi.
- Berikutnya: Fase 9 rilis dan hak cipta (workflow signing secret, panduan
  keystore pemilik, bahan PDF contoh ciptaan). Sisa yang murni manusia:
  keystore release pemilik, uji HP, pengajuan DJKI, keputusan dosen.

## 2026-12-12 — Fase 6 PDF hasil kuis, Fase 7 rekap pemilik

- PDF hasil kuis A4 (`QuizPdf`, PdfDocument bawaan Android): peserta,
  tanggal, skor/kategori resmi server, penanda pengerjaan pertama vs
  ulangan, lembar 14 jawaban + kunci + pembahasan, disclaimer bukan
  diagnosis, footer nomor halaman. Nama panjang dibungkus utuh, kata
  tunggal sangat panjang dipecah; blok per pernyataan tidak terbelah
  halaman.
- Tombol Unduh PDF dan Bagikan PDF di layar hasil dan lembar jawaban.
  Simpan ke Downloads publik: Android 10+ MediaStore tanpa izin,
  Android 9 ke bawah izin penyimpanan diminta dulu. Nama berkas
  deterministik per pengerjaan (tanggal + potongan id, tanpa nama
  peserta); unduh ulang menimpa berkas lama, tidak menumpuk salinan.
  Bagikan lewat FileProvider dari cache aplikasi.
- Bukti: CI run 48875028034 hijau penuh pada commit ca146fe (Supabase,
  build debug, tes unit termasuk QuizPdfTest, lint), artifact
  `pakar-debug-apk` 13.214.362 byte. Render visual dua halaman untuk
  nama 108 huruf direkam run 48875028115 (`pdf-hasil-1.png`,
  `pdf-hasil-2.png`, ter-commit 57ae065) dan diperiksa: rapi, nama
  utuh, 14 pernyataan lengkap. Run 48874312753 sempat gagal resolusi
  plugin Kotlin 2.4.21 dari Maven; ulangan run 48874510719 pada commit
  yang sama hijau, jadi kegagalan sesaat di sisi repositori.
- Fase 7: rekap ditambah query 7 jawaban per item pengerjaan pertama
  (14 kolom jawaban + tepat) dan query 8 ringkasan per item (persen
  menjawab tepat) untuk tabel skripsi. Panduan pemilik di
  `supabase/README.md` dilengkapi langkah dashboard urut, ekspor CSV
  per query, penetapan admin, menjaga project gratis tidak tertidur,
  memeriksa pasien contoh, dan penghapusan data pasien atas permintaan.
  Verifikasi dashboard live dengan akun uji baru belum dilakukan di run
  ini (tidak ada akses dashboard/akun uji); langkah pemeriksaannya
  tertulis di panduan untuk pemilik/penguji.
- Berikutnya: Fase 8 pengujian dan pengerasan (release minify teruji,
  keadaan jaringan/login kedaluwarsa/data kosong, layar kecil-lebar,
  huruf besar), lalu Fase 9 bahan rilis dan hak cipta.

## 2026-12-12 — Fase 5 progress, riwayat, profil, info

- Progress jujur dari data server: persen keseluruhan bagian (17) dan modul
  tuntas (4), per modul persen + waktu selesai modul (waktu bagian terakhir,
  hanya bila seluruh bagian selesai), status kuis pengerjaan pertama, jalan
  ke riwayat dan ke modul. MainShell kini memegang baris progress penuh
  termasuk `completed_at`, bukan hanya set selesai.
- Riwayat belajar: status materi per modul dan per bagian dengan tanggal
  selesai, daftar pengerjaan kuis (pengerjaan pertama ditandai skor analisis)
  yang membuka lembar jawaban dan kembali ke riwayat. Unduh PDF menyusul
  Fase 6.
- Profil: identitas, email, waktu persetujuan, ganti nama tersimpan langsung
  ke Supabase (`ProfileRepository`, hanya `full_name`; role/consent dijaga
  trigger server) dengan validasi dan umpan balik simpan, menu Riwayat,
  Tata Cara, Bantuan (7 tanya-jawab), Tentang (disclaimer + versi dari
  package), Sumber (8 referensi revisi dengan pencarian), keluar konfirmasi.
  Nama baru langsung dipakai sapaan beranda dan hasil kuis.
- CI run 48872874553 hijau penuh pada commit f367bc7 (Supabase migration+
  RLS+seed+rekap, build debug, tes unit termasuk ProfileProgressTest, lint),
  artifact `pakar-debug-apk` 13.192.362 byte. Run 48872269926 sempat gagal
  kompilasi tes lama (trailing lambda GuideScreen terikat parameter baru);
  diperbaiki urutan parameternya. Golden progress/riwayat/profil/sumber
  direkam run 48873735748.
- Berikutnya: Fase 6 PDF hasil kuis A4, simpan ke Downloads, bagikan.

## 2026-12-12 — Fase 4 kuis 14 pernyataan

- 14 pernyataan persis tabel kuesioner dokumen revisi (Sugiharto 2014),
  kunci Salah hanya item 2, 9, 12 — sama dengan trigger server; pembahasan
  singkat per item dari materi. Skor lokal meniru rumus/kategori server
  (Baik ≥76, Cukup ≥56) hanya untuk pratinjau/tes; skor resmi dari server.
- Layar kuis: indikator nomor 1–14 bisa diketuk (saat ini/terjawab/kosong),
  kartu pernyataan, Benar/Salah, Sebelumnya/Selanjutnya/Selesai, peringatan
  soal kosong dengan nomor yang bisa diketuk, konfirmasi kirim, konfirmasi
  keluar di tengah pengerjaan (jawaban belum tersimpan hilang).
- Submit langsung ke Supabase (`QuizRepository`, tambah-saja, skor dihitung
  ulang trigger). Hasil: kategori, persen, benar/salah, peserta, waktu
  server, penanda pengerjaan pertama = skor analisis vs ulangan belajar.
  Lembar jawaban berisi jawabanmu, kunci, tepat/belum, pembahasan.
  Riwayat pengerjaan dari tab Progress; kartu kuis beranda menampilkan
  status/skor pertama dan membuka kuis (bisa kapan saja, berulang).
- CI run 48870123291 hijau penuh pada commit 032b7a4 (Supabase migration+
  RLS+seed+rekap termasuk skor server, build debug, tes unit termasuk
  QuizTest, lint), artifact `pakar-debug-apk` 13.128.128 byte. Golden
  kuis/hasil/lembar jawaban/riwayat terekam run 48870123621 dan ter-commit
  (head 4378c54). Golden Fase 3 juga sudah ter-commit sebelumnya.
- Berikutnya: Fase 5 progress, riwayat, profil, info (ganti nama, bantuan,
  tentang, sumber dengan pencarian).

## 2026-12-12 — Fase 3 materi, beranda, progress Supabase

- `PakarContent` dari dokumen revisi: 4 modul, 17 bagian (3/5/5/4),
  akordeon tanda-gejala, lembar info gen BRCA1/BRCA2/TP53, sitasi per
  bagian, 8 referensi, teks Sumber & catatan versi revisi di beranda.
  Ilustrasi lama WebP dipakai apa adanya; beberapa gambar dipakai ulang
  lintas bagian karena stok lama terbatas (flaky butir 9).
- Beranda penuh: sapaan nama, hero, Mulai/Lanjut Belajar ke bagian belum
  selesai pertama, kartu kemajuan bagian+modul yang jujur, daftar modul
  dan kartu kuis (kuis dibuka Fase 4), ringkasan tata cara 4 langkah,
  Sumber & catatan, footer logo institusi. Tab Beranda/Materi/Progress/
  Profil, layar lebar memakai navigation rail.
- Hub materi, overview modul, detail bagian: gulir sampai bawah untuk
  menandai selesai, pilihan bagian lain, banner sudah dibaca, dialog
  "Materi sudah selesai dibaca" saat modul tuntas.
- Progress langsung ke Supabase (`ProgressRepository`, upsert idempoten,
  waktu selesai dari trigger server). Klien REST bersama diekstrak ke
  `SupabaseHttp`. Migration `20261212033000_option_ids.sql` mengunci
  17 pasangan (module_id, option_id) sama persis dengan aplikasi;
  rekap per modul kini menghitung ketuntasan dan waktu selesai modul.
- CI run 48867842583 hijau penuh pada commit d1b2de0 (Supabase migration+
  RLS+seed+rekap, build debug, tes unit termasuk ContentTest, lint),
  artifact `pakar-debug-apk` 13.041.694 byte.
- Catatan: migration option_id belum diterapkan ke project Supabase live
  pada run ini (akses dashboard/CLI tidak tersedia di run); progress
  tetap berjalan di skema Fase 1, constraint menyusul saat akses pemilik
  tersedia. Golden beranda/hub/overview/detail direkam menyusul commit ini.
- Berikutnya: Fase 4 kuis 14 pernyataan, hasil, lembar jawaban, riwayat.

## 2026-12-12 — Fase 2 auth, consent, gerbang sesi

- Klien Supabase diputuskan REST langsung (Auth + PostgREST, HttpURLConnection
  + org.json), bukan supabase-kt: tanpa dependensi berat, akses dibatasi RLS.
  Menjawab flaky butir 7.
- Layar masuk, daftar + consent, lupa password, periksa email, panduan
  4 langkah sekali setelah daftar, beranda sementara, keluar dengan
  konfirmasi. Validasi per field, indikator kekuatan password, tombol
  lihat/sembunyi password, pesan error ramah Bahasa Indonesia (pesan mentah
  server tidak diteruskan).
- Gerbang sesi: splash -> periksa sesi tersimpan (refresh token) -> panduan
  bila `onboarding_completed` false, selain itu beranda. Login ulang tidak
  memunculkan panduan. Tanpa koneksi tampil layar coba lagi, token tidak
  dibuang saat jaringan putus.
- Pengaturan Auth project terverifikasi live: email aktif, Google mati,
  `mailer_autoconfirm=false` sehingga daftar wajib verifikasi email dulu;
  aplikasi menampilkan layar periksa email. Keputusan mematikan konfirmasi
  email ada di pemilik, dicatat di flaky.
- CI run 48865115254 hijau penuh pada commit 45616e6 (Supabase + build/tes
  unit/lint), artifact `pakar-debug-apk` 12.907.757 byte. Golden login,
  daftar, panduan terekam run 48865115249.
- Berikutnya: Fase 3 materi (PakarContent dari revisi, beranda, hub, detail,
  progress ke Supabase).

## 2026-12-12 — Fase 1 Supabase diterapkan dan teruji

- Project Supabase `pakar-muse` (region ap-northeast-1/Tokyo, Postgres 17,
  status ACTIVE_HEALTHY) diberikan pengguna dengan akses CLI penuh.
- Migration `supabase/migrations/20261212024800_init_pakar.sql` diterapkan ke
  project: tabel profiles, learning_progress, quiz_attempts, view
  quiz_first_attempts, RLS aktif di semua tabel, 8 policy pasien/admin.
- Teruji langsung di database: profil otomatis tercipta saat akun dibuat
  lengkap dengan consent; pasien hanya melihat profilnya sendiri; skor palsu
  dari klien dikoreksi server (klaim 0/Kurang menjadi 11/14 = 78,57 Baik
  untuk jawaban semua Benar). Data uji dibersihkan setelahnya.
- Query rekap di `supabase/queries/rekap.sql`: daftar pasien dengan waktu
  selesai modul dan skor pengerjaan pertama, distribusi kategori, pasien
  belum mengerjakan kuis.
- Publishable key Supabase masuk `SupabaseConfig.kt` (aman, dibatasi RLS).
  Service role/secret key tidak masuk aplikasi atau repo.
- Golden splash terekam lewat CI run 48861831139 dan ter-commit ke branch.
- Tes regresi RLS/skor kini permanen di CI (`supabase/tests/`, job
  `supabase-test` Postgres 16): isolasi pasien, admin membaca semua, anon
  ditolak, role tidak bisa dinaikkan sendiri, kuis tidak bisa diubah/dihapus,
  batas kategori, seed contoh idempoten, rekap berjalan. CI run 48862994456
  hijau penuh (job Supabase + build/tes/lint Android) pada commit 42ce6c6.
  Panduan pemilik di `supabase/README.md`.
- Berikutnya: Fase 2 auth email+password, consent, gerbang sesi.

## 2026-12-12 — Fase 0 fondasi selesai, CI hijau

- Fondasi Android di branch `plan/pembangunan-ulang`: package
  `id.ac.umpku.pakar`, AGP 9.3.3, Kotlin 2.4.21, Compose BOM 2026.09.00,
  compileSdk 37, minSdk 24, targetSdk 36, Gradle 9.5.1, JVM 17.
- Tema pink dan tipografi Poppins/Inter, layar splash, 12 ilustrasi WebP
  kualitas 80, ikon launcher lama, `allowBackup=false`, minify+shrink release.
- CI repo pakar saja: `.github/workflows/ci.yml` (build debug, tes unit, lint)
  dan `record-goldens.yml` (Roborazzi). Run CI 48861170085 sukses penuh,
  artifact `pakar-debug-apk` 12.807.207 byte (debug, belum minify).
- Pemantauan dan kelanjutan plan setiap 5 menit aktif atas perintah pengguna.
- Berikutnya: rekam golden splash, lalu Fase 1 Supabase (migration, RLS, rekap).

## 2026-12-12 — Render golden lewat CI

- Golden Compose dirender memakai Roborazzi di GitHub Actions, bukan di sandbox
  yang tidak bisa Gradle. Mode record merekam golden sebagai artifact, mode
  verify membandingkan di CI. Sudah dicatat di `plan.md` bagian stack dan Fase 8.

## 2026-12-12 — Ilustrasi diuji konversi WebP

- Source lama tidak memuat gambar berbentuk link: tidak ada URL gambar, tidak ada
  Coil/AsyncImage. Semua 12 gambar lokal di `res/drawable` (5,4 MB).
- Konversi lokal dengan PIL ke WebP kualitas 80, tanpa converter online:
  total 5.460 KB menjadi 392 KB (93% lebih kecil). Hasil uji di `/tmp/webp-test`,
  konversi final dilakukan saat Fase 0/3 memasukkan aset ke proyek baru.

## 2026-12-12 — Branch pengerjaan ditetapkan

- Seluruh pembangunan sampai selesai dikerjakan di branch
  `plan/pembangunan-ulang`. Tidak ada branch per fase, tidak push ke main.
  Penggabungan ke main menunggu keputusan pemilik repo.

## 2026-12-12 — Keputusan produk dicatat ke plan

- Aplikasi online only, tanpa mode offline dan tanpa antrean sinkronisasi.
  Room dikeluarkan dari rencana.
- Login hanya email + password. Google Sign-In dan username dicoret.
- Kuis bisa dikerjakan kapan saja dan berulang kali; analisis penelitian memakai
  skor pengerjaan pertama setiap pasien, rekap disesuaikan.
- Data yang dikumpulkan hanya nama, email, waktu selesai modul, jawaban dan
  skor kuis. Skema dan layar daftar disesuaikan, username dihapus.
- `plan.md` dan `flaky.md` diperbarui; keraguan yang terjawab dipindah ke bagian
  "Sudah diputuskan" di `flaky.md`.

## 2026-12-12 — Plan dibuat

- Membaca seluruh source PAKAR lama secara bertahap dan menulis analisis kritis
  `info.md`, `uiux.md`, `backend.md`, `wrong.md` (44 temuan), `flaky.md`
  (27 ketidakpastian) di branch `analisis/source-lama`.
- Membuat repo publik `seseegy/pakar` dengan README, PROJECT.md, dan folder docs.
  Aturan ditetapkan: tidak push langsung ke main, selalu branch baru.
- Menyusun `docs/plan.md`: struktur proyek masa depan, panduan backend Supabase,
  panduan UI/UX/desain/layout, dan rencana pengerjaan Fase 0 sampai Fase 9.
- Membuat `docs/sofar.md` dan `docs/flaky.md` sebagai catatan hidup pengerjaan.
- Keputusan yang sudah diambil: bangun dari nol, server Supabase, ilustrasi lama
  dipakai apa adanya, hak cipta diajukan sendiri oleh pemilik, tugas pembangunan
  di sisi kita.
- Belum dikerjakan: seluruh Fase 0–9. Langkah berikutnya Fase 0 fondasi proyek,
  menunggu perintah mulai.
