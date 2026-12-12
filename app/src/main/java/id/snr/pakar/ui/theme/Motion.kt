package id.snr.pakar.ui.theme

import android.content.Context
import android.provider.Settings
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext

/** Token gerak PAKAR, plan.md bagian 4.9. Layar tidak menulis angka durasi sendiri. */
object PAKARMotion {
    /** Perubahan warna, umpan balik tekan. */
    const val SINGKAT = 150

    /** Muncul/hilang elemen, pudar-silang. */
    const val SEDANG = 300

    /** Perpindahan layar, lembar bawah. */
    const val PANJANG = 450

    /** Layar bergeser masuk/keluar (navigasi dan pergantian isi satu layar). */
    const val GESER = 420

    /** Angka dan progres yang bergerak naik. */
    const val HITUNG = 700

    /** Jeda antar-elemen yang muncul berurutan. */
    const val JEDA_BERURUTAN = 60

    /** Paling banyak elemen yang diberi jeda; sisanya muncul bersama elemen terakhir. */
    const val MAKS_BERURUTAN = 6

    /** Elemen masuk. */
    val TegasMelambat: Easing = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1.0f)

    /** Elemen keluar. */
    val TegasMempercepat: Easing = CubicBezierEasing(0.3f, 0.0f, 0.8f, 0.15f)

    /**
     * Geser layar: mulai lembut lalu melambat panjang, sehingga gerakan terlihat mengalir
     * (sekitar 15 % di 64 ms, 57 % di 128 ms, 80 % di 192 ms), bukan melompat.
     */
    val Geser: Easing = CubicBezierEasing(0.3f, 0.0f, 0.1f, 1.0f)

    /** Perubahan di tempat. */
    val Standar: Easing = CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)

    /** Pegas untuk mengecil/membesar saat disentuh. */
    fun <T> pegasTekan(): SpringSpec<T> =
        spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMediumLow)

    /** Skala elemen saat ditekan. */
    const val SKALA_TEKAN_TOMBOL = 0.97f
    const val SKALA_TEKAN_KARTU = 0.98f
}

/**
 * `true` bila pengguna mematikan animasi di pengaturan HP ("Hapus animasi", skala
 * durasi animator 0). Animasi masuk dan berurutan dimatikan; umpan balik warna tetap.
 */
val LocalKurangiGerak = staticCompositionLocalOf { false }

/** Membaca pengaturan "Hapus animasi" dari sistem. */
fun kurangiGerakAktif(context: Context): Boolean {
    val skala = Settings.Global.getFloat(
        context.contentResolver,
        Settings.Global.ANIMATOR_DURATION_SCALE,
        1f,
    )
    return skala == 0f
}

@Composable
internal fun rememberKurangiGerak(): Boolean {
    val context = LocalContext.current
    return remember(context) { kurangiGerakAktif(context) }
}
