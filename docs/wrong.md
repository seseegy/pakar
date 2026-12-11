# wrong.md — Yang salah dan kurang benar di PAKAR versi sebelumnya

Temuan kritis dari membaca seluruh source dan membandingkannya dengan dokumen
revisi materi. Diurutkan dari yang paling berdampak untuk skripsi. Setiap butir:
apa yang terjadi, kenapa salah, dan apa akibatnya.

## A. Salah secara kebutuhan penelitian

1. **Data akun lokal tidak pernah sampai ke pemilik.** Setiap penulisan bercabang:
   Google ke Firestore, lokal ke Room saja. Pasien yang daftar dengan
   username/password tidak terlihat oleh peneliti sama sekali. Ini kegagalan
   langsung terhadap syarat dosen soal server.
2. **Tidak ada jalan resmi melihat semua pasien.** Rules melarang `list` koleksi
   users untuk siapa pun dan tidak mengenal admin. Dashboard klien biasa mustahil;
   satu-satunya jalan adalah konsol Firebase milik pemilik project, yang bukan
   pacar Udin.
3. **Project Firebase bukan milik pemilik aplikasi.** Project AI Studio
   `gen-lang-client-0443375992` dengan database bernama khusus. Data penelitian
   pasien berada di akun pihak lain, tanpa kepastian akses, retensi, dan penghapusan.
4. **Kunci jawaban dibuka dan kuis bisa diulang tanpa batas.** Setelah submit,
   lembar jawaban menampilkan kunci, PDF juga memuat kunci, dan tombol ulangi
   selalu tersedia. Untuk alat ukur pengetahuan penelitian, ini mengotori
   pengukuran berikutnya kecuali desain penelitiannya memang menghendaki begitu.
5. **Tidak ada persetujuan penggunaan data.** Pendaftaran langsung membuat akun
   tanpa informed consent, tanpa penjelasan data apa yang dikumpulkan dan siapa
   yang melihat. Untuk data pasien dan etik penelitian, ini lubang.
6. **Identitas pasien tidak terstandar.** Pasien bisa punya dua identitas (lokal
   dan Google), username Google tidak unik, nama bebas diganti kapan saja, dan
   riwayat kuis menyimpan salinan nama/username saat pengerjaan. Rekap per pasien
   rawan dobel dan tidak konsisten.
7. **Skor bisa dipalsukan dari klien.** Skor dan kategori dihitung di aplikasi dan
   rules tidak mencocokkannya dengan jawaban. Untuk data penelitian, integritasnya
   bergantung pada kejujuran aplikasi pasien.

## B. Salah secara keamanan

8. **Atur ulang password hanya butuh username + nama lengkap.** Siapa pun yang tahu
   atau menebak dua hal itu di HP yang sama bisa mengambil alih akun lokal.
   Nama lengkap bukan rahasia.
9. **`allowBackup=true` dengan aturan backup kosong.** Database Room berisi hash
   password dan DataStore sesi ikut tercadang ke cloud dan transfer perangkat
   secara bawaan.
10. **Error handler mencatat data pribadi ke Logcat.** UID, email, status verifikasi,
    dan provider ditulis sebagai JSON. Di build yang beredar, log ini bisa dibaca
    aplikasi lain di perangkat lama atau lewat adb.
11. **Pesan error mentah diteruskan ke pengguna.** `exception.message` dari
    Firestore/Firebase tampil apa adanya, membuka detail internal dan membingungkan
    pasien.
12. **Build debug disebar sebagai produk.** Sertifikat debug, `debuggable`, tanpa
    minify, dan fitur bagikan APK memperbanyak salinannya. Tidak ada integritas
    versi: pasien bisa menjalankan salinan lama selamanya.
13. **Sesi DataStore tanpa enkripsi** dan tidak ada penguncian aplikasi, padahal
    izin biometrik ikut terbawa library ke APK tanpa fitur biometrik apa pun.

## C. Salah secara logika aplikasi

14. **Panduan muncul setiap kali masuk.** `guidePending=true` diset pada daftar,
    masuk lokal, dan masuk Google, tanpa melihat `onboardingCompleted` yang sudah
    disimpan. Pasien lama dipaksa melewati tata cara di setiap login.
15. **Selesai panduan yang gagal tetap dianggap selesai.** `completeGuide`
    memanggil `onDone` walaupun penulisan ke server gagal, jadi panduan muncul lagi
    login berikutnya tanpa penjelasan.
16. **Ganti nama memaksa onboarding selesai.** `updateProfileName` jalur Google
    selalu menulis `onboardingCompleted=true`, efek samping yang tidak berhubungan.
17. **Progress keseluruhan menghukum kemajuan sebagian.** Modul baru dihitung bila
    semua bagiannya selesai; membaca 16 dari 17 bagian tetap 0 dari 5 bila kuis
    belum dikerjakan. Angka persen tidak mencerminkan usaha pasien.
18. **"Selesai dibaca" hanya berarti tombol ditekan.** Tidak ada syarat gulir sampai
    bawah atau waktu baca minimum. Progress bisa dituntaskan dengan menekan tombol
    berurutan tanpa membaca.
19. **Tanggal terakhir dibaca tidak bisa dipercaya.** `completedAt` ditimpa setiap
    penandaan ulang, dan bila timestamp server kosong dipakai waktu sekarang,
    sehingga riwayat bisa menampilkan tanggal hari ini untuk bacaan lama.
20. **Keadaan loading ditampilkan sebagai kosong.** Saat progress/riwayat masih
    memuat, layar menerima map/list kosong: persen 0, "belum dikerjakan", dan
    riwayat kosong berkedip sebelum data asli datang.
