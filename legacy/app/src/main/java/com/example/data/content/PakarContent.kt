package com.example.data.content

enum class IllustrationType {
    MEDICAL_ANATOMY,
    KENALI_KONDISIMU,
    SADARI_STEPS,
    CARE_CONSULTATION,
    LIFESTYLE_NUTRITION,
    LIFESTYLE_ACTIVITY,
    LIFESTYLE_STRESS,
    LIFESTYLE_REST
}

data class ExpandableSymptom(
    val id: String,
    val number: Int,
    val title: String,
    val description: String
)

data class MaterialOption(
    val id: String,
    val moduleId: Int,
    val orderIndex: Int,
    val title: String,
    val summary: String,
    val introParagraph: String? = null,
    val points: List<String> = emptyList(),
    val numberedSteps: List<String> = emptyList(),
    val note: String? = null,
    val citations: List<String> = emptyList(),
    val illustrationType: IllustrationType,
    val hasGeneModal: Boolean = false,
    val expandableSymptoms: List<ExpandableSymptom> = emptyList()
)

data class MaterialModule(
    val id: Int,
    val title: String,
    val bannerIntro: String,
    val bannerIllustration: IllustrationType,
    val options: List<MaterialOption>
)

data class GeneInfoContent(
    val buttonLabel: String,
    val title: String,
    val points: List<String>,
    val note: String,
    val citations: List<String>
)

data class QuizQuestion(
    val number: Int,
    val statement: String,
    val correctAnswer: Boolean
)

data class ReferenceItem(
    val id: Int,
    val citationText: String
)

object PakarContent {
    const val TOTAL_SECTIONS = 5 // 4 materi + 1 kuis

    val guideSteps = listOf(
        "Mulai dari Beranda. Ketuk Mulai Belajar atau pilih materi yang kamu butuhkan.",
        "Baca Materi. Baca setiap materi sampai selesai. Kamu boleh membacanya berulang kali.",
        "Kerjakan Kuis. Setelah membaca materi, kerjakan kuis 14 pernyataan Benar/Salah untuk menguji pemahamanmu.",
        "Pantau Progress. Lihat materi yang sudah dan belum kamu pelajari melalui halaman Progress."
    )

    val geneInfo = GeneInfoContent(
        buttonLabel = "Apa itu gen BRCA1, BRCA2, dan TP53?",
        title = "Mengenal Gen BRCA1, BRCA2, dan TP53",
        points = listOf(
            "Gen adalah petunjuk kerja di dalam sel tubuh.",
            "BRCA1 dan BRCA2 membantu memperbaiki DNA (pembawa informasi gen) yang rusak (National Cancer Institute, 2024).",
            "TP53 ibarat penjaga sel. Gen ini membantu mencegah sel membelah tanpa kendali. Bila DNA rusak, sel diarahkan untuk diperbaiki atau dihancurkan (MedlinePlus, 2020).",
            "Bila gen-gen ini mengalami mutasi (perubahan yang merugikan), risiko kanker payudara meningkat.",
            "Perubahan gen dapat diwariskan dari orang tua. Pada TP53, perubahan lebih sering muncul selama hidup."
        ),
        note = "Catatan: Tidak semua orang yang mewarisi perubahan gen BRCA1 atau BRCA2 akan terkena kanker.",
        citations = listOf("National Cancer Institute (2024)", "MedlinePlus (2020)")
    )

    val symptomsList = listOf(
        ExpandableSymptom("s1", 1, "Benjolan", "Benjolan: dapat teraba keras dengan batas tidak tegas."),
        ExpandableSymptom("s2", 2, "Bentuk dan ukuran", "Bentuk dan ukuran: payudara membengkak atau tidak simetris."),
        ExpandableSymptom("s3", 3, "Puting dan areola", "Puting dan areola: puting tertarik ke dalam, berubah bentuk, atau berkerak."),
        ExpandableSymptom("s4", 4, "Cairan dari puting", "Cairan dari puting: bening, bercampur darah, atau bernanah dan berbau."),
        ExpandableSymptom("s5", 5, "Kulit", "Kulit: memerah, berkerut, menebal, atau seperti kulit jeruk."),
        ExpandableSymptom("s6", 6, "Nyeri", "Nyeri: nyeri menetap atau terasa tertarik."),
        ExpandableSymptom("s7", 7, "Luka dan benjolan ketiak", "Luka dan benjolan ketiak: luka tidak kunjung sembuh atau ada benjolan di ketiak.")
    )

