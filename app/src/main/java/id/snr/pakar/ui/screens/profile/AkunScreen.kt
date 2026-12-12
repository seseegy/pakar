package id.snr.pakar.ui.screens.profile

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
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockReset
import androidx.compose.material.icons.rounded.TaskAlt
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
import androidx.compose.ui.graphics.vector.ImageVector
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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private fun pesanGalat(e: Throwable): String = (e as? GalatAkun)?.pesan ?: GalatAkun.Server().pesan

// ---------------------------------------------------------------------------------------
// Ubah nama
// ---------------------------------------------------------------------------------------

data class KeadaanUbahNama(
    val nama: String = "",
    /** Nama yang tersimpan saat ini; tombol Simpan mati bila isian sama dengannya. */
    val namaAwal: String = "",
    val galatNama: String? = null,
    val galat: String? = null,
    val memuat: Boolean = false,
    val tersimpan: Boolean = false,
) {
    val berubah: Boolean get() = nama.trim() != namaAwal.trim()
}

class UbahNamaViewModel(private val repo: AuthRepository) : ViewModel() {
    var keadaan by mutableStateOf(KeadaanUbahNama())
        private set

    init {
        viewModelScope.launch {
            val nama = repo.sesi.first()?.fullName.orEmpty()
            // Jangan menimpa isian bila pengguna sudah mulai mengetik.
            keadaan = if (keadaan.nama.isEmpty()) keadaan.copy(nama = nama, namaAwal = nama) else keadaan.copy(namaAwal = nama)
        }
    }

    fun ubahNama(v: String) { keadaan = keadaan.copy(nama = v, galatNama = null, galat = null) }

    fun simpan() {
        if (keadaan.memuat || !keadaan.berubah) return
        val g = ValidasiAkun.nama(keadaan.nama)
        if (g != null) {
            keadaan = keadaan.copy(galatNama = g)
            return
        }
        keadaan = keadaan.copy(memuat = true, galat = null)
        viewModelScope.launch {
            repo.ubahNama(keadaan.nama).fold(
                onSuccess = { keadaan = keadaan.copy(memuat = false, tersimpan = true, nama = it, namaAwal = it) },
                onFailure = { keadaan = keadaan.copy(memuat = false, galat = pesanGalat(it)) },
            )
        }
    }
}

/** Ubah nama lengkap (Profil → Akun). Nama ini yang tampil di Beranda, PDF, dan data peneliti. */
@Composable
fun UbahNamaScreen(onKembali: () -> Unit) {
    val vm = pakarViewModel { UbahNamaViewModel(it.authRepository) }
    UbahNamaKonten(vm.keadaan, vm::ubahNama, vm::simpan, onKembali)
}

@Composable
fun UbahNamaKonten(
    keadaan: KeadaanUbahNama,
    onNama: (String) -> Unit,
    onSimpan: () -> Unit,
    onKembali: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val fokus = LocalFocusManager.current
    val simpan = {
        fokus.clearFocus()
        onSimpan()
    }
    KerangkaFormulirAkun(
        judulBar = "Ubah nama",
        selesai = keadaan.tersimpan,
        onKembali = onKembali,
        modifier = modifier,
        berhasil = {
            PanelBerhasil(
                ikon = Icons.Rounded.TaskAlt,
                judul = "Nama tersimpan",
                keterangan = "Namamu sekarang ${keadaan.nama.trim()}.",
                onKembali = onKembali,
            )
        },
    ) {
        // Judul cukup di bilah atas; di sini hanya keterangan agar tidak dobel.
        KeteranganFormulir("Tulis nama lengkapmu. Nama ini tampil di Beranda, laporan PDF, dan data penelitian.")
        Spacer(Modifier.height(PAKARDimens.AntarBagian))
        SectionCard(Modifier.munculBerurutan(2)) {
            PAKARTextField(
                value = keadaan.nama,
                onValueChange = onNama,
                label = "Nama lengkap",
                jenis = JenisIsian.NAMA,
                ikon = Icons.Rounded.Badge,
                placeholder = "Nama lengkap",
                galat = keadaan.galatNama,
                bantuan = "Maksimal ${ValidasiAkun.PANJANG_NAMA_MAKS} karakter.",
                enabled = !keadaan.memuat,
                imeAction = ImeAction.Done,
                onIme = simpan,
            )
        }
        Spacer(Modifier.height(16.dp))
        BannerGalat(keadaan.galat)
        Spacer(Modifier.height(16.dp))
        PAKARButton(
            text = "Simpan",
            onClick = simpan,
            modifier = Modifier.munculBerurutan(3),
            enabled = keadaan.berubah,
            memuat = keadaan.memuat,
            getar = true,
        )
    }
}

// ---------------------------------------------------------------------------------------
// Ganti kata sandi
// ---------------------------------------------------------------------------------------

data class KeadaanGantiSandi(
    val lama: String = "",
    val baru: String = "",
    val ulang: String = "",
    val galatLama: String? = null,
    val galatBaru: String? = null,
    val galatUlang: String? = null,
    val galat: String? = null,
    val memuat: Boolean = false,
    val berhasil: Boolean = false,
)

class GantiSandiViewModel(private val repo: AuthRepository) : ViewModel() {
    var keadaan by mutableStateOf(KeadaanGantiSandi())
        private set

    fun ubahLama(v: String) { keadaan = keadaan.copy(lama = v, galatLama = null, galat = null) }
    fun ubahBaru(v: String) { keadaan = keadaan.copy(baru = v, galatBaru = null, galat = null) }
    fun ubahUlang(v: String) { keadaan = keadaan.copy(ulang = v, galatUlang = null, galat = null) }

