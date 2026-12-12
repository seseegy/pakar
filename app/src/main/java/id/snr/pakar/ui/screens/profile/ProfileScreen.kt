package id.snr.pakar.ui.screens.profile

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import id.snr.pakar.AppContainer
import id.snr.pakar.BuildConfig
import id.snr.pakar.data.model.Peran
import id.snr.pakar.data.repository.GalatAkun
import id.snr.pakar.data.session.Sesi
import id.snr.pakar.ui.components.AvatarInisial
import id.snr.pakar.ui.components.BannerGalat
import id.snr.pakar.ui.components.InfoNote
import id.snr.pakar.ui.components.BarisMenu
import id.snr.pakar.ui.components.ChipStatus
import id.snr.pakar.ui.components.LembarKonfirmasi
import id.snr.pakar.ui.components.LocalRuangBawah
import id.snr.pakar.ui.components.PAKARBackground
import id.snr.pakar.ui.components.PAKARSecondaryButton
import id.snr.pakar.ui.components.PAKARTopBar
import id.snr.pakar.ui.components.SectionCard
import id.snr.pakar.ui.components.munculBerurutan
import id.snr.pakar.ui.components.tergulirLebihDari
import id.snr.pakar.ui.screens.home.LangkahTataCara
import id.snr.pakar.ui.screens.pakarViewModel
import id.snr.pakar.ui.theme.AbuHangat
import id.snr.pakar.ui.theme.MerahMudaLembut
import id.snr.pakar.ui.theme.Anggur
import id.snr.pakar.ui.theme.PAKARDimens
import id.snr.pakar.ui.theme.PAKARMotion
import id.snr.pakar.util.ApkSiap
import id.snr.pakar.util.AppFileSharer
import id.snr.pakar.util.LaporanKuis
import id.snr.pakar.util.PdfExporter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/** Teks keluar, disalin dari teks persetujuan (PROJECT.md 7). */
const val TEKS_KELUAR = "Keluar hanya mengakhiri sesi di HP. Data yang sudah terkirim tetap tersimpan."

class ProfileViewModel(private val c: AppContainer) : ViewModel() {
    val sesi = c.authRepository.sesi
    var mengekspor by mutableStateOf(false)
        private set
    var galat by mutableStateOf<String?>(null)
        private set
    var pesan by mutableStateOf<String?>(null)
        private set

    /** Berkas PDF siap dibagikan; dikosongkan setelah share sheet dibuka. */
    var berkasSiap by mutableStateOf<File?>(null)
        private set
    var keluarMemuat by mutableStateOf(false)
        private set
    var keluarSelesai by mutableStateOf(false)
        private set

    fun ekspor() {
        if (mengekspor) return
        mengekspor = true
        galat = null
        pesan = null
        berkasSiap = null
        viewModelScope.launch {
            val s = c.authRepository.sesi.first()
            c.learningRepository.riwayatKuis().fold(
                onSuccess = { daftar ->
                    if (daftar.isEmpty()) {
                        galat = "Belum ada hasil kuis untuk diekspor. Kerjakan kuis lebih dulu."
                    } else {
                        val laporan = LaporanKuis(
                            nama = s?.fullName ?: "Pasien PAKAR",
                            email = s?.email,
                            diekspor = System.currentTimeMillis(),
                            // Analisis penelitian memakai pengerjaan pertama; riwayat
                            // terbaru dulu, jadi ambil yang terakhir.
                            hasil = listOfNotNull(daftar.lastOrNull()),
                        )
                        runCatching {
                            withContext(Dispatchers.IO) {
                                val berkas = PdfExporter.berkasEkspor(c.konteks)
                                PdfExporter.tulis(c.konteks, laporan, berkas)
                                berkas to PdfExporter.simpanKeUnduhan(c.konteks, berkas, berkas.name)
                            }
                        }.fold(
                            onSuccess = { (berkas, simpan) ->
                                simpan.fold(
                                    onSuccess = { pesan = it },
                                    onFailure = {
                                        // Android 9 ke bawah: fallback ke share sheet.
                                        berkasSiap = berkas
                                        pesan = "PDF dibuat. Pilih aplikasi untuk menyimpan atau membagikannya."
                                    },
                                )
                            },
                            onFailure = { galat = "PDF belum bisa dibuat. Coba lagi." },
                        )
                    }
                },
                onFailure = { galat = (it as? GalatAkun)?.pesan ?: GalatAkun.Server().pesan },
            )
            mengekspor = false
        }
    }

