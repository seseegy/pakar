package id.snr.pakar.ui.screens.learn

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.HourglassEmpty
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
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
import id.snr.pakar.domain.idBagian
import id.snr.pakar.ui.components.BannerGalat
import id.snr.pakar.ui.components.BilahProgres
import id.snr.pakar.ui.components.ChipStatus
import id.snr.pakar.ui.components.IllustrationCard
import id.snr.pakar.ui.components.InfoNote
import id.snr.pakar.ui.components.PAKARBackground
import id.snr.pakar.ui.components.PAKARButton
import id.snr.pakar.ui.components.PAKARSecondaryButton
import id.snr.pakar.ui.components.PAKARTopBar
import id.snr.pakar.ui.components.SectionCard
import id.snr.pakar.ui.components.munculBerurutan
import id.snr.pakar.ui.components.tergulirLebihDari
import id.snr.pakar.ui.screens.pakarViewModel
import id.snr.pakar.ui.theme.AbuHangat
import id.snr.pakar.ui.theme.Beige
import id.snr.pakar.ui.theme.CokelatTua
import id.snr.pakar.ui.theme.HijauDaun
import id.snr.pakar.ui.theme.KremHangat
import id.snr.pakar.ui.theme.LatarBenar
import id.snr.pakar.ui.theme.PAKARDimens
import id.snr.pakar.util.Formatters
import kotlinx.coroutines.launch

class MaterialOverviewViewModel(private val modul: Modul, private val repo: LearningRepository) : ViewModel() {
    val bagian = repo.bagian
    val selesai = repo.selesai
    var galat by mutableStateOf<String?>(null)
        private set

    init {
        if (repo.bagian.value == null) muat()
    }

    fun muat() {
        galat = null
        viewModelScope.launch {
            repo.muat().onFailure { galat = (it as? GalatAkun)?.pesan ?: GalatAkun.Server().pesan }
        }
    }

    /** Indeks bagian pertama yang belum selesai; 0 bila semua sudah selesai. */
    fun bagianBerikut(): Int {
        val peta = bagian.value.orEmpty()
        return modul.bagian.indices.firstOrNull { peta[modul.idBagian(it)]?.selesaiPada == null } ?: 0
    }
}

/** Gambaran satu modul: ringkasan, progres bagian, dan daftar bagian. */
@Composable
fun MaterialOverviewScreen(
    modulId: Int,
    onKembali: () -> Unit,
    onBukaBagian: (Int) -> Unit,
) {
    val modul = Materi.modul(modulId) ?: Materi.semua.first()
    val vm = pakarViewModel { MaterialOverviewViewModel(modul, it.learningRepository) }
    val bagian by vm.bagian.collectAsStateWithLifecycle()
    val selesai by vm.selesai.collectAsStateWithLifecycle()

    MaterialOverviewKonten(
        modul = modul,
        bagian = bagian,
        modulSelesai = selesai?.contains(modul.id) == true,
        galat = vm.galat,
        onCobaLagi = vm::muat,
        onKembali = onKembali,
        onBukaBagian = onBukaBagian,
        indeksLanjut = vm.bagianBerikut(),
    )
}

@Composable
fun MaterialOverviewKonten(
    modul: Modul,
    bagian: Map<String, id.snr.pakar.data.repository.ProgresBagian>?,
    modulSelesai: Boolean,
    galat: String?,
    onCobaLagi: () -> Unit,
    onKembali: () -> Unit,
    onBukaBagian: (Int) -> Unit,
    modifier: Modifier = Modifier,
    indeksLanjut: Int = 0,
) {
    val gulir = rememberScrollState()
    val total = modul.bagian.size
    val jumlahSelesai = modul.bagian.indices.count { bagian?.get(modul.idBagian(it))?.selesaiPada != null }
    PAKARBackground(modifier) {
        Column(Modifier.fillMaxSize()) {
            PAKARTopBar(title = "Materi ${modul.id}", onBack = onKembali, terguling = gulir.tergulirLebihDari())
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
                    Text(modul.ringkasan, style = MaterialTheme.typography.bodyLarge, color = CokelatTua)
                }
                SectionCard(overline = "Progres modul", modifier = Modifier.munculBerurutan(2)) {
                    Text(
                        text = "$jumlahSelesai dari $total bagian selesai",
                        style = MaterialTheme.typography.titleMedium,
                        color = CokelatTua,
                    )
                    Spacer(Modifier.height(6.dp))
                    BilahProgres(nilai = jumlahSelesai / total.toFloat())
                    Text(
                        text = when {
                            modulSelesai -> "Seluruh bagian modul ini sudah selesai dibaca."
                            jumlahSelesai == 0 -> "Mulai dari bagian pertama. Kamu boleh membacanya berulang kali."
                            else -> "Lanjutkan bagian yang belum selesai."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = AbuHangat,
                    )
                }
                if (galat != null) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        BannerGalat(galat)
                        PAKARSecondaryButton(text = "Coba lagi", onClick = onCobaLagi)
                    }
                }
                PAKARButton(
                    text = when {
                        jumlahSelesai == 0 -> "Mulai Membaca"
                        modulSelesai -> "Baca Lagi"
                        else -> "Lanjut Membaca"
                    },
                    onClick = { onBukaBagian(indeksLanjut) },
                    modifier = Modifier.munculBerurutan(3),
                    getar = true,
                )
                Text(
                    text = "Daftar bagian",
                    modifier = Modifier
                        .munculBerurutan(4)
                        .semantics { heading() },
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                modul.bagian.forEachIndexed { i, b ->
                    val progres = bagian?.get(modul.idBagian(i))
                    val selesaiBagian = progres?.selesaiPada != null
                    val sudahDibaca = progres?.terakhirDibaca != null
                    SectionCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .munculBerurutan(5),
                        onClick = { onBukaBagian(i) },
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            LencanaNomor(i + 1)
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text(
                                    text = "Bagian ${i + 1} dari $total",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = AbuHangat,
                                )
                                Text(
                                    text = b.judul ?: "Pengantar",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = CokelatTua,
                                )
                                b.ringkasan?.let {
                                    Text(
                                        text = it,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = AbuHangat,
                                    )
                                }
                                when {
                                    selesaiBagian -> ChipStatus(
                                        "Selesai dibaca",
                                        warnaTitik = HijauDaun,
                                        latar = LatarBenar,
                                    )
                                    sudahDibaca -> ChipStatus(
                                        "Sudah dibaca",
                                        warnaTitik = Beige,
                                        latar = KremHangat,
                                    )
                                    else -> ChipStatus("Belum dibaca", warnaTitik = Beige, latar = KremHangat)
                                }
                                progres?.terakhirDibaca?.let {
                                    Text(
                                        text = "Terakhir dibaca ${Formatters.tanggalJam(it)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = AbuHangat,
                                    )
                                }
                            }
                            IconTanda(selesaiBagian)
                        }
                    }
                }
                InfoNote(
                    text = "Progres dihitung per bagian. Setelah menekan \"Selesai\" pada bagian terakhir, " +
                        "modul ini ditandai selesai.",
                )
            }
        }
    }
}

@Composable
private fun IconTanda(selesai: Boolean) {
    androidx.compose.material3.Icon(
        imageVector = if (selesai) Icons.Rounded.TaskAlt else Icons.Rounded.HourglassEmpty,
        contentDescription = null,
        tint = if (selesai) HijauDaun else AbuHangat,
    )
}
