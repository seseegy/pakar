# flaky.md — Yang membingungkan dan meragukan di PAKAR versi sebelumnya

Hal-hal yang tidak bisa dipastikan dari source saja. Bukan vonis salah, melainkan
pertanyaan yang harus dijawab pemilik/dosen sebelum pembangunan ulang mengunci
keputusan. Diurutkan menurut dampaknya.

## Kepemilikan dan data

1. **Siapa pemilik project Firebase dan database bernama khusus itu?** Source hanya
   menunjuk project AI Studio. Apakah pacar Udin punya akses konsolnya, bisa
   mengekspor data pasien yang sudah terlanjur masuk, dan bisa menghapusnya?
2. **Apakah sudah ada pasien sungguhan yang memakai aplikasi ini?** Bila sudah, data
   mereka tersebar di HP masing-masing (akun lokal) dan di Firestore (akun Google).
   Perlu rencana penyelamatan data sebelum aplikasi lama ditinggalkan.
3. **Rules yang di repo, apakah yang terpasang di project?** `firestore.rules` dan
   tesnya rapi, tetapi tidak ada bukti deploy. Bila rules produksi lebih longgar,
   data pasien bisa terbuka; bila lebih ketat, aplikasi bisa gagal diam-diam.
4. **Data apa persisnya yang wajib dilihat pemilik menurut dosen?** Nama, skor,
   progress, jawaban per soal, waktu pengerjaan, atau cukup rekap? Ini menentukan
   skema Supabase dan batas privasi.
5. **Bagaimana ketentuan etiknya?** Apakah proposal sudah memuat persetujuan
   penggunaan data aplikasi, penyimpanan di server, dan hak pasien menghapus data?

## Desain penelitian

6. **Kuis ini pre-test, post-test, atau keduanya?** Aplikasi memperlakukan semua
   pengerjaan sama, membuka kunci, dan mengizinkan ulangi tanpa batas. Bila skor
   dipakai sebagai data penelitian, aturan mainnya harus ditetapkan: pengerjaan
   mana yang dihitung, apakah kunci boleh tampil, apakah ulangi diperbolehkan.
7. **Pembulatan skor mengikuti proposal atau tidak?** Aplikasi membulatkan
   benar/14 x 100 ke bilangan bulat terdekat, lalu kategori dari angka bulat itu.
   Perlu dicocokkan dengan rumus dan batas kategori di proposal.
8. **Progress 5 bagian memang definisi resminya?** Modul dihitung hanya bila tuntas
   semua bagian. Apakah itu definisi di proposal, atau tafsir pembuat aplikasi?
9. **Menandai selesai cukup dengan tombol?** Apakah penelitian menganggap bagian
   terbaca bila tombol ditekan, atau perlu bukti gulir/waktu? Ini memengaruhi
   keabsahan data progress.
10. **Identitas pasien untuk rekap memakai apa?** Nama lengkap, username, atau email
    Google? Ketiganya saat ini bisa berubah dan tidak unik.

## Isi dan validasi

11. **Referensi yang sah 8 atau 13?** Dokumen revisi memuat 8, aplikasi 13 dengan
    sitasi tambahan di materi. Mana yang divalidasi ahli dan masuk daftar pustaka
    proposal?
12. **Sitasi tanpa daftar pustaka lengkap disengaja?** Semua entri hanya
    "Penulis (Tahun)." Apakah judul dan jurnalnya ada di proposal dan aplikasi
    memang hanya menampilkan ringkasannya?
13. **Ilustrasi yang dipakai ulang itu keputusan atau kekurangan gambar?** Satu
    gambar untuk lima tempat dan gambar konsultasi untuk satu modul penuh. Apakah
    ahli materi sudah menyetujui pemetaan ini?
14. **Potongan gambar sudah benar di HP?** Keluhan revisi soal gambar kepotong hanya
    bisa dipastikan visual. Dari kode, gambar Fit rasio 16:9/4:3, tetapi rasio asli
    file gambarnya belum dicocokkan.
15. **Modul 4 yang sangat tipis memang final?** Satu kalimat per bagian terasa
    belum setara modul lain. Apakah memang begitu isi yang divalidasi?

## Produk dan distribusi

16. **Fitur bagikan file APK itu permintaan siapa?** Fitur ini besar, tidak ada di
    dokumen revisi, dan menyebarkan build debug. Apakah memang cara distribusi ke
    pasien yang dikehendaki, atau tambahan AI Studio?
17. **Panduan setiap login itu disengaja?** Bendera panduan diset di semua jalur
    masuk. Apakah memang pasien harus melihat tata cara setiap kali, atau ini sisa
    logika onboarding yang belum selesai?
18. **Login Google dan lokal dua-duanya dipertahankan?** Dua jalur ini sumber
    kerumitan dan lubang data. Untuk penelitian, satu jalur resmi jauh lebih bersih.
19. **Kemampuan Gemini di metadata untuk apa?** Dideklarasikan sebagai kemampuan
    utama, tetapi tidak ada satu pun panggilan Gemini. Rencana fitur AI, atau sisa
    template?
20. **Izin biometrik dan `attemptAutoSignIn` untuk apa?** Keduanya hadir tanpa
    fitur. Rencana kunci aplikasi dan masuk otomatis, atau sisa template?
21. **"4 mandatory action buttons" di hasil kuis wajib menurut siapa?** Komentar di
    kode menyebut empat tombol itu wajib, tanpa dokumen kebutuhan yang menyertainya.
22. **Versi dan update pasien bagaimana?** Semua pasien memegang 1.0 debug. Bila
    aplikasi final berbeda package dan sertifikat, mereka harus memasang ulang dari
    nol dan data lokal lama tidak ikut. Sudah disiapkan komunikasinya?

## Teknis yang belum terverifikasi

23. **Aplikasi ini pernah dibangun dari source ini di luar AI Studio?** Signing
    release menunjuk keystore yang tidak ada, debug menunjuk keystore di root.
    Belum terbukti source ini membangun APK yang sama dengan yang beredar.
24. **Font Poppins 16 KB itu font apa?** Terlalu kecil untuk Poppins utuh; mungkin
    subset atau variable font. Render bobotnya perlu dilihat di perangkat.
25. **Perilaku offline akun Google di lapangan bagaimana?** Mengandalkan cache
    Firestore tanpa rancangan antrean. Submit kuis saat offline, lalu aplikasi
    ditutup, apakah datanya sampai? Belum teruji.
26. **Kuota dan biaya Firestore siapa yang menanggung?** Project AI Studio punya
    batasnya sendiri. Bila kuota habis di tengah penelitian, aplikasi berhenti
    menyinkron tanpa pesan yang bisa dipahami pasien.
27. **Tanggal dan waktu pengerjaan memakai jam HP pasien.** `completedAtMillis`
    dari perangkat, bisa salah atau dimanipulasi. Untuk data penelitian, waktu
    server lebih bisa dipercaya, dan saat ini hanya `createdAt` yang dari server.
