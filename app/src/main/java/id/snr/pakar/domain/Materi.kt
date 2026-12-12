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

/** Satu bagian materi: judul opsional dan isinya. */
data class Bagian(val judul: String?, val isi: List<Blok>)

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
fun Modul.idBagian(indeks: Int): String = "m${id}_p${indeks + 1}"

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
                isi = listOf(
                    Blok.Paragraf("Pahami faktor risiko, tanda dini, dan pentingnya pemeriksaan rutin."),
                    Blok.Ilustrasi(
                        R.drawable.img_clay_kenali_kondisi,
                        "Perempuan berhijab membaca lembar informasi kesehatan",
                    ),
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
                isi = listOf(
                    Blok.Ilustrasi(
                        R.drawable.img_medical_anatomy,
                        "Anatomi payudara (duktus & lobulus), sel normal, dan pertumbuhan sel abnormal",
                    ),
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
                isi = listOf(
                    Blok.Paragraf(
                        "Kanker payudara tidak hanya berdampak pada kondisi fisik, tetapi juga pada " +
                            "kualitas hidup (quality of life) pasien, yaitu persepsi pasien terhadap kondisi " +
                            "hidupnya yang mencakup aspek fisik, psikologis, dan sosial. Pasien dapat " +
                            "mengalami nyeri dan kelelahan cemas, perubahan citra tubuh, serta gangguan " +
                            "aktivitas dan hubungan sosial. Pengetahuan yang baik membantu pasien patuh dan " +
                            "terarah dalam pengobatan sehingga edukasi penting untuk mendukung kualitas " +
                            "hidup pasien.",
                    ),
                ),
            ),
        ),
    )

    val KenaliKondisimu = Modul(
        id = 2,
        judul = "Kenali Kondisimu",
        ringkasan = "Pahami faktor risiko, tanda dan gejala, langkah pemeriksaan payudara sendiri " +
            "(SADARI), serta kapan perlu berkonsultasi.",
        ilustrasi = R.drawable.img_clay_kenali_kondisi,
        keteranganIlustrasi = "Perempuan berhijab membaca lembar informasi kesehatan",
        bagian = listOf(
            Bagian(
                judul = "Apa Saja Faktor Risiko Kanker Payudara?",
                isi = listOf(
                    Blok.Paragraf(
                        "Kanker payudara dapat dipengaruhi oleh berbagai faktor, baik genetik, " +
                            "hormonal, maupun reproduksi. Beberapa faktor yang dapat meningkatkan risiko " +
                            "kanker payudara antara lain:",
                    ),
                    Blok.Kartu(
                        bernomor = true,
                        kartu = listOf(
                            "Riwayat Keluarga dan Genetik" to
                                "Memiliki anggota keluarga dengan riwayat kanker payudara dapat meningkatkan " +
                                "risiko hingga 7,8 kali. Hal ini berkaitan dengan faktor keturunan dan mutasi " +
                                "gen BRCA1, BRCA2, serta TP53.",
                            "Penggunaan Kontrasepsi Hormonal" to
                                "Penggunaan kontrasepsi hormonal dikaitkan dengan peningkatan risiko hingga " +
                                "5,6 kali. Paparan hormon dari kontrasepsi dapat memengaruhi pertumbuhan sel " +
                                "pada jaringan payudara.",
                            "Riwayat Menyusui" to
                                "Wanita yang tidak menyusui atau menyusui kurang dari 6–12 bulan memiliki " +
                                "risiko hingga 4,5 kali lebih besar. Menyusui dapat membantu mengurangi " +
                                "paparan hormon estrogen.",
                            "Usia Menarche Dini" to
                                "Mengalami menstruasi pertama (menarche) sebelum usia 12 tahun dapat " +
                                "meningkatkan risiko hingga 3,4 kali. Hal ini karena tubuh mengalami paparan " +
                                "hormon estrogen lebih awal sehingga berlangsung lebih lama (Sofa et al., 2024).",
                        ),
                    ),
                    Blok.Daftar(
                        judul = "Faktor hormonal dan reproduksi",
                        butir = listOf(
                            "Menstruasi pertama usia dini",
                            "Menopause terlambat",
                            "Tidak menyusui",
                            "Kontrasepsi jangka panjang",
                            "Penggunaan terapi sulih estrogen",
                        ),
                    ),
                    Blok.Daftar(
                        judul = "Faktor gaya hidup yang dapat diubah",
                        butir = listOf(
                            "Merokok",
                            "Konsumsi alkohol",
                            "Makanan cepat saji dan tinggi lemak",
                            "Kurang aktivitas fisik",
                        ),
                    ),
                    Blok.Catatan(
                        "Memiliki factor Risiko tidak berarti pasti terkena kanker payudara. Tetap " +
                            "lakukan SADARI dan periksa ke tenaga kesehatan",
                    ),
                ),
            ),
            Bagian(
                judul = "Tanda dan gejala",
                isi = listOf(
                    Blok.AkordeonGejala(gejalaPayudara),
                    Blok.Catatan(
                        "Tidak semua benjolan pasti kanker. Bila menemukan perubahan, luka yang tidak " +
                            "sembuh, atau cairan dari putting, segera konsultasi dengan tenaga Kesehatan.",
                    ),
                ),
            ),
            Bagian(
                judul = "Pemeriksaan Payudara Sendiri (SADARI)",
                isi = listOf(
                    Blok.Ilustrasi(R.drawable.img_clay_sadari, "Perempuan melakukan SADARI di depan cermin"),
                    Blok.Paragraf(
                        "SADARI Adalah melihat dan meraba payudara sendiri secara rutin. Dengan SADARI, " +
                            "kamu mengenal kondisi payudaramu yang normal sehingga lebih mudah menyadari " +
                            "bila ada perubahan.",
                    ),
                    Blok.Langkah(
                        listOf(
                            "Berdiri di depan cermin, perhatikan bentuk, ukuran, kulit, dan puting kedua payudara.",
                            "Angkat kedua tangan ke atas kepala, lalu perhatikan kembali apakah ada perubahan.",
                            "Raba dengan ujung jari dirapatkan, raba seluruh bagian payudara dengan Gerakan " +
                                "memutar ke ketiak.",
                            "Perhatikan puting apakah ada cairan keluar saat tidak menyusui.",
                            "Ulangi perabaan sambil berbaring.",
                        ),
                    ),
                ),
            ),
            Bagian(
                judul = "Kapan perlu konsultasi",
                isi = listOf(
                    Blok.Daftar(
                        judul = "Segera temui tenaga Kesehatan (puskesmas, klinik, atau rumah sakit) bila " +
                            "kamu menemukan:",
                        butir = listOf(
                            "Benjolan pada payudara atau ketiak",
                            "Perubahan ukuran, bentuk, atau kesimetrian payudara",
                            "Puting tertarik ke dalam",
                            "Cairan keluar dari puting saat tidak menyusui",
                            "Kulit memerah, berkerut, atau seperti kulit jeruk",
                            "Bengkak atau luka yang tidak kunjung sembuh",
                        ),
                    ),
                    Blok.Catatan(
                        "Jangan menunda. Pemeriksaan lebih awal membantu tenaga Kesehatan menemukan " +
                            "Langkah yang tepat untukmu",
                    ),
                ),
            ),
        ),
    )

    val PerawatanDanDukungan = Modul(
        id = 3,
        judul = "Perawatan dan Dukungan",
        ringkasan = "Kenali jenis pengobatan kanker payudara serta cara menjalani jadwal, kontrol, " +
            "dan komunikasi dengan tenaga kesehatan.",
        ilustrasi = R.drawable.img_care_consultation,
        keteranganIlustrasi = "Tenaga kesehatan berkonsultasi dengan pasien",
        bagian = listOf(
            Bagian(
                judul = null,
                isi = listOf(
                    Blok.Paragraf(
                        "Kenali jenis pengobatan kanker payudara serta cara menjalani jadwal, kontrol, " +
                            "dan komunikasi dengan tenaga Kesehatan",
                    ),
                ),
            ),
            Bagian(
                judul = "Jenis pengobatan",
                isi = listOf(
                    Blok.Kartu(
                        listOf(
                            "Operasi" to "Pembedahan untuk mengangkat jaringan kanker.",
                            "Kemoterapi" to "Pemberian obat untuk membunuh atau menghambat pertumbuhan sel kanker.",
                            "Terapi sinar" to "Penggunaan sinar (radiasi) untuk menghancurkan sel kanker pada area tertentu.",
                            "Terapi hormon" to "Pengobatan untuk menghambat hormon yang membantu pertumbuhan sel kanker.",
                            "Terapi target" to "Obat yang bekerja menyasar bagian tertentu sel kanker.",
                        ),
                    ),
                    Blok.Catatan("Pilihan pengobatan disesuaikan dengan kondisi tiap pasien."),
                ),
            ),
            Bagian(
                judul = "Jadwal pengobatan dan control rutin",
                isi = listOf(
                    Blok.Kartu(
                        listOf(
                            "Jadwal pengobatan" to "Patuhi jadwal sesuai anjuran dokter",
                            "Kontrol rutin" to "Lakukan pemeriksaan secara rutin",
                        ),
                    ),
                ),
            ),
            Bagian(
                judul = "Komunikasi dengan tenaga kesehatan",
                isi = listOf(
                    Blok.Kartu(
                        listOf(
                            "Komunikasi dengan tenaga kesehatan" to "Jangan ragu bertanya dan menyampaikan keluhan.",
                            "Dukungan keluarga" to "Ajak keluarga mendampingi agar kamu tidak menjalaninya sendiri.",
                        ),
                    ),
                    Blok.Sumber("Sumber: Winarti et al. (2026); Muna et al. (2025); Xiong et al. (2025)."),
                ),
            ),
        ),
    )

    val GayaHidup = Modul(
        id = 4,
        judul = "Gaya Hidup dan Kesejahteraan",
        ringkasan = "Jaga pola makan, aktivitas fisik, kelola stres, dan istirahat cukup " +
            "untuk mendukung kualitas hidup.",
        ilustrasi = R.drawable.img_clay_lifestyle_nutrition,
        keteranganIlustrasi = "Semangkuk sayur, buah, dan biji-bijian dengan segelas air",
        bagian = listOf(
            Bagian(
                judul = "Pola makan yang sehat",
                isi = listOf(
                    Blok.Paragraf("Banyak makan sayur, buah, dan protein. Kurangi makanan tinggi lemak dan cepat saji."),
                ),
            ),
            Bagian(
                judul = "Aktivitas fisik",
                isi = listOf(
                    Blok.Ilustrasi(R.drawable.img_clay_lifestyle_activity, "Perempuan berjalan kaki di taman"),
                    Blok.Paragraf("Olahraga tingan rutin sesuai kemampuan, seperti berjalan kaki."),
                ),
            ),
            Bagian(
                judul = "Mengelola stress",
                isi = listOf(
                    Blok.Ilustrasi(R.drawable.img_clay_lifestyle_stress, "Perempuan duduk tenang sambil menarik napas"),
                    Blok.Paragraf(
                        "Cara mengelola stress seperti tarik napas dalam, beribadah, atau berbagi cerita " +
                            "dengan keluarga atau teman",
                    ),
                ),
            ),
            Bagian(
                judul = "Istirahat yang cukup",
                isi = listOf(
                    Blok.Ilustrasi(R.drawable.img_clay_lifestyle_rest, "Kamar tidur yang tenang di malam hari"),
                    Blok.Paragraf("Tidur cukup dan teratur untuk membantu pemulihan tubuh."),
                    Blok.Catatan("Hidup sehat membantu proses pengobatan dan meningkatkan kualitas hidup."),
                    Blok.Sumber("Sumber: Sofa et al. (2024)."),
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
        "Sumber. Daftar sumber lengkap mengikuti Daftar Pustaka proposal dan divalidasi oleh ahli sebelum " +
        "penelitian dimulai. SADARI membantu mengenali perubahan pada payudara, tetapi bukan pengganti " +
        "pemeriksaan atau diagnosis oleh tenaga kesehatan. Kuis 14 pernyataan merupakan alat ukur " +
        "pengetahuan dalam penelitian ini, bukan alat diagnosis."
}
