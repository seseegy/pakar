# backend.md — Backend dan data PAKAR versi sebelumnya

Tidak ada server yang ditulis sendiri. "Backend" aplikasi lama adalah gabungan
database lokal di HP, Firebase Auth, dan Cloud Firestore di project AI Studio.
Dokumen ini memetakan seluruhnya apa adanya.

## 1. Peta arsitektur

```
UI Compose
  -> AuthViewModel / UserSessionViewModel
    -> PakarRepository            (semua operasi bercabang LOCAL vs GOOGLE)
      |- Room (pakar_education_db)        akun lokal, progress lokal, kuis lokal
      |- DataStore (pakar_session)        sesi aktif + bendera panduan
      '- FirestoreSyncRepository          profil, progress, kuis akun Google
           -> Firebase Auth (Google) + Firestore database bernama khusus
```

- Tidak ada dependency injection framework; repository dibuat manual dari Context,
  Firestore repository dibuat malas (lazy) hanya bila jalur Google disentuh.
- Isi materi dan soal statis di `PakarContent`, tidak pernah diambil dari server.
  Mengubah materi berarti merilis APK baru.
- Tidak ada Cloud Functions, tidak ada API sendiri, tidak ada webhook, tidak ada
  panel admin. Satu-satunya "logika server" adalah `firestore.rules`.

## 2. Dua jalur akun

### Akun lokal (username + password)

- Daftar: validasi nama <= 80, username 3–30 karakter `[a-zA-Z0-9_.]`, password
  >= 8, konfirmasi cocok, username unik case-insensitive di perangkat itu saja.
- Password di-hash PBKDF2WithHmacSHA256, 10.000 iterasi, salt acak 16 byte,
  kunci 256 bit, disimpan base64 di Room. Verifikasi memakai
  `MessageDigest.isEqual` (konstan waktu). Ini bagian yang benar.
- ID pengguna `local_<uuid>`. Sesi disimpan di DataStore tanpa enkripsi.
- Atur ulang password: cukup username + nama lengkap yang cocok. Tanpa email,
  tanpa OTP, tanpa bukti kepemilikan lain.
- Seluruh data akun lokal tinggal di HP: profil, progress, kuis. Ganti HP atau
  hapus aplikasi berarti data hilang. Pemilik tidak pernah melihatnya.

### Akun Google

- Credential Manager (`GetSignInWithGoogleOption`) mengambil ID token, ditukar ke
  Firebase Auth. `attemptAutoSignIn` untuk masuk otomatis ada tetapi tidak pernah
  dipanggil.
- Setelah masuk, `ensureGoogleUserProfile` membuat dokumen profil bila belum ada:
  nama dari akun Google, username diturunkan dari email dan dibersihkan, tanpa
  pemeriksaan keunikan antar pengguna.
- Sesi aplikasi tetap dicatat di DataStore; gerbang sesi mencocokkan UID tersimpan
  dengan `Firebase.auth.currentUser`. Bila tidak cocok, dianggap belum masuk.
- Keluar: bersihkan Credential Manager, sign out Firebase, hapus sesi DataStore,
  dibungkus `NonCancellable`.

## 3. Skema lokal (Room, versi 1, tanpa migrasi)

`local_users`: userId (PK), fullName, username, usernameLower (unik), passwordHash,
passwordSalt, authProvider, onboardingCompleted, createdAtMillis.

`learning_progress`: PK gabungan (userId, optionId), moduleId, completed,
completedAtMillis.

`quiz_attempts`: attemptId (PK), userId, fullName, username, correctCount,
wrongCount, scorePercent, category, answersCsv ("1,0,1,..."), completedAtMillis.

DAO sederhana: cari pengguna, upsert, update nama/password/onboarding, Flow
progress dan kuis terurut menurun. `exportSchema=false`, tidak ada
`fallbackToDestructiveMigration`, tidak ada definisi migrasi. Perubahan skema di
versi berikutnya akan membuat aplikasi lama crash saat membuka database kecuali
migrasi ditulis.

DataStore `pakar_session`: active_user_id, active_auth_provider,
guide_pending_for_session.

## 4. Skema Firestore

Project `gen-lang-client-0443375992` (milik AI Studio), database bernama
`ai-studio-android-pakar-7654016f-1142-4f03-aa1e-67c37f76f66f`, bukan database
default. ID database dibaca dari string resource `firestore_database_id`.

```
users/{uid}
  userId, fullName, username, authProvider="GOOGLE",
  onboardingCompleted, createdAt, updatedAt        (server timestamp)
  learning_progress/{optionId}
    userId, moduleId 1-4, optionId, completed, completedAt, updatedAt
  quiz_attempts/{quiz_<millis>_<8 hex>}
    userId, fullName, username, correctCount, wrongCount, scorePercent,
    category, answers [14 x 0/1], completedAtMillis, createdAt
```

