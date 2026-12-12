package id.snr.pakar.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Penjaga isi: teks modul 2–4, tata cara, catatan, dan soal harus ada di
 * docs/revisi_materi.txt; teks modul 1 bagian 1–3 dan lembar info gen harus ada di
 * docs/revisi-teks-udin-20261212.md (revisi Udin 2026-12-12). Bagian 4 modul 1 belum
 * dikirim ringkasannya, jadi masih dijaga dokumen lama. Pembandingan mengabaikan spasi
 * ganda, spasi sebelum tanda baca, dan huruf besar-kecil. Bila uji ini gagal, ada teks
 * yang berubah dari dokumen sumber.
 */
class MateriTest {

    private fun bacaDokumen(nama: String): String {
        val berkas = listOf(File("../docs/$nama"), File("docs/$nama")).first { it.exists() }
        return normal(berkas.readText())
    }

    private val dokumen: String by lazy { bacaDokumen("revisi_materi.txt") }
    private val dokumenUdin: String by lazy { bacaDokumen("revisi-teks-udin-20261212.md") }

    private fun normal(t: String) = t
        .replace(Regex("\\s+"), " ")
        .replace(Regex(" ([.,:;])"), "$1")
        .lowercase()

    private fun adaDiDokumen(teks: String) = adaDi(teks, dokumen)

    private fun adaDi(teks: String, sumber: String) {
        assertTrue("Tidak ditemukan di dokumen: \"$teks\"", sumber.contains(normal(teks)))
    }

    private fun teksBagian(b: Bagian): List<String> = buildList {
        // Judul dan ringkasan bagian adalah teks antarmuka (flaky.md 31),
        // bukan isi verbatim; yang dijaga dokumen adalah isi bloknya.
        b.isi.forEach { blok ->
            when (blok) {
                is Blok.Paragraf -> add(blok.teks)
                is Blok.Daftar -> {
                    blok.judul?.let(::add); addAll(blok.butir)
                    if (blok.sitasi.isNotEmpty()) add("Sitasi: " + blok.sitasi.joinToString("; "))
                }
                is Blok.Langkah -> {
                    addAll(blok.langkah)
                    if (blok.sitasi.isNotEmpty()) add("Sitasi: " + blok.sitasi.joinToString("; "))
                }
                is Blok.Kartu -> blok.kartu.forEach { (j, i) -> add(j); add(i) }
                is Blok.Catatan -> add(blok.teks)
                is Blok.Sumber -> add(blok.teks)
                // Judul akordeon verbatim dokumen; penjelasannya pendamping antarmuka.
                is Blok.Akordeon -> blok.butir.forEach { (judul, _) -> add(judul) }
                Blok.InfoGen -> Unit
                is Blok.Ilustrasi -> Unit
            }
        }
    }

    private fun semuaTeks(m: Modul): List<String> =
        listOf(m.judul) + m.bagian.flatMap(::teksBagian)

    @Test
    fun empatModulBerurutan() {
        assertEquals(listOf(1, 2, 3, 4), Materi.semua.map { it.id })
        assertEquals(
            listOf("Kenali Kanker Payudara", "Kenali Kondisimu", "Perawatan dan Dukungan", "Gaya Hidup dan Kesejahteraan"),
            Materi.semua.map { it.judul },
        )
    }

    @Test
    fun delapanBelasBagianSesuaiMigration() {
        // section_id dikunci migration 20261212143000 + 20261212163000
        // (modul 1 empat bagian revisi Udin): 4/5/5/4.
        assertEquals(listOf(4, 5, 5, 4), Materi.semua.map { it.bagian.size })
        assertEquals(
            listOf(
                "m1-apa-itu", "m1-mengapa-penting", "m1-proses-terjadinya", "m1-kualitas-hidup",
                "m2-faktor-risiko", "m2-faktor-lain", "m2-tanda-gejala",
                "m2-sadari", "m2-kapan-konsultasi",
                "m3-pengobatan-utama", "m3-terapi-hormon-target",
                "m3-jadwal-kontrol", "m3-komunikasi", "m3-dukungan-keluarga",
                "m4-pola-makan", "m4-aktivitas-fisik", "m4-mengelola-stres",
                "m4-istirahat",
            ),
            Materi.semuaBagianId,
        )
        assertEquals(18, Materi.totalBagian)
    }

    @Test
    fun lanjutKeBagianBerikutnyaYangBelumSelesai() {
        val m2 = Materi.semua[1]
        val kini = m2.bagian[0]
        // Belum ada yang selesai selain kini: maju ke bagian kedua.
        assertEquals("m2-faktor-lain", Materi.bagianBerikutnya(m2, kini, setOf(kini.id))?.id)
        // Bagian kedua sudah selesai: lewati ke yang belum.
        assertEquals(
            "m2-sadari",
            Materi.bagianBerikutnya(m2, kini, setOf(kini.id, "m2-faktor-lain", "m2-tanda-gejala"))?.id,
        )
        // Yang tersisa hanya di belakang: kembali ke situ.
        val terakhir = m2.bagian.last()
        assertEquals(
            "m2-faktor-risiko",
            Materi.bagianBerikutnya(m2, terakhir, Materi.semuaBagianId.toSet() - "m2-faktor-risiko")?.id,
        )
        // Modul tuntas di bagian terakhir: null = pop-up selesai.
        assertEquals(null, Materi.bagianBerikutnya(m2, terakhir, Materi.semuaBagianId.toSet()))
        // Modul tuntas, membaca ulang dari tengah: lanjut urut.
        assertEquals("m2-faktor-lain", Materi.bagianBerikutnya(m2, kini, Materi.semuaBagianId.toSet())?.id)
        assertTrue(Materi.modulSelesai(m2, m2.bagian.map { it.id }.toSet()))
        assertEquals("m2-sadari", Materi.bagianPertamaBelumSelesai(
            m2, setOf("m2-faktor-risiko", "m2-faktor-lain", "m2-tanda-gejala"))?.id)
    }

