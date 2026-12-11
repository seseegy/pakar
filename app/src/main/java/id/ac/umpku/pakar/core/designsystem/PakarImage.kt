package id.ac.umpku.pakar.core.designsystem

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade

/**
 * Gambar PAKAR (Fase U1 plan-ui-ux.md): ilustrasi WebP lama dimuat Coil
 * dengan crossfade satu durasi token dan dikecilkan sesuai ukuran tampil,
 * di atas latar pastel token. Placeholder memakai ilustrasi itu sendiri
 * supaya tampil seketika tanpa kedip kosong dan golden Roborazzi tetap
 * menangkap gambar yang sama seperti di HP.
 */
@Composable
fun PakarImage(
    @DrawableRes resId: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.FillWidth,
) {
    val context = LocalContext.current
    val request = remember(resId) {
        ImageRequest.Builder(context)
            .data(resId)
            .crossfade(PakarTokens.DurationNormal)
            .build()
    }
    AsyncImage(
        model = request,
        contentDescription = contentDescription,
        placeholder = painterResource(resId),
        error = painterResource(resId),
        contentScale = contentScale,
        modifier = modifier.background(PakarTokens.PrimaryPastelSoft),
    )
}
