package id.snr.pakar.ui.screens.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Key
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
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
import id.snr.pakar.ui.components.InfoNote
import id.snr.pakar.ui.components.JenisIsian
import id.snr.pakar.ui.components.PAKARBackground
import id.snr.pakar.ui.components.PAKARButton
import id.snr.pakar.ui.components.PAKARSecondaryButton
import id.snr.pakar.ui.components.PAKARTextField
import id.snr.pakar.ui.components.PAKARTopBar
import id.snr.pakar.ui.components.SectionCard
import id.snr.pakar.ui.components.munculBerurutan
import id.snr.pakar.ui.screens.pakarViewModel
import id.snr.pakar.ui.theme.PAKARDimens
import kotlinx.coroutines.launch

data class KeadaanSandiBaru(
    val baru: String = "",
    val ulang: String = "",
    val galatBaru: String? = null,
    val galatUlang: String? = null,
    val galat: String? = null,
    val memuat: Boolean = false,
    val berhasil: Boolean = false,
)

class KataSandiBaruViewModel(private val repo: AuthRepository) : ViewModel() {
    var keadaan by mutableStateOf(KeadaanSandiBaru())
        private set

    fun ubahBaru(v: String) { keadaan = keadaan.copy(baru = v, galatBaru = null, galat = null) }
    fun ubahUlang(v: String) { keadaan = keadaan.copy(ulang = v, galatUlang = null, galat = null) }

    fun simpan(accessToken: String) {
        if (keadaan.memuat) return
        val galatBaru = ValidasiAkun.kataSandi(keadaan.baru)
        val galatUlang = ValidasiAkun.ulangiKataSandi(keadaan.ulang, keadaan.baru)
        if (galatBaru != null || galatUlang != null) {
            keadaan = keadaan.copy(galatBaru = galatBaru, galatUlang = galatUlang)
            return
        }
        keadaan = keadaan.copy(memuat = true, galat = null)
        viewModelScope.launch {
            repo.simpanKataSandiBaru(accessToken, keadaan.baru).fold(
                onSuccess = { keadaan = keadaan.copy(memuat = false, berhasil = true, baru = "", ulang = "") },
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

/**
 * Layar kata sandi baru dari tautan email (revisi R4). [accessToken] null berarti
 * tautan kedaluwarsa atau sudah dipakai; pengguna diarahkan meminta tautan lagi.
 */
@Composable
fun KataSandiBaruScreen(
    accessToken: String?,
    onKeMasuk: () -> Unit,
    onLupaSandi: () -> Unit,
) {
    val vm = pakarViewModel { KataSandiBaruViewModel(it.authRepository) }
    KataSandiBaruKonten(
        keadaan = vm.keadaan,
        tautanSah = accessToken != null,
        onBaru = vm::ubahBaru,
        onUlang = vm::ubahUlang,
        onSimpan = { accessToken?.let(vm::simpan) },
        onKeMasuk = onKeMasuk,
        onLupaSandi = onLupaSandi,
    )
}

@Composable
fun KataSandiBaruKonten(
    keadaan: KeadaanSandiBaru,
    tautanSah: Boolean,
    onBaru: (String) -> Unit,
    onUlang: (String) -> Unit,
    onSimpan: () -> Unit,
    onKeMasuk: () -> Unit,
    onLupaSandi: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val fokus = LocalFocusManager.current
    PAKARBackground(modifier) {
        Column(Modifier.fillMaxSize()) {
            PAKARTopBar(title = "Kata sandi baru", onBack = onKeMasuk)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = PAKARDimens.TepiLayar)
                    .padding(top = 8.dp, bottom = PAKARDimens.AntarBagian),
            ) {
                when {
                    keadaan.berhasil -> {
                        KepalaFormulir(
                            judul = "Kata sandi diganti",
                            keterangan = "Silakan masuk dengan kata sandi barumu.",
                        )
                        Spacer(Modifier.height(PAKARDimens.AntarBagian))
                        PAKARButton(text = "Ke layar Masuk", onClick = onKeMasuk, modifier = Modifier.munculBerurutan(2))
                    }
                    !tautanSah -> {
                        KepalaFormulir(
                            judul = "Tautan tidak berlaku",
                            keterangan = "Tautan ini sudah kedaluwarsa atau sudah dipakai. Minta tautan baru dari layar Lupa kata sandi.",
                        )
                        Spacer(Modifier.height(PAKARDimens.AntarBagian))
                        Column(
                            modifier = Modifier.munculBerurutan(2),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            PAKARButton(text = "Minta tautan baru", onClick = onLupaSandi)
                            PAKARSecondaryButton(text = "Kembali ke Masuk", onClick = onKeMasuk)
                        }
                    }
                    else -> {
                        KepalaFormulir(
                            judul = "Buat kata sandi baru",
                            keterangan = "Buat kata sandi baru untuk akunmu, lalu masuk kembali.",
                        )
                        Spacer(Modifier.height(PAKARDimens.AntarBagian))
                        SectionCard(Modifier.munculBerurutan(2)) {
                            Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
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
                        }
                        Spacer(Modifier.height(16.dp))
                        InfoNote(
                            text = "Setelah disimpan, kamu akan diminta masuk lagi dengan kata sandi baru.",
                            modifier = Modifier.munculBerurutan(3),
                        )
                        Spacer(Modifier.height(16.dp))
                        BannerGalat(keadaan.galat)
                        Spacer(Modifier.height(16.dp))
                        PAKARButton(
                            text = "Simpan kata sandi",
                            onClick = {
                                fokus.clearFocus()
                                onSimpan()
                            },
                            modifier = Modifier.munculBerurutan(4),
                            memuat = keadaan.memuat,
                            getar = true,
                        )
                    }
                }
            }
        }
    }
}
