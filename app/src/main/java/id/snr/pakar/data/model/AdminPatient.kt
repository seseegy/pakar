package id.snr.pakar.data.model

import id.snr.pakar.domain.Kategori

/** Ringkasan seluruh pasien (view admin_overview). */
data class AdminOverview(
    val totalPasien: Int,
    val sudahKuis: Int,
    val mengulang: Int,
    /** Rata-rata skor pengerjaan pertama; null bila belum ada yang mengerjakan kuis. */
    val rataRataSkorPertama: Double?,
    val baik: Int,
    val cukup: Int,
    val kurang: Int,
)

/** Satu baris pasien (view admin_patients). Waktu dalam epoch milidetik. */
data class AdminPatient(
    val id: String,
    val nama: String,
    val terdaftar: Long?,
    val panduanSelesai: Boolean,
    val setujuPada: Long?,
    val modulSelesai: Int,
    val jumlahKuis: Int,
    val skorPertama: Int?,
    val kategoriPertama: Kategori?,
    val kuisPertamaPada: Long?,
    val skorTerakhir: Int?,
    val kategoriTerakhir: Kategori?,
    val kuisTerakhirPada: Long?,
    /** Cara masuk akun: "email" atau "google" (rekap R4/R6). */
    val caraMasuk: String = "email",
    val versiPersetujuan: Int = 1,
    /** Bagian materi selesai dari 18 (progres per bagian R2). */
    val bagianSelesai: Int = 0,
) {
    val labelCaraMasuk: String get() = if (caraMasuk == "google") "Google" else "Email"
}

/** Jumlah pasien yang menyelesaikan tiap modul (view admin_module_progress). */
data class AdminModul(val modulId: Int, val selesai: Int, val totalPasien: Int)

/** Data lengkap dashboard. */
data class DataDashboard(
    val ringkasan: AdminOverview,
    val modul: List<AdminModul>,
    val pasien: List<AdminPatient>,
)
