package id.snr.pakar.ui.screens.quiz

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import id.snr.pakar.data.repository.GalatAkun
import id.snr.pakar.data.repository.LearningRepository
import id.snr.pakar.domain.BankSoal
import id.snr.pakar.domain.Materi
import id.snr.pakar.domain.Soal
import id.snr.pakar.ui.components.BannerGalat
import id.snr.pakar.ui.components.BenarSalahPill
import id.snr.pakar.ui.components.BilahProgres
import id.snr.pakar.ui.components.InfoNote
import id.snr.pakar.ui.components.LembarKonfirmasi
import id.snr.pakar.ui.components.LocalRuangBawah
import id.snr.pakar.ui.components.PAKARBackground
import id.snr.pakar.ui.components.PAKARButton
import id.snr.pakar.ui.components.PAKARSecondaryButton
import id.snr.pakar.ui.components.PAKARTopBar
import id.snr.pakar.ui.components.SectionCard
import id.snr.pakar.ui.components.TombolAksiBundar
import id.snr.pakar.ui.components.munculBerurutan
import id.snr.pakar.ui.components.tekanPegas
import id.snr.pakar.ui.components.tergulirLebihDari
import id.snr.pakar.ui.screens.learn.LencanaNomor
import id.snr.pakar.ui.screens.pakarViewModelTersimpan
import id.snr.pakar.ui.theme.AbuHangat
import id.snr.pakar.ui.theme.Anggur
import id.snr.pakar.ui.theme.Beige
import id.snr.pakar.ui.theme.CokelatTua
import id.snr.pakar.ui.theme.GradasiAnggur
import id.snr.pakar.ui.theme.HijauDaun
import id.snr.pakar.ui.theme.LatarBenar
import id.snr.pakar.ui.theme.LocalKurangiGerak
import id.snr.pakar.ui.theme.MerahMudaLembut
import id.snr.pakar.ui.theme.PAKARDimens
import id.snr.pakar.ui.theme.PAKARMotion
import id.snr.pakar.ui.theme.Putih
import id.snr.pakar.ui.theme.PutihKrem
import kotlinx.coroutines.launch

class QuizViewModel(
    private val repo: LearningRepository,
    private val simpanan: SavedStateHandle,
) : ViewModel() {
    /** Nomor soal → jawaban pasien (true = "Benar"). Dipulihkan bila Android sempat menutup aplikasi. */
    val jawaban = mutableStateMapOf<Int, Boolean>().apply { putAll(bacaJawaban(simpanan[KUNCI_JAWABAN])) }
    val modulSelesai = repo.selesai
    var memuat by mutableStateOf(false)
        private set
    var galat by mutableStateOf<String?>(null)
        private set
    var terkirim by mutableStateOf(false)
        private set

    /** Indeks soal yang sedang tampil (0–13); bertahan rotasi dan proses mati (revisi R3). */
    var soalKini by mutableIntStateOf((simpanan.get<Int>(KUNCI_SOAL) ?: 0).coerceIn(0, BankSoal.JUMLAH - 1))
        private set

    /** Dibuat saat pertama dikirim dan dipakai ulang saat "Coba lagi" agar tidak tercatat dua kali. */
    private var idPengerjaan: String?
        get() = simpanan[KUNCI_ID]
        set(v) { simpanan[KUNCI_ID] = v }

    /** Ada jawaban yang belum dikirim: keluar dari layar perlu dikonfirmasi. */
    val adaJawabanBelumTerkirim: Boolean get() = jawaban.isNotEmpty() && !terkirim

    init {
        if (repo.selesai.value == null) viewModelScope.launch { repo.muat() }
    }

    fun jawab(nomor: Int, benar: Boolean) {
        if (memuat) return
        jawaban[nomor] = benar
        galat = null
        simpanan[KUNCI_JAWABAN] = tulisJawaban(jawaban)
    }

    fun keSoal(indeks: Int) {
        soalKini = indeks.coerceIn(0, BankSoal.JUMLAH - 1)
        simpanan[KUNCI_SOAL] = soalKini
    }

    fun kirim() {
        if (memuat || jawaban.size < BankSoal.JUMLAH) return
        val id = idPengerjaan ?: repo.idPengerjaanBaru().also { idPengerjaan = it }
        memuat = true
        galat = null
        viewModelScope.launch {
            repo.kirimKuis(id, jawaban.toMap()).fold(
                onSuccess = { terkirim = true },
                onFailure = { galat = (it as? GalatAkun)?.pesan ?: GalatAkun.Server().pesan },
            )
            memuat = false
        }
    }

    /** Setelah pindah ke layar hasil: kuis siap dikerjakan lagi dari awal. */
    fun mulaiUlang() {
        jawaban.clear()
        simpanan.remove<IntArray>(KUNCI_JAWABAN)
        idPengerjaan = null
        terkirim = false
        keSoal(0)
    }

    internal companion object {
        const val KUNCI_JAWABAN = "jawaban_kuis"
        const val KUNCI_ID = "id_pengerjaan"
        const val KUNCI_SOAL = "soal_kini_kuis"

        /** Jawaban disimpan sebagai larik: indeks = nomor − 1; 0 belum, 1 Benar, 2 Salah. */
        fun tulisJawaban(j: Map<Int, Boolean>): IntArray =
            IntArray(BankSoal.JUMLAH) { i -> when (j[i + 1]) { true -> 1; false -> 2; null -> 0 } }

        fun bacaJawaban(larik: IntArray?): Map<Int, Boolean> = buildMap {
            larik?.forEachIndexed { i, v -> if (v == 1 || v == 2) put(i + 1, v == 1) }
        }
    }
}

