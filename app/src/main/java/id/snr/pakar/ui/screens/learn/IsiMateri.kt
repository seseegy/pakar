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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import id.snr.pakar.domain.Blok
import id.snr.pakar.ui.components.IllustrationCard
import id.snr.pakar.ui.components.InfoNote
import id.snr.pakar.ui.components.SectionCard
import id.snr.pakar.ui.theme.AbuHangat
import id.snr.pakar.ui.theme.Anggur
import id.snr.pakar.ui.theme.Beige
import id.snr.pakar.ui.theme.CokelatTua
import id.snr.pakar.ui.theme.GradasiAnggur
import id.snr.pakar.ui.theme.MerahMudaLembut
import id.snr.pakar.ui.theme.PAKARDimens
import id.snr.pakar.ui.theme.Putih
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.stateDescription
import id.snr.pakar.domain.Materi
import id.snr.pakar.ui.components.PAKARButton
import id.snr.pakar.ui.components.PAKARSecondaryButton
import id.snr.pakar.ui.theme.LocalKurangiGerak
import id.snr.pakar.ui.theme.PAKARMotion
import id.snr.pakar.ui.theme.PutihKrem

@Composable
fun BlokMateri(blok: Blok) {
    when (blok) {
        is Blok.Paragraf -> Text(
            text = blok.teks,
            modifier = Modifier.widthIn(max = PAKARDimens.LebarMaksTeks),
            style = MaterialTheme.typography.bodyLarge,
            color = CokelatTua,
        )
        is Blok.Daftar -> SectionCard(title = blok.judul) {
            blok.butir.forEach { ButirDaftar(it) }
            if (blok.sitasi.isNotEmpty()) PilSitasi(blok.sitasi)
        }
        is Blok.Langkah -> GarisLangkah(blok.langkah, sitasi = blok.sitasi)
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
        is Blok.Akordeon -> AkordeonMateri(blok.butir)
        Blok.InfoGen -> TombolInfoGen()
        is Blok.Sumber -> Text(
            text = blok.teks,
            style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
            color = AbuHangat,
        )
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

/** Baris Sitasi sebagai pil merah muda di dalam kartu isi (paritas aplikasi lama). */
@Composable
fun PilSitasi(sitasi: List<String>, modifier: Modifier = Modifier) {
    Text(
        text = "Sitasi: " + sitasi.joinToString("; "),
        modifier = modifier
            .background(MerahMudaLembut, androidx.compose.foundation.shape.RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        style = MaterialTheme.typography.bodySmall,
        color = Anggur,
    )
}

/** Langkah bernomor yang tersambung garis, seperti garis waktu (dipakai untuk SADARI). */
@Composable
fun GarisLangkah(langkah: List<String>, modifier: Modifier = Modifier, sitasi: List<String> = emptyList()) {
    SectionCard(modifier) {
        langkah.forEachIndexed { i, teks ->
            // Tinggi garis diukur dari teksnya. Jangan memakai
            // IntrinsicSize.Min + fillMaxHeight + weight: di layar yang
            // bisa digulir kombinasi itu membuat baris memanjang jauh
            // melebihi teks (kartu SADARI panjang sampai bawah).
            var tinggiTeksPx by remember(teks) { mutableIntStateOf(0) }
            val kepadatan = LocalDensity.current
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    LencanaNomor(i + 1)
                    if (i < langkah.lastIndex) {
                        val tinggiGaris = with(kepadatan) {
                            (tinggiTeksPx.toDp() - 32.dp).coerceAtLeast(12.dp)
                        }
                        Box(
                            Modifier
                                .padding(vertical = 4.dp)
                                .width(2.dp)
                                .height(tinggiGaris)
                                .background(MerahMudaLembut),
                        )
                    }
                }
                Text(
                    text = teks,
                    modifier = Modifier
                        .padding(top = 4.dp, bottom = if (i < langkah.lastIndex) 18.dp else 0.dp)
                        .onSizeChanged { tinggiTeksPx = it.height },
                    style = MaterialTheme.typography.bodyLarge,
                    color = CokelatTua,
                )
            }
        }
        if (sitasi.isNotEmpty()) PilSitasi(sitasi)
    }
}

/** Garis pemisah tipis beige. */
@Composable
fun Pemisah(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().height(1.dp).background(Beige))
}


