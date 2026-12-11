package id.snr.pakar.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import id.snr.pakar.R
import id.snr.pakar.ui.components.HeroCard
import id.snr.pakar.ui.components.IllustrationCard
import id.snr.pakar.ui.components.InfoNote
import id.snr.pakar.ui.components.PAKARBackground
import id.snr.pakar.ui.components.PAKARButton
import id.snr.pakar.ui.components.PAKARSecondaryButton
import id.snr.pakar.ui.components.PAKARTopBar
import id.snr.pakar.ui.components.SectionCard
import id.snr.pakar.ui.components.munculBerurutan
import id.snr.pakar.ui.navigation.Route
import id.snr.pakar.ui.theme.PAKARDimens
import id.snr.pakar.ui.theme.PAKARTheme

/**
 * Layar contoh Tahap 1/1B: memperlihatkan tema dan komponen premium.
 * Diganti layar Splash sungguhan di Tahap 2.
 */
@Composable
fun KerangkaScreen(
    onBukaLayar: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val gulir = rememberScrollState()
    PAKARBackground(modifier) {
        Column(Modifier.fillMaxSize()) {
            PAKARTopBar(
                title = stringResource(R.string.app_name),
                terguling = gulir.value > 0,
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(gulir)
                    .navigationBarsPadding()
                    .padding(horizontal = PAKARDimens.TepiLayar)
                    .padding(top = 8.dp, bottom = PAKARDimens.AntarBagian),
                verticalArrangement = Arrangement.spacedBy(PAKARDimens.AntarKartu + 4.dp),
            ) {
                Text(
                    text = "Halo",
                    modifier = Modifier.munculBerurutan(0),
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                HeroCard(Modifier.munculBerurutan(1)) {
                    Text(
                        text = "SELAMAT DATANG DI",
                        style = MaterialTheme.typography.labelMedium,
                        color = LocalContentColor.current.copy(alpha = 0.85f),
                    )
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineLarge,
                    )
                    Text(
                        text = stringResource(R.string.app_full_name),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
                IllustrationCard(
                    imageRes = R.drawable.img_splash_welcome,
                    contentDescription = null,
                    modifier = Modifier.munculBerurutan(2),
                )
                SectionCard(
                    title = "Kerangka aplikasi",
                    overline = "Tahap 1B",
                    modifier = Modifier.munculBerurutan(3),
                ) {
                    Text(
                        text = "Tema, navigasi, dan komponen dasar sudah siap. " +
                            "Layar masuk, materi, dan kuis dibangun pada tahap berikutnya.",
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
                InfoNote(
                    text = "PAKAR adalah media edukasi, bukan alat diagnosis.",
                    modifier = Modifier.munculBerurutan(4),
                )
                Spacer(Modifier.height(4.dp))
                Column(
                    modifier = Modifier.munculBerurutan(5),
                    verticalArrangement = Arrangement.spacedBy(PAKARDimens.AntarKartu),
                ) {
                    PAKARButton(
                        text = "Buka Beranda",
                        onClick = { onBukaLayar(Route.Home.pola) },
                        getar = true,
                    )
                    PAKARSecondaryButton(
                        text = "Buka Masuk",
                        onClick = { onBukaLayar(Route.Login.pola) },
                    )
                }
            }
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
    PAKARBackground(modifier) {
        Column(Modifier.fillMaxSize()) {
            PAKARTopBar(title = judul, onBack = onBack)
            Column(
                modifier = Modifier.padding(PAKARDimens.TepiLayar),
                verticalArrangement = Arrangement.spacedBy(PAKARDimens.AntarKartu),
            ) {
                SectionCard(modifier = Modifier.munculBerurutan(0)) {
                    Text(
                        text = "Layar ini belum dibuat.",
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 411, heightDp = 891)
@Composable
private fun KerangkaScreenPreview() {
    PAKARTheme(kurangiGerak = true) {
        KerangkaScreen(onBukaLayar = {})
    }
}
