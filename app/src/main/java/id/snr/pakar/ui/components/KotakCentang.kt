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
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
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
import id.snr.pakar.ui.theme.AbuHangat
import id.snr.pakar.ui.theme.Anggur
import id.snr.pakar.ui.theme.CokelatTua
import id.snr.pakar.ui.theme.GradasiAnggur
import id.snr.pakar.ui.theme.PAKARMotion
import id.snr.pakar.ui.theme.Putih

/**
 * Kotak centang PAKAR beserta teksnya; seluruh baris bisa disentuh. Saat dicentang,
 * kotak terisi gradasi anggur dan tanda centang muncul dengan pegas.
 */
@Composable
fun KotakCentang(
    dicentang: Boolean,
    onUbah: (Boolean) -> Unit,
    teks: String,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val interaksi = remember { MutableInteractionSource() }
    val tepi by animateColorAsState(
        targetValue = if (dicentang) Anggur else AbuHangat,
        animationSpec = tween(PAKARMotion.SINGKAT),
        label = "tepiCentang",
    )
    val bentuk = RoundedCornerShape(8.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .toggleable(
                value = dicentang,
                interactionSource = interaksi,
                indication = null,
                role = Role.Checkbox,
                onValueChange = {
                    haptic.performHapticFeedback(HapticFeedbackType.ToggleOn)
                    onUbah(it)
                },
            )
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .tekanPegas(interaksi, skala = 0.88f)
                .size(26.dp)
                .clip(bentuk)
                .background(Color.Transparent)
                .border(1.5.dp, tepi, bentuk),
            contentAlignment = Alignment.Center,
        ) {
            TandaCentang(dicentang)
        }
        Text(
            text = teks,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium,
            color = CokelatTua,
        )
    }
}

/** Isi kotak centang: gradasi anggur dan tanda centang yang muncul dengan pegas. */
@Composable
private fun TandaCentang(dicentang: Boolean) {
    val bentuk = RoundedCornerShape(8.dp)
    AnimatedVisibility(
        visible = dicentang,
        enter = fadeIn(tween(PAKARMotion.SINGKAT)) + scaleIn(PAKARMotion.pegasTekan(), initialScale = 0.4f),
        exit = fadeOut(tween(PAKARMotion.SINGKAT)) + scaleOut(tween(PAKARMotion.SINGKAT), targetScale = 0.6f),
    ) {
        Box(
            Modifier
                .size(26.dp)
                .background(GradasiAnggur, bentuk),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.Check, contentDescription = null, tint = Putih, modifier = Modifier.size(18.dp))
        }
    }
}
