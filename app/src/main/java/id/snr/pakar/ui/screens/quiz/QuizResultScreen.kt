package id.snr.pakar.ui.screens.quiz

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import id.snr.pakar.AppContainer
import id.snr.pakar.data.repository.HasilKuis
import id.snr.pakar.ui.components.BannerGalat
import id.snr.pakar.util.PdfExporter
import java.io.File
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import id.snr.pakar.domain.BankSoal
import id.snr.pakar.domain.Kategori
import id.snr.pakar.ui.components.tergulirLebihDari
import id.snr.pakar.ui.components.ChipKategori
import id.snr.pakar.ui.components.HeroCard
import id.snr.pakar.ui.components.InfoNote
import id.snr.pakar.ui.components.KeadaanKosong
import id.snr.pakar.ui.components.PAKARBackground
import id.snr.pakar.ui.components.PAKARButton
import id.snr.pakar.ui.components.PAKARSecondaryButton
import id.snr.pakar.ui.components.PAKARTopBar
import id.snr.pakar.ui.components.ProgressRing
import id.snr.pakar.ui.components.SectionCard
import id.snr.pakar.ui.components.munculBerurutan
import id.snr.pakar.ui.screens.pakarViewModel
import id.snr.pakar.ui.theme.AbuHangat
import id.snr.pakar.ui.theme.AngkaTabular
import id.snr.pakar.ui.theme.Anggur
import id.snr.pakar.ui.theme.CokelatTua
import id.snr.pakar.ui.theme.GradasiAnggur
import id.snr.pakar.ui.theme.LocalKurangiGerak
import id.snr.pakar.ui.theme.MerahMudaLembut
import id.snr.pakar.ui.theme.PAKARDimens
import id.snr.pakar.ui.theme.PAKARMotion
import id.snr.pakar.ui.theme.Putih

class HasilKuisViewModel(private val c: AppContainer) : ViewModel() {
    val hasil = c.learningRepository.hasilTerakhir
    var mengekspor by mutableStateOf(false)
        private set
    var galatEkspor by mutableStateOf<String?>(null)
        private set

    /** Status unduhan PDF, misalnya lokasi tersimpan di Unduhan/PAKAR. */
    var statusPdf by mutableStateOf<String?>(null)
        private set

    /** Berkas PDF hasil ini yang sudah dibuat, siap dibuka/dibagikan. */
    var berkasPdf by mutableStateOf<File?>(null)
        private set

    /**
     * Unduh PDF hasil pengerjaan ini (revisi R5): PDF dua halaman berisi
     * tabel pernyataan/jawaban/kunci/nilai, tersimpan ke Unduhan/PAKAR di
     * Android 10+. Di Android lama share sheet dibuka untuk menyimpan.
     */
    fun unduhPdf() {
        val h = hasil.value ?: return
        if (mengekspor) return
        mengekspor = true
        galatEkspor = null
        viewModelScope.launch {
            val s = c.authRepository.sesi.first()
            unduhPdfHasil(c.konteks, s?.fullName ?: "Pasien PAKAR", s?.email, h, ke = null)
                .onSuccess { unduhan ->
                    berkasPdf = unduhan.berkas
                    statusPdf = unduhan.lokasi?.let { "PDF tersimpan di $it" }
                    if (unduhan.lokasi == null) {
                        // Android lama: bagikan agar bisa disimpan dari share sheet.
                        runCatching { PdfExporter.bagikan(c.konteks, unduhan.berkas) }
                    }
                }
                .onFailure { galatEkspor = "PDF belum bisa dibuat. Coba lagi." }
            mengekspor = false
        }
    }
}

