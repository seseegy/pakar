package id.ac.umpku.pakar.feature.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import id.ac.umpku.pakar.R
import id.ac.umpku.pakar.core.designsystem.PakarBanner
import id.ac.umpku.pakar.core.designsystem.PakarBannerKind
import id.ac.umpku.pakar.core.designsystem.PakarCard
import id.ac.umpku.pakar.core.designsystem.PakarCheckboxRow
import id.ac.umpku.pakar.core.designsystem.PakarEmptyState
import id.ac.umpku.pakar.core.designsystem.PakarIcon
import id.ac.umpku.pakar.core.designsystem.PakarIcons
import id.ac.umpku.pakar.core.designsystem.PakarImage
import id.ac.umpku.pakar.core.designsystem.PakarLoadingDots
import id.ac.umpku.pakar.core.designsystem.PakarLoadingSkeleton
import id.ac.umpku.pakar.core.designsystem.PakarPasswordField
import id.ac.umpku.pakar.core.designsystem.PakarPasswordStrength
import id.ac.umpku.pakar.core.designsystem.PakarPrimaryButton
import id.ac.umpku.pakar.core.designsystem.PakarScreenHeader
import id.ac.umpku.pakar.core.designsystem.PakarSecondaryButton
import id.ac.umpku.pakar.core.designsystem.PakarStepIndicator
import id.ac.umpku.pakar.core.designsystem.PakarTextButton
import id.ac.umpku.pakar.core.designsystem.PakarTextField
import id.ac.umpku.pakar.core.designsystem.PakarTokens
import id.ac.umpku.pakar.core.designsystem.PakarTopBar
import id.ac.umpku.pakar.core.designsystem.StaggeredEnter
import id.ac.umpku.pakar.core.util.Validation

/**
 * Layar auth dan panduan (Fase U2 plan-ui-ux.md): hanya menyusun komponen
 * designsystem, tidak membuat gaya sendiri. Isi, validasi, dan alur sama.
 */
@Composable
private fun AuthScaffold(
    title: String,
    subtitle: String,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PakarTokens.Background)
            .verticalScroll(rememberScrollState())
            .padding(
                horizontal = PakarTokens.Space6,
                vertical = PakarTokens.Space8,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = PakarTokens.AuthMaxWidth)
                .fillMaxWidth(),
        ) {
            PakarScreenHeader(
                appName = stringResource(R.string.app_name),
                title = title,
                subtitle = subtitle,
            )
            Spacer(Modifier.height(PakarTokens.Space6))
            content()
        }
    }
}

@Composable
private fun ErrorBanner(message: String?) {
    if (message == null) return
    PakarBanner(message = message, kind = PakarBannerKind.Error)
    Spacer(Modifier.height(PakarTokens.Space4))
}

@Composable
fun LoginScreen(
    loading: Boolean,
    errorMessage: String?,
    onLogin: (String, String) -> Unit,
    onRegister: () -> Unit,
    onForgotPassword: () -> Unit,
    successMessage: String? = null,
) {
    // Formulir tahan rotasi/proses mati (K3); password sengaja tidak
    // disimpan ke saved state agar tidak ikut tertulis di bundle sistem.
    var email by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var submitted by rememberSaveable { mutableStateOf(false) }
    val emailError = if (submitted) Validation.emailError(email) else null
    val passwordError = if (submitted) Validation.passwordError(password) else null

    AuthScaffold(
        title = stringResource(R.string.auth_login_title),
        subtitle = stringResource(R.string.auth_login_subtitle),
    ) {
        ErrorBanner(errorMessage)
        if (successMessage != null) {
            PakarBanner(message = successMessage, kind = PakarBannerKind.Success)
            Spacer(Modifier.height(PakarTokens.Space4))
        }
        StaggeredEnter(index = 3) {
            PakarTextField(
                value = email,
                onValueChange = { email = it },
                label = stringResource(R.string.auth_email),
                error = emailError,
                leadingIcon = PakarIcons.Mail,
                keyboardType = KeyboardType.Email,
            )
        }
        Spacer(Modifier.height(PakarTokens.Space2))
        StaggeredEnter(index = 4) {
            PakarPasswordField(
                value = password,
                onValueChange = { password = it },
                label = stringResource(R.string.auth_password),
                error = passwordError,
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
        ) {
            PakarTextButton(
                text = stringResource(R.string.auth_forgot),
                onClick = onForgotPassword,
            )
        }
        Spacer(Modifier.height(PakarTokens.Space2))
        StaggeredEnter(index = 5) {
            PakarPrimaryButton(
                text = stringResource(R.string.auth_login),
                loading = loading,
                onClick = {
                    submitted = true
                    if (Validation.emailError(email) == null &&
                        Validation.passwordError(password) == null
                    ) {
                        onLogin(email.trim(), password)
                    }
                },
            )
        }
        Spacer(Modifier.height(PakarTokens.Space4))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                stringResource(R.string.auth_no_account),
                style = MaterialTheme.typography.bodyMedium,
                color = PakarTokens.TextSecondary,
            )
            PakarTextButton(
                text = stringResource(R.string.auth_register),
                onClick = onRegister,
            )
        }
    }
}

