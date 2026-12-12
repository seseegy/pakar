package id.snr.pakar.util

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.withTranslation
import id.snr.pakar.R
import id.snr.pakar.data.repository.HasilKuis
import id.snr.pakar.domain.BankSoal
import id.snr.pakar.domain.Kategori
import java.io.File
import java.util.TimeZone

/** Isi laporan PDF hasil kuis (plan.md 5.3). */
data class LaporanKuis(
    val nama: String,
    val email: String?,
    val diekspor: Long,
    /** Pengerjaan yang dilaporkan; yang pertama dipakai (riwayat terbaru dulu). */
    val hasil: List<HasilKuis>,
)

/**
 * PDF hasil kuis seperti versi lama: A4 dua halaman, tabel 14 pernyataan
 * (pernyataan, jawaban, kunci, nilai), ringkasan skor, catatan penelitian, dan logo.
 * Halaman 1 berisi soal 1–7; halaman 2 soal 8–14 dan catatan.
 */
object PdfExporter {
    /** Ukuran A4 dalam poin PDF. */
    const val LEBAR = 595
    const val TINGGI = 842
    private const val TEPI = 36f
    private const val SOAL_PER_HALAMAN = 7

    private const val ANGGUR = 0xFFB91F55.toInt()
    private const val ANGGUR_TUA = 0xFF8E173F.toInt()
    private const val COKELAT = 0xFF3B2320.toInt()
    private const val ABU = 0xFF6F5B56.toInt()
    private const val BEIGE = 0xFFE5CCC2.toInt()
    private const val KREM = 0xFFF7F1EB.toInt()
    private const val MERAH_MUDA = 0xFFF9DDE9.toInt()
    private const val PUTIH = 0xFFFFFFFF.toInt()
    private const val HIJAU = 0xFF2E7D4F.toInt()
    private const val KUNING = 0xFF8A5A12.toInt()

    /** Baris soal yang masuk tiap halaman: 0–6 dan 7–13. */
    fun bagiHalaman(jumlah: Int): List<IntRange> {
        if (jumlah <= 0) return listOf(0 until SOAL_PER_HALAMAN)
        return (0 until jumlah step SOAL_PER_HALAMAN).map { awal ->
            awal until minOf(jumlah, awal + SOAL_PER_HALAMAN)
        }
    }

    /** Menulis PDF ke [berkas]. Dijalankan di luar thread utama. */
    fun tulis(context: Context, laporan: LaporanKuis, berkas: File, zona: TimeZone = TimeZone.getDefault()) {
        val dok = PdfDocument()
        try {
            repeat(2) { halaman ->
                val info = PdfDocument.PageInfo.Builder(LEBAR, TINGGI, halaman + 1).create()
                val page = dok.startPage(info)
                gambarHalaman(context, page.canvas, laporan, halaman, 2, bagiHalaman(BankSoal.JUMLAH)[halaman], zona)
                dok.finishPage(page)
            }
            berkas.parentFile?.mkdirs()
            berkas.outputStream().use { dok.writeTo(it) }
        } finally {
            dok.close()
        }
    }

