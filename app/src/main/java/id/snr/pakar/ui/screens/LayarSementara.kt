package id.snr.pakar.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.snr.pakar.data.model.Peran
import id.snr.pakar.data.repository.AuthRepository
import id.snr.pakar.data.repository.LearningRepository
import id.snr.pakar.data.session.Sesi
import id.snr.pakar.ui.components.tergulirLebihDari
import id.snr.pakar.ui.components.HeroCard
import id.snr.pakar.ui.components.InfoNote
import id.snr.pakar.ui.components.LocalRuangBawah
import id.snr.pakar.ui.components.PAKARBackground
import id.snr.pakar.ui.components.PAKARSecondaryButton
import id.snr.pakar.ui.components.PAKARTopBar
import id.snr.pakar.ui.components.SectionCard
import id.snr.pakar.ui.components.munculBerurutan
import id.snr.pakar.ui.theme.PAKARDimens
import kotlinx.coroutines.launch

/** Layar pengganti untuk layar yang belum dibangun. */
@Composable
fun LayarSementara(
    judul: String,
    onBack: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    PAKARBackground(modifier) {
        Column(Modifier.fillMaxSize()) {
            PAKARTopBar(title = judul, onBack = onBack)
            Column(
                modifier = Modifier.padding(PAKARDimens.TepiLayar),
                verticalArrangement = Arrangement.spacedBy(PAKARDimens.AntarKartu),
            ) {
                SectionCard(modifier = Modifier.munculBerurutan(0), overline = "Segera hadir") {
                    Text(text = "Layar ini belum dibuat.", style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}

class AkunSementaraViewModel(
    private val repo: AuthRepository,
    private val learning: LearningRepository,
) : ViewModel() {
    val sesi = repo.sesi
    var keluarSelesai by mutableStateOf(false)
        private set

    fun keluar() {
        viewModelScope.launch {
            repo.keluar()
            learning.bersihkan()
            keluarSelesai = true
        }
    }
}

/**
 * Pengganti sementara untuk Profil (Tahap 5) dan Dashboard admin (Tahap 6).
 * Menunjukkan akun yang masuk dan perannya, agar alur masuk dan pengarahan (langkah 2.5)
 * bisa diuji di HP. Tombol Keluar di sini sementara; versi akhirnya di Profil (5.4).
 */
@Composable
fun LayarAkunSementara(
    judul: String,
    onKeluar: () -> Unit,
) {
    val vm = pakarViewModel { AkunSementaraViewModel(it.authRepository, it.learningRepository) }
    val sesi by vm.sesi.collectAsState(initial = null)
    if (vm.keluarSelesai) {
        LaunchedEffect(Unit) { onKeluar() }
    }
    LayarAkunSementaraKonten(judul = judul, sesi = sesi, onKeluar = vm::keluar)
}

@Composable
fun LayarAkunSementaraKonten(
    judul: String,
    sesi: Sesi?,
    onKeluar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val gulir = rememberScrollState()
    PAKARBackground(modifier) {
        Column(Modifier.fillMaxSize()) {
            PAKARTopBar(title = judul, terguling = gulir.tergulirLebihDari())
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(gulir)
                    .navigationBarsPadding()
                    .padding(PAKARDimens.TepiLayar)
                    .padding(bottom = LocalRuangBawah.current),
                verticalArrangement = Arrangement.spacedBy(PAKARDimens.AntarKartu + 4.dp),
            ) {
                HeroCard(Modifier.munculBerurutan(0)) {
                    Text(
                        text = "MASUK SEBAGAI",
                        style = MaterialTheme.typography.labelMedium,
                        color = LocalContentColor.current.copy(alpha = 0.85f),
                    )
                    Text(text = sesi?.fullName ?: "…", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        text = listOfNotNull(
                            sesi?.email,
                            sesi?.peran?.let { if (it == Peran.ADMIN) "Admin" else "Pasien" },
                        ).joinToString(" · "),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                InfoNote(
                    text = "Layar $judul sungguhan dibangun pada tahap berikutnya.",
                    modifier = Modifier.munculBerurutan(1),
                )
                PAKARSecondaryButton(text = "Keluar", onClick = onKeluar, modifier = Modifier.munculBerurutan(2))
            }
        }
    }
}
