package id.snr.pakar.ui.screens.learn

import androidx.compose.foundation.background
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import id.snr.pakar.domain.Bagian
import id.snr.pakar.domain.Blok
import id.snr.pakar.ui.components.AkordeonGejala
import id.snr.pakar.ui.components.IllustrationCard
import id.snr.pakar.ui.components.PanduanSadari
import id.snr.pakar.ui.components.InfoNote
import id.snr.pakar.ui.components.SectionCard
import id.snr.pakar.ui.components.TombolInfoGen
import id.snr.pakar.ui.theme.AbuHangat
import id.snr.pakar.ui.theme.Anggur
import id.snr.pakar.ui.theme.AnggurTua
import id.snr.pakar.ui.theme.Beige
import id.snr.pakar.ui.theme.CokelatTua
import id.snr.pakar.ui.theme.GradasiAnggur
import id.snr.pakar.ui.theme.MerahMudaLembut
import id.snr.pakar.ui.theme.PAKARDimens
import id.snr.pakar.ui.theme.Putih

/** Satu bagian materi: judul serif lalu isinya. */
@Composable
fun BagianMateri(bagian: Bagian, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        bagian.judul?.let {
            Text(
                text = it,
                modifier = Modifier.semantics { heading() },
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        bagian.isi.forEach { BlokMateri(it) }
    }
}

@Composable
private fun BlokMateri(blok: Blok) {
    when (blok) {
        is Blok.Paragraf -> Text(
            text = blok.teks,
            modifier = Modifier.widthIn(max = PAKARDimens.LebarMaksTeks),
            style = MaterialTheme.typography.bodyLarge,
            color = CokelatTua,
        )
        is Blok.Daftar -> SectionCard(title = blok.judul) {
            blok.butir.forEach { ButirDaftar(it) }
        }
        is Blok.Langkah -> GarisLangkah(blok.langkah)
        is Blok.Kartu -> Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            blok.kartu.forEachIndexed { i, (judul, isi) ->
                SectionCard {
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        if (blok.bernomor) LencanaNomor(i + 1)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(judul, style = MaterialTheme.typography.titleMedium, color = Anggur)
                            Text(isi, style = MaterialTheme.typography.bodyMedium, color = CokelatTua)
                        }
                    }
                }
            }
        }
        is Blok.Catatan -> InfoNote(text = blok.teks)
        is Blok.Ilustrasi -> IllustrationCard(imageRes = blok.res, contentDescription = blok.keterangan)
        is Blok.TombolGen -> TombolInfoGen(blok.info)
        is Blok.AkordeonGejala -> AkordeonGejala(blok.butir)
        is Blok.PanduanSadari -> PanduanSadari(blok.grup)
        is Blok.Sumber -> Box(
            Modifier
                .fillMaxWidth()
                .background(MerahMudaLembut, RoundedCornerShape(12.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp),
        ) {
            Text(
                text = blok.teks,
                style = MaterialTheme.typography.bodySmall,
                color = AnggurTua,
            )
        }
    }
}

@Composable
private fun ButirDaftar(teks: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
        Box(
            Modifier
                .padding(top = 9.dp)
                .size(8.dp)
                .background(Anggur, CircleShape),
        )
        Text(teks, style = MaterialTheme.typography.bodyLarge, color = CokelatTua)
    }
}

/**
 * Nomor dalam lingkaran gradasi anggur. Lingkaran minimal 32 dp dan ikut membesar bila
 * ukuran font HP diperbesar, sehingga angka tidak terpotong (font 200 % di Android 14).
 */
@Composable
fun LencanaNomor(nomor: Int, modifier: Modifier = Modifier) {
    Text(
        text = "$nomor",
        modifier = modifier
            .background(GradasiAnggur, CircleShape)
            .layout { isi, batas ->
                val p = isi.measure(batas.copy(minWidth = 0, minHeight = 0))
                val sisi = maxOf(p.width, p.height, 32.dp.roundToPx())
                layout(sisi, sisi) { p.place((sisi - p.width) / 2, (sisi - p.height) / 2) }
            },
        style = MaterialTheme.typography.labelLarge,
        color = Putih,
        textAlign = TextAlign.Center,
    )
}

/** Langkah bernomor yang tersambung garis, seperti garis waktu (dipakai untuk SADARI). */
@Composable
fun GarisLangkah(langkah: List<String>, modifier: Modifier = Modifier) {
    val kepadatan = LocalDensity.current
    val tinggiGarisMinimum = with(kepadatan) { 12.dp.roundToPx() }
    val jarakGaris = with(kepadatan) { 8.dp.roundToPx() }
    SectionCard(modifier) {
        langkah.forEachIndexed { i, teks ->
            // Tinggi baris diukur dari teksnya sendiri. Garis penghubung hanya mengisi sisa
            // ruang di bawah lencana nomor, jadi tidak ada lagi `weight(1f)` yang mengambil
            // seluruh tinggi layar dan membuat kartu memanjang.
            var tinggiTeks by remember { mutableIntStateOf(0) }
            var tinggiLencana by remember { mutableIntStateOf(0) }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    LencanaNomor(i + 1, Modifier.onSizeChanged { tinggiLencana = it.height })
                    if (i < langkah.lastIndex) {
                        val tinggiGaris = (tinggiTeks - tinggiLencana).coerceAtLeast(tinggiGarisMinimum)
                        Box(
                            Modifier
                                .padding(top = 4.dp, bottom = 4.dp)
                                .width(2.dp)
                                .height(with(kepadatan) { (tinggiGaris - jarakGaris).coerceAtLeast(0).toDp() })
                                .background(MerahMudaLembut),
                        )
                    }
                }
                Text(
                    text = teks,
                    modifier = Modifier
                        .onSizeChanged { tinggiTeks = it.height }
                        .padding(top = 4.dp, bottom = if (i < langkah.lastIndex) 18.dp else 0.dp),
                    style = MaterialTheme.typography.bodyLarge,
                    color = CokelatTua,
                )
            }
        }
    }
}

/** Garis pemisah tipis beige. */
@Composable
fun Pemisah(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().height(1.dp).background(Beige))
}

