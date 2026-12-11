package id.ac.umpku.pakar.core.designsystem

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Keadaan PAKAR (Fase U2 plan-ui-ux.md): loading shimmer mengganti spinner
 * standar, banner masuk halus, kosong/error/tidak ada koneksi satu susunan.
 * Semua gerak berhenti pada reduced-motion dan golden menangkap keadaan
 * diam yang rapi.
 */

/** Tiga titik berdenyut bergiliran, pengganti spinner di tombol dan layar. */
@Composable
fun PakarLoadingDots(
    modifier: Modifier = Modifier,
    color: Color = PakarTokens.Primary,
    dotSize: Dp = 8.dp,
) {
    val reduced = rememberReducedMotion()
    // Berdenyut terbatas lalu diam: animasi tak berujung membuat tes
    // golden (waitForIdle) tidak pernah idle.
    val phaseState = remember { Animatable(1f) }
    LaunchedEffect(reduced) {
        if (!reduced) {
            repeat(20) {
                phaseState.snapTo(0f)
                phaseState.animateTo(3f, tween(900, easing = LinearEasing))
            }
            phaseState.snapTo(1f)
        }
    }
    val phase = phaseState.value
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(PakarTokens.Space1),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(3) { index ->
            val distance = kotlin.math.abs(phase - index)
            val lift = if (reduced) 0f else (1f - distance.coerceAtMost(1f)) * -4f
            val alpha = if (reduced) 0.7f else 0.35f + 0.65f * (1f - distance.coerceAtMost(1f))
            Box(
                modifier = Modifier
                    .size(dotSize)
                    .graphicsLayer {
                        translationY = lift
                        this.alpha = alpha
                    }
                    .clip(CircleShape)
                    .background(color),
            )
        }
    }
}

/** Balok shimmer pastel untuk kerangka layar saat memuat. */
@Composable
fun PakarShimmer(
    modifier: Modifier = Modifier,
    height: Dp = 16.dp,
) {
    val reduced = rememberReducedMotion()
    val shiftState = remember { Animatable(0.5f) }
    LaunchedEffect(reduced) {
        if (!reduced) {
            repeat(15) {
                shiftState.snapTo(-1f)
                shiftState.animateTo(2f, tween(1200, easing = LinearEasing))
            }
            shiftState.snapTo(0.5f)
        }
    }
    val shift = shiftState.value
    val brush = if (reduced) {
        Brush.linearGradient(
            listOf(PakarTokens.PrimaryPastel, PakarTokens.PrimaryPastel),
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                PakarTokens.PrimaryPastel,
                PakarTokens.Surface,
                PakarTokens.PrimaryPastel,
            ),
            start = Offset(shift * 300f, 0f),
            end = Offset(shift * 300f + 300f, 0f),
        )
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(PakarTokens.ShapeSmall)
            .background(brush),
    )
}

/** Kerangka shimmer satu layar: judul, kartu, dan tombol semu. */
@Composable
fun PakarLoadingSkeleton(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = PakarTokens.ContentMaxWidth),
    ) {
        PakarShimmer(height = 28.dp, modifier = Modifier.widthIn(max = 220.dp))
        Spacer(Modifier.height(PakarTokens.Space3))
        PakarShimmer(height = 16.dp, modifier = Modifier.widthIn(max = 300.dp))
        Spacer(Modifier.height(PakarTokens.Space6))
        PakarShimmer(height = 120.dp)
        Spacer(Modifier.height(PakarTokens.Space4))
        PakarShimmer(height = 120.dp)
        Spacer(Modifier.height(PakarTokens.Space6))
        PakarShimmer(height = PakarTokens.ButtonHeight)
    }
}

enum class PakarBannerKind { Error, Success, Info, Warning }

/** Banner pesan masuk dari atas dengan pudar dan geser halus. */
@Composable
fun PakarBanner(
    message: String?,
    modifier: Modifier = Modifier,
    kind: PakarBannerKind = PakarBannerKind.Error,
) {
    val reduced = rememberReducedMotion()
    AnimatedVisibility(
        visible = message != null,
        enter = PakarMotion.enterFadeUp(reduced),
        exit = PakarMotion.exitFadeDown(reduced),
        modifier = modifier,
    ) {
        val (container, content, icon) = when (kind) {
            PakarBannerKind.Error -> Triple(
                PakarTokens.ErrorPastel, PakarTokens.Error, PakarIcons.CircleX,
            )
            PakarBannerKind.Success -> Triple(
                PakarTokens.SuccessPastel, PakarTokens.Success, PakarIcons.CircleCheck,
            )
            PakarBannerKind.Info -> Triple(
                PakarTokens.InfoPastel, PakarTokens.Info, PakarIcons.Info,
            )
            PakarBannerKind.Warning -> Triple(
                PakarTokens.WarningPastel, PakarTokens.Warning, PakarIcons.Info,
            )
        }
        PakarCard(containerColor = container) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                PakarIcon(
                    icon,
                    contentDescription = null,
                    tint = content,
                    size = PakarTokens.IconSizeSmall,
                )
                Spacer(Modifier.width(PakarTokens.Space2))
                Text(
                    message.orEmpty(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = PakarTokens.TextPrimary,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

/**
 * Keadaan kosong, error, dan tidak ada koneksi: lencana ikon besar,
 * judul, penjelasan, dan aksi utama opsional. Satu susunan di semua layar.
 */
@Composable
fun PakarEmptyState(
    @DrawableRes icon: Int,
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    actionText: String? = null,
    @DrawableRes actionIcon: Int? = null,
    onAction: (() -> Unit)? = null,
    secondaryText: String? = null,
    onSecondary: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 420.dp)
            .padding(horizontal = PakarTokens.Space2),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        StaggeredEnter(index = 0) {
            PakarIconBadge(icon, badgeSize = 72.dp)
        }
        Spacer(Modifier.height(PakarTokens.Space4))
        StaggeredEnter(index = 1) {
            Text(
                title,
                style = MaterialTheme.typography.titleLarge,
                color = PakarTokens.TextPrimary,
                textAlign = TextAlign.Center,
            )
        }
        Spacer(Modifier.height(PakarTokens.Space2))
        StaggeredEnter(index = 2) {
            Text(
                body,
                style = MaterialTheme.typography.bodyMedium,
                color = PakarTokens.TextSecondary,
                textAlign = TextAlign.Center,
            )
        }
        if (actionText != null && onAction != null) {
            Spacer(Modifier.height(PakarTokens.Space6))
            StaggeredEnter(index = 3, modifier = Modifier.fillMaxWidth()) {
                PakarPrimaryButton(
                    text = actionText,
                    onClick = onAction,
                    icon = actionIcon,
                )
            }
        }
        if (secondaryText != null && onSecondary != null) {
            Spacer(Modifier.height(PakarTokens.Space2))
            PakarTextButton(text = secondaryText, onClick = onSecondary)
        }
    }
}
