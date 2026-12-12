package id.snr.pakar.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.snr.pakar.R
import id.snr.pakar.data.repository.AuthRepository
import id.snr.pakar.data.repository.GalatAkun
import id.snr.pakar.domain.TataCara
import id.snr.pakar.ui.components.BannerGalat
import id.snr.pakar.ui.components.IllustrationCard
import id.snr.pakar.ui.components.PAKARBackground
import id.snr.pakar.ui.components.PAKARButton
import id.snr.pakar.ui.components.SectionCard
import id.snr.pakar.ui.components.munculBerurutan
import id.snr.pakar.ui.screens.pakarViewModel
import id.snr.pakar.ui.theme.AbuHangat
import id.snr.pakar.ui.theme.PAKARDimens
import kotlinx.coroutines.launch

class GuideViewModel(private val repo: AuthRepository) : ViewModel() {
    var memuat by mutableStateOf(false)
        private set
    var galat by mutableStateOf<String?>(null)
        private set
    var selesai by mutableStateOf(false)
        private set

    fun lanjut() {
        if (memuat) return
        memuat = true
        galat = null
        viewModelScope.launch {
            repo.selesaikanPanduan().fold(
                onSuccess = { selesai = true },
                onFailure = { galat = (it as? GalatAkun)?.pesan ?: GalatAkun.Server().pesan },
            )
            memuat = false
        }
    }
}

/** Panduan (plan.md 4.6): tata cara penggunaan, tampil sekali sebelum Beranda. */
@Composable
fun GuideScreen(onSelesai: () -> Unit) {
    val vm = pakarViewModel { GuideViewModel(it.authRepository) }
    LaunchedEffect(vm.selesai) { if (vm.selesai) onSelesai() }
    GuideKonten(memuat = vm.memuat, galat = vm.galat, onLanjut = vm::lanjut)
}

@Composable
fun GuideKonten(memuat: Boolean, galat: String?, onLanjut: () -> Unit, modifier: Modifier = Modifier) {
    PAKARBackground(modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = PAKARDimens.TepiLayar, vertical = PAKARDimens.AntarBagian),
            verticalArrangement = Arrangement.spacedBy(PAKARDimens.AntarKartu + 4.dp),
        ) {
            IllustrationCard(
                imageRes = R.drawable.img_guide_support,
                contentDescription = "Perempuan berhijab memegang ponsel",
                modifier = Modifier.munculBerurutan(0),
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = TataCara.JUDUL,
                modifier = Modifier
                    .munculBerurutan(1)
                    .semantics { heading() },
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = TataCara.SUBJUDUL,
                modifier = Modifier.munculBerurutan(1),
                style = MaterialTheme.typography.bodyLarge,
                color = AbuHangat,
            )
            SectionCard(Modifier.munculBerurutan(2)) {
                LangkahTataCara()
            }
            BannerGalat(galat)
            PAKARButton(
                text = "Lanjut ke Beranda",
                onClick = onLanjut,
                modifier = Modifier.munculBerurutan(3),
                memuat = memuat,
                getar = true,
            )
        }
    }
}
