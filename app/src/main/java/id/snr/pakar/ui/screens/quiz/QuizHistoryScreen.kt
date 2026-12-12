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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.snr.pakar.data.repository.AuthRepository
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
import id.snr.pakar.ui.components.PAKARTextButton
import id.snr.pakar.ui.components.SectionCard
import id.snr.pakar.ui.components.kilauMemuat
import id.snr.pakar.ui.components.munculBerurutan
import id.snr.pakar.ui.screens.pakarViewModel
import id.snr.pakar.util.LaporanKuis
import id.snr.pakar.util.PdfExporter
import id.snr.pakar.ui.theme.AbuHangat
import id.snr.pakar.ui.theme.AngkaTabular
import id.snr.pakar.ui.theme.Anggur
import id.snr.pakar.ui.theme.PAKARDimens
import id.snr.pakar.ui.theme.PAKARShape
import id.snr.pakar.util.Formatters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/** Keadaan layar Riwayat Kuis (plan.md 4.7). */
sealed interface KeadaanRiwayat {
    data object Memuat : KeadaanRiwayat
    data class Galat(val pesan: String) : KeadaanRiwayat
    data class Ada(val daftar: List<HasilKuis>) : KeadaanRiwayat
}

class RiwayatKuisViewModel(
    private val repo: LearningRepository,
    private val auth: AuthRepository,
    private val konteks: android.content.Context,
) : ViewModel() {
    var keadaan by mutableStateOf<KeadaanRiwayat>(KeadaanRiwayat.Memuat)
        private set
    var mengeksporId by mutableStateOf<String?>(null)
        private set
    var pesan by mutableStateOf<String?>(null)
        private set
    var galatEkspor by mutableStateOf<String?>(null)
        private set
    var berkasSiap by mutableStateOf<File?>(null)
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

    fun ekspor(hasil: HasilKuis) {
        if (mengeksporId != null) return
        mengeksporId = hasil.id
        pesan = null
        galatEkspor = null
        viewModelScope.launch {
            val sesi = auth.sesi.first()
            val laporan = LaporanKuis(
                nama = sesi?.fullName ?: "Pasien PAKAR",
                email = sesi?.email,
                diekspor = System.currentTimeMillis(),
                hasil = listOf(hasil),
            )
            val nama = "PAKAR_Hasil_Kuis_${hasil.id.take(8)}.pdf"
            val berkas = PdfExporter.berkasEkspor(konteks, nama)
            runCatching {
                withContext(Dispatchers.IO) {
                    PdfExporter.tulis(konteks, laporan, berkas)
                    berkas
                }
            }.fold(
                onSuccess = {
                    PdfExporter.simpanKeUnduhan(konteks, berkas, nama).fold(
                        onSuccess = { pesan = it },
                        onFailure = { berkasSiap = berkas },
                    )
                },
                onFailure = { galatEkspor = "PDF belum bisa dibuat. Coba lagi." },
            )
            mengeksporId = null
        }
    }

    fun sudahDibagikan() { berkasSiap = null }
}

/** Riwayat Kuis (plan.md 4.6): daftar pengerjaan dengan tanggal, skor, kategori. */
@Composable
fun QuizHistoryScreen(onKembali: () -> Unit, onKerjakan: () -> Unit) {
    val konteks = LocalContext.current
    val vm = pakarViewModel {
        RiwayatKuisViewModel(it.learningRepository, it.authRepository, konteks.applicationContext)
    }
    LaunchedEffect(vm.berkasSiap) {
        vm.berkasSiap?.let {
            runCatching { PdfExporter.bagikan(konteks, it) }
            vm.sudahDibagikan()
        }
    }
    QuizHistoryKonten(
        keadaan = vm.keadaan,
        onKembali = onKembali,
        onCobaLagi = vm::muat,
        onKerjakan = onKerjakan,
        onUnduh = vm::ekspor,
        mengeksporId = vm.mengeksporId,
        pesan = vm.pesan,
        galatEkspor = vm.galatEkspor,
    )
}

@Composable
fun QuizHistoryKonten(
    keadaan: KeadaanRiwayat,
    onKembali: () -> Unit,
    onCobaLagi: () -> Unit,
    onKerjakan: () -> Unit,
    modifier: Modifier = Modifier,
    onUnduh: (HasilKuis) -> Unit = {},
    mengeksporId: String? = null,
    pesan: String? = null,
    galatEkspor: String? = null,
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
                pesan?.let { id.snr.pakar.ui.components.InfoNote(text = it) }
                BannerGalat(galatEkspor)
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
                                onUnduh = { onUnduh(hasil) },
                                memuat = mengeksporId == hasil.id,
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
private fun KartuRiwayat(
    hasil: HasilKuis,
    ke: Int,
    modifier: Modifier = Modifier,
    onUnduh: () -> Unit = {},
    memuat: Boolean = false,
) {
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
                PAKARTextButton(text = if (memuat) "Menyiapkan PDF…" else "Unduh PDF", onClick = onUnduh)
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
