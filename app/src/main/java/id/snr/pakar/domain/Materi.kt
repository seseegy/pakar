package id.snr.pakar.domain

import androidx.annotation.DrawableRes
import id.snr.pakar.R

/**
 * Isi empat modul materi PAKAR (plan.md 3.1). Teks disalin kata per kata dari
 * docs/revisi_materi.txt dan TIDAK boleh diubah tanpa validasi ulang ahli.
 *
 * Pengolahan yang dilakukan hanya bentuk, bukan isi: spasi ganda dirapatkan, daftar yang
 * dipisah koma dipecah menjadi butir (huruf pertama butir dikapitalkan), dan kalimat yang
 * tertulis dua kali berturut-turut di modul 3 ditampilkan sekali (flaky.md butir 26).
 * MateriTest memeriksa bahwa setiap teks di berkas ini ada di dokumen sumber.
 */

/** Satu potongan isi di dalam bagian materi. */
sealed interface Blok {
    /** Paragraf biasa. */
    data class Paragraf(val teks: String) : Blok

    /** Daftar butir dengan judul kecil opsional. */
    data class Daftar(val butir: List<String>, val judul: String? = null) : Blok

    /** Langkah bernomor (misalnya langkah SADARI). */
    data class Langkah(val langkah: List<String>) : Blok

    /** Kartu-kartu kecil berjudul, bernomor atau tidak (faktor risiko, jenis pengobatan). */
    data class Kartu(val kartu: List<Pair<String, String>>, val bernomor: Boolean = false) : Blok

    /** Catatan bertanda ⓘ di dokumen; ditampilkan sebagai InfoNote. */
    data class Catatan(val teks: String) : Blok

    /** Ilustrasi di tengah materi. */
    data class Ilustrasi(@DrawableRes val res: Int, val keterangan: String) : Blok

    /** Baris sumber di akhir modul. */
    data class Sumber(val teks: String) : Blok

    /** Tombol yang membuka lembar info gen BRCA1, BRCA2, dan TP53. */
    data class TombolGen(val info: InfoGen) : Blok

    /** Akordeon tanda dan gejala; tiap butir bisa dibuka. */
    data class AkordeonGejala(val butir: List<ButirGejala>) : Blok

    /** Tiga kartu kecil panduan visual SADARI (1–2, 3–4, 5). */
    data class PanduanSadari(val grup: List<Pair<String, String>>) : Blok
}

/** Isi lembar info gen. */
data class InfoGen(
    val judul: String,
    val butir: List<String>,
    val catatan: String,
    val sumber: List<String>,
)

/** Satu tanda/gejala yang bisa dibuka. */
data class ButirGejala(val judul: String, val keterangan: String)

/**
 * Satu bagian materi. [id] dipakai sebagai `section_id` di database; kalau null,
 * id dibuat dari urutan bagian. [gambar], [label], dan [ringkasan] membentuk kartu
 * kepala di layar bagian (ilustrasi + chip label + keterangan).
 */
data class Bagian(
    val judul: String?,
    val isi: List<Blok>,
    val id: String? = null,
    val gambar: Int? = null,
    val label: String? = null,
    val ringkasan: String? = null,
)

/** Satu modul materi. [id] sama dengan learning_progress.module_id (1–4). */
data class Modul(
    val id: Int,
    val judul: String,
    /** Ringkasan singkat untuk layar gambaran modul. */
    val ringkasan: String,
    @DrawableRes val ilustrasi: Int,
    val keteranganIlustrasi: String,
    val bagian: List<Bagian>,
)

/** Id bagian yang stabil di database, mis. `m1_p2` (modul 1 bagian 2). */
fun Modul.idBagian(indeks: Int): String =
    bagian.getOrNull(indeks)?.id ?: "m${id}_p${indeks + 1}"

object Materi {

    /** Teks pop-up di akhir setiap modul (dokumen: "Materi sudah selesai dibaca"). */
    const val POPUP_SELESAI = "Materi sudah selesai dibaca"

