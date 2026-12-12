package id.snr.pakar.ui.screens.auth

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.LockReset
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.snr.pakar.data.repository.AuthRepository
import id.snr.pakar.data.repository.GalatAkun
import id.snr.pakar.domain.ValidasiAkun
import id.snr.pakar.ui.auth.AuthDeepLink
import id.snr.pakar.ui.components.BannerGalat
import id.snr.pakar.ui.components.JenisIsian
import id.snr.pakar.ui.components.PAKARBackground
import id.snr.pakar.ui.components.PAKARButton
import id.snr.pakar.ui.components.PAKARTextField
import id.snr.pakar.ui.components.PAKARTopBar
import id.snr.pakar.ui.components.SectionCard
import id.snr.pakar.ui.components.geserLayarMaju
import id.snr.pakar.ui.components.munculBerurutan
import id.snr.pakar.ui.screens.pakarViewModel
import id.snr.pakar.ui.theme.AbuHangat
import id.snr.pakar.ui.theme.BayanganTombol
import id.snr.pakar.ui.theme.GradasiAnggur
import id.snr.pakar.ui.theme.PAKARDimens
import id.snr.pakar.ui.theme.Putih
import kotlinx.coroutines.launch

data class KeadaanResetSandi(
    val baru: String = "",
    val ulang: String = "",
    val galatBaru: String? = null,
    val galatUlang: String? = null,
    val galat: String? = null,
    val memuat: Boolean = false,
    val berhasil: Boolean = false,
)

class ResetSandiViewModel(private val repo: AuthRepository) : ViewModel() {
    private val token: String? = AuthDeepLink.ambil()?.accessToken
    private val pesanAwal: String? = AuthDeepLink.ambil()?.pesanGalat
    var keadaan by mutableStateOf(
        KeadaanResetSandi(galat = if (token == null) pesanAwal ?: "Tautan pemulihan tidak valid." else null),
    )
        private set

    fun ubahBaru(v: String) { keadaan = keadaan.copy(baru = v, galatBaru = null, galat = null) }
    fun ubahUlang(v: String) { keadaan = keadaan.copy(ulang = v, galatUlang = null, galat = null) }

    fun simpan() {
        if (keadaan.memuat || keadaan.berhasil) return
        val gBaru = ValidasiAkun.kataSandi(keadaan.baru)
        val gUlang = ValidasiAkun.ulangiKataSandi(keadaan.ulang, keadaan.baru)
        if (gBaru != null || gUlang != null) {
            keadaan = keadaan.copy(galatBaru = gBaru, galatUlang = gUlang)
            return
        }
        val t = token ?: return
        keadaan = keadaan.copy(memuat = true, galat = null)
        viewModelScope.launch {
            repo.resetKataSandi(t, keadaan.baru).fold(
                onSuccess = {
                    // Jangan tinggalkan sesi akun lama di HP setelah reset dari tautan.
                    repo.keluar()
                    AuthDeepLink.bersihkan()
                    keadaan = KeadaanResetSandi(berhasil = true)
                },
                onFailure = {
                    keadaan = keadaan.copy(
                        memuat = false,
                        galat = (it as? GalatAkun)?.pesan ?: GalatAkun.Server().pesan,
                    )
                },
            )
        }
    }
}

/** Layar kata sandi baru yang dibuka dari tautan pemulihan email. */
@Composable
fun ResetPasswordScreen(onSelesai: () -> Unit, onBatal: () -> Unit) {
    val vm = pakarViewModel { ResetSandiViewModel(it.authRepository) }
    LaunchedEffect(vm.keadaan.berhasil) { if (vm.keadaan.berhasil) onSelesai() }
    ResetPasswordKonten(
        keadaan = vm.keadaan,
        onBaru = vm::ubahBaru,
        onUlang = vm::ubahUlang,
        onSimpan = vm::simpan,
        onSelesai = onSelesai,
        onBatal = onBatal,
    )
}

@Composable
fun ResetPasswordKonten(
    keadaan: KeadaanResetSandi,
    onBaru: (String) -> Unit,
    onUlang: (String) -> Unit,
    onSimpan: () -> Unit,
    onSelesai: () -> Unit,
    onBatal: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val fokus = LocalFocusManager.current
    PAKARBackground(modifier) {
        Column(Modifier.fillMaxSize()) {
            PAKARTopBar(title = "Kata sandi baru", onBack = onBatal)
            AnimatedContent(
                targetState = keadaan.berhasil,
                modifier = Modifier.weight(1f),
                transitionSpec = { geserLayarMaju() },
                label = "resetSandi",
            ) { berhasil ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = PAKARDimens.TepiLayar)
                        .padding(top = 8.dp, bottom = PAKARDimens.AntarBagian),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    if (berhasil) {
                        Spacer(Modifier.height(24.dp))
                        Box(
                            modifier = Modifier
                                .size(96.dp)
                                .shadow(18.dp, CircleShape, ambientColor = BayanganTombol, spotColor = BayanganTombol)
                                .background(GradasiAnggur, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.LockReset, contentDescription = null, tint = Putih, modifier = Modifier.size(44.dp))
                        }
                        Spacer(Modifier.height(16.dp))
                        Text(
                            text = "Kata sandi diganti",
                            modifier = Modifier.semantics { heading() },
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = "Masuk kembali dengan kata sandi baru.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = AbuHangat,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(16.dp))
                        PAKARButton(text = "Masuk", onClick = onSelesai)
                    } else {
                        Text(
                            text = "Buat kata sandi baru",
                            modifier = Modifier
                                .fillMaxWidth()
                                .munculBerurutan(0)
                                .semantics { heading() },
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Masukkan kata sandi baru untuk akunmu.",
                            modifier = Modifier.fillMaxWidth().munculBerurutan(1),
                            style = MaterialTheme.typography.bodyLarge,
                            color = AbuHangat,
                        )
                        Spacer(Modifier.height(PAKARDimens.AntarBagian))
                        SectionCard(Modifier.munculBerurutan(2)) {
                            PAKARTextField(
                                value = keadaan.baru,
                                onValueChange = onBaru,
                                label = "Kata sandi baru",
                                jenis = JenisIsian.KATA_SANDI_BARU,
                                ikon = Icons.Rounded.Key,
                                galat = keadaan.galatBaru,
                                bantuan = "Minimal ${ValidasiAkun.PANJANG_SANDI_MIN} karakter.",
                                enabled = !keadaan.memuat,
                            )
                            Spacer(Modifier.height(10.dp))
                            PAKARTextField(
                                value = keadaan.ulang,
                                onValueChange = onUlang,
                                label = "Ulangi kata sandi baru",
                                jenis = JenisIsian.KATA_SANDI_BARU,
                                ikon = Icons.Rounded.Key,
                                galat = keadaan.galatUlang,
                                enabled = !keadaan.memuat,
                                imeAction = ImeAction.Done,
                                onIme = {
                                    fokus.clearFocus()
                                    onSimpan()
                                },
                            )
                        }
                        Spacer(Modifier.height(16.dp))
                        BannerGalat(keadaan.galat)
                        Spacer(Modifier.height(16.dp))
                        PAKARButton(
                            text = "Simpan kata sandi",
                            onClick = {
                                fokus.clearFocus()
                                onSimpan()
                            },
                            memuat = keadaan.memuat,
                            getar = true,
                        )
                    }
                }
            }
        }
    }
}
