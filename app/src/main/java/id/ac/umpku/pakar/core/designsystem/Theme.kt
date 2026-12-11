package id.ac.umpku.pakar.core.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import id.ac.umpku.pakar.R

// Palet dipertahankan dari aplikasi lama agar pasien tidak asing.
// Lihat docs/plan.md bagian 5.1.
object PakarColors {
    val Primary = Color(0xFFC2185B)
    val PrimaryDark = Color(0xFF8C0032)
    val PrimaryPastel = Color(0xFFFCE4EC)
    val Background = Color(0xFFFFFBFD)
    val Surface = Color(0xFFFFFFFF)
    val TextPrimary = Color(0xFF2D1622)
    val TextSecondary = Color(0xFF6D4C5D)
    val Outline = Color(0xFFF3C6D8)
    val Success = Color(0xFF2E7D32)
    val SuccessPastel = Color(0xFFE6F4EA)
    val Warning = Color(0xFFB26A00)
    val Error = Color(0xFFB3261E)
}

private val PakarColorScheme = lightColorScheme(
    primary = PakarColors.Primary,
    onPrimary = Color.White,
    primaryContainer = PakarColors.PrimaryPastel,
    onPrimaryContainer = PakarColors.PrimaryDark,
    secondary = PakarColors.PrimaryDark,
    background = PakarColors.Background,
    onBackground = PakarColors.TextPrimary,
    surface = PakarColors.Surface,
    onSurface = PakarColors.TextPrimary,
    onSurfaceVariant = PakarColors.TextSecondary,
    outline = PakarColors.Outline,
    error = PakarColors.Error,
)

// Satu file per keluarga font dari aplikasi lama, dipetakan satu bobot saja.
// Bobot lain disintesis Compose; lihat docs/flaky.md butir font.
val PoppinsFontFamily = FontFamily(Font(R.font.poppins, FontWeight.Normal))
val InterFontFamily = FontFamily(Font(R.font.inter, FontWeight.Normal))

private val PakarTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold,
        fontSize = 32.sp, lineHeight = 40.sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = PoppinsFontFamily, fontWeight = FontWeight.Bold,
        fontSize = 24.sp, lineHeight = 32.sp,
    ),
    titleLarge = TextStyle(
        fontFamily = PoppinsFontFamily, fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp, lineHeight = 28.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = PoppinsFontFamily, fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp, lineHeight = 24.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = InterFontFamily, fontSize = 16.sp, lineHeight = 24.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = InterFontFamily, fontSize = 14.sp, lineHeight = 21.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = InterFontFamily, fontSize = 12.sp, lineHeight = 17.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = PoppinsFontFamily, fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp, lineHeight = 20.sp,
    ),
)

@Composable
fun PakarTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PakarColorScheme,
        typography = PakarTypography,
        content = content,
    )
}
