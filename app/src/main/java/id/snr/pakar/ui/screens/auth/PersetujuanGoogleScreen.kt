package id.snr.pakar.ui.screens.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.style.TextAlign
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
import id.snr.pakar.ui.components.tergulirLebihDari
import id.snr.pakar.ui.components.PAKARTopBar
import id.snr.pakar.ui.navigation.Route
import id.snr.pakar.ui.screens.pakarViewModel
import id.snr.pakar.ui.theme.AbuHangat
import id.snr.pakar.ui.theme.PAKARDimens
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class KeadaanPersetujuanGoogle(
    val nama: String = "",
    val setuju: Boolean = false,
    val galatNama: String? = null,
    val galat: String? = null,
    val memuat: Boolean = false,
    val tujuan: Route? = null,
    val keluar: Boolean = false,
) {
    val bisaLanjut: Boolean get() = setuju && !memuat
}

/**
 * Persetujuan pasien Google baru (revisi R4): profil baru dibuat hanya setelah
 * kotak persetujuan dicentang, sama seperti pasien email. Nama awal dari akun
 * Google dan bisa diubah.
 */
class PersetujuanGoogleViewModel(private val repo: AuthRepository) : ViewModel() {
    var keadaan by mutableStateOf(KeadaanPersetujuanGoogle())
        private set

    init {
        viewModelScope.launch {
            val namaGoogle = repo.sesi.first()?.fullName
            if (!namaGoogle.isNullOrBlank() && keadaan.nama.isBlank()) {
                keadaan = keadaan.copy(nama = namaGoogle)
            }
        }
    }

    fun ubahNama(v: String) { keadaan = keadaan.copy(nama = v, galatNama = null, galat = null) }
    fun ubahSetuju(v: Boolean) { keadaan = keadaan.copy(setuju = v, galat = null) }

    fun lanjut() {
        if (!keadaan.bisaLanjut) return
        val gNama = ValidasiAkun.nama(keadaan.nama)
        if (gNama != null) {
            keadaan = keadaan.copy(galatNama = gNama)
            return
        }
        keadaan = keadaan.copy(memuat = true, galat = null)
        viewModelScope.launch {
            repo.selesaikanPersetujuanGoogle(keadaan.nama).fold(
                onSuccess = { keadaan = keadaan.copy(memuat = false, tujuan = Route.tujuanSetelahMasuk(it)) },
                onFailure = {
                    keadaan = keadaan.copy(
                        memuat = false,
                        galat = (it as? GalatAkun)?.pesan ?: GalatAkun.Server().pesan,
                    )
                },
            )
        }
    }

    fun batal() {
        if (keadaan.memuat) return
        keadaan = keadaan.copy(memuat = true)
        viewModelScope.launch {
            repo.keluar()
            keadaan = keadaan.copy(memuat = false, keluar = true)
        }
    }
}

@Composable
fun PersetujuanGoogleScreen(onBerhasil: (Route) -> Unit, onKeluar: () -> Unit) {
    val vm = pakarViewModel { PersetujuanGoogleViewModel(it.authRepository) }
    LaunchedEffect(vm.keadaan.tujuan) { vm.keadaan.tujuan?.let(onBerhasil) }
    LaunchedEffect(vm.keadaan.keluar) { if (vm.keadaan.keluar) onKeluar() }
    PersetujuanGoogleKonten(
        keadaan = vm.keadaan,
        onNama = vm::ubahNama,
        onSetuju = vm::ubahSetuju,
        onLanjut = vm::lanjut,
        onBatal = vm::batal,
    )
}

@Composable
fun PersetujuanGoogleKonten(
    keadaan: KeadaanPersetujuanGoogle,
    onNama: (String) -> Unit,
    onSetuju: (Boolean) -> Unit,
    onLanjut: () -> Unit,
    onBatal: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val fokus = LocalFocusManager.current
    val gulir = rememberScrollState()
    PAKARBackground(modifier) {
        Column(Modifier.fillMaxSize()) {
            PAKARTopBar(title = "Persetujuan data", terguling = gulir.tergulirLebihDari())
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
                    judul = "Satu langkah lagi",
                    keterangan = "Kamu masuk dengan Google. Periksa namamu, lalu baca dan " +
                        "setujui penggunaan data penelitian sebelum mulai belajar.",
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
                    PAKARButton(
                        text = "Setuju dan Lanjut",
                        onClick = {
                            fokus.clearFocus()
                            onLanjut()
                        },
                        enabled = keadaan.setuju,
                        memuat = keadaan.memuat,
                        getar = true,
                    )
                    if (!keadaan.setuju) {
                        Text(
                            text = "Centang persetujuan di atas untuk melanjutkan.",
                            modifier = Modifier.fillMaxWidth(),
                            style = MaterialTheme.typography.bodySmall,
                            color = AbuHangat,
                            textAlign = TextAlign.Center,
                        )
                    }
                    PAKARTextButton(
                        text = "Batal, keluar dari akun Google ini",
                        onClick = onBatal,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}
