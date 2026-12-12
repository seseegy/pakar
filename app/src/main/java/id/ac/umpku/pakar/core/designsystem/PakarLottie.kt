package id.ac.umpku.pakar.core.designsystem

import androidx.annotation.RawRes
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.LottieCompositionFactory
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.animateLottieCompositionAsState

/**
 * Pembungkus Lottie PAKAR (Fase U5 plan-ui-ux.md). Animasi selalu berhingga
 * (sekali jalan lalu menetap di bingkai akhir) supaya tidak menguras baterai
 * dan tes golden tidak menggantung menunggu idle. Reduced-motion langsung
 * menampilkan bingkai akhir. Aset dibuat sendiri di res/raw, tanpa lisensi
 * pihak ketiga.
 */
@Composable
fun PakarLottie(
    @RawRes animationRes: Int,
    modifier: Modifier = Modifier,
    animationSize: Dp = 140.dp,
) {
    val reduced = rememberReducedMotion()
    val context = LocalContext.current
    // Aset kecil (13 KB) dimuat sinkron dari cache Lottie: bingkai pertama
    // langsung tampil dan golden deterministik, tidak balapan dengan
    // pemuatan async di CI lambat (flaky butir 14).
    val composition = remember(animationRes) {
        LottieCompositionFactory.fromRawResSync(context, animationRes).value
    }
    val progress by animateLottieCompositionAsState(
        composition = composition,
        iterations = 1,
        isPlaying = !reduced,
    )
    LottieAnimation(
        composition = composition,
        progress = { if (reduced) 1f else progress },
        modifier = modifier.size(animationSize),
    )
}