    val modules: List<MaterialModule> = listOf(
        MaterialModule(
            id = 1,
            title = "Kenali Kanker Payudara",
            bannerIntro = "Pelajari pengertian, alasan pentingnya deteksi dini, proses terjadinya, dan dampaknya terhadap kualitas hidup.",
            bannerIllustration = IllustrationType.MEDICAL_ANATOMY,
            options = listOf(
                MaterialOption(
                    id = "m1_p1",
                    moduleId = 1,
                    orderIndex = 1,
                    title = "Apa itu kanker payudara?",
                    summary = "Kanker payudara adalah keganasan pada jaringan payudara, terutama saluran susu (duktus) dan kelenjar susu (lobulus).",
                    points = listOf(
                        "Kanker payudara adalah keganasan pada jaringan payudara, terutama saluran susu (duktus) dan kelenjar susu (lobulus).",
                        "Terjadi karena mutasi gen, sehingga sel tumbuh tidak normal dan tidak terkendali.",
                        "Dipengaruhi faktor genetik (BRCA1, BRCA2, TP53), lingkungan, dan pola makan (Khaerunnisa et al., 2023).",
                        "Kanker yang paling sering dialami perempuan (Samad et al., 2025)."
                    ),
                    citations = listOf("Khaerunnisa et al. (2023)", "Samad et al. (2025)"),
                    illustrationType = IllustrationType.MEDICAL_ANATOMY,
                    hasGeneModal = true
                ),
                MaterialOption(
                    id = "m1_p2",
                    moduleId = 1,
                    orderIndex = 2,
                    title = "Mengapa penting diketahui?",
                    summary = "Kanker yang ditemukan pada stadium awal lebih mudah diobati dan SADARI membantu menemukan perubahan lebih awal.",
                    points = listOf(
                        "Salah satu penyebab utama kematian akibat kanker di dunia (Samad et al., 2025).",
                        "Kanker yang ditemukan pada stadium awal lebih mudah diobati.",
                        "SADARI membantu menemukan perubahan lebih awal (Susanti et al., 2024).",
                        "Pengetahuan yang baik membantu pasien patuh dan terarah dalam pengobatan (Xiong et al., 2025)."
                    ),
                    citations = listOf("Samad et al. (2025)", "Susanti et al. (2024)", "Xiong et al. (2025)"),
                    illustrationType = IllustrationType.KENALI_KONDISIMU
                ),
                MaterialOption(
                    id = "m1_p3",
                    moduleId = 1,
                    orderIndex = 3,
                    title = "Proses terjadinya",
                    summary = "Sel normal pada saluran atau kelenjar susu bermutasi, tumbuh tidak terkendali, lalu membentuk tumor hingga dapat menyebar.",
                    numberedSteps = listOf(
                        "Sel normal pada saluran atau kelenjar susu mengalami mutasi.",
                        "Sel tumbuh tidak terkendali dan membentuk tumor di tempat asal (in situ).",
                        "Sel menembus jaringan sekitar (invasif).",
                        "Sel dapat menyebar ke kelenjar getah bening, tulang, paru, hati, dan otak."
                    ),
                    note = "Tingkat penyakit disebut stadium, dari 0 sampai IV (Winarti et al., 2026).",
                    citations = listOf("Winarti et al. (2026)"),
                    illustrationType = IllustrationType.MEDICAL_ANATOMY
                ),
                MaterialOption(
                    id = "m1_p4",
                    moduleId = 1,
                    orderIndex = 4,
                    title = "Bagaimana Dampak Kanker Payudara terhadap Kualitas Hidup Pasien?",
                    summary = "Kanker payudara berdampak secara fisik, psikologis, maupun sosial sehingga edukasi penting untuk mendukung kualitas hidup.",
                    points = listOf(
                        "Fisik: nyeri dan kelelahan (Muna et al., 2025).",
                        "Psikologis: cemas dan perubahan citra tubuh.",
                        "Sosial: gangguan aktivitas dan hubungan sosial.",
                        "Edukasi penting untuk mendukung kualitas hidup (Xiong et al., 2025)."
                    ),
                    citations = listOf("Muna et al. (2025)", "Xiong et al. (2025)"),
                    illustrationType = IllustrationType.CARE_CONSULTATION
                )
            )
        ),
        MaterialModule(
            id = 2,
            title = "Kenali Kondisimu",
            bannerIntro = "Pahami faktor risiko, tanda dan gejala, langkah pemeriksaan payudara sendiri (SADARI), serta kapan perlu berkonsultasi.",
            bannerIllustration = IllustrationType.KENALI_KONDISIMU,
            options = listOf(
                MaterialOption(
                    id = "m2_p1",
                    moduleId = 2,
                    orderIndex = 1,
                    title = "Faktor risiko kanker payudara",
                    summary = "Ada faktor risiko yang dapat diubah melalui gaya hidup dan faktor yang tidak dapat diubah seperti genetik dan biologis.",
                    introParagraph = "Ada faktor yang dapat diubah (gaya hidup) dan yang tidak dapat diubah (genetik dan biologis) (Sofa et al., 2024).",
                    points = listOf(
                        "Riwayat keluarga: risiko 7,8 kali lebih besar, berkaitan dengan mutasi gen seperti p53, BRCA1, atau BRCA2.",
                        "Tidak menyusui atau menyusui kurang dari 6–12 bulan: risiko 4,5 kali lebih besar.",
                        "Haid pertama sebelum usia 12 tahun: risiko 3,4 kali lebih besar (Sofa et al., 2024)."
                    ),
                    citations = listOf("Sofa et al. (2024)"),
                    illustrationType = IllustrationType.KENALI_KONDISIMU
                ),
                MaterialOption(
                    id = "m2_p2",
                    moduleId = 2,
                    orderIndex = 2,
                    title = "Riwayat medis dan hormon",
                    summary = "Faktor riwayat medis dan hormon meliputi usia di atas 50 tahun, menopause terlambat, hingga terapi sulih estrogen.",
                    points = listOf(
                        "Usia di atas 50 tahun.",
                        "Menopause terlambat.",
                        "Tidak memiliki anak.",
                        "Pernah mengalami tumor atau penyakit payudara.",
                        "Terapi sulih estrogen.",
                        "Obesitas setelah menopause (Sofa et al., 2024)."
                    ),
                    note = "Catatan: \"Memiliki faktor risiko tidak berarti pasti terkena kanker payudara.\"",
                    citations = listOf("Sofa et al. (2024)"),
                    illustrationType = IllustrationType.KENALI_KONDISIMU
                ),
                MaterialOption(
                    id = "m2_p3",
                    moduleId = 2,
                    orderIndex = 3,
                    title = "Gaya hidup",
                    summary = "Paparan asap rokok, alkohol, makanan tinggi lemak atau cepat saji, dan kurang olahraga termasuk faktor risiko gaya hidup.",
                    points = listOf(
                        "Asap rokok, baik perokok aktif maupun pasif.",
                        "Konsumsi alkohol.",
                        "Sering makan makanan cepat saji atau tinggi lemak.",
                        "Kurang aktivitas fisik atau olahraga."
                    ),
                    illustrationType = IllustrationType.LIFESTYLE_ACTIVITY
                ),
                MaterialOption(
                    id = "m2_p4",
                    moduleId = 2,
                    orderIndex = 4,
                    title = "Tanda dan gejala",
                    summary = "Ketahui tujuh tanda perubahan pada payudara dan ketiak yang perlu diperhatikan sejak dini.",
                    introParagraph = "Ketuk setiap kartu tanda di bawah ini untuk melihat penjelasannya (Khayati et al., 2021).",
                    citations = listOf("Khayati et al. (2021)"),
                    illustrationType = IllustrationType.KENALI_KONDISIMU,
                    expandableSymptoms = symptomsList
                ),
                MaterialOption(
                    id = "m2_p5",
                    moduleId = 2,
                    orderIndex = 5,
                    title = "Pemeriksaan Payudara Sendiri (SADARI)",
                    summary = "SADARI adalah melihat dan meraba payudara sendiri secara rutin setiap bulan untuk mengenali kondisi normal dan perubahannya.",
                    introParagraph = "SADARI adalah melihat dan meraba payudara sendiri untuk mengenali kondisi normal dan perubahannya (Susanti et al., 2024). Lakukan rutin setiap bulan.",
                    numberedSteps = listOf(
                        "Di depan cermin, perhatikan bentuk, ukuran, kulit, dan puting.",
                        "Angkat kedua tangan, lalu perhatikan lagi.",
                        "Raba seluruh payudara dengan ujung jari rapat, memutar sampai ketiak.",
                        "Periksa apakah ada cairan keluar dari puting saat tidak menyusui.",
                        "Ulangi perabaan sambil berbaring."
                    ),
                    note = "Catatan: \"SADARI membantu mencegah diagnosis pada stadium lanjut, tetapi tidak menggantikan pemeriksaan tenaga kesehatan.\"",
                    citations = listOf("Susanti et al. (2024)"),
                    illustrationType = IllustrationType.SADARI_STEPS
                ),
                MaterialOption(
                    id = "m2_p6",
                    moduleId = 2,
                    orderIndex = 6,
                    title = "Kapan perlu konsultasi",
                    summary = "Segera ke puskesmas, klinik, atau rumah sakit bila ditemukan benjolan, perubahan bentuk, cairan puting, atau luka tidak sembuh.",
                    introParagraph = "Segera ke puskesmas, klinik, atau rumah sakit bila ada:",
                    points = listOf(
                        "Benjolan di payudara atau ketiak.",
                        "Perubahan ukuran, bentuk, atau kesimetrisan.",
                        "Puting tertarik ke dalam.",
                        "Cairan dari puting saat tidak menyusui.",
                        "Kulit memerah, berkerut, atau seperti kulit jeruk.",
                        "Bengkak atau luka yang tidak kunjung sembuh."
                    ),
                    note = "Catatan: \"Tidak semua benjolan adalah kanker. Pemeriksaan tenaga kesehatan diperlukan untuk memastikan penyebabnya.\" (Galesha, 2022)",
                    citations = listOf("Galesha (2022)"),
                    illustrationType = IllustrationType.CARE_CONSULTATION
                )
            )
        ),
        MaterialModule(
            id = 3,
            title = "Perawatan dan Dukungan",
            bannerIntro = "Kenali pengobatan, jadwal kontrol, dan cara berkomunikasi dengan tenaga kesehatan.",
            bannerIllustration = IllustrationType.CARE_CONSULTATION,
            options = listOf(
                MaterialOption(
                    id = "m3_p1",
                    moduleId = 3,
                    orderIndex = 1,
                    title = "Jenis pengobatan",
                    summary = "Pengobatan disesuaikan dengan stadium dan kondisi pasien, mulai dari pembedahan, kemoterapi, radioterapi, hormon, hingga terapi target.",
                    introParagraph = "Pengobatan disesuaikan dengan stadium dan kondisi pasien (Winarti et al., 2026).",
                    points = listOf(
                        "Pembedahan: mengangkat jaringan kanker.",
                        "Kemoterapi: obat untuk membunuh atau menghambat sel kanker, sebelum atau sesudah operasi. Dapat menimbulkan mual dan muntah.",
                        "Terapi sinar (radioterapi): radiasi untuk menghancurkan sel kanker. Efek yang dipantau: radang kulit, nyeri, dan lelah (Muna et al., 2025).",
                        "Terapi hormon: menghambat hormon yang membantu pertumbuhan sel kanker.",
                        "Terapi target: obat yang menyasar bagian tertentu sel kanker."
                    ),
                    citations = listOf("Winarti et al. (2026)", "Muna et al. (2025)"),
                    illustrationType = IllustrationType.CARE_CONSULTATION
                ),
                MaterialOption(
                    id = "m3_p2",
                    moduleId = 3,
                    orderIndex = 2,
                    title = "Jadwal pengobatan dan kontrol rutin",
                    summary = "Patuhi jadwal pengobatan sesuai anjuran dokter dan lakukan kontrol rutin agar kondisi terus terpantau.",
                    points = listOf(
                        "Patuhi jadwal pengobatan sesuai anjuran dokter.",
                        "Lakukan kontrol rutin agar kondisimu terpantau.",
                        "Pengetahuan yang baik membantu pasien patuh dan terarah (Xiong et al., 2025)."
                    ),
                    citations = listOf("Xiong et al. (2025)"),
                    illustrationType = IllustrationType.CARE_CONSULTATION
                ),
                MaterialOption(
                    id = "m3_p3",
                    moduleId = 3,
                    orderIndex = 3,
                    title = "Komunikasi dengan tenaga kesehatan",
                    summary = "Sampaikan keluhanmu dan bertanyalah kepada dokter atau perawat untuk mendapatkan perawatan sesuai kebutuhan.",
                    points = listOf(
                        "Sampaikan keluhanmu.",
                        "Bertanyalah kepada dokter atau perawat agar mendapat informasi dan perawatan sesuai kebutuhan."
                    ),
                    illustrationType = IllustrationType.CARE_CONSULTATION
                )
            )
        ),
        MaterialModule(
            id = 4,
            title = "Gaya Hidup dan Kesejahteraan",
            bannerIntro = "Gaya hidup sehat mendukung pengobatan dan kualitas hidup (Futriani & Irsadi, 2025).",
            bannerIllustration = IllustrationType.LIFESTYLE_NUTRITION,
            options = listOf(
                MaterialOption(
                    id = "m4_p1",
                    moduleId = 4,
                    orderIndex = 1,
                    title = "Pola makan sehat",
                    summary = "Perbanyak sayur, buah, dan protein serta kurangi makanan tinggi lemak dan cepat saji.",
                    points = listOf(
                        "Perbanyak sayur, buah, dan protein. Kurangi makanan tinggi lemak dan cepat saji."
                    ),
                    citations = listOf("Futriani & Irsadi (2025)"),
                    illustrationType = IllustrationType.LIFESTYLE_NUTRITION
                ),
                MaterialOption(
                    id = "m4_p2",
                    moduleId = 4,
                    orderIndex = 2,
                    title = "Aktivitas fisik",
                    summary = "Lakukan aktivitas ringan secara rutin sesuai kemampuan, seperti berjalan kaki.",
                    points = listOf(
                        "Lakukan aktivitas ringan secara rutin sesuai kemampuan, seperti berjalan kaki."
                    ),
                    citations = listOf("Futriani & Irsadi (2025)"),
                    illustrationType = IllustrationType.LIFESTYLE_ACTIVITY
                ),
                MaterialOption(
                    id = "m4_p3",
                    moduleId = 4,
                    orderIndex = 3,
                    title = "Mengelola stres",
                    summary = "Tarik napas dalam, beribadah, atau berbagi cerita dengan keluarga atau teman.",
                    points = listOf(
                        "Tarik napas dalam, beribadah, atau berbagi cerita dengan keluarga atau teman."
                    ),
                    citations = listOf("Futriani & Irsadi (2025)"),
                    illustrationType = IllustrationType.LIFESTYLE_STRESS
                ),
                MaterialOption(
                    id = "m4_p4",
                    moduleId = 4,
                    orderIndex = 4,
                    title = "Istirahat yang cukup",
                    summary = "Tidur cukup dan teratur untuk membantu pemulihan tubuh.",
                    points = listOf(
                        "Tidur cukup dan teratur untuk membantu pemulihan tubuh."
                    ),
                    citations = listOf("Futriani & Irsadi (2025)"),
                    illustrationType = IllustrationType.LIFESTYLE_REST
                )
            )
        )
    )

