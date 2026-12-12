package id.snr.pakar.ui.screens.learn

import androidx.compose.foundation.ScrollState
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import id.snr.pakar.data.repository.GalatAkun
import id.snr.pakar.data.repository.LearningRepository
import id.snr.pakar.domain.Materi
import id.snr.pakar.domain.Modul
import id.snr.pakar.ui.components.tergulirLebihDari
import id.snr.pakar.ui.components.IllustrationCard
import id.snr.pakar.ui.components.KeadaanPopUp
import id.snr.pakar.ui.components.PAKARBackground
import id.snr.pakar.ui.components.PAKARButton
import id.snr.pakar.ui.components.PAKARSecondaryButton
import id.snr.pakar.ui.components.PAKARTopBar
import id.snr.pakar.ui.components.PopUpMateriSelesai
import id.snr.pakar.ui.components.munculBerurutan
import id.snr.pakar.ui.screens.pakarViewModel
import id.snr.pakar.ui.theme.AbuHangat
import id.snr.pakar.ui.theme.PAKARDimens
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class MaterialDetailViewModel(
    val modul: Modul,
    private val repo: LearningRepository,
) : ViewModel() {
    val selesai = repo.selesai
    var tampilPopUp by mutableStateOf(false)
        private set
    var keadaanPopUp by mutableStateOf<KeadaanPopUp>(KeadaanPopUp.Siap)
        private set

    /** Pop-up otomatis hanya sekali per kunjungan; setelah itu lewat tombol di akhir materi. */
    private var sudahDitawarkan = false

    /** True bila progres gagal dimuat; status modul disembunyikan, pop-up tetap bisa dipakai. */
    var progresGagal by mutableStateOf(false)
        private set

    init {
        if (repo.selesai.value == null) viewModelScope.launch { progresGagal = repo.muat().isFailure }
    }

    fun sampaiAkhir() {
        if (sudahDitawarkan || repo.selesai.value?.contains(modul.id) == true) return
        sudahDitawarkan = true
        bukaPopUp()
    }

    fun bukaPopUp() {
        keadaanPopUp = if (repo.selesai.value?.contains(modul.id) == true) KeadaanPopUp.Tersimpan else KeadaanPopUp.Siap
        tampilPopUp = true
    }

    fun tutupPopUp() { tampilPopUp = false }

    fun tandai() {
        if (keadaanPopUp is KeadaanPopUp.Menyimpan) return
        keadaanPopUp = KeadaanPopUp.Menyimpan
        viewModelScope.launch {
            keadaanPopUp = repo.tandaiSelesai(modul.id).fold(
                onSuccess = { KeadaanPopUp.Tersimpan },
                onFailure = { KeadaanPopUp.Galat((it as? GalatAkun)?.pesan ?: GalatAkun.Server().pesan) },
            )
        }
    }
}

/** Detail Materi (plan.md 4.6): isi modul, ilustrasi, catatan, pop-up di bagian akhir. */
@Composable
fun MaterialDetailScreen(
    modulId: Int,
    onKembali: () -> Unit,
    onBukaModul: (Int) -> Unit,
    onKeKuis: () -> Unit,
) {
    val modul = Materi.modul(modulId) ?: Materi.semua.first()
    val vm = pakarViewModel { MaterialDetailViewModel(modul, it.learningRepository) }
    val selesai by vm.selesai.collectAsStateWithLifecycle()
    val berikut = Materi.modul(modul.id + 1)
    val gulir = rememberScrollState()

    LaunchedEffect(gulir) {
        snapshotFlow { gulir.maxValue > 0 && gulir.value >= gulir.maxValue - 24 }.filter { it }.first()
        vm.sampaiAkhir()
    }

    MaterialDetailKonten(
        modul = modul,
        selesai = selesai?.contains(modul.id),
        tampilkanStatus = !(vm.progresGagal && selesai == null),
        gulir = gulir,
        onKembali = onKembali,
        onTandai = vm::bukaPopUp,
        onLanjut = { if (berikut != null) onBukaModul(berikut.id) else onKeKuis() },
        labelLanjut = labelLanjut(berikut),
    )

    if (vm.tampilPopUp) {
        PopUpMateriSelesai(
            judulModul = modul.judul,
            keadaan = vm.keadaanPopUp,
            labelLanjut = labelLanjut(berikut),
            onTandai = vm::tandai,
            onLanjut = {
                vm.tutupPopUp()
                if (berikut != null) onBukaModul(berikut.id) else onKeKuis()
            },
            onTutup = vm::tutupPopUp,
        )
    }
}

private fun labelLanjut(berikut: Modul?): String =
    if (berikut != null) "Lanjut ke Materi ${berikut.id}" else "Kerjakan kuis"

@Composable
fun MaterialDetailKonten(
    modul: Modul,
    selesai: Boolean?,
    gulir: ScrollState,
    onKembali: () -> Unit,
    onTandai: () -> Unit,
    onLanjut: () -> Unit,
    labelLanjut: String,
    modifier: Modifier = Modifier,
    tampilkanStatus: Boolean = true,
) {
    PAKARBackground(modifier) {
        Column(Modifier.fillMaxSize()) {
            PAKARTopBar(
                title = if (gulir.tergulirLebihDari(400)) modul.judul else "Materi ${modul.id}",
                onBack = onKembali,
                terguling = gulir.tergulirLebihDari(),
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(gulir)
                    .navigationBarsPadding()
                    .padding(horizontal = PAKARDimens.TepiLayar)
                    .padding(top = 8.dp, bottom = PAKARDimens.AntarBagian),
                verticalArrangement = Arrangement.spacedBy(PAKARDimens.AntarBagian),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    IllustrationCard(
                        imageRes = modul.ilustrasi,
                        contentDescription = modul.keteranganIlustrasi,
                        modifier = Modifier.munculBerurutan(0),
                    )
                    Text(
                        text = modul.judul,
                        modifier = Modifier
                            .munculBerurutan(1)
                            .semantics { heading() },
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    if (tampilkanStatus) StatusModul(selesai, Modifier.munculBerurutan(1))
                }
                modul.bagian.forEachIndexed { i, bagian ->
                    BagianMateri(bagian, Modifier.munculBerurutan(2 + i))
                }
                AkhirMateri(selesai = selesai == true, onTandai = onTandai, onLanjut = onLanjut, labelLanjut = labelLanjut)
            }
        }
    }
}

/** Penutup materi: tombol untuk membuka pop-up, atau lanjut bila sudah selesai. */
@Composable
private fun AkhirMateri(selesai: Boolean, onTandai: () -> Unit, onLanjut: () -> Unit, labelLanjut: String) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Pemisah()
        Spacer(Modifier.height(4.dp))
        Text("Akhir materi", style = MaterialTheme.typography.labelMedium, color = AbuHangat)
        if (selesai) {
            StatusModul(true)
            PAKARButton(text = labelLanjut, onClick = onLanjut)
        } else {
            PAKARButton(text = "Tandai materi selesai", onClick = onTandai, getar = true)
            PAKARSecondaryButton(text = labelLanjut, onClick = onLanjut)
        }
    }
}
