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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.IconButton
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import id.ac.umpku.pakar.R
import id.ac.umpku.pakar.core.designsystem.PakarIcon
import id.ac.umpku.pakar.core.designsystem.PakarIcons
import id.ac.umpku.pakar.core.designsystem.PakarImage
import id.ac.umpku.pakar.core.designsystem.PakarTokens
import id.ac.umpku.pakar.core.util.Validation
import id.ac.umpku.pakar.data.remote.UserProfile

@Composable
private fun AuthScaffold(
    title: String,
    subtitle: String,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth()) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(16.dp))
            Text(title, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(6.dp))
            Text(
                subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(24.dp))
            content()
        }
    }
}

@Composable
private fun ErrorBanner(message: String?) {
    if (message == null) return
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
        ),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PakarIcon(
                PakarIcons.CircleX,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onErrorContainer,
                size = PakarTokens.IconSizeSmall,
            )
            Spacer(Modifier.width(10.dp))
            Text(
                message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer,
            )
        }
    }
    Spacer(Modifier.height(16.dp))
}

@Composable
private fun PrimaryButton(
    text: String,
    loading: Boolean,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        enabled = enabled && !loading,
        modifier = Modifier.fillMaxWidth().height(52.dp),
        shape = RoundedCornerShape(99.dp),
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                color = MaterialTheme.colorScheme.onPrimary,
                strokeWidth = 2.dp,
            )
            Spacer(Modifier.width(10.dp))
        }
        Text(text)
    }
}

@Composable
private fun PasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    error: String?,
    modifier: Modifier = Modifier,
) {
    var visible by remember { mutableStateOf(false) }
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        isError = error != null,
        supportingText = { if (error != null) Text(error) },
        visualTransformation = if (visible) VisualTransformation.None
        else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        leadingIcon = { PakarIcon(PakarIcons.Lock, contentDescription = null) },
        trailingIcon = {
            IconButton(onClick = { visible = !visible }) {
                PakarIcon(
                    if (visible) PakarIcons.EyeOff else PakarIcons.Eye,
                    contentDescription = stringResource(
                        if (visible) R.string.auth_hide_password
                        else R.string.auth_show_password,
                    ),
                )
            }
        },
        modifier = modifier.fillMaxWidth(),
    )
}

