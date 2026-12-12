package id.snr.pakar.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import id.snr.pakar.ui.theme.Anggur
import id.snr.pakar.ui.theme.AnggurTua
import id.snr.pakar.ui.theme.LocalKurangiGerak
import id.snr.pakar.ui.theme.MerahMudaLembut
import id.snr.pakar.ui.theme.PAKARMotion

/**
 * Lingkar progres (plan.md 4.4): busur gradasi yang terisi bergerak dari 0 saat pertama
 * tampil. [isi] berada di tengah lingkar (misalnya angka skor).
 */
@Composable
fun ProgressRing(
    nilai: Float,
    modifier: Modifier = Modifier,
    ukuran: Dp = 160.dp,
    tebal: Dp = 14.dp,
    warnaJalur: Color = MerahMudaLembut,
    warnaBusur: List<Color> = listOf(Anggur, AnggurTua, Anggur),
    isi: @Composable () -> Unit = {},
) {
    val kurangiGerak = LocalKurangiGerak.current
    val tampil = remember { Animatable(if (kurangiGerak) nilai else 0f) }
    LaunchedEffect(nilai) {
        if (kurangiGerak) tampil.snapTo(nilai) else tampil.animateTo(nilai.coerceIn(0f, 1f), tween(PAKARMotion.HITUNG + 200, easing = PAKARMotion.TegasMelambat))
    }
    Box(
        modifier = modifier
            .size(ukuran)
            .semantics { progressBarRangeInfo = ProgressBarRangeInfo(nilai, 0f..1f) },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(ukuran)) {
            val t = tebal.toPx()
            val kiriAtas = Offset(t / 2, t / 2)
            val besar = Size(size.width - t, size.height - t)
            drawArc(warnaJalur, 0f, 360f, useCenter = false, topLeft = kiriAtas, size = besar, style = Stroke(t))
            if (tampil.value > 0f) {
                drawArc(
                    brush = Brush.sweepGradient(warnaBusur, center = center),
                    startAngle = -90f,
                    sweepAngle = 360f * tampil.value,
                    useCenter = false,
                    topLeft = kiriAtas,
                    size = besar,
                    style = Stroke(t, cap = StrokeCap.Round),
                )
            }
        }
        isi()
    }
}
