# Cleanup akun contoh sebelum data sungguhan (R6)

Sepuluh akun pasien contoh di proyek pakar-muse wajib dihapus **sebelum**
responden pertama masuk, agar dashboard dan CSV hanya berisi data sungguhan.

- Pola akun: alias Gmail akun admin peneliti berakhiran `+pasien01` sampai
  `+pasien10`. Alamat persisnya tidak ditulis di repo publik ini; lihat
  Supabase → Authentication → Users pada proyek pakar-muse.
- Cara menghapus: Supabase → Authentication → Users → hapus kesepuluh akun
  contoh satu per satu. Menghapus akun otomatis menghapus baris `profiles`,
  `learning_progress`, dan `quiz_attempts` miliknya (on delete cascade).
- Jangan menghapus akun admin peneliti.
- Setelah cleanup: buka aplikasi sebagai admin, pastikan dashboard
  menunjukkan 0 pasien, lalu ekspor CSV dan pastikan hanya ada baris kepala.
- Kata sandi akun contoh tidak dicatat di mana pun dalam repo.
