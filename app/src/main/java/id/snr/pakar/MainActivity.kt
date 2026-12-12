package id.snr.pakar

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import android.graphics.Color
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import id.snr.pakar.domain.TautanAuth
import id.snr.pakar.domain.bacaTautanAuth
import id.snr.pakar.ui.navigation.PAKARNavHost
import id.snr.pakar.ui.theme.PAKARTheme

/** Satu-satunya Activity. Seluruh layar adalah Compose, berpindah lewat [PAKARNavHost]. */
class MainActivity : ComponentActivity() {
    /** Tautan auth dari email (reset kata sandi); token tidak disimpan ke disk/bundle. */
    private var tautanAuth by mutableStateOf<TautanAuth>(TautanAuth.Bukan)

    override fun onCreate(savedInstanceState: Bundle?) {
        // Latar PAKAR selalu terang (krem): ikon status bar dan navigasi selalu gelap,
        // juga saat HP memakai mode gelap.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        tautanAuth = bacaTautanAuth(intent?.dataString)
        setContent {
            PAKARTheme {
                PAKARNavHost(tautanAuth = tautanAuth)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        tautanAuth = bacaTautanAuth(intent.dataString)
    }
}