    fun sudahDibagikan() { berkasSiap = null }

    /** Keluar (plan.md 5.4): mengakhiri sesi tanpa menghapus data penelitian di server. */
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

/** Profil (plan.md 4.6): data diri, akun (ubah nama, ganti kata sandi), riwayat pembelajaran, bantuan, tentang aplikasi, keluar, ekspor PDF. */
@Composable
fun ProfileScreen(
    onProgress: () -> Unit,
    onRiwayat: () -> Unit,
    onTentang: () -> Unit,
    onSumber: () -> Unit,
    onUbahNama: () -> Unit,
    onGantiSandi: () -> Unit,
    onKeluar: () -> Unit,
) {
    val vm = pakarViewModel { ProfileViewModel(it) }
    val sesi by vm.sesi.collectAsStateWithLifecycle(initialValue = null)
    val konteks = LocalContext.current
    val scope = rememberCoroutineScope()
    var tanyaKeluar by rememberSaveable { mutableStateOf(false) }
    var bagikanTerbuka by rememberSaveable { mutableStateOf(false) }
    var apk by remember { mutableStateOf<ApkSiap?>(null) }
    var memuatApk by remember { mutableStateOf(false) }
    var pesanApk by remember { mutableStateOf<String?>(null) }
    var galatApk by remember { mutableStateOf<String?>(null) }

    val pemilihLokasi = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/vnd.android.package-archive"),
    ) { uri ->
        val siap = apk
        if (uri != null && siap != null) {
            scope.launch {
                AppFileSharer.tulisKeUri(konteks, uri, siap).fold(
                    onSuccess = { pesanApk = it; galatApk = null },
                    onFailure = { galatApk = it.localizedMessage ?: "APK gagal disimpan." },
                )
            }
        }
    }

    LaunchedEffect(vm.berkasSiap) {
        vm.berkasSiap?.let {
            runCatching { PdfExporter.bagikan(konteks, it) }
            vm.sudahDibagikan()
        }
    }
    LaunchedEffect(vm.keluarSelesai) { if (vm.keluarSelesai) onKeluar() }

    ProfileKonten(
        sesi = sesi,
        mengekspor = vm.mengekspor,
        galat = vm.galat,
        pesan = vm.pesan,
        onProgress = onProgress,
        onRiwayat = onRiwayat,
        onEkspor = vm::ekspor,
        onTentang = onTentang,
        onSumber = onSumber,
        onUbahNama = onUbahNama,
        onGantiSandi = onGantiSandi,
        onKeluar = { tanyaKeluar = true },
        onBagikanAplikasi = {
            if (!memuatApk) {
                memuatApk = true
                galatApk = null
                pesanApk = null
                scope.launch {
                    AppFileSharer.siapkan(konteks).fold(
                        onSuccess = { apk = it; bagikanTerbuka = true },
                        onFailure = { galatApk = it.localizedMessage ?: "APK tidak dapat disiapkan." },
                    )
                    memuatApk = false
                }
            }
        },
    )
    if (bagikanTerbuka) {
        BagikanAplikasiSheet(
            ukuranApk = apk?.ukuranMb,
            memuat = memuatApk,
            pesan = pesanApk,
            galat = galatApk,
            onBagikanFile = { apk?.let { AppFileSharer.bagikan(konteks, it) } },
            onSimpanDrive = { pemilihLokasi.launch(AppFileSharer.NAMA_APK) },
            onSimpanUnduhan = {
                apk?.let { siap ->
                    scope.launch {
                        AppFileSharer.simpanKeUnduhan(konteks, siap).fold(
                            onSuccess = { pesanApk = it; galatApk = null },
                            onFailure = { galatApk = it.localizedMessage ?: "APK gagal disimpan." },
                        )
                    }
                }
            },
            onBagikanPesan = { AppFileSharer.bagikanPesan(konteks, BuildConfig.VERSION_NAME) },
            onTutup = { bagikanTerbuka = false },
        )
    }
    if (tanyaKeluar) {
        LembarKonfirmasi(
            ikon = Icons.AutoMirrored.Rounded.Logout,
            judul = "Keluar dari akun?",
            keterangan = TEKS_KELUAR,
            labelSetuju = "Keluar",
            onSetuju = vm::keluar,
            onBatal = { tanyaKeluar = false },
            memuat = vm.keluarMemuat,
        )
    }
}