    /** Berkas tujuan di cache aplikasi, folder yang dibagikan lewat FileProvider. */
    fun berkasEkspor(context: Context, nama: String = "hasil_kuis_pakar.pdf"): File =
        File(File(context.cacheDir, "ekspor"), nama)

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
     * Menyimpan PDF ke folder Downloads/PAKAR (Android 10+). Pada Android 9 ke bawah
     * mengembalikan kegagalan agar pemanggil memakai share sheet/SAF.
     */
    fun simpanKeUnduhan(context: Context, berkas: File, nama: String): Result<String> = runCatching {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            error("Simpan ke Unduhan otomatis hanya tersedia di Android 10 ke atas.")
        }
        val nilai = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, nama)
            put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
            put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/PAKAR")
            put(MediaStore.Downloads.IS_PENDING, 1)
        }
        val resolver = context.contentResolver
        val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, nilai)
            ?: error("Tidak dapat membuat berkas di folder Unduhan.")
        try {
            resolver.openOutputStream(uri)?.use { keluaran ->
                berkas.inputStream().use { it.copyTo(keluaran) }
                keluaran.flush()
            } ?: error("Tidak dapat menulis berkas PDF.")
            resolver.update(uri, ContentValues().apply { put(MediaStore.Downloads.IS_PENDING, 0) }, null, null)
        } catch (e: Exception) {
            resolver.delete(uri, null, null)
            throw e
        }
        "PDF tersimpan di Downloads/PAKAR/$nama"
    }

    /**
     * Menggambar satu halaman. Dipisah dari [tulis] agar bisa digambar ke Bitmap untuk
     * pemeriksaan tampilan di unit test. [baris] menentukan nomor soal yang digambar.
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
            textSize = ukuran
            color = warna
            typeface = tf
        }

        canvas.drawColor(KREM)
        val percobaan = laporan.hasil.firstOrNull()
        var y: Float

        if (indeksHalaman == 0) {
            p.shader = LinearGradient(0f, 0f, LEBAR.toFloat(), 128f, ANGGUR, ANGGUR_TUA, Shader.TileMode.CLAMP)
            canvas.drawRect(0f, 0f, LEBAR.toFloat(), 128f, p)
            p.shader = null
            p.color = 0x14FFFFFF
            canvas.drawCircle(LEBAR - 16f, -8f, 104f, p)
            canvas.drawText("PAKAR", TEPI, 62f, teks(32f, PUTIH, serif))
            canvas.drawText("Laporan Hasil Kuis Pengetahuan Kanker Payudara", TEPI, 88f, teks(11.5f, PUTIH, biasa))
            canvas.drawText("Platform Aplikasi Kanker", TEPI, 106f, teks(9.5f, 0xDDFFFFFF.toInt(), biasa))
            gambarLogo(context, canvas, RectF(LEBAR - TEPI - 140f, 34f, LEBAR - TEPI, 92f))
            y = 158f

            canvas.drawText("DATA DIRI", TEPI, y, teks(8.5f, ABU, tebal)); y += 18f
            canvas.drawText(laporan.nama, TEPI, y, teks(17f, COKELAT, serif)); y += 16f
            laporan.email?.let { canvas.drawText(it, TEPI, y, teks(10.5f, ABU, biasa)); y += 14f }
            canvas.drawText("Diekspor: ${Formatters.tanggalJam(laporan.diekspor, zona)}", TEPI, y, teks(10.5f, ABU, biasa))
            y += 22f

            val kotak = RectF(TEPI, y, LEBAR - TEPI, y + 82f)
            kartu(canvas, kotak, p)
            if (percobaan == null) {
                canvas.drawText("Belum ada hasil kuis.", kotak.left + 16f, kotak.top + 46f, teks(12f, COKELAT, biasa))
            } else {
                canvas.drawText("HASIL PENGERJAAN", kotak.left + 16f, kotak.top + 22f, teks(8.5f, ABU, tebal))
                canvas.drawText("${percobaan.nilai.skor}%", kotak.left + 16f, kotak.top + 64f, teks(32f, ANGGUR, serif))
                val kanan = kotak.left + 142f
                canvas.drawText(
                    "Kategori: ${percobaan.nilai.kategori.label}",
                    kanan, kotak.top + 40f, teks(12.5f, COKELAT, tebal),
                )
                canvas.drawText(
                    "${percobaan.nilai.benar} benar · ${percobaan.nilai.salah} salah · " +
                        (percobaan.selesaiPada?.let { Formatters.tanggalJam(it, zona) } ?: "waktu tidak diketahui"),
                    kanan, kotak.top + 60f, teks(10f, ABU, biasa),
                )
            }
            y = kotak.bottom + 24f
            canvas.drawText("Tabel Jawaban", TEPI, y, teks(14f, ANGGUR, serif))
            y += 10f
        } else {
            canvas.drawText("PAKAR · Laporan hasil kuis (lanjutan)", TEPI, 46f, teks(10.5f, ABU, tebal))
            canvas.drawText(
                "Nama: ${laporan.nama} · ${percobaan?.nilai?.skor?.let { "$it%" } ?: "-"}",
                TEPI, 64f, teks(9.5f, ABU, biasa),
            )
            y = 82f
        }

        y = gambarTabel(canvas, percobaan, baris, y, tebal, biasa)
        if (indeksHalaman == jumlahHalaman - 1) {
            catatan(canvas, y + 12f, tebal, biasa)
        }
        footer(canvas, indeksHalaman, jumlahHalaman, biasa)
    }

    /** Menggambar tabel 7 baris dan mengembalikan posisi y akhir. */
    private fun gambarTabel(
        canvas: Canvas,
        percobaan: HasilKuis?,
        baris: IntRange,
        mulaiY: Float,
        tebal: Typeface,
        biasa: Typeface,
    ): Float {
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        val no = TEPI + 8f
        val pernyataan = TEPI + 34f
        val lebarPernyataan = 292f
        val jawaban = TEPI + 334f
        val kunci = TEPI + 402f
        val nilai = TEPI + 466f
        val lebar = LEBAR - 2 * TEPI
        val tinggiKepala = 24f
        val kepala = RectF(TEPI, mulaiY, TEPI + lebar, mulaiY + tinggiKepala)
        p.color = MERAH_MUDA
        canvas.drawRoundRect(kepala, 6f, 6f, p)
        fun kepalaTeks(t: String, x: Float) = canvas.drawText(
            t, x, kepala.top + 16f,
            TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                textSize = 8.5f; color = ANGGUR_TUA; typeface = Typeface.create(tebal, Typeface.BOLD)
            },
        )
        kepalaTeks("No", no)
        kepalaTeks("Pernyataan Kuis", pernyataan)
        kepalaTeks("Jawaban", jawaban)
        kepalaTeks("Kunci", kunci)
        kepalaTeks("Nilai", nilai)

        var y = kepala.bottom
        baris.forEachIndexed { i, nomor ->
            val soal = BankSoal.semua.getOrNull(nomor) ?: return@forEachIndexed
            val jawab = percobaan?.jawaban?.get(soal.nomor)
            val cocok = jawab != null && jawab == soal.kunciBenar
            val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                textSize = 8.2f; color = COKELAT; typeface = biasa
            }
            val tata = StaticLayout.Builder.obtain(soal.pernyataan, 0, soal.pernyataan.length, tp, lebarPernyataan.toInt())
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(1f, 1f)
                .build()
            val tinggiBaris = maxOf(30f, tata.height + 14f)
            val rect = RectF(TEPI, y, TEPI + lebar, y + tinggiBaris)
            if (i % 2 == 1) {
                p.color = 0xFFFFF9F5.toInt()
                canvas.drawRect(rect, p)
            }
            p.color = BEIGE
            canvas.drawLine(TEPI, rect.bottom, TEPI + lebar, rect.bottom, p)
            canvas.drawText("${soal.nomor}", no, y + tinggiBaris / 2 + 3f, tp)
            canvas.withTranslation(pernyataan, y + 7f) { tata.draw(this) }

            val jawabTeks = jawab?.let { if (it) "Benar" else "Salah" } ?: "-"
            val kunciTeks = if (soal.kunciBenar) "Benar" else "Salah"
            canvas.drawText(jawabTeks, jawaban + 6f, y + tinggiBaris / 2 + 3f, tp)
            canvas.drawText(kunciTeks, kunci + 8f, y + tinggiBaris / 2 + 3f, tp)
            val nilaiTeks = if (cocok) "1" else "0"
            val warna = if (cocok) HIJAU else ANGGUR_TUA
            canvas.drawText(
                nilaiTeks, nilai + 10f, y + tinggiBaris / 2 + 3f,
                TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    textSize = 9f; color = warna; typeface = Typeface.create(biasa, Typeface.BOLD)
                },
            )
            y = rect.bottom
        }
        return y
    }

    private fun catatan(canvas: Canvas, y: Float, tebal: Typeface, biasa: Typeface) {
        val kotak = RectF(TEPI, y, LEBAR - TEPI, minOf(TINGGI - 70f, y + 108f))
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        kartu(canvas, kotak, p)
        canvas.drawText("CATATAN PENELITIAN & SUMBER SOAL", kotak.left + 12f, kotak.top + 18f, teks(8.5f, ANGGUR, tebal))
        val isi = "Skor = (jumlah jawaban benar ÷ ${BankSoal.JUMLAH}) × 100. Kategori: Baik (76–100%), Cukup (56–75%), " +
            "Kurang (<56%). ${BankSoal.SUMBER} Kuis 14 pernyataan merupakan alat ukur pengetahuan dalam penelitian " +
            "ini, bukan alat diagnosis."
        val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 8.5f; color = COKELAT; typeface = biasa }
        val tata = StaticLayout.Builder.obtain(isi, 0, isi.length, tp, (LEBAR - 2 * TEPI - 24f).toInt())
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(2f, 1f)
            .build()
        canvas.withTranslation(kotak.left + 12f, kotak.top + 28f) { tata.draw(this) }
    }

    private fun footer(canvas: Canvas, halaman: Int, jumlah: Int, biasa: Typeface) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = BEIGE }
        canvas.drawLine(TEPI, TINGGI - 38f, LEBAR - TEPI, TINGGI - 38f, p)
        canvas.drawText(
            "PAKAR · Universitas Muhammadiyah PKU Surakarta", TEPI, TINGGI - 22f,
            TextPaint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 8f; color = ABU; typeface = biasa },
        )
        val nomor = "Halaman ${halaman + 1} dari $jumlah"
        val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 8f; color = ABU; typeface = biasa }
        canvas.drawText(nomor, LEBAR - TEPI - tp.measureText(nomor), TINGGI - 22f, tp)
    }

    private fun teks(ukuran: Float, warna: Int, tf: Typeface) = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = ukuran; color = warna; typeface = tf
    }

    private fun kartu(canvas: Canvas, r: RectF, p: Paint) {
        p.color = PUTIH
        canvas.drawRoundRect(r, 14f, 14f, p)
        p.style = Paint.Style.STROKE
        p.strokeWidth = 1f
        p.color = BEIGE
        canvas.drawRoundRect(r, 14f, 14f, p)
        p.style = Paint.Style.FILL
    }

    private fun gambarLogo(context: Context, canvas: Canvas, kotak: RectF) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = PUTIH }
        canvas.drawRoundRect(kotak, 12f, 12f, p)
        val logo = BitmapFactory.decodeResource(context.resources, R.drawable.logo_umpku_official) ?: return
        val ruang = RectF(kotak.left + 8f, kotak.top + 6f, kotak.right - 8f, kotak.bottom - 6f)
        val skala = minOf(ruang.width() / logo.width, ruang.height() / logo.height)
        val w = logo.width * skala
        val h = logo.height * skala
        val tujuan = RectF(ruang.centerX() - w / 2, ruang.centerY() - h / 2, ruang.centerX() + w / 2, ruang.centerY() + h / 2)
        canvas.drawBitmap(logo, null, tujuan, Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG))
    }

    private fun font(context: Context, id: Int, cadangan: Typeface): Typeface =
        runCatching { ResourcesCompat.getFont(context, id) }.getOrNull() ?: cadangan
}
