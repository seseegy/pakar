package id.snr.pakar.util

import id.snr.pakar.data.model.AdminPatient
import id.snr.pakar.domain.Kategori
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.TimeZone

/** plan.md 6.4: satu baris per pasien, aman dibuka di Excel/Sheets. */
class CsvExporterTest {

    private val wib = TimeZone.getTimeZone("Asia/Jakarta")

    private fun pasien(nama: String, kuis: Boolean) = AdminPatient(
        id = "u-$nama",
        nama = nama,
        terdaftar = 1_800_000_000_000,
        panduanSelesai = true,
        setujuPada = 1_800_000_000_000,
        modulSelesai = 3,
        jumlahKuis = if (kuis) 2 else 0,
        skorPertama = if (kuis) 57 else null,
        kategoriPertama = if (kuis) Kategori.CUKUP else null,
        kuisPertamaPada = if (kuis) 1_800_003_600_000 else null,
        skorTerakhir = if (kuis) 79 else null,
        kategoriTerakhir = if (kuis) Kategori.BAIK else null,
        kuisTerakhirPada = if (kuis) 1_800_090_000_000 else null,
        bagianSelesai = if (kuis) 10 else 4,
        terakhirDibaca = 1_800_000_000_000,
    )

    @Test
    fun kepalaDanSatuBarisPerPasien() {
        val csv = CsvExporter.buat(listOf(pasien("Siti", true), pasien("Rina", false)), wib)
        assertTrue("UTF-8 BOM", csv.startsWith("\uFEFF"))
        val baris = csv.removePrefix("\uFEFF").split("\r\n").filter { it.isNotEmpty() }
        assertEquals(3, baris.size)
        assertEquals(
            "id_pasien,nama,tanggal_daftar,waktu_persetujuan,panduan_dilihat,modul_selesai,bagian_selesai,terakhir_dibaca," +
                "jumlah_pengerjaan_kuis,skor_pertama,kategori_pertama,waktu_kuis_pertama,skor_terakhir,kategori_terakhir," +
                "waktu_kuis_terakhir,zona_waktu",
            baris[0],
        )
        assertEquals(
            "u-Siti,Siti,2027-01-15 15:00,2027-01-15 15:00,ya,3,10,2027-01-15 15:00,2,57,Cukup,2027-01-15 16:00,79,Baik,2027-01-16 16:00,Asia/Jakarta",
            baris[1],
        )
        assertEquals("u-Rina,Rina,2027-01-15 15:00,2027-01-15 15:00,ya,3,4,2027-01-15 15:00,0,,,,,,,Asia/Jakarta", baris[2])
        baris.forEach { assertEquals(16, it.split(",").size) }
    }

    @Test
    fun kutipDanKomaDiamankan() {
        assertEquals("\"Aminah, S.Kep\"", CsvExporter.sel("Aminah, S.Kep"))
        assertEquals("\"Siti \"\"Ina\"\" Aminah\"", CsvExporter.sel("Siti \"Ina\" Aminah"))
        assertEquals("\"baris\nbaru\"", CsvExporter.sel("baris\nbaru"))
        assertEquals("Siti Aminah", CsvExporter.sel("Siti Aminah"))
    }

    @Test
    fun rumusTidakDijalankanSpreadsheet() {
        assertEquals("'=HYPERLINK(1)", CsvExporter.sel("=HYPERLINK(1)"))
        assertEquals("'+62812", CsvExporter.sel("+62812"))
        assertEquals("'-1", CsvExporter.sel("-1"))
        assertEquals("'@SUM(A1)", CsvExporter.sel("@SUM(A1)"))
        assertEquals("\"'=1,2\"", CsvExporter.sel("=1,2"))
    }
}
