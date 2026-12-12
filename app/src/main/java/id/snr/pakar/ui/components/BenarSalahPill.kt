package id.snr.pakar.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import id.snr.pakar.ui.theme.Beige
import id.snr.pakar.ui.theme.CokelatTua
import id.snr.pakar.ui.theme.GradasiAnggur
import id.snr.pakar.ui.theme.PAKARMotion
import id.snr.pakar.ui.theme.PAKARShape
import id.snr.pakar.ui.theme.Putih
import id.snr.pakar.ui.theme.PutihKrem

/**
 * Pilihan Benar/Salah untuk kuis (plan.md 4.4). Pilihan terpilih terisi gradasi anggur
 * dan tanda centang muncul dengan pegas. Kuis tidak menunjukkan kunci jawaban.
 * [jawaban]: true = "Benar", false = "Salah", null = belum dijawab.
 */
@Composable
fun BenarSalahPill(
    jawaban: Boolean?,
    onJawab: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        PilihanPill("Benar", terpilih = jawaban == true, enabled = enabled, onPilih = { onJawab(true) }, modifier = Modifier.weight(1f))
        PilihanPill("Salah", terpilih = jawaban == false, enabled = enabled, onPilih = { onJawab(false) }, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun PilihanPill(
    teks: String,
    terpilih: Boolean,
    enabled: Boolean,
    onPilih: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val interaksi = remember { MutableInteractionSource() }
    val warnaTeks by animateColorAsState(
        targetValue = if (terpilih) Putih else CokelatTua,
        animationSpec = tween(PAKARMotion.SINGKAT),
        label = "teksPill",
    )
    val tepi by animateColorAsState(
        targetValue = if (terpilih) Color.Transparent else Beige,
        animationSpec = tween(PAKARMotion.SINGKAT),
        label = "tepiPill",
    )
    Box(
        modifier = modifier
            .heightIn(min = 52.dp)
            .tekanPegas(interaksi, skala = 0.95f)
            .clip(PAKARShape.Chip)
            .background(PutihKrem)
            .border(1.5.dp, tepi, PAKARShape.Chip)
            .selectable(
                selected = terpilih,
                enabled = enabled,
                interactionSource = interaksi,
                indication = null,
                role = Role.RadioButton,
                onClick = {
                    if (!terpilih) haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
                    onPilih()
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedVisibility(
            visible = terpilih,
            modifier = Modifier.matchParentSize(),
            enter = fadeIn(tween(PAKARMotion.SINGKAT)) + scaleIn(PAKARMotion.pegasTekan(), initialScale = 0.85f),
            exit = fadeOut(tween(PAKARMotion.SINGKAT)) + scaleOut(tween(PAKARMotion.SINGKAT), targetScale = 0.9f),
        ) {
            Box(Modifier.background(GradasiAnggur, PAKARShape.Chip))
        }
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AnimatedVisibility(
                visible = terpilih,
                enter = fadeIn(tween(PAKARMotion.SINGKAT)) + scaleIn(PAKARMotion.pegasTekan(), initialScale = 0.3f),
                exit = fadeOut(tween(PAKARMotion.SINGKAT)) + scaleOut(tween(PAKARMotion.SINGKAT)),
            ) {
                Icon(Icons.Rounded.Check, contentDescription = null, tint = Putih, modifier = Modifier.size(18.dp))
            }
            Text(teks, style = MaterialTheme.typography.labelLarge, color = if (enabled) warnaTeks else warnaTeks.copy(alpha = 0.5f))
        }
    }
}

