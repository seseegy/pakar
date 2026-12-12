package id.snr.pakar.ui.screens.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.PersonSearch
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.HourglassEmpty
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.snr.pakar.AppContainer
import id.snr.pakar.data.model.AdminPatient
import id.snr.pakar.data.model.DataDashboard
import id.snr.pakar.data.repository.GalatAkun
import id.snr.pakar.domain.Kategori
import id.snr.pakar.domain.Materi
import id.snr.pakar.ui.components.AngkaNaik
import id.snr.pakar.ui.components.BannerGalat
import id.snr.pakar.ui.components.BilahBertumpuk
import id.snr.pakar.ui.components.BilahProgres
import id.snr.pakar.ui.components.ChipKategori
import id.snr.pakar.ui.components.DeretChipFilter
import id.snr.pakar.ui.components.HeroCard
import id.snr.pakar.ui.components.KeadaanKosong
import id.snr.pakar.ui.components.KolomCari
import id.snr.pakar.ui.components.LembarKonfirmasi
import id.snr.pakar.ui.components.PAKARBackground
import id.snr.pakar.ui.components.PAKARButton
import id.snr.pakar.ui.components.PAKARSecondaryButton
import id.snr.pakar.ui.components.PAKARTopBar
import id.snr.pakar.ui.components.PotonganBilah
import id.snr.pakar.ui.components.SectionCard
import id.snr.pakar.ui.components.StatTile
import id.snr.pakar.ui.components.TombolAksiBundar
import id.snr.pakar.ui.components.kilauMemuat
import id.snr.pakar.ui.components.munculBerurutan
import id.snr.pakar.ui.screens.pakarViewModel
import id.snr.pakar.ui.screens.profile.TEKS_KELUAR
import id.snr.pakar.ui.theme.AbuHangat
import id.snr.pakar.ui.theme.AngkaTabular
import id.snr.pakar.ui.theme.AnggurTua
import id.snr.pakar.ui.theme.CokelatTua
import id.snr.pakar.ui.theme.HijauDaun
import id.snr.pakar.ui.theme.KuningMadu
import id.snr.pakar.ui.theme.PAKARDimens
import id.snr.pakar.ui.theme.PAKARShape
import id.snr.pakar.ui.theme.Putih
import id.snr.pakar.util.CsvExporter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Filter daftar pasien. Kategori mengacu pada pengerjaan pertama (dipakai analisis). */
enum class FilterPasien(val label: String) {
    SEMUA("Semua"),
    BELUM_KUIS("Belum kuis"),
    BAIK("Baik"),
    CUKUP("Cukup"),
    KURANG("Kurang"),
    MENGULANG("Mengulang"),
}

/** Menyaring pasien menurut nama (tanpa beda huruf besar-kecil) dan [filter]. */
fun saringPasien(daftar: List<AdminPatient>, cari: String, filter: FilterPasien): List<AdminPatient> {
    val kata = cari.trim().lowercase()
    return daftar.filter { p ->
        (kata.isEmpty() || kata in p.nama.lowercase()) && when (filter) {
            FilterPasien.SEMUA -> true
            FilterPasien.BELUM_KUIS -> p.jumlahKuis == 0
            FilterPasien.BAIK -> p.kategoriPertama == Kategori.BAIK
            FilterPasien.CUKUP -> p.kategoriPertama == Kategori.CUKUP
            FilterPasien.KURANG -> p.kategoriPertama == Kategori.KURANG
            FilterPasien.MENGULANG -> p.jumlahKuis > 1
        }
    }
}

/** Keadaan dashboard (plan.md 4.7). */
sealed interface KeadaanDashboard {
    data object Memuat : KeadaanDashboard
    data class Galat(val pesan: String) : KeadaanDashboard
    data class Ada(val data: DataDashboard) : KeadaanDashboard
}

class AdminDashboardViewModel(private val c: AppContainer) : ViewModel() {
    var keadaan by mutableStateOf<KeadaanDashboard>(KeadaanDashboard.Memuat)
        private set
    var menyegarkan by mutableStateOf(false)
        private set
    var mengekspor by mutableStateOf(false)
        private set
    var galatEkspor by mutableStateOf<String?>(null)
        private set
    var berkasSiap by mutableStateOf<File?>(null)
        private set
    var keluarMemuat by mutableStateOf(false)
        private set
    var keluarSelesai by mutableStateOf(false)
        private set