/** Hasil Kuis (plan.md 4.6): jumlah benar, rumus skor, skor, kategori. */
@Composable
fun QuizResultScreen(
    onKembali: () -> Unit,
    onRiwayat: () -> Unit,
    onBeranda: () -> Unit,
    onLihatJawaban: () -> Unit = {},
    onUlangi: () -> Unit = {},
) {
    val vm = pakarViewModel { HasilKuisViewModel(it) }
    val hasil by vm.hasil.collectAsStateWithLifecycle()
    val konteks = LocalContext.current
    QuizResultKonten(
        hasil = hasil,
        onKembali = onKembali,
        onRiwayat = onRiwayat,
        onBeranda = onBeranda,
        onLihatJawaban = onLihatJawaban,
        onUlangi = onUlangi,
        onUnduhPdf = vm::unduhPdf,
        mengekspor = vm.mengekspor,
        galatEkspor = vm.galatEkspor,
        statusPdf = vm.statusPdf,
        onBukaPdf = vm.berkasPdf?.let { berkas -> { runCatching { PdfExporter.buka(konteks, berkas) }; Unit } },
        onBagikanPdf = vm.berkasPdf?.let { berkas -> { runCatching { PdfExporter.bagikan(konteks, berkas) }; Unit } },
    )
}

/** Nama kategori beserta rentangnya, sama dengan dokumen revisi. */
internal fun rentang(k: Kategori): String = when (k) {
    Kategori.BAIK -> "Baik (76–100%)"
    Kategori.CUKUP -> "Cukup (56–75%)"
    Kategori.KURANG -> "Kurang (<56%)"
}

@Composable
fun QuizResultKonten(
    hasil: HasilKuis?,
    onKembali: () -> Unit,
    onRiwayat: () -> Unit,
    onBeranda: () -> Unit,
    onLihatJawaban: () -> Unit = {},
    onUlangi: () -> Unit = {},
    onUnduhPdf: () -> Unit = {},
    mengekspor: Boolean = false,
    galatEkspor: String? = null,
    statusPdf: String? = null,
    onBukaPdf: (() -> Unit)? = null,
    onBagikanPdf: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val gulir = rememberScrollState()
    PAKARBackground(modifier) {
        Column(Modifier.fillMaxSize()) {
            PAKARTopBar(title = "Hasil kuis", onBack = onKembali, terguling = gulir.tergulirLebihDari())
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(gulir)
                    .navigationBarsPadding()
                    .padding(horizontal = PAKARDimens.TepiLayar)
                    .padding(top = 8.dp, bottom = PAKARDimens.AntarBagian),
                verticalArrangement = Arrangement.spacedBy(PAKARDimens.AntarKartu + 4.dp),
            ) {
                if (hasil == null) {
                    KeadaanKosong(
                        ikon = Icons.Rounded.History,
                        judul = "Hasil tidak tersedia",
                        keterangan = "Hasil kuismu tetap tersimpan. Buka riwayat kuis untuk melihatnya.",
                        aksi = { PAKARButton(text = "Lihat riwayat kuis", onClick = onRiwayat) },
                    )
                    return@Column
                }
                val n = hasil.nilai
                HeroCard(Modifier.munculBerurutan(0)) {
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "SKOR KAMU",
                            style = MaterialTheme.typography.labelMedium,
                            color = LocalContentColor.current.copy(alpha = 0.85f),
                        )
                        ProgressRing(
                            nilai = n.skor / 100f,
                            modifier = Modifier.padding(vertical = 12.dp),
                            ukuran = 168.dp,
                            warnaJalur = Putih.copy(alpha = 0.22f),
                            warnaBusur = listOf(Putih, Putih),
                        ) {
                            AngkaBerhitung(n.skor)
                        }
                        ChipKategori(n.kategori)
                    }
                }
                SectionCard(title = "Rincian", modifier = Modifier.munculBerurutan(1)) {
                    BarisRincian("Jumlah jawaban benar", "${n.benar}")
                    BarisRincian("Jumlah jawaban salah", "${n.salah}")
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp)
                            .background(MerahMudaLembut.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                            .padding(14.dp),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                "Skor = (jumlah jawaban benar ÷ ${BankSoal.JUMLAH}) × 100",
                                style = MaterialTheme.typography.bodyMedium,
                                color = CokelatTua,
                            )
                            Text(
                                "= (${n.benar} ÷ ${BankSoal.JUMLAH}) × 100 = ${n.skor}%",
                                style = MaterialTheme.typography.titleMedium.merge(AngkaTabular),
                                color = Anggur,
                            )
                        }
                    }
                }
                SectionCard(title = "Kategori", modifier = Modifier.munculBerurutan(2)) {
                    Kategori.entries.forEach { BarisKategori(rentang(it), terpilih = it == n.kategori) }
                }
                InfoNote(
                    text = "Kuis 14 pernyataan merupakan alat ukur pengetahuan dalam penelitian ini, bukan alat diagnosis.",
                    modifier = Modifier.munculBerurutan(3),
                )
                BannerGalat(galatEkspor)
                if (statusPdf != null) {
                    Text(
                        statusPdf,
                        style = MaterialTheme.typography.bodyMedium,
                        color = AbuHangat,
                        modifier = Modifier.munculBerurutan(4),
                    )
                }
                Column(Modifier.munculBerurutan(4), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PAKARButton(text = "Lihat Jawaban Saya", onClick = onLihatJawaban)
                    PAKARSecondaryButton(text = "Ulangi Kuis", onClick = onUlangi)
                    PAKARSecondaryButton(
                        text = if (mengekspor) "Membuat PDF…" else "Unduh PDF",
                        onClick = onUnduhPdf,
                        enabled = !mengekspor,
                    )
                    if (onBukaPdf != null) {
                        PAKARSecondaryButton(text = "Buka PDF", onClick = onBukaPdf)
                    }
                    if (onBagikanPdf != null) {
                        PAKARSecondaryButton(text = "Bagikan PDF", onClick = onBagikanPdf)
                    }
                    PAKARSecondaryButton(text = "Kembali ke Beranda", onClick = onBeranda)
                    PAKARSecondaryButton(text = "Lihat riwayat kuis", onClick = onRiwayat)
                }
            }
        }
    }
}

