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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.snr.pakar.AppContainer
import id.snr.pakar.data.repository.GalatAkun
import id.snr.pakar.data.repository.HasilKuis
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
import id.snr.pakar.util.PdfExporter
import java.io.File
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** Keadaan layar Riwayat Kuis (plan.md 4.7). */
sealed interface KeadaanRiwayat {
    data object Memuat : KeadaanRiwayat
    data class Galat(val pesan: String) : KeadaanRiwayat
    data class Ada(val daftar: List<HasilKuis>) : KeadaanRiwayat
}

class RiwayatKuisViewModel(private val c: AppContainer) : ViewModel() {
    var keadaan by mutableStateOf<KeadaanRiwayat>(KeadaanRiwayat.Memuat)
        private set

    /** Id pengerjaan yang PDF-nya sedang dibuat; null bila tidak ada. */
    var mengeksporId by mutableStateOf<String?>(null)
        private set
    var galatEkspor by mutableStateOf<String?>(null)
        private set
    var statusPdf by mutableStateOf<String?>(null)
        private set

    /** Berkas PDF terakhir yang dibuat, siap dibuka/dibagikan. */
    var berkasPdf by mutableStateOf<File?>(null)
        private set

    init { muat() }

    fun muat() {
        keadaan = KeadaanRiwayat.Memuat
        viewModelScope.launch {
            keadaan = c.learningRepository.riwayatKuis().fold(
                onSuccess = { KeadaanRiwayat.Ada(it) },
                onFailure = { KeadaanRiwayat.Galat((it as? GalatAkun)?.pesan ?: GalatAkun.Server().pesan) },
            )
        }
    }

    /** Unduh ulang PDF satu pengerjaan (revisi R5), tersimpan ke Unduhan/PAKAR. */
    fun unduhPdf(hasil: HasilKuis, ke: Int) {
        if (mengeksporId != null) return
        mengeksporId = hasil.id
        galatEkspor = null
        viewModelScope.launch {
            val s = c.authRepository.sesi.first()
            unduhPdfHasil(c.konteks, s?.fullName ?: "Pasien PAKAR", s?.email, hasil, ke)
                .onSuccess { unduhan ->
                    berkasPdf = unduhan.berkas
                    statusPdf = unduhan.lokasi?.let { "PDF tersimpan di $it" }
                    if (unduhan.lokasi == null) {
                        runCatching { PdfExporter.bagikan(c.konteks, unduhan.berkas) }
                    }
                }
                .onFailure { galatEkspor = "PDF belum bisa dibuat. Coba lagi." }
            mengeksporId = null
        }
    }
}

/** Riwayat Kuis (plan.md 4.6): daftar pengerjaan dengan tanggal, skor, kategori. */
@Composable
fun QuizHistoryScreen(onKembali: () -> Unit, onKerjakan: () -> Unit) {
    val vm = pakarViewModel { RiwayatKuisViewModel(it) }
    val konteks = LocalContext.current
    QuizHistoryKonten(
        keadaan = vm.keadaan,
        onKembali = onKembali,
        onCobaLagi = vm::muat,
        onKerjakan = onKerjakan,
        onUnduhPdf = vm::unduhPdf,
        mengeksporId = vm.mengeksporId,
        galatEkspor = vm.galatEkspor,
        statusPdf = vm.statusPdf,
        onBukaPdf = vm.berkasPdf?.let { berkas -> { runCatching { PdfExporter.buka(konteks, berkas) }; Unit } },
        onBagikanPdf = vm.berkasPdf?.let { berkas -> { runCatching { PdfExporter.bagikan(konteks, berkas) }; Unit } },
    )
}

@Composable
fun QuizHistoryKonten(
    keadaan: KeadaanRiwayat,
    onKembali: () -> Unit,
    onCobaLagi: () -> Unit,
    onKerjakan: () -> Unit,
    modifier: Modifier = Modifier,
    onUnduhPdf: (HasilKuis, Int) -> Unit = { _, _ -> },
    mengeksporId: String? = null,
    galatEkspor: String? = null,
    statusPdf: String? = null,
    onBukaPdf: (() -> Unit)? = null,
    onBagikanPdf: (() -> Unit)? = null,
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
                            text = "${keadaan.daftar.size} kali pengerjaan. Skor pengerjaan pertama yang dipakai untuk analisis. " +
                                "Kamu boleh mengerjakan kuis berulang kali dan mengunduh PDF tiap pengerjaan.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = AbuHangat,
                            modifier = Modifier.munculBerurutan(0),
                        )
                        BannerGalat(galatEkspor)
                        if (statusPdf != null) {
                            Text(statusPdf, style = MaterialTheme.typography.bodyMedium, color = AbuHangat)
                            if (onBukaPdf != null) {
                                PAKARSecondaryButton(text = "Buka PDF", onClick = onBukaPdf)
                            }
                            if (onBagikanPdf != null) {
                                PAKARSecondaryButton(text = "Bagikan PDF", onClick = onBagikanPdf)
                            }
                        }
                        keadaan.daftar.forEachIndexed { i, hasil ->
                            KartuRiwayat(
                                hasil = hasil,
                                ke = keadaan.daftar.size - i,
                                mengekspor = mengeksporId == hasil.id,
                                onUnduhPdf = { onUnduhPdf(hasil, keadaan.daftar.size - i) },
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
    mengekspor: Boolean = false,
    onUnduhPdf: () -> Unit = {},
) {
    val tanggal = hasil.selesaiPada?.let(Formatters::tanggalJam) ?: "Waktu tidak diketahui"
    SectionCard(
        modifier = modifier,
        overline = if (ke == 1) "Pengerjaan pertama · untuk analisis" else "Pengerjaan ke-$ke",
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
        PAKARSecondaryButton(
            text = if (mengekspor) "Membuat PDF…" else "Unduh PDF pengerjaan ini",
            onClick = onUnduhPdf,
            enabled = !mengekspor,
        )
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
