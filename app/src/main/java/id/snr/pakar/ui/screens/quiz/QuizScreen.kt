package id.snr.pakar.ui.screens.quiz

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.semantics.heading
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
import id.snr.pakar.ui.components.PAKARTopBar
import id.snr.pakar.ui.components.SectionCard
import id.snr.pakar.ui.components.TombolAksiBundar
import id.snr.pakar.ui.components.munculBerurutan
import id.snr.pakar.ui.screens.learn.LencanaNomor
import id.snr.pakar.ui.screens.pakarViewModelTersimpan
import id.snr.pakar.ui.theme.AbuHangat
import id.snr.pakar.ui.theme.BayanganKartu
import id.snr.pakar.ui.theme.CokelatTua
import id.snr.pakar.ui.theme.PAKARDimens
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
    }

    internal companion object {
        const val KUNCI_JAWABAN = "jawaban_kuis"
        const val KUNCI_ID = "id_pengerjaan"

        /** Jawaban disimpan sebagai larik: indeks = nomor − 1; 0 belum, 1 Benar, 2 Salah. */
        fun tulisJawaban(j: Map<Int, Boolean>): IntArray =
            IntArray(BankSoal.JUMLAH) { i -> when (j[i + 1]) { true -> 1; false -> 2; null -> 0 } }

        fun bacaJawaban(larik: IntArray?): Map<Int, Boolean> = buildMap {
            larik?.forEachIndexed { i, v -> if (v == 1 || v == 2) put(i + 1, v == 1) }
        }
    }
}

/** Kuis (plan.md 4.6): 14 pernyataan Benar/Salah, catatan, tombol Selesai aktif bila semua terjawab. */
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

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun QuizKonten(
    jawaban: Map<Int, Boolean>,
    modulSelesai: Int?,
    memuat: Boolean,
    galat: String?,
    onJawab: (Int, Boolean) -> Unit,
    onKirim: () -> Unit,
    onRiwayat: () -> Unit,
    modifier: Modifier = Modifier,
    daftar: LazyListState = rememberLazyListState(),
) {
    val terjawab = jawaban.size
    val lengkap = terjawab == BankSoal.JUMLAH
    // derivedStateOf: bilah atas hanya digambar ulang saat status "terguling" berubah.
    val terguling by remember { derivedStateOf { daftar.firstVisibleItemIndex > 0 || daftar.firstVisibleItemScrollOffset > 0 } }
    PAKARBackground(modifier) {
        Column(Modifier.fillMaxSize()) {
            PAKARTopBar(
                title = "Kuis",
                terguling = terguling,
                actions = { TombolAksiBundar(Icons.Rounded.History, "Riwayat kuis", onRiwayat) },
            )
            LazyColumn(
                state = daftar,
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(
                    start = PAKARDimens.TepiLayar,
                    end = PAKARDimens.TepiLayar,
                    top = 8.dp,
                    bottom = PAKARDimens.AntarBagian + LocalRuangBawah.current,
                ),
                verticalArrangement = Arrangement.spacedBy(PAKARDimens.AntarKartu),
            ) {
                item(key = "kepala") {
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
                            text = "${BankSoal.JUMLAH} pernyataan. Tombol jawaban: Benar atau Salah.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = AbuHangat,
                        )
                        InfoNote(
                            text = "Kerjakan setelah membaca keempat modul." +
                                (modulSelesai?.let { " Materi yang sudah kamu selesaikan: $it dari ${Materi.semua.size}." } ?: ""),
                        )
                        Spacer(Modifier.height(4.dp))
                    }
                }
                stickyHeader(key = "progres") {
                    PitaProgres(terjawab)
                }
                items(BankSoal.semua, key = { it.nomor }) { soal ->
                    KartuSoal(
                        soal = soal,
                        jawaban = jawaban[soal.nomor],
                        enabled = !memuat,
                        onJawab = { onJawab(soal.nomor, it) },
                        modifier = Modifier.munculBerurutan(1 + soal.nomor),
                    )
                }
                item(key = "akhir") {
                    Column(
                        modifier = Modifier.padding(top = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        BannerGalat(galat)
                        PAKARButton(
                            text = "Selesai",
                            onClick = onKirim,
                            enabled = lengkap,
                            memuat = memuat,
                            getar = true,
                        )
                        if (!lengkap) {
                            Text(
                                text = "Jawab semua ${BankSoal.JUMLAH} pernyataan untuk menyelesaikan kuis. " +
                                    "Belum dijawab: ${BankSoal.JUMLAH - terjawab}.",
                                modifier = Modifier.fillMaxWidth(),
                                style = MaterialTheme.typography.bodySmall,
                                color = AbuHangat,
                                textAlign = TextAlign.Center,
                            )
                        }
                        Text(
                            text = BankSoal.SUMBER,
                            modifier = Modifier.fillMaxWidth(),
                            style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                            color = AbuHangat,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
    }
}

/** Pita progres yang menempel di atas saat daftar digulir. */
@Composable
private fun PitaProgres(terjawab: Int) {
    val bentuk = RoundedCornerShape(18.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .shadow(8.dp, bentuk, ambientColor = BayanganKartu, spotColor = BayanganKartu)
            .background(PutihKrem, bentuk)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            text = "$terjawab/${BankSoal.JUMLAH} terjawab",
            style = MaterialTheme.typography.titleSmall,
            color = CokelatTua,
        )
        BilahProgres(nilai = terjawab / BankSoal.JUMLAH.toFloat(), modifier = Modifier.weight(1f), tinggi = 8.dp)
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
    }
}
