package id.ac.umpku.pakar.data.content

import androidx.annotation.DrawableRes
import id.ac.umpku.pakar.R

/**
 * Seluruh isi edukasi PAKAR (Fase 3 plan.md), dikunci dari dokumen revisi
 * materi. Isi hanya hidup di sini, tidak tersebar di layar. option_id bagian
 * adalah kunci progress di Supabase (learning_progress.option_id) dan dikunci
 * constraint migration supabase; jangan diganti setelah data pasien masuk.
 */
data class MaterialSection(
    val optionId: String,
    val title: String,
    val summary: String,
    @DrawableRes val imageRes: Int,
    val paragraphs: List<String> = emptyList(),
    val bullets: List<String> = emptyList(),
    val steps: List<String> = emptyList(),
    /** Butir akordeon (judul to isi), dipakai bagian tanda dan gejala. */
    val accordion: List<Pair<String, String>> = emptyList(),
    val note: String? = null,
    val citation: String? = null,
    /** Tampilkan tombol lembar info gen BRCA1/BRCA2/TP53. */
    val showGeneInfo: Boolean = false,
)

/** Satu pernyataan kuis Benar/Salah beserta kunci dan pembahasannya. */
data class QuizQuestion(
    val statement: String,
    /** true = kunci Benar, false = kunci Salah. */
    val answerKey: Boolean,
    val explanation: String,
)

/** Skor kuis; rumus dan kategori sama persis dengan trigger server. */
data class QuizScore(
    val correctCount: Int,
    val wrongCount: Int,
    val scorePercent: Double,
    val category: String,
)

data class MaterialModule(
    val id: Int,
    val title: String,
    val subtitle: String,
    val intro: String,
    @DrawableRes val imageRes: Int,
    val sections: List<MaterialSection>,
)