    val allOptionIds: Set<String> = modules.flatMap { it.options }.map { it.id }.toSet()

    val quizQuestions: List<QuizQuestion> = listOf(
        QuizQuestion(1, "Keluarnya cairan saat tidak menyusui pada puting payudara merupakan tanda dari kanker payudara.", true),
        QuizQuestion(2, "Adanya benjolan pada payudara merupakan tanda pasti kanker payudara.", false),
        QuizQuestion(3, "Bengkak dan luka yang tidak sembuh-sembuh pada payudara merupakan tanda dari kanker payudara.", true),
        QuizQuestion(4, "Menyusui menurunkan risiko kanker payudara.", true),
        QuizQuestion(5, "Salah satu keluarga yang pernah sakit kanker payudara merupakan risiko terjadinya kanker payudara.", true),
        QuizQuestion(6, "Mual muntah merupakan akibat dari kemoterapi.", true),
        QuizQuestion(7, "Olahraga merupakan salah satu pencegahan kanker payudara.", true),
        QuizQuestion(8, "Terapi sinar merupakan salah satu penanganan kanker payudara.", true),
        QuizQuestion(9, "Penanganan kanker payudara adalah dengan operasi saja.", false),
        QuizQuestion(10, "Kemoterapi merupakan salah satu penanganan kanker payudara.", true),
        QuizQuestion(11, "Pemeriksaan payudara sendiri adalah melihat dan memeriksa payudara sendiri setiap bulan.", true),
        QuizQuestion(12, "Pemeriksaan payudara sendiri secara rutin, tidak dapat mengetahui perubahan payudara.", false),
        QuizQuestion(13, "Pemeriksaan payudara sendiri bermanfaat untuk pencegahan kanker payudara.", true),
        QuizQuestion(14, "Pemeriksaan payudara sendiri mengajarkan perempuan untuk mengetahui payudara normal.", true)
    )

