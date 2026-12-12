package id.snr.pakar.util

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.annotation.RequiresApi
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.graphics.withTranslation
import androidx.core.content.res.ResourcesCompat
import id.snr.pakar.R
import id.snr.pakar.data.repository.HasilKuis
import id.snr.pakar.domain.BankSoal
import id.snr.pakar.domain.Kategori
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/** Isi laporan PDF hasil kuis (plan.md 5.3). */
data class LaporanKuis(
    val nama: String,
    val email: String?,
    val diekspor: Long,
    /** Hasil kuis, terbaru dulu (urutan dari riwayat). */
    val hasil: List<HasilKuis>,
)

/**
 * Membuat PDF hasil kuis dengan [PdfDocument] bawaan Android dan membagikannya lewat
 * share sheet. Tampilan mengikuti palet PAKAR: pita kepala bergradasi anggur, logo UM PKU,
 * data diri, ringkasan pengerjaan pertama, tabel semua pengerjaan, catatan rumus dan
 * disclaimer. PDF polos tanpa stempel resmi (flaky.md butir 9).
 */
object PdfExporter {
    /** Ukuran A4 dalam poin PDF. */
    const val LEBAR = 595
    const val TINGGI = 842
    private const val TEPI = 44f
    private const val BARIS_PER_HALAMAN_PERTAMA = 14
    private const val BARIS_PER_HALAMAN = 24

    private const val ANGGUR = 0xFFB91F55.toInt()
    private const val ANGGUR_TUA = 0xFF8E173F.toInt()
    private const val COKELAT = 0xFF3B2320.toInt()
    private const val ABU = 0xFF6F5B56.toInt()
    private const val BEIGE = 0xFFE5CCC2.toInt()
    private const val KREM = 0xFFF7F1EB.toInt()
    private const val MERAH_MUDA = 0xFFF9DDE9.toInt()
    private const val PUTIH = 0xFFFFFFFF.toInt()

    /** Membagi baris tabel ke halaman-halaman. */
    fun bagiHalaman(jumlah: Int): List<IntRange> {
        if (jumlah == 0) return listOf(IntRange.EMPTY)
        val hasil = mutableListOf(0 until minOf(jumlah, BARIS_PER_HALAMAN_PERTAMA))
        var mulai = BARIS_PER_HALAMAN_PERTAMA
        while (mulai < jumlah) {
            hasil += mulai until minOf(jumlah, mulai + BARIS_PER_HALAMAN)
            mulai += BARIS_PER_HALAMAN
        }
        return hasil
    }

    /** Menulis PDF ke [berkas]. Dijalankan di luar thread utama. */
    fun tulis(context: Context, laporan: LaporanKuis, berkas: File, zona: TimeZone = TimeZone.getDefault()) {
        val dok = PdfDocument()
        try {
            val halaman = bagiHalaman(laporan.hasil.size)
            halaman.forEachIndexed { i, baris ->
                val info = PdfDocument.PageInfo.Builder(LEBAR, TINGGI, i + 1).create()
                val page = dok.startPage(info)
                gambarHalaman(context, page.canvas, laporan, i, halaman.size, baris, zona)
                dok.finishPage(page)
            }
            berkas.parentFile?.mkdirs()
            berkas.outputStream().use { dok.writeTo(it) }
        } finally {
            dok.close()
        }
    }

    /** Berkas tujuan di cache aplikasi, folder yang dibagikan lewat FileProvider. */
    fun berkasEkspor(context: Context): File = File(File(context.cacheDir, "ekspor"), "hasil_kuis_pakar.pdf")