@Composable
fun RegisterScreen(
    loading: Boolean,
    errorMessage: String?,
    onRegister: (String, String, String) -> Unit,
    onLogin: () -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var consent by rememberSaveable { mutableStateOf(false) }
    var submitted by rememberSaveable { mutableStateOf(false) }

    val nameError = if (submitted) Validation.nameError(name) else null
    val emailError = if (submitted) Validation.emailError(email) else null
    val passwordError = if (submitted) Validation.passwordError(password) else null
    val confirmError = if (submitted) {
        Validation.confirmPasswordError(password, confirm)
    } else {
        null
    }
    val strength = Validation.passwordStrength(password)

    AuthScaffold(
        title = stringResource(R.string.auth_register_title),
        subtitle = stringResource(R.string.auth_register_subtitle),
    ) {
        ErrorBanner(errorMessage)
        StaggeredEnter(index = 3) {
            PakarTextField(
                value = name,
                onValueChange = { name = it },
                label = stringResource(R.string.auth_full_name),
                error = nameError,
                leadingIcon = PakarIcons.Profile,
            )
        }
        Spacer(Modifier.height(PakarTokens.Space2))
        StaggeredEnter(index = 4) {
            PakarTextField(
                value = email,
                onValueChange = { email = it },
                label = stringResource(R.string.auth_email),
                error = emailError,
                leadingIcon = PakarIcons.Mail,
                keyboardType = KeyboardType.Email,
            )
        }
        Spacer(Modifier.height(PakarTokens.Space2))
        StaggeredEnter(index = 5) {
            PakarPasswordField(
                value = password,
                onValueChange = { password = it },
                label = stringResource(R.string.auth_password),
                error = passwordError,
            )
        }
        if (password.isNotEmpty()) {
            PakarPasswordStrength(
                strength = strength,
                label = "Kekuatan password: " +
                    Validation.passwordStrengthLabel(strength),
            )
            Spacer(Modifier.height(PakarTokens.Space2))
        }
        StaggeredEnter(index = 6) {
            PakarPasswordField(
                value = confirm,
                onValueChange = { confirm = it },
                label = stringResource(R.string.auth_confirm_password),
                error = confirmError,
            )
        }
        Spacer(Modifier.height(PakarTokens.Space2))
        StaggeredEnter(index = 7) {
            PakarCard(containerColor = PakarTokens.PrimaryPastelSoft) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PakarIcon(
                            PakarIcons.ShieldCheck,
                            contentDescription = null,
                            tint = PakarTokens.Primary,
                            size = PakarTokens.IconSizeSmall,
                        )
                        Spacer(Modifier.width(PakarTokens.Space2))
                        Text(
                            stringResource(R.string.auth_consent_title),
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                    Spacer(Modifier.height(PakarTokens.Space1))
                    Text(
                        stringResource(R.string.auth_consent_body),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Spacer(Modifier.height(PakarTokens.Space2))
                    PakarCheckboxRow(
                        checked = consent,
                        onCheckedChange = { consent = it },
                        text = stringResource(R.string.auth_consent_check),
                    )
                    if (submitted && !consent) {
                        Text(
                            stringResource(R.string.auth_consent_required),
                            style = MaterialTheme.typography.bodySmall,
                            color = PakarTokens.Error,
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(PakarTokens.Space5))
        StaggeredEnter(index = 8) {
            PakarPrimaryButton(
                text = stringResource(R.string.auth_register),
                loading = loading,
                onClick = {
                    submitted = true
                    if (Validation.nameError(name) == null &&
                        Validation.emailError(email) == null &&
                        Validation.passwordError(password) == null &&
                        Validation.confirmPasswordError(password, confirm) == null &&
                        consent
                    ) {
                        onRegister(name.trim(), email.trim(), password)
                    }
                },
            )
        }
        Spacer(Modifier.height(PakarTokens.Space4))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                stringResource(R.string.auth_have_account),
                style = MaterialTheme.typography.bodyMedium,
                color = PakarTokens.TextSecondary,
            )
            PakarTextButton(
                text = stringResource(R.string.auth_login),
                onClick = onLogin,
            )
        }
    }
}

@Composable
fun ForgotPasswordScreen(
    loading: Boolean,
    errorMessage: String?,
    sent: Boolean,
    onSend: (String) -> Unit,
    onBack: () -> Unit,
) {
    var email by rememberSaveable { mutableStateOf("") }
    var submitted by rememberSaveable { mutableStateOf(false) }
    val emailError = if (submitted) Validation.emailError(email) else null

    AuthScaffold(
        title = stringResource(R.string.auth_forgot_title),
        subtitle = stringResource(R.string.auth_forgot_subtitle),
    ) {
        ErrorBanner(errorMessage)
        if (sent) {
            PakarBanner(
                message = stringResource(R.string.auth_forgot_sent),
                kind = PakarBannerKind.Success,
            )
            Spacer(Modifier.height(PakarTokens.Space5))
        } else {
            StaggeredEnter(index = 3) {
                PakarTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = stringResource(R.string.auth_email),
                    error = emailError,
                    leadingIcon = PakarIcons.Mail,
                    keyboardType = KeyboardType.Email,
                )
            }
            Spacer(Modifier.height(PakarTokens.Space4))
            StaggeredEnter(index = 4) {
                PakarPrimaryButton(
                    text = stringResource(R.string.auth_forgot_send),
                    loading = loading,
                    onClick = {
                        submitted = true
                        if (Validation.emailError(email) == null) {
                            onSend(email.trim())
                        }
                    },
                )
            }
            Spacer(Modifier.height(PakarTokens.Space3))
        }
        PakarSecondaryButton(
            text = stringResource(R.string.auth_back_login),
            onClick = onBack,
            icon = PakarIcons.Back,
        )
    }
}

@Composable
fun CheckEmailScreen(
    email: String,
    onBackToLogin: () -> Unit,
    resending: Boolean = false,
    resent: Boolean = false,
    resendError: String? = null,
    onResend: (() -> Unit)? = null,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PakarTokens.Background)
            .verticalScroll(rememberScrollState())
            .padding(
                horizontal = PakarTokens.Space6,
                vertical = PakarTokens.Space8,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        PakarEmptyState(
            icon = PakarIcons.Mail,
            title = stringResource(R.string.auth_check_email_title),
            body = stringResource(R.string.auth_check_email_body, email),
            actionText = stringResource(R.string.auth_back_login),
            onAction = onBackToLogin,
        )
        if (resent) {
            Spacer(Modifier.height(PakarTokens.Space4))
            PakarBanner(
                message = stringResource(R.string.auth_resend_sent),
                kind = PakarBannerKind.Success,
            )
        }
        if (resendError != null) {
            Spacer(Modifier.height(PakarTokens.Space4))
            PakarBanner(message = resendError, kind = PakarBannerKind.Error)
        }
        if (onResend != null) {
            Spacer(Modifier.height(PakarTokens.Space4))
            PakarSecondaryButton(
                text = stringResource(R.string.auth_resend_verification),
                onClick = onResend,
                enabled = !resending,
                icon = PakarIcons.Refresh,
                modifier = Modifier.widthIn(max = PakarTokens.AuthMaxWidth),
            )
        }
    }
}

