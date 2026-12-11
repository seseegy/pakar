package id.ac.umpku.pakar.core.designsystem

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/**
 * Kartu PAKAR (Fase U2 plan-ui-ux.md): permukaan berlapis bayangan halus
 * ala shadcn, garis tepi lembut, radius satu skala. Kartu yang bisa
 * ditekan memberi umpan balik skala spring tanpa ripple bawaan.
 */
@Composable
fun PakarCard(
    modifier: Modifier = Modifier,
    containerColor: Color = PakarTokens.Surface,
    contentPadding: PaddingValues = PaddingValues(PakarTokens.Space4),
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val pressModifier = if (onClick != null) {
        Modifier
            .semantics { role = Role.Button }
            .pakarPressable(onClick = onClick)
    } else {
        Modifier
    }
    Surface(
        modifier = modifier.fillMaxWidth().then(pressModifier),
        shape = PakarTokens.ShapeMedium,
        color = containerColor,
        border = BorderStroke(1.dp, PakarTokens.OutlineSoft),
        shadowElevation = PakarTokens.ElevationCard,
    ) {
        Box(modifier = Modifier.padding(contentPadding)) {
            content()
        }
    }
}

/** Kartu pilihan: keadaan terpilih membesar halus dan berwarna token. */
@Composable
fun PakarChoiceCard(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val reduced = rememberReducedMotion()
    val scale by animateFloatAsState(
        targetValue = if (selected && !reduced) 1.02f else 1f,
        animationSpec = PakarMotion.springTouch(),
        label = "pakarChoiceScale",
    )
    val container by animateColorAsState(
        targetValue = if (selected) PakarTokens.PrimaryPastel else PakarTokens.Surface,
        animationSpec = PakarMotion.springGentle(),
        label = "pakarChoiceColor",
    )
    val border by animateColorAsState(
        targetValue = if (selected) PakarTokens.Primary else PakarTokens.OutlineSoft,
        animationSpec = PakarMotion.springGentle(),
        label = "pakarChoiceBorder",
    )
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .semantics(mergeDescendants = true) {
                role = Role.Button
                this.selected = selected
            }
            .pakarPressable(onClick = onClick),
        shape = PakarTokens.ShapeMedium,
        color = container,
        border = BorderStroke(if (selected) 2.dp else 1.dp, border),
        shadowElevation = if (selected) {
            PakarTokens.ElevationRaised
        } else {
            PakarTokens.ElevationCard
        },
    ) {
        Box(modifier = Modifier.padding(PakarTokens.Space4)) {
            content()
        }
    }
}

/** Lencana ikon bulat pastel, dipakai kartu info dan keadaan. */
@Composable
fun PakarIconBadge(
    @DrawableRes icon: Int,
    modifier: Modifier = Modifier,
    tint: Color = PakarTokens.Primary,
    containerColor: Color = PakarTokens.PrimaryPastel,
    badgeSize: androidx.compose.ui.unit.Dp = 44.dp,
) {
    Box(
        modifier = modifier
            .size(badgeSize)
            .clip(CircleShape)
            .background(containerColor),
        contentAlignment = Alignment.Center,
    ) {
        PakarIcon(icon, contentDescription = null, tint = tint)
    }
}

/** Kartu info: ikon, judul, dan isi, satu susunan untuk semua layar. */
@Composable
fun PakarInfoCard(
    @DrawableRes icon: Int,
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    containerColor: Color = PakarTokens.Surface,
) {
    PakarCard(modifier = modifier, containerColor = containerColor) {
        Row(verticalAlignment = Alignment.Top) {
            PakarIconBadge(icon)
            Spacer(Modifier.width(PakarTokens.Space3))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.size(PakarTokens.Space1))
                Text(
                    body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = PakarTokens.TextSecondary,
                )
            }
        }
    }
}