object PakarContent {
    val modules: List<MaterialModule> = listOf(
        MaterialModule(
            id = 1,
            title = "Kenali Kanker Payudara",
            subtitle = "Apa itu kanker payudara dan dampaknya",
            intro = "Kenali apa itu kanker payudara, peran gen, dan dampaknya " +
                "terhadap kualitas hidup pasien.",
            imageRes = R.drawable.img_medical_anatomy,
            sections = listOf(
                MaterialSection(
                    optionId = "m1-apa-itu",
                    title = "Apa itu kanker payudara?",
                    summary = "Keganasan dari jaringan payudara, terutama epitel " +
                        "duktus dan lobulus.",
                    imageRes = R.drawable.img_medical_anatomy,
                    paragraphs = listOf(
                        "Kanker payudara merupakan keganasan yang berasal dari " +
                            "jaringan payudara, terutama epitel duktus dan lobulus. " +
                            "Kondisi ini terjadi akibat mutasi genetik yang " +
                            "menyebabkan sel tumbuh abnormal secara cepat dan tidak " +
                            "terkendali.",
                        "Sel abnormal tersebut membentuk massa tumor, menginvasi " +
                            "jaringan sekitar, serta menyebar ke organ lain melalui " +
                            "pembuluh limfe dan darah (metastasis).",
                        "Kanker payudara juga merupakan kanker yang paling sering " +
                            "dialami perempuan dan menjadi salah satu penyebab utama " +
                            "kematian akibat kanker di dunia.",
                    ),
                ),
                MaterialSection(
                    optionId = "m1-gen-penyebab",
                    title = "Gen dan faktor penyebab",
                    summary = "Penyakit multifaktorial: gen BRCA1, BRCA2, TP53, " +
                        "lingkungan, dan pola makan.",
                    imageRes = R.drawable.img_clay_kenali_kondisi,
                    paragraphs = listOf(
                        "Kanker payudara merupakan penyakit multifaktorial yang " +
                            "dipengaruhi faktor genetik, seperti mutasi gen BRCA1, " +
                            "BRCA2, dan TP53, faktor lingkungan, serta pola makan.",
                        "Ketuk tombol info gen di bawah untuk mengenal peran ketiga " +
                            "gen tersebut.",
                    ),
                    showGeneInfo = true,
                ),
                MaterialSection(
                    optionId = "m1-kualitas-hidup",
                    title = "Dampak terhadap kualitas hidup",
                    summary = "Dampak fisik, psikologis, dan sosial bagi pasien.",
                    imageRes = R.drawable.img_care_consultation,
                    paragraphs = listOf(
                        "Kanker payudara tidak hanya berdampak pada kondisi fisik, " +
                            "tetapi juga pada kualitas hidup (quality of life) pasien, " +
                            "yaitu persepsi pasien terhadap kondisi hidupnya yang " +
                            "mencakup aspek fisik, psikologis, dan sosial.",
                        "Pasien dapat mengalami nyeri dan kelelahan, cemas, perubahan " +
                            "citra tubuh, serta gangguan aktivitas dan hubungan sosial.",
                        "Pengetahuan yang baik membantu pasien patuh dan terarah dalam " +
                            "pengobatan, sehingga edukasi penting untuk mendukung " +
                            "kualitas hidup pasien.",
                    ),
                ),
            ),
        ),
        MaterialModule(
            id = 2,
            title = "Kenali Kondisimu",
            subtitle = "Faktor risiko, gejala, SADARI, dan kapan konsultasi",
            intro = "Kenali faktor risiko dan tanda perubahan payudara, lakukan " +
                "SADARI, dan ketahui kapan perlu segera konsultasi.",
            imageRes = R.drawable.img_clay_kenali_kondisi,
            sections = listOf(
                MaterialSection(
                    optionId = "m2-faktor-risiko",
                    title = "Apa saja faktor risiko kanker payudara?",
                    summary = "Riwayat keluarga, kontrasepsi hormonal, menyusui, " +
                        "dan usia menarche dini.",
                    imageRes = R.drawable.img_clay_kenali_kondisi,
                    paragraphs = listOf(
                        "Kanker payudara dapat dipengaruhi oleh berbagai faktor, baik " +
                            "genetik, hormonal, maupun reproduksi. Beberapa faktor " +
                            "yang dapat meningkatkan risiko antara lain:",
                    ),
                    bullets = listOf(
                        "Riwayat keluarga dan genetik: memiliki anggota keluarga " +
                            "dengan riwayat kanker payudara dapat meningkatkan risiko " +
                            "hingga 7,8 kali, berkaitan dengan mutasi gen BRCA1, " +
                            "BRCA2, serta TP53.",
                        "Penggunaan kontrasepsi hormonal dikaitkan dengan peningkatan " +
                            "risiko hingga 5,6 kali. Paparan hormon dapat memengaruhi " +
                            "pertumbuhan sel pada jaringan payudara.",
                        "Riwayat menyusui: wanita yang tidak menyusui atau menyusui " +
                            "kurang dari 6–12 bulan memiliki risiko hingga 4,5 kali " +
                            "lebih besar. Menyusui membantu mengurangi paparan " +
                            "hormon estrogen.",
                        "Usia menarche dini: menstruasi pertama sebelum usia 12 tahun " +
                            "dapat meningkatkan risiko hingga 3,4 kali karena paparan " +
                            "hormon estrogen lebih awal dan berlangsung lebih lama.",
                    ),
                    citation = "Sofa et al. (2024)",
                    showGeneInfo = true,
                ),
                MaterialSection(
                    optionId = "m2-faktor-lain",
                    title = "Faktor hormonal, reproduksi, dan gaya hidup",
                    summary = "Faktor lain yang perlu kamu kenali, sebagian bisa diubah.",
                    imageRes = R.drawable.img_clay_lifestyle_activity,
                    paragraphs = listOf("Faktor hormonal dan reproduksi:"),
                    bullets = listOf(
                        "Menstruasi pertama usia dini",
                        "Menopause terlambat",
                        "Tidak menyusui",
                        "Kontrasepsi jangka panjang",
                        "Penggunaan terapi sulih estrogen",
                        "Faktor gaya hidup yang dapat diubah: merokok, konsumsi " +
                            "alkohol, makanan cepat saji dan tinggi lemak, kurang " +
                            "aktivitas fisik",
                    ),
                    note = "Memiliki faktor risiko tidak berarti pasti terkena kanker " +
                        "payudara. Tetap lakukan SADARI dan periksa ke tenaga kesehatan.",
                ),
                MaterialSection(
                    optionId = "m2-tanda-gejala",
                    title = "Tanda dan gejala",
                    summary = "Perubahan payudara yang perlu diperhatikan.",
                    imageRes = R.drawable.img_medical_anatomy,
                    paragraphs = listOf("Perubahan payudara yang perlu diperhatikan:"),
                    accordion = listOf(
                        "Benjolan pada payudara" to
                            "Benjolan baru pada payudara atau ketiak perlu diperiksa " +
                            "ke tenaga kesehatan.",
                        "Ukuran, bentuk, atau kesimetrisan berubah" to
                            "Perubahan ukuran atau bentuk salah satu payudara yang " +
                            "tidak biasa perlu diperhatikan.",
                        "Puting tertarik ke dalam" to
                            "Puting yang tertarik ke dalam, padahal sebelumnya tidak, " +
                            "adalah tanda yang perlu dikonsultasikan.",
                        "Cairan keluar dari puting" to
                            "Cairan yang keluar dari puting saat tidak menyusui perlu " +
                            "segera diperiksa.",
                        "Kulit memerah, berkerut, atau seperti kulit jeruk" to
                            "Perubahan kulit payudara seperti memerah, berkerut, atau " +
                            "bertekstur seperti kulit jeruk perlu diperiksa.",
                        "Nyeri pada payudara" to
                            "Nyeri pada payudara yang menetap sebaiknya " +
                            "dikonsultasikan ke tenaga kesehatan.",
                    ),
                    note = "Tidak semua benjolan pasti kanker. Bila menemukan " +
                        "perubahan, luka yang tidak sembuh, atau cairan dari puting, " +
                        "segera konsultasi dengan tenaga kesehatan.",
                ),
                MaterialSection(
                    optionId = "m2-sadari",
                    title = "Pemeriksaan Payudara Sendiri (SADARI)",
                    summary = "Melihat dan meraba payudara sendiri secara rutin.",
                    imageRes = R.drawable.img_clay_sadari,
                    paragraphs = listOf(
                        "SADARI adalah melihat dan meraba payudara sendiri secara " +
                            "rutin. Dengan SADARI, kamu mengenal kondisi payudaramu " +
                            "yang normal sehingga lebih mudah menyadari bila ada " +
                            "perubahan.",
                    ),
                    steps = listOf(
                        "Berdiri di depan cermin, perhatikan bentuk, ukuran, kulit, " +
                            "dan puting kedua payudara.",
                        "Angkat kedua tangan ke atas kepala, lalu perhatikan kembali " +
                            "apakah ada perubahan.",
                        "Raba dengan ujung jari dirapatkan, raba seluruh bagian " +
                            "payudara dengan gerakan memutar ke ketiak.",
                        "Perhatikan puting apakah ada cairan keluar saat tidak menyusui.",
                        "Ulangi perabaan sambil berbaring.",
                    ),
                ),
                MaterialSection(
                    optionId = "m2-kapan-konsultasi",
                    title = "Kapan perlu konsultasi",
                    summary = "Tanda yang membuatmu harus segera menemui tenaga kesehatan.",
                    imageRes = R.drawable.img_care_consultation,
                    paragraphs = listOf(
                        "Segera temui tenaga kesehatan (puskesmas, klinik, atau rumah " +
                            "sakit) bila kamu menemukan:",
                    ),
                    bullets = listOf(
                        "Benjolan pada payudara atau ketiak",
                        "Perubahan ukuran, bentuk, atau kesimetrian payudara",
                        "Puting tertarik ke dalam",
                        "Cairan keluar dari puting saat tidak menyusui",
                        "Kulit memerah, berkerut, atau seperti kulit jeruk",
                        "Bengkak atau luka yang tidak kunjung sembuh",
                    ),
                    note = "Jangan menunda. Pemeriksaan lebih awal membantu tenaga " +
                        "kesehatan menemukan langkah yang tepat untukmu.",
                ),
            ),
        ),
        MaterialModule(
            id = 3,
            title = "Perawatan dan Dukungan",
            subtitle = "Pengobatan, jadwal kontrol, dan dukungan keluarga",
            intro = "Kenali jenis pengobatan kanker payudara serta cara menjalani " +
                "jadwal, kontrol, dan komunikasi dengan tenaga kesehatan.",
            imageRes = R.drawable.img_care_consultation,
            sections = listOf(
                MaterialSection(
                    optionId = "m3-pengobatan-utama",
                    title = "Jenis pengobatan: operasi, kemoterapi, terapi sinar",
                    summary = "Tiga pengobatan utama kanker payudara.",
                    imageRes = R.drawable.img_care_consultation,
                    bullets = listOf(
                        "Operasi: pembedahan untuk mengangkat jaringan kanker.",
                        "Kemoterapi: pemberian obat untuk membunuh atau menghambat " +
                            "pertumbuhan sel kanker.",
                        "Terapi sinar: penggunaan sinar (radiasi) untuk menghancurkan " +
                            "sel kanker pada area tertentu.",
                    ),
                    note = "Pilihan pengobatan disesuaikan dengan kondisi tiap pasien.",
                    citation = "Winarti et al. (2026); Muna et al. (2025); " +
                        "Xiong et al. (2025)",
                ),
                MaterialSection(
                    optionId = "m3-terapi-hormon-target",
                    title = "Terapi hormon dan terapi target",
                    summary = "Pengobatan yang menghambat hormon dan menyasar sel kanker.",
                    imageRes = R.drawable.img_medical_anatomy,
                    bullets = listOf(
                        "Terapi hormon: pengobatan untuk menghambat hormon yang " +
                            "membantu pertumbuhan sel kanker.",
                        "Terapi target: obat yang bekerja menyasar bagian tertentu " +
                            "sel kanker.",
                    ),
                    note = "Pilihan pengobatan disesuaikan dengan kondisi tiap pasien.",
                    citation = "Winarti et al. (2026); Muna et al. (2025); " +
                        "Xiong et al. (2025)",
                ),
                MaterialSection(
                    optionId = "m3-jadwal-kontrol",
                    title = "Jadwal pengobatan dan kontrol rutin",
                    summary = "Patuhi jadwal pengobatan dan lakukan kontrol rutin.",
                    imageRes = R.drawable.img_guide_support,
                    bullets = listOf(
                        "Jadwal pengobatan: patuhi jadwal sesuai anjuran dokter.",
                        "Kontrol rutin: lakukan pemeriksaan secara rutin.",
                    ),
                    citation = "Winarti et al. (2026); Muna et al. (2025); " +
                        "Xiong et al. (2025)",
                ),
                MaterialSection(
                    optionId = "m3-komunikasi",
                    title = "Komunikasi dengan tenaga kesehatan",
                    summary = "Jangan ragu bertanya dan menyampaikan keluhan.",
                    imageRes = R.drawable.img_care_consultation,
                    paragraphs = listOf(
                        "Jangan ragu bertanya dan menyampaikan keluhan kepada tenaga " +
                            "kesehatan yang merawatmu. Pertanyaan dan keluhanmu " +
                            "membantu mereka menentukan langkah perawatan yang tepat.",
                    ),
                    citation = "Winarti et al. (2026); Muna et al. (2025); " +
                        "Xiong et al. (2025)",
                ),
                MaterialSection(
                    optionId = "m3-dukungan-keluarga",
                    title = "Dukungan keluarga",
                    summary = "Ajak keluarga mendampingi agar tidak menjalaninya sendiri.",
                    imageRes = R.drawable.img_guide_support,
                    paragraphs = listOf(
                        "Ajak keluarga mendampingi agar kamu tidak menjalaninya " +
                            "sendiri. Dukungan keluarga membantu menjalani pengobatan " +
                            "dan menjaga semangatmu.",
                    ),
                    citation = "Winarti et al. (2026); Muna et al. (2025); " +
                        "Xiong et al. (2025)",
                ),
            ),
        ),
        MaterialModule(
            id = 4,
            title = "Gaya Hidup dan Kesejahteraan",
            subtitle = "Pola makan, aktivitas fisik, stres, dan istirahat",
            intro = "Gaya hidup sehat membantu proses pengobatan dan meningkatkan " +
                "kualitas hidup.",
            imageRes = R.drawable.img_clay_lifestyle_nutrition,
            sections = listOf(
                MaterialSection(
                    optionId = "m4-pola-makan",
                    title = "Pola makan yang sehat",
                    summary = "Sayur, buah, dan protein; kurangi lemak dan cepat saji.",
                    imageRes = R.drawable.img_clay_lifestyle_nutrition,
                    paragraphs = listOf(
                        "Banyak makan sayur, buah, dan protein. Kurangi makanan " +
                            "tinggi lemak dan cepat saji.",
                    ),
                    note = "Hidup sehat membantu proses pengobatan dan meningkatkan " +
                        "kualitas hidup.",
                    citation = "Sofa et al. (2024)",
                ),
                MaterialSection(
                    optionId = "m4-aktivitas-fisik",
                    title = "Aktivitas fisik",
                    summary = "Olahraga ringan rutin sesuai kemampuan.",
                    imageRes = R.drawable.img_clay_lifestyle_activity,
                    paragraphs = listOf(
                        "Olahraga ringan rutin sesuai kemampuan, seperti berjalan kaki.",
                    ),
                    note = "Hidup sehat membantu proses pengobatan dan meningkatkan " +
                        "kualitas hidup.",
                    citation = "Sofa et al. (2024)",
                ),
                MaterialSection(
                    optionId = "m4-mengelola-stres",
                    title = "Mengelola stres",
                    summary = "Tarik napas dalam, beribadah, berbagi cerita.",
                    imageRes = R.drawable.img_clay_lifestyle_stress,
                    paragraphs = listOf(
                        "Cara mengelola stres seperti tarik napas dalam, beribadah, " +
                            "atau berbagi cerita dengan keluarga atau teman.",
                    ),
                    note = "Hidup sehat membantu proses pengobatan dan meningkatkan " +
                        "kualitas hidup.",
                    citation = "Sofa et al. (2024)",
                ),
                MaterialSection(
                    optionId = "m4-istirahat",
                    title = "Istirahat yang cukup",
                    summary = "Tidur cukup dan teratur untuk pemulihan tubuh.",
                    imageRes = R.drawable.img_clay_lifestyle_rest,
                    paragraphs = listOf(
                        "Tidur cukup dan teratur untuk membantu pemulihan tubuh.",
                    ),
                    note = "Hidup sehat membantu proses pengobatan dan meningkatkan " +
                        "kualitas hidup.",
                    citation = "Sofa et al. (2024)",
                ),
            ),
        ),
    )