/** Nomor soal pertama yang belum dijawab, atau null bila lengkap (revisi R3). */
internal fun nomorKosongPertama(jawaban: Map<Int, Boolean>): Int? =
    BankSoal.semua.firstOrNull { it.nomor !in jawaban }?.nomor

/** Kuis (revisi R3): satu pernyataan per layar, strip nomor 1–14, Sebelumnya/Selanjutnya. */
@Composable
fun QuizScreen(onSelesai: () -> Unit, onRiwayat: () -> Unit, onTinggalkan: () -> Unit) {
    val vm = pakarViewModelTersimpan { c, simpanan -> QuizViewModel(c.learningRepository, simpanan) }
    val modul by vm.modulSelesai.collectAsStateWithLifecycle()
    var tanyaTinggalkan by rememberSaveable { mutableStateOf(false) }
    // Tombol kembali saat kuis belum dikirim: tanya dulu agar jawaban tidak hilang tanpa sengaja.
    // Pindah tab lewat navigasi bawah tidak perlu ditanya: keadaan kuis disimpan dan dipulihkan.
    BackHandler(enabled = vm.adaJawabanBelumTerkirim) { tanyaTinggalkan = true }
    LaunchedEffect(vm.terkirim) {
        if (vm.terkirim) {
            onSelesai()
            vm.mulaiUlang()
        }
    }
    QuizKonten(
        jawaban = vm.jawaban,
        modulSelesai = modul?.let { s -> Materi.semua.count { Materi.modulSelesai(it, s) } },
        memuat = vm.memuat,
        galat = vm.galat,
        onJawab = vm::jawab,
        onKirim = vm::kirim,
        onRiwayat = onRiwayat,
        soalKini = vm.soalKini,
        onKeSoal = vm::keSoal,
    )
    if (tanyaTinggalkan) {
        val n = vm.jawaban.size
        LembarKonfirmasi(
            ikon = Icons.Rounded.Quiz,
            judul = "Tinggalkan kuis?",
            keterangan = teksTinggalkanKuis(n),
            labelSetuju = "Tinggalkan kuis",
            onSetuju = {
                tanyaTinggalkan = false
                onTinggalkan()
            },
            onBatal = { tanyaTinggalkan = false },
            labelBatal = "Lanjutkan mengerjakan",
        )
    }
}

/** Keterangan lembar "Tinggalkan kuis?". */
internal fun teksTinggalkanKuis(terjawab: Int): String =
    "Kuis belum dikirim. Jika keluar sekarang, $terjawab jawaban yang sudah kamu pilih akan hilang."

