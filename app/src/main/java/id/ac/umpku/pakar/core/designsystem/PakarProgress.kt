package id.ac.umpku.pakar.core.designsystem

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Progress PAKAR (Fase U3 plan-ui-ux.md): batang dan cincin terisi dengan
 * spring, persen berjalan naik. Digambar sendiri dari token, bukan
 * indikator standar dan bukan pustaka grafik berat.
 */
@Composable
private fun rememberAnimatedFraction(fraction: Float): Float {
    val reduced = rememberReducedMotion()
    val target = fraction.coerceIn(0f, 1f)
    val animated by animateFloatAsState(
        targetValue = target,
        animationSpec = if (reduced) {
            androidx.compose.animation.core.tween(PakarTokens.DurationFast)
        } else {
            PakarMotion.springGentle()
        },
        label = "pakarProgressFraction",
    )
    return animated.coerceIn(0f, 1f)
}

/** Batang progress gradasi pink di atas jalur pastel, ujung membulat. */
@Composable
fun PakarProgressBar(
    fraction: Float,
    modifier: Modifier = Modifier,
    barHeight: Dp = 10.dp,
    trackColor: Color = PakarTokens.PrimaryPastel,
) {
    val animated = rememberAnimatedFraction(fraction)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(barHeight)
            .clip(PakarTokens.ShapePill)
            .background(trackColor)
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(
                    current = fraction.coerceIn(0f, 1f),
                    range = 0f..1f,
                )
            },
    ) {
        if (animated > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animated)
                    .fillMaxHeight()
                    .clip(PakarTokens.ShapePill)
                    .background(PakarTokens.HeroGradient),
            )
        }
    }
}

/** Cincin progress dengan persen berjalan di tengah. */
@Composable
fun PakarProgressRing(
    fraction: Float,
    modifier: Modifier = Modifier,
    ringSize: Dp = 88.dp,
    strokeWidth: Dp = 10.dp,
) {
    val animated = rememberAnimatedFraction(fraction)
    val reduced = rememberReducedMotion()
    val percent by animateIntAsState(
        targetValue = (fraction.coerceIn(0f, 1f) * 100).toInt(),
        animationSpec = if (reduced) {
            androidx.compose.animation.core.tween(PakarTokens.DurationFast)
        } else {
            PakarMotion.springGentle()
        },
        label = "pakarProgressPercent",
    )
    Box(
        modifier = modifier
            .size(ringSize)
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(
                    current = fraction.coerceIn(0f, 1f),
                    range = 0f..1f,
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(ringSize)) {
            val stroke = strokeWidth.toPx()
            val inset = stroke / 2f
            val arcSize = Size(size.width - stroke, size.height - stroke)
            drawArc(
                color = PakarTokens.PrimaryPastel,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
            if (animated > 0f) {
                drawArc(
                    brush = PakarTokens.HeroGradient,
                    startAngle = -90f,
                    sweepAngle = 360f * animated,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
            }
        }
        Text(
            "$percent%",
            style = MaterialTheme.typography.titleLarge,
            color = PakarTokens.PrimaryDark,
        )
    }
}