    val totalSections: Int get() = modules.sumOf { it.sections.size }

    fun module(id: Int): MaterialModule? = modules.firstOrNull { it.id == id }

    fun section(optionId: String): Pair<MaterialModule, MaterialSection>? {
        for (module in modules) {
            val section = module.sections.firstOrNull { it.optionId == optionId }
            if (section != null) return module to section
        }
        return null
    }

    /** Bagian pertama yang belum selesai, urut modul lalu bagian. */
    fun firstIncomplete(completed: Set<String>): Pair<MaterialModule, MaterialSection>? {
        for (module in modules) {
            for (section in module.sections) {
                if (section.optionId !in completed) return module to section
            }
        }
        return null
    }

    val geneInfo: List<Pair<String, String>> = listOf(
        "BRCA1" to "Gen penekan tumor. Mutasinya meningkatkan risiko kanker " +
            "payudara dan dapat diturunkan dalam keluarga.",
        "BRCA2" to "Gen penekan tumor lain yang berperan memperbaiki kerusakan DNA. " +
            "Mutasinya juga meningkatkan risiko kanker payudara.",
        "TP53" to "Gen penjaga genom yang mengatur pertumbuhan sel. Mutasinya " +
            "berkaitan dengan pertumbuhan sel yang tidak terkendali.",
    )

