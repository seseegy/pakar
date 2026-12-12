package id.snr.pakar.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import id.snr.pakar.ui.theme.AbuHangat
import id.snr.pakar.ui.theme.Anggur
import id.snr.pakar.ui.theme.Beige
import id.snr.pakar.ui.theme.CokelatTua
import id.snr.pakar.ui.theme.GradasiAnggur
import id.snr.pakar.ui.theme.PAKARDimens
import id.snr.pakar.ui.theme.PAKARMotion
import id.snr.pakar.ui.theme.PAKARShape
import id.snr.pakar.ui.theme.Putih
import id.snr.pakar.ui.theme.PutihKrem

/** Kolom cari berbentuk kapsul dengan ikon kaca pembesar dan tombol hapus. */
@Composable
fun KolomCari(nilai: String, onUbah: (String) -> Unit, petunjuk: String, modifier: Modifier = Modifier) {
    val interaksi = remember { MutableInteractionSource() }
    val fokus by interaksi.collectIsFocusedAsState()
    val tepi by animateColorAsState(if (fokus) Anggur else Beige, tween(PAKARMotion.SINGKAT), label = "tepiCari")
    BasicTextField(
        value = nilai,
        onValueChange = onUbah,
        modifier = modifier.fillMaxWidth(),
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyLarge.copy(color = CokelatTua),
        cursorBrush = SolidColor(Anggur),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        interactionSource = interaksi,
        decorationBox = { isian ->
            Row(
                Modifier
                    .heightIn(min = 52.dp)
                    .clip(PAKARShape.Chip)
                    .background(PutihKrem)
                    .border(if (fokus) 2.dp else 1.dp, tepi, PAKARShape.Chip)
                    .padding(start = 16.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = if (fokus) Anggur else AbuHangat)
                Box(Modifier.weight(1f)) {
                    if (nilai.isEmpty()) Text(petunjuk, style = MaterialTheme.typography.bodyLarge, color = AbuHangat.copy(alpha = 0.8f))
                    isian()
                }
                AnimatedVisibility(nilai.isNotEmpty(), enter = fadeIn() + scaleIn(), exit = fadeOut() + scaleOut()) {
                    IconButton(onClick = { onUbah("") }, modifier = Modifier.size(PAKARDimens.MinSentuh)) {
                        Icon(Icons.Rounded.Close, contentDescription = "Hapus pencarian", tint = AbuHangat)
                    }
                }
            }
        },
    )
}

/** Deretan chip filter yang bisa digulir ke samping; chip terpilih bergradasi anggur. */
@Composable
fun <T> DeretChipFilter(
    pilihan: List<Pair<T, String>>,
    terpilih: T,
    onPilih: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        pilihan.forEach { (nilai, label) ->
            val aktif = nilai == terpilih
            val interaksi = remember { MutableInteractionSource() }
            val warnaTeks by animateColorAsState(if (aktif) Putih else CokelatTua, tween(PAKARMotion.SINGKAT), label = "chip")
            Box(
                Modifier
                    .heightIn(min = PAKARDimens.MinSentuh)
                    .tekanPegas(interaksi, skala = 0.94f)
                    .clip(PAKARShape.Chip)
                    .then(if (aktif) Modifier.background(GradasiAnggur) else Modifier.background(PutihKrem).border(1.dp, Beige, PAKARShape.Chip))
                    .selectable(aktif, interactionSource = interaksi, indication = null, role = Role.Tab, onClick = { onPilih(nilai) })
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(label, style = MaterialTheme.typography.labelLarge, color = warnaTeks)
            }
        }
    }
}

