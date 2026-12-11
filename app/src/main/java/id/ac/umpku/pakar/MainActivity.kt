package id.ac.umpku.pakar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import id.ac.umpku.pakar.core.designsystem.PakarIcon
import id.ac.umpku.pakar.core.designsystem.PakarIcons
import id.ac.umpku.pakar.core.designsystem.PakarImage
import id.ac.umpku.pakar.core.designsystem.PakarTheme
import id.ac.umpku.pakar.data.remote.AuthException
import id.ac.umpku.pakar.data.remote.AuthSession
import id.ac.umpku.pakar.data.remote.SupabaseAuthRepository
import id.ac.umpku.pakar.data.remote.UserProfile
import id.ac.umpku.pakar.feature.auth.CheckEmailScreen
import id.ac.umpku.pakar.feature.auth.ForgotPasswordScreen
import id.ac.umpku.pakar.feature.auth.GuideScreen
import id.ac.umpku.pakar.feature.home.MainShell
import id.ac.umpku.pakar.feature.auth.LoadingScreen
import id.ac.umpku.pakar.feature.auth.LoginScreen
import id.ac.umpku.pakar.feature.auth.RegisterScreen
import id.ac.umpku.pakar.feature.auth.SessionErrorScreen
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PakarTheme {
                PakarApp()
            }
        }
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
    data class Guide(val session: AuthSession, val profile: UserProfile) : Gate
    data class Home(val session: AuthSession, val profile: UserProfile) : Gate
    data class SessionError(val message: String) : Gate
}

@Composable
private fun PakarApp() {
    val context = LocalContext.current
    val repository = remember { SupabaseAuthRepository(context) }
    val scope = rememberCoroutineScope()
    var gate by remember { mutableStateOf<Gate>(Gate.Splash) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var resetSent by remember { mutableStateOf(false) }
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
        Gate.Splash -> SplashScreen(onStart = { checkSession() })
        Gate.Loading -> LoadingScreen(stringResource(R.string.auth_checking_session))
        Gate.Login -> {
            BackHandler { gate = Gate.Splash }
            LoginScreen(
                loading = loading,
                errorMessage = error,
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
            CheckEmailScreen(email = current.email, onBackToLogin = {
                error = null; gate = Gate.Login
            })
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
 * Layar awal. Tombol Mulai masuk ke gerbang sesi (Fase 2).
 */
@Composable
fun SplashScreen(onStart: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        PakarImage(
            resId = R.drawable.logo_umpku_official,
            contentDescription = stringResource(R.string.institution),
            modifier = Modifier.widthIn(max = 220.dp).fillMaxWidth(),
            contentScale = ContentScale.FillWidth,
        )
        Spacer(Modifier.height(28.dp))
        PakarImage(
            resId = R.drawable.img_splash_welcome,
            contentDescription = null,
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp)),
            contentScale = ContentScale.FillWidth,
        )
        Spacer(Modifier.height(28.dp))
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.app_tagline),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(32.dp))
        Button(
            onClick = onStart,
            modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(99.dp),
        ) {
            PakarIcon(PakarIcons.Heart, contentDescription = null)
            Spacer(Modifier.width(10.dp))
            Text(stringResource(R.string.splash_start))
            Spacer(Modifier.width(10.dp))
            PakarIcon(PakarIcons.Forward, contentDescription = null)
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.institution),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}
