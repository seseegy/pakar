package id.snr.pakar.ui.theme

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor

// Palet PAKAR, plan.md bagian 4.1. Diambil dari ilustrasi lama dan ikon aplikasi.

/** Merah anggur: tombol utama, judul, penanda aktif. */
val Anggur = Color(0xFFB91F55)

/** Anggur tua: varian utama. */
val AnggurTua = Color(0xFF8E173F)

/** Merah muda lembut: latar penanda dan wadah warna utama. */
val MerahMudaLembut = Color(0xFFF9DDE9)

/** Krem hangat: latar seluruh layar. */
val KremHangat = Color(0xFFF7F1EB)

/** Putih krem: permukaan kartu. */
val PutihKrem = Color(0xFFFFF9F5)

/** Terakota: warna sekunder. */
val Terakota = Color(0xFFA26961)

/** Jingga logo UM PKU. Hanya untuk area logo, tidak untuk tombol atau teks. */
val JinggaLogo = Color(0xFFF77109)

/** Cokelat tua: teks utama di atas krem. */
val CokelatTua = Color(0xFF3B2320)

/** Abu hangat: teks sekunder. */
val AbuHangat = Color(0xFF6F5B56)

/** Beige: garis tepi kartu dan pemisah. */
val Beige = Color(0xFFE5CCC2)

/** Hijau daun: status sukses. */
val HijauDaun = Color(0xFF2E7D4F)

/** Kuning madu: status peringatan. */
val KuningMadu = Color(0xFFB7791F)

/** Latar jawaban kuis benar. */
val LatarBenar = Color(0xFFE3F3E9)

/** Latar jawaban kuis salah. */
val LatarSalah = Color(0xFFFBE0E6)

/** Latar kategori Cukup: kuning madu yang sangat lembut (turunan KuningMadu). */
val LatarCukup = Color(0xFFF8ECD6)

/** Teks di atas warna anggur. */
val Putih = Color(0xFFFFFFFF)

// Warna turunan untuk kesan premium (plan.md 4.1). Hanya olahan palet di atas.

/** Gradasi anggur diagonal: tombol utama, kartu sorotan, lingkar progres. */
val GradasiAnggur: Brush = Brush.linearGradient(
    colors = listOf(Anggur, AnggurTua),
    start = Offset.Zero,
    end = Offset.Infinite,
)

/** Gradasi anggur saat tombol dinonaktifkan: datar dan pudar. */
val GradasiNonaktif: Brush = SolidColor(Beige)

/** Warna bayangan kartu: anggur tua 10 %. */
val BayanganKartu = AnggurTua.copy(alpha = 0.10f)

/** Warna bayangan tombol utama: anggur tua 18 %. */
val BayanganTombol = AnggurTua.copy(alpha = 0.18f)

/** Kilau tepi atas kartu: putih 60 %. */
val KilauTepi = Putih.copy(alpha = 0.60f)

/** Semburat merah muda di sudut atas latar. */
val SemburatLatar = MerahMudaLembut.copy(alpha = 0.85f)
