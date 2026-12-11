# flaky.md — Yang masih membingungkan atau meragukan

Catatan hidup selama pembangunan ulang. Setiap keraguan dicatat di sini lalu
dilewati memakai keputusan bawaan `plan.md`, supaya pengerjaan tidak macet.
Bila jawaban datang dari Udin, pemilik, atau dosen, coret butirnya dan catat
keputusannya di `sofar.md`.

## Menunggu jawaban orang

1. Akun Supabase dibuat atas email siapa, dan siapa saja yang boleh memegang akses
   dashboard pemilik? Bawaan plan: akun pemilik, akses hanya pemilik.
2. Hak cipta mandiri atau lewat Sentra KI/LPPM kampus, pemegang hak atas nama
   siapa? Bawaan plan: mandiri atas nama pemilik, bahan disiapkan di Fase 9.
3. Data pasien apa persisnya yang wajib dilihat pemilik menurut dosen? Bawaan plan:
   nama, username, progress per bagian, hasil dan jawaban kuis, waktu pengerjaan.
4. Kuis ini pre-test, post-test, atau keduanya? Kunci jawaban boleh tampil setelah
   submit? Ulangan kuis diperbolehkan dan pengerjaan mana yang dihitung?
   Bawaan plan: semua pengerjaan tercatat dengan waktu server, hasil dan
   pembahasan tampil, rekap memakai pengerjaan terakhir kecuali diminta lain.
5. Referensi yang sah 8 dari dokumen revisi atau 13 dari aplikasi lama, termasuk
   sitasi tambahan Susanti, Galesha, Futriani, NCI, MedlinePlus?
   Bawaan plan: ikuti dokumen revisi, 8 referensi.
6. Apakah sudah ada pasien sungguhan di aplikasi lama yang datanya harus
   diselamatkan sebelum pindah? Bawaan plan: anggap belum, mulai bersih.
7. Fitur bagikan file APK masih diperlukan? Bawaan plan: tidak di rilis pertama,
   distribusi memakai build release resmi.
8. Login Google diperlukan, atau email + password cukup? Bawaan plan: email +
   password dulu.

## Keraguan teknis yang dilewati dengan keputusan bawaan

9. Klien Supabase Kotlin resmi atau REST langsung? Diputuskan di Fase 0/1 dari
   hasil uji build, dicatat alasannya di `sofar.md`.
10. Set versi AGP/Kotlin/Compose yang seimbang untuk CI saat ini. Dipilih saat
    fondasi, dikunci di katalog versi, tidak diganti di tengah jalan tanpa alasan.
11. Ilustrasi lama yang dipakai ulang lintas topik. Dipakai apa adanya sesuai
    perintah, pemetaan dibenahi sebisa mungkin tanpa gambar baru.
12. Font Poppins/Inter bobot asli dari mana. Bila tidak tersedia, pakai satu
    keluarga font utuh daripada sintesis bobot.
13. Hapus akun dan data pasien: jalur permintaan ke pemilik dulu, fungsi mandiri
    menyusul bila etik/dosen meminta.
14. Paket gratis Supabase tertidur setelah sekitar 7 hari tanpa aktivitas.
    Diingatkan saat serah terima Fase 7, bukan penghalang pembangunan.
