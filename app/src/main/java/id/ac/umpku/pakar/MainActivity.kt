package id.ac.umpku.pakar

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import id.ac.umpku.pakar.core.designsystem.PakarIcons
import id.ac.umpku.pakar.core.designsystem.PakarPrimaryButton
import id.ac.umpku.pakar.core.designsystem.PakarTokens
import id.ac.umpku.pakar.core.designsystem.pakarImageEnter
import id.ac.umpku.pakar.core.designsystem.pakarStaggerEnter
import id.ac.umpku.pakar.core.designsystem.rememberReducedMotion
import id.ac.umpku.pakar.core.designsystem.PakarImage
import id.ac.umpku.pakar.core.designsystem.PakarTheme
import id.ac.umpku.pakar.data.remote.AuthDeepLink
import id.ac.umpku.pakar.data.remote.AuthException
import id.ac.umpku.pakar.data.remote.AuthSession
import id.ac.umpku.pakar.data.remote.SupabaseAuthRepository
import id.ac.umpku.pakar.data.remote.parseAuthDeepLink
import id.ac.umpku.pakar.data.remote.UserProfile
import id.ac.umpku.pakar.feature.auth.CheckEmailScreen
import id.ac.umpku.pakar.feature.auth.ForgotPasswordScreen
import id.ac.umpku.pakar.feature.auth.GuideScreen
import id.ac.umpku.pakar.feature.home.MainShell
import id.ac.umpku.pakar.feature.auth.LoadingScreen
import id.ac.umpku.pakar.feature.auth.NewPasswordScreen
import id.ac.umpku.pakar.feature.auth.LoginScreen
import id.ac.umpku.pakar.feature.auth.RegisterScreen
import id.ac.umpku.pakar.feature.auth.SessionErrorScreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    // Tautan email (reset password / verifikasi) yang membuka aplikasi;
    // berubah juga saat aplikasi sudah berjalan (singleTop, K1/K2).
    private val deepLink = mutableStateOf<AuthDeepLink?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        deepLink.value = intent?.dataString?.let { parseAuthDeepLink(it) }
        setContent {
            PakarTheme {
                PakarApp(
                    deepLink = deepLink.value,
                    onDeepLinkConsumed = { deepLink.value = null },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        deepLink.value = intent.dataString?.let { parseAuthDeepLink(it) }
    }
}

/** Keadaan gerbang sesi Fase 2: splash, belum masuk, panduan sekali, beranda. */
private sealed interface Gate {
    data object Splash : Gate
    data object Loading : Gate
    data object Login : Gate
    data object Register : Gate
    data object Forgot : Gate
    data class CheckEmail(val email: String) : Gate
    data class NewPassword(val accessToken: String) : Gate
    data class Guide(val session: AuthSession, val profile: UserProfile) : Gate
    data class Home(val session: AuthSession, val profile: UserProfile) : Gate
    data class SessionError(val message: String) : Gate
}

@Composable
private fun PakarApp(
    deepLink: AuthDeepLink? = null,
    onDeepLinkConsumed: () -> Unit = {},
) {
    val context = LocalContext.current
    val repository = remember { SupabaseAuthRepository(context) }
    val scope = rememberCoroutineScope()
    var gate by remember { mutableStateOf<Gate>(Gate.Splash) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var resetSent by remember { mutableStateOf(false) }
    var notice by remember { mutableStateOf<String?>(null) }
    var resending by remember { mutableStateOf(false) }
    var resent by remember { mutableStateOf(false) }
    var resendError by remember { mutableStateOf<String?>(null) }
    // Splash otomatis hanya pada pembukaan pertama (P9); kembali dari
    // layar masuk tidak memicu putaran splash -> sesi -> masuk lagi.
    var splashAuto by rememberSaveable { mutableStateOf(true) }
    val linkInvalidMessage = stringResource(R.string.auth_link_invalid)
    val emailConfirmedMessage = stringResource(R.string.auth_email_confirmed)
    val passwordSavedMessage = stringResource(R.string.auth_new_password_saved)

    LaunchedEffect(deepLink) {
        when (val link = deepLink) {
            is AuthDeepLink.Recovery -> {
                error = null; notice = null
                gate = Gate.NewPassword(link.accessToken)
            }
            AuthDeepLink.EmailConfirmed -> {
                error = null; notice = emailConfirmedMessage
                gate = Gate.Login
            }
            AuthDeepLink.Invalid -> {
                notice = null; error = linkInvalidMessage
                gate = Gate.Login
            }
            null -> Unit
        }
        if (deepLink != null) onDeepLinkConsumed()
    }
    val sessionExpiredMessage = stringResource(R.string.auth_session_expired)

    fun enter(session: AuthSession, profile: UserProfile) {
        error = null
        gate = if (profile.onboardingCompleted) Gate.Home(session, profile)
        else Gate.Guide(session, profile)
    }

    fun checkSession() {
        gate = Gate.Loading
        scope.launch {
            try {
                val restored = repository.restoreSession()
                if (restored == null) {
                    gate = Gate.Login
                } else {
                    enter(restored.first, restored.second)
                }
            } catch (e: AuthException) {
                gate = if (e.isNetwork) Gate.SessionError(e.friendlyMessage)
                else Gate.Login
            }
        }
    }

    when (val current = gate) {
        Gate.Splash -> SplashScreen(
            onStart = { splashAuto = false; checkSession() },
            autoAdvance = splashAuto,
        )
        Gate.Loading -> LoadingScreen(stringResource(R.string.auth_checking_session))
        Gate.Login -> {
            BackHandler { gate = Gate.Splash }
            LoginScreen(
                loading = loading,
                errorMessage = error,
                successMessage = notice,
                onLogin = { email, password ->
                    loading = true; error = null
                    scope.launch {
                        try {
                            val (session, profile) = repository.signIn(email, password)
                            enter(session, profile)
                        } catch (e: AuthException) {
                            error = e.friendlyMessage
                        } finally {
                            loading = false
                        }
                    }
                },
                onRegister = { error = null; gate = Gate.Register },
                onForgotPassword = {
                    error = null; resetSent = false; gate = Gate.Forgot
                },
            )
        }
        Gate.Register -> {
            BackHandler { gate = Gate.Login }
            RegisterScreen(
                loading = loading,
                errorMessage = error,
                onRegister = { name, email, password ->
                    loading = true; error = null
                    scope.launch {
                        try {
                            val result = repository.signUp(name, email, password)
                            val session = result.session
                            val profile = result.profile
                            if (result.needsEmailConfirmation || session == null ||
                                profile == null
                            ) {
                                resent = false; resendError = null
                                gate = Gate.CheckEmail(email)
                            } else {
                                enter(session, profile)
                            }
                        } catch (e: AuthException) {
                            error = e.friendlyMessage
                        } finally {
                            loading = false
                        }
                    }
                },
                onLogin = { error = null; gate = Gate.Login },
            )
        }
        Gate.Forgot -> {
            BackHandler { gate = Gate.Login }
            ForgotPasswordScreen(
                loading = loading,
                errorMessage = error,
                sent = resetSent,
                onSend = { email ->
                    loading = true; error = null
                    scope.launch {
                        try {
                            repository.sendPasswordReset(email)
                            resetSent = true
                        } catch (e: AuthException) {
                            error = e.friendlyMessage
                        } finally {
                            loading = false
                        }
                    }
                },
                onBack = { error = null; gate = Gate.Login },
            )
        }
        is Gate.CheckEmail -> {
            BackHandler { gate = Gate.Login }
            CheckEmailScreen(
                email = current.email,
                onBackToLogin = { error = null; gate = Gate.Login },
                resending = resending,
                resent = resent,
                resendError = resendError,
                onResend = {
                    resending = true; resendError = null
                    scope.launch {
                        try {
                            repository.resendVerification(current.email)
                            resent = true
                        } catch (e: AuthException) {
                            resendError = e.friendlyMessage
                        } finally {
                            resending = false
                        }
                    }
                },
            )
        }
        is Gate.NewPassword -> {
            BackHandler { error = null; gate = Gate.Login }
            NewPasswordScreen(
                loading = loading,
                errorMessage = error,
                onSave = { newPassword ->
                    loading = true; error = null
                    scope.launch {
                        try {
                            repository.updatePassword(
                                current.accessToken, newPassword,
                            )
                            // Sesi tautan reset tidak dipakai lanjut:
                            // pasien masuk ulang dengan password baru.
                            repository.signOut(null)
                            notice = passwordSavedMessage
                            gate = Gate.Login
                        } catch (e: AuthException) {
                            error = if (e.isSessionExpired) {
                                linkInvalidMessage
                            } else {
                                e.friendlyMessage
                            }
                        } finally {
                            loading = false
                        }
                    }
                },
                onBackToLogin = { error = null; gate = Gate.Login },
            )
        }
        is Gate.Guide -> GuideScreen(
            loading = loading,
            errorMessage = error,
            onStartLearning = {
                loading = true; error = null
                scope.launch {
                    try {
                        val profile = repository.completeOnboarding(current.session)
                        gate = Gate.Home(current.session, profile)
                    } catch (e: AuthException) {
                        error = e.friendlyMessage
                    } finally {
                        loading = false
                    }
                }
            },
        )
        is Gate.Home -> MainShell(
            session = current.session,
            profile = current.profile,
            onLogout = {
                scope.launch {
                    repository.signOut(current.session)
                    error = null
                    gate = Gate.Login
                }
            },
            onSessionExpired = {
                // Refresh token juga ditolak: kembali ke masuk dengan pesan
                // jelas, bukan layar error yang tidak bisa dipulihkan.
                scope.launch { repository.signOut(null) }
                error = sessionExpiredMessage
                gate = Gate.Login
            },
        )
        is Gate.SessionError -> SessionErrorScreen(
            message = current.message,
            onRetry = { checkSession() },
            onLogin = { gate = Gate.Login },
        )
    }
}

/**
 * Layar awal (Fase U7 plan-ui-ux.md): logo, ilustrasi, judul, tagline,
 * tombol, dan footer institusi masuk berurutan tanpa menggeser layout,
 * semua dari token dan komponen designsystem. Tombol Mulai masuk ke
 * gerbang sesi (Fase 2). Reduced-motion: pudar singkat saja.
 */
@Composable
fun SplashScreen(
    onStart: () -> Unit,
    modifier: Modifier = Modifier,
    autoAdvance: Boolean = false,
) {
    // P9: splash lanjut sendiri setelah animasi singkat; tombol Mulai
    // tetap ada untuk yang ingin menekan lebih dulu.
    val reducedMotion = rememberReducedMotion()
    LaunchedEffect(autoAdvance) {
        if (autoAdvance) {
            delay(if (reducedMotion) 600L else 1_800L)
            onStart()
        }
    }
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PakarTokens.SoftGradient)
            .verticalScroll(rememberScrollState())
            .padding(
                horizontal = PakarTokens.Space6,
                vertical = PakarTokens.Space8,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        PakarImage(
            resId = R.drawable.logo_umpku_official,
            contentDescription = stringResource(R.string.institution),
            modifier = Modifier
                .pakarStaggerEnter(0)
                .widthIn(max = PakarTokens.LogoMaxWidth)
                .fillMaxWidth(),
            contentScale = ContentScale.FillWidth,
        )
        Spacer(Modifier.height(PakarTokens.Space6))
        PakarImage(
            resId = R.drawable.img_splash_welcome,
            contentDescription = null,
            modifier = Modifier
                .pakarStaggerEnter(1)
                .pakarImageEnter()
                .widthIn(max = PakarTokens.HeroContentMaxWidth)
                .fillMaxWidth()
                .shadow(PakarTokens.ElevationRaised, PakarTokens.ShapeLarge)
                .clip(PakarTokens.ShapeLarge),
            contentScale = ContentScale.FillWidth,
        )
        Spacer(Modifier.height(PakarTokens.Space6))
        Column(
            modifier = Modifier.pakarStaggerEnter(2),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.displaySmall,
                color = PakarTokens.Primary,
            )
            Spacer(Modifier.height(PakarTokens.Space2))
            Text(
                text = stringResource(R.string.app_tagline),
                style = MaterialTheme.typography.bodyLarge,
                color = PakarTokens.TextSecondary,
                textAlign = TextAlign.Center,
            )
        }
        Spacer(Modifier.height(PakarTokens.Space8))
        PakarPrimaryButton(
            text = stringResource(R.string.splash_start),
            onClick = onStart,
            icon = PakarIcons.Forward,
            iconAtEnd = true,
            modifier = Modifier
                .pakarStaggerEnter(3)
                .widthIn(max = PakarTokens.HeroContentMaxWidth),
        )
        Spacer(Modifier.height(PakarTokens.Space4))
        Text(
            text = stringResource(R.string.institution),
            style = MaterialTheme.typography.bodySmall,
            color = PakarTokens.TextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.pakarStaggerEnter(4),
        )
    }
}
