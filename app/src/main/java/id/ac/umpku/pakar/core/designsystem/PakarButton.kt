package id.ac.umpku.pakar.core.designsystem

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/**
 * Tombol PAKAR (Fase U2 plan-ui-ux.md): skala turun halus saat ditekan dan
 * kembali dengan spring, keadaan loading berubah tanpa melompat (titik
 * beranimasi di samping label, lebar tetap), bentuk dan warna dari token.
 */
@Composable
private fun rememberPressScale(
    interaction: MutableInteractionSource,
    enabled: Boolean,
): Float {
    val pressed by interaction.collectIsPressedAsState()
    val reduced = rememberReducedMotion()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled && !reduced) 0.97f else 1f,
        animationSpec = PakarMotion.springTouch(),
        label = "pakarButtonScale",
    )
    return scale
}

@Composable
fun PakarPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    loading: Boolean = false,
    enabled: Boolean = true,
    @DrawableRes icon: Int? = null,
    iconAtEnd: Boolean = false,
) {
    val interaction = remember { MutableInteractionSource() }
    val active = enabled && !loading
    val scale = rememberPressScale(interaction, active)
    Button(
        onClick = onClick,
        enabled = active,
        interactionSource = interaction,
        modifier = modifier
            .fillMaxWidth()
            .height(PakarTokens.ButtonHeight)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        shape = PakarTokens.ShapePill,
        contentPadding = PaddingValues(horizontal = PakarTokens.Space4),
        colors = ButtonDefaults.buttonColors(
            containerColor = PakarTokens.Primary,
            contentColor = Color.White,
            disabledContainerColor = PakarTokens.Primary.copy(alpha = 0.45f),
            disabledContentColor = Color.White,
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = PakarTokens.ElevationCard,
            pressedElevation = 0.dp,
        ),
    ) {
        if (loading) {
            PakarLoadingDots(color = Color.White)
            Spacer(Modifier.width(PakarTokens.Space3))
        } else if (icon != null && !iconAtEnd) {
            PakarIcon(icon, contentDescription = null, tint = Color.White)
            Spacer(Modifier.width(PakarTokens.Space2))
        }
        Text(
            text,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (!loading && icon != null && iconAtEnd) {
            Spacer(Modifier.width(PakarTokens.Space2))
            PakarIcon(icon, contentDescription = null, tint = Color.White)
        }
    }
}

@Composable
fun PakarSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    @DrawableRes icon: Int? = null,
) {
    val interaction = remember { MutableInteractionSource() }
    val scale = rememberPressScale(interaction, enabled)
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interaction,
        modifier = modifier
            .fillMaxWidth()
            .height(PakarTokens.ButtonHeight)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        shape = PakarTokens.ShapePill,
        contentPadding = PaddingValues(horizontal = PakarTokens.Space4),
        border = BorderStroke(1.5.dp, PakarTokens.Outline),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = PakarTokens.Surface,
            contentColor = PakarTokens.Primary,
        ),
    ) {
        if (icon != null) {
            PakarIcon(icon, contentDescription = null, tint = PakarTokens.Primary)
            Spacer(Modifier.width(PakarTokens.Space2))
        }
        Text(
            text,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun PakarTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    TextButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(PakarTokens.TouchTarget),
        shape = PakarTokens.ShapePill,
        colors = ButtonDefaults.textButtonColors(
            contentColor = PakarTokens.Primary,
        ),
    ) {
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}

/** Tombol ikon bulat pastel, target sentuh 48 dp, umpan balik skala spring. */
@Composable
fun PakarIconButton(
    @DrawableRes icon: Int,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = PakarTokens.Primary,
    containerColor: Color = PakarTokens.PrimaryPastel,
) {
    Box(
        modifier = modifier
            .size(PakarTokens.TouchTarget)
            .clip(CircleShape)
            .background(containerColor)
            .pakarPressable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        PakarIcon(icon, contentDescription = contentDescription, tint = tint)
    }
}

/** Tombol kembali berlabel untuk header layar detail. */
@Composable
fun PakarBackButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(PakarTokens.ShapePill)
            .pakarPressable(onClick = onClick)
            .padding(
                horizontal = PakarTokens.Space2,
                vertical = PakarTokens.Space3,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PakarIcon(
            PakarIcons.Back,
            contentDescription = null,
            tint = PakarTokens.Primary,
            size = PakarTokens.IconSizeSmall,
        )
        Spacer(Modifier.width(PakarTokens.Space1))
        Text(
            label,
            style = MaterialTheme.typography.labelLarge,
            color = PakarTokens.Primary,
        )
    }
}
