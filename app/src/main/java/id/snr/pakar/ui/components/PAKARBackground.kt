package id.snr.pakar.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import id.snr.pakar.ui.theme.KremHangat
import id.snr.pakar.ui.theme.SemburatLatar
import id.snr.pakar.ui.theme.Terakota

/**
 * Latar seluruh layar: krem hangat berkabut dengan semburat merah muda di sudut kanan
 * atas dan semburat terakota yang sangat samar di kiri (plan.md 4.1).
 */
@Composable
fun PAKARBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(KremHangat)
            .drawBehind {
                val lebar = size.width
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(SemburatLatar, Color.Transparent),
                        center = Offset(lebar * 0.95f, -lebar * 0.05f),
                        radius = lebar * 0.95f,
                    ),
                )
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Terakota.copy(alpha = 0.07f), Color.Transparent),
                        center = Offset(-lebar * 0.1f, lebar * 0.55f),
                        radius = lebar * 0.8f,
                    ),
                )
            },
    ) {
        // Di layar lebar (tablet), isi berada di tengah dengan lebar maksimum agar baris
        // teks tetap nyaman dibaca; di HP tidak berpengaruh.
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .widthIn(max = LebarMaksIsi)
                .align(Alignment.TopCenter),
            content = content,
        )
    }
}

/** Lebar maksimum isi layar di tablet. */
val LebarMaksIsi = 640.dp
