package id.snr.pakar.ui.screens.auth

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import id.snr.pakar.R
import id.snr.pakar.ui.components.munculBerurutan
import id.snr.pakar.ui.theme.AbuHangat
import id.snr.pakar.ui.theme.Anggur
import id.snr.pakar.ui.theme.BayanganTombol
import id.snr.pakar.ui.theme.Beige
import id.snr.pakar.ui.theme.CokelatTua
import id.snr.pakar.ui.theme.LocalKurangiGerak
import id.snr.pakar.ui.theme.PAKARShape
import id.snr.pakar.ui.theme.Putih
import id.snr.pakar.ui.theme.PutihKrem
import id.snr.pakar.ui.components.tekanPegas

/** Ikon aplikasi dalam ubin bersudut lembut dengan bayangan anggur. */
@Composable
fun UbinIkonAplikasi(modifier: Modifier = Modifier, ukuran: Dp = 60.dp) {
    val bentuk = RoundedCornerShape(ukuran * 0.3f)
    Image(
        painter = painterResource(R.drawable.pakar_app_icon),
        contentDescription = "Ikon PAKAR",
        modifier = modifier
            .size(ukuran)
            .shadow(14.dp, bentuk, ambientColor = BayanganTombol, spotColor = BayanganTombol)
            .clip(bentuk),
        contentScale = ContentScale.Crop,
    )
}

/** Logo Universitas Muhammadiyah PKU Surakarta, utuh sesuai rasio aslinya (1280×388). */
@Composable
fun LogoUmpku(modifier: Modifier = Modifier, lebar: Dp = 240.dp) {
    Image(
        painter = painterResource(R.drawable.logo_umpku_official),
        contentDescription = null,
        modifier = modifier
            .width(lebar)
            .aspectRatio(1280f / 388f)
            .semantics { contentDescription = "Logo Universitas Muhammadiyah PKU Surakarta" },
        contentScale = ContentScale.Fit,
    )
}

/** Judul serif dan keterangan di atas formulir, muncul berurutan. */
@Composable
fun KepalaFormulir(
    judul: String,
    keterangan: String,
    modifier: Modifier = Modifier,
    urutanAwal: Int = 0,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = judul,
            modifier = Modifier
                .munculBerurutan(urutanAwal)
                .semantics { heading() },
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = keterangan,
            modifier = Modifier.munculBerurutan(urutanAwal + 1),
            style = MaterialTheme.typography.bodyLarge,
            color = AbuHangat,
        )
    }
}

/** Tiga titik anggur yang berdenyut bergantian; diam bila "Hapus animasi" menyala. */
@Composable
fun TitikMemuat(modifier: Modifier = Modifier) {
    val kurangiGerak = LocalKurangiGerak.current
    val transisi = rememberInfiniteTransition(label = "titikMemuat")
    Row(
        modifier = modifier.semantics { contentDescription = "Memuat" },
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        repeat(3) { i ->
            val fase by transisi.animateFloat(
                initialValue = 0.35f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 520, delayMillis = i * 140),
                    repeatMode = RepeatMode.Reverse,
                ),
                label = "titik$i",
            )
            val nilai = if (kurangiGerak) 0.7f else fase
            Box(
                Modifier
                    .size(10.dp)
                    .graphicsLayer {
                        alpha = nilai
                        scaleX = 0.8f + nilai * 0.2f
                        scaleY = 0.8f + nilai * 0.2f
                    }
                    .background(Anggur, CircleShape),
            )
        }
    }
}


/**
 * Tombol masuk dengan Google. Bukan tombol utama (anggur) agar tetap ada satu aksi
 * utama di layar Masuk, tetapi tetap setinggi tombol PAKAR dan mudah disentuh.
 */
@Composable
fun TombolGoogle(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    memuat: Boolean = false,
) {
    val interaksi = remember { MutableInteractionSource() }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .tekanPegas(interaksi)
            .clip(PAKARShape.Tombol)
            .background(PutihKrem)
            .border(1.5.dp, Beige, PAKARShape.Tombol)
            .clickable(
                interactionSource = interaksi,
                indication = ripple(color = Anggur),
                enabled = !memuat,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Box(
            Modifier
                .size(36.dp)
                .background(Putih, CircleShape)
                .border(1.dp, Beige, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                "G",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = androidx.compose.ui.unit.TextUnit(16f, androidx.compose.ui.unit.TextUnitType.Sp),
                    lineHeight = androidx.compose.ui.unit.TextUnit(16f, androidx.compose.ui.unit.TextUnitType.Sp),
                ),
                color = Anggur,
            )
        }
        Spacer(Modifier.width(12.dp))
        Text(
            text = if (memuat) "Menghubungkan…" else "Masuk dengan Google",
            style = MaterialTheme.typography.labelLarge,
            color = CokelatTua,
        )
    }
}
