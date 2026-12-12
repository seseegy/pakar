package id.snr.pakar.ui.screens.admin

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.snr.pakar.data.repository.AdminRepository
import id.snr.pakar.data.repository.DetailPasien
import id.snr.pakar.data.repository.GalatAkun
import id.snr.pakar.data.repository.HasilKuis
import id.snr.pakar.domain.BankSoal
import id.snr.pakar.domain.Materi
import id.snr.pakar.ui.components.AvatarInisial
import id.snr.pakar.ui.components.BannerGalat
import id.snr.pakar.ui.components.ChipKategori
import id.snr.pakar.ui.components.ChipStatus
import id.snr.pakar.ui.components.PAKARBackground
import id.snr.pakar.ui.components.PAKARSecondaryButton
import id.snr.pakar.ui.components.PAKARTopBar
import id.snr.pakar.ui.components.SectionCard
import id.snr.pakar.ui.components.kilauMemuat
import id.snr.pakar.ui.components.munculBerurutan
import id.snr.pakar.ui.components.tergulirLebihDari
import id.snr.pakar.ui.screens.learn.LencanaNomor
import id.snr.pakar.ui.screens.pakarViewModel
import id.snr.pakar.ui.theme.AbuHangat
import id.snr.pakar.ui.theme.AngkaTabular
import id.snr.pakar.ui.theme.Anggur
import id.snr.pakar.ui.theme.AnggurTua
import id.snr.pakar.ui.theme.Beige
import id.snr.pakar.ui.theme.CokelatTua
import id.snr.pakar.ui.theme.HijauDaun
import id.snr.pakar.ui.theme.KremHangat
import id.snr.pakar.ui.theme.LatarBenar
import id.snr.pakar.ui.theme.LatarSalah
import id.snr.pakar.ui.theme.PAKARDimens
import id.snr.pakar.ui.theme.PAKARMotion
import id.snr.pakar.ui.theme.PAKARShape
import id.snr.pakar.util.Formatters
import kotlinx.coroutines.launch

sealed interface KeadaanDetail {
    data object Memuat : KeadaanDetail
    data class Galat(val pesan: String) : KeadaanDetail
    data class Ada(val detail: DetailPasien) : KeadaanDetail
}

class AdminPatientDetailViewModel(private val pasienId: String, private val repo: AdminRepository) : ViewModel() {
    var keadaan by mutableStateOf<KeadaanDetail>(KeadaanDetail.Memuat)
        private set

    init { muat() }

    fun muat() {
        keadaan = KeadaanDetail.Memuat
        viewModelScope.launch {
            keadaan = repo.muatDetail(pasienId).fold(
                onSuccess = { KeadaanDetail.Ada(it) },
                onFailure = { KeadaanDetail.Galat((it as? GalatAkun)?.pesan ?: GalatAkun.Server().pesan) },
            )
        }
    }
}

/** Detail pasien (plan.md 4.6 dan 6.3): data pasien, progres modul, pengerjaan kuis beserta jawaban. */
@Composable
fun AdminPatientDetailScreen(pasienId: String, onKembali: () -> Unit) {
    val vm = pakarViewModel { AdminPatientDetailViewModel(pasienId, it.adminRepository) }
    AdminPatientDetailKonten(vm.keadaan, onKembali, onCobaLagi = vm::muat)
}

private fun waktu(ms: Long?): String = ms?.let { Formatters.tanggalJam(it) } ?: "-"

