package id.snr.pakar.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Biotech
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import id.snr.pakar.domain.InfoGen
import id.snr.pakar.ui.theme.AbuHangat
import id.snr.pakar.ui.theme.Anggur
import id.snr.pakar.ui.theme.CokelatTua
import id.snr.pakar.ui.theme.MerahMudaLembut
import id.snr.pakar.ui.theme.PAKARShape
import id.snr.pakar.ui.components.PAKARButton
import id.snr.pakar.ui.theme.PutihKrem

/**
 * Kartu yang membuka lembar info gen BRCA1/BRCA2/TP53. Dipakai di materi Kenali
 * Kanker Payudara; isinya statis dan tidak mengubah progres.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TombolInfoGen(info: InfoGen, modifier: Modifier = Modifier) {
    var tampil by rememberSaveable { mutableStateOf(false) }
    SectionCard(
        modifier = modifier.fillMaxWidth(),
        onClick = { tampil = true },
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                Modifier
                    .size(42.dp)
                    .background(MerahMudaLembut, RoundedCornerShape(13.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.Biotech, contentDescription = null, tint = Anggur, modifier = Modifier.size(22.dp))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Info gen", style = MaterialTheme.typography.labelMedium, color = AbuHangat)
                Text(
                    "Apa itu gen BRCA1, BRCA2, dan TP53?",
                    style = MaterialTheme.typography.titleMedium,
                    color = Anggur,
                )
            }
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = AbuHangat)
        }
    }

    if (tampil) {
        val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { tampil = false },
            sheetState = state,
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            containerColor = PutihKrem,
            scrimColor = AbuHangat.copy(alpha = 0.35f),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 620.dp)
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp)
                    .padding(top = 4.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = info.judul,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.headlineSmall,
                        color = Anggur,
                    )
                    IconButton(onClick = { tampil = false }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Tutup", tint = AbuHangat)
                    }
                }
                info.butir.forEach { butir ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
                        Box(
                            Modifier
                                .padding(top = 8.dp)
                                .size(7.dp)
                                .background(Anggur, PAKARShape.Chip),
                        )
                        Text(butir, style = MaterialTheme.typography.bodyLarge, color = CokelatTua)
                    }
                }
                InfoNote(text = "Catatan: ${info.catatan}")
                Text(
                    text = "Sitasi: ${info.sumber.joinToString("; ")}.",
                    style = MaterialTheme.typography.bodySmall,
                    color = AbuHangat,
                )
                PAKARButton(text = "Tutup", onClick = { tampil = false })
            }
        }
    }
}
