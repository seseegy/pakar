package id.snr.pakar.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import id.snr.pakar.ui.theme.LocalKurangiGerak
import id.snr.pakar.ui.theme.PAKARMotion
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Mengecil sedikit selama ditekan, lalu kembali dengan pegas (plan.md 4.9).
 * Tetap aktif saat "Hapus animasi" menyala karena ini umpan balik, bukan hiasan.
 */
fun Modifier.tekanPegas(
    interactionSource: InteractionSource,
    skala: Float = PAKARMotion.SKALA_TEKAN_TOMBOL,
): Modifier = composed {
    val ditekan by interactionSource.collectIsPressedAsState()
    val kurangiGerak = LocalKurangiGerak.current
    val s by animateFloatAsState(
        targetValue = if (ditekan && !kurangiGerak) skala else 1f,
        animationSpec = PAKARMotion.pegasTekan(),
        label = "tekanPegas",
    )
    graphicsLayer {
        scaleX = s
        scaleY = s
    }
}

/** Kepekatan awal isi yang muncul berurutan (bukan 0, lihat [munculBerurutan]). */
private const val ALFA_AWAL_MUNCUL = 0.4f

/**
 * Isi layar muncul berurutan: naik 16 dp sambil menebal dari 40 % ke penuh, dengan jeda
 * [urutan] × 60 ms (paling banyak 6 elemen). Hanya saat pertama kali tampil; tidak
 * diulang saat kembali ke layar. Dimatikan bila "Hapus animasi" menyala.
 */
fun Modifier.munculBerurutan(urutan: Int = 0): Modifier = composed {
    val kurangiGerak = LocalKurangiGerak.current
    var sudahTampil by rememberSaveable { mutableStateOf(kurangiGerak) }
    if (sudahTampil) return@composed this

    val jarakPx = with(LocalDensity.current) { 16.dp.toPx() }
    // Tidak mulai dari tak terlihat: saat layar bergeser masuk, isinya sudah tampak
    // sehingga tidak ada kesan layar kosong lalu berkedip terisi.
    val alfa = remember { Animatable(ALFA_AWAL_MUNCUL) }
    val geser = remember { Animatable(jarakPx) }
    LaunchedEffect(Unit) {
        delay(urutan.coerceIn(0, PAKARMotion.MAKS_BERURUTAN).toLong() * PAKARMotion.JEDA_BERURUTAN)
        launch { alfa.animateTo(1f, tween(PAKARMotion.SEDANG, easing = PAKARMotion.Standar)) }
        geser.animateTo(0f, tween(PAKARMotion.PANJANG, easing = PAKARMotion.TegasMelambat))
        sudahTampil = true
    }
    graphicsLayer {
        alpha = alfa.value
        translationY = geser.value
    }
}

/**
 * True bila isi sudah digulir lebih dari [ambang] piksel. Memakai derivedStateOf agar
 * pemanggil hanya digambar ulang saat nilainya berubah, bukan di setiap piksel guliran.
 */
@Composable
fun ScrollState.tergulirLebihDari(ambang: Int = 0): Boolean {
    val keadaan = remember(this, ambang) { derivedStateOf { value > ambang } }
    return keadaan.value
}