    /**
     * Daftar sumber final hasil riset mendalam 2026-12-12
     * (docs/sumber-referensi-riset.md). Samad 2025 dan Muna 2025 dihapus
     * karena tidak terverifikasi; Winarti 2026 dikoreksi menjadi
     * Winata & Winarti 2026. Sitasi lengkap format APA 7.
     */
    val references: List<String> = listOf(
        "American Cancer Society. (2026). Breast cancer. " +
            "https://www.cancer.org/cancer/types/breast-cancer.html",
        "International Agency for Research on Cancer. (2024). Indonesia " +
            "fact sheet (Globocan 2022). Global Cancer Observatory. " +
            "https://gco.iarc.fr/today",
        "Kementerian Kesehatan Republik Indonesia. (2022). Cegah kanker " +
            "payudara dengan Sadari dan Sadanis. " +
            "http://kemkes.go.id/id/cegah-kanker-payudara-dengan-sadari-dan-sadanis",
        "Kementerian Kesehatan Republik Indonesia. (2022). SADARI untuk " +
            "deteksi dini kanker payudara. Direktorat Jenderal Kesehatan " +
            "Lanjutan. https://keslan.kemkes.go.id/view_artikel/669/" +
            "sadari-untuk-deteksi-dini-kanker-payudara",
        "Khaerunnisa, A. B., Latief, S., Syahruddin, F. I., Royani, I., & " +
            "Juhamran, R. P. (2023). Hubungan tingkat pengetahuan dan sikap " +
            "terhadap deteksi dini kanker payudara pada pegawai RS Ibnu " +
            "Sina Makassar. Fakumi Medical Journal, 3(9), 685-694. " +
            "https://doi.org/10.33096/fmj.v3i9.291",
        "Khayati, N., Rejeki, S., Machmudah, M., Pawestri, P., Armiyati, " +
            "Y., & Sianturi, R. (2021). Upaya peningkatan pengetahuan dan " +
            "keterampilan remaja untuk deteksi dini kanker payudara " +
            "melalui pemeriksaan payudara sendiri (SADARI). SALUTA, 1(1), " +
            "25-30. https://doi.org/10.26714/sjpkm.v1i1.8682",
        "MedlinePlus. (n.d.). Breast cancer. U.S. National Library of " +
            "Medicine. https://medlineplus.gov/breastcancer.html",
        "National Cancer Institute. (n.d.). What is breast cancer? U.S. " +
            "National Institutes of Health. " +
            "https://www.cancer.gov/types/breast/what-is-breast-cancer",
        "Sofa, T., Wardiyah, A., & Rilyani, R. (2024). Faktor risiko " +
            "kanker payudara pada wanita. Jurnal Penelitian Perawat " +
            "Profesional, 6(2).",
        "Sugiharto, S. (2014). Hubungan antara pengetahuan kanker " +
            "payudara dengan perilaku SADARI [Skripsi, Universitas " +
            "Katolik Widya Mandala Surabaya]. Sumber soal kuis, diadaptasi.",
        "Winata, R. B., & Winarti, R. (2026). Pengaruh health education " +
            "pemeriksaan payudara sendiri (SADARI) terhadap pengetahuan " +
            "dan praktik deteksi dini kanker payudara di PP Darul Amanah " +
            "Sukorejo Kendal. The Journal General Health and " +
            "Pharmaceutical Sciences Research, 4(1), 13-24. " +
            "https://doi.org/10.57213/tjghpsr.v4i1.1032",
        "World Health Organization. (2026). Breast cancer [Fact sheet]. " +
            "https://www.who.int/news-room/fact-sheets/detail/breast-cancer",
        "Xiong, X., Zheng, L.-W., Ding, Y., Chen, Y.-F., Cai, Y.-W., " +
            "Wang, L.-P., Huang, L., Liu, C.-C., Shao, Z.-M., & Yu, K.-D. " +
            "(2025). Breast cancer: Pathogenesis and treatments. Signal " +
            "Transduction and Targeted Therapy, 10, Article 49. " +
            "https://doi.org/10.1038/s41392-024-02108-4",
    )

