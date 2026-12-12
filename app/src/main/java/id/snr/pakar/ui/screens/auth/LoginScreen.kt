package id.snr.pakar.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MailOutline
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.snr.pakar.data.repository.AuthRepository
import id.snr.pakar.data.repository.GalatAkun
import id.snr.pakar.data.repository.HasilGoogle
import id.snr.pakar.domain.ValidasiAkun
import id.snr.pakar.ui.components.BannerGalat
import id.snr.pakar.ui.components.JenisIsian
import id.snr.pakar.ui.components.PAKARBackground
import id.snr.pakar.ui.components.PAKARButton
import id.snr.pakar.ui.components.PAKARTextButton
import id.snr.pakar.ui.components.PAKARTextField
import id.snr.pakar.ui.components.SectionCard
import id.snr.pakar.ui.components.PAKARTextButton
import id.snr.pakar.ui.components.munculBerurutan
import id.snr.pakar.ui.navigation.Route
import id.snr.pakar.ui.screens.pakarViewModel
import id.snr.pakar.ui.theme.AbuHangat
import id.snr.pakar.ui.theme.PAKARDimens
import id.snr.pakar.ui.theme.PutihKrem
import id.snr.pakar.ui.theme.Beige
import id.snr.pakar.ui.auth.GoogleAuthHelper
import id.snr.pakar.ui.auth.cariActivity
import id.snr.pakar.ui.screens.auth.TombolGoogle
import kotlinx.coroutines.launch

data class KeadaanLogin(
    val email: String = "",
    val kataSandi: String = "",
    val galatEmail: String? = null,
    val galatSandi: String? = null,
    val galat: String? = null,
    val memuat: Boolean = false,
    val tujuan: Route? = null,
)

class LoginViewModel(private val repo: AuthRepository) : ViewModel() {
    var keadaan by mutableStateOf(KeadaanLogin())
        private set

    fun ubahEmail(v: String) { keadaan = keadaan.copy(email = v, galatEmail = null, galat = null) }
    fun ubahSandi(v: String) { keadaan = keadaan.copy(kataSandi = v, galatSandi = null, galat = null) }

