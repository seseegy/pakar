package id.snr.pakar.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp
import id.snr.pakar.R

// Tipografi PAKAR, plan.md bagian 4.2. Font disertakan di res/font (lisensi SIL OFL 1.1,
// teks lisensi di assets/licenses/).

/** Serif anggun untuk judul besar dan judul layar. */
val Fraunces = FontFamily(
    Font(R.font.fraunces_semibold, FontWeight.SemiBold),
)

/** Sans-serif modern untuk semua teks lain. */
val PlusJakartaSans = FontFamily(
    Font(R.font.plus_jakarta_sans_regular, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans_medium, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans_semibold, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans_bold, FontWeight.Bold),
)

/** Jarak baris dibagi rata di atas dan bawah teks agar teks tampak di tengah wadahnya. */
private val TinggiBarisSeimbang = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None,
)

private fun serif(ukuran: Int, tinggiBaris: Int) = TextStyle(
    fontFamily = Fraunces,
    fontWeight = FontWeight.SemiBold,
    fontSize = ukuran.sp,
    lineHeight = tinggiBaris.sp,
    letterSpacing = (-0.2).sp,
    lineHeightStyle = TinggiBarisSeimbang,
)

private fun sans(
    ukuran: Int,
    tinggiBaris: Int,
    tebal: FontWeight,
    jarakHuruf: Float = 0f,
) = TextStyle(
    fontFamily = PlusJakartaSans,
    fontWeight = tebal,
    fontSize = ukuran.sp,
    lineHeight = tinggiBaris.sp,
    letterSpacing = jarakHuruf.sp,
    lineHeightStyle = TinggiBarisSeimbang,
)

val PAKARTypography = Typography(
    // Sapaan besar, angka skor.
    displaySmall = serif(36, 44),
    // Judul beranda, judul dashboard.
    headlineLarge = serif(32, 40),
    headlineMedium = serif(28, 36),
    // Judul layar, judul modul.
    headlineSmall = serif(24, 32),
    // Judul kartu besar, nama pasien.
    titleLarge = sans(20, 28, FontWeight.Bold),
    // Judul bagian, judul kartu.
    titleMedium = sans(16, 24, FontWeight.Bold),
    titleSmall = sans(14, 20, FontWeight.SemiBold),
    // Isi materi: tinggi baris ±1,6 agar nyaman dibaca lama.
    bodyLarge = sans(16, 26, FontWeight.Normal),
    // Teks bantuan, keterangan.
    bodyMedium = sans(14, 22, FontWeight.Normal),
    bodySmall = sans(12, 18, FontWeight.Normal),
    // Tombol, tab.
    labelLarge = sans(15, 20, FontWeight.SemiBold, jarakHuruf = 0.2f),
    // Chip, label kecil, "overline".
    labelMedium = sans(12, 16, FontWeight.SemiBold, jarakHuruf = 0.4f),
    labelSmall = sans(11, 16, FontWeight.SemiBold, jarakHuruf = 0.5f),
)

/** Angka tabular untuk skor dan statistik, agar tidak bergoyang saat beranimasi. */
val AngkaTabular: TextStyle = TextStyle(fontFeatureSettings = "tnum")
