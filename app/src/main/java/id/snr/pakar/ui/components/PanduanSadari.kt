package id.snr.pakar.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import id.snr.pakar.ui.theme.Anggur
import id.snr.pakar.ui.theme.CokelatTua
import id.snr.pakar.ui.theme.MerahMudaLembut

/** Tiga kartu kecil panduan visual SADARI: 1–2, 3–4, dan 5. */
@Composable
fun PanduanSadari(grup: List<Pair<String, String>>, modifier: Modifier = Modifier) {
    val fontScale = LocalDensity.current.fontScale
    SectionCard(modifier) {
        if (fontScale > 1.3f) {
            // Pada font besar, tiga kartu tidak muat berdampingan; tumpuk agar tidak terpotong.
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                grup.forEach { (nomor, keterangan) ->
                    KartuPanduan(nomor, keterangan, Modifier.fillMaxWidth())
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Top,
            ) {
                grup.forEach { (nomor, keterangan) ->
                    KartuPanduan(nomor, keterangan, Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun KartuPanduan(nomor: String, keterangan: String, modifier: Modifier = Modifier) {
    SectionCard(modifier) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            ChipStatus(nomor, warnaTitik = Anggur, latar = MerahMudaLembut)
            Text(
                text = keterangan,
                style = MaterialTheme.typography.bodySmall,
                color = CokelatTua,
                textAlign = TextAlign.Center,
            )
        }
    }
}
