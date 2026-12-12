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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MailOutline
import androidx.compose.material.icons.rounded.PersonOutline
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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.snr.pakar.data.repository.AuthRepository
import id.snr.pakar.data.repository.GalatAkun
import id.snr.pakar.domain.TeksPersetujuan
import id.snr.pakar.domain.ValidasiAkun
import id.snr.pakar.ui.components.tergulirLebihDari
import id.snr.pakar.ui.components.BannerGalat
import id.snr.pakar.ui.components.JenisIsian
import id.snr.pakar.ui.components.KotakCentang
import id.snr.pakar.ui.components.PAKARBackground
import id.snr.pakar.ui.components.PAKARButton
import id.snr.pakar.ui.components.PAKARTextButton
import id.snr.pakar.ui.components.PAKARTextField
import id.snr.pakar.ui.components.PAKARTopBar
import id.snr.pakar.ui.components.SectionCard
import id.snr.pakar.ui.components.munculBerurutan
import id.snr.pakar.ui.navigation.Route
import id.snr.pakar.ui.screens.pakarViewModel
import id.snr.pakar.ui.theme.AbuHangat
import id.snr.pakar.ui.theme.Beige
import id.snr.pakar.ui.theme.CokelatTua
import id.snr.pakar.ui.theme.PAKARDimens
import kotlinx.coroutines.launch

data class KeadaanRegister(
    val nama: String = "",
    val email: String = "",
    val kataSandi: String = "",
    val setuju: Boolean = false,
    val galatNama: String? = null,
    val galatEmail: String? = null,
    val galatSandi: String? = null,
    val galat: String? = null,
    val memuat: Boolean = false,
    val memuatGoogle: Boolean = false,
    val tujuan: Route? = null,
) {
    /** plan.md 4.6 dan PROJECT.md 7: tombol Daftar nonaktif sampai kotak dicentang. */
    val bisaDaftar: Boolean get() = setuju && !memuat
}

class RegisterViewModel(private val repo: AuthRepository) : ViewModel() {
    var keadaan by mutableStateOf(KeadaanRegister())
        private set

    fun ubahNama(v: String) { keadaan = keadaan.copy(nama = v, galatNama = null, galat = null) }
    fun ubahEmail(v: String) { keadaan = keadaan.copy(email = v, galatEmail = null, galat = null) }
    fun ubahSandi(v: String) { keadaan = keadaan.copy(kataSandi = v, galatSandi = null, galat = null) }
    fun ubahSetuju(v: Boolean) { keadaan = keadaan.copy(setuju = v, galat = null) }

    fun daftar() {
        if (!keadaan.bisaDaftar) return
        val gNama = ValidasiAkun.nama(keadaan.nama)
        val gEmail = ValidasiAkun.email(keadaan.email)
        val gSandi = ValidasiAkun.kataSandi(keadaan.kataSandi)
        if (gNama != null || gEmail != null || gSandi != null) {
            keadaan = keadaan.copy(galatNama = gNama, galatEmail = gEmail, galatSandi = gSandi)
            return
        }
        keadaan = keadaan.copy(memuat = true, galat = null)
        viewModelScope.launch {
            repo.daftar(keadaan.nama, keadaan.email, keadaan.kataSandi).fold(
                onSuccess = { keadaan = keadaan.copy(memuat = false, tujuan = Route.tujuanSetelahMasuk(it)) },
                onFailure = { keadaan = keadaan.copy(memuat = false, galat = (it as? GalatAkun)?.pesan ?: GalatAkun.Server().pesan) },
            )
        }
    }