    @Test
    fun akordeonTujuhTandaGejala() {
        val gejala = Materi.bagian(2, "m2-tanda-gejala")!!.isi
            .filterIsInstance<Blok.Akordeon>().single()
        assertEquals(7, gejala.butir.size)
        assertEquals(5, Materi.infoGen.size)
        Materi.infoGen.forEach { adaDi(it, dokumenUdin) }
        adaDi("Catatan: " + Materi.catatanInfoGen, dokumenUdin)
        adaDi("Sitasi: " + Materi.sitasiInfoGen.joinToString("; "), dokumenUdin)
        // Sitasi lembar gen paritas aplikasi lama (arahan pemilik 2026-12-12).
        assertEquals(
            listOf("National Cancer Institute (2024)", "MedlinePlus (2020)"),
            Materi.sitasiInfoGen,
        )
    }

    @Test
    fun seluruhTeksMateriAdaDiDokumen() {
        val modul1 = Materi.semua[0]
        adaDiDokumen(modul1.judul)
        // Bagian 1–3 modul 1 persis revisi Udin; bagian 4 masih teks lama
        // sampai ringkasannya dikirim pemilik aplikasi.
        modul1.bagian.take(3).flatMap(::teksBagian).forEach { adaDi(it, dokumenUdin) }
        modul1.bagian.drop(3).flatMap(::teksBagian).forEach(::adaDiDokumen)
        Materi.semua.drop(1).flatMap(::semuaTeks).forEach(::adaDiDokumen)
        adaDiDokumen(Materi.POPUP_SELESAI)
    }

    @Test
    fun tataCaraDanCatatanAdaDiDokumen() {
        adaDiDokumen(TataCara.SUBJUDUL)
        // Satu-satunya pengecualian: langkah 4 ditambahkan atas keputusan pemilik (flaky.md 27).
        TataCara.langkah.filterNot { it == TataCara.LANGKAH_4_PEMILIK }.forEach { (j, i) -> adaDiDokumen(j); adaDiDokumen(i) }
        assertEquals(4, TataCara.langkah.size)
        adaDiDokumen(SumberDanCatatan.TEKS)
    }

    @Test
    fun tigaBelasSumberAplikasiLama() {
        // Keputusan pemilik 2026-12-12 (R5): kembali 13 rujukan aplikasi lama.
        assertEquals(13, Sumber.daftar.size)
        assertEquals(Sumber.daftar.sorted(), Sumber.daftar)
        // Delapan dari dokumen revisi tetap ada persis.
        adaDiDokumen(
            "Khaerunnisa et al. (2023); Samad et al. (2025); Khayati et al. (2021); " +
                "Xiong et al. (2025); Sofa et al. (2024); Winarti et al. (2026); " +
                "Muna et al. (2025); Sugiharto (2014).",
        )
        // Lima tambahan aplikasi lama dikembalikan apa adanya.
        listOf(
            "Futriani & Irsadi (2025)", "Galesha (2022)", "MedlinePlus (2020)",
            "National Cancer Institute (2024)", "Susanti et al. (2024)",
        ).forEach { assertTrue(it, it in Sumber.daftar) }
        // Pencarian penulis/tahun.
        assertEquals(Sumber.daftar, Sumber.cari(""))
        assertEquals(listOf("Sugiharto (2014)"), Sumber.cari("2014"))
        assertEquals(listOf("National Cancer Institute (2024)"), Sumber.cari("cancer"))
        assertTrue(Sumber.cari("tidakada").isEmpty())
    }

    @Test
    fun bagianProgresSesuaiDokumen() {
        adaDiDokumen(
            "persentase tiap materi (" +
                HitungProgres.hitung(emptySet(), false).bagian.joinToString(", ") { it.judul } + ")",
        )
    }

    @Test
    fun soalDanKunciSesuaiDokumen() {
        assertEquals(BankSoal.JUMLAH, BankSoal.semua.size)
        assertEquals((1..14).toList(), BankSoal.semua.map { it.nomor })
        BankSoal.semua.forEach { adaDiDokumen("${it.nomor} | ${it.pernyataan} |") }
        assertEquals(listOf(1, 3, 4, 5, 6, 7, 8, 10, 11, 13, 14), BankSoal.semua.filter { it.kunciBenar }.map { it.nomor })
        assertEquals(listOf(2, 9, 12), BankSoal.semua.filterNot { it.kunciBenar }.map { it.nomor })
        adaDiDokumen(BankSoal.SUMBER)
        adaDiDokumen("Favorable, kunci Benar (skor 1 jika dijawab Benar): item 1, 3, 4, 5, 6, 7, 8, 10, 11, 13, 14.")
        adaDiDokumen("Unfavorable, kunci Salah (skor 1 jika dijawab Salah): item 2, 9, 12.")
    }
}