@Composable
fun QuizKonten(
    jawaban: Map<Int, Boolean>,
    modulSelesai: Int?,
    memuat: Boolean,
    galat: String?,
    onJawab: (Int, Boolean) -> Unit,
    onKirim: () -> Unit,
    onRiwayat: () -> Unit,
    soalKini: Int = 0,
    onKeSoal: (Int) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val terjawab = jawaban.size
    val indeks = soalKini.coerceIn(0, BankSoal.JUMLAH - 1)
    val soal = BankSoal.semua[indeks]
    val terakhir = indeks == BankSoal.JUMLAH - 1
    val kurangiGerak = LocalKurangiGerak.current
    val gulir = rememberScrollState()
    var tanyaKirim by rememberSaveable { mutableStateOf(false) }
    var peringatanKosong by rememberSaveable { mutableStateOf<Int?>(null) }

    PAKARBackground(modifier) {
        Column(Modifier.fillMaxSize()) {
            PAKARTopBar(
                title = "Kuis",
                terguling = gulir.tergulirLebihDari(),
                actions = { TombolAksiBundar(Icons.Rounded.History, "Riwayat kuis", onRiwayat) },
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(gulir)
                    .padding(horizontal = PAKARDimens.TepiLayar)
                    .padding(top = 8.dp, bottom = PAKARDimens.AntarBagian),
                verticalArrangement = Arrangement.spacedBy(PAKARDimens.AntarKartu),
            ) {
                Column(
                    modifier = Modifier.munculBerurutan(0),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "Kuis Kanker Payudara",
                        modifier = Modifier.semantics { heading() },
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "${BankSoal.JUMLAH} pernyataan, satu per layar. Tombol jawaban: Benar atau Salah.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = AbuHangat,
                    )
                    InfoNote(
                        text = "Kerjakan setelah membaca keempat modul." +
                            (modulSelesai?.let { " Materi yang sudah kamu selesaikan: $it dari ${Materi.semua.size}." } ?: ""),
                    )
                }
                StripNomorSoal(
                    jawaban = jawaban,
                    indeksKini = indeks,
                    onKeSoal = onKeSoal,
                    modifier = Modifier.munculBerurutan(1),
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        Text(
                            text = "Soal ${soal.nomor} dari ${BankSoal.JUMLAH}",
                            style = MaterialTheme.typography.titleSmall,
                            color = Anggur,
                        )
                        BilahProgres(
                            nilai = terjawab / BankSoal.JUMLAH.toFloat(),
                            modifier = Modifier.weight(1f),
                            tinggi = 8.dp,
                        )
                        Text(
                            text = "$terjawab/${BankSoal.JUMLAH} terjawab",
                            style = MaterialTheme.typography.titleSmall,
                            color = CokelatTua,
                        )
                    }
                }
                AnimatedContent(
                    targetState = indeks,
                    transitionSpec = {
                        if (kurangiGerak) {
                            fadeIn(tween(PAKARMotion.SINGKAT)) togetherWith fadeOut(tween(PAKARMotion.SINGKAT))
                        } else {
                            val maju = targetState > initialState
                            (
                                slideInHorizontally(tween(PAKARMotion.GESER, easing = PAKARMotion.Geser)) {
                                    if (maju) it / 3 else -it / 3
                                } + fadeIn(tween(PAKARMotion.SEDANG, easing = PAKARMotion.Standar))
                                ) togetherWith (
                                slideOutHorizontally(tween(PAKARMotion.GESER, easing = PAKARMotion.Geser)) {
                                    if (maju) -it / 3 else it / 3
                                } + fadeOut(tween(PAKARMotion.SEDANG, easing = PAKARMotion.Standar))
                                )
                        }.using(SizeTransform(clip = true))
                    },
                    label = "soalKuis",
                ) { i ->
                    val s = BankSoal.semua[i]
                    KartuSoal(
                        soal = s,
                        jawaban = jawaban[s.nomor],
                        enabled = !memuat,
                        onJawab = { onJawab(s.nomor, it) },
                    )
                }
                BannerGalat(galat)
                Text(
                    text = BankSoal.SUMBER,
                    modifier = Modifier.fillMaxWidth(),
                    style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                    color = AbuHangat,
                    textAlign = TextAlign.Center,
                )
            }
            // Font sistem besar: dua tombol setengah lebar membuat label meluber,
            // jadi ditumpuk penuh (audit font 1,3 dan 2,0).
            val fontBesar = LocalDensity.current.fontScale > 1.15f
            val tombolSebelumnya: @Composable (Modifier) -> Unit = { m ->
                PAKARSecondaryButton(
                    text = "Sebelumnya",
                    onClick = { onKeSoal(indeks - 1) },
                    enabled = indeks > 0 && !memuat,
                    modifier = m,
                )
            }
            val tombolLanjut: @Composable (Modifier) -> Unit = { m ->
                PAKARButton(
                    text = if (terakhir) "Selesai Kuis" else "Selanjutnya",
                    onClick = {
                        if (!terakhir) {
                            onKeSoal(indeks + 1)
                        } else {
                            val kosong = nomorKosongPertama(jawaban)
                            if (kosong != null) peringatanKosong = kosong else tanyaKirim = true
                        }
                    },
                    memuat = memuat,
                    getar = terakhir,
                    modifier = m,
                )
            }
            if (fontBesar) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = PAKARDimens.TepiLayar)
                        .padding(top = 8.dp, bottom = 12.dp + LocalRuangBawah.current),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    tombolLanjut(Modifier.fillMaxWidth())
                    tombolSebelumnya(Modifier.fillMaxWidth())
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = PAKARDimens.TepiLayar)
                        .padding(top = 8.dp, bottom = 12.dp + LocalRuangBawah.current),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    tombolSebelumnya(Modifier.weight(1f))
                    tombolLanjut(Modifier.weight(1f))
                }
            }
        }
    }

    peringatanKosong?.let { kosong ->
        LembarKonfirmasi(
            ikon = Icons.Rounded.Quiz,
            judul = "Masih ada soal kosong",
            keterangan = "Soal nomor $kosong belum dijawab. " +
                "Jawab semua ${BankSoal.JUMLAH} pernyataan untuk menyelesaikan kuis.",
            labelSetuju = "Ke soal $kosong",
            onSetuju = {
                peringatanKosong = null
                onKeSoal(kosong - 1)
            },
            onBatal = { peringatanKosong = null },
            labelBatal = "Tetap di sini",
        )
    }
    if (tanyaKirim) {
        LembarKonfirmasi(
            ikon = Icons.Rounded.Check,
            judul = "Selesaikan kuis?",
            keterangan = "Semua ${BankSoal.JUMLAH} pernyataan sudah terjawab. " +
                "Jawaban yang terkirim tidak bisa diubah; kamu tetap boleh mengerjakan kuis lagi sesudahnya.",
            labelSetuju = "Kirim jawaban",
            onSetuju = {
                tanyaKirim = false
                onKirim()
            },
            onBatal = { tanyaKirim = false },
            memuat = memuat,
            labelBatal = "Periksa lagi",
        )
    }
}