    /**
     * 14 pernyataan kuis dari dokumen revisi (diadaptasi dari Sugiharto 2014).
     * Kunci Salah hanya item 2, 9, 12; sisanya Benar. Kunci yang sama dikunci
     * di trigger score_quiz_attempt() Supabase — ubah keduanya bersamaan.
     */
    val quizQuestions: List<QuizQuestion> = listOf(
        QuizQuestion(
            "Keluarnya cairan saat tidak menyusui pada puting payudara " +
                "merupakan tanda dari kanker payudara",
            true,
            "Cairan yang keluar dari puting saat tidak menyusui adalah tanda " +
                "perubahan yang perlu segera diperiksa ke tenaga kesehatan.",
        ),
        QuizQuestion(
            "Adanya benjolan pada payudara merupakan tanda pasti kanker payudara",
            false,
            "Tidak semua benjolan pasti kanker, tetapi benjolan baru tetap " +
                "perlu diperiksa ke tenaga kesehatan.",
        ),
        QuizQuestion(
            "Bengkak dan luka yang tidak sembuh-sembuh pada payudara " +
                "merupakan tanda dari kanker payudara",
            true,
            "Bengkak atau luka pada payudara yang tidak kunjung sembuh adalah " +
                "tanda yang harus segera dikonsultasikan.",
        ),
        QuizQuestion(
            "Menyusui menurunkan risiko kanker payudara",
            true,
            "Menyusui membantu mengurangi paparan hormon estrogen, sehingga " +
                "menurunkan risiko kanker payudara.",
        ),
        QuizQuestion(
            "Salah satu keluarga yang pernah sakit kanker payudara merupakan " +
                "risiko terjadinya kanker payudara",
            true,
            "Riwayat keluarga dengan kanker payudara meningkatkan risiko, " +
                "berkaitan dengan faktor keturunan dan mutasi gen.",
        ),
        QuizQuestion(
            "Mual muntah merupakan akibat dari kemoterapi",
            true,
            "Mual dan muntah adalah efek samping yang dapat muncul akibat " +
                "kemoterapi; sampaikan keluhanmu ke tenaga kesehatan.",
        ),
        QuizQuestion(
            "Olahraga merupakan salah satu pencegahan kanker payudara",
            true,
            "Aktivitas fisik dan olahraga ringan rutin adalah gaya hidup " +
                "sehat yang membantu pencegahan.",
        ),
        QuizQuestion(
            "Terapi sinar merupakan salah satu penanganan kanker payudara",
            true,
            "Terapi sinar memakai radiasi untuk menghancurkan sel kanker " +
                "pada area tertentu.",
        ),
        QuizQuestion(
            "Penanganan kanker payudara adalah dengan operasi saja",
            false,
            "Selain operasi ada kemoterapi, terapi sinar, terapi hormon, dan " +
                "terapi target; pilihan disesuaikan kondisi tiap pasien.",
        ),
        QuizQuestion(
            "Kemoterapi merupakan salah satu penanganan kanker payudara",
            true,
            "Kemoterapi adalah pemberian obat untuk membunuh atau menghambat " +
                "pertumbuhan sel kanker.",
        ),
        QuizQuestion(
            "Pemeriksaan payudara sendiri adalah melihat dan memeriksa " +
                "payudara sendiri setiap bulan",
            true,
            "SADARI dilakukan rutin setiap bulan dengan melihat dan meraba " +
                "payudara sendiri.",
        ),
        QuizQuestion(
            "Pemeriksaan payudara sendiri secara rutin, tidak dapat " +
                "mengetahui perubahan payudara",
            false,
            "SADARI rutin justru membantu mengenali kondisi normal payudara " +
                "sehingga perubahan lebih mudah disadari.",
        ),
        QuizQuestion(
            "Pemeriksaan payudara sendiri bermanfaat untuk pencegahan " +
                "kanker payudara",
            true,
            "SADARI bermanfaat mengenali perubahan lebih awal sehingga " +
                "pemeriksaan ke tenaga kesehatan tidak terlambat.",
        ),
        QuizQuestion(
            "Pemeriksaan payudara sendiri mengajarkan perempuan untuk " +
                "mengetahui payudara normal",
            true,
            "Dengan SADARI kamu mengenal kondisi payudaramu yang normal dan " +
                "lebih peka bila ada perubahan.",
        ),
    )

