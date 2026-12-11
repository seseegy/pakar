package id.snr.pakar.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import id.snr.pakar.ui.theme.KremHangat
import id.snr.pakar.ui.theme.MerahMudaLembut
import id.snr.pakar.ui.theme.PutihKrem
import id.snr.pakar.ui.theme.LocalKurangiGerak

/**
 * Kerangka berkilau (shimmer) untuk keadaan memuat (plan.md 4.7): kilau lembut bergerak
 * dari kiri ke kanan. Diam bila "Hapus animasi" menyala.
 */
fun Modifier.kilauMemuat(): Modifier = composed {
    val kurangiGerak = LocalKurangiGerak.current
    val transisi = rememberInfiniteTransition(label = "kilau")
    val fase by transisi.animateFloat(
        initialValue = -1f,
        targetValue = 2f,
        animationSpec = infiniteRepeatable(tween(1_300, easing = LinearEasing), RepeatMode.Restart),
        label = "faseKilau",
    )
    val posisi = if (kurangiGerak) 0.5f else fase
    drawBehind {
        val x = size.width * posisi
        drawRect(
            Brush.linearGradient(
                colors = listOf(KremHangat, PutihKrem, MerahMudaLembut.copy(alpha = 0.6f), KremHangat),
                start = Offset(x - size.width, 0f),
                end = Offset(x + size.width * 0.2f, size.height),
            ),
        )
    }
}
