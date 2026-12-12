package id.snr.pakar.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.snr.pakar.data.repository.AuthRepository
import id.snr.pakar.data.repository.GalatAkun
import id.snr.pakar.domain.ValidasiAkun
import id.snr.pakar.ui.components.BannerGalat
import id.snr.pakar.ui.components.JenisIsian
import id.snr.pakar.ui.components.PAKARBackground
import id.snr.pakar.ui.components.PAKARButton
import id.snr.pakar.ui.components.PAKARTextButton
import id.snr.pakar.ui.components.PAKARTextField
import id.snr.pakar.ui.components.SectionCard
import id.snr.pakar.ui.components.munculBerurutan
import id.snr.pakar.ui.navigation.Route
import id.snr.pakar.ui.screens.pakarViewModel
import id.snr.pakar.ui.theme.AbuHangat
import id.snr.pakar.ui.theme.PAKARDimens
import kotlinx.coroutines.launch

data class KeadaanLogin(
    val email: String = "",
    val kataSandi: String = "",
    val galatEmail: String? = null,
    val galatSandi: String? = null,
    val galat: String? = null,
    val memuat: Boolean = false,
    val memuatGoogle: Boolean = false,
    val tujuan: Route? = null,
)

class LoginViewModel(private val repo: AuthRepository) : ViewModel() {
    var keadaan by mutableStateOf(KeadaanLogin())
        private set

    fun ubahEmail(v: String) { keadaan = keadaan.copy(email = v, galatEmail = null, galat = null) }
    fun ubahSandi(v: String) { keadaan = keadaan.copy(kataSandi = v, galatSandi = null, galat = null) }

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
                onFailure = {
                    // Akun tanpa profil/persetujuan (mis. dibuat lewat Google):
                    // selesaikan persetujuan dulu, sesi tidak dibuang.
                    keadaan = if (it is GalatAkun.PerluPersetujuan) {
                        keadaan.copy(memuat = false, tujuan = Route.Consent)
                    } else {
                        keadaan.copy(memuat = false, galat = (it as? GalatAkun)?.pesan ?: GalatAkun.Server().pesan)
                    }
                },
            )
        }
    }

    /** ID token Google dari Credential Manager ditukar ke sesi Supabase (revisi R4). */
    fun masukGoogle(idToken: String, nama: String?) {
        if (keadaan.memuat || keadaan.memuatGoogle) return
        keadaan = keadaan.copy(memuatGoogle = true, galat = null)
        viewModelScope.launch {
            repo.masukGoogle(idToken, nama).fold(
                onSuccess = { hasil ->
                    keadaan = keadaan.copy(
                        memuatGoogle = false,
                        tujuan = when (hasil) {
                            is AuthRepository.HasilMasukGoogle.Lengkap ->
                                Route.tujuanSetelahMasuk(hasil.profil)
                            // Pasien Google baru wajib menyetujui data dulu.
                            is AuthRepository.HasilMasukGoogle.PerluPersetujuan -> Route.Consent
                        },
                    )
                },
                onFailure = {
                    keadaan = keadaan.copy(
                        memuatGoogle = false,
                        galat = (it as? GalatAkun)?.pesan ?: GalatAkun.Server().pesan,
                    )
                },
            )
        }
    }

    fun galatGoogle(pesan: String) {
        keadaan = keadaan.copy(memuatGoogle = false, galat = pesan)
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
    val konteks = androidx.compose.ui.platform.LocalContext.current
    val lingkup = androidx.compose.runtime.rememberCoroutineScope()
    LaunchedEffect(vm.keadaan.tujuan) { vm.keadaan.tujuan?.let(onBerhasil) }
    LoginKonten(
        keadaan = vm.keadaan,
        onEmail = vm::ubahEmail,
        onSandi = vm::ubahSandi,
        onMasuk = vm::masuk,
        onDaftar = onDaftar,
        onLupaSandi = onLupaSandi,
        onGoogle = {
            lingkup.launch {
                when (val hasil = pilihAkunGoogle(konteks)) {
                    is HasilPilihGoogle.Berhasil -> vm.masukGoogle(hasil.idToken, hasil.nama)
                    HasilPilihGoogle.Dibatalkan -> Unit
                    is HasilPilihGoogle.Gagal -> vm.galatGoogle(hasil.pesan)
                }
            }
        },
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
    onGoogle: () -> Unit = {},
) {
    val fokus = LocalFocusManager.current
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
                // Revisi R4: lupa kata sandi jalan sendiri lewat email; tautan di
                // email membuka aplikasi ke layar kata sandi baru (deep link).
                PAKARTextButton(
                    text = "Lupa kata sandi?",
                    onClick = onLupaSandi,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
            Spacer(Modifier.height(16.dp))
            BannerGalat(keadaan.galat)
            Spacer(Modifier.height(16.dp))
            Column(
                modifier = Modifier.munculBerurutan(4),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TombolGoogle(
                    teks = "Masuk dengan Google",
                    onClick = {
                        fokus.clearFocus()
                        onGoogle()
                    },
                    enabled = !keadaan.memuat,
                    memuat = keadaan.memuatGoogle,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(Modifier.weight(1f).height(1.dp).background(AbuHangat.copy(alpha = 0.35f)))
                    Text("atau", style = MaterialTheme.typography.bodySmall, color = AbuHangat)
                    Box(Modifier.weight(1f).height(1.dp).background(AbuHangat.copy(alpha = 0.35f)))
                }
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
