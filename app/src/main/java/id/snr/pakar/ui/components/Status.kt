package id.snr.pakar.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import id.snr.pakar.domain.Kategori
import id.snr.pakar.ui.theme.AnggurTua
import id.snr.pakar.ui.theme.CokelatTua
import id.snr.pakar.ui.theme.HijauDaun
import id.snr.pakar.ui.theme.KuningMadu
import id.snr.pakar.ui.theme.LatarBenar
import id.snr.pakar.ui.theme.LatarCukup
import id.snr.pakar.ui.theme.LatarSalah
import id.snr.pakar.ui.theme.GradasiAnggur
import id.snr.pakar.ui.theme.LocalKurangiGerak
import id.snr.pakar.ui.theme.MerahMudaLembut
import id.snr.pakar.ui.theme.PAKARMotion
import id.snr.pakar.ui.theme.PAKARShape

/**
 * Chip status (plan.md 4.4): titik warna di depan teks, latar warna lembut, teks cokelat
 * tua agar kontras tetap ≥ 4,5:1.
 */
@Composable
fun ChipStatus(
    teks: String,
    warnaTitik: Color,
    latar: Color,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(PAKARShape.Chip)
            .background(latar)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(7.dp).background(warnaTitik, CircleShape))
        Text(teks, style = MaterialTheme.typography.labelMedium, color = CokelatTua)
    }
}

/**
 * Bilah progres bergradasi anggur. Saat pertama tampil, isinya bergerak naik dari 0
 * (plan.md 4.9), kecuali "Hapus animasi" menyala.
 */
@Composable
fun BilahProgres(
    nilai: Float,
    modifier: Modifier = Modifier,
    tinggi: Dp = 10.dp,
    warnaJalur: Color = MerahMudaLembut,
    isi: Brush = GradasiAnggur,
) {
    val kurangiGerak = LocalKurangiGerak.current
    var mulai by remember { mutableStateOf(kurangiGerak) }
    LaunchedEffect(Unit) { mulai = true }
    val tampil by animateFloatAsState(
        targetValue = if (mulai) nilai.coerceIn(0f, 1f) else 0f,
        animationSpec = tween(if (kurangiGerak) 0 else PAKARMotion.HITUNG, easing = PAKARMotion.TegasMelambat),
        label = "bilahProgres",
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(tinggi)
            .clip(PAKARShape.Chip)
            .background(warnaJalur)
            .semantics { progressBarRangeInfo = ProgressBarRangeInfo(nilai, 0f..1f) },
    ) {
        if (tampil > 0f) {
            Box(
                Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(tampil)
                    .clip(PAKARShape.Chip)
                    .background(isi),
            )
        }
    }
}

/** Chip kategori kuis (plan.md 4.4): Baik hijau, Cukup kuning madu, Kurang anggur. */
@Composable
fun ChipKategori(kategori: Kategori, modifier: Modifier = Modifier) {
    val (titik, latar) = when (kategori) {
        Kategori.BAIK -> HijauDaun to LatarBenar
        Kategori.CUKUP -> KuningMadu to LatarCukup
        Kategori.KURANG -> AnggurTua to LatarSalah
    }
    ChipStatus(kategori.label, warnaTitik = titik, latar = latar, modifier = modifier)
}
