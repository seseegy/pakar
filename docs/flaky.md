# flaky.md — Yang masih membingungkan atau meragukan

Catatan hidup selama pembangunan ulang. Setiap keraguan dicatat di sini lalu
dilewati memakai keputusan bawaan `plan.md`, supaya pengerjaan tidak macet.
Bila jawaban datang dari Udin, pemilik, atau dosen, coret butirnya dan catat
keputusannya di `sofar.md`.

## Sudah diputuskan (2026-12-12)

- Aplikasi online only, tanpa mode offline.
- Login hanya email + password, tanpa Google dan tanpa username.
- Kuis bisa dikerjakan kapan saja dan berulang kali; analisis memakai skor
  pengerjaan pertama setiap pasien.
- Data yang dikumpulkan hanya nama, email, waktu selesai modul, jawaban dan
  skor kuis.

## Menunggu jawaban orang

1. Akun Supabase dibuat atas email siapa, dan siapa saja yang boleh memegang akses
   dashboard pemilik? Bawaan plan: akun pemilik, akses hanya pemilik.
2. Hak cipta mandiri atau lewat Sentra KI/LPPM kampus, pemegang hak atas nama
   siapa? Bawaan plan: mandiri atas nama pemilik, bahan disiapkan di Fase 9.
3. Referensi yang sah 8 dari dokumen revisi atau 13 dari aplikasi lama, termasuk
   sitasi tambahan Susanti, Galesha, Futriani, NCI, MedlinePlus?
   Bawaan plan: ikuti dokumen revisi, 8 referensi.
4. Apakah sudah ada pasien sungguhan di aplikasi lama yang datanya harus
   diselamatkan sebelum pindah? Bawaan plan: anggap belum, mulai bersih.
5. Fitur bagikan file APK masih diperlukan? Bawaan plan: tidak di rilis pertama,
   distribusi memakai build release resmi.
6. Kunci jawaban dan pembahasan boleh tampil setelah submit? Skor analisis adalah
   pengerjaan pertama, jadi tidak mengubah data analisis. Bawaan plan: tampil.

## Keraguan teknis yang dilewati dengan keputusan bawaan

7. ~~Klien Supabase Kotlin resmi atau REST langsung?~~ Diputuskan Fase 2: REST
   langsung, alasan di `sofar.md`.
8. Set versi AGP/Kotlin/Compose yang seimbang untuk CI saat ini. Dipilih saat
   fondasi, dikunci di katalog versi, tidak diganti di tengah jalan tanpa alasan.
9. Ilustrasi lama yang dipakai ulang lintas topik. Dipakai apa adanya sesuai
   perintah, pemetaan dibenahi sebisa mungkin tanpa gambar baru.
10. Font Poppins/Inter bobot asli dari mana. Bila tidak tersedia, pakai satu
    keluarga font utuh daripada sintesis bobot.
11. Hapus akun dan data pasien: jalur permintaan ke pemilik dulu, fungsi mandiri
    menyusul bila etik/dosen meminta.
12. Paket gratis Supabase tertidur setelah sekitar 7 hari tanpa aktivitas.
    Diingatkan saat serah terima Fase 7, bukan penghalang pembangunan.

13. Konfirmasi email Supabase aktif (`mailer_autoconfirm=false`, terverifikasi
    2026-12-12): pasien wajib membuka tautan email sebelum bisa masuk.
    Aplikasi sudah menangani alurnya. Bila dosen/pemilik ingin daftar langsung
    masuk tanpa verifikasi, matikan Confirm email di dashboard Auth.
    Bawaan: biarkan aktif (lebih aman).

14. Golden hasil kuis sempat flaky (CI 48900503907 dan 48905175868
    gagal hanya `quizResult`): Lottie perayaan 2 detik tidak ditunggu
    `waitForIdle` dan komposisinya dimuat async, jadi bingkai yang
    tertangkap bisa berbeda antar run. Diperbaiki dua lapis: tes
    reduced-motion + memajukan jam ke bingkai akhir, dan `PakarLottie`
    memuat aset kecilnya sinkron dari cache supaya bingkai pertama
    langsung tampil; perilaku aplikasi tidak berubah.

15. Deep link email (Fase A1): aplikasi meminta
    `redirect_to=pakar://reset-password` dan `pakar://auth-callback`,
    tetapi Supabase hanya menghormatinya bila kedua URL ada di Auth
    redirect allowlist dashboard (Authentication → URL Configuration).
    Akses dashboard tidak tersedia di run ini, jadi langkah pemilik itu
    penunggu manusia; panduan tertulis di `supabase/README.md`. Sampai
    ditambahkan, tautan email jatuh ke Site URL bawaan.

16. Golden `guide` flaky sekali (CI 48926730160 pada 693e210, hanya
    dokumen yang berubah; rerun job yang sama hijau penuh): stagger
    masuk dan gambar Coil async di GuideScreen bisa tertangkap di
    bingkai berbeda. Tes guide kini memajukan jam 2,5 detik seperti
    quizResult (butir 14) supaya golden deterministik.
