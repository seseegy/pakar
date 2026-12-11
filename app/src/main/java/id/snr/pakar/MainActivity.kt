package id.snr.pakar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import id.snr.pakar.ui.navigation.PAKARNavHost
import id.snr.pakar.ui.theme.PAKARTheme

/** Satu-satunya Activity. Seluruh layar adalah Compose, berpindah lewat [PAKARNavHost]. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            PAKARTheme {
                PAKARNavHost()
            }
        }
    }
}