@Composable
fun AdminPatientDetailKonten(
    keadaan: KeadaanDetail,
    onKembali: () -> Unit,
    onCobaLagi: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val gulir = rememberScrollState()
    PAKARBackground(modifier) {
        Column(Modifier.fillMaxSize()) {
            PAKARTopBar(
                // Nama lengkap ditampilkan utuh di kartu data; judul tetap pendek agar tidak terpotong.
                title = "Detail pasien",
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
                when (keadaan) {
                    KeadaanDetail.Memuat -> repeat(3) {
                        Box(Modifier.fillMaxWidth().height(if (it == 0) 150.dp else 220.dp).clip(PAKARShape.Kartu).kilauMemuat())
                    }
                    is KeadaanDetail.Galat -> {
                        BannerGalat(keadaan.pesan)
                        PAKARSecondaryButton(text = "Coba lagi", onClick = onCobaLagi)
                    }
                    is KeadaanDetail.Ada -> IsiDetail(keadaan.detail)
                }
            }
        }
    }
}

@Composable
private fun IsiDetail(d: DetailPasien) {
    val p = d.pasien
    SectionCard(overline = "Data pasien", modifier = Modifier.munculBerurutan(0)) {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
            AvatarInisial(p.nama, ukuran = 56.dp)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(p.nama, style = MaterialTheme.typography.titleLarge, color = Anggur)
                Text("Terdaftar ${waktu(p.terdaftar)}", style = MaterialTheme.typography.bodySmall, color = AbuHangat)
            }
        }
        BarisData("Persetujuan data", if (p.setujuPada != null) waktu(p.setujuPada) else "Tidak tercatat")
        BarisData("Versi persetujuan", "${p.versiPersetujuan}")
        BarisData("Cara masuk", p.labelCaraMasuk)
        BarisData("Panduan", if (p.panduanSelesai) "Sudah dilihat" else "Belum dilihat")
        BarisData("Modul selesai", "${p.modulSelesai} dari 4")
        BarisData("Bagian selesai", "${p.bagianSelesai} dari ${Materi.semua.sumOf { it.bagian.size }}")
        BarisData("Pengerjaan kuis", "${p.jumlahKuis} kali")
    }

    SectionCard(title = "Progres materi per bagian", modifier = Modifier.munculBerurutan(1)) {
        Materi.semua.forEach { m ->
            val selesai = d.modul.containsKey(m.id)
            val bagianSelesai = m.bagian.count { d.bagian.containsKey(it.id) }
            Row(Modifier.padding(top = 10.dp, bottom = 2.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(Modifier.weight(1f)) {
                    Text("${m.id}. ${m.judul}", style = MaterialTheme.typography.bodyLarge, color = CokelatTua)
                    Text(
                        "$bagianSelesai dari ${m.bagian.size} bagian" +
                            if (selesai) " · selesai ${waktu(d.modul[m.id])}" else "",
                        style = MaterialTheme.typography.bodySmall, color = AbuHangat,
                    )
                }
                when {
                    selesai -> ChipStatus("Selesai", HijauDaun, LatarBenar)
                    bagianSelesai > 0 -> ChipStatus("Sedang dibaca", Anggur, LatarSalah)
                    else -> ChipStatus("Belum", Beige, KremHangat)
                }
            }
            m.bagian.forEach { b ->
                val tuntas = d.bagian.containsKey(b.id)
                Row(
                    Modifier.fillMaxWidth().padding(start = 12.dp, top = 3.dp, bottom = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        Modifier.size(22.dp).background(if (tuntas) LatarBenar else KremHangat, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (tuntas) {
                            Icon(Icons.Rounded.Check, contentDescription = null, tint = HijauDaun, modifier = Modifier.size(13.dp))
                        }
                    }
                    Column(Modifier.weight(1f)) {
                        Text(b.judul, style = MaterialTheme.typography.bodyMedium, color = if (tuntas) CokelatTua else AbuHangat)
                        if (tuntas) Text(waktu(d.bagian[b.id]), style = MaterialTheme.typography.bodySmall, color = AbuHangat)
                    }
                    Text(
                        if (tuntas) "Selesai" else "Belum",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (tuntas) HijauDaun else AbuHangat,
                    )
                }
            }
        }
    }

    Text(
        "Pengerjaan kuis (${d.kuis.size})",
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 4.dp).munculBerurutan(2),
    )
    if (d.kuis.isEmpty()) {
        SectionCard(Modifier.munculBerurutan(2)) {
            Text("Pasien ini belum mengerjakan kuis.", style = MaterialTheme.typography.bodyLarge, color = AbuHangat)
        }
    }
    d.kuis.forEachIndexed { i, h -> KartuPengerjaan(h, ke = i + 1, terbukaAwal = i == 0, modifier = Modifier.munculBerurutan(3)) }
}

