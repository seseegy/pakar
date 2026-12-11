package id.snr.pakar.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import id.snr.pakar.R
import id.snr.pakar.ui.components.IllustrationCard
import id.snr.pakar.ui.components.PAKARButton
import id.snr.pakar.ui.components.PAKARSecondaryButton
import id.snr.pakar.ui.components.PAKARTopBar
import id.snr.pakar.ui.components.SectionCard
import id.snr.pakar.ui.navigation.Route
import id.snr.pakar.ui.theme.PAKARDimens
import id.snr.pakar.ui.theme.PAKARTheme

/**
 * Layar sementara untuk Tahap 1: memperlihatkan tema dan komponen dasar.
 * Diganti layar Splash sungguhan di Tahap 2.
 */
@Composable
fun KerangkaScreen(
    onBukaLayar: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = { PAKARTopBar(title = stringResource(R.string.app_name)) },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(PAKARDimens.TepiLayar),
            verticalArrangement = Arrangement.spacedBy(PAKARDimens.AntarKartu),
        ) {
            Text(
                text = "Halo",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = stringResource(R.string.app_full_name),
                style = MaterialTheme.typography.titleMedium,
            )
            IllustrationCard(
                imageRes = R.drawable.img_splash_welcome,
                contentDescription = null,
            )
            SectionCard(title = "Kerangka aplikasi") {
                Text(
                    text = "Tema, navigasi, dan komponen dasar sudah siap. " +
                        "Layar masuk, materi, dan kuis dibangun pada tahap berikutnya.",
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
            PAKARButton(text = "Buka Beranda", onClick = { onBukaLayar(Route.Home.pola) })
            PAKARSecondaryButton(text = "Buka Masuk", onClick = { onBukaLayar(Route.Login.pola) })
        }
    }
}

/** Layar pengganti untuk layar yang belum dibangun. */
@Composable
fun LayarSementara(
    judul: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = { PAKARTopBar(title = judul, onBack = onBack) },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(PAKARDimens.TepiLayar),
        ) {
            SectionCard {
                Text(
                    text = "Layar ini belum dibuat.",
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 411, heightDp = 891)
@Composable
private fun KerangkaScreenPreview() {
    PAKARTheme {
        KerangkaScreen(onBukaLayar = {})
    }
}