    /** Lembar info gen, dipakai tombol pada materi Kenali Kanker Payudara. */
    val infoGen = InfoGen(
        judul = "Mengenal Gen BRCA1, BRCA2, dan TP53",
        butir = listOf(
            "Gen adalah petunjuk kerja di dalam sel tubuh.",
            "BRCA1 dan BRCA2 membantu memperbaiki DNA (pembawa informasi gen) yang rusak " +
                "(National Cancer Institute, 2024).",
            "TP53 ibarat penjaga sel. Gen ini membantu mencegah sel membelah tanpa kendali. Bila DNA " +
                "rusak, sel diarahkan untuk diperbaiki atau dihancurkan (MedlinePlus, 2020).",
            "Bila gen-gen ini mengalami mutasi (perubahan yang merugikan), risiko kanker payudara meningkat.",
            "Perubahan gen dapat diwariskan dari orang tua. Pada TP53, perubahan lebih sering muncul " +
                "selama hidup.",
        ),
        catatan = "Tidak semua orang yang mewarisi perubahan gen BRCA1 atau BRCA2 akan terkena kanker.",
        sumber = listOf("National Cancer Institute (2024)", "MedlinePlus (2020)"),
    )

    /** Tujuh tanda dan gejala pada payudara/ketiak, ditampilkan sebagai akordeon. */
    val gejalaPayudara = listOf(
        ButirGejala("Benjolan", "Benjolan: dapat teraba keras dengan batas tidak tegas."),
        ButirGejala("Bentuk dan ukuran", "Bentuk dan ukuran: payudara membengkak atau tidak simetris."),
        ButirGejala("Puting dan areola", "Puting dan areola: puting tertarik ke dalam, berubah bentuk, atau berkerak."),
        ButirGejala("Cairan dari puting", "Cairan dari puting: bening, bercampur darah, atau bernanah dan berbau."),
        ButirGejala("Kulit", "Kulit: memerah, berkerut, menebal, atau seperti kulit jeruk."),
        ButirGejala("Nyeri", "Nyeri: nyeri menetap atau terasa tertarik."),
        ButirGejala(
            "Luka dan benjolan ketiak",
            "Luka dan benjolan ketiak: luka tidak kunjung sembuh atau ada benjolan di ketiak.",
        ),
    )

    val KenaliKankerPayudara = Modul(
        id = 1,
        judul = "Kenali Kanker Payudara",
        ringkasan = "Pelajari pengertian, alasan pentingnya deteksi dini, proses terjadinya, " +
            "dan dampaknya terhadap kualitas hidup.",
        ilustrasi = R.drawable.img_medical_anatomy,
        keteranganIlustrasi = "Ilustrasi penampang jaringan payudara dan sel",
        bagian = listOf(
            Bagian(
                judul = "Apa itu kanker payudara?",
                isi = listOf(
                    Blok.Daftar(
                        butir = listOf(
                            "Kanker payudara adalah keganasan pada jaringan payudara, terutama saluran " +
                                "susu (duktus) dan kelenjar susu (lobulus).",
                            "Terjadi karena mutasi gen, sehingga sel tumbuh tidak normal dan tidak terkendali.",
                            "Dipengaruhi faktor genetik (BRCA1, BRCA2, TP53), lingkungan, dan pola makan " +
                                "(Khaerunnisa et al., 2023).",
                            "Kanker yang paling sering dialami perempuan (Samad et al., 2025).",
                        ),
                    ),
                    Blok.TombolGen(infoGen),
                    Blok.Sumber("Sitasi: Khaerunnisa et al. (2023); Samad et al. (2025)"),
                ),
            ),
            Bagian(
                judul = "Kenali Kondisimu",
                id = "m1_p2",
                gambar = R.drawable.img_clay_kenali_kondisi,
                label = "Kenali Kondisimu",
                ringkasan = "Pahami faktor risiko, tanda dini, dan pentingnya pemeriksaan rutin.",
                isi = listOf(
                    Blok.Daftar(
                        butir = listOf(
                            "Salah satu penyebab utama kematian akibat kanker di dunia (Samad et al., 2025).",
                            "Kanker yang ditemukan pada stadium awal lebih mudah diobati.",
                            "SADARI membantu menemukan perubahan lebih awal (Susanti et al., 2024).",
                            "Pengetahuan yang baik membantu pasien patuh dan terarah dalam pengobatan " +
                                "(Xiong et al., 2025).",
                        ),
                    ),
                    Blok.Sumber("Sitasi: Samad et al. (2025); Susanti et al. (2024); Xiong et al. (2025)"),
                ),
            ),
            Bagian(
                judul = "Proses terjadinya",
                label = "Ilustrasi Medis 3D",
                ringkasan = "Anatomi payudara (duktus & lobulus), sel normal, dan pertumbuhan sel abnormal.",
                isi = listOf(
                    Blok.Langkah(
                        listOf(
                            "Sel normal pada saluran atau kelenjar susu mengalami mutasi.",
                            "Sel tumbuh tidak terkendali dan membentuk tumor di tempat asal (in situ).",
                            "Sel menembus jaringan sekitar (invasif).",
                            "Sel dapat menyebar ke kelenjar getah bening, tulang, paru, hati, dan otak.",
                        ),
                    ),
                    Blok.Catatan("Tingkat penyakit disebut stadium, dari 0 sampai IV (Winarti et al., 2026)."),
                    Blok.Sumber("Sitasi: Winarti et al. (2026)"),
                ),
            ),
            Bagian(
                judul = "Bagaimana Dampak Kanker Payudara terhadap Kualitas Hidup Pasien?",
                gambar = R.drawable.img_care_consultation,
                label = "Perawatan & Dukungan",
                ringkasan = "Konsultasi terbuka bersama tenaga kesehatan untuk penanganan tepat.",
                isi = listOf(
                    Blok.Daftar(
                        butir = listOf(
                            "Fisik: nyeri dan kelelahan (Muna et al., 2025).",
                            "Psikologis: cemas dan perubahan citra tubuh.",
                            "Sosial: gangguan aktivitas dan hubungan sosial.",
                            "Edukasi penting untuk mendukung kualitas hidup (Xiong et al., 2025).",
                        ),
                    ),
                    Blok.Sumber("Sitasi: Muna et al. (2025); Xiong et al. (2025)"),
                ),
            ),
        ),
    )