    init { muat() }

    fun muat(segarkan: Boolean = false) {
        if (segarkan) menyegarkan = true else keadaan = KeadaanDashboard.Memuat
        viewModelScope.launch {
            c.adminRepository.muatDashboard().fold(
                onSuccess = { keadaan = KeadaanDashboard.Ada(it) },
                onFailure = {
                    val pesan = (it as? GalatAkun)?.pesan ?: GalatAkun.Server().pesan
                    // Saat menyegarkan, data lama tetap tampil; galat cukup di banner ekspor.
                    if (segarkan && keadaan is KeadaanDashboard.Ada) galatEkspor = pesan else keadaan = KeadaanDashboard.Galat(pesan)
                },
            )
            menyegarkan = false
        }
    }

    /** Ekspor CSV semua pasien (plan.md 6.4). */
    fun ekspor() {
        val data = (keadaan as? KeadaanDashboard.Ada)?.data ?: return
        if (mengekspor) return
        mengekspor = true
        galatEkspor = null
        viewModelScope.launch {
            galatEkspor = runCatching {
                withContext(Dispatchers.IO) {
                    val berkas = CsvExporter.berkasEkspor(c.konteks)
                    CsvExporter.tulis(berkas, CsvExporter.buat(data.pasien))
                    berkas
                }
            }.fold(onSuccess = { berkasSiap = it; null }, onFailure = { "CSV belum bisa dibuat. Coba lagi." })
            mengekspor = false
        }
    }

    fun sudahDibagikan() { berkasSiap = null }

    fun keluar() {
        if (keluarMemuat) return
        keluarMemuat = true
        viewModelScope.launch {
            c.authRepository.keluar()
            c.learningRepository.bersihkan()
            keluarSelesai = true
        }
    }
}