@Composable
fun ProfileKonten(
    sesi: Sesi?,
    mengekspor: Boolean,
    galat: String?,
    onProgress: () -> Unit,
    onRiwayat: () -> Unit,
    onEkspor: () -> Unit,
    onTentang: () -> Unit,
    onSumber: () -> Unit,
    onUbahNama: () -> Unit,
    onGantiSandi: () -> Unit,
    onKeluar: () -> Unit,
    modifier: Modifier = Modifier,
    onBagikanAplikasi: () -> Unit = {},
    pesan: String? = null,
) {
    val gulir = rememberScrollState()
    var bantuanTerbuka by rememberSaveable { mutableStateOf(false) }
    PAKARBackground(modifier) {
        Column(Modifier.fillMaxSize()) {
            PAKARTopBar(title = "Profil", terguling = gulir.tergulirLebihDari())
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(gulir)
                    .padding(horizontal = PAKARDimens.TepiLayar)
                    .padding(top = 8.dp, bottom = PAKARDimens.AntarBagian + LocalRuangBawah.current),
                verticalArrangement = Arrangement.spacedBy(PAKARDimens.AntarKartu + 4.dp),
            ) {
                SectionCard(overline = "Data diri", modifier = Modifier.munculBerurutan(0)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        AvatarInisial(sesi?.fullName)
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(sesi?.fullName ?: "…", style = MaterialTheme.typography.titleLarge, color = Anggur)
                            sesi?.email?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = AbuHangat) }
                            ChipStatus(
                                if (sesi?.peran == Peran.ADMIN) "Admin" else "Pasien",
                                warnaTitik = Anggur,
                                latar = MerahMudaLembut,
                            )
                        }
                    }
                }

                SectionCard(overline = "Akun", modifier = Modifier.munculBerurutan(1)) {
                    BarisMenu(Icons.Rounded.Badge, "Ubah nama", onUbahNama, keterangan = "Perbaiki nama lengkapmu")
                    BarisMenu(Icons.Rounded.Key, "Ganti kata sandi", onGantiSandi, keterangan = "Buat kata sandi baru untuk masuk")
                }

                SectionCard(overline = "Riwayat pembelajaran", modifier = Modifier.munculBerurutan(2)) {
                    BarisMenu(Icons.AutoMirrored.Rounded.TrendingUp, "Progress belajar", onProgress, keterangan = "Materi dan kuis yang sudah selesai")
                    BarisMenu(Icons.Rounded.History, "Riwayat kuis", onRiwayat, keterangan = "Tanggal, skor, dan kategori")
                    BarisMenu(
                        Icons.Rounded.PictureAsPdf,
                        "Ekspor hasil kuis (PDF)",
                        onEkspor,
                        keterangan = "Simpan atau bagikan hasil kuismu",
                        memuat = mengekspor,
                    )
                }
                BannerGalat(galat)
                pesan?.let { InfoNote(text = it) }

                SectionCard(overline = "Bantuan", modifier = Modifier.munculBerurutan(3)) {
                    BarisMenu(
                        Icons.AutoMirrored.Rounded.MenuBook,
                        "Tata cara penggunaan",
                        onClick = { bantuanTerbuka = !bantuanTerbuka },
                        keterangan = if (bantuanTerbuka) "Ketuk untuk menutup" else "Ketuk untuk membuka",
                    )
                    AnimatedVisibility(
                        visible = bantuanTerbuka,
                        enter = fadeIn(tween(PAKARMotion.SEDANG)) + expandVertically(tween(PAKARMotion.SEDANG, easing = PAKARMotion.TegasMelambat)),
                        exit = fadeOut(tween(PAKARMotion.SINGKAT)) + shrinkVertically(tween(PAKARMotion.SEDANG)),
                    ) {
                        LangkahTataCara(Modifier.padding(start = 4.dp, top = 4.dp, bottom = 8.dp))
                    }
                }

                SectionCard(overline = "Tentang", modifier = Modifier.munculBerurutan(4)) {
                    BarisMenu(Icons.Rounded.Info, "Tentang aplikasi", onTentang, keterangan = "Tujuan, versi, dan disclaimer")
                    BarisMenu(Icons.Rounded.Bookmarks, "Sumber", onSumber, keterangan = "13 rujukan materi dan kuis")
                }

                PAKARSecondaryButton(text = "Keluar", onClick = onKeluar, modifier = Modifier.munculBerurutan(5))
                Text(
                    TEKS_KELUAR,
                    style = MaterialTheme.typography.bodySmall,
                    color = AbuHangat,
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                )
            }
        }
    }
}
