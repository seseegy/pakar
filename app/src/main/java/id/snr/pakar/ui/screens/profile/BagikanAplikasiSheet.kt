package id.snr.pakar.ui.screens.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.automirrored.rounded.DriveFileMove
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import id.snr.pakar.ui.components.BannerGalat
import id.snr.pakar.ui.components.InfoNote
import id.snr.pakar.ui.components.PAKARTextButton
import id.snr.pakar.ui.components.BarisMenu
import id.snr.pakar.ui.theme.AbuHangat
import id.snr.pakar.ui.theme.Anggur
import id.snr.pakar.ui.theme.PutihKrem

/** Lembar "Bagikan aplikasi" (keputusan pemilik 2026-12-12). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BagikanAplikasiSheet(
    ukuranApk: String?,
    memuat: Boolean,
    pesan: String?,
    galat: String?,
    onBagikanFile: () -> Unit,
    onSimpanDrive: () -> Unit,
    onSimpanUnduhan: () -> Unit,
    onBagikanPesan: () -> Unit,
    onTutup: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onTutup,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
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
            Text(
                text = "Bagikan aplikasi",
                style = MaterialTheme.typography.headlineSmall,
                color = Anggur,
            )
            Text(
                text = "Bagikan berkas APK PAKAR" + (ukuranApk?.let { " ($it)" } ?: "") +
                    ", simpan ke Drive/folder atau Unduhan, atau bagikan pesan teks.",
                style = MaterialTheme.typography.bodyMedium,
                color = AbuHangat,
            )
            pesan?.let { InfoNote(text = it) }
            BannerGalat(galat)
            BarisMenu(Icons.Rounded.Share, "Bagikan berkas APK", onBagikanFile, keterangan = "Kirim lewat WhatsApp, email, atau aplikasi lain", memuat = memuat)
            BarisMenu(Icons.AutoMirrored.Rounded.DriveFileMove, "Simpan ke Drive/folder", onSimpanDrive, keterangan = "Pilih lokasi lewat pemilih berkas Android", memuat = memuat)
            BarisMenu(Icons.Rounded.Download, "Simpan ke Unduhan", onSimpanUnduhan, keterangan = "Simpan ke folder Downloads/PAKAR (Android 10+)", memuat = memuat)
            BarisMenu(Icons.AutoMirrored.Rounded.Chat, "Bagikan pesan teks", onBagikanPesan, keterangan = "Kirim penjelasan tanpa berkas APK", memuat = memuat)
            PAKARTextButton(text = "Tutup", onClick = onTutup, modifier = Modifier.fillMaxWidth())
        }
    }
}
