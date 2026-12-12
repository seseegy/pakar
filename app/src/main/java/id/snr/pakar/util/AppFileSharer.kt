package id.snr.pakar.util

import android.content.ClipData
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale

/** APK yang sudah disalin ke cache agar bisa dibagikan/disimpan lewat FileProvider. */
data class ApkSiap(
    val berkas: File,
    val uri: Uri,
    val nama: String,
    val ukuranMb: String,
)

/**
 * Fitur "Bagikan Aplikasi": membagikan berkas APK, menyimpannya ke folder/Drive lewat
 * pemilih berkas, menyimpan ke Unduhan (Android 10+), atau membagikan pesan teks.
 */
object AppFileSharer {
    const val NAMA_APK = "PAKAR.apk"

    suspend fun siapkan(context: Context): Result<ApkSiap> = withContext(Dispatchers.IO) {
        runCatching {
            val info = context.applicationInfo
            if (!info.splitSourceDirs.isNullOrEmpty()) {
                error("Aplikasi ini terpasang sebagai App Bundle, bukan satu berkas APK.")
            }
            val sumber = File(info.publicSourceDir ?: info.sourceDir)
            if (!sumber.exists() || !sumber.canRead()) error("Berkas instalasi aplikasi tidak dapat dibaca.")
            val folder = File(context.cacheDir, "apk").apply { mkdirs() }
            val tujuan = File(folder, NAMA_APK)
            sumber.inputStream().use { masuk -> tujuan.outputStream().use { masuk.copyTo(it) } }
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.berkas", tujuan)
            ApkSiap(
                berkas = tujuan,
                uri = uri,
                nama = NAMA_APK,
                ukuranMb = String.format(Locale.US, "%.1f MB", tujuan.length() / (1024.0 * 1024.0)),
            )
        }
    }

    fun bagikan(context: Context, apk: ApkSiap) {
        val kirim = Intent(Intent.ACTION_SEND).apply {
            type = "application/vnd.android.package-archive"
            putExtra(Intent.EXTRA_STREAM, apk.uri)
            putExtra(Intent.EXTRA_SUBJECT, apk.nama)
            clipData = ClipData.newUri(context.contentResolver, apk.nama, apk.uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(
            Intent.createChooser(kirim, "Kirim berkas aplikasi PAKAR")
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }

    suspend fun simpanKeUnduhan(context: Context, apk: ApkSiap): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
                error("Simpan ke Unduhan otomatis hanya tersedia di Android 10 ke atas. Gunakan \"Simpan ke Drive/folder\".")
            }
            val nilai = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, apk.nama)
                put(MediaStore.Downloads.MIME_TYPE, "application/vnd.android.package-archive")
                put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/PAKAR")
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, nilai)
                ?: error("Tidak dapat membuat berkas di folder Unduhan.")
            try {
                resolver.openOutputStream(uri)?.use { keluar -> apk.berkas.inputStream().use { it.copyTo(keluar) } }
                    ?: error("Tidak dapat menulis berkas APK.")
                resolver.update(uri, ContentValues().apply { put(MediaStore.Downloads.IS_PENDING, 0) }, null, null)
            } catch (e: Exception) {
                resolver.delete(uri, null, null)
                throw e
            }
            "APK tersimpan di Downloads/PAKAR/${apk.nama}"
        }
    }

    suspend fun tulisKeUri(context: Context, tujuan: Uri, apk: ApkSiap): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            context.contentResolver.openOutputStream(tujuan)?.use { keluar ->
                apk.berkas.inputStream().use { it.copyTo(keluar) }
            } ?: error("Lokasi penyimpanan tidak dapat ditulis.")
            "APK (${apk.ukuranMb}) berhasil disimpan."
        }
    }

    fun bagikanPesan(context: Context, versi: String) {
        val teks = "PAKAR (Platform Aplikasi Kanker) versi $versi. " +
            "Aplikasi edukasi kanker payudara untuk penelitian Universitas Muhammadiyah PKU Surakarta. " +
            "Bukan alat diagnosis."
        val kirim = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, teks)
        }
        context.startActivity(
            Intent.createChooser(kirim, "Bagikan pesan aplikasi").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }
}
