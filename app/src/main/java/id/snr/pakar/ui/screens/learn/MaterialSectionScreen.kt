package id.snr.pakar.ui.screens.learn

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import id.snr.pakar.domain.Bagian
import id.snr.pakar.domain.Materi
import id.snr.pakar.domain.Modul
import id.snr.pakar.domain.idBagian
import id.snr.pakar.ui.components.BannerGalat
import id.snr.pakar.ui.components.BilahProgres
import id.snr.pakar.ui.components.ChipStatus
import id.snr.pakar.ui.components.IllustrationCard
import id.snr.pakar.ui.components.KeadaanPopUp
import id.snr.pakar.ui.components.PAKARBackground
import id.snr.pakar.ui.components.PAKARButton
import id.snr.pakar.ui.components.PAKARSecondaryButton
import id.snr.pakar.ui.components.PAKARTopBar
import id.snr.pakar.ui.components.PopUpMateriSelesai
import id.snr.pakar.ui.components.SectionCard
import id.snr.pakar.ui.components.munculBerurutan
import id.snr.pakar.ui.components.tergulirLebihDari
import id.snr.pakar.ui.screens.pakarViewModel
import id.snr.pakar.ui.theme.AbuHangat
import id.snr.pakar.ui.theme.Anggur
import id.snr.pakar.ui.theme.Beige
import id.snr.pakar.ui.theme.CokelatTua
import id.snr.pakar.ui.theme.HijauDaun
import id.snr.pakar.ui.theme.KremHangat
import id.snr.pakar.ui.theme.MerahMudaLembut
import id.snr.pakar.ui.theme.LatarBenar
import id.snr.pakar.ui.theme.PAKARDimens
import kotlinx.coroutines.launch

class MaterialSectionViewModel(
    private val modul: Modul,
    val indeks: Int,
    private val repo: LearningRepository,
) : ViewModel() {
    val bagian = repo.bagian
    var memuat by mutableStateOf(false)
        private set
    var galat by mutableStateOf<String?>(null)
        private set

    /** Indeks bagian tujuan setelah "Selesai & Lanjut"; null bila belum. */
    var lanjut by mutableStateOf<Int?>(null)
        private set
    var tampilPopUp by mutableStateOf(false)
        private set
    var keadaanPopUp by mutableStateOf<KeadaanPopUp>(KeadaanPopUp.Siap)
        private set

    val idBagian: String = modul.idBagian(indeks)
    val bagianTerakhir: Boolean = indeks == modul.bagian.lastIndex

    init {
        viewModelScope.launch {
            // Muat dulu agar hasil "tandai dibaca" tidak tertimpa respons lama.
            if (repo.bagian.value == null) repo.muat()
            // Mencatat waktu terakhir dibaca; kegagalan tidak menghalangi membaca materi.
            repo.tandaiDibaca(modul.id, idBagian)
        }
    }

    fun tandai() {
        if (memuat) return
        memuat = true
        galat = null
        viewModelScope.launch {
            repo.tandaiSelesai(modul.id, idBagian).fold(
                onSuccess = {
                    if (bagianTerakhir) {
                        keadaanPopUp = KeadaanPopUp.Tersimpan
                        tampilPopUp = true
                    } else {
                        lanjut = indeks + 1
                    }
                },
                onFailure = { galat = (it as? GalatAkun)?.pesan ?: GalatAkun.Server().pesan },
            )
            memuat = false
        }
    }

    /** Pop-up dibuka manual (misalnya saat bagian sudah selesai). */
    fun bukaPopUp() {
        keadaanPopUp = KeadaanPopUp.Tersimpan
        tampilPopUp = true
    }

    fun tutupPopUp() { tampilPopUp = false }
}

/** Satu bagian materi per layar, dengan penanda "Bagian x dari y" dan pilihan bagian lain. */
@Composable
fun MaterialSectionScreen(
    modulId: Int,
    indeks: Int,
    onKembali: () -> Unit,
    onBukaBagian: (Int) -> Unit,
    onKeKuis: () -> Unit,
    onKeDaftarMateri: () -> Unit,
) {
    val modul = Materi.modul(modulId) ?: Materi.semua.first()
    val i = indeks.coerceIn(0, modul.bagian.lastIndex)
    val vm = pakarViewModel { MaterialSectionViewModel(modul, i, it.learningRepository) }
    val peta by vm.bagian.collectAsStateWithLifecycle()
    val sudahSelesai = peta?.get(vm.idBagian)?.selesaiPada != null

    LaunchedEffect(vm.lanjut) {
        vm.lanjut?.let { onBukaBagian(it) }
    }

    MaterialSectionKonten(
        modul = modul,
        indeks = i,
        sudahSelesai = sudahSelesai,
        memuat = vm.memuat,
        galat = vm.galat,
        onKembali = onKembali,
        onTandai = vm::tandai,
        onBukaBagian = onBukaBagian,
        onBukaPopUp = vm::bukaPopUp,
    )

    if (vm.tampilPopUp) {
        PopUpMateriSelesai(
            judulModul = modul.judul,
            keadaan = vm.keadaanPopUp,
            labelLanjut = "Kerjakan kuis",
            onTandai = vm::tandai,
            onLanjut = {
                vm.tutupPopUp()
                onKeKuis()
            },
            onTutup = {
                vm.tutupPopUp()
                onKeDaftarMateri()
            },
        )
    }
}

