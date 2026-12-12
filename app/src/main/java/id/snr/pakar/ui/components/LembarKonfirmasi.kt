package id.snr.pakar.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import id.snr.pakar.ui.theme.AbuHangat
import id.snr.pakar.ui.theme.Anggur
import id.snr.pakar.ui.theme.Beige
import id.snr.pakar.ui.theme.MerahMudaLembut
import id.snr.pakar.ui.theme.PutihKrem

/** Konfirmasi sebagai lembar bawah PAKAR (pengganti AlertDialog bawaan, plan.md 4.0). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LembarKonfirmasi(
    ikon: ImageVector,
    judul: String,
    keterangan: String,
    labelSetuju: String,
    onSetuju: () -> Unit,
    onBatal: () -> Unit,
    memuat: Boolean = false,
    labelBatal: String = "Batal",
) {
    ModalBottomSheet(
        onDismissRequest = { if (!memuat) onBatal() },
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        containerColor = PutihKrem,
        scrimColor = AbuHangat.copy(alpha = 0.35f),
        dragHandle = {
            Box(
                Modifier
                    .padding(top = 12.dp, bottom = 4.dp)
                    .width(40.dp)
                    .height(5.dp)
                    .background(Beige, CircleShape),
            )
        },
    ) {
        LembarKonfirmasiKonten(ikon, judul, keterangan, labelSetuju, onSetuju, onBatal, memuat = memuat, labelBatal = labelBatal)
    }
}

@Composable
fun LembarKonfirmasiKonten(
    ikon: ImageVector,
    judul: String,
    keterangan: String,
    labelSetuju: String,
    onSetuju: () -> Unit,
    onBatal: () -> Unit,
    modifier: Modifier = Modifier,
    memuat: Boolean = false,
    labelBatal: String = "Batal",
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp)
            .padding(top = 12.dp, bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            Modifier
                .size(72.dp)
                .background(MerahMudaLembut, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(ikon, contentDescription = null, tint = Anggur, modifier = Modifier.size(32.dp))
        }
        Text(
            text = judul,
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
        )
        Text(keterangan, style = MaterialTheme.typography.bodyLarge, color = AbuHangat, textAlign = TextAlign.Center)
        PAKARButton(text = labelSetuju, onClick = onSetuju, memuat = memuat, getar = true, modifier = Modifier.padding(top = 8.dp))
        PAKARTextButton(text = labelBatal, onClick = { if (!memuat) onBatal() })
    }
}
