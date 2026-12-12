package id.snr.pakar.ui.screens.learn

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import id.snr.pakar.data.repository.GalatAkun
import id.snr.pakar.data.repository.LearningRepository
import id.snr.pakar.domain.Materi
import id.snr.pakar.domain.Modul
import id.snr.pakar.ui.components.tergulirLebihDari
import id.snr.pakar.ui.components.IllustrationCard
import id.snr.pakar.ui.components.KeadaanPopUp
import id.snr.pakar.ui.components.PAKARBackground
import id.snr.pakar.ui.components.PAKARButton
import id.snr.pakar.ui.components.PAKARSecondaryButton
import id.snr.pakar.ui.components.PAKARTopBar
import id.snr.pakar.ui.components.PopUpMateriSelesai
import id.snr.pakar.ui.components.munculBerurutan
import id.snr.pakar.ui.screens.pakarViewModel
import id.snr.pakar.ui.theme.AbuHangat
import id.snr.pakar.ui.theme.PAKARDimens
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.ui.semantics.contentDescription
import id.snr.pakar.domain.Bagian
import id.snr.pakar.ui.components.BannerGalat
import id.snr.pakar.ui.components.BilahProgres
import id.snr.pakar.ui.components.ChipStatus
import id.snr.pakar.ui.components.SectionCard
import id.snr.pakar.ui.components.kilauMemuat
import id.snr.pakar.ui.theme.Anggur
import id.snr.pakar.ui.theme.Beige
import id.snr.pakar.ui.theme.CokelatTua
import id.snr.pakar.ui.theme.GradasiAnggur
import id.snr.pakar.ui.theme.HijauDaun
import id.snr.pakar.ui.theme.KremHangat
import id.snr.pakar.ui.theme.LatarBenar
import id.snr.pakar.ui.theme.MerahMudaLembut
import id.snr.pakar.ui.theme.Putih

/**
 * Keadaan bersama overview modul dan detail bagian (revisi R2): progres per
 * bagian dari server, penyimpanan "Selesai & Lanjut", dan pop-up akhir modul.
 */
class MaterialViewModel(
    val modul: Modul,
    private val repo: LearningRepository,
) : ViewModel() {
    val selesai = repo.selesai
    var galatMuat by mutableStateOf<String?>(null)
        private set
    var menyimpan by mutableStateOf(false)
        private set
    var galatSimpan by mutableStateOf<String?>(null)
        private set
    var tampilPopUp by mutableStateOf(false)
        private set
    var keadaanPopUp by mutableStateOf<KeadaanPopUp>(KeadaanPopUp.Siap)
        private set

    init { muat() }

    fun muat() {
        galatMuat = null
        viewModelScope.launch {
            repo.muat().onFailure { galatMuat = pesanGalat(it) }
        }
    }

    /**
     * Tombol "Selesai & Lanjut": catat bagian ke server, lalu maju ke bagian
     * berikutnya yang belum selesai. Bila modul tuntas di bagian terakhir,
     * pop-up "Materi sudah selesai dibaca" yang tampil (bukan pindah layar).
     */
    fun selesaiDanLanjut(bagian: Bagian, onPindah: (Bagian) -> Unit) {
        if (menyimpan) return
        val tujuan = Materi.bagianBerikutnya(
            modul, bagian, (repo.selesai.value ?: emptySet()) + bagian.id,
        )
        menyimpan = true
        galatSimpan = null
        viewModelScope.launch {
            repo.tandaiSelesai(modul.id, bagian.id).fold(
                onSuccess = {
                    menyimpan = false
                    if (tujuan == null) {
                        keadaanPopUp = KeadaanPopUp.Tersimpan
                        tampilPopUp = true
                    } else {
                        onPindah(tujuan)
                    }
                },
                onFailure = {
                    menyimpan = false
                    if (tujuan == null) {
                        keadaanPopUp = KeadaanPopUp.Galat(pesanGalat(it))
                        tampilPopUp = true
                    } else {
                        galatSimpan = pesanGalat(it)
                    }
                },
            )
        }
    }

    /** Coba lagi dari pop-up setelah penyimpanan bagian terakhir gagal. */
    fun tandaiDariPopUp(bagian: Bagian) {
        if (menyimpan) return
        menyimpan = true
        keadaanPopUp = KeadaanPopUp.Menyimpan
        viewModelScope.launch {
            repo.tandaiSelesai(modul.id, bagian.id).fold(
                onSuccess = { menyimpan = false; keadaanPopUp = KeadaanPopUp.Tersimpan },
                onFailure = { menyimpan = false; keadaanPopUp = KeadaanPopUp.Galat(pesanGalat(it)) },
            )
        }
    }

    fun tutupPopUp() { tampilPopUp = false }

    private fun pesanGalat(t: Throwable): String =
        (t as? GalatAkun)?.pesan ?: GalatAkun.Server().pesan
}