    /** Membuka share sheet Android untuk berkas PDF. */
    fun bagikan(context: Context, berkas: File) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.berkas", berkas)
        val kirim = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Hasil kuis PAKAR")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(
            Intent.createChooser(kirim, "Bagikan hasil kuis").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }

    /**
     * Menggambar satu halaman di [canvas] berukuran [LEBAR]×[TINGGI]. Dipisah dari
     * [tulis] agar bisa digambar ke Bitmap untuk pemeriksaan tampilan di unit test.
     */
    fun gambarHalaman(
        context: Context,
        canvas: Canvas,
        laporan: LaporanKuis,
        indeksHalaman: Int,
        jumlahHalaman: Int,
        baris: IntRange,
        zona: TimeZone = TimeZone.getDefault(),
    ) {
        val serif = font(context, R.font.fraunces_semibold, Typeface.SERIF)
        val biasa = font(context, R.font.plus_jakarta_sans_regular, Typeface.DEFAULT)
        val tebal = font(context, R.font.plus_jakarta_sans_bold, Typeface.DEFAULT_BOLD)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        fun teks(ukuran: Float, warna: Int, tf: Typeface) = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = ukuran; color = warna; typeface = tf
        }

        canvas.drawColor(KREM)
        var y: Float
        if (indeksHalaman == 0) {
            // Pita kepala bergradasi anggur.
            p.shader = LinearGradient(0f, 0f, LEBAR.toFloat(), 150f, ANGGUR, ANGGUR_TUA, Shader.TileMode.CLAMP)
            canvas.drawRect(0f, 0f, LEBAR.toFloat(), 150f, p)
            p.shader = null
            p.color = 0x14FFFFFF
            canvas.drawCircle(LEBAR - 20f, -10f, 120f, p)
            canvas.drawText("PAKAR", TEPI, 74f, teks(34f, PUTIH, serif))
            canvas.drawText("Laporan hasil kuis pengetahuan kanker payudara", TEPI, 102f, teks(12f, PUTIH, biasa))
            canvas.drawText("Platform Aplikasi Kanker", TEPI, 122f, teks(10f, 0xDDFFFFFF.toInt(), biasa))
            gambarLogo(context, canvas, RectF(LEBAR - TEPI - 150f, 42f, LEBAR - TEPI, 104f))
            y = 186f

            // Data diri.
            canvas.drawText("DATA DIRI", TEPI, y, teks(9f, ABU, tebal)); y += 20f
            canvas.drawText(laporan.nama, TEPI, y, teks(17f, COKELAT, serif)); y += 18f
            laporan.email?.let { canvas.drawText(it, TEPI, y, teks(11f, ABU, biasa)); y += 16f }
            canvas.drawText("Diekspor: ${Formatters.tanggalJam(laporan.diekspor, zona)}", TEPI, y, teks(11f, ABU, biasa))
            y += 26f

            // Ringkasan pengerjaan pertama (dipakai untuk analisis penelitian).
            val pertama = laporan.hasil.lastOrNull()
            val kotak = RectF(TEPI, y, LEBAR - TEPI, y + 92f)
            kartu(canvas, kotak, p)
            if (pertama == null) {
                canvas.drawText("Belum ada hasil kuis.", kotak.left + 18f, kotak.top + 52f, teks(13f, COKELAT, biasa))
            } else {
                canvas.drawText("PENGERJAAN PERTAMA", kotak.left + 18f, kotak.top + 26f, teks(9f, ABU, tebal))
                canvas.drawText("${pertama.nilai.skor}%", kotak.left + 18f, kotak.top + 70f, teks(34f, ANGGUR, serif))
                val kanan = kotak.left + 150f
                canvas.drawText("Kategori: ${pertama.nilai.kategori.label}", kanan, kotak.top + 44f, teks(13f, COKELAT, tebal))
                canvas.drawText(
                    "${pertama.nilai.benar} dari ${BankSoal.JUMLAH} jawaban benar · " +
                        (pertama.selesaiPada?.let { Formatters.tanggalJam(it, zona) } ?: "waktu tidak diketahui"),
                    kanan, kotak.top + 64f, teks(10.5f, ABU, biasa),
                )
            }
            y = kotak.bottom + 34f
            canvas.drawText("Semua pengerjaan (${laporan.hasil.size})", TEPI, y, teks(15f, ANGGUR, serif))
            y += 16f
        } else {
            canvas.drawText("PAKAR · Laporan hasil kuis (lanjutan)", TEPI, 56f, teks(11f, ABU, tebal))
            y = 78f
        }

        // Tabel.
        if (!baris.isEmpty()) {
            val kolom = floatArrayOf(TEPI + 14f, TEPI + 100f, TEPI + 290f, TEPI + 360f, TEPI + 430f)
            val judul = listOf("Ke-", "Tanggal", "Benar", "Skor", "Kategori")
            val tinggiBaris = 24f
            val kepala = RectF(TEPI, y, LEBAR - TEPI, y + tinggiBaris)
            p.color = MERAH_MUDA
            canvas.drawRoundRect(kepala, 8f, 8f, p)
            judul.forEachIndexed { i, j -> canvas.drawText(j, kolom[i], kepala.top + 16f, teks(9.5f, ANGGUR_TUA, tebal)) }
            y = kepala.bottom
            for (i in baris) {
                val h = laporan.hasil[i]
                val ke = laporan.hasil.size - i
                val r = RectF(TEPI, y, LEBAR - TEPI, y + tinggiBaris)
                if ((i - baris.first) % 2 == 1) {
                    p.color = 0xFFFFF9F5.toInt()
                    canvas.drawRect(r, p)
                }
                val isi = listOf(
                    if (ke == 1) "1 (pertama)" else "$ke",
                    h.selesaiPada?.let { Formatters.tanggalJam(it, zona) } ?: "-",
                    "${h.nilai.benar}/${BankSoal.JUMLAH}",
                    "${h.nilai.skor}%",
                    h.nilai.kategori.label,
                )
                isi.forEachIndexed { k, t ->
                    val gaya = if (k == 4) teks(10f, warnaKategori(h.nilai.kategori), tebal) else teks(10f, COKELAT, biasa)
                    canvas.drawText(t, kolom[k], r.top + 16f, gaya)
                }
                p.color = BEIGE
                canvas.drawLine(TEPI, r.bottom, LEBAR - TEPI, r.bottom, p)
                y = r.bottom
            }
        }

        // Catatan dan nomor halaman di kaki halaman.
        if (indeksHalaman == jumlahHalaman - 1) {
            val catatan = "Skor = (jumlah jawaban benar ÷ ${BankSoal.JUMLAH}) × 100. Kategori: Baik (76–100%), " +
                "Cukup (56–75%), Kurang (<56%). ${BankSoal.SUMBER} Kuis 14 pernyataan merupakan alat ukur " +
                "pengetahuan dalam penelitian ini, bukan alat diagnosis."
            val tp = teks(9f, ABU, biasa)
            val lebar = (LEBAR - 2 * TEPI).toInt()
            val tata = StaticLayout.Builder.obtain(catatan, 0, catatan.length, tp, lebar)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(2f, 1f)
                .build()
            canvas.withTranslation(TEPI, TINGGI - 70f - tata.height) { tata.draw(this) }
        }
        p.color = BEIGE
        canvas.drawLine(TEPI, TINGGI - 44f, LEBAR - TEPI, TINGGI - 44f, p)
        canvas.drawText("PAKAR · Universitas Muhammadiyah PKU Surakarta", TEPI, TINGGI - 26f, teks(8.5f, ABU, biasa))
        val nomor = "Halaman ${indeksHalaman + 1} dari $jumlahHalaman"
        val tpNomor = teks(8.5f, ABU, biasa)
        canvas.drawText(nomor, LEBAR - TEPI - tpNomor.measureText(nomor), TINGGI - 26f, tpNomor)
    }

    // --- PDF satu pengerjaan gaya aplikasi lama (revisi R5) ---
    // A4 dua halaman: halaman 1 data diri, ringkasan skor, dan tabel
    // pernyataan 1–7; halaman 2 pernyataan 8–14 dan catatan. Tabel berisi
    // pernyataan, jawaban pasien, kunci, dan nilai (Tepat/Belum tepat).

    private const val SOAL_PER_HALAMAN_HASIL = 7

    /**
     * Nama berkas PDF satu pengerjaan: deterministik per pengerjaan
     * (tanggal + potongan id, tanpa nama peserta) agar unduh ulang menimpa
     * berkas yang sama, tidak menumpuk salinan.
     */
    fun namaBerkasHasil(hasil: HasilKuis, zona: TimeZone = TimeZone.getDefault()): String {
        val potonganId = hasil.id.filter { it.isLetterOrDigit() }.take(8).ifEmpty { "kuis" }
        val tanggal = hasil.selesaiPada?.let {
            SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).apply { timeZone = zona }.format(Date(it)) + "_"
        }.orEmpty()
        return "hasil_kuis_pakar_$tanggal$potonganId.pdf"
    }

    /** Berkas tujuan PDF satu pengerjaan di cache aplikasi (untuk dibuka/dibagikan). */
    fun berkasHasil(context: Context, hasil: HasilKuis, zona: TimeZone = TimeZone.getDefault()): File =
        File(File(context.cacheDir, "ekspor"), namaBerkasHasil(hasil, zona))

    /**
     * Menulis PDF satu pengerjaan (dua halaman) ke [berkas].
     * [ke] nomor pengerjaan (1 = pertama, dipakai untuk analisis);
     * null bila tidak diketahui. Dijalankan di luar thread utama.
     */
    fun tulisHasil(
        context: Context,
        nama: String,
        email: String?,
        hasil: HasilKuis,
        ke: Int?,
        berkas: File,
        zona: TimeZone = TimeZone.getDefault(),
    ) {
        val dok = PdfDocument()
        try {
            repeat(2) { i ->
                val info = PdfDocument.PageInfo.Builder(LEBAR, TINGGI, i + 1).create()
                val page = dok.startPage(info)
                gambarHalamanHasil(context, page.canvas, nama, email, hasil, ke, i, zona)
                dok.finishPage(page)
            }
            berkas.parentFile?.mkdirs()
            berkas.outputStream().use { dok.writeTo(it) }
        } finally {
            dok.close()
        }
    }

    /**
     * Menyimpan PDF hasil ke Unduhan/PAKAR lewat MediaStore (Android 10+),
     * menimpa berkas lama bernama sama. Mengembalikan label lokasi.
     * Di luar thread utama.
     */
    @RequiresApi(Build.VERSION_CODES.Q)
    fun simpanHasilKeUnduhan(context: Context, berkas: File): String {
        check(Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            "Android lama memakai share sheet"
        }
        val resolver = context.contentResolver
        val relatif = Environment.DIRECTORY_DOWNLOADS + "/PAKAR"
        // Hapus salinan lama milik aplikasi ini agar unduh ulang tidak menumpuk.
        resolver.query(
            MediaStore.Downloads.EXTERNAL_CONTENT_URI,
            arrayOf(MediaStore.Downloads._ID),
            "${MediaStore.Downloads.DISPLAY_NAME} = ? AND ${MediaStore.Downloads.RELATIVE_PATH} = ?",
            arrayOf(berkas.name, "$relatif/"),
            null,
        )?.use { kursor ->
            while (kursor.moveToNext()) {
                val id = kursor.getLong(0)
                resolver.delete(
                    android.content.ContentUris.withAppendedId(MediaStore.Downloads.EXTERNAL_CONTENT_URI, id),
                    null, null,
                )
            }
        }
        val nilai = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, berkas.name)
            put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
            put(MediaStore.Downloads.RELATIVE_PATH, relatif)
            put(MediaStore.Downloads.IS_PENDING, 1)
        }
        val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, nilai)
            ?: error("Unduhan tidak bisa dibuat")
        try {
            val keluar = resolver.openOutputStream(uri, "wt") ?: error("Unduhan tidak bisa ditulis")
            berkas.inputStream().use { masuk -> keluar.use { masuk.copyTo(it) } }
            nilai.clear()
            nilai.put(MediaStore.Downloads.IS_PENDING, 0)
            resolver.update(uri, nilai, null, null)
        } catch (e: Exception) {
            resolver.delete(uri, null, null)
            throw e
        }
        return "Unduhan/PAKAR/${berkas.name}"
    }

    /** Membuka PDF dengan aplikasi pembaca PDF di HP. */
    fun buka(context: Context, berkas: File) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.berkas", berkas)
        val lihat = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/pdf")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(lihat)
    }

    /**
     * Menggambar satu halaman PDF hasil (0 atau 1) di [canvas] berukuran
     * [LEBAR]×[TINGGI]; dipisah agar bisa diperiksa visual di unit test.
     */
    fun gambarHalamanHasil(
        context: Context,
        canvas: Canvas,
        nama: String,
        email: String?,
        hasil: HasilKuis,
        ke: Int?,
        indeksHalaman: Int,
        zona: TimeZone = TimeZone.getDefault(),
    ) {
        val serif = font(context, R.font.fraunces_semibold, Typeface.SERIF)
        val biasa = font(context, R.font.plus_jakarta_sans_regular, Typeface.DEFAULT)
        val tebal = font(context, R.font.plus_jakarta_sans_bold, Typeface.DEFAULT_BOLD)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        fun teks(ukuran: Float, warna: Int, tf: Typeface) = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = ukuran; color = warna; typeface = tf
        }

        canvas.drawColor(KREM)
        var y: Float
        if (indeksHalaman == 0) {
            p.shader = LinearGradient(0f, 0f, LEBAR.toFloat(), 150f, ANGGUR, ANGGUR_TUA, Shader.TileMode.CLAMP)
            canvas.drawRect(0f, 0f, LEBAR.toFloat(), 150f, p)
            p.shader = null
            p.color = 0x14FFFFFF
            canvas.drawCircle(LEBAR - 20f, -10f, 120f, p)
            canvas.drawText("PAKAR", TEPI, 74f, teks(34f, PUTIH, serif))
            canvas.drawText("Hasil kuis pengetahuan kanker payudara", TEPI, 102f, teks(12f, PUTIH, biasa))
            canvas.drawText("Platform Aplikasi Kanker", TEPI, 122f, teks(10f, 0xDDFFFFFF.toInt(), biasa))
            gambarLogo(context, canvas, RectF(LEBAR - TEPI - 150f, 42f, LEBAR - TEPI, 104f))
            y = 186f

            canvas.drawText("DATA DIRI", TEPI, y, teks(9f, ABU, tebal)); y += 20f
            canvas.drawText(nama, TEPI, y, teks(17f, COKELAT, serif)); y += 18f
            email?.let { canvas.drawText(it, TEPI, y, teks(11f, ABU, biasa)); y += 16f }
            val kapan = hasil.selesaiPada?.let { Formatters.tanggalJam(it, zona) } ?: "waktu tidak diketahui"
            val labelKe = when (ke) {
                1 -> "Pengerjaan pertama · "
                null -> ""
                else -> "Pengerjaan ke-$ke · "
            }
            canvas.drawText("$labelKe$kapan", TEPI, y, teks(11f, ABU, biasa))
            y += 26f

            val kotak = RectF(TEPI, y, LEBAR - TEPI, y + 92f)
            kartu(canvas, kotak, p)
            canvas.drawText(
                if (ke == 1) "SKOR PENGERJAAN PERTAMA" else "SKOR PENGERJAAN INI",
                kotak.left + 18f, kotak.top + 26f, teks(9f, ABU, tebal),
            )
            canvas.drawText("${hasil.nilai.skor}%", kotak.left + 18f, kotak.top + 70f, teks(34f, ANGGUR, serif))
            val kanan = kotak.left + 150f
            canvas.drawText("Kategori: ${hasil.nilai.kategori.label}", kanan, kotak.top + 44f, teks(13f, COKELAT, tebal))
            canvas.drawText(
                "${hasil.nilai.benar} dari ${BankSoal.JUMLAH} jawaban benar · ${hasil.nilai.salah} belum tepat",
                kanan, kotak.top + 64f, teks(10.5f, ABU, biasa),
            )
            if (ke == 1) {
                canvas.drawText(
                    "Skor ini yang dipakai untuk analisis penelitian.",
                    kanan, kotak.top + 82f, teks(10.5f, ABU, biasa),
                )
            }
            y = kotak.bottom + 34f
            canvas.drawText("Jawaban saya", TEPI, y, teks(15f, ANGGUR, serif))
            y += 16f
        } else {
            canvas.drawText("PAKAR · Hasil kuis (lanjutan)", TEPI, 56f, teks(11f, ABU, tebal))
            y = 78f
        }

        // Tabel pernyataan/jawaban/kunci/nilai, 7 pernyataan per halaman.
        val kolomNo = TEPI + 10f
        val kolomPernyataan = TEPI + 44f
        val lebarPernyataan = 252
        val kolomJawaban = TEPI + 308f
        val kolomKunci = TEPI + 376f
        val kolomNilai = TEPI + 428f
        val tinggiKepala = 24f
        val kepala = RectF(TEPI, y, LEBAR - TEPI, y + tinggiKepala)
        p.color = MERAH_MUDA
        canvas.drawRoundRect(kepala, 8f, 8f, p)
        listOf(kolomNo to "No", kolomPernyataan to "Pernyataan", kolomJawaban to "Jawabanmu", kolomKunci to "Kunci", kolomNilai to "Nilai")
            .forEach { (x, judul) -> canvas.drawText(judul, x, kepala.top + 16f, teks(9.5f, ANGGUR_TUA, tebal)) }
        y = kepala.bottom

        val mulai = indeksHalaman * SOAL_PER_HALAMAN_HASIL
        BankSoal.semua.subList(mulai, minOf(mulai + SOAL_PER_HALAMAN_HASIL, BankSoal.JUMLAH))
            .forEachIndexed { urut, soal ->
                val tpPernyataan = teks(10f, COKELAT, biasa)
                val tata = StaticLayout.Builder
                    .obtain(soal.pernyataan, 0, soal.pernyataan.length, tpPernyataan, lebarPernyataan)
                    .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                    .setLineSpacing(2f, 1f)
                    .build()
                val tinggiBaris = maxOf(tata.height + 16f, 36f)
                val r = RectF(TEPI, y, LEBAR - TEPI, y + tinggiBaris)
                if (urut % 2 == 1) {
                    p.color = 0xFFFFF9F5.toInt()
                    canvas.drawRect(r, p)
                }
                val atas = r.top + 18f
                canvas.drawText("${soal.nomor}", kolomNo, atas, teks(10f, ABU, tebal))
                canvas.withTranslation(kolomPernyataan, r.top + 8f) { tata.draw(this) }
                val jawaban = hasil.jawaban[soal.nomor]
                canvas.drawText(
                    when (jawaban) { true -> "Benar"; false -> "Salah"; null -> "-" },
                    kolomJawaban, atas, teks(10f, COKELAT, biasa),
                )
                canvas.drawText(if (soal.kunciBenar) "Benar" else "Salah", kolomKunci, atas, teks(10f, COKELAT, biasa))
                when {
                    jawaban == null -> canvas.drawText("-", kolomNilai, atas, teks(10f, ABU, biasa))
                    jawaban == soal.kunciBenar ->
                        canvas.drawText("Tepat", kolomNilai, atas, teks(10f, warnaKategori(Kategori.BAIK), tebal))
                    else ->
                        canvas.drawText("Belum tepat", kolomNilai, atas, teks(10f, ANGGUR_TUA, tebal))
                }
                p.color = BEIGE
                canvas.drawLine(TEPI, r.bottom, LEBAR - TEPI, r.bottom, p)
                y = r.bottom
            }

        if (indeksHalaman == 1) {
            val catatan = "Skor = (jumlah jawaban benar ÷ ${BankSoal.JUMLAH}) × 100. Kategori: Baik (76–100%), " +
                "Cukup (56–75%), Kurang (<56%). ${BankSoal.SUMBER} Kuis 14 pernyataan merupakan alat ukur " +
                "pengetahuan dalam penelitian ini, bukan alat diagnosis."
            val tp = teks(9f, ABU, biasa)
            val lebar = (LEBAR - 2 * TEPI).toInt()
            val tata = StaticLayout.Builder.obtain(catatan, 0, catatan.length, tp, lebar)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(2f, 1f)
                .build()
            canvas.withTranslation(TEPI, TINGGI - 70f - tata.height) { tata.draw(this) }
        }
        p.color = BEIGE
        canvas.drawLine(TEPI, TINGGI - 44f, LEBAR - TEPI, TINGGI - 44f, p)
        canvas.drawText("PAKAR · Universitas Muhammadiyah PKU Surakarta", TEPI, TINGGI - 26f, teks(8.5f, ABU, biasa))
        val nomor = "Halaman ${indeksHalaman + 1} dari 2"
        val tpNomor = teks(8.5f, ABU, biasa)
        canvas.drawText(nomor, LEBAR - TEPI - tpNomor.measureText(nomor), TINGGI - 26f, tpNomor)
    }

    private fun warnaKategori(k: Kategori): Int = when (k) {
        Kategori.BAIK -> 0xFF2E7D4F.toInt()
        Kategori.CUKUP -> 0xFF8A5A12.toInt()
        Kategori.KURANG -> ANGGUR_TUA
    }

    private fun kartu(canvas: Canvas, r: RectF, p: Paint) {
        p.color = PUTIH
        canvas.drawRoundRect(r, 16f, 16f, p)
        p.style = Paint.Style.STROKE
        p.strokeWidth = 1f
        p.color = BEIGE
        canvas.drawRoundRect(r, 16f, 16f, p)
        p.style = Paint.Style.FILL
    }

    private fun gambarLogo(context: Context, canvas: Canvas, kotak: RectF) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = PUTIH }
        canvas.drawRoundRect(kotak, 14f, 14f, p)
        val logo = BitmapFactory.decodeResource(context.resources, R.drawable.logo_umpku_official) ?: return
        val ruang = RectF(kotak.left + 10f, kotak.top + 8f, kotak.right - 10f, kotak.bottom - 8f)
        val skala = minOf(ruang.width() / logo.width, ruang.height() / logo.height)
        val w = logo.width * skala
        val h = logo.height * skala
        val tujuan = RectF(ruang.centerX() - w / 2, ruang.centerY() - h / 2, ruang.centerX() + w / 2, ruang.centerY() + h / 2)
        canvas.drawBitmap(logo, null, tujuan, Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG))
    }

    private fun font(context: Context, id: Int, cadangan: Typeface): Typeface =
        runCatching { ResourcesCompat.getFont(context, id) }.getOrNull() ?: cadangan
}