/** Angka skor yang berhitung naik dari 0 (plan.md 4.9). */
@Composable
private fun AngkaBerhitung(skor: Int) {
    val kurangiGerak = LocalKurangiGerak.current
    val nilai = remember { Animatable(if (kurangiGerak) skor.toFloat() else 0f) }
    LaunchedEffect(skor) {
        if (!kurangiGerak) nilai.animateTo(skor.toFloat(), tween(PAKARMotion.HITUNG + 200, easing = PAKARMotion.TegasMelambat))
    }
    Row(
        verticalAlignment = Alignment.Bottom,
        modifier = Modifier.semantics(mergeDescendants = true) { contentDescription = "Skor $skor persen" },
    ) {
        Text(
            text = "${nilai.value.toInt()}",
            style = MaterialTheme.typography.displaySmall.merge(AngkaTabular).copy(fontSize = 48.sp, lineHeight = 52.sp),
            color = Putih,
        )
        Text("%", style = MaterialTheme.typography.titleLarge, color = Putih, modifier = Modifier.padding(bottom = 8.dp))
    }
}

@Composable
private fun BarisRincian(label: String, nilai: String) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyLarge, color = CokelatTua, modifier = Modifier.weight(1f))
        Text(nilai, style = MaterialTheme.typography.titleMedium.merge(AngkaTabular), color = CokelatTua)
    }
}

/** Baris kategori dengan kotak seperti formulir di dokumen (☐ Baik ☐ Cukup ☐ Kurang). */
@Composable
private fun BarisKategori(teks: String, terpilih: Boolean) {
    val bentuk = RoundedCornerShape(8.dp)
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .then(if (terpilih) Modifier.background(GradasiAnggur, bentuk) else Modifier.border(1.5.dp, AbuHangat, bentuk)),
            contentAlignment = Alignment.Center,
        ) {
            if (terpilih) Icon(Icons.Rounded.Check, contentDescription = null, tint = Putih, modifier = Modifier.size(16.dp))
        }
        Text(
            text = teks,
            style = if (terpilih) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyLarge,
            color = if (terpilih) Anggur else AbuHangat,
            textAlign = TextAlign.Start,
        )
    }
}

