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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import id.snr.pakar.data.repository.AuthRepository
import id.snr.pakar.data.repository.GalatAkun
import id.snr.pakar.data.repository.HasilKuis
import id.snr.pakar.data.repository.LearningRepository
import id.snr.pakar.domain.BankSoal
import id.snr.pakar.domain.Kategori
import id.snr.pakar.ui.components.tergulirLebihDari
import id.snr.pakar.ui.components.BannerGalat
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
import id.snr.pakar.util.Formatters
import id.snr.pakar.util.LaporanKuis
import id.snr.pakar.util.PdfExporter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class HasilKuisViewModel(
    repo: LearningRepository,
    private val auth: AuthRepository,
    private val konteks: android.content.Context,
) : ViewModel() {
    val hasil = repo.hasilTerakhir
    var mengekspor by mutableStateOf(false)
        private set
    var galat by mutableStateOf<String?>(null)
        private set
    var pesan by mutableStateOf<String?>(null)
        private set
    var berkasSiap by mutableStateOf<File?>(null)
        private set

    fun ekspor() {
        val h = hasil.value ?: return
        if (mengekspor) return
        mengekspor = true
        galat = null
        pesan = null
        viewModelScope.launch {
            val sesi = auth.sesi.first()
            val laporan = LaporanKuis(
                nama = sesi?.fullName ?: "Pasien PAKAR",
                email = sesi?.email,
                diekspor = System.currentTimeMillis(),
                hasil = listOf(h),
            )
            val nama = "PAKAR_Hasil_Kuis_${h.id.take(8)}.pdf"
            val berkas = PdfExporter.berkasEkspor(konteks, nama)
            val tulis = runCatching {
                withContext(Dispatchers.IO) {
                    PdfExporter.tulis(konteks, laporan, berkas)
                    berkas
                }
            }
            tulis.fold(
                onSuccess = {
                    PdfExporter.simpanKeUnduhan(konteks, berkas, nama).fold(
                        onSuccess = { p -> pesan = p },
                        onFailure = { berkasSiap = berkas },
                    )
                },
                onFailure = { galat = "PDF belum bisa dibuat. Coba lagi." },
            )
            mengekspor = false
        }
    }

    fun sudahDibagikan() { berkasSiap = null }
}

/** Hasil Kuis (plan.md 4.6): jumlah benar, rumus skor, skor, kategori. */
@Composable
fun QuizResultScreen(
    onKembali: () -> Unit,
    onRiwayat: () -> Unit,
    onBeranda: () -> Unit,
    onUlangi: () -> Unit = {},
) {
    val konteks = androidx.compose.ui.platform.LocalContext.current
    val vm = pakarViewModel {
        HasilKuisViewModel(it.learningRepository, it.authRepository, konteks.applicationContext)
    }
    val hasil by vm.hasil.collectAsStateWithLifecycle()
    androidx.compose.runtime.LaunchedEffect(vm.berkasSiap) {
        vm.berkasSiap?.let {
            runCatching { PdfExporter.bagikan(konteks, it) }
            vm.sudahDibagikan()
        }
    }
    QuizResultKonten(
        hasil = hasil,
        onKembali = onKembali,
        onRiwayat = onRiwayat,
        onBeranda = onBeranda,
        onUlangi = onUlangi,
        onUnduh = vm::ekspor,
        mengekspor = vm.mengekspor,
        pesan = vm.pesan,
        galat = vm.galat,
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
    modifier: Modifier = Modifier,
    onUlangi: () -> Unit = {},
    onUnduh: () -> Unit = {},
    mengekspor: Boolean = false,
    pesan: String? = null,
    galat: String? = null,
) {
    val gulir = rememberScrollState()
    var lihatJawaban by rememberSaveable { mutableStateOf(false) }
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
                SectionCard(title = "Jawaban saya", modifier = Modifier.munculBerurutan(4)) {
                    PAKARSecondaryButton(
                        text = if (lihatJawaban) "Sembunyikan jawaban" else "Lihat Jawaban Saya",
                        onClick = { lihatJawaban = !lihatJawaban },
                    )
                    if (lihatJawaban) {
                        BankSoal.semua.forEach { soal ->
                            val jawab = hasil.jawaban[soal.nomor]
                            val cocok = jawab != null && jawab == soal.kunciBenar
                            Row(
                                modifier = Modifier.padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                Text("${soal.nomor}.", style = MaterialTheme.typography.labelLarge, color = Anggur)
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(soal.pernyataan, style = MaterialTheme.typography.bodyMedium, color = CokelatTua)
                                    Text(
                                        "Jawabanmu: ${jawab?.let { if (it) "Benar" else "Salah" } ?: "-"} · " +
                                            "Kunci: ${if (soal.kunciBenar) "Benar" else "Salah"}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (cocok) id.snr.pakar.ui.theme.HijauDaun else id.snr.pakar.ui.theme.AnggurTua,
                                    )
                                }
                                Icon(
                                    if (cocok) Icons.Rounded.Check else Icons.Rounded.History,
                                    contentDescription = if (cocok) "Sesuai kunci" else "Tidak sesuai kunci",
                                    tint = if (cocok) id.snr.pakar.ui.theme.HijauDaun else id.snr.pakar.ui.theme.AnggurTua,
                                )
                            }
                        }
                    }
                }
                BannerGalat(galat)
                pesan?.let {
                    InfoNote(text = it, modifier = Modifier.munculBerurutan(5))
                }
                Column(Modifier.munculBerurutan(6), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PAKARButton(text = "Kembali ke Beranda", onClick = onBeranda)
                    PAKARSecondaryButton(text = "Ulangi Kuis", onClick = onUlangi)
                    PAKARSecondaryButton(
                        text = if (mengekspor) "Menyiapkan PDF…" else "Unduh PDF",
                        onClick = onUnduh,
                        enabled = !mengekspor,
                    )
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

