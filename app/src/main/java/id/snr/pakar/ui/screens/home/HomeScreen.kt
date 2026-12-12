package id.snr.pakar.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.snr.pakar.data.repository.AuthRepository
import id.snr.pakar.domain.Materi
import id.snr.pakar.domain.SumberDanCatatan
import id.snr.pakar.domain.TataCara
import id.snr.pakar.domain.idBagian
import id.snr.pakar.data.repository.ProgresBagian
import id.snr.pakar.ui.components.BannerGalat
import id.snr.pakar.ui.components.BilahProgres
import id.snr.pakar.ui.components.PAKARSecondaryButton
import id.snr.pakar.ui.components.HeroCard
import id.snr.pakar.ui.components.LocalRuangBawah
import id.snr.pakar.ui.components.PAKARBackground
import id.snr.pakar.ui.components.PAKARButton
import id.snr.pakar.ui.components.SectionCard
import id.snr.pakar.ui.components.munculBerurutan
import id.snr.pakar.ui.screens.auth.LogoUmpku
import id.snr.pakar.ui.screens.learn.KartuModulRingkas
import id.snr.pakar.ui.screens.learn.ProgresViewModel
import id.snr.pakar.ui.screens.pakarViewModel
import id.snr.pakar.ui.theme.AbuHangat
import id.snr.pakar.ui.theme.CokelatTua
import id.snr.pakar.ui.theme.PAKARDimens
import id.snr.pakar.ui.theme.Putih

class SesiViewModel(repo: AuthRepository) : ViewModel() {
    val sesi = repo.sesi
}

/**
 * Beranda (plan.md 4.6 dan dokumen revisi): "Halo, {nama}" di atas kalimat selamat
 * datang, tata cara penggunaan dengan tombol Mulai Belajar di bawahnya, pilihan materi,
 * teks Sumber & catatan versi revisi, dan logo UM PKU.
 */
@Composable
fun HomeScreen(onBukaModul: (Int) -> Unit, onDaftarMateri: () -> Unit) {
    val sesiVm = pakarViewModel { SesiViewModel(it.authRepository) }
    val progresVm = pakarViewModel { ProgresViewModel(it.learningRepository) }
    val sesi by sesiVm.sesi.collectAsStateWithLifecycle(initialValue = null)
    val selesai by progresVm.selesai.collectAsStateWithLifecycle()
    val bagian by progresVm.bagian.collectAsStateWithLifecycle()
    HomeKonten(
        nama = sesi?.fullName,
        selesai = selesai,
        bagian = bagian,
        galat = progresVm.galat,
        onCobaLagi = progresVm::muat,
        onMulaiBelajar = {
            val berikut = Materi.semua.firstOrNull { m ->
                m.bagian.indices.any { bagian?.get(m.idBagian(it))?.selesaiPada == null }
            }
            if (berikut != null) onBukaModul(berikut.id) else onDaftarMateri()
        },
        onBukaModul = onBukaModul,
    )
}

/** Nama untuk sapaan "Halo, {nama}" (plan.md 4.6): nama lengkap, spasi dirapikan. */
internal fun namaSapaan(nama: String?): String = nama?.trim()?.replace(Regex("\\s+"), " ").orEmpty()

@Composable
fun HomeKonten(
    nama: String?,
    selesai: Set<Int>?,
    onMulaiBelajar: () -> Unit,
    onBukaModul: (Int) -> Unit,
    modifier: Modifier = Modifier,
    galat: String? = null,
    onCobaLagi: () -> Unit = {},
    bagian: Map<String, ProgresBagian>? = null,
) {
    val progresGagal = galat != null && selesai == null
    PAKARBackground(modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .padding(horizontal = PAKARDimens.TepiLayar)
                .padding(top = 16.dp, bottom = PAKARDimens.AntarBagian + LocalRuangBawah.current),
            verticalArrangement = Arrangement.spacedBy(PAKARDimens.AntarKartu + 4.dp),
        ) {
            LogoUmpku(Modifier.munculBerurutan(0), lebar = 156.dp)
            Spacer(Modifier.height(4.dp))
            Column(Modifier.munculBerurutan(1), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Halo, ${namaSapaan(nama).ifEmpty { "…" }}",
                    modifier = Modifier.semantics { heading() },
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = "Selamat datang di PAKAR.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = AbuHangat,
                )
            }

            val totalBagian = Materi.semua.sumOf { it.bagian.size }
            val jumlahBagian = Materi.semua.sumOf { m ->
                m.bagian.indices.count { bagian?.get(m.idBagian(it))?.selesaiPada != null }
            }
            HeroCard(Modifier.munculBerurutan(2)) {
                Text(
                    text = "PROGRES MATERI",
                    style = MaterialTheme.typography.labelMedium,
                    color = LocalContentColor.current.copy(alpha = 0.85f),
                )
                Text(
                    text = when {
                        bagian != null -> "$jumlahBagian dari $totalBagian bagian selesai"
                        progresGagal -> "Progres belum bisa dimuat"
                        else -> "…"
                    },
                    style = MaterialTheme.typography.headlineSmall,
                )
                Spacer(Modifier.height(4.dp))
                BilahProgres(
                    nilai = if (totalBagian == 0) 0f else jumlahBagian / totalBagian.toFloat(),
                    warnaJalur = Putih.copy(alpha = 0.25f),
                    isi = SolidColor(Putih),
                )
            }

            if (progresGagal) {
                BannerGalat(galat)
                PAKARSecondaryButton(text = "Coba lagi", onClick = onCobaLagi)
            }
            SectionCard(
                title = TataCara.JUDUL,
                overline = TataCara.SUBJUDUL,
                modifier = Modifier.munculBerurutan(3),
            ) {
                Spacer(Modifier.height(4.dp))
                LangkahTataCara()
            }
            PAKARButton(
                text = "Mulai Belajar",
                onClick = onMulaiBelajar,
                modifier = Modifier.munculBerurutan(4),
                getar = true,
            )

            Spacer(Modifier.height(8.dp))
            Text(
                text = "Pilihan materi",
                modifier = Modifier
                    .munculBerurutan(5)
                    .semantics { heading() },
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary,
            )
            Materi.semua.forEach { modul ->
                KartuModulRingkas(
                    modul = modul,
                    selesai = selesai?.contains(modul.id),
                    onBuka = { onBukaModul(modul.id) },
                    tampilkanStatus = !progresGagal,
                    modifier = Modifier.munculBerurutan(6),
                )
            }

            Spacer(Modifier.height(8.dp))
            SectionCard(title = SumberDanCatatan.JUDUL, modifier = Modifier.munculBerurutan(6)) {
                Text(SumberDanCatatan.TEKS, style = MaterialTheme.typography.bodyMedium, color = CokelatTua)
            }
        }
    }
}
