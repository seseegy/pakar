package id.snr.pakar.ui.screens.learn

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import id.snr.pakar.data.repository.GalatAkun
import id.snr.pakar.data.repository.LearningRepository
import id.snr.pakar.data.repository.ProgresBagian
import id.snr.pakar.domain.Materi
import id.snr.pakar.domain.idBagian
import id.snr.pakar.ui.components.tergulirLebihDari
import id.snr.pakar.ui.components.BannerGalat
import id.snr.pakar.ui.components.BilahProgres
import id.snr.pakar.ui.components.LocalRuangBawah
import id.snr.pakar.ui.components.PAKARBackground
import id.snr.pakar.ui.components.PAKARSecondaryButton
import id.snr.pakar.ui.components.PAKARTopBar
import id.snr.pakar.ui.components.SectionCard
import id.snr.pakar.ui.components.munculBerurutan
import id.snr.pakar.ui.screens.pakarViewModel
import id.snr.pakar.ui.theme.AbuHangat
import id.snr.pakar.ui.theme.PAKARDimens
import kotlinx.coroutines.launch

/** Memuat progres materi dan menyimpan pesan galatnya (dipakai Daftar Materi dan Beranda). */
class ProgresViewModel(private val repo: LearningRepository) : ViewModel() {
    val selesai = repo.selesai
    val bagian = repo.bagian
    var galat by mutableStateOf<String?>(null)
        private set

    init { muat() }

    fun muat() {
        galat = null
        viewModelScope.launch {
            repo.muat().onFailure { galat = (it as? GalatAkun)?.pesan ?: GalatAkun.Server().pesan }
        }
    }
}

/** Daftar Materi (plan.md 4.6): 4 modul dengan ilustrasi dan tanda selesai/belum. */
@Composable
fun MaterialListScreen(onBukaModul: (Int) -> Unit) {
    val vm = pakarViewModel { ProgresViewModel(it.learningRepository) }
    val selesai by vm.selesai.collectAsStateWithLifecycle()
    val bagian by vm.bagian.collectAsStateWithLifecycle()
    MaterialListKonten(
        selesai = selesai,
        bagian = bagian,
        galat = vm.galat,
        onCobaLagi = vm::muat,
        onBukaModul = onBukaModul,
    )
}

@Composable
fun MaterialListKonten(
    selesai: Set<Int>?,
    galat: String?,
    onCobaLagi: () -> Unit,
    onBukaModul: (Int) -> Unit,
    modifier: Modifier = Modifier,
    bagian: Map<String, ProgresBagian>? = null,
) {
    val gulir = rememberScrollState()
    PAKARBackground(modifier) {
        Column(Modifier.fillMaxSize()) {
            PAKARTopBar(title = "Materi", terguling = gulir.tergulirLebihDari())
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(gulir)
                    .padding(horizontal = PAKARDimens.TepiLayar)
                    .padding(top = 8.dp, bottom = PAKARDimens.AntarBagian + LocalRuangBawah.current),
                verticalArrangement = Arrangement.spacedBy(PAKARDimens.AntarKartu + 4.dp),
            ) {
                val totalBagian = Materi.semua.sumOf { it.bagian.size }
                val jumlahBagian = Materi.semua.sumOf { m ->
                    m.bagian.indices.count { bagian?.get(m.idBagian(it))?.selesaiPada != null }
                }
                SectionCard(overline = "Progres materi", modifier = Modifier.munculBerurutan(0)) {
                    Text(
                        text = when {
                            bagian != null -> "$jumlahBagian dari $totalBagian bagian selesai dibaca"
                            galat != null -> "Progres belum bisa dimuat"
                            else -> "Memuat progres…"
                        },
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Spacer(Modifier.height(4.dp))
                    BilahProgres(nilai = if (totalBagian == 0) 0f else jumlahBagian / totalBagian.toFloat())
                    Text(
                        text = "Baca tiap bagian sampai selesai. Kamu boleh membacanya berulang kali.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AbuHangat,
                    )
                }
                if (galat != null && selesai == null) {
                    BannerGalat(galat)
                    PAKARSecondaryButton(text = "Coba lagi", onClick = onCobaLagi)
                }
                Materi.semua.forEachIndexed { i, modul ->
                    KartuModulBesar(
                        modul = modul,
                        selesai = selesai?.contains(modul.id),
                        tampilkanStatus = !(galat != null && selesai == null),
                        onBuka = { onBukaModul(modul.id) },
                        modifier = Modifier.munculBerurutan(i + 1),
                    )
                }
            }
        }
    }
}