    const val QUIZ_SOURCE = "Sumber soal: diadaptasi dari Sugiharto (2014)."
    const val QUIZ_RESEARCH_NOTE = "Kuis 14 pernyataan ini merupakan alat ukur pengetahuan dalam penelitian, bukan alat diagnosis medis."

    val references: List<ReferenceItem> = listOf(
        ReferenceItem(1, "Futriani & Irsadi (2025)."),
        ReferenceItem(2, "Galesha (2022)."),
        ReferenceItem(3, "Khaerunnisa et al. (2023)."),
        ReferenceItem(4, "Khayati et al. (2021)."),
        ReferenceItem(5, "MedlinePlus (2020)."),
        ReferenceItem(6, "Muna et al. (2025)."),
        ReferenceItem(7, "National Cancer Institute (2024)."),
        ReferenceItem(8, "Samad et al. (2025)."),
        ReferenceItem(9, "Sofa et al. (2024)."),
        ReferenceItem(10, "Sugiharto (2014)."),
        ReferenceItem(11, "Susanti et al. (2024)."),
        ReferenceItem(12, "Winarti et al. (2026)."),
        ReferenceItem(13, "Xiong et al. (2025).")
    )

    fun scoreCategory(scorePercent: Int): String {
        return when {
            scorePercent >= 76 -> "Baik"
            scorePercent >= 56 -> "Cukup"
            else -> "Kurang"
        }
    }
}
