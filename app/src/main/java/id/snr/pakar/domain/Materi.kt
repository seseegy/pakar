package id.snr.pakar.domain

import androidx.annotation.DrawableRes
import id.snr.pakar.R

/**
 * Isi empat modul materi PAKAR (plan.md 3.1). Teks modul 2–4 disalin kata per kata dari
 * docs/revisi_materi.txt; modul 1 dan lembar info gen mengikuti revisi teks Udin
 * 2026-12-12 (docs/revisi-teks-udin-20261212.md). Tidak boleh diubah tanpa validasi ulang ahli.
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

    /** Daftar butir dengan judul kecil opsional; [sitasi] tampil sebagai pil di dalam kartu. */
    data class Daftar(
        val butir: List<String>,
        val judul: String? = null,
        val sitasi: List<String> = emptyList(),
    ) : Blok

    /** Langkah bernomor (misalnya langkah SADARI, proses terjadinya kanker). */
    data class Langkah(val langkah: List<String>, val sitasi: List<String> = emptyList()) : Blok

    /** Kartu-kartu kecil berjudul, bernomor atau tidak (faktor risiko, jenis pengobatan). */
    data class Kartu(val kartu: List<Pair<String, String>>, val bernomor: Boolean = false) : Blok

    /** Catatan bertanda ⓘ di dokumen; ditampilkan sebagai InfoNote. */
    data class Catatan(val teks: String) : Blok

    /** Ilustrasi di tengah materi. */
    data class Ilustrasi(@DrawableRes val res: Int, val keterangan: String) : Blok

    /** Baris sumber di akhir modul. */
    data class Sumber(val teks: String) : Blok

    /** Akordeon tanda gejala: judul verbatim dokumen, penjelasan pendamping antarmuka. */
    data class Akordeon(val butir: List<Pair<String, String>>) : Blok

    /** Tombol membuka lembar info gen BRCA1/BRCA2/TP53 (paritas aplikasi lama). */
    data object InfoGen : Blok
}

/**
 * Satu bagian materi (next-next, revisi R2): satu layar per bagian.
 * [id] adalah learning_progress.section_id di server; dikunci migration
 * 20261212143000 dan 20261212163000, tidak boleh diganti setelah data pasien masuk.
 * [judul] dan [ringkasan] adalah teks antarmuka; isi verbatim ada di [isi].
 */
data class Bagian(
    val id: String,
    val judul: String,
    val ringkasan: String,
    @DrawableRes val ilustrasi: Int,
    val keteranganIlustrasi: String,
    val isi: List<Blok>,
    /** Lencana chip pada kartu ilustrasi (misalnya "Ilustrasi Medis 3D", paritas aplikasi lama). */
    val lencanaIlustrasi: String? = null,
)

/** Satu modul materi. [id] sama dengan learning_progress.module_id (1–4). */
data class Modul(
    val id: Int,
    val judul: String,
    val subjudul: String,
    @DrawableRes val ilustrasi: Int,
    val keteranganIlustrasi: String,
    val bagian: List<Bagian>,
)

object Materi {

    /** Teks pop-up di akhir setiap modul (dokumen: "Materi sudah selesai dibaca"). */
    const val POPUP_SELESAI = "Materi sudah selesai dibaca"

