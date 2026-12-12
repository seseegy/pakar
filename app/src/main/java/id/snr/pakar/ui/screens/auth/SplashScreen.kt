package id.snr.pakar.ui.screens.auth

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.snr.pakar.R
import id.snr.pakar.data.repository.AuthRepository
import id.snr.pakar.data.repository.GalatAkun
import id.snr.pakar.ui.components.geserNaik
import id.snr.pakar.ui.components.IllustrationCard
import id.snr.pakar.ui.components.InfoNote
import id.snr.pakar.ui.components.PAKARBackground
import id.snr.pakar.ui.components.PAKARButton
import id.snr.pakar.ui.components.munculBerurutan
import id.snr.pakar.ui.navigation.Route
import id.snr.pakar.ui.screens.pakarViewModel
import id.snr.pakar.ui.theme.AbuHangat
import id.snr.pakar.ui.theme.PAKARDimens
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** Keadaan layar Splash. */
sealed interface KeadaanSplash {
    data object Memuat : KeadaanSplash
    data class Galat(val pesan: String, val bisaCobaLagi: Boolean) : KeadaanSplash
}

/**
 * Splash (plan.md 2.5 dan 4.5): memeriksa sesi tersimpan, lalu mengarahkan ke Login,
 * panduan/beranda (pasien), atau dashboard (admin).
 */
class SplashViewModel(
    private val repo: AuthRepository,
    private val jedaMinimum: Long = 1_200,
) : ViewModel() {
    var keadaan by mutableStateOf<KeadaanSplash>(KeadaanSplash.Memuat)
        private set
    var tujuan by mutableStateOf<Route?>(null)
        private set

    init {
        periksa(pertama = true)
    }

    fun cobaLagi() = periksa(pertama = false)

    private fun periksa(pertama: Boolean) {
        keadaan = KeadaanSplash.Memuat
        viewModelScope.launch {
            val mulai = System.currentTimeMillis()
            val hasil = tentukanTujuan()
            // Jeda singkat agar logo dan ilustrasi sempat terlihat, hanya saat pertama dibuka.
            val sisa = if (pertama) jedaMinimum - (System.currentTimeMillis() - mulai) else 0L
            if (sisa > 0) delay(sisa)
            hasil.fold(
                onSuccess = { tujuan = it },
                onFailure = {
                    val g = it as? GalatAkun ?: GalatAkun.Server()
                    keadaan = KeadaanSplash.Galat(g.pesan, bisaCobaLagi = g !is GalatAkun.BelumDikonfigurasi)
                },
            )
        }
    }

    private suspend fun tentukanTujuan(): Result<Route> {
        repo.sesi.first() ?: return Result.success(Route.Login)
        return repo.muatProfil().fold(
            onSuccess = { Result.success(Route.tujuanSetelahMasuk(it)) },
            onFailure = {
                when (it) {
                    is GalatAkun.SesiBerakhir -> Result.success(Route.Login)
                    is GalatAkun.ProfilTidakLengkap -> {
                        // Akun Google/email yang sudah punya sesi tetapi belum punya profil
                        // diarahkan ke persetujuan, bukan dipaksa masuk ulang.
                        val sesi = repo.sesi.first()
                        Result.success(if (sesi?.fullName != null) Route.Consent else Route.Login)
                    }
                    else -> Result.failure(it)
                }
            },
        )
    }
}

@Composable
fun SplashScreen(onSelesai: (Route) -> Unit) {
    val vm = pakarViewModel { SplashViewModel(it.authRepository) }
    LaunchedEffect(vm.tujuan) { vm.tujuan?.let(onSelesai) }
    SplashKonten(keadaan = vm.keadaan, onCobaLagi = vm::cobaLagi)
}

@Composable
fun SplashKonten(
    keadaan: KeadaanSplash,
    onCobaLagi: () -> Unit,
    modifier: Modifier = Modifier,
) {
    PAKARBackground(modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = PAKARDimens.TepiLayar, vertical = PAKARDimens.AntarBagian),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(12.dp))
            LogoUmpku(Modifier.munculBerurutan(0), lebar = 248.dp)
            Spacer(Modifier.height(28.dp))
            IllustrationCard(
                imageRes = R.drawable.img_splash_welcome,
                contentDescription = "Dua perempuan tersenyum berdampingan",
                modifier = Modifier.munculBerurutan(1),
            )
            Spacer(Modifier.height(32.dp))
            Text(
                text = stringResource(R.string.app_name),
                modifier = Modifier
                    .munculBerurutan(2)
                    .semantics { heading() },
                style = MaterialTheme.typography.displaySmall.copy(fontSize = 44.sp, lineHeight = 52.sp, letterSpacing = 1.sp),
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.app_full_name),
                modifier = Modifier.munculBerurutan(3),
                style = MaterialTheme.typography.bodyLarge,
                color = AbuHangat,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(32.dp))
            AnimatedContent(
                targetState = keadaan,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .munculBerurutan(4),
                contentAlignment = Alignment.Center,
                transitionSpec = { geserNaik() },
                label = "keadaanSplash",
            ) { k ->
                when (k) {
                    KeadaanSplash.Memuat -> Box(Modifier.fillMaxWidth().heightIn(min = 56.dp), contentAlignment = Alignment.Center) {
                        TitikMemuat()
                    }
                    is KeadaanSplash.Galat -> Column(verticalArrangement = Arrangement.spacedBy(PAKARDimens.AntarKartu)) {
                        InfoNote(text = k.pesan)
                        if (k.bisaCobaLagi) PAKARButton(text = "Coba lagi", onClick = onCobaLagi)
                    }
                }
            }
        }
    }
}