21. **Layar error gerbang tidak punya jalan pulih.** Satu-satunya tombol adalah
    keluar. Gangguan jaringan sesaat memaksa pasien login ulang.
22. **Keluar dari kuis tanpa konfirmasi.** Back di tengah kuis langsung pergi.
    Jawaban memang tersimpan di viewmodel, tetapi masuk lagi dari beranda/progress
    meresetnya lewat `startFreshQuiz`, jadi jawaban hilang tanpa peringatan.
23. **Back dari detail materi melompat.** Pindah antar bagian memakai
    `popUpTo(overview)`, jadi back selalu ke overview, bukan ke bagian sebelumnya.
    Alur baca berurutan terasa putus.
24. **Username Google bisa bertabrakan.** Diturunkan dari email tanpa pemeriksaan
    keunikan; dua pasien bisa tampil dengan username sama di data pemilik.
25. **Upsert pengguna lokal memakai REPLACE.** Konflik usernameLower bisa menimpa
    baris pengguna lain secara diam-diam alih-alih gagal.
26. **Room tanpa migrasi dan tanpa ekspor skema.** Perubahan tabel berikutnya
    berisiko crash untuk pasien yang sudah memasang, dan tidak ada jalur uji migrasi.
27. **PDF digambar dengan asumsi tetap.** Dua halaman 7+7 soal, nama panjang
    digambar tanpa pemotongan/ellipsis, `document.close()` tidak di `finally`,
    dan setiap unduh ulang membuat salinan baru di Downloads.
28. **Bagikan APK menyalin 31 MB ke cache setiap kali** dan gagal total pada
    instalasi split bundle, padahal itu format distribusi resmi Play Store.

## D. Beda dengan dokumen revisi

29. **Tata cara tidak di beranda.** Revisi meminta tata cara penggunaan di beranda
    dengan tombol mulai belajar di bawahnya. Aplikasi menaruhnya di layar panduan
    terpisah sebelum beranda dan di menu profil; beranda tidak memuat tata cara.
30. **Daftar sumber 13, bukan 8.** Revisi memuat 8 referensi. Aplikasi memuat 13,
    menambah Futriani & Irsadi (2025), Galesha (2022), MedlinePlus (2020), National
    Cancer Institute (2024), Susanti et al. (2024). Sitasi di materi juga memakai
    nama-nama tambahan ini. Mana yang sudah divalidasi ahli menjadi tidak jelas.
31. **Referensi hanya "Penulis (Tahun)."** Tidak ada judul artikel, jurnal, atau
    tautan. Sebagai daftar pustaka skripsi ini tidak lengkap dan tidak bisa
    ditelusuri pembaca.
32. **Ilustrasi dipakai ulang lintas topik.** Gambar "kenali kondisimu" tampil di
    banner modul 2 dan bagian m1_p2, m2_p1, m2_p2, m2_p4. Gambar konsultasi tampil
    di m1_p4, m2_p6, dan seluruh modul 3. Keluhan revisi soal gambar tidak sesuai
    topik hanya teratasi sebagian. Kesesuaian potongan gambar juga belum terverifikasi
    visual.
33. **Sapaan memakai nama lengkap.** Revisi mencontohkan "Halo, user" di atas teks
    sambutan. Aplikasi menampilkan nama lengkap apa adanya, bisa sangat panjang dan
    menggeser layout beranda.
34. **Teks Sumber & catatan tidak di beranda.** Teks revisinya sudah benar dan bersih
    dari tanda [cek], tetapi hanya tampil di halaman Sumber, bukan di area beranda
    seperti konteks catatan revisi.
35. **Modul 4 jauh lebih tipis.** Setiap bagian gaya hidup hanya satu poin satu
    kalimat, sementara modul lain berpoin banyak. Ketimpangan kedalaman materi.
36. **Ada bagian tanpa sitasi.** m2_p3 Gaya hidup tidak punya sitasi, dan ringkasan
    m1_p1 mengulang poin pertamanya persis. Kecil, tetapi menunjukkan isi belum
    disunting merata.

## E. Salah secara rekayasa

37. **Package dan namespace sisa template.** `com.example` dan
    `com.aistudio.pakar.umpkuw` tidak layak untuk hak cipta, Play Store, atau
    identitas institusi, dan menggantinya memutus jalur update pasien lama.
38. **Versi dependensi tidak seimbang.** AGP 9.1.1 + Kotlin 2.4.21 dipasangkan
    Compose BOM 2024.09.00. Toolchain termuda, UI tertua.
39. **Material Icons Extended tanpa minify** menggemukkan APK 31 MB untuk belasan
    ikon. Ilustrasi JPG 400–650 KB per file di drawable tanpa densitas juga besar.
40. **Satu file font untuk semua bobot.** Poppins dan Inter tebal adalah sintesis;
    hasil render judul tidak sebersih font aslinya. File poppins 16 KB juga
    mencurigakan kecil untuk font utuh.
41. **Kode mati dan sisa template.** `attemptAutoSignIn` tidak pernah dipanggil,
    deklarasi kemampuan Gemini tanpa pemakaian, Secrets plugin tanpa secret,
    katalog dependensi penuh library terkomentar, colors.xml ungu/teal, README
    AI Studio, `public/assets`, folder `.aistudio`.
42. **Teks hardcoded dan sapaan campur kamu/Anda.** Lokalisasi dan penyuntingan
    bahasa harus menyentuh semua composable.
43. **Tidak ada CI dan tes perilaku.** Hanya tes isi dan tes rules. Repository,
    viewmodel, navigasi, dan PDF tidak teruji; regresi tidak akan ketahuan.
44. **Komentar "4 mandatory action buttons"** di hasil kuis menunjukkan kebutuhan
    yang tidak terdokumentasi di mana pun selain komentar itu.
