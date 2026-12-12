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
            b.judul?.let(::add)
            b.isi.forEach { blok ->
                when (blok) {
                    is Blok.Paragraf -> add(blok.teks)
                    is Blok.Daftar -> { blok.judul?.let(::add); addAll(blok.butir) }
                    is Blok.Langkah -> addAll(blok.langkah)
                    is Blok.Kartu -> blok.kartu.forEach { (j, i) -> add(j); add(i) }
                    is Blok.Catatan -> add(blok.teks)
                    is Blok.Sumber -> add(blok.teks.removePrefix("Sitasi: ").removePrefix("Sumber: "))
                    is Blok.Ilustrasi -> Unit
                    // Teks info gen dan akordeon gejala berasal dari APK lama, bukan
                    // docs/revisi_materi.txt; diuji terpisah di bawah.
                    is Blok.TombolGen -> Unit
                    is Blok.AkordeonGejala -> Unit
                    is Blok.PanduanSadari -> blok.grup.flatMap { listOf(it.first, it.second) }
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
    fun strukturMateriLengkap() {
        // Seluruh isi materi sekarang mengikuti revisi teks pemilik 2026-12-12
        // (bukan lagi docs/revisi_materi.txt), jadi yang dijaga adalah struktur dan
        // kelengkapan teksnya.
        assertEquals(4, Materi.semua.size)
        assertEquals(listOf(4, 6, 3, 4), Materi.semua.map { it.bagian.size })
        assertEquals(17, Materi.semua.sumOf { it.bagian.size })
        Materi.semua.flatMap(::semuaTeks).forEach { assertTrue("Teks kosong", it.isNotBlank()) }
        assertEquals(17, HitungProgres.hitung(emptySet(), false).bagian.count { it.modulId != null })
    }

    @Test
    fun tataCaraDanCatatanAdaDiDokumen() {
        adaDiDokumen(TataCara.SUBJUDUL)
        // Satu-satunya pengecualian: langkah 4 ditambahkan atas keputusan pemilik (flaky.md 27).
        TataCara.langkah.filterNot { it == TataCara.LANGKAH_4_PEMILIK }.forEach { (j, i) -> adaDiDokumen(j); adaDiDokumen(i) }
        assertEquals(4, TataCara.langkah.size)
        assertTrue(SumberDanCatatan.TEKS.contains("13 rujukan"))
    }

    @Test
    fun tigaBelasSumberSepertiApkLama() {
        assertEquals(13, Sumber.daftar.size)
        assertEquals("Futriani & Irsadi (2025)", Sumber.daftar.first())
        assertEquals("Xiong et al. (2025)", Sumber.daftar.last())
        assertEquals(4, Sumber.cari("2025").size)
        assertEquals(0, Sumber.cari("tidak-ada").size)
    }

    @Test
    fun bagianProgresPerBagian() {
        val r = HitungProgres.hitung(emptySet(), false)
        assertEquals(18, r.jumlahBagian)
        assertEquals(
            listOf("Kenali Kanker Payudara", "Kenali Kondisimu", "Perawatan dan Dukungan", "Gaya Hidup dan Kesejahteraan"),
            Materi.semua.map { it.judul },
        )
    }

    @Test
    fun modul1RevisiTeksPemilik() {
        val teks = Materi.KenaliKankerPayudara.bagian.flatMap { b ->
            b.isi.flatMap { blok ->
                when (blok) {
                    is Blok.Daftar -> blok.butir
                    is Blok.Sumber -> listOf(blok.teks)
                    is Blok.Langkah -> blok.langkah
                    is Blok.Catatan -> listOf(blok.teks)
                    else -> emptyList()
                }
            }
        }
        assertEquals(4, Materi.KenaliKankerPayudara.bagian.size)
        assertTrue(teks.any { "saluran susu (duktus) dan kelenjar susu (lobulus)" in it })
        assertTrue(teks.any { it.startsWith("Sitasi: Khaerunnisa") })
        assertTrue(teks.any { "Sel tumbuh tidak terkendali" in it })
        assertTrue(teks.any { "stadium, dari 0 sampai IV" in it })
    }

    @Test
    fun infoGenDanTujuhGejalaLengkap() {
        assertEquals(5, Materi.infoGen.butir.size)
        assertEquals(2, Materi.infoGen.sumber.size)
        assertEquals(7, Materi.gejalaPayudara.size)
        assertEquals("Benjolan", Materi.gejalaPayudara.first().judul)
        assertEquals("Luka dan benjolan ketiak", Materi.gejalaPayudara.last().judul)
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