    val KenaliKondisimu = Modul(
        id = 2,
        judul = "Kenali Kondisimu",
        ringkasan = "Pahami faktor risiko, tanda dini, dan pentingnya pemeriksaan rutin.",
        ilustrasi = R.drawable.img_clay_kenali_kondisi,
        keteranganIlustrasi = "Perempuan berhijab membaca lembar informasi kesehatan",
        bagian = listOf(
            Bagian(
                judul = "Faktor risiko kanker payudara",
                id = "m2_p1",
                gambar = R.drawable.img_clay_kenali_kondisi,
                label = "Kenali Kondisimu",
                ringkasan = "Pahami faktor risiko, tanda dini, dan pentingnya pemeriksaan rutin.",
                isi = listOf(
                    Blok.Paragraf(
                        "Ada faktor risiko yang dapat diubah melalui gaya hidup dan faktor yang tidak " +
                            "dapat diubah (genetik dan biologis) (Sofa et al., 2024).",
                    ),
                    Blok.Langkah(
                        listOf(
                            "Riwayat keluarga: risiko 7,8 kali lebih besar, berkaitan dengan mutasi gen " +
                                "seperti p53, BRCA1, atau BRCA2.",
                            "Tidak menyusui atau menyusui kurang dari 6–12 bulan: risiko 4,5 kali lebih besar.",
                            "Haid pertama sebelum usia 12 tahun: risiko 3,4 kali lebih besar (Sofa et al., 2024).",
                        ),
                    ),
                    Blok.Sumber("Sitasi: Sofa et al. (2024)"),
                ),
            ),
            Bagian(
                judul = "Riwayat medis dan hormon",
                id = "m2_p5",
                gambar = R.drawable.img_clay_kenali_kondisi,
                label = "Kenali Kondisimu",
                ringkasan = "Pahami faktor risiko, tanda dini, dan pentingnya pemeriksaan rutin.",
                isi = listOf(
                    Blok.Daftar(
                        butir = listOf(
                            "Usia di atas 50 tahun.",
                            "Menopause terlambat.",
                            "Tidak memiliki anak.",
                            "Pernah mengalami tumor atau penyakit payudara.",
                            "Terapi sulih estrogen.",
                            "Obesitas setelah menopause (Sofa et al., 2024).",
                        ),
                    ),
                    Blok.Catatan("Memiliki faktor risiko tidak berarti pasti terkena kanker payudara."),
                    Blok.Sumber("Sitasi: Sofa et al. (2024)"),
                ),
            ),
            Bagian(
                judul = "Gaya hidup",
                id = "m2_p6",
                gambar = R.drawable.img_clay_lifestyle_activity,
                label = "Gaya Hidup",
                ringkasan = "Paparan asap, alkohol, makanan tinggi lemak atau cepat saji, dan kurang aktivitas fisik.",
                isi = listOf(
                    Blok.Daftar(
                        butir = listOf(
                            "Paparan asap, baik perokok aktif maupun pasif.",
                            "Konsumsi alkohol.",
                            "Sering makan makanan tinggi lemak atau cepat saji.",
                            "Kurang aktivitas fisik atau olahraga.",
                        ),
                    ),
                ),
            ),
            Bagian(
                judul = "Tanda dan gejala",
                id = "m2_p2",
                gambar = R.drawable.img_clay_kenali_kondisi,
                label = "Kenali Kondisimu",
                ringkasan = "Pahami faktor risiko, tanda dini, dan pentingnya pemeriksaan rutin.",
                isi = listOf(
                    Blok.Paragraf("Ketuk setiap kartu di bawah ini untuk melihat penjelasannya (Khayati et al., 2021)."),
                    Blok.AkordeonGejala(gejalaPayudara),
                    Blok.Sumber("Sitasi: Khayati et al. (2021)"),
                ),
            ),
            Bagian(
                judul = "Pemeriksaan Payudara Sendiri (SADARI)",
                id = "m2_p3",
                gambar = R.drawable.img_clay_sadari,
                label = "Panduan Visual SADARI",
                ringkasan = "Lakukan rutin setiap bulan untuk mengenali kondisi normal.",
                isi = listOf(
                    Blok.PanduanSadari(
                        listOf(
                            "1–2" to "Amati di cermin & angkat tangan",
                            "3–4" to "Raba memutar & cek cairan",
                            "5" to "Ulangi sambil berbaring",
                        ),
                    ),
                    Blok.Paragraf(
                        "SADARI adalah melihat dan meraba payudara sendiri untuk mengenali kondisi normal " +
                            "dan perubahannya (Susanti et al., 2024). Lakukan rutin setiap bulan.",
                    ),
                    Blok.Langkah(
                        listOf(
                            "Berdiri di depan cermin, perhatikan bentuk, ukuran, kulit, dan puting.",
                            "Angkat kedua tangan, lalu perhatikan lagi.",
                            "Raba seluruh payudara dengan ujung jari dirapatkan, memutar sampai ketiak.",
                            "Periksa apakah ada cairan keluar dari puting saat tidak menyusui.",
                            "Ulangi perabaan sambil berbaring.",
                        ),
                    ),
                    Blok.Catatan(
                        "SADARI membantu mencegah diagnosis pada stadium lanjut, tetapi tidak menggantikan " +
                            "pemeriksaan tenaga kesehatan.",
                    ),
                    Blok.Sumber("Sitasi: Susanti et al. (2024)"),
                ),
            ),
            Bagian(
                judul = "Kapan perlu konsultasi",
                id = "m2_p4",
                gambar = R.drawable.img_care_consultation,
                label = "Perawatan & Dukungan",
                ringkasan = "Konsultasi terbuka bersama tenaga kesehatan untuk penanganan tepat.",
                isi = listOf(
                    Blok.Paragraf("Segera ke puskesmas, klinik, atau rumah sakit bila ada:"),
                    Blok.Langkah(
                        listOf(
                            "Benjolan di payudara atau ketiak.",
                            "Perubahan ukuran, bentuk, atau kesimetrisan.",
                            "Puting tertarik ke dalam.",
                            "Cairan dari puting saat tidak menyusui.",
                            "Kulit memerah, berkerut, atau seperti kulit jeruk.",
                            "Bengkak atau luka yang tidak kunjung sembuh.",
                        ),
                    ),
                    Blok.Catatan(
                        "Tidak semua benjolan adalah kanker. Pemeriksaan tenaga kesehatan diperlukan " +
                            "untuk memastikan penyebabnya (Galesha, 2022).",
                    ),
                    Blok.Sumber("Sitasi: Galesha (2022)"),
                ),
            ),
        ),
    )