/** Layar password baru dari tautan reset email (K1). */
@Composable
fun NewPasswordScreen(
    loading: Boolean,
    errorMessage: String?,
    onSave: (String) -> Unit,
    onBackToLogin: () -> Unit,
) {
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var submitted by rememberSaveable { mutableStateOf(false) }
    val passwordError = if (submitted) Validation.passwordError(password) else null
    val confirmError = if (submitted) {
        Validation.confirmPasswordError(password, confirm)
    } else {
        null
    }
    val strength = Validation.passwordStrength(password)

    AuthScaffold(
        title = stringResource(R.string.auth_new_password_title),
        subtitle = stringResource(R.string.auth_new_password_subtitle),
    ) {
        ErrorBanner(errorMessage)
        StaggeredEnter(index = 3) {
            PakarPasswordField(
                value = password,
                onValueChange = { password = it },
                label = stringResource(R.string.auth_new_password),
                error = passwordError,
            )
        }
        if (password.isNotEmpty()) {
            PakarPasswordStrength(
                strength = strength,
                label = "Kekuatan password: " +
                    Validation.passwordStrengthLabel(strength),
            )
            Spacer(Modifier.height(PakarTokens.Space2))
        }
        StaggeredEnter(index = 4) {
            PakarPasswordField(
                value = confirm,
                onValueChange = { confirm = it },
                label = stringResource(R.string.auth_confirm_password),
                error = confirmError,
            )
        }
        Spacer(Modifier.height(PakarTokens.Space5))
        StaggeredEnter(index = 5) {
            PakarPrimaryButton(
                text = stringResource(R.string.auth_new_password_save),
                loading = loading,
                onClick = {
                    submitted = true
                    if (Validation.passwordError(password) == null &&
                        Validation.confirmPasswordError(password, confirm) == null
                    ) {
                        onSave(password)
                    }
                },
            )
        }
        Spacer(Modifier.height(PakarTokens.Space3))
        PakarSecondaryButton(
            text = stringResource(R.string.auth_back_login),
            onClick = onBackToLogin,
            icon = PakarIcons.Back,
        )
    }
}

