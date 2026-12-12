package id.snr.pakar.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import id.snr.pakar.ui.theme.Anggur
import id.snr.pakar.ui.theme.PAKARDimens

/** Tautan teks (plan.md 4.4): anggur tebal, garis bawah muncul saat ditekan, target sentuh 48 dp. */
@Composable
fun PAKARTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interaksi = remember { MutableInteractionSource() }
    val ditekan by interaksi.collectIsPressedAsState()
    Box(
        modifier = modifier
            .heightIn(min = PAKARDimens.MinSentuh)
            .widthIn(min = PAKARDimens.MinSentuh)
            .tekanPegas(interaksi, skala = 0.96f)
            .clickable(interactionSource = interaksi, indication = null, role = Role.Button, onClick = onClick)
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(
                textDecoration = if (ditekan) TextDecoration.Underline else TextDecoration.None,
            ),
            color = Anggur,
        )
    }
}
