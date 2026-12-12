package id.snr.pakar.ui.screens.quiz

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Quiz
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import id.snr.pakar.data.repository.GalatAkun
import id.snr.pakar.data.repository.LearningRepository
import id.snr.pakar.domain.BankSoal
import id.snr.pakar.domain.Materi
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
import id.snr.pakar.ui.screens.pakarViewModelTersimpan
import id.snr.pakar.ui.theme.AbuHangat
import id.snr.pakar.ui.theme.Anggur
import id.snr.pakar.ui.theme.Beige
import id.snr.pakar.ui.theme.CokelatTua
import id.snr.pakar.ui.theme.KremHangat
import id.snr.pakar.ui.theme.LatarCukup
import id.snr.pakar.ui.theme.MerahMudaLembut
import id.snr.pakar.ui.theme.PAKARDimens
import id.snr.pakar.ui.theme.PAKARMotion
import id.snr.pakar.ui.theme.PAKARShape
import id.snr.pakar.ui.theme.Putih
import id.snr.pakar.ui.theme.PutihKrem
import kotlinx.coroutines.launch

class QuizViewModel(
    private val repo: LearningRepository,
    private val simpanan: SavedStateHandle,
) : ViewModel() {
    /** Nomor soal → jawaban pasien (true = "Benar"). Dipulihkan bila Android sempat menutup aplikasi. */
    val jawaban = mutableStateMapOf<Int, Boolean>().apply { putAll(bacaJawaban(simpanan[KUNCI_JAWABAN])) }

    /** Indeks soal yang sedang ditampilkan (0–13). */
    var indeks by mutableIntStateOf((simpanan[KUNCI_INDEKS] ?: 0).coerceIn(0, BankSoal.JUMLAH - 1))
        private set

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

    val adaJawabanBelumTerkirim: Boolean get() = jawaban.isNotEmpty() && !terkirim
    val semuaTerjawab: Boolean get() = jawaban.size == BankSoal.JUMLAH
    val jumlahTerjawab: Int get() = jawaban.size

    init {
        if (repo.selesai.value == null) viewModelScope.launch { repo.muat() }
    }

    fun jawab(nomor: Int, benar: Boolean) {
        if (memuat) return
        jawaban[nomor] = benar
        galat = null
        simpanan[KUNCI_JAWABAN] = tulisJawaban(jawaban)
    }

    fun ke(i: Int) {
        indeks = i.coerceIn(0, BankSoal.JUMLAH - 1)
        simpanan[KUNCI_INDEKS] = indeks
        galat = null
    }

    fun berikut() = ke(indeks + 1)
    fun sebelumnya() = ke(indeks - 1)

    fun pertamaBelumDijawab(): Int =
        BankSoal.semua.indexOfFirst { it.nomor !in jawaban }.coerceAtLeast(0)

    fun kirim() {
        if (memuat || !semuaTerjawab) return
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
        simpanan.remove<Int>(KUNCI_INDEKS)
        idPengerjaan = null
        terkirim = false
        indeks = 0
    }

    internal companion object {
        const val KUNCI_JAWABAN = "jawaban_kuis"
        const val KUNCI_ID = "id_pengerjaan"
        const val KUNCI_INDEKS = "indeks_kuis"

        /** Jawaban disimpan sebagai larik: indeks = nomor − 1; 0 belum, 1 Benar, 2 Salah. */
        fun tulisJawaban(j: Map<Int, Boolean>): IntArray =
            IntArray(BankSoal.JUMLAH) { i -> when (j[i + 1]) { true -> 1; false -> 2; null -> 0 } }

        fun bacaJawaban(larik: IntArray?): Map<Int, Boolean> = buildMap {
            larik?.forEachIndexed { i, v -> if (v == 1 || v == 2) put(i + 1, v == 1) }
        }
    }
}

/** Kuis (satu pernyataan per layar): strip 1–14, Sebelumnya/Selanjutnya, konfirmasi selesai. */
@Composable
fun QuizScreen(onSelesai: () -> Unit, onRiwayat: () -> Unit, onTinggalkan: () -> Unit) {
    val vm = pakarViewModelTersimpan { c, simpanan -> QuizViewModel(c.learningRepository, simpanan) }
    val modul by vm.modulSelesai.collectAsStateWithLifecycle()
    var tanyaTinggalkan by rememberSaveable { mutableStateOf(false) }
    var tanyaSelesai by rememberSaveable { mutableStateOf(false) }
    var peringatan by rememberSaveable { mutableStateOf(false) }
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
        indeks = vm.indeks,
        jumlahTerjawab = vm.jumlahTerjawab,
        modulSelesai = modul?.size,
        memuat = vm.memuat,
        galat = vm.galat,
        peringatan = peringatan,
        onJawab = vm::jawab,
        onKe = vm::ke,
        onSebelumnya = vm::sebelumnya,
        onSelanjutnya = vm::berikut,
        onSelesai = {
            if (vm.semuaTerjawab) {
                tanyaSelesai = true
            } else {
                peringatan = true
                vm.ke(vm.pertamaBelumDijawab())
            }
        },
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
    if (tanyaSelesai) {
        LembarKonfirmasi(
            ikon = Icons.Rounded.Quiz,
            judul = "Selesaikan kuis?",
            keterangan = "Semua 14 pernyataan sudah kamu jawab. Setelah dikirim, jawaban tidak dapat diubah " +
                "dan hasilnya langsung tersimpan.",
            labelSetuju = "Kirim jawaban",
            onSetuju = {
                tanyaSelesai = false
                vm.kirim()
            },
            onBatal = { tanyaSelesai = false },
            labelBatal = "Periksa lagi",
            memuat = vm.memuat,
        )
    }
}