/** Dashboard admin (plan.md 4.6 dan 6.2). */
@Composable
fun AdminDashboardScreen(onBukaPasien: (String) -> Unit, onGantiSandi: () -> Unit, onKeluar: () -> Unit) {
    val vm = pakarViewModel { AdminDashboardViewModel(it) }
    val konteks = LocalContext.current
    var tanyaKeluar by rememberSaveable { mutableStateOf(false) }
    var cari by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf(FilterPasien.SEMUA) }

    LaunchedEffect(vm.berkasSiap) {
        vm.berkasSiap?.let {
            runCatching { CsvExporter.bagikan(konteks, it) }
            vm.sudahDibagikan()
        }
    }
    LaunchedEffect(vm.keluarSelesai) { if (vm.keluarSelesai) onKeluar() }

    AdminDashboardKonten(
        keadaan = vm.keadaan,
        cari = cari,
        filter = filter,
        menyegarkan = vm.menyegarkan,
        mengekspor = vm.mengekspor,
        galatEkspor = vm.galatEkspor,
        onCari = { cari = it },
        onFilter = { filter = it },
        onSegarkan = { vm.muat(segarkan = true) },
        onCobaLagi = { vm.muat() },
        onEkspor = vm::ekspor,
        onBukaPasien = onBukaPasien,
        onGantiSandi = onGantiSandi,
        onKeluar = { tanyaKeluar = true },
    )
    if (tanyaKeluar) {
        LembarKonfirmasi(
            ikon = Icons.AutoMirrored.Rounded.Logout,
            judul = "Keluar dari akun admin?",
            keterangan = TEKS_KELUAR,
            labelSetuju = "Keluar",
            onSetuju = vm::keluar,
            onBatal = { tanyaKeluar = false },
            memuat = vm.keluarMemuat,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardKonten(
    keadaan: KeadaanDashboard,
    cari: String,
    filter: FilterPasien,
    menyegarkan: Boolean,
    mengekspor: Boolean,
    galatEkspor: String?,
    onCari: (String) -> Unit,
    onFilter: (FilterPasien) -> Unit,
    onSegarkan: () -> Unit,
    onCobaLagi: () -> Unit,
    onEkspor: () -> Unit,
    onBukaPasien: (String) -> Unit,
    onGantiSandi: () -> Unit,
    onKeluar: () -> Unit,
    modifier: Modifier = Modifier,
    daftar: LazyListState = rememberLazyListState(),
) {
    val terguling by remember { derivedStateOf { daftar.firstVisibleItemIndex > 0 || daftar.firstVisibleItemScrollOffset > 0 } }
    PAKARBackground(modifier) {
        Column(Modifier.fillMaxSize()) {
            PAKARTopBar(
                title = "Dashboard admin",
                terguling = terguling,
                actions = {
                    TombolAksiBundar(Icons.Rounded.Key, "Ganti kata sandi", onGantiSandi)
                    TombolAksiBundar(Icons.AutoMirrored.Rounded.Logout, "Keluar", onKeluar)
                },
            )
            PullToRefreshBox(isRefreshing = menyegarkan, onRefresh = onSegarkan, modifier = Modifier.weight(1f)) {
                LazyColumn(
                    state = daftar,
                    modifier = Modifier.fillMaxSize().navigationBarsPadding(),
                    contentPadding = PaddingValues(PAKARDimens.TepiLayar, 8.dp, PAKARDimens.TepiLayar, PAKARDimens.AntarBagian),
                    verticalArrangement = Arrangement.spacedBy(PAKARDimens.AntarKartu + 4.dp),
                ) {
                    when (keadaan) {
                        KeadaanDashboard.Memuat -> items(4) {
                            Box(Modifier.fillMaxWidth().height(if (it == 0) 170.dp else 110.dp).clip(PAKARShape.Kartu).kilauMemuat())
                        }
                        is KeadaanDashboard.Galat -> item {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                BannerGalat(keadaan.pesan)
                                PAKARSecondaryButton(text = "Coba lagi", onClick = onCobaLagi)
                            }
                        }
                        is KeadaanDashboard.Ada -> isiDashboard(
                            data = keadaan.data,
                            cari = cari,
                            filter = filter,
                            mengekspor = mengekspor,
                            galatEkspor = galatEkspor,
                            onCari = onCari,
                            onFilter = onFilter,
                            onEkspor = onEkspor,
                            onBukaPasien = onBukaPasien,
                        )
                    }
                }
            }
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.isiDashboard(
    data: DataDashboard,
    cari: String,
    filter: FilterPasien,
    mengekspor: Boolean,
    galatEkspor: String?,
    onCari: (String) -> Unit,
    onFilter: (FilterPasien) -> Unit,
    onEkspor: () -> Unit,
    onBukaPasien: (String) -> Unit,
) {
    val r = data.ringkasan
    item(key = "hero") {
        HeroCard(Modifier.munculBerurutan(0)) {
            Text("PASIEN TERDAFTAR", style = MaterialTheme.typography.labelMedium, color = LocalContentColor.current.copy(alpha = 0.85f))
            AngkaNaik(r.totalPasien.toDouble(), gaya = MaterialTheme.typography.displaySmall, warna = Putih)
            Text(
                "${r.sudahKuis} sudah mengerjakan kuis · ${r.totalPasien - r.sudahKuis} belum",
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                "${r.bagianSelesai} bagian materi selesai",
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
    item(key = "statistik") {
        Column(Modifier.munculBerurutan(1), verticalArrangement = Arrangement.spacedBy(PAKARDimens.AntarKartu)) {
            // IntrinsicSize.Min + fillMaxHeight: kedua ubin dalam satu baris selalu sama tinggi.
            Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(PAKARDimens.AntarKartu)) {
                StatTile(Icons.Rounded.Quiz, r.sudahKuis.toDouble(), "Sudah kuis", Modifier.weight(1f).fillMaxHeight())
                StatTile(Icons.Rounded.Repeat, r.mengulang.toDouble(), "Mengulang kuis", Modifier.weight(1f).fillMaxHeight())
            }
            Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(PAKARDimens.AntarKartu)) {
                StatTile(Icons.Rounded.Star, r.rataRataSkorPertama, "Rata-rata skor pertama", Modifier.weight(1f).fillMaxHeight(), desimal = 1)
                StatTile(Icons.Rounded.HourglassEmpty, (r.totalPasien - r.sudahKuis).toDouble(), "Belum kuis", Modifier.weight(1f).fillMaxHeight())
            }
        }
    }
    item(key = "kategori") {
        SectionCard(title = "Kategori pengerjaan pertama", modifier = Modifier.munculBerurutan(2)) {
            BilahBertumpuk(
                listOf(
                    PotonganBilah("Baik", r.baik, HijauDaun),
                    PotonganBilah("Cukup", r.cukup, KuningMadu),
                    PotonganBilah("Kurang", r.kurang, AnggurTua),
                ),
            )
        }
    }
    item(key = "modul") {
        SectionCard(title = "Modul diselesaikan", modifier = Modifier.munculBerurutan(3)) {
            data.modul.forEach { m ->
                val judul = Materi.modul(m.modulId)?.judul ?: "Materi ${m.modulId}"
                Column(Modifier.padding(vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("${m.modulId}. $judul", style = MaterialTheme.typography.bodyMedium, color = CokelatTua, modifier = Modifier.weight(1f))
                        Column(horizontalAlignment = Alignment.End) {
                            Text("${m.selesai}/${m.totalPasien}", style = MaterialTheme.typography.titleSmall.merge(AngkaTabular), color = CokelatTua)
                            Text(
                                "${m.bagianSelesai}/${m.totalBagian} bagian",
                                style = MaterialTheme.typography.labelSmall,
                                color = AbuHangat,
                            )
                        }
                    }
                    BilahProgres(if (m.totalPasien == 0) 0f else m.selesai / m.totalPasien.toFloat(), tinggi = 8.dp)
                }
            }
        }
    }
    item(key = "ekspor") {
        Column(Modifier.munculBerurutan(4), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            BannerGalat(galatEkspor)
            PAKARButton(text = "Ekspor CSV (semua pasien)", onClick = onEkspor, memuat = mengekspor, enabled = data.pasien.isNotEmpty())
            Text(
                "Satu baris per pasien; analisis memakai kolom pengerjaan pertama.",
                style = MaterialTheme.typography.bodySmall,
                color = AbuHangat,
            )
        }
    }
    val tersaring = saringPasien(data.pasien, cari, filter)
    item(key = "judulPasien") {
        Column(Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                "Daftar pasien (${data.pasien.size})",
                modifier = Modifier.semantics { heading() },
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary,
            )
            KolomCari(cari, onCari, petunjuk = "Cari nama pasien")
            DeretChipFilter(FilterPasien.entries.map { it to it.label }, filter, onFilter)
        }
    }
    if (data.pasien.isEmpty()) {
        item(key = "kosong") {
            KeadaanKosong(Icons.Rounded.Groups, "Belum ada pasien", "Pasien yang mendaftar lewat aplikasi akan tampil di sini.")
        }
    } else if (tersaring.isEmpty()) {
        item(key = "takCocok") {
            KeadaanKosong(Icons.Rounded.PersonSearch, "Tidak ada yang cocok", "Ubah kata pencarian atau pilih filter lain.")
        }
    } else {
        items(tersaring, key = { it.id }) { p -> KartuPasien(p, onBuka = { onBukaPasien(p.id) }) }
    }
}

private val formatTanggal get() = SimpleDateFormat("d MMM yyyy", Locale.forLanguageTag("id-ID"))

@Composable
private fun KartuPasien(p: AdminPatient, onBuka: () -> Unit) {
    SectionCard(
        modifier = Modifier.semantics(mergeDescendants = true) {
            contentDescription = "${p.nama}, ${p.modulSelesai} dari 4 modul, ${p.bagianSelesai} bagian, " +
                "${p.jumlahKuis} kali kuis" + (p.skorPertama?.let { ", skor pertama $it" } ?: "")
        },
        onClick = onBuka,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(p.nama, style = MaterialTheme.typography.titleMedium, color = CokelatTua)
                Text(
                    "Terdaftar " + (p.terdaftar?.let { formatTanggal.format(Date(it)) } ?: "-") +
                        " · Modul ${p.modulSelesai}/4 · ${p.bagianSelesai} bagian · Kuis ${p.jumlahKuis}×",
                    style = MaterialTheme.typography.bodySmall,
                    color = AbuHangat,
                )
                p.kategoriPertama?.let { ChipKategori(it) }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    p.skorPertama?.let { "$it%" } ?: "–",
                    style = MaterialTheme.typography.headlineSmall.merge(AngkaTabular),
                    color = MaterialTheme.colorScheme.primary,
                )
                Text("skor pertama", style = MaterialTheme.typography.labelSmall, color = AbuHangat)
            }
        }
    }
}

