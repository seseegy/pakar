package id.snr.pakar.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

/**
 * Skema warna PAKAR. Hanya ada versi terang: latar selalu krem, kartu putih krem
 * (plan.md bagian 4.1). Warna dinamis Android 12+ tidak dipakai agar tampilan sama
 * di semua HP.
 */
val PAKARColorScheme = lightColorScheme(
    primary = Anggur,
    onPrimary = Putih,
    primaryContainer = MerahMudaLembut,
    onPrimaryContainer = AnggurTua,
    inversePrimary = MerahMudaLembut,
    secondary = Terakota,
    onSecondary = Putih,
    secondaryContainer = MerahMudaLembut,
    onSecondaryContainer = CokelatTua,
    tertiary = HijauDaun,
    onTertiary = Putih,
    tertiaryContainer = LatarBenar,
    onTertiaryContainer = CokelatTua,
    background = KremHangat,
    onBackground = CokelatTua,
    surface = PutihKrem,
    onSurface = CokelatTua,
    surfaceVariant = KremHangat,
    onSurfaceVariant = AbuHangat,
    surfaceTint = Anggur,
    surfaceBright = PutihKrem,
    surfaceDim = KremHangat,
    surfaceContainerLowest = PutihKrem,
    surfaceContainerLow = PutihKrem,
    surfaceContainer = PutihKrem,
    surfaceContainerHigh = PutihKrem,
    surfaceContainerHighest = PutihKrem,
    inverseSurface = CokelatTua,
    inverseOnSurface = PutihKrem,
    // outline dipakai Material 3 untuk tepi kolom isian: perlu kontras cukup.
    outline = AbuHangat,
    // outlineVariant untuk garis hias: tepi kartu dan pemisah.
    outlineVariant = Beige,
)

/**
 * Tema PAKAR. [kurangiGerak] bawaannya mengikuti pengaturan "Hapus animasi" di HP;
 * pengujian boleh mengisinya langsung.
 */
@Composable
fun PAKARTheme(
    kurangiGerak: Boolean = rememberKurangiGerak(),
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalKurangiGerak provides kurangiGerak) {
        MaterialTheme(
            colorScheme = PAKARColorScheme,
            typography = PAKARTypography,
            shapes = PAKARShapes,
            content = content,
        )
    }
}