/** Overview modul (revisi R2): banner, progres bagian, daftar bagian, Lanjut Membaca. */
@Composable
fun MaterialDetailScreen(
    modulId: Int,
    onKembali: () -> Unit,
    onBukaBagian: (Int, String) -> Unit,
) {
    val modul = Materi.modul(modulId) ?: Materi.semua.first()
    val vm = pakarViewModel { MaterialViewModel(modul, it.learningRepository) }
    val selesai by vm.selesai.collectAsStateWithLifecycle()
    MaterialOverviewKonten(
        modul = modul,
        selesai = selesai,
        galat = vm.galatMuat,
        onKembali = onKembali,
        onCobaLagi = vm::muat,
        onBukaBagian = { bagian -> onBukaBagian(modul.id, bagian.id) },
    )
}

@Composable
fun MaterialOverviewKonten(
    modul: Modul,
    selesai: Set<String>?,
    galat: String?,
    onKembali: () -> Unit,
    onCobaLagi: () -> Unit,
    onBukaBagian: (Bagian) -> Unit,
    modifier: Modifier = Modifier,
) {
    val gulir = rememberScrollState()
    val jumlah = selesai?.let { Materi.jumlahSelesai(modul, it) }
    val lanjut = selesai?.let { Materi.bagianPertamaBelumSelesai(modul, it) }
    PAKARBackground(modifier) {
        Column(Modifier.fillMaxSize()) {
            PAKARTopBar(
                title = if (gulir.tergulirLebihDari(400)) modul.judul else "Materi ${modul.id}",
                onBack = onKembali,
                terguling = gulir.tergulirLebihDari(),
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(gulir)
                    .navigationBarsPadding()
                    .padding(horizontal = PAKARDimens.TepiLayar)
                    .padding(top = 8.dp, bottom = PAKARDimens.AntarBagian),
                verticalArrangement = Arrangement.spacedBy(PAKARDimens.AntarKartu + 4.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    IllustrationCard(
                        imageRes = modul.ilustrasi,
                        contentDescription = modul.keteranganIlustrasi,
                        modifier = Modifier.munculBerurutan(0),
                    )
                    Text(
                        text = modul.judul,
                        modifier = Modifier.munculBerurutan(1).semantics { heading() },
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = modul.subjudul,
                        modifier = Modifier.munculBerurutan(1),
                        style = MaterialTheme.typography.bodyLarge,
                        color = AbuHangat,
                    )
                }
                SectionCard(overline = "Progres materi ini", modifier = Modifier.munculBerurutan(2)) {
                    Text(
                        text = when {
                            jumlah != null -> "$jumlah dari ${modul.bagian.size} bagian selesai dibaca"
                            galat != null -> "Progres belum bisa dimuat"
                            else -> "Memuat progres…"
                        },
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Spacer(Modifier.height(4.dp))
                    BilahProgres(nilai = (jumlah ?: 0) / modul.bagian.size.toFloat())
                    if (jumlah != null) {
                        Spacer(Modifier.height(8.dp))
                        PAKARButton(
                            text = if (lanjut != null) "Lanjut Membaca" else "Baca lagi dari awal",
                            onClick = { onBukaBagian(lanjut ?: modul.bagian.first()) },
                            getar = true,
                        )
                    }
                }
                if (galat != null && selesai == null) {
                    BannerGalat(galat)
                    PAKARSecondaryButton(text = "Coba lagi", onClick = onCobaLagi)
                }
                Text(
                    text = "Bagian materi",
                    modifier = Modifier.munculBerurutan(3).semantics { heading() },
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                modul.bagian.forEachIndexed { i, bagian ->
                    KartuBagian(
                        nomor = i + 1,
                        bagian = bagian,
                        selesai = selesai?.contains(bagian.id),
                        tampilkanStatus = !(galat != null && selesai == null),
                        onBuka = { onBukaBagian(bagian) },
                        modifier = Modifier.munculBerurutan(4 + i),
                    )
                }
            }
        }
    }
}

/** Kartu satu bagian di overview: nomor/centang, judul, ringkasan, status. */
@Composable
fun KartuBagian(
    nomor: Int,
    bagian: Bagian,
    selesai: Boolean?,
    onBuka: () -> Unit,
    modifier: Modifier = Modifier,
    tampilkanStatus: Boolean = true,
) {
    SectionCard(
        modifier = modifier.semantics(mergeDescendants = true) {
            contentDescription = "Bagian $nomor: ${bagian.judul}" +
                when (selesai) {
                    true -> ", selesai"
                    false -> ", belum selesai"
                    null -> ""
                }
        },
        onClick = onBuka,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (selesai == true) {
                Box(
                    Modifier.size(32.dp).background(GradasiAnggur, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = null, tint = Putih, modifier = Modifier.size(18.dp))
                }
            } else {
                LencanaNomor(nomor)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(bagian.judul, style = MaterialTheme.typography.titleMedium, color = CokelatTua)
                Text(bagian.ringkasan, style = MaterialTheme.typography.bodyMedium, color = AbuHangat)
                if (tampilkanStatus) {
                    when (selesai) {
                        null -> Box(Modifier.size(width = 92.dp, height = 26.dp).kilauMemuat())
                        true -> ChipStatus("Selesai", warnaTitik = HijauDaun, latar = LatarBenar)
                        false -> ChipStatus("Belum dibaca", warnaTitik = Beige, latar = KremHangat)
                    }
                }
            }
            Box(
                Modifier.size(40.dp).background(MerahMudaLembut, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = Anggur,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}
