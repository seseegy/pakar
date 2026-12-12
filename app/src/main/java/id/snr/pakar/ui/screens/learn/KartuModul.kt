package id.snr.pakar.ui.screens.learn

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import id.snr.pakar.domain.Modul
import id.snr.pakar.ui.components.ChipStatus
import id.snr.pakar.ui.components.IllustrationCard
import id.snr.pakar.ui.components.SectionCard
import id.snr.pakar.ui.components.kilauMemuat
import id.snr.pakar.ui.theme.AbuHangat
import id.snr.pakar.ui.theme.Anggur
import id.snr.pakar.ui.theme.Beige
import id.snr.pakar.ui.theme.HijauDaun
import id.snr.pakar.ui.theme.KremHangat
import id.snr.pakar.ui.theme.LatarBenar
import id.snr.pakar.ui.theme.MerahMudaLembut
import id.snr.pakar.ui.theme.PAKARShape

/**
 * Status sebuah modul dari bagian yang selesai; null = belum dimuat.
 * [jumlahSelesai] dari [totalBagian] bagian (revisi R2).
 */
@Composable
fun StatusModul(jumlahSelesai: Int?, totalBagian: Int, modifier: Modifier = Modifier) {
    when {
        jumlahSelesai == null -> Box(modifier.width(92.dp).height(26.dp).clip(PAKARShape.Chip).kilauMemuat())
        jumlahSelesai >= totalBagian -> ChipStatus("Selesai dibaca", warnaTitik = HijauDaun, latar = LatarBenar, modifier = modifier)
        jumlahSelesai > 0 -> ChipStatus("$jumlahSelesai dari $totalBagian bagian", warnaTitik = Anggur, latar = MerahMudaLembut, modifier = modifier)
        else -> ChipStatus("Belum dibaca", warnaTitik = Beige, latar = KremHangat, modifier = modifier)
    }
}

/** Kartu modul besar untuk daftar materi: ilustrasi utuh, nomor, judul, status. */
@Composable
fun KartuModulBesar(modul: Modul, jumlahSelesai: Int?, onBuka: () -> Unit, modifier: Modifier = Modifier, tampilkanStatus: Boolean = true) {
    SectionCard(
        modifier = modifier.semantics(mergeDescendants = true) {
            contentDescription = "Materi ${modul.id}: ${modul.judul}"
        },
        onClick = onBuka,
    ) {
        IllustrationCard(imageRes = modul.ilustrasi, contentDescription = null)
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("MATERI ${modul.id}", style = MaterialTheme.typography.labelMedium, color = AbuHangat)
                Text(modul.judul, style = MaterialTheme.typography.titleLarge, color = Anggur)
                if (tampilkanStatus) StatusModul(jumlahSelesai, modul.bagian.size)
            }
            PanahBundar()
        }
    }
}

/** Kartu modul ringkas untuk Beranda: gambar kecil utuh di kiri, judul dan status di kanan. */
@Composable
fun KartuModulRingkas(modul: Modul, jumlahSelesai: Int?, onBuka: () -> Unit, modifier: Modifier = Modifier, tampilkanStatus: Boolean = true) {
    SectionCard(
        modifier = modifier.semantics(mergeDescendants = true) {
            contentDescription = "Materi ${modul.id}: ${modul.judul}"
        },
        onClick = onBuka,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            val painter = painterResource(modul.ilustrasi)
            val ukuran = painter.intrinsicSize
            Image(
                painter = painter,
                contentDescription = null,
                modifier = Modifier
                    .width(104.dp)
                    .aspectRatio(if (ukuran.height > 0f) ukuran.width / ukuran.height else 16f / 9f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MerahMudaLembut),
                contentScale = ContentScale.Fit,
            )
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("MATERI ${modul.id}", style = MaterialTheme.typography.labelMedium, color = AbuHangat)
                Text(modul.judul, style = MaterialTheme.typography.titleMedium, color = Anggur)
                if (tampilkanStatus) StatusModul(jumlahSelesai, modul.bagian.size)
            }
        }
    }
}

@Composable
private fun PanahBundar() {
    Box(
        Modifier
            .size(40.dp)
            .background(MerahMudaLembut, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = Anggur, modifier = Modifier.size(20.dp))
    }
}
