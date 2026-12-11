package id.snr.pakar.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import id.snr.pakar.ui.theme.PAKARDimens
import id.snr.pakar.ui.theme.PAKARShape

/** Rasio cadangan bila ukuran gambar tidak diketahui (16:9, ukuran 1376×768). */
private const val RASIO_CADANGAN = 16f / 9f

/**
 * Ilustrasi utuh di dalam kartu. Bingkai mengikuti rasio asli gambar (16:9 untuk
 * 1376×768, 4:3 untuk 1200×896) dan gambar ditampilkan dengan [ContentScale.Fit],
 * sehingga tidak ada bagian yang terpotong (plan.md bagian 4.3).
 */
@Composable
fun IllustrationCard(
    @DrawableRes imageRes: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
) {
    val painter = painterResource(imageRes)
    val rasio = rasioGambar(painter.intrinsicSize)
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = PAKARShape.Kartu,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(PAKARDimens.GarisKartu, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Image(
            painter = painter,
            contentDescription = contentDescription,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(rasio),
            contentScale = ContentScale.Fit,
        )
    }
}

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
