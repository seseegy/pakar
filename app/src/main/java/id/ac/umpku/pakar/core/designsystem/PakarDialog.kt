package id.ac.umpku.pakar.core.designsystem

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

/**
 * Dialog dan lembar bawah PAKAR (Fase U2 plan-ui-ux.md): masuk membesar
 * halus dengan spring, latar meredup, pegangan sheet jelas, sudut dan
 * warna dari token. Mengganti AlertDialog dan ModalBottomSheet polos.
 */
@Composable
fun PakarDialog(
    title: String,
    body: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    dismissText: String? = null,
    @DrawableRes icon: Int? = null,
    content: (@Composable () -> Unit)? = null,
) {
    val reduced = rememberReducedMotion()
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(PakarMotion.springGentle()) +
                scaleIn(
                    animationSpec = PakarMotion.springIndicator(),
                    initialScale = if (reduced) 1f else 0.92f,
                ),
            exit = fadeOut(PakarMotion.springGentle()) +
                scaleOut(
                    animationSpec = PakarMotion.springGentle(),
                    targetScale = if (reduced) 1f else 0.95f,
                ),
        ) {
            Surface(
                modifier = modifier
                    .fillMaxWidth()
                    .padding(horizontal = PakarTokens.Space6),
                shape = PakarTokens.ShapeLarge,
                color = PakarTokens.Surface,
                shadowElevation = PakarTokens.ElevationFloating,
            ) {
                Column(modifier = Modifier.padding(PakarTokens.Space6)) {
                    if (icon != null) {
                        PakarIconBadge(icon, badgeSize = 56.dp)
                        Spacer(Modifier.height(PakarTokens.Space4))
                    }
                    Text(title, style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(PakarTokens.Space2))
                    Text(
                        body,
                        style = MaterialTheme.typography.bodyMedium,
                        color = PakarTokens.TextSecondary,
                    )
                    if (content != null) {
                        Spacer(Modifier.height(PakarTokens.Space4))
                        content()
                    }
                    Spacer(Modifier.height(PakarTokens.Space6))
                    Row(modifier = Modifier.fillMaxWidth()) {
                        if (dismissText != null) {
                            PakarSecondaryButton(
                                text = dismissText,
                                onClick = onDismiss,
                                modifier = Modifier.weight(1f),
                            )
                            Spacer(Modifier.width(PakarTokens.Space3))
                        }
                        PakarPrimaryButton(
                            text = confirmText,
                            onClick = onConfirm,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

/** Lembar bawah dengan pegangan jelas dan sudut atas token. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PakarBottomSheet(
    onDismiss: () -> Unit,
    content: @Composable () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = PakarTokens.ShapeTopSheet,
        containerColor = PakarTokens.Surface,
        dragHandle = { PakarSheetHandle() },
    ) {
        content()
    }
}

@Composable
private fun PakarSheetHandle() {
    val reduced = rememberReducedMotion()
    var shown by remember { mutableStateOf(reduced) }
    LaunchedEffect(Unit) { shown = true }
    val scale by animateFloatAsState(
        targetValue = if (shown) 1f else 0.6f,
        animationSpec = PakarMotion.springIndicator(),
        label = "pakarSheetHandleScale",
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = PakarTokens.Space3),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(width = 44.dp, height = 5.dp)
                .graphicsLayer {
                    scaleX = scale
                    alpha = scale
                }
                .clip(CircleShape)
                .background(PakarTokens.Outline),
        )
    }
}