@Composable
fun LoginScreen(
    loading: Boolean,
    errorMessage: String?,
    onLogin: (String, String) -> Unit,
    onRegister: () -> Unit,
    onForgotPassword: () -> Unit,
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var submitted by remember { mutableStateOf(false) }
    val emailError = if (submitted) Validation.emailError(email) else null
    val passwordError = if (submitted) Validation.passwordError(password) else null

    AuthScaffold(
        title = stringResource(R.string.auth_login_title),
        subtitle = stringResource(R.string.auth_login_subtitle),
    ) {
        ErrorBanner(errorMessage)
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text(stringResource(R.string.auth_email)) },
            singleLine = true,
            isError = emailError != null,
            supportingText = { if (emailError != null) Text(emailError) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            leadingIcon = { PakarIcon(PakarIcons.Mail, contentDescription = null) },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(8.dp))
        PasswordField(
            value = password,
            onValueChange = { password = it },
            label = stringResource(R.string.auth_password),
            error = passwordError,
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onForgotPassword) {
                Text(stringResource(R.string.auth_forgot))
            }
        }
        Spacer(Modifier.height(8.dp))
        PrimaryButton(stringResource(R.string.auth_login), loading) {
            submitted = true
            if (Validation.emailError(email) == null &&
                Validation.passwordError(password) == null
            ) {
                onLogin(email.trim(), password)
            }
        }
        Spacer(Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                stringResource(R.string.auth_no_account),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            TextButton(onClick = onRegister) {
                Text(stringResource(R.string.auth_register))
            }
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
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var consent by remember { mutableStateOf(false) }
    var submitted by remember { mutableStateOf(false) }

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
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text(stringResource(R.string.auth_full_name)) },
            singleLine = true,
            leadingIcon = { PakarIcon(PakarIcons.Profile, contentDescription = null) },
            isError = nameError != null,
            supportingText = { if (nameError != null) Text(nameError) },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text(stringResource(R.string.auth_email)) },
            singleLine = true,
            isError = emailError != null,
            supportingText = { if (emailError != null) Text(emailError) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            leadingIcon = { PakarIcon(PakarIcons.Mail, contentDescription = null) },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(8.dp))
        PasswordField(
            value = password,
            onValueChange = { password = it },
            label = stringResource(R.string.auth_password),
            error = passwordError,
        )
        if (password.isNotEmpty()) {
            LinearProgressIndicator(
                progress = { strength / 4f },
                modifier = Modifier.fillMaxWidth()
                    .semantics {
                        contentDescription = "Kekuatan password: " +
                            Validation.passwordStrengthLabel(strength)
                    },
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "Kekuatan password: ${Validation.passwordStrengthLabel(strength)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(8.dp))
        }
        PasswordField(
            value = confirm,
            onValueChange = { confirm = it },
            label = stringResource(R.string.auth_confirm_password),
            error = confirmError,
        )
        Spacer(Modifier.height(8.dp))
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
            ),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PakarIcon(
                        PakarIcons.ShieldCheck,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        size = PakarTokens.IconSizeSmall,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        stringResource(R.string.auth_consent_title),
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    stringResource(R.string.auth_consent_body),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = consent, onCheckedChange = { consent = it })
                    Text(
                        stringResource(R.string.auth_consent_check),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                if (submitted && !consent) {
                    Text(
                        stringResource(R.string.auth_consent_required),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }
        Spacer(Modifier.height(20.dp))
        PrimaryButton(stringResource(R.string.auth_register), loading) {
            submitted = true
            if (Validation.nameError(name) == null &&
                Validation.emailError(email) == null &&
                Validation.passwordError(password) == null &&
                Validation.confirmPasswordError(password, confirm) == null &&
                consent
            ) {
                onRegister(name.trim(), email.trim(), password)
            }
        }
        Spacer(Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                stringResource(R.string.auth_have_account),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            TextButton(onClick = onLogin) {
                Text(stringResource(R.string.auth_login))
            }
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
    var email by remember { mutableStateOf("") }
    var submitted by remember { mutableStateOf(false) }
    val emailError = if (submitted) Validation.emailError(email) else null

    AuthScaffold(
        title = stringResource(R.string.auth_forgot_title),
        subtitle = stringResource(R.string.auth_forgot_subtitle),
    ) {
        ErrorBanner(errorMessage)
        if (sent) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PakarIcon(
                        PakarIcons.CircleCheck,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        stringResource(R.string.auth_forgot_sent),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
            Spacer(Modifier.height(20.dp))
        } else {
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text(stringResource(R.string.auth_email)) },
                singleLine = true,
                isError = emailError != null,
                supportingText = { if (emailError != null) Text(emailError) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                leadingIcon = { PakarIcon(PakarIcons.Mail, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(16.dp))
            PrimaryButton(stringResource(R.string.auth_forgot_send), loading) {
                submitted = true
                if (Validation.emailError(email) == null) onSend(email.trim())
            }
            Spacer(Modifier.height(12.dp))
        }
        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(99.dp),
        ) {
            Text(stringResource(R.string.auth_back_login))
        }
    }
}

@Composable
fun CheckEmailScreen(email: String, onBackToLogin: () -> Unit) {
    AuthScaffold(
        title = stringResource(R.string.auth_check_email_title),
        subtitle = stringResource(R.string.auth_check_email_body, email),
    ) {
        PakarIcon(
            PakarIcons.Mail,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            size = PakarTokens.Space10,
        )
        Spacer(Modifier.height(20.dp))
        PrimaryButton(stringResource(R.string.auth_back_login), loading = false) {
            onBackToLogin()
        }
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
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth()) {
            if (onBack != null) {
                TextButton(onClick = onBack) {
                    PakarIcon(
                        PakarIcons.Back,
                        contentDescription = null,
                        size = PakarTokens.IconSizeSmall,
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.back))
                }
                Spacer(Modifier.height(8.dp))
            }
            Text(
                stringResource(R.string.guide_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                stringResource(R.string.guide_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(20.dp))
            PakarImage(
                resId = R.drawable.img_guide_support,
                contentDescription = null,
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)),
                contentScale = ContentScale.FillWidth,
            )
            Spacer(Modifier.height(20.dp))
            ErrorBanner(errorMessage)
            steps.forEachIndexed { index, (titleRes, bodyRes) ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Box(
                            modifier = Modifier.size(36.dp).clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                "${index + 1}",
                                color = MaterialTheme.colorScheme.onPrimary,
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text(
                                stringResource(titleRes),
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                stringResource(bodyRes),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
            Spacer(Modifier.height(8.dp))
            PrimaryButton(buttonLabel ?: stringResource(R.string.guide_start), loading) {
                onStartLearning()
            }
        }
    }
}

@Composable
fun LoadingScreen(message: String) {
    Column(
        modifier = Modifier.fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        CircularProgressIndicator()
        Spacer(Modifier.height(16.dp))
        Text(message, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
fun SessionErrorScreen(message: String, onRetry: () -> Unit, onLogin: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        PakarIcon(
            PakarIcons.WifiOff,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            size = PakarTokens.Space10,
        )
        Spacer(Modifier.height(16.dp))
        Text(
            stringResource(R.string.no_connection_title),
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(10.dp))
        Text(
            message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = onRetry,
            modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(99.dp),
        ) {
            PakarIcon(PakarIcons.Refresh, contentDescription = null)
            Spacer(Modifier.width(10.dp))
            Text(stringResource(R.string.retry))
        }
        Spacer(Modifier.height(12.dp))
        TextButton(onClick = onLogin) {
            Text(stringResource(R.string.auth_login))
        }
    }
}
