package id.ac.umpku.pakar.core.designsystem

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Satu-satunya sumber nilai visual PAKAR (Fase U0 plan-ui-ux.md).
 * Layar dan komponen mengambil dari sini, tidak membuat nilai sendiri.
 * Pola token mengikuti shadcn, skala spacing dan radius mengikuti Tailwind,
 * warna tetap pink PAKAR yang sudah dikenal pasien.
 */
object PakarTokens {
    // Warna
    val Primary = Color(0xFFC2185B)
    val PrimaryDark = Color(0xFF8C0032)
    val PrimarySoft = Color(0xFFE91E63)
    val PrimaryPastel = Color(0xFFFCE4EC)
    val PrimaryPastelSoft = Color(0xFFFFF0F5)
    val Background = Color(0xFFFFFBFD)
    val Surface = Color(0xFFFFFFFF)
    val SurfaceMuted = Color(0xFFFFF5F9)
    val TextPrimary = Color(0xFF2D1622)
    val TextSecondary = Color(0xFF6D4C5D)
    val TextMuted = Color(0xFF9A7B8A)
    val Outline = Color(0xFFF3C6D8)
    val OutlineSoft = Color(0xFFF9DEE9)
    val Success = Color(0xFF2E7D32)
    val SuccessPastel = Color(0xFFE6F4EA)
    val Warning = Color(0xFFB26A00)
    val WarningPastel = Color(0xFFFFF3E0)
    val Error = Color(0xFFB3261E)
    val ErrorPastel = Color(0xFFFDECEA)
    val Info = Color(0xFF1565C0)
    val InfoPastel = Color(0xFFE3F2FD)

    val HeroGradient: Brush
        get() = Brush.linearGradient(
            listOf(PrimaryDark, Primary, PrimarySoft),
        )

    val SoftGradient: Brush
        get() = Brush.verticalGradient(
            listOf(PrimaryPastel, Background),
        )

    // Radius: satu skala
    val RadiusSmall = 12.dp
    val RadiusMedium = 16.dp
    val RadiusLarge = 24.dp
    val RadiusPill = 99.dp

    val ShapeSmall = RoundedCornerShape(RadiusSmall)
    val ShapeMedium = RoundedCornerShape(RadiusMedium)
    val ShapeLarge = RoundedCornerShape(RadiusLarge)
    val ShapePill = RoundedCornerShape(RadiusPill)
    val ShapeTopSheet = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)

    // Spacing: skala 4 dp
    val Space1 = 4.dp
    val Space2 = 8.dp
    val Space3 = 12.dp
    val Space4 = 16.dp
    val Space5 = 20.dp
    val Space6 = 24.dp
    val Space8 = 32.dp
    val Space10 = 40.dp

    val ScreenPadding = 20.dp
    val ContentMaxWidth = 560.dp
    val WideMaxWidth = 720.dp
    // Lebar isi per jenis layar dan titik layar lebar (Fase U7 audit token)
    val AuthMaxWidth = 480.dp
    val ScreenContentMaxWidth = 640.dp
    val HeroContentMaxWidth = 420.dp
    val LogoMaxWidth = 220.dp
    val WideBreakpoint = 840.dp

    // Bayangan: halus berlapis ala shadcn
    val ElevationCard = 2.dp
    val ElevationRaised = 6.dp
    val ElevationFloating = 12.dp

    // Sentuh dan ukuran komponen
    val TouchTarget = 48.dp
    val ButtonHeight = 52.dp
    val InputHeight = 56.dp
    val IconSize = 24.dp
    val IconSizeSmall = 20.dp
    val BottomBarHeight = 72.dp
    // Lencana ikon satu skala di semua layar
    val BadgeSmall = 32.dp
    val BadgeCompact = 36.dp
    val BadgeMedium = 40.dp
    val BadgeLarge = 48.dp
    val ProgressBarHeight = 8.dp
    val BorderThin = 1.dp
    val BorderThick = 2.dp

    // Gerak: durasi satu skala (ms)
    const val DurationFast = 150
    const val DurationNormal = 300
    const val DurationSlow = 500
    const val DurationStaggerStep = 45
}

/** Nama lama dipertahankan, nilainya menunjuk token. */
object PakarColors {
    val Primary = PakarTokens.Primary
    val PrimaryDark = PakarTokens.PrimaryDark
    val PrimaryPastel = PakarTokens.PrimaryPastel
    val Background = PakarTokens.Background
    val Surface = PakarTokens.Surface
    val TextPrimary = PakarTokens.TextPrimary
    val TextSecondary = PakarTokens.TextSecondary
    val Outline = PakarTokens.Outline
    val Success = PakarTokens.Success
    val SuccessPastel = PakarTokens.SuccessPastel
    val Warning = PakarTokens.Warning
    val Error = PakarTokens.Error
}