/**
 * Akordeon tanda gejala (revisi R2, paritas aplikasi lama): ketuk judul untuk
 * membuka penjelasan; chevron berputar, isi membuka halus. Satu butir terbuka
 * pada satu waktu agar layar tidak memanjang. Judul verbatim dokumen revisi.
 */
@Composable
fun AkordeonMateri(butir: List<Pair<String, String>>, modifier: Modifier = Modifier, terbukaAwal: Int = -1) {
    var terbuka by rememberSaveable { mutableIntStateOf(terbukaAwal) }
    val kurangiGerak = LocalKurangiGerak.current
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        butir.forEachIndexed { i, (judul, isi) ->
            val buka = terbuka == i
            val putar by animateFloatAsState(
                targetValue = if (buka) 180f else 0f,
                animationSpec = tween(if (kurangiGerak) 0 else PAKARMotion.SINGKAT, easing = PAKARMotion.TegasMelambat),
                label = "chevronAkordeon",
            )
            SectionCard(
                modifier = Modifier.semantics {
                    contentDescription = judul
                    stateDescription = if (buka) "terbuka" else "tertutup"
                },
                onClick = { terbuka = if (buka) -1 else i },
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    LencanaNomor(i + 1)
                    Text(
                        text = judul,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleMedium,
                        color = CokelatTua,
                    )
                    Icon(
                        Icons.Rounded.ExpandMore,
                        contentDescription = null,
                        tint = Anggur,
                        modifier = Modifier.size(24.dp).rotate(putar),
                    )
                }
                AnimatedVisibility(
                    visible = buka,
                    enter = if (kurangiGerak) fadeIn(tween(0)) else expandVertically(tween(PAKARMotion.SEDANG, easing = PAKARMotion.TegasMelambat)) + fadeIn(tween(PAKARMotion.SEDANG)),
                    exit = if (kurangiGerak) fadeOut(tween(0)) else shrinkVertically(tween(PAKARMotion.SINGKAT, easing = PAKARMotion.TegasMempercepat)) + fadeOut(tween(PAKARMotion.SINGKAT)),
                ) {
                    Text(
                        text = isi,
                        modifier = Modifier.padding(top = 10.dp, start = 44.dp),
                        style = MaterialTheme.typography.bodyLarge,
                        color = CokelatTua,
                    )
                }
            }
        }
    }
}

/** Tombol + lembar info gen BRCA1/BRCA2/TP53 (revisi R2, paritas aplikasi lama). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TombolInfoGen(modifier: Modifier = Modifier) {
    var tampil by rememberSaveable { mutableStateOf(false) }
    PAKARSecondaryButton(
        text = "Info gen BRCA1, BRCA2, TP53",
        onClick = { tampil = true },
        modifier = modifier.fillMaxWidth(),
    )
    if (tampil) {
        ModalBottomSheet(
            onDismissRequest = { tampil = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = PutihKrem,
        ) {
            LembarInfoGenKonten(onTutup = { tampil = false })
        }
    }
}

@Composable
fun LembarInfoGenKonten(modifier: Modifier = Modifier, onTutup: () -> Unit = {}) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = PAKARDimens.TepiLayar)
            .padding(top = 8.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "Mengenal Gen BRCA1, BRCA2, dan TP53",
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary,
        )
        SectionCard {
            Materi.infoGen.forEach { butir -> ButirDaftar(butir) }
        }
        InfoNote(text = "Catatan: " + Materi.catatanInfoGen)
        PilSitasi(Materi.sitasiInfoGen)
        PAKARButton(
            text = "Tutup",
            onClick = onTutup,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