    /**
     * Hitung skor lokal untuk pratinjau/tes. Skor resmi tetap dari server:
     * trigger menghitung ulang dari answers dan mengabaikan kiriman klien.
     * Kategori dokumen revisi: Baik 76–100, Cukup 56–75, Kurang <56.
     */
    fun scoreQuiz(answers: List<Boolean>): QuizScore {
        require(answers.size == quizQuestions.size) {
            "answers harus ${quizQuestions.size} boolean"
        }
        val correct = answers.indices.count {
            answers[it] == quizQuestions[it].answerKey
        }
        val percent = Math.round(correct * 100.0 / quizQuestions.size * 100) / 100.0
        val category = when {
            percent >= 76 -> "Baik"
            percent >= 56 -> "Cukup"
            else -> "Kurang"
        }
        return QuizScore(correct, quizQuestions.size - correct, percent, category)
    }

    /** Teks Sumber & catatan versi revisi, tampil di beranda. */
    const val SOURCES_AND_NOTES: String =
        "Materi dalam aplikasi ini disusun dari sumber ilmiah yang tercantum pada " +
            "halaman Sumber. Daftar sumber lengkap mengikuti Daftar Pustaka " +
            "proposal dan divalidasi oleh ahli sebelum penelitian dimulai. SADARI " +
            "membantu mengenali perubahan pada payudara, tetapi bukan pengganti " +
            "pemeriksaan atau diagnosis oleh tenaga kesehatan. Kuis 14 pernyataan " +
            "merupakan alat ukur pengetahuan dalam penelitian ini, bukan alat " +
            "diagnosis."