    fun simpan() {
        if (keadaan.memuat) return
        val k = keadaan
        val galatLama = if (k.lama.isEmpty()) "Kata sandi saat ini wajib diisi." else null
        val galatBaru = ValidasiAkun.kataSandiBaru(k.baru, k.lama)
        val galatUlang = ValidasiAkun.ulangiKataSandi(k.ulang, k.baru)
        if (galatLama != null || galatBaru != null || galatUlang != null) {
            keadaan = k.copy(galatLama = galatLama, galatBaru = galatBaru, galatUlang = galatUlang)
            return
        }
        keadaan = k.copy(memuat = true, galat = null)
        viewModelScope.launch {
            repo.gantiKataSandi(k.lama, k.baru).fold(
                // Kata sandi tidak disimpan lebih lama dari yang perlu.
                onSuccess = { keadaan = KeadaanGantiSandi(berhasil = true) },
                onFailure = { e ->
                    val pesan = pesanGalat(e)
                    keadaan = if (pesan == PESAN_SANDI_LAMA_SALAH) {
                        keadaan.copy(memuat = false, galatLama = pesan)
                    } else {
                        keadaan.copy(memuat = false, galat = pesan)
                    }
                },
            )
        }
    }

    private companion object {
        const val PESAN_SANDI_LAMA_SALAH = "Kata sandi saat ini salah."
    }
}

/** Ganti kata sandi (Profil → Akun, dan tombol kunci di dashboard admin). */
@Composable
fun GantiSandiScreen(onKembali: () -> Unit) {
    val vm = pakarViewModel { GantiSandiViewModel(it.authRepository) }
    GantiSandiKonten(vm.keadaan, vm::ubahLama, vm::ubahBaru, vm::ubahUlang, vm::simpan, onKembali)
}

@Composable
fun GantiSandiKonten(
    keadaan: KeadaanGantiSandi,
    onLama: (String) -> Unit,
    onBaru: (String) -> Unit,
    onUlang: (String) -> Unit,
    onSimpan: () -> Unit,
    onKembali: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val fokus = LocalFocusManager.current
    val simpan = {
        fokus.clearFocus()
        onSimpan()
    }
    KerangkaFormulirAkun(
        judulBar = "Ganti kata sandi",
        selesai = keadaan.berhasil,
        onKembali = onKembali,
        modifier = modifier,
        berhasil = {
            PanelBerhasil(
                ikon = Icons.Rounded.LockReset,
                judul = "Kata sandi diganti",
                keterangan = "Gunakan kata sandi baru saat masuk berikutnya.",
                onKembali = onKembali,
            )
        },
    ) {
        KeteranganFormulir("Masukkan kata sandi saat ini, lalu buat kata sandi baru.")
        Spacer(Modifier.height(PAKARDimens.AntarBagian))
        SectionCard(Modifier.munculBerurutan(2)) {
            Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                PAKARTextField(
                    value = keadaan.lama,
                    onValueChange = onLama,
                    label = "Kata sandi saat ini",
                    jenis = JenisIsian.KATA_SANDI,
                    ikon = Icons.Rounded.Lock,
                    galat = keadaan.galatLama,
                    enabled = !keadaan.memuat,
                )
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
                    onIme = simpan,
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        InfoNote(text = "Lupa kata sandi saat ini? Hubungi peneliti.", modifier = Modifier.munculBerurutan(3))
        Spacer(Modifier.height(16.dp))
        BannerGalat(keadaan.galat)
        Spacer(Modifier.height(16.dp))
        PAKARButton(
            text = "Simpan kata sandi",
            onClick = simpan,
            modifier = Modifier.munculBerurutan(4),
            memuat = keadaan.memuat,
            getar = true,
        )
    }
}

// ---------------------------------------------------------------------------------------
// Bagian bersama
// ---------------------------------------------------------------------------------------

/** Bilah atas + isian yang bisa digulir; berganti ke panel berhasil dengan pudar dan skala. */
@Composable
private fun KerangkaFormulirAkun(
    judulBar: String,
    selesai: Boolean,
    onKembali: () -> Unit,
    modifier: Modifier,
    berhasil: @Composable ColumnScope.() -> Unit,
    formulir: @Composable ColumnScope.() -> Unit,
) {
    PAKARBackground(modifier) {
        Column(Modifier.fillMaxSize()) {
            PAKARTopBar(title = judulBar, onBack = onKembali)
            AnimatedContent(
                targetState = selesai,
                modifier = Modifier.weight(1f),
                transitionSpec = {
                    (fadeIn(tween(PAKARMotion.PANJANG, delayMillis = 90)) +
                        scaleIn(tween(PAKARMotion.PANJANG, easing = PAKARMotion.TegasMelambat), initialScale = 0.96f))
                        .togetherWith(fadeOut(tween(PAKARMotion.SINGKAT)))
                },
                label = judulBar,
            ) { sudah ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = PAKARDimens.TepiLayar)
                        .padding(top = 8.dp, bottom = PAKARDimens.AntarBagian),
                ) {
                    if (sudah) berhasil() else formulir()
                }
            }
        }
    }
}

@Composable
private fun KeteranganFormulir(teks: String) {
    Text(
        text = teks,
        modifier = Modifier.munculBerurutan(0),
        style = MaterialTheme.typography.bodyLarge,
        color = AbuHangat,
    )
}

@Composable
private fun PanelBerhasil(ikon: ImageVector, judul: String, keterangan: String, onKembali: () -> Unit) {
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
            Icon(ikon, contentDescription = null, tint = Putih, modifier = Modifier.size(44.dp))
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = judul,
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
        )
        Text(keterangan, style = MaterialTheme.typography.bodyLarge, color = AbuHangat, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        PAKARButton(text = "Kembali", onClick = onKembali)
    }
}
