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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import id.snr.pakar.data.repository.AuthRepository
import id.snr.pakar.data.repository.GalatAkun
import id.snr.pakar.domain.TeksPersetujuan
import id.snr.pakar.domain.ValidasiAkun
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
import id.snr.pakar.ui.screens.pakarViewModel
import id.snr.pakar.ui.theme.AbuHangat
import id.snr.pakar.ui.theme.CokelatTua
import id.snr.pakar.ui.theme.PAKARDimens
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ConsentViewModel(private val repo: AuthRepository) : ViewModel() {
    var nama by mutableStateOf("")
        private set
    var email by mutableStateOf<String?>(null)
        private set
    var setuju by mutableStateOf(false)
        private set
    var galatNama by mutableStateOf<String?>(null)
        private set
    var galat by mutableStateOf<String?>(null)
        private set
    var memuat by mutableStateOf(false)
        private set
    var selesai by mutableStateOf(false)
        private set
    var dibatalkan by mutableStateOf(false)
        private set

    init {
        viewModelScope.launch {
            val s = repo.sesi.first()
            nama = s?.fullName.orEmpty()
            email = s?.email
        }
    }

    fun ubahNama(v: String) {
        nama = v
        galatNama = null
        galat = null
    }

    fun ubahSetuju(v: Boolean) {
        setuju = v
        galat = null
    }

    fun simpan() {
        if (memuat) return
        val g = ValidasiAkun.nama(nama)
        if (g != null) {
            galatNama = g
            return
        }
        if (!setuju) return
        memuat = true
        galat = null
        viewModelScope.launch {
            repo.lengkapiProfilGoogle(nama).fold(
                onSuccess = { selesai = true },
                onFailure = { galat = (it as? GalatAkun)?.pesan ?: GalatAkun.Server().pesan },
            )
            memuat = false
        }
    }

    fun batal() {
        if (memuat) return
        memuat = true
        viewModelScope.launch {
            repo.keluar()
            memuat = false
            dibatalkan = true
        }
    }
}

/**
 * Persetujuan data untuk akun Google. Akun Google sudah punya sesi, tetapi baris profil
 * dan waktu persetujuan baru dibuat setelah layar ini diselesaikan.
 */
@Composable
fun ConsentScreen(onSelesai: () -> Unit, onBatal: () -> Unit) {
    val vm = pakarViewModel { ConsentViewModel(it.authRepository) }
    LaunchedEffect(vm.selesai) { if (vm.selesai) onSelesai() }
    LaunchedEffect(vm.dibatalkan) { if (vm.dibatalkan) onBatal() }
    ConsentKonten(
        nama = vm.nama,
        email = vm.email,
        setuju = vm.setuju,
        galatNama = vm.galatNama,
        galat = vm.galat,
        memuat = vm.memuat,
        onNama = vm::ubahNama,
        onSetuju = vm::ubahSetuju,
        onSimpan = vm::simpan,
        onBatal = vm::batal,
    )
}

@Composable
fun ConsentKonten(
    nama: String,
    email: String?,
    setuju: Boolean,
    galatNama: String?,
    galat: String?,
    memuat: Boolean,
    onNama: (String) -> Unit,
    onSetuju: (Boolean) -> Unit,
    onSimpan: () -> Unit,
    onBatal: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val fokus = LocalFocusManager.current
    PAKARBackground(modifier) {
        Column(Modifier.fillMaxSize()) {
            PAKARTopBar(title = "Persetujuan data", onBack = onBatal)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = PAKARDimens.TepiLayar)
                    .padding(top = 8.dp, bottom = PAKARDimens.AntarBagian),
                verticalArrangement = Arrangement.spacedBy(PAKARDimens.AntarBagian),
            ) {
                KepalaFormulir(
                    judul = "Satu langkah lagi",
                    keterangan = "Akun Google-mu sudah terhubung. Isi nama lengkap dan setujui penggunaan data " +
                        "penelitian sebelum mulai belajar.",
                )
                if (email != null) {
                    Text("Email: $email", style = MaterialTheme.typography.bodyMedium, color = AbuHangat)
                }
                SectionCard(Modifier.munculBerurutan(2)) {
                    PAKARTextField(
                        value = nama,
                        onValueChange = onNama,
                        label = "Nama lengkap",
                        jenis = JenisIsian.NAMA,
                        ikon = Icons.Rounded.PersonOutline,
                        galat = galatNama,
                        bantuan = "Maksimal ${ValidasiAkun.PANJANG_NAMA_MAKS} karakter.",
                        enabled = !memuat,
                    )
                }
                SectionCard(
                    modifier = Modifier.munculBerurutan(3),
                    title = TeksPersetujuan.JUDUL,
                    overline = "Wajib dibaca",
                ) {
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
                    KotakCentang(dicentang = setuju, onUbah = onSetuju, teks = TeksPersetujuan.KOTAK_CENTANG)
                }
                BannerGalat(galat)
                PAKARButton(
                    text = "Setuju dan lanjut",
                    onClick = {
                        fokus.clearFocus()
                        onSimpan()
                    },
                    enabled = setuju && !memuat,
                    memuat = memuat,
                    getar = true,
                )
                PAKARTextButton(
                    text = "Batalkan dan keluar",
                    onClick = onBatal,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(4.dp))
            }
        }
    }
}
