package id.snr.pakar.ui.screens.auth

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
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
import androidx.compose.material.icons.rounded.MailOutline
import androidx.compose.material.icons.rounded.MarkEmailRead
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import id.snr.pakar.ui.components.BannerGalat
import id.snr.pakar.ui.components.InfoNote
import id.snr.pakar.ui.components.JenisIsian
import id.snr.pakar.ui.components.PAKARBackground
import id.snr.pakar.ui.components.PAKARButton
import id.snr.pakar.ui.components.PAKARTextField
import id.snr.pakar.ui.components.PAKARTopBar
import id.snr.pakar.ui.components.SectionCard
import id.snr.pakar.ui.components.munculBerurutan
import id.snr.pakar.ui.screens.pakarViewModel
import id.snr.pakar.ui.theme.AbuHangat
import id.snr.pakar.ui.theme.BayanganTombol
import id.snr.pakar.ui.theme.GradasiAnggur
import id.snr.pakar.ui.theme.PAKARDimens
import id.snr.pakar.ui.theme.PAKARMotion
import id.snr.pakar.ui.theme.Putih
import kotlinx.coroutines.launch

data class KeadaanLupaSandi(
    val email: String = "",
    val galatEmail: String? = null,
    val galat: String? = null,
    val memuat: Boolean = false,
    val terkirim: Boolean = false,
)

class ForgotPasswordViewModel(private val repo: AuthRepository) : ViewModel() {
    var keadaan by mutableStateOf(KeadaanLupaSandi())
        private set

    fun ubahEmail(v: String) { keadaan = keadaan.copy(email = v, galatEmail = null, galat = null) }

    fun kirim() {
        if (keadaan.memuat) return
        val g = ValidasiAkun.email(keadaan.email)
        if (g != null) {
            keadaan = keadaan.copy(galatEmail = g)
            return
        }
        keadaan = keadaan.copy(memuat = true, galat = null)
        viewModelScope.launch {
            repo.pulihkanKataSandi(keadaan.email).fold(
                onSuccess = { keadaan = keadaan.copy(memuat = false, terkirim = true) },
                onFailure = { keadaan = keadaan.copy(memuat = false, galat = (it as? GalatAkun)?.pesan ?: GalatAkun.Server().pesan) },
            )
        }
    }
}

/** Layar Lupa kata sandi (plan.md 4.6): email, tombol kirim tautan, pesan setelah terkirim. */
@Composable
fun ForgotPasswordScreen(onKembali: () -> Unit) {
    val vm = pakarViewModel { ForgotPasswordViewModel(it.authRepository) }
    ForgotPasswordKonten(
        keadaan = vm.keadaan,
        onEmail = vm::ubahEmail,
        onKirim = vm::kirim,
        onKembali = onKembali,
    )
}

@Composable
fun ForgotPasswordKonten(
    keadaan: KeadaanLupaSandi,
    onEmail: (String) -> Unit,
    onKirim: () -> Unit,
    onKembali: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val fokus = LocalFocusManager.current
    PAKARBackground(modifier) {
        Column(Modifier.fillMaxSize()) {
            PAKARTopBar(title = "Lupa kata sandi", onBack = onKembali)
            AnimatedContent(
                targetState = keadaan.terkirim,
                modifier = Modifier.weight(1f),
                transitionSpec = {
                    (fadeIn(tween(PAKARMotion.PANJANG, delayMillis = 90)) +
                        scaleIn(tween(PAKARMotion.PANJANG, easing = PAKARMotion.TegasMelambat), initialScale = 0.96f))
                        .togetherWith(fadeOut(tween(PAKARMotion.SINGKAT)))
                },
                label = "lupaSandi",
            ) { terkirim ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = PAKARDimens.TepiLayar)
                        .padding(top = 8.dp, bottom = PAKARDimens.AntarBagian),
                ) {
                    if (!terkirim) {
                        KepalaFormulir(
                            judul = "Atur ulang kata sandi",
                            keterangan = "Masukkan email akunmu. Kami akan mengirim tautan untuk membuat kata sandi baru.",
                        )
                        Spacer(Modifier.height(PAKARDimens.AntarBagian))
                        SectionCard(Modifier.munculBerurutan(2)) {
                            PAKARTextField(
                                value = keadaan.email,
                                onValueChange = onEmail,
                                label = "Email",
                                jenis = JenisIsian.EMAIL,
                                ikon = Icons.Rounded.MailOutline,
                                placeholder = "nama@email.com",
                                galat = keadaan.galatEmail,
                                enabled = !keadaan.memuat,
                                imeAction = ImeAction.Send,
                                onIme = {
                                    fokus.clearFocus()
                                    onKirim()
                                },
                            )
                        }
                        Spacer(Modifier.height(16.dp))
                        BannerGalat(keadaan.galat)
                        Spacer(Modifier.height(16.dp))
                        PAKARButton(
                            text = "Kirim tautan",
                            onClick = {
                                fokus.clearFocus()
                                onKirim()
                            },
                            modifier = Modifier.munculBerurutan(3),
                            memuat = keadaan.memuat,
                            getar = true,
                        )
                    } else {
                        Terkirim(email = keadaan.email.trim(), onKembali = onKembali)
                    }
                }
            }
        }
    }
}

@Composable
private fun Terkirim(email: String, onKembali: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Box(
            modifier = Modifier
                .size(96.dp)
                .shadow(18.dp, CircleShape, ambientColor = BayanganTombol, spotColor = BayanganTombol)
                .background(GradasiAnggur, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.MarkEmailRead, contentDescription = null, tint = Putih, modifier = Modifier.size(44.dp))
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Cek emailmu",
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
        )
        Text(
            text = "Jika $email terdaftar, tautan untuk membuat kata sandi baru sudah kami kirim.",
            style = MaterialTheme.typography.bodyLarge,
            color = AbuHangat,
            textAlign = TextAlign.Center,
        )
        InfoNote(text = "Tidak menemukan emailnya? Periksa juga folder Spam atau Promosi.")
        Spacer(Modifier.height(8.dp))
        PAKARButton(text = "Kembali ke Masuk", onClick = onKembali)
    }
}
