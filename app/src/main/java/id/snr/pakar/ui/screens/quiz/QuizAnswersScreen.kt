package id.snr.pakar.ui.screens.quiz

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.snr.pakar.data.repository.HasilKuis
import id.snr.pakar.domain.BankSoal
import id.snr.pakar.domain.Soal
import id.snr.pakar.ui.components.ChipStatus
import id.snr.pakar.ui.components.KeadaanKosong
import id.snr.pakar.ui.components.LocalRuangBawah
import id.snr.pakar.ui.components.PAKARBackground
import id.snr.pakar.ui.components.PAKARButton
import id.snr.pakar.ui.components.PAKARTopBar
import id.snr.pakar.ui.components.SectionCard
import id.snr.pakar.ui.components.munculBerurutan
import id.snr.pakar.ui.components.tergulirLebihDari
import id.snr.pakar.ui.screens.learn.LencanaNomor
import id.snr.pakar.ui.screens.pakarViewModel
import id.snr.pakar.ui.theme.AbuHangat
import id.snr.pakar.ui.theme.Anggur
import id.snr.pakar.ui.theme.CokelatTua
import id.snr.pakar.ui.theme.HijauDaun
import id.snr.pakar.ui.theme.LatarBenar
import id.snr.pakar.ui.theme.LatarSalah
import id.snr.pakar.ui.theme.PAKARDimens

/** Lembar jawaban (revisi R3): 14 soal, jawaban pasien, dan kunci. */
@Composable
fun QuizAnswersScreen(onKembali: () -> Unit, onRiwayat: () -> Unit) {
    val vm = pakarViewModel { HasilKuisViewModel(it) }
    val hasil by vm.hasil.collectAsStateWithLifecycle()
    QuizAnswersKonten(hasil = hasil, onKembali = onKembali, onRiwayat = onRiwayat)
}

@Composable
fun QuizAnswersKonten(
    hasil: HasilKuis?,
    onKembali: () -> Unit,
    onRiwayat: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val gulir = rememberScrollState()
    PAKARBackground(modifier) {
        Column(Modifier.fillMaxSize()) {
            PAKARTopBar(title = "Jawaban saya", onBack = onKembali, terguling = gulir.tergulirLebihDari())
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(gulir)
                    .padding(horizontal = PAKARDimens.TepiLayar)
                    .padding(top = 8.dp, bottom = PAKARDimens.AntarBagian + LocalRuangBawah.current),
                verticalArrangement = Arrangement.spacedBy(PAKARDimens.AntarKartu),
            ) {
                if (hasil == null) {
                    KeadaanKosong(
                        ikon = Icons.Rounded.History,
                        judul = "Jawaban tidak tersedia",
                        keterangan = "Hasil kuismu tetap tersimpan. Buka riwayat kuis untuk melihatnya.",
                        aksi = { PAKARButton(text = "Lihat riwayat kuis", onClick = onRiwayat) },
                    )
                    return@Column
                }
                Column(
                    modifier = Modifier.munculBerurutan(0),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "Lembar jawaban",
                        modifier = Modifier.semantics { heading() },
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "Skor ${hasil.nilai.skor}% · ${hasil.nilai.benar} dari ${BankSoal.JUMLAH} jawaban sesuai kunci. " +
                            BankSoal.SUMBER,
                        style = MaterialTheme.typography.bodyLarge,
                        color = AbuHangat,
                    )
                }
                BankSoal.semua.forEachIndexed { i, soal ->
                    KartuJawaban(
                        soal = soal,
                        jawaban = hasil.jawaban[soal.nomor],
                        modifier = Modifier.munculBerurutan(i + 1),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun KartuJawaban(soal: Soal, jawaban: Boolean?, modifier: Modifier = Modifier) {
    val tepat = jawaban != null && jawaban == soal.kunciBenar
    SectionCard(
        modifier = modifier.semantics(mergeDescendants = true) {
            contentDescription = "Soal ${soal.nomor}. ${soal.pernyataan}. " +
                "Jawabanmu ${labelJawaban(jawaban)}, kunci ${labelJawaban(soal.kunciBenar)}, " +
                if (tepat) "tepat" else "belum tepat"
        },
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.Top) {
            LencanaNomor(soal.nomor)
            Text(
                text = soal.pernyataan,
                modifier = Modifier.padding(top = 3.dp).weight(1f),
                style = MaterialTheme.typography.bodyLarge,
                color = CokelatTua,
            )
            BoxTepat(tepat)
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ChipStatus(
                teks = "Jawabanmu: ${labelJawaban(jawaban)}",
                warnaTitik = if (tepat) HijauDaun else Anggur,
                latar = if (tepat) LatarBenar else LatarSalah,
            )
            ChipStatus(
                teks = "Kunci: ${labelJawaban(soal.kunciBenar)}",
                warnaTitik = HijauDaun,
                latar = LatarBenar,
            )
        }
        Text(
            text = if (tepat) "Tepat" else "Belum tepat",
            style = MaterialTheme.typography.titleSmall,
            color = if (tepat) HijauDaun else Anggur,
        )
    }
}

@Composable
private fun BoxTepat(tepat: Boolean) {
    Row(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(if (tepat) LatarBenar else LatarSalah),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            if (tepat) Icons.Rounded.Check else Icons.Rounded.Close,
            contentDescription = null,
            tint = if (tepat) HijauDaun else Anggur,
            modifier = Modifier.size(20.dp),
        )
    }
}

internal fun labelJawaban(benar: Boolean?): String = when (benar) {
    true -> "Benar"
    false -> "Salah"
    null -> "—"
}
