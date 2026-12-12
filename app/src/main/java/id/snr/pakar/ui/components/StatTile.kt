package id.snr.pakar.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import id.snr.pakar.ui.theme.AbuHangat
import id.snr.pakar.ui.theme.AngkaTabular
import id.snr.pakar.ui.theme.Anggur
import id.snr.pakar.ui.theme.CokelatTua
import id.snr.pakar.ui.theme.LocalKurangiGerak
import id.snr.pakar.ui.theme.MerahMudaLembut
import id.snr.pakar.ui.theme.PAKARMotion
import java.util.Locale

/** Angka yang berhitung naik dari 0 saat pertama tampil (plan.md 4.9). */
@Composable
fun AngkaNaik(
    nilai: Double,
    modifier: Modifier = Modifier,
    desimal: Int = 0,
    gaya: TextStyle = MaterialTheme.typography.headlineLarge,
    warna: Color = CokelatTua,
) {
    val kurangiGerak = LocalKurangiGerak.current
    val a = remember { Animatable(if (kurangiGerak) nilai.toFloat() else 0f) }
    LaunchedEffect(nilai) {
        if (kurangiGerak) a.snapTo(nilai.toFloat()) else a.animateTo(nilai.toFloat(), tween(PAKARMotion.HITUNG, easing = PAKARMotion.TegasMelambat))
    }
    Text(
        text = if (desimal == 0) "${a.value.toInt()}" else String.format(Locale.forLanguageTag("id-ID"), "%.${desimal}f", a.value),
        modifier = modifier,
        style = gaya.merge(AngkaTabular),
        color = warna,
    )
}

/** Ubin statistik (plan.md 4.4): ikon, angka besar yang berhitung naik, label. */
@Composable
fun StatTile(
    ikon: ImageVector,
    nilai: Double?,
    label: String,
    modifier: Modifier = Modifier,
    desimal: Int = 0,
    akhiran: String = "",
) {
    val teksNilai = nilai?.let { if (desimal == 0) "${it.toInt()}$akhiran" else String.format(Locale.forLanguageTag("id-ID"), "%.${desimal}f%s", it, akhiran) } ?: "–"
    SectionCard(modifier.semantics(mergeDescendants = true) { contentDescription = "$label: $teksNilai" }) {
        Box(
            Modifier
                .size(38.dp)
                .background(MerahMudaLembut, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(ikon, contentDescription = null, tint = Anggur, modifier = Modifier.size(20.dp))
        }
        Row(verticalAlignment = Alignment.Bottom) {
            if (nilai == null) {
                Text("–", style = MaterialTheme.typography.headlineLarge, color = CokelatTua)
            } else {
                AngkaNaik(nilai, desimal = desimal)
                if (akhiran.isNotEmpty()) {
                    Text(akhiran, style = MaterialTheme.typography.titleMedium, color = CokelatTua, modifier = Modifier.padding(bottom = 6.dp))
                }
            }
        }
        Text(label, style = MaterialTheme.typography.bodyMedium, color = AbuHangat)
    }
}

/** Satu bagian pada bilah bertumpuk. */
data class PotonganBilah(val label: String, val jumlah: Int, val warna: Color)

/**
 * Bilah bertumpuk (misalnya sebaran kategori Baik/Cukup/Kurang) beserta legenda.
 * Bagian bernilai 0 tidak digambar.
 */
@Composable
fun BilahBertumpuk(potongan: List<PotonganBilah>, modifier: Modifier = Modifier) {
    val total = potongan.sumOf { it.jumlah }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            Modifier
                .fillMaxWidth()
                .height(14.dp)
                .clip(CircleShape)
                .background(MerahMudaLembut),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            if (total > 0) {
                potongan.filter { it.jumlah > 0 }.forEach {
                    Box(Modifier.weight(it.jumlah.toFloat()).fillMaxHeight().background(it.warna))
                }
            }
        }
        // FlowRow: pada font sangat besar legenda turun ke baris berikutnya, tidak meluber.
        FlowRow(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            potongan.forEach {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(Modifier.size(10.dp).background(it.warna, CircleShape))
                    Text("${it.label} ${it.jumlah}", style = MaterialTheme.typography.labelLarge.merge(AngkaTabular), color = CokelatTua)
                }
            }
        }
    }
}
