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
                    is Blok.Sumber -> add(blok.teks)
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
