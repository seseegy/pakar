package id.snr.pakar.ui.screens.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LocalContentColor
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.snr.pakar.data.repository.GalatAkun
import id.snr.pakar.data.repository.LearningRepository
import id.snr.pakar.domain.HitungProgres
import id.snr.pakar.domain.RingkasanProgres
import id.snr.pakar.ui.components.BannerGalat
import id.snr.pakar.ui.components.BilahProgres
import id.snr.pakar.ui.components.ChipStatus
import id.snr.pakar.ui.components.HeroCard
import id.snr.pakar.ui.components.InfoNote
import id.snr.pakar.ui.components.PAKARBackground
import id.snr.pakar.ui.components.PAKARSecondaryButton
import id.snr.pakar.ui.components.PAKARTopBar
import id.snr.pakar.ui.components.ProgressRing
import id.snr.pakar.ui.components.SectionCard
import id.snr.pakar.ui.components.kilauMemuat
import id.snr.pakar.ui.components.munculBerurutan
import id.snr.pakar.ui.components.tergulirLebihDari
import id.snr.pakar.ui.theme.AbuHangat
import id.snr.pakar.ui.theme.Anggur
import id.snr.pakar.ui.theme.AngkaTabular
import id.snr.pakar.ui.theme.Beige
import id.snr.pakar.ui.theme.CokelatTua
import id.snr.pakar.ui.theme.HijauDaun
import id.snr.pakar.ui.theme.KremHangat
import id.snr.pakar.ui.theme.MerahMudaLembut
import id.snr.pakar.ui.theme.LatarBenar
import id.snr.pakar.ui.theme.PAKARDimens
import id.snr.pakar.ui.theme.PAKARShape
import id.snr.pakar.ui.theme.Putih
import id.snr.pakar.ui.screens.pakarViewModel
import id.snr.pakar.util.Formatters
import kotlinx.coroutines.async
import kotlinx.coroutines.launch

/** Keadaan layar Progress. */
sealed interface KeadaanProgres {
    data object Memuat : KeadaanProgres
    data class Galat(val pesan: String) : KeadaanProgres
    data class Ada(val ringkasan: RingkasanProgres) : KeadaanProgres
}

class ProgressViewModel(private val repo: LearningRepository) : ViewModel() {
    var keadaan by mutableStateOf<KeadaanProgres>(KeadaanProgres.Memuat)
        private set

    init { muat() }

    fun muat() {
        keadaan = KeadaanProgres.Memuat
        viewModelScope.launch {
            val modul = async { repo.muatRinci() }
            val kuis = async { repo.riwayatKuis() }
            val m = modul.await()
            val k = kuis.await()
            val galat = m.exceptionOrNull() ?: k.exceptionOrNull()
            keadaan = if (galat != null) {
                KeadaanProgres.Galat((galat as? GalatAkun)?.pesan ?: GalatAkun.Server().pesan)
            } else {
                val waktuBagian = m.getOrThrow()
                val riwayat = k.getOrThrow()
                KeadaanProgres.Ada(
                    HitungProgres.hitung(
                        bagianSelesai = waktuBagian.keys,
                        kuisDikerjakan = riwayat.isNotEmpty(),
                        waktuSelesaiBagian = waktuBagian,
                        kuisTerakhir = riwayat.mapNotNull { it.selesaiPada }.maxOrNull(),
                    ),
                )
            }
        }
    }
}

/** Progress (plan.md 4.6 dan 5.1): persentase keseluruhan, jumlah selesai dari 5, tiap bagian. */
@Composable
fun ProgressScreen(onKembali: () -> Unit) {
    val vm = pakarViewModel { ProgressViewModel(it.learningRepository) }
    ProgressKonten(keadaan = vm.keadaan, onKembali = onKembali, onCobaLagi = vm::muat)
}

@Composable
fun ProgressKonten(
    keadaan: KeadaanProgres,
    onKembali: () -> Unit,
    onCobaLagi: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val gulir = rememberScrollState()
    PAKARBackground(modifier) {
        Column(Modifier.fillMaxSize()) {
            PAKARTopBar(title = "Progress belajar", onBack = onKembali, terguling = gulir.tergulirLebihDari())
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(gulir)
                    .navigationBarsPadding()
                    .padding(horizontal = PAKARDimens.TepiLayar)
                    .padding(top = 8.dp, bottom = PAKARDimens.AntarBagian),
                verticalArrangement = Arrangement.spacedBy(PAKARDimens.AntarKartu + 4.dp),
            ) {
                when (keadaan) {
                    KeadaanProgres.Memuat -> {
                        Box(Modifier.fillMaxWidth().height(250.dp).clip(PAKARShape.Hero).kilauMemuat())
                        repeat(5) { Box(Modifier.fillMaxWidth().height(64.dp).clip(PAKARShape.Kartu).kilauMemuat()) }
                    }
                    is KeadaanProgres.Galat -> {
                        BannerGalat(keadaan.pesan)
                        PAKARSecondaryButton(text = "Coba lagi", onClick = onCobaLagi)
                    }
                    is KeadaanProgres.Ada -> IsiProgres(keadaan.ringkasan)
                }
            }
        }
    }
}