    val PerawatanDanDukungan = Modul(
        id = 3,
        judul = "Perawatan dan Dukungan",
        ringkasan = "Kenali pengobatan, jadwal kontrol, dan cara berkomunikasi dengan tenaga kesehatan.",
        ilustrasi = R.drawable.img_care_consultation,
        keteranganIlustrasi = "Tenaga kesehatan berkonsultasi dengan pasien",
        bagian = listOf(
            Bagian(
                judul = "Jenis pengobatan",
                id = "m3_p1",
                gambar = R.drawable.img_care_consultation,
                label = "Perawatan & Dukungan",
                ringkasan = "Konsultasi terbuka bersama tenaga kesehatan untuk penanganan tepat.",
                isi = listOf(
                    Blok.Paragraf("Pengobatan disesuaikan dengan stadium dan kondisi pasien (Winarti et al., 2026)."),
                    Blok.Langkah(
                        listOf(
                            "Pembedahan: mengangkat jaringan kanker.",
                            "Kemoterapi: obat untuk membunuh atau menghambat sel kanker, sebelum atau " +
                                "sesudah operasi. Dapat menimbulkan mual dan muntah.",
                            "Terapi sinar (radioterapi): radiasi untuk menghancurkan sel kanker. Efek yang " +
                                "dipantau: radang kulit, nyeri, dan lelah (Muna et al., 2025).",
                            "Terapi hormon: menghambat hormon yang membantu pertumbuhan sel kanker.",
                            "Terapi target: obat yang menyasar bagian tertentu sel kanker.",
                        ),
                    ),
                    Blok.Sumber("Sitasi: Winarti et al. (2026); Muna et al. (2025)"),
                ),
            ),
            Bagian(
                judul = "Jadwal pengobatan dan kontrol rutin",
                id = "m3_p2",
                gambar = R.drawable.img_care_consultation,
                label = "Perawatan & Dukungan",
                ringkasan = "Konsultasi terbuka bersama tenaga kesehatan untuk penanganan tepat.",
                isi = listOf(
                    Blok.Langkah(
                        listOf(
                            "Patuhi jadwal pengobatan sesuai anjuran dokter.",
                            "Lakukan kontrol rutin agar kondisimu terpantau.",
                            "Pengetahuan yang baik membantu pasien patuh dan terarah (Xiong et al., 2025).",
                        ),
                    ),
                    Blok.Sumber("Sitasi: Xiong et al. (2025)"),
                ),
            ),
            Bagian(
                judul = "Komunikasi dengan tenaga kesehatan",
                id = "m3_p3",
                gambar = R.drawable.img_care_consultation,
                label = "Perawatan & Dukungan",
                ringkasan = "Konsultasi terbuka bersama tenaga kesehatan untuk penanganan tepat.",
                isi = listOf(
                    Blok.Daftar(
                        butir = listOf(
                            "Sampaikan keluhanmu.",
                            "Bertanyalah kepada dokter atau perawat agar mendapat informasi dan perawatan " +
                                "sesuai kebutuhan.",
                        ),
                    ),
                ),
            ),
        ),
    )