/** Strip nomor 1–14 yang bisa digeser dan diketuk; penanda terjawab (revisi R3). */
@Composable
private fun StripNomorSoal(
    jawaban: Map<Int, Boolean>,
    indeksKini: Int,
    onKeSoal: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val keadaan = rememberLazyListState()
    LaunchedEffect(indeksKini) {
        keadaan.animateScrollToItem((indeksKini - 2).coerceAtLeast(0))
    }
    LazyRow(
        state = keadaan,
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(BankSoal.semua, key = { it.nomor }) { soal ->
            val kini = soal.nomor - 1 == indeksKini
            val terjawab = soal.nomor in jawaban
            val interaksi = remember { MutableInteractionSource() }
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .tekanPegas(interaksi, skala = 0.94f)
                    .clip(CircleShape)
                    .then(
                        when {
                            kini -> Modifier.background(GradasiAnggur, CircleShape)
                            terjawab -> Modifier.background(LatarBenar, CircleShape)
                            else -> Modifier.background(PutihKrem, CircleShape)
                        },
                    )
                    .border(
                        width = if (kini) 2.dp else 1.5.dp,
                        color = when {
                            kini -> Anggur
                            terjawab -> HijauDaun
                            else -> Beige
                        },
                        shape = CircleShape,
                    )
                    .clickable(interactionSource = interaksi, indication = null, role = Role.Button) {
                        onKeSoal(soal.nomor - 1)
                    }
                    .semantics {
                        selected = kini
                        contentDescription = "Soal ${soal.nomor}" +
                            if (terjawab) ", sudah dijawab" else ", belum dijawab"
                    },
                contentAlignment = Alignment.Center,
            ) {
                if (terjawab && !kini) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${soal.nomor}",
                            style = MaterialTheme.typography.titleSmall,
                            color = HijauDaun,
                        )
                        Icon(
                            Icons.Rounded.Check,
                            contentDescription = null,
                            tint = HijauDaun,
                            modifier = Modifier.size(12.dp),
                        )
                    }
                } else {
                    Text(
                        text = "${soal.nomor}",
                        style = MaterialTheme.typography.titleSmall,
                        color = if (kini) Putih else CokelatTua,
                    )
                }
            }
        }
    }
}

@Composable
private fun KartuSoal(
    soal: Soal,
    jawaban: Boolean?,
    enabled: Boolean,
    onJawab: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    SectionCard(modifier) {
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.Top) {
            LencanaNomor(soal.nomor)
            Text(
                text = soal.pernyataan,
                modifier = Modifier.padding(top = 3.dp),
                style = MaterialTheme.typography.bodyLarge,
                color = CokelatTua,
            )
        }
        Spacer(Modifier.height(6.dp))
        BenarSalahPill(jawaban = jawaban, onJawab = onJawab, enabled = enabled)
        if (jawaban == null) {
            Text(
                text = "Belum dijawab",
                style = MaterialTheme.typography.bodySmall,
                color = AbuHangat,
            )
        } else {
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MerahMudaLembut)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Rounded.Check, contentDescription = null, tint = Anggur, modifier = Modifier.size(16.dp))
                Text(
                    text = "Jawabanmu: ${if (jawaban) "Benar" else "Salah"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Anggur,
                )
            }
        }
    }
}
