package id.snr.pakar.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import id.snr.pakar.ui.theme.AbuHangat
import id.snr.pakar.ui.theme.Anggur
import id.snr.pakar.ui.theme.KremHangat
import id.snr.pakar.ui.theme.MerahMudaLembut

/**
 * Keadaan kosong (plan.md 4.7): ikon dalam lingkaran bergradasi lembut, judul, kalimat
 * pemandu, dan aksi opsional.
 */
@Composable
fun KeadaanKosong(
    ikon: ImageVector,
    judul: String,
    keterangan: String,
    modifier: Modifier = Modifier,
    aksi: (@Composable () -> Unit)? = null,
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            Modifier
                .size(104.dp)
                .background(Brush.radialGradient(listOf(MerahMudaLembut, KremHangat)), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(ikon, contentDescription = null, tint = Anggur, modifier = Modifier.size(44.dp))
        }
        Text(judul, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.Center)
        Text(keterangan, style = MaterialTheme.typography.bodyLarge, color = AbuHangat, textAlign = TextAlign.Center)
        aksi?.invoke()
    }
}
