package id.snr.pakar.ui.screens.learn

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.snr.pakar.domain.Bagian
import id.snr.pakar.domain.Blok
import id.snr.pakar.domain.Materi
import id.snr.pakar.domain.Modul
import id.snr.pakar.ui.components.BannerGalat
import id.snr.pakar.ui.components.BilahProgres
import id.snr.pakar.ui.components.ChipStatus
import id.snr.pakar.ui.components.IllustrationCard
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
import id.snr.pakar.ui.theme.GradasiAnggur
import id.snr.pakar.ui.theme.HijauDaun
import id.snr.pakar.ui.theme.KremHangat
import id.snr.pakar.ui.theme.LatarBenar
import id.snr.pakar.ui.theme.PAKARDimens
import id.snr.pakar.ui.theme.Putih

/**
 * Detail satu bagian materi (revisi R2, next-next seperti aplikasi lama):
 * "Bagian x dari y", bilah posisi, isi bagian, Pilihan Lain dalam Materi Ini,
 * dan bilah bawah Kembali / Selesai & Lanjut. Pop-up selesai hanya muncul
 * setelah bagian terakhir modul tuntas.
 */
@Composable
fun MaterialSectionScreen(
    modulId: Int,
    bagianId: String,
    onKembali: () -> Unit,
    onBukaBagian: (Int, String) -> Unit,
    onBukaModul: (Int) -> Unit,
    onKeKuis: () -> Unit,
    onKeDaftarMateri: () -> Unit,
) {
    val modul = Materi.modul(modulId) ?: Materi.semua.first()
    val bagian = Materi.bagian(modul.id, bagianId) ?: modul.bagian.first()
    val vm = pakarViewModel { MaterialViewModel(modul, it.learningRepository) }
    val selesai by vm.selesai.collectAsStateWithLifecycle()
    val berikut = Materi.modul(modul.id + 1)
    val labelLanjut = if (berikut != null) "Lanjut ke Materi ${berikut.id}" else "Kerjakan kuis"

    MaterialSectionKonten(
        modul = modul,
        bagian = bagian,
        selesai = selesai,
        menyimpan = vm.menyimpan,
        galatSimpan = vm.galatSimpan,
        onKembali = onKembali,
        onBagianSebelumnya = {
            val i = modul.bagian.indexOf(bagian)
            if (i > 0) onBukaBagian(modul.id, modul.bagian[i - 1].id) else onKembali()
        },
        onSelesaiLanjut = {
            vm.selesaiDanLanjut(bagian) { tujuan -> onBukaBagian(modul.id, tujuan.id) }
        },
        onBukaBagian = { tujuan -> onBukaBagian(modul.id, tujuan.id) },
    )

    if (vm.tampilPopUp) {
        PopUpMateriSelesai(
            judulModul = modul.judul,
            keadaan = vm.keadaanPopUp,
            labelLanjut = labelLanjut,
            onTandai = { vm.tandaiDariPopUp(bagian) },
            onLanjut = {
                vm.tutupPopUp()
                if (berikut != null) onBukaModul(berikut.id) else onKeKuis()
            },
            onTutup = {
                // Tersimpan: "Kembali ke daftar materi". Galat: "Baca lagi" tetap di sini.
                val tersimpan = vm.keadaanPopUp is id.snr.pakar.ui.components.KeadaanPopUp.Tersimpan
                vm.tutupPopUp()
                if (tersimpan) onKeDaftarMateri()
            },
        )
    }
}

