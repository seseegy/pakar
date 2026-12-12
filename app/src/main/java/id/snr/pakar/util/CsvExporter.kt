package id.snr.pakar.util

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import id.snr.pakar.data.model.AdminPatient
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Ekspor CSV dashboard admin (plan.md 6.4; PROJECT.md 6): satu baris per pasien, siap
 * dibuka di Excel atau Google Sheets. Analisis penelitian memakai kolom *_pertama.
 *
 * - Pemisah koma, UTF-8 dengan BOM (agar huruf terbaca benar di Excel), baris CRLF.
 * - Nilai yang mengandung koma, kutip, atau baris baru dikutip sesuai RFC 4180.
 * - Nilai yang diawali = + - @ (atau tab/CR) diberi awalan ' agar tidak dijalankan
 *   sebagai rumus saat dibuka di spreadsheet (pencegahan CSV/formula injection).
 * - Waktu ditulis "yyyy-MM-dd HH:mm" dalam zona waktu HP (dicantumkan di kolom zona_waktu).
 */
object CsvExporter {

    /** Penanda UTF-8 di awal berkas agar Excel membaca huruf dengan benar. */
    private const val BOM_UTF8 = '\uFEFF'


    private val KOLOM = listOf(
        "id_pasien", "nama", "tanggal_daftar", "waktu_persetujuan", "versi_persetujuan", "cara_masuk",
        "panduan_dilihat", "modul_selesai", "bagian_selesai",
        "jumlah_pengerjaan_kuis", "skor_pertama", "kategori_pertama", "waktu_kuis_pertama",
        "skor_terakhir", "kategori_terakhir", "waktu_kuis_terakhir",
    )

    fun buat(pasien: List<AdminPatient>, zona: TimeZone = TimeZone.getDefault()): String {
        val format = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).apply { timeZone = zona }
        fun waktu(ms: Long?) = ms?.let { format.format(Date(it)) }.orEmpty()
        val sb = StringBuilder().append(BOM_UTF8)
        // Kolom terakhir menyebut zona waktu yang dipakai semua kolom waktu.
        sb.append((KOLOM + "zona_waktu").joinToString(",")).append("\r\n")
        for (p in pasien) {
            val nilai = listOf(
                p.id,
                p.nama,
                waktu(p.terdaftar),
                waktu(p.setujuPada),
                p.versiPersetujuan.toString(),
                p.caraMasuk,
                if (p.panduanSelesai) "ya" else "tidak",
                p.modulSelesai.toString(),
                p.bagianSelesai.toString(),
                p.jumlahKuis.toString(),
                p.skorPertama?.toString().orEmpty(),
                p.kategoriPertama?.label.orEmpty(),
                waktu(p.kuisPertamaPada),
                p.skorTerakhir?.toString().orEmpty(),
                p.kategoriTerakhir?.label.orEmpty(),
                waktu(p.kuisTerakhirPada),
                zona.id,
            )
            sb.append(nilai.joinToString(",") { sel(it) }).append("\r\n")
        }
        return sb.toString()
    }

    /** Satu sel CSV: aman dari formula dan dikutip bila perlu. */
    fun sel(nilai: String): String {
        var v = nilai
        if (v.isNotEmpty() && v.first() in "=+-@\t\r") v = "'$v"
        return if (v.any { it == ',' || it == '"' || it == '\n' || it == '\r' }) {
            "\"" + v.replace("\"", "\"\"") + "\""
        } else {
            v
        }
    }

    fun berkasEkspor(context: Context, sekarang: Long = System.currentTimeMillis()): File {
        val tanggal = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date(sekarang))
        return File(File(context.cacheDir, "ekspor"), "pakar_pasien_$tanggal.csv")
    }

    fun tulis(berkas: File, isi: String) {
        berkas.parentFile?.mkdirs()
        berkas.writeText(isi, Charsets.UTF_8)
    }

    fun bagikan(context: Context, berkas: File) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.berkas", berkas)
        val kirim = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Data pasien PAKAR")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(kirim, "Bagikan data pasien").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}