@Composable
private fun BarisData(label: String, nilai: String) {
    Row(Modifier.fillMaxWidth().padding(top = 6.dp)) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = AbuHangat, modifier = Modifier.weight(1f))
        Text(nilai, style = MaterialTheme.typography.titleSmall, color = CokelatTua)
    }
}

/** Satu pengerjaan kuis; bisa dibuka untuk melihat 14 jawaban dan kecocokannya dengan kunci. */
@Composable
private fun KartuPengerjaan(h: HasilKuis, ke: Int, terbukaAwal: Boolean, modifier: Modifier = Modifier) {
    var terbuka by rememberSaveable(h.id) { mutableStateOf(terbukaAwal) }
    val putar by animateFloatAsState(if (terbuka) 180f else 0f, tween(PAKARMotion.SEDANG), label = "panahPengerjaan")
    SectionCard(
        modifier = modifier,
        overline = if (ke == 1) "Pengerjaan pertama (untuk analisis)" else "Pengerjaan ke-$ke",
        onClick = { terbuka = !terbuka },
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(waktu(h.selesaiPada), style = MaterialTheme.typography.titleMedium, color = CokelatTua)
                Text("${h.nilai.benar} benar · ${h.nilai.salah} salah", style = MaterialTheme.typography.bodySmall, color = AbuHangat)
                ChipKategori(h.nilai.kategori)
            }
            Text("${h.nilai.skor}%", style = MaterialTheme.typography.headlineLarge.merge(AngkaTabular), color = Anggur)
            Icon(
                Icons.Rounded.KeyboardArrowDown,
                contentDescription = if (terbuka) "Tutup jawaban" else "Lihat jawaban",
                tint = AbuHangat,
                modifier = Modifier.rotate(putar),
            )
        }
        AnimatedVisibility(
            visible = terbuka,
            enter = fadeIn(tween(PAKARMotion.SEDANG)) + expandVertically(tween(PAKARMotion.SEDANG, easing = PAKARMotion.TegasMelambat)),
            exit = fadeOut(tween(PAKARMotion.SINGKAT)) + shrinkVertically(tween(PAKARMotion.SEDANG)),
        ) {
            Column(Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                BankSoal.semua.forEach { soal ->
                    val jawab = h.jawaban[soal.nomor]
                    val cocok = jawab != null && jawab == soal.kunciBenar
                    Row(
                        modifier = Modifier.semantics(mergeDescendants = true) {
                            contentDescription = "Pernyataan ${soal.nomor}: dijawab ${jawab?.let { if (it) "Benar" else "Salah" } ?: "tidak ada"}, " +
                                if (cocok) "sesuai kunci" else "tidak sesuai kunci"
                        },
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        LencanaNomor(soal.nomor)
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(soal.pernyataan, style = MaterialTheme.typography.bodyMedium, color = CokelatTua)
                            Text(
                                "Jawaban: ${jawab?.let { if (it) "Benar" else "Salah" } ?: "-"} · Kunci: ${if (soal.kunciBenar) "Benar" else "Salah"}",
                                style = MaterialTheme.typography.labelMedium,
                                color = AbuHangat,
                            )
                        }
                        Box(
                            Modifier
                                .size(26.dp)
                                .background(if (cocok) LatarBenar else LatarSalah, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                if (cocok) Icons.Rounded.Check else Icons.Rounded.Close,
                                contentDescription = null,
                                tint = if (cocok) HijauDaun else AnggurTua,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