    val GayaHidup = Modul(
        id = 4,
        judul = "Gaya Hidup dan Kesejahteraan",
        ringkasan = "Gaya hidup sehat mendukung pengobatan dan kualitas hidup (Futriani & Irsadi, 2025).",
        ilustrasi = R.drawable.img_clay_lifestyle_nutrition,
        keteranganIlustrasi = "Semangkuk sayur, buah, dan biji-bijian dengan segelas air",
        bagian = listOf(
            Bagian(
                judul = "Pola makan sehat",
                id = "m4_p1",
                gambar = R.drawable.img_clay_lifestyle_nutrition,
                label = "Pola Makan Sehat",
                ringkasan = "Perbanyak sayur, buah, dan protein serta kurangi makanan cepat saji.",
                isi = listOf(
                    Blok.Daftar(
                        butir = listOf(
                            "Perbanyak sayur, buah, dan protein. Kurangi makanan tinggi lemak dan cepat saji.",
                        ),
                    ),
                    Blok.Sumber("Sitasi: Futriani & Irsadi (2025)"),
                ),
            ),
            Bagian(
                judul = "Aktivitas fisik",
                id = "m4_p2",
                gambar = R.drawable.img_clay_lifestyle_activity,
                label = "Aktivitas Fisik",
                ringkasan = "Lakukan gerak ringan secara rutin sesuai kemampuan tubuh.",
                isi = listOf(
                    Blok.Daftar(
                        butir = listOf(
                            "Lakukan aktivitas ringan secara rutin sesuai kemampuan, seperti berjalan kaki.",
                        ),
                    ),
                    Blok.Sumber("Sitasi: Futriani & Irsadi (2025)"),
                ),
            ),
            Bagian(
                judul = "Mengelola stress",
                id = "m4_p3",
                gambar = R.drawable.img_clay_lifestyle_stress,
                label = "Kelola Stres",
                ringkasan = "Tarik napas dalam, beribadah, dan berbagi cerita dengan orang terdekat.",
                isi = listOf(
                    Blok.Daftar(
                        butir = listOf(
                            "Tarik napas dalam, beribadah, atau berbagi cerita dengan keluarga atau teman.",
                        ),
                    ),
                    Blok.Sumber("Sitasi: Futriani & Irsadi (2025)"),
                ),
            ),
            Bagian(
                judul = "Istirahat yang cukup",
                id = "m4_p4",
                gambar = R.drawable.img_clay_lifestyle_rest,
                label = "Istirahat Cukup",
                ringkasan = "Tidur cukup dan teratur membantu pemulihan serta kebugaran tubuh.",
                isi = listOf(
                    Blok.Daftar(
                        butir = listOf("Tidur cukup dan teratur untuk membantu pemulihan tubuh."),
                    ),
                    Blok.Sumber("Sitasi: Futriani & Irsadi (2025)"),
                ),
            ),
        ),
    )

