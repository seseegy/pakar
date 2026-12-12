package id.snr.pakar.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import id.snr.pakar.ui.theme.BayanganTombol
import id.snr.pakar.ui.theme.CokelatTua
import id.snr.pakar.ui.theme.LocalKurangiGerak
import id.snr.pakar.ui.theme.PAKARMotion
import id.snr.pakar.ui.theme.Putih
import kotlinx.coroutines.delay

const val TEKS_TEKAN_LAGI = "Tekan sekali lagi untuk keluar"

/** Lama jendela "tekan sekali lagi", sama dengan kebiasaan aplikasi Android lain. */
const val JEDA_TEKAN_LAGI_MILLIS = 2_000L

/**
 * Mencegah aplikasi tertutup karena tombol kembali tak sengaja ditekan di layar utama
 * (Beranda pasien atau Dashboard admin). Tekanan pertama memunculkan pil
 * "Tekan sekali lagi untuk keluar"; selama pil tampil, penjaga ini menepi sehingga
 * tekanan kedua diteruskan ke sistem dan aplikasi tertutup seperti biasa.
 *
 * Letakkan setelah NavHost agar penjaga ini didahulukan saat [aktif].
 */
@Composable
fun TekanLagiUntukKeluar(aktif: Boolean, modifier: Modifier = Modifier, jedaMillis: Long = JEDA_TEKAN_LAGI_MILLIS) {
    val kurangiGerak = LocalKurangiGerak.current
    var siaga by remember { mutableStateOf(false) }
    BackHandler(enabled = aktif && !siaga) { siaga = true }
    LaunchedEffect(siaga, aktif) {
        if (siaga && aktif) {
            delay(jedaMillis)
            siaga = false
        } else {
            siaga = false
        }
    }
    AnimatedVisibility(
        visible = siaga && aktif,
        modifier = modifier,
        enter = if (kurangiGerak) {
            EnterTransition.None
        } else {
            fadeIn(tween(PAKARMotion.SEDANG)) +
                slideInVertically(tween(PAKARMotion.SEDANG, easing = PAKARMotion.TegasMelambat)) { it / 2 } +
                scaleIn(tween(PAKARMotion.SEDANG, easing = PAKARMotion.TegasMelambat), initialScale = 0.92f)
        },
        exit = if (kurangiGerak) ExitTransition.None else fadeOut(tween(PAKARMotion.SINGKAT)) + scaleOut(tween(PAKARMotion.SINGKAT), targetScale = 0.96f),
    ) {
        PilTekanLagi()
    }
}

/** Pil gelap melayang, kontras dengan latar krem. */
@Composable
fun PilTekanLagi(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .shadow(16.dp, CircleShape, ambientColor = BayanganTombol, spotColor = BayanganTombol)
            .background(CokelatTua, CircleShape)
            .padding(start = 16.dp, end = 20.dp, top = 12.dp, bottom = 12.dp)
            .semantics { liveRegion = LiveRegionMode.Polite },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(Icons.AutoMirrored.Rounded.ExitToApp, contentDescription = null, tint = Putih, modifier = Modifier.size(18.dp))
        Text(TEKS_TEKAN_LAGI, style = MaterialTheme.typography.labelLarge, color = Putih)
    }
}
