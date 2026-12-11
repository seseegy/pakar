package id.ac.umpku.pakar.core.designsystem

import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.delay

/**
 * Fondasi gerak PAKAR (Fase U0 plan-ui-ux.md).
 * Spring alami ala Motion/react-spring, stagger ala GSAP,
 * animasi masuk dari katalog Animate.css. Semua menghormati reduced-motion.
 */
object PakarMotion {
    // Easing satu set
    val EaseOut = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
    val EaseInOut = CubicBezierEasing(0.65f, 0f, 0.35f, 1f)
    val EaseIn = CubicBezierEasing(0.55f, 0f, 1f, 0.45f)

    // Spring satu set
    fun <T> springTouch() = spring<T>(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessMedium,
    )

    fun <T> springIndicator() = spring<T>(
        dampingRatio = 0.82f,
        stiffness = Spring.StiffnessMediumLow,
    )

    fun <T> springGentle() = spring<T>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessLow,
    )

    fun enterFadeUp(reduced: Boolean): EnterTransition =
        if (reduced) {
            fadeIn(tween(PakarTokens.DurationFast))
        } else {
            fadeIn(tween(PakarTokens.DurationNormal, easing = EaseOut)) +
                slideInVertically(
                    animationSpec = tween(PakarTokens.DurationNormal, easing = EaseOut),
                    initialOffsetY = { it / 12 },
                )
        }

    fun exitFadeDown(reduced: Boolean): ExitTransition =
        if (reduced) {
            fadeOut(tween(PakarTokens.DurationFast))
        } else {
            fadeOut(tween(PakarTokens.DurationFast, easing = EaseIn)) +
                slideOutVertically(
                    animationSpec = tween(PakarTokens.DurationFast, easing = EaseIn),
                    targetOffsetY = { it / 16 },
                )
        }

    fun enterScreenForward(reduced: Boolean): EnterTransition =
        if (reduced) {
            fadeIn(tween(PakarTokens.DurationFast))
        } else {
            fadeIn(tween(PakarTokens.DurationNormal, easing = EaseOut)) +
                slideInHorizontally(
                    animationSpec = tween(PakarTokens.DurationNormal, easing = EaseOut),
                    initialOffsetX = { it / 8 },
                )
        }

    fun exitScreenForward(reduced: Boolean): ExitTransition =
        if (reduced) {
            fadeOut(tween(PakarTokens.DurationFast))
        } else {
            fadeOut(tween(PakarTokens.DurationFast, easing = EaseIn)) +
                slideOutHorizontally(
                    animationSpec = tween(PakarTokens.DurationFast, easing = EaseIn),
                    targetOffsetX = { -it / 10 },
                )
        }

    fun enterScreenBack(reduced: Boolean): EnterTransition =
        if (reduced) {
            fadeIn(tween(PakarTokens.DurationFast))
        } else {
            fadeIn(tween(PakarTokens.DurationNormal, easing = EaseOut)) +
                slideInHorizontally(
                    animationSpec = tween(PakarTokens.DurationNormal, easing = EaseOut),
                    initialOffsetX = { -it / 8 },
                )
        }

    fun exitScreenBack(reduced: Boolean): ExitTransition =
        if (reduced) {
            fadeOut(tween(PakarTokens.DurationFast))
        } else {
            fadeOut(tween(PakarTokens.DurationFast, easing = EaseIn)) +
                slideOutHorizontally(
                    animationSpec = tween(PakarTokens.DurationFast, easing = EaseIn),
                    targetOffsetX = { it / 10 },
                )
        }
}

/** True bila pengguna mematikan animasi di pengaturan sistem. */
@Composable
fun rememberReducedMotion(): Boolean {
    val context = LocalContext.current
    return remember {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f,
        ) == 0f
    }
}

/**
 * Animasi masuk berurutan untuk daftar dan kartu (stagger ala GSAP).
 * [index] menentukan giliran; dibatasi supaya daftar panjang tidak lambat.
 */
@Composable
fun StaggeredEnter(
    index: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val reduced = rememberReducedMotion()
    var visible by remember { mutableStateOf(reduced) }
    LaunchedEffect(Unit) {
        if (!reduced) {
            delay((index.coerceAtMost(10) * PakarTokens.DurationStaggerStep).toLong())
            visible = true
        }
    }
    AnimatedVisibility(
        visible = visible,
        enter = PakarMotion.enterFadeUp(reduced),
        modifier = modifier,
    ) {
        content()
    }
}

/**
 * Animasi masuk berurutan tanpa mengubah layout: hanya alpha dan geser
 * vertikal, jadi daftar gulir tidak melompat saat kartu muncul (Fase U3).
 * [index] menentukan giliran; dibatasi supaya daftar panjang tidak lambat.
 */
fun Modifier.pakarStaggerEnter(index: Int): Modifier = composed {
    val reduced = rememberReducedMotion()
    var visible by remember { mutableStateOf(reduced) }
    LaunchedEffect(Unit) {
        if (!reduced) {
            delay((index.coerceAtMost(10) * PakarTokens.DurationStaggerStep).toLong())
            visible = true
        }
    }
    val progress by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(PakarTokens.DurationNormal, easing = PakarMotion.EaseOut),
        label = "pakarStaggerEnter",
    )
    this.graphicsLayer {
        alpha = progress
        translationY = (1f - progress) * 24f
    }
}

/**
 * Ilustrasi berlanjut antar layar (Fase U4): gambar yang sama di hub,
 * overview, dan detail masuk membesar halus dari skala kecil dengan
 * spring, seolah ilustrasi yang sama diteruskan, bukan diganti.
 * Hanya alpha dan skala, layout tidak bergerak.
 */
fun Modifier.pakarImageEnter(): Modifier = composed {
    val reduced = rememberReducedMotion()
    var visible by remember { mutableStateOf(reduced) }
    LaunchedEffect(Unit) { visible = true }
    val progress by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = if (reduced) {
            tween(PakarTokens.DurationFast)
        } else {
            PakarMotion.springIndicator()
        },
        label = "pakarImageEnter",
    )
    this.graphicsLayer {
        alpha = progress.coerceIn(0f, 1f)
        val scale = if (reduced) 1f else 0.96f + 0.04f * progress
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Umpan balik sentuh hidup: skala turun halus saat ditekan,
 * kembali dengan spring. Tanpa ripple bawaan.
 */
fun Modifier.pakarPressable(
    enabled: Boolean = true,
    pressedScale: Float = 0.97f,
    onClick: () -> Unit,
): Modifier = composed {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val reduced = rememberReducedMotion()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled && !reduced) pressedScale else 1f,
        animationSpec = PakarMotion.springTouch(),
        label = "pakarPressScale",
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interaction,
            indication = null,
            enabled = enabled,
            onClick = onClick,
        )
}