    // Modul 1 empat bagian mengikuti revisi teks Udin 2026-12-12
    // (docs/revisi-teks-udin-20261212.md, keputusan pemilik "samakan dengan
    // yang Udin kirim"): teks dan sitasi persis dokumen itu. Bagian 4 belum
    // dikirim ringkasannya, jadi teks lama dipertahankan sampai pemilik
    // aplikasi mengirim ringkasan berikutnya.
    val KenaliKankerPayudara = Modul(
        id = 1,
        judul = "Kenali Kanker Payudara",
        subjudul = "Apa itu kanker payudara, mengapa penting, proses terjadinya, dan dampak kualitas hidup",
        ilustrasi = R.drawable.img_medical_anatomy,
        keteranganIlustrasi = "Anatomi payudara (duktus & lobulus), sel normal, dan pertumbuhan sel abnormal.",
        bagian = listOf(
            Bagian(
                id = "m1-apa-itu",
                judul = "Apa itu kanker payudara?",
                ringkasan = "Keganasan pada jaringan payudara, terutama saluran dan kelenjar susu.",
                ilustrasi = R.drawable.img_medical_anatomy,
                keteranganIlustrasi = "Anatomi payudara (duktus & lobulus), sel normal, dan pertumbuhan sel abnormal.",
                lencanaIlustrasi = "Ilustrasi Medis 3D",
                isi = listOf(
                    Blok.Daftar(
                        butir = listOf(
                            "Kanker payudara adalah keganasan pada jaringan payudara, terutama saluran susu " +
                                "(duktus) dan kelenjar susu (lobulus).",
                            "Terjadi karena mutasi gen, sehingga sel tumbuh tidak normal dan tidak terkendali.",
                            "Dipengaruhi faktor genetik (BRCA1, BRCA2, TP53), lingkungan, dan pola makan " +
                                "(Khaerunnisa et al., 2023).",
                            "Kanker yang paling sering dialami perempuan (Samad et al., 2025).",
                        ),
                        sitasi = listOf("Khaerunnisa et al. (2023)", "Samad et al. (2025)"),
                    ),
                    Blok.InfoGen,
                ),
            ),
            Bagian(
                id = "m1-mengapa-penting",
                judul = "Mengapa penting",
                ringkasan = "Pahami faktor risiko, tanda dini, dan pentingnya pemeriksaan rutin.",
                ilustrasi = R.drawable.img_clay_kenali_kondisi,
                keteranganIlustrasi = "Perempuan berhijab membaca lembar informasi kesehatan",
                isi = listOf(
                    Blok.Daftar(
                        butir = listOf(
                            "Salah satu penyebab utama kematian akibat kanker di dunia (Samad et al., 2025).",
                            "Kanker yang ditemukan pada stadium awal lebih mudah diobati.",
                            "SADARI membantu menemukan perubahan lebih awal (Susanti et al., 2024).",
                            "Pengetahuan yang baik membantu pasien patuh dan terarah dalam pengobatan " +
                                "(Xiong et al., 2025).",
                        ),
                        sitasi = listOf("Samad et al. (2025)", "Susanti et al. (2024)", "Xiong et al. (2025)"),
                    ),
                ),
            ),
            Bagian(
                id = "m1-proses-terjadinya",
                judul = "Proses terjadinya",
                ringkasan = "Dari mutasi sel sampai penyebaran ke organ lain.",
                ilustrasi = R.drawable.img_medical_anatomy,
                keteranganIlustrasi = "Anatomi payudara (duktus & lobulus), sel normal, dan pertumbuhan sel abnormal.",
                lencanaIlustrasi = "Ilustrasi Medis 3D",
                isi = listOf(
                    Blok.Langkah(
                        langkah = listOf(
                            "Sel normal pada saluran atau kelenjar susu mengalami mutasi.",
                            "Sel tumbuh tidak terkendali dan membentuk tumor di tempat asal (in situ).",
                            "Sel menembus jaringan sekitar (invasif).",
                            "Sel dapat menyebar ke kelenjar getah bening, tulang, paru, hati, dan otak.",
                        ),
                        sitasi = listOf("Winarti et al. (2026)"),
                    ),
                    Blok.Catatan("Tingkat penyakit disebut stadium, dari 0 sampai IV (Winarti et al., 2026)."),
                ),
            ),
            Bagian(
                id = "m1-kualitas-hidup",
                judul = "Dampak kualitas hidup",
                ringkasan = "Dampak fisik, psikologis, dan sosial bagi pasien.",
                ilustrasi = R.drawable.img_care_consultation,
                keteranganIlustrasi = "Tenaga kesehatan berkonsultasi dengan pasien",
                isi = listOf(
                    Blok.Daftar(
                        butir = listOf(
                            "Kanker payudara tidak hanya berdampak pada kondisi fisik, tetapi juga pada " +
                                "kualitas hidup (quality of life) pasien, yaitu persepsi pasien terhadap kondisi " +
                                "hidupnya yang mencakup aspek fisik, psikologis, dan sosial.",
                            "Pasien dapat mengalami nyeri dan kelelahan cemas, perubahan citra tubuh, serta " +
                                "gangguan aktivitas dan hubungan sosial.",
                            "Pengetahuan yang baik membantu pasien patuh dan terarah dalam pengobatan " +
                                "sehingga edukasi penting untuk mendukung kualitas hidup pasien.",
                        ),
                    ),
                ),
            ),
        ),
    )

