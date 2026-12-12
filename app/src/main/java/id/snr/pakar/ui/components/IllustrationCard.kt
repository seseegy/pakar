package id.snr.pakar.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import id.snr.pakar.ui.theme.AbuHangat
import id.snr.pakar.ui.theme.Anggur
import id.snr.pakar.ui.theme.MerahMudaLembut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.imageResource
import id.snr.pakar.ui.theme.LocalKurangiGerak
import id.snr.pakar.ui.theme.PAKARMotion
import kotlinx.coroutines.launch

/** Rasio cadangan bila ukuran gambar tidak diketahui (16:9, ukuran 1376×768). */
private const val RASIO_CADANGAN = 16f / 9f

/**
 * Ilustrasi utuh di dalam kartu melayang (plan.md 4.3–4.4). Bingkai mengikuti rasio asli
 * gambar dan gambar memakai [ContentScale.Fit], sehingga tidak ada bagian yang terpotong.
 * Latar kartu mengambil warna sudut gambar agar menyatu. Saat pertama tampil, gambar
 * memudar masuk sambil sedikit membesar.
 */
@Composable
fun IllustrationCard(
    @DrawableRes imageRes: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    lencana: String? = null,
    keterangan: String? = null,
) {
    val bitmap = ImageBitmap.imageResource(imageRes)
    val painter = remember(bitmap) { BitmapPainter(bitmap) }
    val latar = remember(bitmap) { warnaSudut(bitmap) }
    val rasio = rasioGambar(painter.intrinsicSize)

    val kurangiGerak = LocalKurangiGerak.current
    var sudahTampil by rememberSaveable(imageRes) { mutableStateOf(kurangiGerak) }
    val alfa = remember { Animatable(if (sudahTampil) 1f else 0f) }
    val skala = remember { Animatable(if (sudahTampil) 1f else 0.96f) }
    LaunchedEffect(Unit) {
        if (!sudahTampil) {
            launch { alfa.animateTo(1f, tween(PAKARMotion.PANJANG, easing = PAKARMotion.Standar)) }
            skala.animateTo(1f, tween(PAKARMotion.PANJANG + 150, easing = PAKARMotion.TegasMelambat))
            sudahTampil = true
        }
    }

    PermukaanKartu(modifier = modifier) {
        Column {
            Image(
                painter = painter,
                contentDescription = contentDescription,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(rasio)
                    .background(latar)
                    .graphicsLayer {
                        alpha = alfa.value
                        scaleX = skala.value
                        scaleY = skala.value
                    },
                contentScale = ContentScale.Fit,
            )
            if (keterangan != null) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (lencana != null) {
                        Text(
                            text = lencana,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(MerahMudaLembut)
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                            style = MaterialTheme.typography.labelMedium,
                            color = Anggur,
                        )
                    }
                    Text(
                        text = keterangan,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodyMedium,
                        color = AbuHangat,
                    )
                }
            }
        }
    }
}

/** Warna piksel kiri atas gambar, dipakai sebagai latar kartu. */
private fun warnaSudut(bitmap: ImageBitmap): Color =
    runCatching { bitmap.toPixelMap(0, 0, 1, 1)[0, 0] }.getOrDefault(Color.Transparent)

/** Rasio lebar ÷ tinggi gambar; rasio cadangan bila ukurannya tidak diketahui. */
internal fun rasioGambar(ukuran: Size): Float {
    if (ukuran == Size.Unspecified) return RASIO_CADANGAN
    val lebar = ukuran.width
    val tinggi = ukuran.height
    return if (lebar.isFinite() && tinggi.isFinite() && lebar > 0f && tinggi > 0f) {
        lebar / tinggi
    } else {
        RASIO_CADANGAN
    }
}