    /**
     * Daftar dengan Google (revisi R4): hanya setelah persetujuan dicentang,
     * jadi profil pasien baru boleh langsung dibuat dengan waktu persetujuan.
     */
    fun daftarGoogle(idToken: String, nama: String?) {
        if (!keadaan.setuju || keadaan.memuat || keadaan.memuatGoogle) return
        keadaan = keadaan.copy(memuatGoogle = true, galat = null)
        viewModelScope.launch {
            repo.masukGoogle(idToken, nama, sudahSetuju = true).fold(
                onSuccess = { hasil ->
                    keadaan = keadaan.copy(
                        memuatGoogle = false,
                        tujuan = when (hasil) {
                            is AuthRepository.HasilMasukGoogle.Lengkap ->
                                Route.tujuanSetelahMasuk(hasil.profil)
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

/**
 * Layar Daftar (plan.md 4.6): nama lengkap, email, kata sandi, teks persetujuan, kotak
 * centang wajib, tombol Daftar.
 */
@Composable
fun RegisterScreen(
    onBerhasil: (Route) -> Unit,
    onKembali: () -> Unit,
    onMasuk: () -> Unit,
) {
    val vm = pakarViewModel { RegisterViewModel(it.authRepository) }
    val konteks = androidx.compose.ui.platform.LocalContext.current
    val lingkup = androidx.compose.runtime.rememberCoroutineScope()
    LaunchedEffect(vm.keadaan.tujuan) { vm.keadaan.tujuan?.let(onBerhasil) }
    RegisterKonten(
        keadaan = vm.keadaan,
        onNama = vm::ubahNama,
        onEmail = vm::ubahEmail,
        onSandi = vm::ubahSandi,
        onSetuju = vm::ubahSetuju,
        onDaftar = vm::daftar,
        onKembali = onKembali,
        onMasuk = onMasuk,
        onGoogle = {
            lingkup.launch {
                when (val hasil = pilihAkunGoogle(konteks)) {
                    is HasilPilihGoogle.Berhasil -> vm.daftarGoogle(hasil.idToken, hasil.nama)
                    HasilPilihGoogle.Dibatalkan -> Unit
                    is HasilPilihGoogle.Gagal -> vm.galatGoogle(hasil.pesan)
                }
            }
        },
    )
}

@Composable
fun RegisterKonten(
    keadaan: KeadaanRegister,
    onNama: (String) -> Unit,
    onEmail: (String) -> Unit,
    onSandi: (String) -> Unit,
    onSetuju: (Boolean) -> Unit,
    onDaftar: () -> Unit,
    onKembali: () -> Unit,
    onMasuk: () -> Unit,
    modifier: Modifier = Modifier,
    onGoogle: () -> Unit = {},
) {
    val fokus = LocalFocusManager.current
    val gulir = rememberScrollState()
    PAKARBackground(modifier) {
        Column(Modifier.fillMaxSize()) {
            PAKARTopBar(title = "Daftar", onBack = onKembali, terguling = gulir.tergulirLebihDari())
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(gulir)
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = PAKARDimens.TepiLayar)
                    .padding(top = 8.dp, bottom = PAKARDimens.AntarBagian),
            ) {
                KepalaFormulir(
                    judul = "Buat akun",
                    keterangan = "Isi data dirimu, lalu baca dan setujui penggunaan data penelitian.",
                )
                Spacer(Modifier.height(PAKARDimens.AntarBagian))
                SectionCard(Modifier.munculBerurutan(2)) {
                    PAKARTextField(
                        value = keadaan.nama,
                        onValueChange = onNama,
                        label = "Nama lengkap",
                        jenis = JenisIsian.NAMA,
                        ikon = Icons.Rounded.PersonOutline,
                        galat = keadaan.galatNama,
                        enabled = !keadaan.memuat,
                    )
                    Spacer(Modifier.height(8.dp))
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
                        jenis = JenisIsian.KATA_SANDI_BARU,
                        ikon = Icons.Rounded.Lock,
                        bantuan = "Minimal ${ValidasiAkun.PANJANG_SANDI_MIN} karakter.",
                        galat = keadaan.galatSandi,
                        enabled = !keadaan.memuat,
                        imeAction = ImeAction.Done,
                        onIme = { fokus.clearFocus() },
                    )
                }
                Spacer(Modifier.height(PAKARDimens.AntarKartu + 4.dp))
                KartuPersetujuan(
                    setuju = keadaan.setuju,
                    onSetuju = onSetuju,
                    modifier = Modifier.munculBerurutan(3),
                )
                Spacer(Modifier.height(16.dp))
                BannerGalat(keadaan.galat)
                Spacer(Modifier.height(16.dp))
                Column(
                    modifier = Modifier.munculBerurutan(4),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    TombolGoogle(
                        text = "Daftar dengan Google",
                        onClick = {
                            fokus.clearFocus()
                            onGoogle()
                        },
                        enabled = keadaan.setuju && !keadaan.memuat,
                        memuat = keadaan.memuatGoogle,
                    )
                    PAKARButton(
                        text = "Daftar",
                        onClick = {
                            fokus.clearFocus()
                            onDaftar()
                        },
                        enabled = keadaan.setuju,
                        memuat = keadaan.memuat,
                        getar = true,
                    )
                    if (!keadaan.setuju) {
                        Text(
                            text = "Centang persetujuan di atas untuk mengaktifkan tombol Daftar.",
                            modifier = Modifier.fillMaxWidth(),
                            style = MaterialTheme.typography.bodySmall,
                            color = AbuHangat,
                            textAlign = TextAlign.Center,
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Sudah punya akun?", style = MaterialTheme.typography.bodyMedium, color = AbuHangat)
                        PAKARTextButton(text = "Masuk", onClick = onMasuk, modifier = Modifier.padding(start = 2.dp))
                    }
                }
            }
        }
    }
}

/** Teks persetujuan penggunaan data (PROJECT.md 7) dan kotak centang wajib. */
@Composable
internal fun KartuPersetujuan(
    setuju: Boolean,
    onSetuju: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    SectionCard(modifier = modifier, title = TeksPersetujuan.JUDUL, overline = "Wajib dibaca") {
        Text(TeksPersetujuan.PEMBUKA, style = MaterialTheme.typography.bodyMedium, color = CokelatTua)
        TeksPersetujuan.BAGIAN.forEach { (judul, isi) ->
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("$judul: ") }
                    append(isi)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = CokelatTua,
            )
        }
        Text(TeksPersetujuan.PENUTUP, style = MaterialTheme.typography.bodyMedium, color = CokelatTua)
        Box(
            Modifier
                .padding(vertical = 4.dp)
                .fillMaxWidth()
                .height(1.dp)
                .background(Beige),
        )
        KotakCentang(dicentang = setuju, onUbah = onSetuju, teks = TeksPersetujuan.KOTAK_CENTANG)
    }
}
