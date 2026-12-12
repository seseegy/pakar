package id.snr.pakar.ui.screens.quiz

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.snr.pakar.data.repository.GalatAkun
import id.snr.pakar.data.repository.HasilKuis
import id.snr.pakar.data.repository.LearningRepository
import id.snr.pakar.ui.components.tergulirLebihDari
import id.snr.pakar.ui.components.BannerGalat
import id.snr.pakar.ui.components.ChipKategori
import id.snr.pakar.ui.components.KeadaanKosong
import id.snr.pakar.ui.components.PAKARBackground
import id.snr.pakar.ui.components.PAKARButton
import id.snr.pakar.ui.components.PAKARSecondaryButton
import id.snr.pakar.ui.components.PAKARTopBar
import id.snr.pakar.ui.components.SectionCard
import id.snr.pakar.ui.components.kilauMemuat
import id.snr.pakar.ui.components.munculBerurutan
import id.snr.pakar.ui.screens.pakarViewModel
import id.snr.pakar.ui.theme.AbuHangat
import id.snr.pakar.ui.theme.AngkaTabular
import id.snr.pakar.ui.theme.Anggur
import id.snr.pakar.ui.theme.PAKARDimens
import id.snr.pakar.ui.theme.PAKARShape
import id.snr.pakar.util.Formatters
import kotlinx.coroutines.launch

/** Keadaan layar Riwayat Kuis (plan.md 4.7). */
sealed interface KeadaanRiwayat {
    data object Memuat : KeadaanRiwayat
    data class Galat(val pesan: String) : KeadaanRiwayat
    data class Ada(val daftar: List<HasilKuis>) : KeadaanRiwayat
}

class RiwayatKuisViewModel(private val repo: LearningRepository) : ViewModel() {
    var keadaan by mutableStateOf<KeadaanRiwayat>(KeadaanRiwayat.Memuat)
        private set

    init { muat() }

    fun muat() {
        keadaan = KeadaanRiwayat.Memuat
        viewModelScope.launch {
            keadaan = repo.riwayatKuis().fold(
                onSuccess = { KeadaanRiwayat.Ada(it) },
                onFailure = { KeadaanRiwayat.Galat((it as? GalatAkun)?.pesan ?: GalatAkun.Server().pesan) },
            )
        }
    }
}

/** Riwayat Kuis (plan.md 4.6): daftar pengerjaan dengan tanggal, skor, kategori. */
@Composable
fun QuizHistoryScreen(onKembali: () -> Unit, onKerjakan: () -> Unit) {
    val vm = pakarViewModel { RiwayatKuisViewModel(it.learningRepository) }
    QuizHistoryKonten(keadaan = vm.keadaan, onKembali = onKembali, onCobaLagi = vm::muat, onKerjakan = onKerjakan)
}

@Composable
fun QuizHistoryKonten(
    keadaan: KeadaanRiwayat,
    onKembali: () -> Unit,
    onCobaLagi: () -> Unit,
    onKerjakan: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val gulir = rememberScrollState()
    PAKARBackground(modifier) {
        Column(Modifier.fillMaxSize()) {
            PAKARTopBar(title = "Riwayat kuis", onBack = onKembali, terguling = gulir.tergulirLebihDari())
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(gulir)
                    .navigationBarsPadding()
                    .padding(horizontal = PAKARDimens.TepiLayar)
                    .padding(top = 8.dp, bottom = PAKARDimens.AntarBagian),
                verticalArrangement = Arrangement.spacedBy(PAKARDimens.AntarKartu),
            ) {
                when (keadaan) {
                    KeadaanRiwayat.Memuat -> repeat(3) { KartuMemuat() }
                    is KeadaanRiwayat.Galat -> {
                        BannerGalat(keadaan.pesan)
                        PAKARSecondaryButton(text = "Coba lagi", onClick = onCobaLagi)
                    }
                    is KeadaanRiwayat.Ada -> if (keadaan.daftar.isEmpty()) {
                        KeadaanKosong(
                            ikon = Icons.Rounded.Quiz,
                            judul = "Belum ada riwayat",
                            keterangan = "Setelah membaca keempat modul, kerjakan kuis 14 pernyataan. Hasilnya akan tampil di sini.",
                            aksi = { PAKARButton(text = "Kerjakan kuis", onClick = onKerjakan) },
                        )
                    } else {
                        Text(
                            text = "${keadaan.daftar.size} kali pengerjaan. Kamu boleh mengerjakan kuis berulang kali.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = AbuHangat,
                            modifier = Modifier.munculBerurutan(0),
                        )
                        keadaan.daftar.forEachIndexed { i, hasil ->
                            KartuRiwayat(
                                hasil = hasil,
                                ke = keadaan.daftar.size - i,
                                modifier = Modifier.munculBerurutan(i + 1),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KartuRiwayat(hasil: HasilKuis, ke: Int, modifier: Modifier = Modifier) {
    val tanggal = hasil.selesaiPada?.let(Formatters::tanggalJam) ?: "Waktu tidak diketahui"
    SectionCard(
        modifier = modifier.semantics(mergeDescendants = true) {
            contentDescription = "Pengerjaan ke-$ke, $tanggal, skor ${hasil.nilai.skor} persen, kategori ${hasil.nilai.kategori.label}"
        },
        overline = if (ke == 1) "Pengerjaan pertama" else "Pengerjaan ke-$ke",
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(tanggal, style = MaterialTheme.typography.titleMedium)
                Text(
                    "${hasil.nilai.benar} dari 14 jawaban benar",
                    style = MaterialTheme.typography.bodyMedium,
                    color = AbuHangat,
                )
                ChipKategori(hasil.nilai.kategori)
            }
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    "${hasil.nilai.skor}",
                    style = MaterialTheme.typography.headlineLarge.merge(AngkaTabular),
                    color = Anggur,
                )
                Text("%", style = MaterialTheme.typography.titleMedium, color = Anggur, modifier = Modifier.padding(bottom = 6.dp))
            }
        }
    }
}

@Composable
private fun KartuMemuat() {
    SectionCard {
        Box(Modifier.width(110.dp).height(14.dp).clip(PAKARShape.Chip).kilauMemuat())
        Box(Modifier.fillMaxWidth(0.7f).height(20.dp).clip(PAKARShape.Chip).kilauMemuat())
        Box(Modifier.width(80.dp).height(26.dp).clip(PAKARShape.Chip).kilauMemuat())
    }
}