    /** Pencarian referensi di halaman Sumber; kosong berarti tampilkan semua. */
    fun searchReferences(query: String): List<String> {
        val needle = query.trim().lowercase()
        if (needle.isEmpty()) return references
        return references.filter { it.lowercase().contains(needle) }
    }

    /** Bantuan: pertanyaan yang sering muncul, dijawab singkat dan jujur. */
    val helpItems: List<Pair<String, String>> = listOf(
        "Apakah PAKAR butuh internet?" to
            "Ya. PAKAR online only supaya kemajuan belajar dan hasil kuismu " +
            "langsung tercatat di server. Tanpa koneksi, aplikasi menampilkan " +
            "layar tidak ada koneksi dan kamu bisa mencoba lagi.",
        "Bagaimana cara belajarnya?" to
            "Buka tab Materi, baca tiap bagian sampai bawah, lalu ketuk " +
            "\u201cSelesai & Lanjut\u201d. Kemajuanmu tersimpan otomatis dan bisa " +
            "dilihat di tab Progress.",
        "Kapan kuis bisa dikerjakan?" to
            "Kapan saja dan berulang kali. Skor pengerjaan pertamamu yang " +
            "dipakai untuk analisis penelitian; pengerjaan berikutnya " +
            "tercatat sebagai riwayat belajar.",
        "Data apa saja yang dikumpulkan?" to
            "Hanya nama, email, waktu selesai modul, serta jawaban dan skor " +
            "kuis. Data hanya dilihat pemilik aplikasi untuk edukasi dan " +
            "penelitian.",
        "Lupa password, bagaimana?" to
            "Di layar Masuk ketuk \u201cLupa password?\u201d, masukkan email yang " +
            "kamu pakai mendaftar, lalu buka tautan yang dikirim ke emailmu.",
        "Apakah PAKAR bisa mendiagnosis?" to
            "Tidak. PAKAR adalah aplikasi edukasi. SADARI membantu mengenali " +
            "perubahan payudara, tetapi bukan pengganti pemeriksaan atau " +
            "diagnosis oleh tenaga kesehatan. Bila ada keluhan, segera " +
            "periksa ke fasilitas kesehatan.",
        "Bagaimana meminta hapus akun dan data?" to
            "Sampaikan ke petugas yang mendampingimu atau pemilik " +
            "aplikasi dan sebutkan email akunmu. Pemilik menghapus akun " +
            "beserta nama, kemajuan belajar, dan hasil kuismu dari " +
            "server, lalu mengabari kamu bila selesai.",
    )

    /** Teks Tentang; disclaimer yang sama dengan Sumber & catatan. */
    const val ABOUT_TEXT: String =
        "PAKAR (Platform Aplikasi Kanker) adalah aplikasi edukasi kanker " +
            "payudara untuk pasien: empat modul materi dan kuis 14 pernyataan " +
            "untuk menguji pemahaman. Materi disusun dari sumber ilmiah pada " +
            "halaman Sumber dan divalidasi ahli sebelum penelitian dimulai. " +
            "Aplikasi ini bersifat edukasi dan bukan pengganti pemeriksaan, " +
            "diagnosis, atau pengobatan oleh tenaga kesehatan."
}