@Composable
fun MaterialSectionKonten(
    modul: Modul,
    indeks: Int,
    sudahSelesai: Boolean,
    memuat: Boolean,
    galat: String?,
    onKembali: () -> Unit,
    onTandai: () -> Unit,
    onBukaBagian: (Int) -> Unit,
    onBukaPopUp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val gulir = rememberScrollState()
    val total = modul.bagian.size
    val bagian = modul.bagian[indeks]
    PAKARBackground(modifier) {
        Column(Modifier.fillMaxSize()) {
            PAKARTopBar(
                title = modul.judul,
                subtitle = "Bagian ${indeks + 1} dari $total",
                onBack = onKembali,
                terguling = gulir.tergulirLebihDari(),
            )
            BilahProgres(
                nilai = (indeks + 1) / total.toFloat(),
                tinggi = 6.dp,
                modifier = Modifier.padding(horizontal = PAKARDimens.TepiLayar, vertical = 6.dp),
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(gulir)
                    .padding(horizontal = PAKARDimens.TepiLayar)
                    .padding(top = 8.dp, bottom = PAKARDimens.AntarBagian),
                verticalArrangement = Arrangement.spacedBy(PAKARDimens.AntarBagian),
            ) {
                KartuHeaderBagian(bagian)
                BagianMateri(bagian, Modifier.munculBerurutan(0))
                if (galat != null) BannerGalat(galat)

                Pemisah()
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Pilihan Lain dalam Materi Ini",
                    modifier = Modifier.semantics { heading() },
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                modul.bagian.forEachIndexed { i, b ->
                    if (i == indeks) return@forEachIndexed
                    SectionCard(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { onBukaBagian(i) },
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            LencanaNomor(i + 1)
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "Bagian ${i + 1} dari $total",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = AbuHangat,
                                )
                                Text(
                                    text = b.judul ?: "Pengantar",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = CokelatTua,
                                )
                            }
                            ChipStatus("Buka", warnaTitik = Beige, latar = KremHangat)
                        }
                    }
                }
            }
            // Tombol aksi menempel di bawah, seperti versi yang disetujui pemilik.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(KremHangat)
                    .navigationBarsPadding()
                    .padding(horizontal = PAKARDimens.TepiLayar, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.weight(1f)) {
                    PAKARSecondaryButton(
                        text = "Kembali",
                        onClick = onKembali,
                        enabled = !memuat,
                    )
                }
                Box(Modifier.weight(1.3f)) {
                    if (sudahSelesai) {
                        PAKARButton(
                            text = if (indeks < modul.bagian.lastIndex) "Lanjut ke Bagian ${indeks + 2}" else "Lihat penutup materi",
                            onClick = if (indeks < modul.bagian.lastIndex) {
                                { onBukaBagian(indeks + 1) }
                            } else {
                                onBukaPopUp
                            },
                            memuat = memuat,
                        )
                    } else {
                        PAKARButton(
                            text = if (indeks < modul.bagian.lastIndex) "Selesai & Lanjut" else "Selesai",
                            onClick = onTandai,
                            memuat = memuat,
                            getar = true,
                        )
                    }
                }
            }
        }
    }
}


/** Kartu kepala bagian: ilustrasi, chip label, dan keterangan singkat. */
@Composable
private fun KartuHeaderBagian(bagian: Bagian) {
    if (bagian.gambar == null && bagian.label == null && bagian.ringkasan == null) return
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        bagian.gambar?.let {
            IllustrationCard(imageRes = it, contentDescription = null)
        }
        if (bagian.label != null || bagian.ringkasan != null) {
            SectionCard {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    bagian.label?.let { ChipStatus(it, warnaTitik = Anggur, latar = MerahMudaLembut) }
                    bagian.ringkasan?.let {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.bodyMedium,
                            color = CokelatTua,
                        )
                    }
                }
            }
        }
    }
}
