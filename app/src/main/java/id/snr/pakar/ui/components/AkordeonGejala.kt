package id.snr.pakar.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.unit.dp
import id.snr.pakar.domain.ButirGejala
import id.snr.pakar.ui.screens.learn.LencanaNomor
import id.snr.pakar.ui.theme.AbuHangat
import id.snr.pakar.ui.theme.LocalKurangiGerak
import id.snr.pakar.ui.theme.CokelatTua
import id.snr.pakar.ui.theme.PAKARMotion

/**
 * Akordeon tujuh tanda/gejala: ketuk kartu untuk membuka penjelasannya. Hanya satu
 * kartu yang terbuka sekaligus supaya daftar tetap ringkas.
 */
@Composable
fun AkordeonGejala(butir: List<ButirGejala>, modifier: Modifier = Modifier) {
    val kurangiGerak = LocalKurangiGerak.current
    val durasi = if (kurangiGerak) 0 else PAKARMotion.SEDANG
    var terbuka by remember { mutableStateOf<Int?>(null) }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        butir.forEachIndexed { i, gejala ->
            val buka = terbuka == i
            SectionCard(
                modifier = Modifier.fillMaxWidth().animateContentSize(tween(durasi)),
                onClick = { terbuka = if (buka) null else i },
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    LencanaNomor(i + 1)
                    Text(
                        text = gejala.judul,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleMedium,
                        color = CokelatTua,
                    )
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = if (buka) "Tutup penjelasan" else "Buka penjelasan",
                        tint = AbuHangat,
                        modifier = Modifier.rotate(
                            animateFloatAsState(if (buka) 180f else 0f, tween(durasi), label = "panahGejala").value,
                        ),
                    )
                }
                AnimatedVisibility(
                    visible = buka,
                    enter = if (kurangiGerak) {
                        EnterTransition.None
                    } else {
                        fadeIn(tween(durasi)) +
                            expandVertically(tween(durasi, easing = PAKARMotion.TegasMelambat))
                    },
                    exit = if (kurangiGerak) {
                        ExitTransition.None
                    } else {
                        fadeOut(tween(durasi)) + shrinkVertically(tween(durasi))
                    },
                ) {
                    Text(
                        text = gejala.keterangan,
                        modifier = Modifier.padding(start = 46.dp, top = 2.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = CokelatTua,
                    )
                }
            }
        }
    }
}
