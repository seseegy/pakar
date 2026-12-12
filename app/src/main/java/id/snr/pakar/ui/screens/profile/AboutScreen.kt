package id.snr.pakar.ui.screens.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import id.snr.pakar.BuildConfig
import id.snr.pakar.R
import id.snr.pakar.domain.Materi
import id.snr.pakar.domain.SumberDanCatatan
import id.snr.pakar.ui.components.InfoNote
import id.snr.pakar.ui.components.PAKARBackground
import id.snr.pakar.ui.components.PAKARTopBar
import id.snr.pakar.ui.components.SectionCard
import id.snr.pakar.ui.components.munculBerurutan
import id.snr.pakar.ui.components.tergulirLebihDari
import id.snr.pakar.ui.screens.auth.LogoUmpku
import id.snr.pakar.ui.screens.auth.UbinIkonAplikasi
import id.snr.pakar.ui.theme.AbuHangat
import id.snr.pakar.ui.theme.CokelatTua
import id.snr.pakar.ui.theme.PAKARDimens

/** Kalimat tujuan aplikasi, disalin dari teks persetujuan (PROJECT.md 7). */
const val TUJUAN_APLIKASI = "Aplikasi PAKAR adalah media edukasi kanker payudara untuk penelitian di " +
    "Universitas Muhammadiyah PKU Surakarta."

/** Tentang (plan.md 4.6): tentang aplikasi dan disclaimer. */
@Composable
fun AboutScreen(onKembali: () -> Unit, modifier: Modifier = Modifier) {
    val gulir = rememberScrollState()
    PAKARBackground(modifier) {
        Column(Modifier.fillMaxSize()) {
            PAKARTopBar(title = "Tentang aplikasi", onBack = onKembali, terguling = gulir.tergulirLebihDari())
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(gulir)
                    .navigationBarsPadding()
                    .padding(horizontal = PAKARDimens.TepiLayar)
                    .padding(top = 8.dp, bottom = PAKARDimens.AntarBagian),
                verticalArrangement = Arrangement.spacedBy(PAKARDimens.AntarKartu + 4.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().munculBerurutan(0),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Spacer(Modifier.height(8.dp))
                    UbinIkonAplikasi(ukuran = 76.dp)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        stringResource(R.string.app_name),
                        modifier = Modifier.semantics { heading() },
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(stringResource(R.string.app_full_name), style = MaterialTheme.typography.bodyLarge, color = AbuHangat)
                    Text("Versi ${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.labelMedium, color = AbuHangat)
                }
                SectionCard(title = "Tentang PAKAR", modifier = Modifier.munculBerurutan(1)) {
                    Text(TUJUAN_APLIKASI, style = MaterialTheme.typography.bodyLarge, color = CokelatTua)
                    Text(
                        "Isi: ${Materi.semua.size} materi (" + Materi.semua.joinToString(", ") { it.judul } +
                            ") dan kuis 14 pernyataan Benar/Salah.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CokelatTua,
                    )
                }
                InfoNote(text = "PAKAR adalah media edukasi, bukan alat diagnosis.", modifier = Modifier.munculBerurutan(2))
                SectionCard(title = "Disclaimer", modifier = Modifier.munculBerurutan(3)) {
                    Text(SumberDanCatatan.TEKS, style = MaterialTheme.typography.bodyMedium, color = CokelatTua)
                }
                SectionCard(title = "Hak cipta dan lisensi", modifier = Modifier.munculBerurutan(4)) {
                    Text("Pemegang hak cipta: SNR", style = MaterialTheme.typography.bodyMedium, color = CokelatTua)
                    Text(
                        "Huruf Fraunces dan Plus Jakarta Sans dipakai dengan SIL Open Font License 1.1.",
                        style = MaterialTheme.typography.bodySmall,
                        color = AbuHangat,
                    )
                }
                LogoUmpku(
                    Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(top = 8.dp)
                        .munculBerurutan(5),
                    lebar = 200.dp,
                )
            }
        }
    }
}
