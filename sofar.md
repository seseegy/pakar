# PAKAR — Catatan kemajuan (`sofar.md`)

Isi: apa saja yang sudah dikerjakan, sesuai urutan di `plan.md`.
Setiap kali satu langkah selesai, tambahkan entri di sini dan centang di `plan.md`.

Bentuk entri: tanggal, nomor langkah, apa yang dikerjakan, hasil, hal yang perlu
diketahui pemilik.

---

## Sebelum `plan.md` dibuat (2026-12-11)

Dikerjakan sebelum rencana ini ada. Tercatat agar tidak dikerjakan dua kali.

### Lingkungan mesin pengembang

- Java 17 (Temurin) terpasang di `/opt/jdk`.
- Android SDK terpasang di `/opt/android-sdk`: platform android-36, build-tools
  35.0.0 dan 36.0.0, platform-tools, cmdline-tools.
- Gradle 8.14.3 pernah berjalan di proyek uji kecil.
- **Lisensi Android SDK belum diterima.** Belum ada build Android yang berhasil
  di mesin ini.
- Emulator tidak bisa berjalan (tidak ada akselerasi hardware).
- `dl.google.com` terblokir di jaringan ini. Sudah diatasi dengan skrip
  `/home/rosdi/.gradle/init.d/google-maven-mirror.gradle` yang mengalihkan ke
  `redirector.gvt1.com`. Skrip ini hanya ada di mesin ini, bukan di repo.

### Supabase

- Project `hepumyvijtveebtxgexs` (nama `pakar`, region Tokyo).
- Skema database ditulis di `supabase/migrations/20261211220000_init_schema.sql`
  dan **sudah diterapkan** ke project: 3 tabel, 3 view admin, 7 policy RLS.
- Pembatas akses diuji 37 pemeriksaan di Postgres lokal, semua lulus. Juga diuji
  lewat REST sungguhan dengan akun cobaan (akun itu sudah dihapus).
- Konfirmasi email **dimatikan** lewat CLI, atas permintaan pemilik. Sudah dicek:
  hanya pengaturan itu yang berubah. Diuji dengan daftar lalu langsung masuk.
- Temuan: Supabase tidak membuat baris `profiles` otomatis saat daftar. Aplikasi
  harus membuatnya sendiri (langkah 2.4).
- Postgres 16 terpasang di mesin ini hanya untuk menguji skema (database `pakar_uji`).

### Aset

- 14 berkas gambar lama tersalin ke `app/src/main/res/drawable/` dari arsip
  `pakar.zip`: 10 ilustrasi, splash, ikon aplikasi, logo UM PKU, dan 2 berkas
  XML ikon bawaan Android Studio (`ic_launcher_background.xml`,
  `ic_launcher_foreground.xml`). Dua berkas XML itu bukan aset PAKAR dan akan
  diganti ikon dari `pakar_app_icon.jpg` (langkah 1.5).

### Dokumen

- `PROJECT.md`: ringkasan proyek, sudah memuat keputusan pemilik dan teks
  persetujuan penggunaan data (bagian 7).
- `plan.md`: dibuat dari nol sesuai permintaan pemilik.

### Keadaan git

- Repo `pakar` terhubung ke `github.com/seseegy/pakar`.
- **Belum ada yang dikomit** sejak dokumen awal. Perubahan tertunda: `PROJECT.md`,
  `plan.md`, folder `app/` (gambar), folder `supabase/`.

---

## Kemajuan per langkah

| Langkah | Status | Catatan |
|---|---|---|
| 0.1 Simpan dokumen dan skema ke git | belum | |
| 0.2 `.gitignore` dan `README.md` | belum | |
| 0.3 Lisensi Android SDK | menunggu pemilik | Lihat `flaky.md` butir 1 |
| 0.4 Build aplikasi kosong pertama | belum | Tergantung 0.3 |
| 1.1 – 1.6 Fondasi aplikasi | belum | |
| 2.1 – 2.5 Akun | belum | |
| 3.1 – 3.5 Materi | belum | |
| 4.1 – 4.4 Kuis | belum | |
| 5.1 – 5.4 Profil dan progress | belum | |
| 6.1 – 6.4 Dashboard admin | belum | |
| 7.1 – 7.4 Penyempurnaan | belum | |
| 8.1 – 8.4 Rilis dan serah terima | belum | |

---

## Log

### 2026-12-11

- Membuat `plan.md`, `sofar.md`, `flaky.md` dari nol.
- Pemilik menjawab tujuh pertanyaan perencanaan (lihat `plan.md` bagian 1):
  online saja; rancangan kuis cocok; data yang dikumpulkan cukup itu dulu;
  login cukup email dan kata sandi; pengujian lewat gambar lalu manual di HP.
