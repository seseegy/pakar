package id.snr.pakar.ui.components

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.ui.unit.IntOffset
import id.snr.pakar.ui.theme.PAKARMotion

/**
 * Perpindahan layar PAKAR (plan.md 4.9, direvisi atas permintaan pemilik): geser penuh,
 * tanpa pudar, agar tidak ada saat layar kosong atau "berkedip".
 *
 * - Maju: layar baru masuk dari kanan menutupi layar lama, yang bergeser 25 % ke kiri
 *   (paralaks).
 * - Kembali: kebalikannya; layar yang ditutup keluar ke kanan.
 * - Pindah tab: seperti membalik halaman, ke kiri atau ke kanan sesuai urutan tab.
 *
 * Kedua layar selalu saling menempel atau bertumpuk, jadi tidak ada celah kosong.
 */
object TransisiLayar {
    private const val PARALAKS = 4

    private fun gerak(): FiniteAnimationSpec<IntOffset> =
        tween(PAKARMotion.GESER, easing = PAKARMotion.Geser)

    val masuk: EnterTransition = slideInHorizontally(gerak()) { it }
    val keluar: ExitTransition = slideOutHorizontally(gerak()) { -it / PARALAKS }
    val masukKembali: EnterTransition = slideInHorizontally(gerak()) { -it / PARALAKS }
    val keluarKembali: ExitTransition = slideOutHorizontally(gerak()) { it }

    /** Pindah tab: [maju] = tab tujuan berada di kanan tab asal. */
    fun tabMasuk(maju: Boolean): EnterTransition = slideInHorizontally(gerak()) { if (maju) it else -it }
    fun tabKeluar(maju: Boolean): ExitTransition = slideOutHorizontally(gerak()) { if (maju) -it else it }
}

/**
 * Pergantian isi satu layar penuh (misalnya formulir → panel berhasil): isi baru bergeser
 * masuk dari kanan seperti layar berikutnya.
 */
fun <S> AnimatedContentTransitionScope<S>.geserLayarMaju(): ContentTransform =
    (TransisiLayar.masuk togetherWith TransisiLayar.keluar).using(SizeTransform(clip = true))

/**
 * Pergantian bagian kecil di dalam layar (misalnya isi pop-up): bergeser sedikit ke samping
 * sambil memudar silang tanpa jeda, sehingga tidak pernah kosong.
 */
fun <S> AnimatedContentTransitionScope<S>.geserBagian(): ContentTransform =
    (
        slideInHorizontally(tween(PAKARMotion.GESER, easing = PAKARMotion.Geser)) { it / 3 } +
            fadeIn(tween(PAKARMotion.SEDANG, easing = PAKARMotion.Standar))
        ) togetherWith (
        slideOutHorizontally(tween(PAKARMotion.GESER, easing = PAKARMotion.Geser)) { -it / 3 } +
            fadeOut(tween(PAKARMotion.SEDANG, easing = PAKARMotion.Standar))
        )

/** Pergantian keadaan kecil (memuat → galat): naik sedikit sambil memudar silang. */
fun <S> AnimatedContentTransitionScope<S>.geserNaik(): ContentTransform =
    (
        slideInVertically(tween(PAKARMotion.SEDANG, easing = PAKARMotion.TegasMelambat)) { it / 2 } +
            fadeIn(tween(PAKARMotion.SEDANG, easing = PAKARMotion.Standar))
        ) togetherWith (
        slideOutVertically(tween(PAKARMotion.SEDANG, easing = PAKARMotion.TegasMelambat)) { -it / 2 } +
            fadeOut(tween(PAKARMotion.SINGKAT, easing = PAKARMotion.Standar))
        )