@Composable
fun GuideScreen(
    loading: Boolean,
    errorMessage: String?,
    buttonLabel: String? = null,
    onBack: (() -> Unit)? = null,
    onStartLearning: () -> Unit,
) {
    val steps = listOf(
        R.string.guide_step1_title to R.string.guide_step1_body,
        R.string.guide_step2_title to R.string.guide_step2_body,
        R.string.guide_step3_title to R.string.guide_step3_body,
        R.string.guide_step4_title to R.string.guide_step4_body,
    )
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PakarTokens.Background)
            .verticalScroll(rememberScrollState())
            .padding(
                horizontal = PakarTokens.Space6,
                vertical = PakarTokens.Space8,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = PakarTokens.ContentMaxWidth)
                .fillMaxWidth(),
        ) {
            PakarTopBar(
                title = stringResource(R.string.guide_title),
                subtitle = stringResource(R.string.guide_subtitle),
                backLabel = if (onBack != null) {
                    stringResource(R.string.back)
                } else {
                    null
                },
                onBack = onBack,
            )
            Spacer(Modifier.height(PakarTokens.Space5))
            StaggeredEnter(index = 0) {
                PakarImage(
                    resId = R.drawable.img_guide_support,
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(PakarTokens.ShapeLarge),
                    contentScale = ContentScale.FillWidth,
                )
            }
            Spacer(Modifier.height(PakarTokens.Space4))
            PakarStepIndicator(stepCount = steps.size, activeStep = 0)
            Spacer(Modifier.height(PakarTokens.Space4))
            ErrorBanner(errorMessage)
            steps.forEachIndexed { index, (titleRes, bodyRes) ->
                StaggeredEnter(index = index + 1) {
                    PakarCard {
                        Row(verticalAlignment = Alignment.Top) {
                            Box(
                                modifier = Modifier
                                    .size(PakarTokens.BadgeCompact)
                                    .clip(CircleShape)
                                    .background(PakarTokens.HeroGradient),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    "${index + 1}",
                                    color = androidx.compose.ui.graphics.Color.White,
                                    style = MaterialTheme.typography.titleMedium,
                                )
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    stringResource(titleRes),
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                Spacer(Modifier.height(PakarTokens.Space1))
                                Text(
                                    stringResource(bodyRes),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = PakarTokens.TextSecondary,
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(PakarTokens.Space3))
            }
            Spacer(Modifier.height(PakarTokens.Space2))
            StaggeredEnter(index = steps.size + 1) {
                PakarPrimaryButton(
                    text = buttonLabel ?: stringResource(R.string.guide_start),
                    loading = loading,
                    icon = PakarIcons.Forward,
                    onClick = onStartLearning,
                )
            }
        }
    }
}

@Composable
fun LoadingScreen(message: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PakarTokens.Background)
            .padding(PakarTokens.Space6),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        PakarLoadingSkeleton()
        Spacer(Modifier.height(PakarTokens.Space6))
        PakarLoadingDots(dotSize = 10.dp)
        Spacer(Modifier.height(PakarTokens.Space4))
        Text(
            message,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
fun SessionErrorScreen(message: String, onRetry: () -> Unit, onLogin: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PakarTokens.Background)
            .padding(
                horizontal = PakarTokens.Space6,
                vertical = PakarTokens.Space8,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        PakarEmptyState(
            icon = PakarIcons.WifiOff,
            title = stringResource(R.string.no_connection_title),
            body = message,
            actionText = stringResource(R.string.retry),
            actionIcon = PakarIcons.Refresh,
            onAction = onRetry,
            secondaryText = stringResource(R.string.auth_login),
            onSecondary = onLogin,
        )
    }
}