    /** Keempat modul, urut sesuai nomor. */
    val semua: List<Modul> = listOf(KenaliKankerPayudara, KenaliKondisimu, PerawatanDanDukungan, GayaHidup)

    fun modul(id: Int): Modul? = semua.firstOrNull { it.id == id }
}

/** Tata cara penggunaan (dokumen: tabel "Tata Cara Penggunaan"), tampil di Panduan dan Beranda. */
object TataCara {
    /** Tambahan pemilik 2026-12-12; bukan dari dokumen revisi. */
    val LANGKAH_4_PEMILIK = "Pantau progress" to "Lihat materi dan kuis yang sudah kamu selesaikan di menu Profil."

    const val JUDUL = "Tata Cara Penggunaan"

    const val SUBJUDUL = "4 langkah mudah belajar Bersama PAKAR"

    /**
     * Langkah 1–3 dari dokumen revisi. Langkah 4 ditambahkan atas keputusan pemilik
     * (2026-12-12) karena tabel dokumen hanya memuat 3 dari "4 langkah"; teksnya usulan
     * pengembang yang disetujui pemilik (flaky.md butir 27). Langkah 4 tidak ada di
     * docs/revisi_materi.txt dan dicatat sebagai pengecualian di MateriTest.
     */
    val langkah: List<Pair<String, String>> = listOf(
        "Mulai dari Beranda" to "Ketuk “Mulai Belajar” atau pilih materi yang kamu butuhkan",
        "Baca materi" to "Baca tiap materi sampai selesai. Kamu boleh membacanya berulang kali.",
        "Kerjakan kuis" to "Setelah membaca, kerjakan kuis 14 pernyataan Benar/Salah untuk menguji pemahamanmu.",
        LANGKAH_4_PEMILIK,
    )
}

/** Teks "Sumber & catatan" di Beranda, versi revisi dari dokumen (menggantikan teks lama bertanda [cek]). */
object SumberDanCatatan {
    const val JUDUL = "Sumber & catatan"
    const val TEKS = "Materi dalam aplikasi ini disusun dari sumber ilmiah yang tercantum pada halaman " +
        "Sumber (13 rujukan). SADARI membantu mengenali perubahan pada payudara, tetapi bukan pengganti " +
        "pemeriksaan atau diagnosis oleh tenaga kesehatan. Kuis 14 pernyataan merupakan alat ukur " +
        "pengetahuan dalam penelitian ini, bukan alat diagnosis."
}
