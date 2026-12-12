package id.snr.pakar.ui.screens.quiz

import android.content.Context
import android.os.Build
import id.snr.pakar.data.repository.HasilKuis
import id.snr.pakar.util.PdfExporter
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Hasil unduhan PDF satu pengerjaan: berkas cache siap dibuka/dibagikan. */
data class UnduhanPdfHasil(
    val berkas: File,
    /** Label lokasi tersimpan, misalnya "Unduhan/PAKAR/..."; null di Android lama. */
    val lokasi: String?,
)

/**
 * Membuat PDF hasil satu pengerjaan (revisi R5): ditulis ke cache aplikasi,
 * lalu di Android 10+ disimpan ke Unduhan/PAKAR. Di Android 9 ke bawah
 * berkas cache dibagikan lewat share sheet agar bisa disimpan dari sana,
 * tanpa izin penyimpanan lama.
 */
suspend fun unduhPdfHasil(
    konteks: Context,
    nama: String,
    email: String?,
    hasil: HasilKuis,
    ke: Int?,
): Result<UnduhanPdfHasil> = runCatching {
    withContext(Dispatchers.IO) {
        val berkas = PdfExporter.berkasHasil(konteks, hasil)
        PdfExporter.tulisHasil(konteks, nama, email, hasil, ke, berkas)
        val lokasi = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            PdfExporter.simpanHasilKeUnduhan(konteks, berkas)
        } else {
            null
        }
        UnduhanPdfHasil(berkas, lokasi)
    }
}
