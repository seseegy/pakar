# ui-ux-repos.md — Repo UI/UX bintang >= 10k untuk peningkatan PAKAR

Riset 2026-12-12, jumlah bintang diverifikasi langsung lewat GitHub API.
Tujuan: meningkatkan seluruh UI/UX, desain, layout, animasi, dan komponen
PAKAR, mengganti komponen yang masih standar/bawaan Material.

## Bisa dipakai langsung di Android/Compose

| Repo | Bintang | Lisensi | Dipakai untuk |
| --- | ---: | --- | --- |
| airbnb/lottie-android | 35.798 | Apache-2.0 | Animasi vektor: splash, sukses kuis, keadaan kosong, loading. Mengganti ikon statis dan spinner standar. |
| PhilJay/MPAndroidChart | 38.182 | Apache-2.0 | Grafik progress. Catatan: berbasis View dan berat, alternatifnya canvas Compose sendiri. |
| android/compose-samples | 23.603 | Apache-2.0 | Pola layout, motion, dan komponen Compose resmi Google. |
| JetBrains/compose-multiplatform | 19.529 | Apache-2.0 | Referensi komponen dan animasi Compose. |
| material-components/material-components-android | 17.505 | Apache-2.0 | Material 3 Expressive: bentuk, gerak, komponen terbaru. |
| coil-kt/coil | 11.980 | Apache-2.0 | Muat gambar dengan crossfade dan placeholder halus, mengganti Image standar. |
| lgvalle/Material-Animations | 13.525 | Apache-2.0 | Referensi transisi dan shared element. |

## Ikon pengganti Material Icons standar

| Repo | Bintang | Lisensi | Catatan |
| --- | ---: | --- | --- |
| lucide-icons/lucide | 26.441 | ISC | Garis bersih 24px, cocok untuk aplikasi kesehatan. Ambil hanya ikon yang dipakai, konversi SVG ke vector drawable. |
| feathericons/feather | 26.045 | MIT | Pendahulu Lucide, gaya sama. |
| tailwindlabs/heroicons | 23.940 | MIT | Outline dan solid, rapi. |
| tabler/tabler-icons | 23.005 | MIT | Pilihan terbanyak, gaya konsisten. |
| google/material-design-icons | 54.474 | Apache-2.0 | Ini yang standar sekarang, justru mau diganti. |

Rekomendasi: Lucide. Satu gaya, lisensi bebas, tidak terlihat seperti
aplikasi bawaan template.

## Referensi desain dan gerak (web, diterjemahkan ke Compose)

| Repo | Bintang | Diambil apanya |
| --- | ---: | --- |
| shadcn-ui/ui | 130.506 | Token desain, radius, bayangan halus, komponen bersih. |
| ant-design/ant-design | 100.546 | Kepadatan informasi, keadaan komponen lengkap. |
| mui/material-ui | 99.480 | Skala tipografi dan elevasi Material yang matang. |
| tailwindlabs/tailwindcss | 99.238 | Skala spacing, warna, dan radius yang konsisten. |
| animate-css/animate.css | 83.130 | Katalog animasi masuk yang terbukti enak dilihat. |
| motiondivision/motion | 36.293 | Fisika spring dan gesture untuk micro-interaction. |
| greensock/GSAP | 32.139 | Timing dan easing animasi berurutan (stagger). |
| pmndrs/react-spring | 29.381 | Spring alami untuk kartu dan tombol. |
| radix-ui/primitives | 19.851 | Pola aksesibilitas komponen tanpa gaya. |

## Ditolak

- google/accompanist 7.860 bintang, di bawah syarat dan sebagian sudah
  deprecated karena fungsinya masuk Compose resmi.
- airbnb/epoxy 8.537 bintang, di bawah syarat dan untuk RecyclerView lama.
- afollestad/material-dialogs 19.514 bintang tetapi terakhir diperbarui
  2023, berbasis View.
- bumptech/glide 34.988 bintang, Coil lebih tepat untuk Compose.
- mrdoob/three.js 120.905 bintang, tidak relevan untuk aplikasi edukasi.

## Rencana penggantian komponen standar

1. Ikon: Material Icons diganti Lucide, hanya ikon yang dipakai.
2. Gambar: Image standar diganti Coil dengan crossfade dan placeholder.
3. Animasi: Lottie untuk splash, sukses, kosong, dan loading;
   spinner standar dihapus.
4. Navigasi bawah: indikator pill meluncur dengan spring, ikon aktif
   membesar halus. Bukan NavigationBar bawaan apa adanya.
5. Tombol, kartu, input: bentuk dan bayangan mengikuti token shadcn dan
   skala Tailwind, keadaan tekan dengan skala spring kecil.
6. Progress: cincin dan batang progress beranimasi spring, angka berjalan.
7. Kuis: kartu pilihan Benar/Salah dengan animasi terpilih, transisi soal
   geser, perayaan hasil dengan Lottie.
8. Daftar: animasi masuk berurutan (stagger) ala GSAP, shimmer saat memuat
   mengganti spinner di tengah layar.
9. Dialog dan bottom sheet: sudut, pegangan, dan gerak masuk disesuaikan,
   bukan bawaan polos.
10. Transisi layar: geser dan pudar konsisten, shared element untuk
    ilustrasi modul dari hub ke detail.
11. Semua gerak menghormati reduced-motion dan tetap ringan di HP pasien.
12. Setiap layar dirender ulang golden-nya di CI dan dikirim untuk ditinjau.

Ukuran APK dijaga: Lottie dan Coil menambah sekitar 1 MB, ikon Lucide
hanya yang dipakai, target release tetap di bawah 4 MB.
