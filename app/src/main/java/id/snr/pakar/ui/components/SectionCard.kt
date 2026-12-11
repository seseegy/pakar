package id.snr.pakar.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import id.snr.pakar.ui.theme.Anggur
import id.snr.pakar.ui.theme.BayanganKartu
import id.snr.pakar.ui.theme.Beige
import id.snr.pakar.ui.theme.CokelatTua
import id.snr.pakar.ui.theme.KilauTepi
import id.snr.pakar.ui.theme.PAKARDimens
import id.snr.pakar.ui.theme.PAKARElevation
import id.snr.pakar.ui.theme.PAKARMotion
import id.snr.pakar.ui.theme.PAKARShape
import id.snr.pakar.ui.theme.PutihKrem

/** Garis tepi kartu: kilau putih di atas, beige di bawah, agar kartu tampak terangkat. */
internal val TepiKartu: Brush = Brush.verticalGradient(
    0f to KilauTepi,
    0.35f to Beige,
    1f to Beige,
)

/**
 * Permukaan kartu PAKAR: putih krem, bayangan anggur samar, tepi berkilau. Bila
 * [onClick] diisi, kartu bisa ditekan: mengecil 2 % dengan pegas dan bayangannya turun.
 */
@Composable
internal fun PermukaanKartu(
    modifier: Modifier = Modifier,
    shape: Shape = PAKARShape.Kartu,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val interaksi = remember { MutableInteractionSource() }
    val ditekan by interaksi.collectIsPressedAsState()
    val bayangan by animateDpAsState(
        targetValue = if (ditekan) PAKARElevation.KartuDitekan else PAKARElevation.Kartu,
        animationSpec = tween(PAKARMotion.SINGKAT),
        label = "bayanganKartu",
    )
    var m = modifier.fillMaxWidth()
    if (onClick != null) m = m.tekanPegas(interaksi, PAKARMotion.SKALA_TEKAN_KARTU)
    m = m
        .shadow(bayangan, shape, ambientColor = BayanganKartu, spotColor = BayanganKartu)
        .clip(shape)
        .background(PutihKrem)
        .border(PAKARDimens.GarisKartu, TepiKartu, shape)
    if (onClick != null) {
        m = m.clickable(
            interactionSource = interaksi,
            indication = ripple(color = Anggur),
            role = Role.Button,
            onClick = onClick,
        )
    }
    Box(m) {
        CompositionLocalProvider(LocalContentColor provides CokelatTua, content = content)
    }
}

/**
 * Kartu bagian (plan.md 4.4): putih krem melayang, sudut 20 dp, jarak dalam 16 dp.
 * [title] boleh kosong; [overline] adalah label kecil di atas judul.
 */
@Composable
fun SectionCard(
    modifier: Modifier = Modifier,
    title: String? = null,
    overline: String? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    PermukaanKartu(modifier = modifier, onClick = onClick) {
        Column(
            modifier = Modifier.padding(PAKARDimens.DalamKartu + 4.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (overline != null) {
                Text(
                    text = overline.uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (title != null) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            content()
        }
    }
}
