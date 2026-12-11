package id.snr.pakar.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import id.snr.pakar.ui.theme.CokelatTua
import id.snr.pakar.ui.theme.LatarSalah
import id.snr.pakar.ui.theme.PAKARMotion

/**
 * Banner galat di dalam formulir: bergeser masuk saat [pesan] terisi, dibacakan pembaca
 * layar. Pesan terakhir tetap tampil selama animasi keluar.
 */
@Composable
fun BannerGalat(pesan: String?, modifier: Modifier = Modifier) {
    var terakhir by remember { mutableStateOf(pesan) }
    if (pesan != null) terakhir = pesan
    AnimatedVisibility(
        visible = pesan != null,
        modifier = modifier,
        enter = fadeIn(tween(PAKARMotion.SEDANG)) + expandVertically(tween(PAKARMotion.SEDANG, easing = PAKARMotion.TegasMelambat)),
        exit = fadeOut(tween(PAKARMotion.SINGKAT)) + shrinkVertically(tween(PAKARMotion.SEDANG)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(LatarSalah, RoundedCornerShape(16.dp))
                .padding(horizontal = 14.dp, vertical = 12.dp)
                .semantics { liveRegion = LiveRegionMode.Polite },
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(20.dp))
            Text(terakhir.orEmpty(), style = MaterialTheme.typography.bodyMedium, color = CokelatTua)
        }
    }
}
