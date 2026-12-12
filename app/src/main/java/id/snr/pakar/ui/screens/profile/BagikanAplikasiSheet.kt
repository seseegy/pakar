package id.snr.pakar.ui.screens.profile

import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import id.snr.pakar.ui.components.BannerGalat
import id.snr.pakar.ui.components.BarisMenu
import id.snr.pakar.ui.components.InfoNote
import id.snr.pakar.ui.components.PAKARTextButton
import id.snr.pakar.ui.theme.AbuHangat
import id.snr.pakar.ui.theme.Beige
import id.snr.pakar.ui.theme.PutihKrem
import id.snr.pakar.util.BagikanAplikasi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Lembar Bagikan Aplikasi (revisi R5): empat jalan seperti aplikasi lama —
 * bagikan berkas APK, simpan ke folder/Drive (SAF), simpan ke Unduhan,
 * bagikan pesan teks — plus catatan izin sumber tidak dikenal.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BagikanAplikasiSheet(onTutup: () -> Unit) {
    val konteks = LocalContext.current
    val ruang = rememberCoroutineScope()
    var memuat by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf<String?>(null) }
    var galat by remember { mutableStateOf<String?>(null) }

    fun jalankan(kerja: suspend () -> String?) {
        if (memuat) return
        memuat = true
        galat = null
        ruang.launch {
            runCatching { kerja() }
                .onSuccess { status = it }
                .onFailure { galat = "Belum bisa dilakukan. Coba lagi." }
            memuat = false
        }
    }

    val pemilihFolder = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument(BagikanAplikasi.MIME_APK),
    ) { uri ->
        if (uri != null) {
            jalankan {
                withContext(Dispatchers.IO) {
                    BagikanAplikasi.tulisKe(konteks, uri, BagikanAplikasi.siapkan(konteks))
                }
                "Berkas APK tersimpan di folder pilihanmu."
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = { if (!memuat) onTutup() },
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
        BagikanAplikasiKonten(
            memuat = memuat,
            status = status,
            galat = galat,
            adaSplit = BagikanAplikasi.adaSplit(konteks),
            onBagikanBerkas = {
                jalankan {
                    val berkas = withContext(Dispatchers.IO) { BagikanAplikasi.siapkan(konteks) }
                    BagikanAplikasi.bagikanBerkas(konteks, berkas)
                    null
                }
            },
            onSimpanFolder = { if (!memuat) pemilihFolder.launch(BagikanAplikasi.NAMA_BERKAS) },
            onSimpanUnduhan = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    jalankan {
                        val lokasi = withContext(Dispatchers.IO) {
                            BagikanAplikasi.simpanKeUnduhan(konteks, BagikanAplikasi.siapkan(konteks))
                        }
                        "Berkas APK tersimpan di $lokasi."
                    }
                } else {
                    // Android 9 ke bawah: Unduhan dipilih lewat pemilih folder.
                    if (!memuat) pemilihFolder.launch(BagikanAplikasi.NAMA_BERKAS)
                }
            },
            onBagikanPesan = { runCatching { BagikanAplikasi.bagikanPesan(konteks) } },
            onTutup = onTutup,
        )
    }
}

@Composable
fun BagikanAplikasiKonten(
    memuat: Boolean,
    status: String?,
    galat: String?,
    adaSplit: Boolean,
    onBagikanBerkas: () -> Unit,
    onSimpanFolder: () -> Unit,
    onSimpanUnduhan: () -> Unit,
    onBagikanPesan: () -> Unit,
    onTutup: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = 24.dp)
            .padding(top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = "Bagikan aplikasi",
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            "Kirim PAKAR ke HP lain tanpa perlu mengunduh dari internet: berkas APK yang " +
                "sedang terpasang di HP ini bisa dibagikan atau disimpan.",
            style = MaterialTheme.typography.bodyLarge,
            color = AbuHangat,
        )
        BarisMenu(
            Icons.Rounded.Share,
            "Bagikan berkas APK",
            onBagikanBerkas,
            keterangan = "Kirim lewat WhatsApp, Bluetooth, dan lainnya",
            memuat = memuat,
        )
        BarisMenu(
            Icons.Rounded.FolderOpen,
            "Simpan ke folder atau Drive",
            onSimpanFolder,
            keterangan = "Pilih folder tujuan sendiri",
            memuat = memuat,
        )
        BarisMenu(
            Icons.Rounded.Download,
            "Simpan ke Unduhan",
            onSimpanUnduhan,
            keterangan = "Tersimpan di Unduhan/PAKAR",
            memuat = memuat,
        )
        BarisMenu(
            Icons.Rounded.ChatBubbleOutline,
            "Bagikan pesan teks",
            onBagikanPesan,
            keterangan = "Pesan pengantar tanpa berkas",
            memuat = memuat,
        )
        if (status != null) {
            Text(status, style = MaterialTheme.typography.bodyMedium, color = AbuHangat)
        }
        BannerGalat(galat)
        InfoNote(BagikanAplikasi.CATATAN_IZIN)
        if (adaSplit) {
            InfoNote(
                "Aplikasi ini terpasang sebagai paket terpisah; yang dibagikan " +
                    "hanya berkas dasar dan mungkin tidak bisa dipasang di HP lain.",
            )
        }
        PAKARTextButton(text = "Tutup", onClick = { if (!memuat) onTutup() })
    }
}