    fun masukGoogle(idToken: String) {
        if (keadaan.memuat) return
        keadaan = keadaan.copy(memuat = true, galat = null)
        viewModelScope.launch {
            repo.masukGoogle(idToken).fold(
                onSuccess = { hasil ->
                    keadaan = keadaan.copy(
                        memuat = false,
                        tujuan = when (hasil) {
                            is HasilGoogle.ProfilSiap -> Route.tujuanSetelahMasuk(hasil.profil)
                            is HasilGoogle.PerluPersetujuan -> Route.Consent
                        },
                    )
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

    fun galatGoogle(pesan: String) {
        keadaan = keadaan.copy(memuat = false, galat = pesan)
    }

    fun masuk() {
        if (keadaan.memuat) return
        val galatEmail = ValidasiAkun.email(keadaan.email)
        val galatSandi = if (keadaan.kataSandi.isEmpty()) "Kata sandi wajib diisi." else null
        if (galatEmail != null || galatSandi != null) {
            keadaan = keadaan.copy(galatEmail = galatEmail, galatSandi = galatSandi)
            return
        }
        keadaan = keadaan.copy(memuat = true, galat = null)
        viewModelScope.launch {
            repo.masuk(keadaan.email, keadaan.kataSandi).fold(
                onSuccess = { keadaan = keadaan.copy(memuat = false, tujuan = Route.tujuanSetelahMasuk(it)) },
                onFailure = { keadaan = keadaan.copy(memuat = false, galat = (it as? GalatAkun)?.pesan ?: GalatAkun.Server().pesan) },
            )
        }
    }
}

/** Layar Masuk (plan.md 4.6): email, kata sandi, tombol Masuk, tautan Daftar. */
@Composable
fun LoginScreen(
    onBerhasil: (Route) -> Unit,
    onDaftar: () -> Unit,
    onLupaSandi: () -> Unit = {},
) {
    val vm = pakarViewModel { LoginViewModel(it.authRepository) }
    LaunchedEffect(vm.keadaan.tujuan) { vm.keadaan.tujuan?.let(onBerhasil) }
    LoginKonten(
        keadaan = vm.keadaan,
        onEmail = vm::ubahEmail,
        onSandi = vm::ubahSandi,
        onMasuk = vm::masuk,
        onDaftar = onDaftar,
        onLupaSandi = onLupaSandi,
        onGoogle = { token -> vm.masukGoogle(token) },
        onGalatGoogle = vm::galatGoogle,
    )
}

@Composable
fun LoginKonten(
    keadaan: KeadaanLogin,
    onEmail: (String) -> Unit,
    onSandi: (String) -> Unit,
    onMasuk: () -> Unit,
    onDaftar: () -> Unit,
    modifier: Modifier = Modifier,
    onLupaSandi: () -> Unit = {},
    onGoogle: (String) -> Unit = {},
    onGalatGoogle: (String) -> Unit = {},
) {
    val fokus = LocalFocusManager.current
    val konteks = LocalContext.current
    val scope = rememberCoroutineScope()
    PAKARBackground(modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = PAKARDimens.TepiLayar, vertical = PAKARDimens.AntarBagian),
        ) {
            Spacer(Modifier.height(16.dp))
            UbinIkonAplikasi(Modifier.munculBerurutan(0))
            Spacer(Modifier.height(28.dp))
            KepalaFormulir(
                judul = "Masuk",
                keterangan = "Masuk ke akunmu untuk melanjutkan belajar bersama PAKAR.",
                urutanAwal = 1,
            )
            Spacer(Modifier.height(PAKARDimens.AntarBagian))
            SectionCard(Modifier.munculBerurutan(3)) {
                PAKARTextField(
                    value = keadaan.email,
                    onValueChange = onEmail,
                    label = "Email",
                    jenis = JenisIsian.EMAIL,
                    ikon = Icons.Rounded.MailOutline,
                    placeholder = "nama@email.com",
                    galat = keadaan.galatEmail,
                    enabled = !keadaan.memuat,
                )
                Spacer(Modifier.height(8.dp))
                PAKARTextField(
                    value = keadaan.kataSandi,
                    onValueChange = onSandi,
                    label = "Kata sandi",
                    jenis = JenisIsian.KATA_SANDI,
                    ikon = Icons.Rounded.Lock,
                    galat = keadaan.galatSandi,
                    enabled = !keadaan.memuat,
                    imeAction = ImeAction.Done,
                    onIme = {
                        fokus.clearFocus()
                        onMasuk()
                    },
                )
                PAKARTextButton(
                    text = "Lupa kata sandi?",
                    onClick = onLupaSandi,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
            Spacer(Modifier.height(16.dp))
            BannerGalat(keadaan.galat)
            Spacer(Modifier.height(16.dp))
            Column(
                modifier = Modifier.munculBerurutan(4),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PAKARButton(
                    text = "Masuk",
                    onClick = {
                        fokus.clearFocus()
                        onMasuk()
                    },
                    memuat = keadaan.memuat,
                    getar = true,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Belum punya akun?", style = MaterialTheme.typography.bodyMedium, color = AbuHangat)
                    PAKARTextButton(text = "Daftar", onClick = onDaftar, modifier = Modifier.padding(start = 2.dp))
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    androidx.compose.foundation.layout.Box(
                        Modifier.weight(1f).height(1.dp).background(Beige),
                    )
                    Text("atau", style = MaterialTheme.typography.bodySmall, color = AbuHangat)
                    androidx.compose.foundation.layout.Box(
                        Modifier.weight(1f).height(1.dp).background(Beige),
                    )
                }
                TombolGoogle(
                    onClick = {
                        val activity = konteks.cariActivity()
                        if (activity == null) {
                            onGalatGoogle("Tidak dapat membuka dialog Google Sign-In.")
                        } else {
                            scope.launch {
                                GoogleAuthHelper.idToken(activity).fold(
                                    onSuccess = onGoogle,
                                    onFailure = { e ->
                                        if (e !is GoogleAuthHelper.Dibatalkan) {
                                            onGalatGoogle(
                                                e.localizedMessage ?: "Gagal masuk dengan Google. Coba lagi.",
                                            )
                                        }
                                    },
                                )
                            }
                        }
                    },
                    memuat = keadaan.memuat,
                )
            }
            Spacer(Modifier.height(PAKARDimens.AntarBagian))
            LogoUmpku(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .munculBerurutan(5),
                lebar = 168.dp,
            )
        }
    }
}
