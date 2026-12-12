package id.snr.pakar.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import id.snr.pakar.ui.theme.BayanganTombol
import id.snr.pakar.ui.theme.GradasiAnggur
import id.snr.pakar.ui.theme.PAKARShape
import id.snr.pakar.ui.theme.Putih

/**
 * Kartu sorotan (plan.md 4.4): gradasi anggur, sudut 28 dp, teks putih, pola lingkaran
 * samar di sudut kanan atas. Dipakai di beranda dan hasil kuis.
 */
@Composable
fun HeroCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(16.dp, PAKARShape.Hero, ambientColor = BayanganTombol, spotColor = BayanganTombol)
            .clip(PAKARShape.Hero)
            .background(GradasiAnggur)
            .drawBehind {
                val r = size.minDimension
                val pusat = Offset(size.width, 0f)
                drawCircle(Putih.copy(alpha = 0.08f), radius = r * 0.55f, center = pusat)
                drawCircle(Putih.copy(alpha = 0.10f), radius = r * 0.85f, center = pusat, style = Stroke(1.dp.toPx()))
                drawCircle(Putih.copy(alpha = 0.06f), radius = r * 1.15f, center = pusat, style = Stroke(1.dp.toPx()))
            }
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        CompositionLocalProvider(LocalContentColor provides Putih) {
            content()
        }
    }
}
