package id.snr.pakar.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import id.snr.pakar.ui.theme.AbuHangat
import id.snr.pakar.ui.theme.Anggur
import id.snr.pakar.ui.theme.Beige
import id.snr.pakar.ui.theme.CokelatTua
import id.snr.pakar.ui.theme.KremHangat
import id.snr.pakar.ui.theme.MerahMudaLembut
import id.snr.pakar.ui.theme.PAKARDimens
import id.snr.pakar.ui.theme.PAKARMotion
import id.snr.pakar.ui.theme.PutihKrem

/** Jenis isian, menentukan papan ketik, isi otomatis, dan tampilan kata sandi. */
enum class JenisIsian { TEKS, NAMA, EMAIL, KATA_SANDI, KATA_SANDI_BARU }

/**
 * Kolom isian PAKAR (plan.md 4.4): label di atas, ikon dalam lingkaran, tepi menebal dan
 * berwarna anggur saat fokus, pesan galat bergeser masuk. Kata sandi punya tombol
 * tampilkan/sembunyikan.
 */
@Composable
fun PAKARTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    jenis: JenisIsian = JenisIsian.TEKS,
    ikon: ImageVector? = null,
    placeholder: String? = null,
    bantuan: String? = null,
    galat: String? = null,
    enabled: Boolean = true,
    imeAction: ImeAction = ImeAction.Next,
    onIme: () -> Unit = {},
) {
    val interaksi = remember { MutableInteractionSource() }
    val fokus by interaksi.collectIsFocusedAsState()
    var tampilkanSandi by rememberSaveable { mutableStateOf(false) }
    val adaGalat = galat != null
    val warnaGalat = MaterialTheme.colorScheme.error

    val warnaTepi by animateColorAsState(
        targetValue = when {
            adaGalat -> warnaGalat
            fokus -> Anggur
            else -> Beige
        },
        animationSpec = tween(PAKARMotion.SINGKAT),
        label = "tepiIsian",
    )
    val tebalTepi by animateDpAsState(
        targetValue = if (fokus || adaGalat) 2.dp else 1.dp,
        animationSpec = tween(PAKARMotion.SINGKAT),
        label = "tebalTepi",
    )
    val latar by animateColorAsState(
        targetValue = if (fokus) PutihKrem else PutihKrem.copy(alpha = 0.85f),
        animationSpec = tween(PAKARMotion.SINGKAT),
        label = "latarIsian",
    )
    val bentuk = RoundedCornerShape(16.dp)
    val sandi = jenis == JenisIsian.KATA_SANDI || jenis == JenisIsian.KATA_SANDI_BARU

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = if (adaGalat) warnaGalat else CokelatTua,
        )
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .semantics {
                    jenis.tipeIsiOtomatis()?.let { contentType = it }
                    if (galat != null) error(galat)
                },
            enabled = enabled,
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = CokelatTua),
            cursorBrush = SolidColor(Anggur),
            visualTransformation = if (sandi && !tampilkanSandi) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(keyboardType = jenis.papanKetik(), imeAction = imeAction),
            keyboardActions = KeyboardActions(onAny = { onIme() }),
            interactionSource = interaksi,
            decorationBox = { isian ->
                Row(
                    modifier = Modifier
                        .heightIn(min = 56.dp)
                        .clip(bentuk)
                        .background(latar)
                        .border(tebalTepi, warnaTepi, bentuk)
                        .padding(start = if (ikon != null) 8.dp else 16.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (ikon != null) {
                        val latarIkon by animateColorAsState(
                            targetValue = if (fokus) MerahMudaLembut else KremHangat,
                            animationSpec = tween(PAKARMotion.SINGKAT),
                            label = "latarIkon",
                        )
                        Box(
                            Modifier
                                .size(36.dp)
                                .background(latarIkon, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(ikon, contentDescription = null, tint = if (fokus) Anggur else AbuHangat, modifier = Modifier.size(20.dp))
                        }
                    }
                    Box(Modifier.weight(1f).padding(vertical = 14.dp)) {
                        if (value.isEmpty() && placeholder != null) {
                            Text(placeholder, style = MaterialTheme.typography.bodyLarge, color = AbuHangat.copy(alpha = 0.75f))
                        }
                        isian()
                    }
                    if (sandi) {
                        IconButton(onClick = { tampilkanSandi = !tampilkanSandi }, modifier = Modifier.size(PAKARDimens.MinSentuh)) {
                            Icon(
                                imageVector = if (tampilkanSandi) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = if (tampilkanSandi) "Sembunyikan kata sandi" else "Tampilkan kata sandi",
                                tint = AbuHangat,
                            )
                        }
                    }
                }
            },
        )
        AnimatedVisibility(
            visible = adaGalat || bantuan != null,
            enter = fadeIn(tween(PAKARMotion.SEDANG)) + expandVertically(tween(PAKARMotion.SEDANG, easing = PAKARMotion.TegasMelambat)),
            exit = fadeOut(tween(PAKARMotion.SINGKAT)) + shrinkVertically(tween(PAKARMotion.SINGKAT)),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                if (adaGalat) Icon(Icons.Rounded.ErrorOutline, null, tint = warnaGalat, modifier = Modifier.size(16.dp))
                Text(
                    text = galat ?: bantuan.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = if (adaGalat) warnaGalat else AbuHangat,
                )
            }
        }
    }
}

private fun JenisIsian.papanKetik(): KeyboardType = when (this) {
    JenisIsian.EMAIL -> KeyboardType.Email
    JenisIsian.KATA_SANDI, JenisIsian.KATA_SANDI_BARU -> KeyboardType.Password
    else -> KeyboardType.Text
}

private fun JenisIsian.tipeIsiOtomatis(): ContentType? = when (this) {
    JenisIsian.EMAIL -> ContentType.EmailAddress
    JenisIsian.KATA_SANDI -> ContentType.Password
    JenisIsian.KATA_SANDI_BARU -> ContentType.NewPassword
    JenisIsian.NAMA -> ContentType.PersonFullName
    JenisIsian.TEKS -> null
}
