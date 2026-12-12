package id.snr.pakar.util

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.annotation.RequiresApi
import androidx.core.content.FileProvider
import java.io.File

/**
 * Bagikan Aplikasi (revisi R5, seperti aplikasi lama): membagikan berkas APK yang
 * sedang terpasang, menyimpannya ke folder pilihan (SAF/Drive), ke Unduhan, atau
 * membagikan pesan teks. Berkas disalin dulu ke cache ekspor agar bisa dibagikan
 * lewat FileProvider yang sama dengan PDF/CSV.
 */
object BagikanAplikasi {
    const val MIME_APK = "application/vnd.android.package-archive"
    const val NAMA_BERKAS = "PAKAR.apk"

    /** Pesan teks yang dibagikan; tanpa tautan unduhan karena tidak ada website. */
    const val PESAN =
        "PAKAR (Platform Aplikasi Kanker) adalah aplikasi edukasi kanker payudara: " +
            "empat modul materi dan kuis 14 pernyataan. Minta berkas APK-nya dari " +
            "pengirim pesan ini, lalu pasang di HP Android kamu."

    /** Catatan izin memasang dari sumber tidak dikenal, tampil di lembar bagikan. */
    const val CATATAN_IZIN =
        "Di HP penerima, Android mungkin meminta izin memasang aplikasi dari " +
            "sumber tidak dikenal. Izinkan hanya untuk aplikasi pengirim berkas ini, " +
            "lalu pasang PAKAR seperti biasa."

    fun berkasTujuan(context: Context): File =
        File(File(context.cacheDir, "ekspor"), NAMA_BERKAS)

    /** True bila APK terpasang sebagai split bundle; yang dibagikan hanya APK dasar. */
    fun adaSplit(context: Context): Boolean =
        !context.applicationInfo.splitSourceDirs.isNullOrEmpty()

    /** Menyalin APK terpasang ke cache ekspor. Dijalankan di luar thread utama. */
    fun siapkan(context: Context): File {
        val sumber = File(context.applicationInfo.sourceDir)
        val tujuan = berkasTujuan(context)
        tujuan.parentFile?.mkdirs()
        sumber.inputStream().use { masuk ->
            tujuan.outputStream().use { keluar -> masuk.copyTo(keluar) }
        }
        return tujuan
    }

    /** Membuka share sheet Android untuk berkas APK. */
    fun bagikanBerkas(context: Context, berkas: File) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.berkas", berkas)
        val kirim = Intent(Intent.ACTION_SEND).apply {
            type = MIME_APK
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Aplikasi PAKAR")
            putExtra(Intent.EXTRA_TEXT, PESAN)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(
            Intent.createChooser(kirim, "Bagikan aplikasi PAKAR")
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }

    /** Membuka share sheet Android untuk pesan teks saja. */
    fun bagikanPesan(context: Context) {
        val kirim = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Aplikasi PAKAR")
            putExtra(Intent.EXTRA_TEXT, PESAN)
        }
        context.startActivity(
            Intent.createChooser(kirim, "Bagikan pesan PAKAR")
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }

    /** Menulis berkas APK ke [uri] pilihan pengguna (SAF: folder/Drive). Di luar thread utama. */
    fun tulisKe(context: Context, uri: Uri, berkas: File) {
        val keluar = context.contentResolver.openOutputStream(uri, "wt")
            ?: error("Folder tujuan tidak bisa ditulis")
        berkas.inputStream().use { masuk -> keluar.use { masuk.copyTo(it) } }
    }

    /**
     * Menyimpan APK ke Unduhan/PAKAR lewat MediaStore (Android 10+).
     * Mengembalikan label lokasi untuk ditampilkan. Di luar thread utama.
     */
    @RequiresApi(Build.VERSION_CODES.Q)
    fun simpanKeUnduhan(context: Context, berkas: File): String {
        check(Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            "Android lama memakai pemilih folder"
        }
        val resolver = context.contentResolver
        val nilai = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, NAMA_BERKAS)
            put(MediaStore.Downloads.MIME_TYPE, MIME_APK)
            put(
                MediaStore.Downloads.RELATIVE_PATH,
                Environment.DIRECTORY_DOWNLOADS + "/PAKAR",
            )
            put(MediaStore.Downloads.IS_PENDING, 1)
        }
        val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, nilai)
            ?: error("Unduhan tidak bisa dibuat")
        try {
            tulisKe(context, uri, berkas)
            nilai.clear()
            nilai.put(MediaStore.Downloads.IS_PENDING, 0)
            resolver.update(uri, nilai, null, null)
        } catch (e: Exception) {
            resolver.delete(uri, null, null)
            throw e
        }
        return "Unduhan/PAKAR/$NAMA_BERKAS"
    }
}
