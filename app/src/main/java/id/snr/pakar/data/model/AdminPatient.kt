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
    /** Jumlah bagian materi yang sudah diselesaikan seluruh pasien. */
    val bagianSelesai: Int = 0,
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
    /** Jumlah bagian yang sudah selesai. */
    val bagianSelesai: Int = 0,
    /** Waktu terakhir membuka bagian materi; null bila belum pernah. */
    val terakhirDibaca: Long? = null,
)

/** Progres tiap modul (view admin_module_progress). */
data class AdminModul(
    val modulId: Int,
    /** Jumlah pasien yang seluruh bagian modulnya selesai. */
    val selesai: Int,
    val totalPasien: Int,
    /** Jumlah baris bagian yang sudah selesai (semua pasien). */
    val bagianSelesai: Int = 0,
    /** Jumlah bagian dalam modul ini. */
    val totalBagian: Int = 0,
)

/** Data lengkap dashboard. */
data class DataDashboard(
    val ringkasan: AdminOverview,
    val modul: List<AdminModul>,
    val pasien: List<AdminPatient>,
)