    val KenaliKondisimu = Modul(
        id = 2,
        judul = "Kenali Kondisimu",
        subjudul = "Faktor risiko, tanda gejala, SADARI, dan kapan perlu konsultasi",
        ilustrasi = R.drawable.img_clay_kenali_kondisi,
        keteranganIlustrasi = "Perempuan berhijab membaca lembar informasi kesehatan",
        bagian = listOf(
            Bagian(
                id = "m2-faktor-risiko",
                judul = "Apa Saja Faktor Risiko Kanker Payudara?",
                ringkasan = "Riwayat keluarga, kontrasepsi hormonal, menyusui, dan usia menarche dini.",
                ilustrasi = R.drawable.img_clay_kenali_kondisi,
                keteranganIlustrasi = "Perempuan berhijab membaca lembar informasi kesehatan",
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
                    Blok.InfoGen,
                ),
            ),
            Bagian(
                id = "m2-faktor-lain",
                judul = "Faktor hormonal, reproduksi, dan gaya hidup",
                ringkasan = "Faktor lain yang perlu kamu kenali, sebagian bisa diubah.",
                ilustrasi = R.drawable.img_clay_lifestyle_activity,
                keteranganIlustrasi = "Perempuan berjalan kaki di taman",
                isi = listOf(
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
                id = "m2-tanda-gejala",
                judul = "Tanda dan gejala",
                ringkasan = "Perubahan payudara yang perlu diperhatikan.",
                ilustrasi = R.drawable.img_medical_anatomy,
                keteranganIlustrasi = "Ilustrasi penampang jaringan payudara dan sel",
                isi = listOf(
                    Blok.Paragraf("Perubahan payudara yang perlu diperhatikan:"),
                    Blok.Akordeon(
                        listOf(
                            "Benjolan pada payudara" to
                                "Benjolan baru pada payudara atau ketiak perlu diperiksa ke tenaga kesehatan.",
                            "Ukuran, bentuk atau kesimetrisan berubah" to
                                "Perubahan ukuran atau bentuk salah satu payudara yang tidak biasa perlu diperhatikan.",
                            "Puting tertarik ke dalam" to
                                "Puting yang tertarik ke dalam, padahal sebelumnya tidak, adalah tanda yang perlu dikonsultasikan.",
                            "Cairan keluar dari puting" to
                                "Cairan yang keluar dari puting saat tidak menyusui perlu segera diperiksa.",
                            "Kulit memerah, berkerut, atau seperti kulit jeruk" to
                                "Perubahan kulit payudara seperti memerah, berkerut, atau bertekstur seperti kulit jeruk perlu diperiksa.",
                            "Nyeri pada payudara." to
                                "Nyeri pada payudara yang menetap sebaiknya dikonsultasikan ke tenaga kesehatan.",
                            "Bengkak atau luka yang tidak kunjung sembuh" to
                                "Bengkak atau luka pada payudara yang tidak kunjung sembuh perlu segera diperiksa.",
                        ),
                    ),
                    Blok.Catatan(
                        "Tidak semua benjolan pasti kanker. Bila menemukan perubahan, luka yang tidak " +
                            "sembuh, atau cairan dari putting, segera konsultasi dengan tenaga Kesehatan.",
                    ),
                ),
            ),
            Bagian(
                id = "m2-sadari",
                judul = "Pemeriksaan Payudara Sendiri (SADARI)",
                ringkasan = "Melihat dan meraba payudara sendiri secara rutin.",
                ilustrasi = R.drawable.img_clay_sadari,
                keteranganIlustrasi = "Perempuan melakukan SADARI di depan cermin",
                isi = listOf(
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
                id = "m2-kapan-konsultasi",
                judul = "Kapan perlu konsultasi",
                ringkasan = "Tanda yang membuatmu harus segera menemui tenaga kesehatan.",
                ilustrasi = R.drawable.img_care_consultation,
                keteranganIlustrasi = "Tenaga kesehatan berkonsultasi dengan pasien",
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
        subjudul = "Pengobatan, jadwal kontrol, komunikasi, dan dukungan keluarga",
        ilustrasi = R.drawable.img_care_consultation,
        keteranganIlustrasi = "Tenaga kesehatan berkonsultasi dengan pasien",
        bagian = listOf(
            Bagian(
                id = "m3-pengobatan-utama",
                judul = "Jenis pengobatan: operasi, kemoterapi, terapi sinar",
                ringkasan = "Tiga pengobatan utama kanker payudara.",
                ilustrasi = R.drawable.img_care_consultation,
                keteranganIlustrasi = "Tenaga kesehatan berkonsultasi dengan pasien",
                isi = listOf(
                    Blok.Paragraf(
                        "Kenali jenis pengobatan kanker payudara serta cara menjalani jadwal, kontrol, " +
                            "dan komunikasi dengan tenaga Kesehatan",
                    ),
                    Blok.Kartu(
                        listOf(
                            "Operasi" to "Pembedahan untuk mengangkat jaringan kanker.",
                            "Kemoterapi" to "Pemberian obat untuk membunuh atau menghambat pertumbuhan sel kanker.",
                            "Terapi sinar" to "Penggunaan sinar (radiasi) untuk menghancurkan sel kanker pada area tertentu.",
                        ),
                    ),
                    Blok.Catatan("Pilihan pengobatan disesuaikan dengan kondisi tiap pasien."),
                ),
            ),
            Bagian(
                id = "m3-terapi-hormon-target",
                judul = "Terapi hormon dan terapi target",
                ringkasan = "Pengobatan yang menghambat hormon dan menyasar sel kanker.",
                ilustrasi = R.drawable.img_medical_anatomy,
                keteranganIlustrasi = "Ilustrasi penampang jaringan payudara dan sel",
                isi = listOf(
                    Blok.Kartu(
                        listOf(
                            "Terapi hormon" to "Pengobatan untuk menghambat hormon yang membantu pertumbuhan sel kanker.",
                            "Terapi target" to "Obat yang bekerja menyasar bagian tertentu sel kanker.",
                        ),
                    ),
                ),
            ),
            Bagian(
                id = "m3-jadwal-kontrol",
                judul = "Jadwal pengobatan dan control rutin",
                ringkasan = "Patuhi jadwal pengobatan dan lakukan kontrol rutin.",
                ilustrasi = R.drawable.img_guide_support,
                keteranganIlustrasi = "Perempuan mendapat dukungan saat belajar memakai aplikasi",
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
                id = "m3-komunikasi",
                judul = "Komunikasi dengan tenaga kesehatan",
                ringkasan = "Jangan ragu bertanya dan menyampaikan keluhan.",
                ilustrasi = R.drawable.img_care_consultation,
                keteranganIlustrasi = "Tenaga kesehatan berkonsultasi dengan pasien",
                isi = listOf(
                    Blok.Kartu(
                        listOf(
                            "Komunikasi dengan tenaga kesehatan" to "Jangan ragu bertanya dan menyampaikan keluhan.",
                        ),
                    ),
                ),
            ),
            Bagian(
                id = "m3-dukungan-keluarga",
                judul = "Dukungan keluarga",
                ringkasan = "Ajak keluarga mendampingi agar kamu tidak menjalaninya sendiri.",
                ilustrasi = R.drawable.img_guide_support,
                keteranganIlustrasi = "Perempuan mendapat dukungan saat belajar memakai aplikasi",
                isi = listOf(
                    Blok.Kartu(
                        listOf(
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
        subjudul = "Pola makan, aktivitas fisik, mengelola stres, dan istirahat",
        ilustrasi = R.drawable.img_clay_lifestyle_nutrition,
        keteranganIlustrasi = "Semangkuk sayur, buah, dan biji-bijian dengan segelas air",
        bagian = listOf(
            Bagian(
                id = "m4-pola-makan",
                judul = "Pola makan yang sehat",
                ringkasan = "Sayur, buah, dan protein; kurangi lemak dan cepat saji.",
                ilustrasi = R.drawable.img_clay_lifestyle_nutrition,
                keteranganIlustrasi = "Semangkuk sayur, buah, dan biji-bijian dengan segelas air",
                isi = listOf(
                    Blok.Paragraf("Banyak makan sayur, buah, dan protein. Kurangi makanan tinggi lemak dan cepat saji."),
                ),
            ),
            Bagian(
                id = "m4-aktivitas-fisik",
                judul = "Aktivitas fisik",
                ringkasan = "Olahraga ringan rutin sesuai kemampuan.",
                ilustrasi = R.drawable.img_clay_lifestyle_activity,
                keteranganIlustrasi = "Perempuan berjalan kaki di taman",
                isi = listOf(
                    Blok.Paragraf("Olahraga tingan rutin sesuai kemampuan, seperti berjalan kaki."),
                ),
            ),
            Bagian(
                id = "m4-mengelola-stres",
                judul = "Mengelola stress",
                ringkasan = "Tarik napas dalam, beribadah, berbagi cerita.",
                ilustrasi = R.drawable.img_clay_lifestyle_stress,
                keteranganIlustrasi = "Perempuan duduk tenang sambil menarik napas",
                isi = listOf(
                    Blok.Paragraf(
                        "Cara mengelola stress seperti tarik napas dalam, beribadah, atau berbagi cerita " +
                            "dengan keluarga atau teman",
                    ),
                ),
            ),
            Bagian(
                id = "m4-istirahat",
                judul = "Istirahat yang cukup",
                ringkasan = "Tidur cukup dan teratur untuk pemulihan tubuh.",
                ilustrasi = R.drawable.img_clay_lifestyle_rest,
                keteranganIlustrasi = "Kamar tidur yang tenang di malam hari",
                isi = listOf(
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

    fun bagian(modulId: Int, bagianId: String): Bagian? =
        modul(modulId)?.bagian?.firstOrNull { it.id == bagianId }

    /** Seluruh section_id, urut modul lalu bagian (18 bagian: 4/5/5/4). */
    val semuaBagianId: List<String> get() = semua.flatMap { m -> m.bagian.map { it.id } }

    val totalBagian: Int get() = semua.sumOf { it.bagian.size }

    /** Jumlah bagian modul yang sudah selesai. */
    fun jumlahSelesai(modul: Modul, selesai: Set<String>): Int = modul.bagian.count { it.id in selesai }

    fun modulSelesai(modul: Modul, selesai: Set<String>): Boolean =
        modul.bagian.all { it.id in selesai }

    /** Bagian pertama modul yang belum selesai; null bila modul tuntas. */
    fun bagianPertamaBelumSelesai(modul: Modul, selesai: Set<String>): Bagian? =
        modul.bagian.firstOrNull { it.id !in selesai }

    /**
     * Tujuan "Selesai & Lanjut" dari [kini]: bagian belum selesai berikutnya
     * (setelah kini, lalu dari awal modul bila yang tersisa di belakang);
     * bila modul sudah tuntas, bagian sesudah kini untuk membaca ulang.
     * Null berarti kini bagian terakhir dan modul tuntas: tampilkan pop-up.
     */
    fun bagianBerikutnya(modul: Modul, kini: Bagian, selesai: Set<String>): Bagian? {
        val i = modul.bagian.indexOf(kini)
        val belum = modul.bagian.filter { it.id !in selesai }
        if (belum.isNotEmpty()) {
            return belum.firstOrNull { modul.bagian.indexOf(it) > i } ?: belum.first()
        }
        return modul.bagian.getOrNull(i + 1)
    }

    /**
     * Sitasi lembar info gen (arahan pemilik 2026-12-12, paritas aplikasi lama).
     * Teks materi akan direvisi pemilik dalam bentuk ringkasan; sitasi ini
     * diletakkan di satu tempat agar mudah diganti bersama teksnya nanti.
     */
    val sitasiInfoGen: List<String> = listOf(
        "National Cancer Institute (2024)",
        "MedlinePlus (2020)",
    )

    /** Lembar info gen: butir-butir revisi Udin 2026-12-12, sitasi di dalam teks. */
    val infoGen: List<String> = listOf(
        "Gen adalah petunjuk kerja di dalam sel tubuh.",
        "BRCA1 dan BRCA2 membantu memperbaiki DNA (pembawa informasi gen) yang rusak " +
            "(National Cancer Institute, 2024).",
        "TP53 ibarat penjaga sel. Gen ini membantu mencegah sel membelah tanpa kendali. " +
            "Bila DNA rusak, sel diarahkan untuk diperbaiki atau dihancurkan (MedlinePlus, 2020).",
        "Bila gen-gen ini mengalami mutasi (perubahan yang merugikan), risiko kanker " +
            "payudara meningkat.",
        "Perubahan gen dapat diwariskan dari orang tua. Pada TP53, perubahan lebih sering " +
            "muncul selama hidup.",
    )

    /** Kotak Catatan di lembar info gen (revisi Udin 2026-12-12). */
    const val catatanInfoGen: String =
        "Tidak semua orang yang mewarisi perubahan gen BRCA1 atau BRCA2 akan terkena kanker."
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
