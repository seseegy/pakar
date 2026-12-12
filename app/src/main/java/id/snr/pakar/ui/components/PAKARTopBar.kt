package id.snr.pakar.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import id.snr.pakar.ui.theme.Beige
import id.snr.pakar.ui.theme.KremHangat
import id.snr.pakar.ui.theme.PAKARDimens
import id.snr.pakar.ui.theme.PAKARMotion
import id.snr.pakar.ui.theme.PutihKrem

/**
 * Bilah atas PAKAR (plan.md 4.4): judul serif anggur, tombol kembali bundar bila
 * [onBack] diisi, dan aksi di kanan. Transparan di atas latar; bila [terguling]
 * (isi sudah digulir) berubah menjadi krem pekat dengan garis tipis di bawah.
 */
@Composable
fun PAKARTopBar(
    title: String,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    terguling: Boolean = false,
    subtitle: String? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val latar by animateColorAsState(
        targetValue = if (terguling) KremHangat.copy(alpha = 0.96f) else Color.Transparent,
        animationSpec = tween(PAKARMotion.SEDANG, easing = PAKARMotion.Standar),
        label = "latarTopBar",
    )
    val garis by animateColorAsState(
        targetValue = if (terguling) Beige else Color.Transparent,
        animationSpec = tween(PAKARMotion.SEDANG, easing = PAKARMotion.Standar),
        label = "garisTopBar",
    )
    Box(modifier = modifier.fillMaxWidth().background(latar)) {
        Row(
            modifier = Modifier
                .statusBarsPadding()
                .fillMaxWidth()
                .heightIn(min = 64.dp)
                .padding(horizontal = PAKARDimens.TepiLayar - 4.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (onBack != null) {
                TombolBundar(onClick = onBack)
                Spacer(Modifier.width(12.dp))
            } else {
                Spacer(Modifier.width(4.dp))
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(1.dp),
            ) {
                subtitle?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Text(
                    text = title,
                    modifier = Modifier.semantics { heading() },
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), content = actions)
        }
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(1.dp)
                .background(garis),
        )
    }
}

/** Tombol aksi bundar untuk sisi kanan bilah atas (misalnya Riwayat). */
@Composable
fun TombolAksiBundar(ikon: ImageVector, deskripsi: String, onClick: () -> Unit) {
    val interaksi = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        modifier = Modifier
            .size(PAKARDimens.MinSentuh)
            .tekanPegas(interaksi, skala = 0.92f),
        shape = CircleShape,
        color = PutihKrem.copy(alpha = 0.9f),
        contentColor = MaterialTheme.colorScheme.primary,
        border = BorderStroke(1.dp, Beige),
        interactionSource = interaksi,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(imageVector = ikon, contentDescription = deskripsi, modifier = Modifier.size(22.dp))
        }
    }
}

/** Tombol kembali bundar dengan latar putih krem dan garis tipis. */
@Composable
private fun TombolBundar(onClick: () -> Unit) {
    val interaksi = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        modifier = Modifier
            .size(PAKARDimens.MinSentuh)
            .tekanPegas(interaksi, skala = 0.92f),
        shape = CircleShape,
        color = PutihKrem.copy(alpha = 0.9f),
        contentColor = MaterialTheme.colorScheme.primary,
        border = BorderStroke(1.dp, Beige),
        interactionSource = interaksi,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Kembali",
                modifier = Modifier.size(22.dp),
            )
        }
    }
}
