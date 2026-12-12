package id.snr.pakar.ui.screens.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import id.snr.pakar.domain.Sumber
import id.snr.pakar.domain.SumberDanCatatan
import id.snr.pakar.ui.components.KeadaanKosong
import id.snr.pakar.ui.components.KolomCari
import id.snr.pakar.ui.components.PAKARBackground
import id.snr.pakar.ui.components.PAKARTopBar
import id.snr.pakar.ui.components.SectionCard
import id.snr.pakar.ui.components.munculBerurutan
import id.snr.pakar.ui.components.tergulirLebihDari
import id.snr.pakar.ui.screens.learn.LencanaNomor
import id.snr.pakar.ui.theme.AbuHangat
import id.snr.pakar.ui.theme.CokelatTua
import id.snr.pakar.ui.theme.PAKARDimens

/** Sumber (revisi R5): 13 rujukan aplikasi lama, bisa dicari penulis/tahun. */
@Composable
fun SourcesScreen(onKembali: () -> Unit, modifier: Modifier = Modifier, kueriAwal: String = "") {
    val gulir = rememberScrollState()
    var kueri by rememberSaveable { mutableStateOf(kueriAwal) }
    val hasil = Sumber.cari(kueri)
    PAKARBackground(modifier) {
        Column(Modifier.fillMaxSize()) {
            PAKARTopBar(title = "Sumber", onBack = onKembali, terguling = gulir.tergulirLebihDari())
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(gulir)
                    .navigationBarsPadding()
                    .padding(horizontal = PAKARDimens.TepiLayar)
                    .padding(top = 8.dp, bottom = PAKARDimens.AntarBagian),
                verticalArrangement = Arrangement.spacedBy(PAKARDimens.AntarKartu + 4.dp),
            ) {
                Text(
                    text = SumberDanCatatan.TEKS,
                    modifier = Modifier.munculBerurutan(0),
                    style = MaterialTheme.typography.bodyLarge,
                    color = AbuHangat,
                )
                KolomCari(
                    nilai = kueri,
                    onUbah = { kueri = it },
                    petunjuk = "Cari penulis atau tahun",
                    modifier = Modifier.munculBerurutan(1),
                )
                if (hasil.isEmpty()) {
                    KeadaanKosong(
                        ikon = Icons.Rounded.Search,
                        judul = "Tidak ditemukan",
                        keterangan = "Tidak ada rujukan yang cocok dengan “${kueri.trim()}”. " +
                            "Coba nama penulis atau tahun lain.",
                        modifier = Modifier.munculBerurutan(2),
                    )
                } else {
                    SectionCard(
                        overline = if (kueri.isBlank()) {
                            "${Sumber.daftar.size} rujukan"
                        } else {
                            "${hasil.size} dari ${Sumber.daftar.size} rujukan"
                        },
                        modifier = Modifier.munculBerurutan(2),
                    ) {
                        hasil.forEach { s ->
                            Row(
                                modifier = Modifier.padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                LencanaNomor(Sumber.daftar.indexOf(s) + 1)
                                Text(s, style = MaterialTheme.typography.bodyLarge, color = CokelatTua)
                            }
                        }
                    }
                }
            }
        }
    }
}
