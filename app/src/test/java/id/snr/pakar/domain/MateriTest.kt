package id.snr.pakar.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Penjaga isi: setiap teks materi, tata cara, catatan, dan soal di aplikasi harus ada di
 * docs/revisi_materi.txt. Pembandingan mengabaikan spasi ganda, spasi sebelum tanda baca,
 * dan huruf besar-kecil (lihat catatan pengolahan di Materi.kt). Bila uji ini gagal, ada
 * teks yang berubah dari dokumen sumber.
 */
class MateriTest {

    private val dokumen: String by lazy {
        val berkas = listOf(File("../docs/revisi_materi.txt"), File("docs/revisi_materi.txt")).first { it.exists() }
        normal(berkas.readText())
    }

    private fun normal(t: String) = t
        .replace(Regex("\\s+"), " ")
        .replace(Regex(" ([.,:;])"), "$1")
        .lowercase()

    private fun adaDiDokumen(teks: String) {
        assertTrue("Tidak ditemukan di dokumen: \"$teks\"", dokumen.contains(normal(teks)))
    }

    private fun semuaTeks(m: Modul): List<String> = buildList {
        add(m.judul)
        m.bagian.forEach { b ->
            // Judul dan ringkasan bagian adalah teks antarmuka (flaky.md 31),
            // bukan isi verbatim; yang dijaga dokumen adalah isi bloknya.
            b.isi.forEach { blok ->
                when (blok) {
                    is Blok.Paragraf -> add(blok.teks)
                    is Blok.Daftar -> { blok.judul?.let(::add); addAll(blok.butir) }
                    is Blok.Langkah -> addAll(blok.langkah)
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
    }

    @Test
    fun empatModulBerurutan() {
        assertEquals(listOf(1, 2, 3, 4), Materi.semua.map { it.id })
        assertEquals(
            listOf("Kenali Kanker Payudara", "Kenali Kondisimu", "Perawatan dan Dukungan", "Gaya Hidup dan Kesejahteraan"),
            Materi.semua.map { it.judul },
        )
    }

    @Test
    fun tujuhBelasBagianSesuaiMigration() {
        // section_id dikunci migration 20261212143000 (revisi R0/R2): 3/5/5/4.
        assertEquals(listOf(3, 5, 5, 4), Materi.semua.map { it.bagian.size })
        assertEquals(
            listOf(
                "m1-apa-itu", "m1-gen-penyebab", "m1-kualitas-hidup",
                "m2-faktor-risiko", "m2-faktor-lain", "m2-tanda-gejala",
                "m2-sadari", "m2-kapan-konsultasi",
                "m3-pengobatan-utama", "m3-terapi-hormon-target",
                "m3-jadwal-kontrol", "m3-komunikasi", "m3-dukungan-keluarga",
                "m4-pola-makan", "m4-aktivitas-fisik", "m4-mengelola-stres",
                "m4-istirahat",
            ),
            Materi.semuaBagianId,
        )
        assertEquals(17, Materi.totalBagian)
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
        assertEquals(3, Materi.infoGen.size)
        // Sitasi lembar gen paritas aplikasi lama (arahan pemilik 2026-12-12).
        assertEquals(
            listOf("National Cancer Institute (2024)", "MedlinePlus (2020)"),
            Materi.sitasiInfoGen,
        )
    }

    @Test
    fun seluruhTeksMateriAdaDiDokumen() {
        Materi.semua.flatMap(::semuaTeks).forEach(::adaDiDokumen)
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
    fun delapanSumberSesuaiDokumen() {
        assertEquals(8, Sumber.daftar.size)
        adaDiDokumen(Sumber.daftar.joinToString("; ") + ".")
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
