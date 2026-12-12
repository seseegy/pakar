package id.snr.pakar.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import id.snr.pakar.ui.theme.AbuHangat
import id.snr.pakar.ui.theme.Anggur
import id.snr.pakar.ui.theme.BayanganTombol
import id.snr.pakar.ui.theme.Beige
import id.snr.pakar.ui.theme.KremHangat
import id.snr.pakar.ui.theme.LocalKurangiGerak
import id.snr.pakar.ui.theme.MerahMudaLembut
import id.snr.pakar.ui.theme.PAKARMotion
import id.snr.pakar.ui.theme.PutihKrem

/** Satu tujuan di navigasi bawah. */
data class ItemNavigasi(val label: String, val ikon: ImageVector, val ikonAktif: ImageVector)

/** Batas pembesaran label navigasi bawah, sama dengan konfigurasi font besar yang diaudit. */
private const val SKALA_LABEL_MAKS = 1.3f

/** Tinggi navigasi bawah termasuk jarak melayangnya; isi layar memberi ruang sebesar ini. */
val TinggiNavigasiBawah = 96.dp

/**
 * Navigasi bawah pasien (plan.md 4.4–4.5): melayang di atas isi, sudut penuh, dengan
 * penanda aktif berbentuk kapsul merah muda yang bergeser ke tab terpilih.
 */
@Composable
fun PAKARBottomBar(
    item: List<ItemNavigasi>,
    terpilih: Int,
    onPilih: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val kurangiGerak = LocalKurangiGerak.current
    val bentuk = RoundedCornerShape(28.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            // Tirai krem di belakang navigasi agar isi yang tergulir memudar, tidak terpotong kasar.
            .background(Brush.verticalGradient(listOf(Color.Transparent, KremHangat.copy(alpha = 0.92f), KremHangat)))
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .shadow(18.dp, bentuk, ambientColor = BayanganTombol, spotColor = BayanganTombol)
                .clip(bentuk)
                .background(PutihKrem)
                .border(1.dp, Beige, bentuk),
        ) {
            val lebarItem = maxWidth / item.size
            val posisi by animateDpAsState(
                targetValue = lebarItem * terpilih,
                animationSpec = if (kurangiGerak) tween(0) else PAKARMotion.pegasTekan(),
                label = "posisiPenanda",
            )
            Box(
                Modifier
                    .offset { IntOffset(posisi.roundToPx(), 0) }
                    .width(lebarItem)
                    .fillMaxHeight()
                    .padding(horizontal = 6.dp, vertical = 8.dp)
                    .background(MerahMudaLembut, RoundedCornerShape(20.dp)),
            )
            Row(Modifier.fillMaxWidth().fillMaxHeight().selectableGroup()) {
                item.forEachIndexed { i, it ->
                    val aktif = i == terpilih
                    val warna by animateColorAsState(
                        targetValue = if (aktif) Anggur else AbuHangat,
                        animationSpec = tween(PAKARMotion.SINGKAT),
                        label = "warnaTab$i",
                    )
                    val interaksi = remember { MutableInteractionSource() }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .tekanPegas(interaksi, skala = 0.92f)
                            .selectable(
                                selected = aktif,
                                interactionSource = interaksi,
                                indication = null,
                                role = Role.Tab,
                                onClick = {
                                    if (!aktif) haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
                                    onPilih(i)
                                },
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = if (aktif) it.ikonAktif else it.ikon,
                            contentDescription = null,
                            tint = warna,
                            modifier = Modifier.size(24.dp),
                        )
                        Text(
                            text = it.label,
                            // Tinggi navigasi tetap; label dibatasi sampai 130 % agar tidak terpotong
                            // pada font 200 %. Ikon tetap menjadi penanda utama tiap tab.
                            style = MaterialTheme.typography.labelMedium.let { gaya ->
                                val skala = LocalDensity.current.fontScale
                                if (skala > SKALA_LABEL_MAKS) gaya.copy(fontSize = gaya.fontSize * (SKALA_LABEL_MAKS / skala)) else gaya
                            },
                            color = warna,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}
