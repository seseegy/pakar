package id.snr.pakar

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import android.graphics.Color
import id.snr.pakar.ui.auth.AuthDeepLink
import id.snr.pakar.ui.navigation.PAKARNavHost
import id.snr.pakar.ui.theme.PAKARTheme

/** Satu-satunya Activity. Seluruh layar adalah Compose, berpindah lewat [PAKARNavHost]. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        AuthDeepLink.terima(intent?.data)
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

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        AuthDeepLink.terima(intent.data)
    }
}
