package id.snr.pakar.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Tipografi PAKAR, plan.md bagian 4.2. Font sistem (Roboto di Android).
private val Bawaan = Typography()

val PAKARTypography = Typography(
    // Judul beranda, judul dashboard.
    headlineLarge = Bawaan.headlineLarge.copy(fontSize = 32.sp, lineHeight = 40.sp),
    // Judul layar, judul modul.
    headlineSmall = Bawaan.headlineSmall.copy(fontSize = 24.sp, lineHeight = 32.sp),
    // Judul kartu besar, nama pasien.
    titleLarge = Bawaan.titleLarge.copy(fontSize = 22.sp, lineHeight = 28.sp),
    // Judul bagian, judul kartu.
    titleMedium = Bawaan.titleMedium.copy(
        fontSize = 16.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.Bold,
    ),
    // Isi materi: tinggi baris 1,6 agar nyaman dibaca lama.
    bodyLarge = Bawaan.bodyLarge.copy(fontSize = 16.sp, lineHeight = 25.6.sp),
    // Teks bantuan, keterangan.
    bodyMedium = Bawaan.bodyMedium.copy(fontSize = 14.sp, lineHeight = 20.sp),
    // Tombol, tab.
    labelLarge = Bawaan.labelLarge.copy(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Bold,
    ),
    // Chip, label kecil.
    labelMedium = Bawaan.labelMedium.copy(fontSize = 12.sp, lineHeight = 16.sp),
)
