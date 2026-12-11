package com.example.util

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

data class PreparedApkShare(
    val uri: Uri,
    val fileName: String,
    val sizeMbLabel: String
)

object AppFileSharer {
    private const val APK_FILE_NAME = "PAKAR_UMPKU_Surakarta.apk"

    suspend fun prepareApkForSharing(context: Context): Result<PreparedApkShare> =
        withContext(Dispatchers.IO) {
            try {
                val appInfo = context.applicationInfo
                if (!appInfo.splitSourceDirs.isNullOrEmpty()) {
                    return@withContext Result.failure(
                        IllegalStateException(
                            "Aplikasi ini terpasang dalam format split App Bundle sehingga tidak dapat dibagikan sebagai satu file APK tunggal."
                        )
                    )
                }

                val sourcePath = appInfo.publicSourceDir ?: appInfo.sourceDir
                val sourceFile = File(sourcePath)
                if (!sourceFile.exists() || !sourceFile.canRead()) {
                    return@withContext Result.failure(
                        IllegalStateException("File instalasi aplikasi tidak dapat diakses.")
                    )
                }

                val apkDir = File(context.cacheDir, "apk").apply { mkdirs() }
                val targetFile = File(apkDir, APK_FILE_NAME)
                sourceFile.inputStream().use { input ->
                    targetFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }

                val uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    targetFile
                )
                val sizeMb = targetFile.length() / (1024.0 * 1024.0)
                val sizeLabel = String.format(Locale.US, "%.1f MB", sizeMb)

                Result.success(
                    PreparedApkShare(
                        uri = uri,
                        fileName = APK_FILE_NAME,
                        sizeMbLabel = sizeLabel
                    )
                )
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun saveApkToDownloads(context: Context): Result<String> =
        withContext(Dispatchers.IO) {
            try {
                val appInfo = context.applicationInfo
                if (!appInfo.splitSourceDirs.isNullOrEmpty()) {
                    return@withContext Result.failure(
                        IllegalStateException(
                            "Aplikasi ini terpasang dalam format split App Bundle sehingga tidak dapat disimpan sebagai satu file APK tunggal."
                        )
                    )
                }
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
                    return@withContext Result.failure(
                        IllegalStateException(
                            "Gunakan tombol Bagikan File (.apk) untuk mengirim atau menyimpan ke Google Drive."
                        )
                    )
                }

                val sourcePath = appInfo.publicSourceDir ?: appInfo.sourceDir
                val sourceFile = File(sourcePath)
                if (!sourceFile.exists() || !sourceFile.canRead()) {
                    return@withContext Result.failure(
                        IllegalStateException("File instalasi aplikasi tidak dapat dibaca.")
                    )
                }
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, APK_FILE_NAME)
                    put(MediaStore.Downloads.MIME_TYPE, "application/vnd.android.package-archive")
                    put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/PAKAR")
                    put(MediaStore.Downloads.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                    ?: return@withContext Result.failure(
                        IllegalStateException("Gagal membuat file di folder Unduhan.")
                    )

                try {
                    resolver.openOutputStream(uri)?.use { output ->
                        sourceFile.inputStream().use { input ->
                            input.copyTo(output)
                        }
                        output.flush()
                    } ?: run {
                        resolver.delete(uri, null, null)
                        return@withContext Result.failure(
                            IllegalStateException("Gagal menulis file ke folder Unduhan.")
                        )
                    }

                    val completedValues = ContentValues().apply {
                        put(MediaStore.Downloads.IS_PENDING, 0)
                    }
                    resolver.update(uri, completedValues, null, null)
                } catch (writeErr: Exception) {
                    resolver.delete(uri, null, null)
                    throw writeErr
                }

                Result.success("File $APK_FILE_NAME tersimpan di folder Downloads/PAKAR.")
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun writeApkToUri(context: Context, targetUri: Uri): Result<String> =
        withContext(Dispatchers.IO) {
            try {
                val appInfo = context.applicationInfo
                if (!appInfo.splitSourceDirs.isNullOrEmpty()) {
                    return@withContext Result.failure(
                        IllegalStateException(
                            "Aplikasi ini terpasang dalam format split App Bundle sehingga tidak dapat diekspor sebagai satu file APK tunggal."
                        )
                    )
                }

                val sourcePath = appInfo.publicSourceDir ?: appInfo.sourceDir
                val sourceFile = File(sourcePath)
                if (!sourceFile.exists() || !sourceFile.canRead()) {
                    return@withContext Result.failure(
                        IllegalStateException("File instalasi aplikasi tidak dapat dibaca.")
                    )
                }

                context.contentResolver.openOutputStream(targetUri)?.use { output ->
                    sourceFile.inputStream().use { input ->
                        input.copyTo(output)
                    }
                    output.flush()
                } ?: return@withContext Result.failure(
                    IllegalStateException("Lokasi penyimpanan tujuan tidak dapat ditulis.")
                )

                val sizeMb = sourceFile.length() / (1024.0 * 1024.0)
                val sizeLabel = String.format(Locale.US, "%.1f MB", sizeMb)
                Result.success("File $APK_FILE_NAME ($sizeLabel) berhasil disimpan.")
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    fun buildShareApkIntent(context: Context, prepared: PreparedApkShare): Intent {
        return Intent(Intent.ACTION_SEND).apply {
            type = "application/octet-stream"
            putExtra(Intent.EXTRA_STREAM, prepared.uri)
            putExtra(Intent.EXTRA_SUBJECT, prepared.fileName)
            putExtra(Intent.EXTRA_TITLE, prepared.fileName)
            clipData = ClipData.newUri(context.contentResolver, prepared.fileName, prepared.uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    fun buildShareApkChooser(context: Context, prepared: PreparedApkShare): Intent {
        val baseIntent = buildShareApkIntent(context, prepared)
        return Intent.createChooser(baseIntent, "Kirim File Aplikasi PAKAR").apply {
            clipData = baseIntent.clipData
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }
}