@Composable
private fun IsiProgres(r: RingkasanProgres) {
    HeroCard(Modifier.munculBerurutan(0)) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                "PERSENTASE MATERI YANG SUDAH DIPELAJARI",
                style = MaterialTheme.typography.labelMedium,
                color = LocalContentColor.current.copy(alpha = 0.85f),
                textAlign = TextAlign.Center,
            )
            ProgressRing(
                nilai = r.persen / 100f,
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .semantics { contentDescription = "Progres ${r.persen} persen" },
                ukuran = 150.dp,
                warnaJalur = Putih.copy(alpha = 0.22f),
                warnaBusur = listOf(Putih, Putih),
            ) {
                Text("${r.persen}%", style = MaterialTheme.typography.headlineLarge.merge(AngkaTabular), color = Putih)
            }
            Text(
                "${r.jumlahSelesai} dari ${r.jumlahBagian} sudah selesai",
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
    SectionCard(title = "Tiap bagian", modifier = Modifier.munculBerurutan(1)) {
        r.bagian.forEach { b ->
            Column(
                modifier = Modifier
                    .padding(vertical = 6.dp)
                    .semantics(mergeDescendants = true) {
                        contentDescription = "${b.judul}, ${b.persen} persen, ${keteranganBagian(b)}"
                    },
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(b.judul, style = MaterialTheme.typography.titleMedium, color = CokelatTua, modifier = Modifier.weight(1f))
                    Text("${b.persen}%", style = MaterialTheme.typography.titleMedium.merge(AngkaTabular), color = CokelatTua)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    BilahProgres(nilai = b.persen / 100f, modifier = Modifier.weight(1f), tinggi = 8.dp)
                    if (b.selesai) {
                        ChipStatus("Selesai", warnaTitik = HijauDaun, latar = LatarBenar)
                    } else if (b.jumlahSelesai > 0) {
                        ChipStatus("Sedang dibaca", warnaTitik = Anggur, latar = MerahMudaLembut)
                    } else {
                        ChipStatus("Belum", warnaTitik = Beige, latar = KremHangat)
                    }
                }
                Text(
                    keteranganBagian(b),
                    style = MaterialTheme.typography.bodyMedium,
                    color = AbuHangat,
                )
            }
        }
    }
    InfoNote(
        text = "Persentase tiap materi dari bagian yang kamu selesaikan dengan tombol \"Selesai & Lanjut\". " +
            "Tanggal terakhir dibaca adalah waktu bagian terakhir yang kamu selesaikan. " +
            "Kuis dihitung selesai setelah dikerjakan sekali; PDF tiap pengerjaan bisa diunduh ulang di Riwayat kuis.",
        modifier = Modifier.munculBerurutan(2),
    )
}

/** Keterangan status satu baris riwayat pembelajaran (revisi R5). */
private fun keteranganBagian(b: id.snr.pakar.domain.BagianProgres): String {
    val tanggal = b.terakhirDibaca?.let(Formatters::tanggalJam)
    return if (b.judul == HitungProgres.JUDUL_KUIS) {
        when {
            !b.selesai -> "Belum dikerjakan"
            tanggal != null -> "Sudah dikerjakan · terakhir $tanggal"
            else -> "Sudah dikerjakan"
        }
    } else {
        when {
            b.selesai && tanggal != null -> "Selesai dibaca · ${b.jumlahSelesai} dari ${b.jumlahTotal} bagian · $tanggal"
            b.selesai -> "Selesai dibaca · ${b.jumlahSelesai} dari ${b.jumlahTotal} bagian"
            b.jumlahSelesai > 0 && tanggal != null ->
                "${b.jumlahSelesai} dari ${b.jumlahTotal} bagian · terakhir dibaca $tanggal"
            b.jumlahSelesai > 0 -> "${b.jumlahSelesai} dari ${b.jumlahTotal} bagian selesai"
            else -> "Belum dibaca · ${b.jumlahTotal} bagian"
        }
    }
}