@Composable
fun MaterialSectionKonten(
    modul: Modul,
    bagian: Bagian,
    selesai: Set<String>?,
    menyimpan: Boolean,
    galatSimpan: String?,
    onKembali: () -> Unit,
    onBagianSebelumnya: () -> Unit,
    onSelesaiLanjut: () -> Unit,
    onBukaBagian: (Bagian) -> Unit,
    modifier: Modifier = Modifier,
    akordeonTerbukaAwal: Int = -1,
) {
    val gulir = rememberScrollState()
    val posisi = modul.bagian.indexOf(bagian) + 1
    val total = modul.bagian.size
    val bagianIniSelesai = selesai?.contains(bagian.id)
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
                    .padding(horizontal = PAKARDimens.TepiLayar)
                    .padding(top = 8.dp, bottom = PAKARDimens.AntarBagian),
                verticalArrangement = Arrangement.spacedBy(PAKARDimens.AntarKartu + 4.dp),
            ) {
                Column(
                    modifier = Modifier.munculBerurutan(0),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    // Kepala layar paritas aplikasi lama: teks kecil merah muda
                    // "Bagian x dari y", judul modul di bawahnya, bilah progres.
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = "Bagian $posisi dari $total",
                            style = MaterialTheme.typography.labelLarge,
                            color = Anggur,
                        )
                        if (bagianIniSelesai == true) {
                            ChipStatus("Selesai", warnaTitik = HijauDaun, latar = LatarBenar)
                        }
                    }
                    Text(
                        text = modul.judul,
                        style = MaterialTheme.typography.bodyLarge,
                        color = AbuHangat,
                    )
                    BilahProgres(
                        nilai = posisi / total.toFloat(),
                        modifier = Modifier.semantics {
                            contentDescription = "Bagian $posisi dari $total"
                        },
                    )
                    Text(
                        text = bagian.judul,
                        modifier = Modifier.semantics { heading() },
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                IllustrationCard(
                    imageRes = bagian.ilustrasi,
                    contentDescription = bagian.keteranganIlustrasi,
                    modifier = Modifier.munculBerurutan(1),
                    lencana = bagian.lencanaIlustrasi,
                    keterangan = bagian.keteranganIlustrasi.takeIf { bagian.lencanaIlustrasi != null },
                )
                Column(
                    modifier = Modifier.munculBerurutan(2),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    bagian.isi.forEach { blok ->
                        if (blok is Blok.Akordeon) {
                            AkordeonMateri(blok.butir, terbukaAwal = akordeonTerbukaAwal)
                        } else {
                            BlokMateri(blok)
                        }
                    }
                }
                PilihanLain(
                    modul = modul,
                    kini = bagian,
                    selesai = selesai,
                    onBukaBagian = onBukaBagian,
                    modifier = Modifier.munculBerurutan(3),
                )
            }
            BilahBawahBagian(
                posisi = posisi,
                total = total,
                menyimpan = menyimpan,
                galatSimpan = galatSimpan,
                onKembali = onBagianSebelumnya,
                onSelesaiLanjut = onSelesaiLanjut,
            )
        }
    }
}

/** Kartu "Pilihan Lain dalam Materi Ini": bagian lain modul yang sama. */
@Composable
private fun PilihanLain(
    modul: Modul,
    kini: Bagian,
    selesai: Set<String>?,
    onBukaBagian: (Bagian) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Pilihan Lain dalam Materi Ini",
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary,
        )
        modul.bagian.forEachIndexed { i, bagian ->
            if (bagian.id == kini.id) return@forEachIndexed
            val sudah = selesai?.contains(bagian.id)
            SectionCard(
                modifier = Modifier.semantics(mergeDescendants = true) {
                    contentDescription = "Bagian ${i + 1}: ${bagian.judul}" +
                        when (sudah) {
                            true -> ", selesai"
                            false -> ", belum selesai"
                            null -> ""
                        }
                },
                onClick = { onBukaBagian(bagian) },
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    if (sudah == true) {
                        Box(
                            Modifier.size(32.dp).background(GradasiAnggur, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.Check, contentDescription = null, tint = Putih, modifier = Modifier.size(18.dp))
                        }
                    } else {
                        LencanaNomor(i + 1)
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(bagian.judul, style = MaterialTheme.typography.titleMedium, color = CokelatTua)
                        Text(
                            text = when (sudah) {
                                true -> "Selesai dibaca"
                                false -> "Belum dibaca"
                                null -> "Bagian ${i + 1} dari ${modul.bagian.size}"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = AbuHangat,
                        )
                    }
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
}

/** Bilah bawah tetap: Kembali dan Selesai & Lanjut (revisi R2). */
@Composable
private fun BilahBawahBagian(
    posisi: Int,
    total: Int,
    menyimpan: Boolean,
    galatSimpan: String?,
    onKembali: () -> Unit,
    onSelesaiLanjut: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(KremHangat.copy(alpha = 0.97f))
            .navigationBarsPadding()
            .padding(horizontal = PAKARDimens.TepiLayar, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(Beige))
        if (galatSimpan != null) BannerGalat(galatSimpan)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PAKARSecondaryButton(
                text = "Kembali",
                onClick = onKembali,
                enabled = !menyimpan,
                modifier = Modifier.weight(1f),
            )
            PAKARButton(
                text = if (posisi >= total) "Selesai" else "Selesai & Lanjut",
                onClick = onSelesaiLanjut,
                memuat = menyimpan,
                getar = true,
                modifier = Modifier.weight(1.4f),
            )
        }
    }
}
