package id.snr.pakar.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import id.snr.pakar.ui.theme.AbuHangat
import id.snr.pakar.ui.theme.Anggur
import id.snr.pakar.ui.theme.BayanganTombol
import id.snr.pakar.ui.theme.GradasiAnggur
import id.snr.pakar.ui.theme.GradasiNonaktif
import id.snr.pakar.ui.theme.MerahMudaLembut
import id.snr.pakar.ui.theme.PAKARDimens
import id.snr.pakar.ui.theme.PAKARElevation
import id.snr.pakar.ui.theme.PAKARMotion
import id.snr.pakar.ui.theme.PAKARShape
import id.snr.pakar.ui.theme.Putih

/**
 * Tombol utama (plan.md 4.4): gradasi anggur, bayangan anggur, lebar penuh, tinggi
 * minimum 56 dp. Mengecil dengan pegas saat ditekan; [getar] memberi getar halus untuk
 * aksi penting; [memuat] mengganti teks dengan indikator kecil (tombol tidak bisa
 * ditekan selama memuat).
 */
@Composable
fun PAKARButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    memuat: Boolean = false,
    getar: Boolean = false,
) {
    val interaksi = remember { MutableInteractionSource() }
    val ditekan by interaksi.collectIsPressedAsState()
    val haptic = LocalHapticFeedback.current
    val aktif = enabled && !memuat
    val bayangan by animateDpAsState(
        targetValue = when {
            !enabled -> 0.dp
            ditekan -> PAKARElevation.TombolDitekan
            else -> PAKARElevation.Tombol
        },
        animationSpec = tween(PAKARMotion.SINGKAT),
        label = "bayanganTombol",
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = PAKARDimens.TinggiTombol)
            .tekanPegas(interaksi)
            .shadow(bayangan, PAKARShape.Tombol, ambientColor = BayanganTombol, spotColor = BayanganTombol)
            .clip(PAKARShape.Tombol)
            .background(if (enabled) GradasiAnggur else GradasiNonaktif)
            .clickable(
                interactionSource = interaksi,
                indication = ripple(color = Putih),
                enabled = aktif,
                role = Role.Button,
                onClick = {
                    if (getar) haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                    onClick()
                },
            )
            .padding(horizontal = 24.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedContent(
            targetState = memuat,
            transitionSpec = {
                fadeIn(tween(PAKARMotion.SEDANG)) togetherWith fadeOut(tween(PAKARMotion.SINGKAT))
            },
            label = "isiTombol",
        ) { sedangMemuat ->
            if (sedangMemuat) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = Putih,
                    strokeWidth = 2.5.dp,
                )
            } else {
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (enabled) Putih else AbuHangat,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

/**
 * Tombol kedua (plan.md 4.4): garis tepi anggur, latar transparan yang berubah menjadi
 * merah muda lembut saat ditekan, mengecil dengan pegas.
 */
@Composable
fun PAKARSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val interaksi = remember { MutableInteractionSource() }
    val ditekan by interaksi.collectIsPressedAsState()
    val latar by animateColorAsState(
        targetValue = if (ditekan) MerahMudaLembut else Color.Transparent,
        animationSpec = tween(PAKARMotion.SINGKAT),
        label = "latarTombolKedua",
    )
    val warna = if (enabled) Anggur else AbuHangat.copy(alpha = 0.5f)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = PAKARDimens.TinggiTombol)
            .tekanPegas(interaksi)
            .clip(PAKARShape.Tombol)
            .background(latar)
            .border(1.5.dp, warna, PAKARShape.Tombol)
            .clickable(
                interactionSource = interaksi,
                indication = ripple(color = Anggur),
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 24.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = warna,
            textAlign = TextAlign.Center,
        )
    }
}
