package id.snr.pakar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import android.graphics.Color
import id.snr.pakar.ui.navigation.PAKARNavHost
import id.snr.pakar.ui.theme.PAKARTheme

/** Satu-satunya Activity. Seluruh layar adalah Compose, berpindah lewat [PAKARNavHost]. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Latar PAKAR selalu terang (krem): ikon status bar dan navigasi selalu gelap,
        // juga saat HP memakai mode gelap.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        setContent {
            PAKARTheme {
                PAKARNavHost()
            }
        }
    }
}
