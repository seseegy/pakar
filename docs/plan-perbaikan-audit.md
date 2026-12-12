# plan-perbaikan-audit.md — Perbaikan semua temuan audit

Dasar: `docs/audit-fungsi-ui-ux-backend.md`. Perintah pemilik 2026-12-12:
perbaiki semua temuan. Format mengikuti plan.md dan plan-ui-ux.md.
Aturan sama: branch plan/pembangunan-ulang, sofar.md tiap langkah,
flaky.md bila ragu, CI repo pakar saja, APK release di bawah 10 MB,
render layar yang berubah dikirim, tanpa subagent.

## Fase A1 — Keselamatan alur pasien
- K1 deep link reset password `pakar://reset-password` dan layar
  password baru; tautan email diarahkan ke aplikasi.
- K2 tombol kirim ulang verifikasi email di layar cek email.
- K3 rememberSaveable: jawaban dan indeks kuis, tab, rute, formulir.
- P9 splash otomatis lanjut, tombol tetap ada untuk yang ingin menekan.

## Fase A2 — Keutuhan data penelitian
- P2 client_attempt_id unik kuis, server menolak duplikat, aplikasi
  memperlakukan duplikat sebagai sudah terkirim.
- P5 consent_version tersimpan saat daftar.
- P3 nama terkunci setelah kuis pertama, atau riwayat perubahan nama.
- K5 tombol selesai modul aktif setelah gulir mencapai akhir.
- K4 label fase pengerjaan kuis: pertama sebelum materi selesai penuh
  dicatat apa adanya di rekap; tidak mengubah skor analisis pertama.

## Fase A3 — Keamanan dan privasi
- P1 refresh token terenkripsi Android Keystore.
- P4 jalur hapus data dan kontak petugas di Bantuan, teks consent jelas.
- P10 perayaan hasil per kategori, skor rendah teks penyemangat.

## Fase A4 — Operasional pemilik
- P6 panduan backup CSV berkala dan akun admin di supabase/README.
- P7 pengingat menjaga proyek Supabase tetap aktif selama penelitian.
- P8 versi aplikasi tercatat dan tampil, cek versi minimum sederhana.

## Kriteria selesai tiap fase
CI hijau penuh, golden layar berubah direkam dan dikirim, APK release
bertanda tangan di bawah 10 MB, sofar.md diperbarui, migration baru
dicatat dan diterapkan live bila akses tersedia atau ditandai penunggu.
