package id.snr.pakar.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import id.snr.pakar.ui.theme.AbuHangat
import id.snr.pakar.ui.theme.Anggur
import id.snr.pakar.ui.theme.CokelatTua
import id.snr.pakar.ui.theme.GradasiAnggur
import id.snr.pakar.ui.theme.MerahMudaLembut
import id.snr.pakar.ui.theme.Putih

/**
 * Baris menu di dalam kartu: ikon dalam ubin merah muda, judul, keterangan, dan panah.
 * Mengecil dengan pegas saat ditekan; [memuat] mengganti panah dengan indikator kecil.
 */
@Composable
fun BarisMenu(
    ikon: ImageVector,
    judul: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    keterangan: String? = null,
    memuat: Boolean = false,
    panah: Boolean = true,
) {
    val interaksi = remember { MutableInteractionSource() }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .tekanPegas(interaksi, skala = 0.98f)
            .clip(RoundedCornerShape(14.dp))
            .clickable(
                interactionSource = interaksi,
                indication = ripple(color = Anggur),
                enabled = !memuat,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(vertical = 8.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            Modifier
                .size(42.dp)
                .background(MerahMudaLembut, RoundedCornerShape(13.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(ikon, contentDescription = null, tint = Anggur, modifier = Modifier.size(22.dp))
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(judul, style = MaterialTheme.typography.titleMedium, color = CokelatTua)
            keterangan?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = AbuHangat) }
        }
        when {
            memuat -> CircularProgressIndicator(Modifier.size(20.dp), color = Anggur, strokeWidth = 2.dp)
            panah -> Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = AbuHangat)
        }
    }
}

/** Avatar bulat bergradasi anggur berisi inisial nama (paling banyak dua huruf). */
@Composable
fun AvatarInisial(nama: String?, modifier: Modifier = Modifier, ukuran: Dp = 64.dp) {
    val inisial = nama.orEmpty().trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        .take(2).joinToString("") { it.first().uppercase() }.ifEmpty { "P" }
    Box(
        modifier = modifier
            .size(ukuran)
            .background(GradasiAnggur, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(inisial, style = MaterialTheme.typography.headlineSmall, color = Putih, textAlign = TextAlign.Center)
    }
}