/** Keterangan lembar "Tinggalkan kuis?". */
internal fun teksTinggalkanKuis(terjawab: Int): String =
    "Kuis belum dikirim. Jika keluar sekarang, $terjawab jawaban yang sudah kamu pilih akan hilang."

@Composable
fun QuizKonten(
    jawaban: Map<Int, Boolean>,
    indeks: Int,
    jumlahTerjawab: Int,
    modulSelesai: Int?,
    memuat: Boolean,
    galat: String?,
    peringatan: Boolean,
    onJawab: (Int, Boolean) -> Unit,
    onKe: (Int) -> Unit,
    onSebelumnya: () -> Unit,
    onSelanjutnya: () -> Unit,
    onSelesai: () -> Unit,
    onRiwayat: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val i = indeks.coerceIn(0, BankSoal.semua.lastIndex)
    val soal = BankSoal.semua[i]
    val total = BankSoal.JUMLAH
    val lengkap = jumlahTerjawab == total
    PAKARBackground(modifier) {
        Column(Modifier.fillMaxSize()) {
            PAKARTopBar(
                title = "Kuis",
                actions = { TombolAksiBundar(Icons.Rounded.History, "Riwayat kuis", onRiwayat) },
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = PAKARDimens.TepiLayar)
                    .padding(top = 4.dp, bottom = PAKARDimens.AntarBagian),
                verticalArrangement = Arrangement.spacedBy(PAKARDimens.AntarKartu),
            ) {
                Text(
                    text = "Kuis Kanker Payudara",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = "Soal ${i + 1} dari $total · $jumlahTerjawab terjawab",
                    style = MaterialTheme.typography.bodyLarge,
                    color = AbuHangat,
                )
                BilahProgres(nilai = jumlahTerjawab / total.toFloat(), tinggi = 8.dp)
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 4.dp),
                ) {
                    items((0 until total).toList()) { idx ->
                        val nomor = idx + 1
                        val aktif = idx == i
                        val terjawab = jawaban.containsKey(nomor)
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        aktif -> Anggur
                                        terjawab -> MerahMudaLembut
                                        else -> PutihKrem
                                    },
                                )
                                .border(
                                    width = if (aktif) 0.dp else 1.dp,
                                    color = if (terjawab) Anggur else Beige,
                                    shape = CircleShape,
                                )
                                .clickable(role = Role.Tab) { onKe(idx) }
                                .semantics {
                                    contentDescription = "Soal $nomor, " +
                                        when {
                                            aktif -> "sedang dibuka"
                                            terjawab -> "sudah dijawab"
                                            else -> "belum dijawab"
                                        }
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "$nomor",
                                style = MaterialTheme.typography.labelLarge,
                                color = when {
                                    aktif -> Putih
                                    terjawab -> Anggur
                                    else -> AbuHangat
                                },
                            )
                        }
                    }
                }
                SectionCard(Modifier.munculBerurutan(0)) {
                    Text(
                        text = "Pernyataan ${soal.nomor}",
                        style = MaterialTheme.typography.labelLarge,
                        color = Anggur,
                    )
                    Text(
                        text = soal.pernyataan,
                        style = MaterialTheme.typography.titleLarge,
                        color = CokelatTua,
                    )
                    Spacer(Modifier.height(4.dp))
                    BenarSalahPill(
                        jawaban = jawaban[soal.nomor],
                        onJawab = { onJawab(soal.nomor, it) },
                        enabled = !memuat,
                    )
                }
                if (i == 0) {
                    InfoNote(
                        text = "Kerjakan setelah membaca keempat modul." +
                            (modulSelesai?.let { " Materi yang sudah kamu selesaikan: $it dari ${Materi.semua.size}." } ?: ""),
                    )
                }
                AnimatedVisibility(
                    visible = peringatan && !lengkap,
                    enter = fadeIn(tween(PAKARMotion.SEDANG)) +
                        expandVertically(tween(PAKARMotion.SEDANG, easing = PAKARMotion.TegasMelambat)),
                    exit = fadeOut(tween(PAKARMotion.SINGKAT)) + shrinkVertically(tween(PAKARMotion.SINGKAT)),
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .background(LatarCukup, RoundedCornerShape(14.dp))
                            .clickable { onKe(BankSoal.semua.indexOfFirst { it.nomor !in jawaban }.coerceAtLeast(0)) }
                            .padding(12.dp),
                    ) {
                        Text(
                            text = "Semua $total pernyataan wajib dijawab sebelum menyelesaikan kuis. " +
                                "Ketuk di sini untuk menuju soal yang belum dijawab.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CokelatTua,
                        )
                    }
                }
                BannerGalat(galat)
                if (i == BankSoal.semua.lastIndex) {
                    Text(
                        text = BankSoal.SUMBER,
                        style = MaterialTheme.typography.bodySmall,
                        color = AbuHangat,
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(KremHangat)
                    .padding(
                        start = PAKARDimens.TepiLayar,
                        end = PAKARDimens.TepiLayar,
                        top = 10.dp,
                        bottom = LocalRuangBawah.current + 10.dp,
                    ),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.weight(1f)) {
                    PAKARSecondaryButton(
                        text = "Sebelumnya",
                        onClick = onSebelumnya,
                        enabled = i > 0 && !memuat,
                    )
                }
                Box(Modifier.weight(1.3f)) {
                    if (i < BankSoal.semua.lastIndex) {
                        PAKARButton(
                            text = "Selanjutnya",
                            onClick = onSelanjutnya,
                            enabled = !memuat,
                        )
                    } else {
                        PAKARButton(
                            text = "Selesai",
                            onClick = onSelesai,
                            memuat = memuat,
                            getar = true,
                        )
                    }
                }
            }
        }
    }
}
