package id.snr.pakar.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import id.snr.pakar.domain.Materi
import id.snr.pakar.ui.theme.AbuHangat
import id.snr.pakar.ui.theme.BayanganTombol
import id.snr.pakar.ui.theme.Beige
import id.snr.pakar.ui.theme.GradasiAnggur
import id.snr.pakar.ui.theme.HijauDaun
import id.snr.pakar.ui.theme.LatarBenar
import id.snr.pakar.ui.theme.LocalKurangiGerak
import id.snr.pakar.ui.theme.PAKARMotion
import id.snr.pakar.ui.theme.Putih
import id.snr.pakar.ui.theme.PutihKrem

/** Keadaan pop-up materi selesai. */
sealed interface KeadaanPopUp {
    data object Siap : KeadaanPopUp
    data object Menyimpan : KeadaanPopUp
    data class Galat(val pesan: String) : KeadaanPopUp
    data object Tersimpan : KeadaanPopUp
}

/**
 * Pop-up "Materi sudah selesai dibaca" (dokumen revisi; plan.md 4.4) sebagai lembar bawah.
 * Modul baru tercatat selesai setelah pasien menekan "Tandai selesai" (PROJECT.md 11).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PopUpMateriSelesai(
    judulModul: String,
    keadaan: KeadaanPopUp,
    labelLanjut: String,
    onTandai: () -> Unit,
    onLanjut: () -> Unit,
    onTutup: () -> Unit,
) {
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onTutup,
        sheetState = state,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        containerColor = PutihKrem,
        scrimColor = AbuHangat.copy(alpha = 0.35f),
        dragHandle = {
            Box(
                Modifier
                    .padding(top = 12.dp, bottom = 4.dp)
                    .width(40.dp)
                    .height(5.dp)
                    .background(Beige, CircleShape),
            )
        },
    ) {
        PopUpMateriSelesaiKonten(judulModul, keadaan, labelLanjut, onTandai, onLanjut, onTutup)
    }
}

@Composable
fun PopUpMateriSelesaiKonten(
    judulModul: String,
    keadaan: KeadaanPopUp,
    labelLanjut: String,
    onTandai: () -> Unit,
    onLanjut: () -> Unit,
    onTutup: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp)
            .padding(top = 12.dp, bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        CentangTergambar()
        Text(
            text = Materi.POPUP_SELESAI,
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
        )
        Text(
            text = judulModul,
            style = MaterialTheme.typography.bodyLarge,
            color = AbuHangat,
            textAlign = TextAlign.Center,
        )
        AnimatedContent(
            targetState = keadaan is KeadaanPopUp.Tersimpan,
            transitionSpec = { fadeIn(tween(PAKARMotion.SEDANG)) togetherWith fadeOut(tween(PAKARMotion.SINGKAT)) },
            label = "isiPopUp",
        ) { tersimpan ->
            Column(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (tersimpan) {
                    ChipStatus("Tersimpan di progres belajarmu", warnaTitik = HijauDaun, latar = LatarBenar)
                    PAKARButton(text = labelLanjut, onClick = onLanjut, getar = true)
                    PAKARTextButton(text = "Kembali ke daftar materi", onClick = onTutup)
                } else {
                    BannerGalat((keadaan as? KeadaanPopUp.Galat)?.pesan)
                    PAKARButton(
                        text = if (keadaan is KeadaanPopUp.Galat) "Coba lagi" else "Tandai selesai",
                        onClick = onTandai,
                        memuat = keadaan is KeadaanPopUp.Menyimpan,
                        getar = true,
                    )
                    PAKARTextButton(text = "Baca lagi", onClick = onTutup)
                }
            }
        }
    }
}

/** Lingkaran gradasi anggur dengan tanda centang yang tergambar dari kiri ke kanan. */
@Composable
private fun CentangTergambar() {
    val kurangiGerak = LocalKurangiGerak.current
    val kemajuan = remember { Animatable(if (kurangiGerak) 1f else 0f) }
    LaunchedEffect(Unit) {
        if (!kurangiGerak) kemajuan.animateTo(1f, tween(PAKARMotion.PANJANG + 250, delayMillis = 150, easing = PAKARMotion.TegasMelambat))
    }
    Box(
        modifier = Modifier
            .size(88.dp)
            .shadow(18.dp, CircleShape, ambientColor = BayanganTombol, spotColor = BayanganTombol)
            .background(GradasiAnggur, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(40.dp)) {
            val w = size.width
            val jalur = Path().apply {
                moveTo(w * 0.12f, w * 0.52f)
                lineTo(w * 0.40f, w * 0.78f)
                lineTo(w * 0.90f, w * 0.24f)
            }
            val ukur = PathMeasure().apply { setPath(jalur, false) }
            val potong = Path()
            ukur.getSegment(0f, ukur.length * kemajuan.value, potong, true)
            drawPath(potong, Putih, style = Stroke(width = w * 0.12f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}
