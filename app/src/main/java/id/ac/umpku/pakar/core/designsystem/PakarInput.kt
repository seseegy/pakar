package id.ac.umpku.pakar.core.designsystem

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import id.ac.umpku.pakar.R

/**
 * Input PAKAR (Fase U2 plan-ui-ux.md): garis fokus dan label beranimasi
 * warna token, error masuk dengan getar sangat halus satu kali, ikon mata
 * berputar kecil saat berganti. Semantik label dipertahankan untuk tes.
 */
@Composable
private fun pakarFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = PakarTokens.Primary,
    unfocusedBorderColor = PakarTokens.Outline,
    errorBorderColor = PakarTokens.Error,
    focusedLabelColor = PakarTokens.Primary,
    unfocusedLabelColor = PakarTokens.TextSecondary,
    errorLabelColor = PakarTokens.Error,
    focusedContainerColor = PakarTokens.Surface,
    unfocusedContainerColor = PakarTokens.Surface,
    errorContainerColor = PakarTokens.Surface,
    focusedLeadingIconColor = PakarTokens.Primary,
    unfocusedLeadingIconColor = PakarTokens.TextMuted,
    errorLeadingIconColor = PakarTokens.Error,
    errorSupportingTextColor = PakarTokens.Error,
    cursorColor = PakarTokens.Primary,
    errorCursorColor = PakarTokens.Error,
)

/** Getar halus satu kali saat error baru muncul; diam pada reduced-motion. */
@Composable
private fun rememberErrorShake(error: String?): Float {
    val reduced = rememberReducedMotion()
    val offset = remember { Animatable(0f) }
    LaunchedEffect(error) {
        if (error != null && !reduced) {
            offset.animateTo(
                targetValue = 0f,
                animationSpec = keyframes {
                    durationMillis = 260
                    0f at 0
                    -6f at 60
                    6f at 130
                    -3f at 195
                    0f at 260
                },
            )
        }
    }
    return offset.value
}

@Composable
fun PakarTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    error: String? = null,
    @DrawableRes leadingIcon: Int? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    enabled: Boolean = true,
) {
    val shake = rememberErrorShake(error)
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        enabled = enabled,
        isError = error != null,
        supportingText = {
            AnimatedVisibility(
                visible = error != null,
                enter = fadeIn(PakarMotion.springGentle()),
                exit = fadeOut(PakarMotion.springGentle()),
            ) {
                Text(error.orEmpty())
            }
        },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        leadingIcon = leadingIcon?.let { icon ->
            { PakarIcon(icon, contentDescription = null) }
        },
        shape = PakarTokens.ShapeMedium,
        colors = pakarFieldColors(),
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer { translationX = shake },
    )
}

@Composable
fun PakarPasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    error: String? = null,
) {
    var visible by remember { mutableStateOf(false) }
    val shake = rememberErrorShake(error)
    val reduced = rememberReducedMotion()
    val eyeRotation by animateFloatAsState(
        targetValue = if (visible && !reduced) 180f else 0f,
        animationSpec = PakarMotion.springTouch(),
        label = "pakarEyeRotation",
    )
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        isError = error != null,
        supportingText = {
            AnimatedVisibility(
                visible = error != null,
                enter = fadeIn(PakarMotion.springGentle()),
                exit = fadeOut(PakarMotion.springGentle()),
            ) {
                Text(error.orEmpty())
            }
        },
        visualTransformation = if (visible) {
            VisualTransformation.None
        } else {
            PasswordVisualTransformation()
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        leadingIcon = { PakarIcon(PakarIcons.Lock, contentDescription = null) },
        trailingIcon = {
            IconButton(onClick = { visible = !visible }) {
                AnimatedContent(
                    targetState = visible,
                    transitionSpec = {
                        fadeIn(PakarMotion.springGentle()) togetherWith
                            fadeOut(PakarMotion.springGentle())
                    },
                    label = "pakarEyeSwap",
                ) { shown ->
                    PakarIcon(
                        if (shown) PakarIcons.EyeOff else PakarIcons.Eye,
                        contentDescription = stringResource(
                            if (shown) {
                                R.string.auth_hide_password
                            } else {
                                R.string.auth_show_password
                            },
                        ),
                        modifier = Modifier.graphicsLayer {
                            rotationY = eyeRotation
                        },
                    )
                }
            }
        },
        shape = PakarTokens.ShapeMedium,
        colors = pakarFieldColors(),
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer { translationX = shake },
    )
}

@Composable
fun PakarSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        leadingIcon = { PakarIcon(PakarIcons.Search, contentDescription = null) },
        trailingIcon = if (value.isNotEmpty()) {
            {
                IconButton(onClick = { onValueChange("") }) {
                    PakarIcon(
                        PakarIcons.Close,
                        contentDescription = stringResource(R.string.close),
                        size = PakarTokens.IconSizeSmall,
                    )
                }
            }
        } else {
            null
        },
        shape = PakarTokens.ShapePill,
        colors = pakarFieldColors(),
        modifier = modifier.fillMaxWidth(),
    )
}

/** Meter kekuatan password: empat segmen terisi spring, bukan batang standar. */
@Composable
fun PakarPasswordStrength(
    strength: Int,
    label: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = label },
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            repeat(4) { index ->
                val filled = index < strength
                val color by animateColorAsState(
                    targetValue = when {
                        !filled -> PakarTokens.OutlineSoft
                        strength <= 1 -> PakarTokens.Error
                        strength == 2 -> PakarTokens.Warning
                        else -> PakarTokens.Success
                    },
                    animationSpec = PakarMotion.springGentle(),
                    label = "pakarStrengthSegment",
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(6.dp)
                        .clip(PakarTokens.ShapePill)
                        .background(color),
                )
                if (index < 3) Spacer(Modifier.width(PakarTokens.Space2))
            }
        }
        Spacer(Modifier.height(PakarTokens.Space1))
        Text(
            label,
            style = MaterialTheme.typography.bodySmall,
            color = PakarTokens.TextSecondary,
        )
    }
}

/** Baris persetujuan: seluruh baris bisa ditekan, kotak warna token. */
@Composable
fun PakarCheckboxRow(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    text: String,
    modifier: Modifier = Modifier,
) {
    val reduced = rememberReducedMotion()
    val scale by animateFloatAsState(
        targetValue = if (checked && !reduced) 1.08f else 1f,
        animationSpec = PakarMotion.springTouch(),
        label = "pakarCheckboxScale",
    )
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(PakarTokens.ShapeSmall)
            .toggleable(
                value = checked,
                role = Role.Checkbox,
                onValueChange = onCheckedChange,
            )
            .padding(vertical = PakarTokens.Space1),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = null,
            colors = CheckboxDefaults.colors(
                checkedColor = PakarTokens.Primary,
                uncheckedColor = PakarTokens.Outline,
                checkmarkColor = androidx.compose.ui.graphics.Color.White,
            ),
            modifier = Modifier.graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        )
        Spacer(Modifier.width(PakarTokens.Space2))
        Text(
            text,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f),
        )
    }
}