- Baca memakai listener `snapshots()` menjadi Flow, timestamp server dibaca dengan
  perilaku ESTIMATE. Tulis memakai `set`/`update` + `await()`.
- Menandai materi selesai: baca dulu, lalu update bila ada, set bila belum.
  `completedAt` ditimpa setiap penandaan ulang.
- Skor kuis dihitung di klien dari kunci di `PakarContent`, lalu ditulis apa adanya.
- Profil Google yang belum ada di Firestore tetapi sudah login ditampilkan dari
  data akun Google sebagai cadangan.

## 5. Aturan keamanan Firestore (firestore.rules)

- Default deny untuk semua dokumen. Hanya pohon `users/{userId}` yang dibuka.
- Pemilik saja: get profil, list/get subkoleksi. `list` koleksi users dilarang
  untuk semua orang, termasuk pemilik aplikasi. Tidak ada pengecualian admin.
- Validasi ketat: daftar field persis (hasAll + hasOnly), tipe, rentang, pola
  username, authProvider hanya "GOOGLE", timestamp tidak boleh di masa depan.
- Update profil hanya boleh mengubah fullName, username, onboardingCompleted,
  updatedAt. Update progress hanya completed/completedAt/updatedAt. Hapus progress
  boleh oleh pemilik. Kuis tidak bisa diubah atau dihapus.
- Validasi kuis memeriksa jumlah benar+salah=14 dan answers berisi 14 item, tetapi
  hanya memeriksa `answers[0]` bertipe int. Skor dan kategori tidak dicocokkan
  ulang terhadap jawaban, jadi klien yang dimodifikasi bisa menulis skor palsu.
- Ada `firestore.test.js` untuk menguji rules di emulator. Tidak ada bukti rules
  ini yang benar-benar terpasang di project produksi, dan kepemilikan project
  tidak di tangan pemilik aplikasi.

## 6. Aliran data per operasi

| Operasi | Akun lokal | Akun Google |
|---|---|---|
| Daftar/masuk | Room + DataStore | Firebase Auth + dokumen profil |
| Selesai panduan | update Room | update Firestore |
| Ganti nama | update Room | update Firestore, sekaligus memaksa onboardingCompleted=true |
| Tandai materi | upsert Room | set/update Firestore |
| Submit kuis | insert Room | set dokumen Firestore |
| Baca progress/kuis | Flow Room | listener Firestore |
| Keluar | hapus sesi | hapus sesi + sign out Firebase |

Tidak ada antrean sinkronisasi, tidak ada penggabungan data lokal ke server,
tidak ada mode offline yang dirancang: akun Google mengandalkan cache bawaan
Firestore, akun lokal memang selalu offline karena tidak punya server.

## 7. Penanganan error

- Repository mengembalikan `Result`, viewmodel mengubahnya menjadi banner, toast
  snackbar, atau layar error gerbang.
- `FirestoreErrorHandler` menyusun JSON berisi pesan error, operasi, path, UID,
  email, status verifikasi email, dan daftar provider, lalu menulisnya ke Logcat
  dan mengembalikan string JSON itu. Nilai kembaliannya tidak dipakai pemanggil.
- Pesan error yang sampai ke pengguna sering berupa `exception.message` mentah.

## 8. Utilitas berkas

### PDF hasil kuis (`PdfQuizExporter`, 590 baris)

- Menggambar manual dengan `PdfDocument` dan Canvas: A4 595x842 pt, margin 36,
  2 halaman tetap, soal 1–7 dan 8–14, header logo PAKAR + logo UM PKU, info
  peserta, baris ringkasan skor, tabel No/Pernyataan/Jawaban/Kunci/Nilai, kotak
  catatan penelitian, footer nomor halaman.
- File ditulis ke `filesDir/pdf/`, disalin ke Downloads/PAKAR lewat MediaStore
  (Android 10+), dibagikan lewat FileProvider. Setiap ekspor membuat salinan baru
  di Downloads walaupun isinya sama.

### Bagikan aplikasi (`AppFileSharer`, 195 baris)

- Menyalin APK yang sedang terpasang dari `publicSourceDir` ke cache, lalu
  membagikan, menyimpan ke Downloads/PAKAR, atau menulis ke URI pilihan pengguna
  (SAF). Menolak bila terpasang sebagai split App Bundle. Di Android di bawah 10
  simpan ke Unduhan ditolak dan diarahkan ke tombol bagikan.
- `file_paths.xml` membuka `files/pdf/`, `cache/pdf/`, dan `cache/apk/` ke
  FileProvider.

## 9. Yang tidak ada di backend

- Peran admin, daftar pasien, rekap penelitian, ekspor data pemilik.
- Verifikasi email, pemulihan akun server, hapus akun/data.
- Rate limiting, AppCheck aktif, pemantauan kuota/biaya Firestore.
- Cadangan dan pemulihan data, retensi, audit akses.
- Lingkungan staging; satu project untuk semua.
- Kepastian kepemilikan project Firebase dan database bernama khusus itu.
