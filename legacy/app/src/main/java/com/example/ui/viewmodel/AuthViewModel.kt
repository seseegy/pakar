package com.example.ui.viewmodel

import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.repository.ActiveSessionState
import com.example.data.repository.PakarRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface SessionGateState {
    data object Loading : SessionGateState
    data object Unauthenticated : SessionGateState
    data class Authenticated(val session: ActiveSessionState) : SessionGateState
    data class Error(val message: String) : SessionGateState
}

data class AuthFormFeedback(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class AuthViewModel(
    private val repository: PakarRepository
) : ViewModel() {

    val sessionGateState: StateFlow<SessionGateState> = repository.activeSessionFlow
        .map<ActiveSessionState, SessionGateState> { state ->
            if (state.user == null) {
                SessionGateState.Unauthenticated
            } else {
                SessionGateState.Authenticated(state)
            }
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            emit(SessionGateState.Error(rootError.message ?: "Gagal memuat sesi pengguna."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = SessionGateState.Loading
        )

    private val _authFeedback = MutableStateFlow(AuthFormFeedback())
    val authFeedback: StateFlow<AuthFormFeedback> = _authFeedback.asStateFlow()

    fun clearFeedback() {
        _authFeedback.value = AuthFormFeedback()
    }

    fun registerLocal(
        fullName: String,
        username: String,
        password: String,
        confirmPassword: String
    ) {
        viewModelScope.launch {
            _authFeedback.value = AuthFormFeedback(isLoading = true)
            val result = repository.registerLocalAccount(fullName, username, password, confirmPassword)
            _authFeedback.value = result.fold(
                onSuccess = {
                    AuthFormFeedback(
                        isLoading = false,
                        successMessage = "Pendaftaran berhasil! Selamat datang, ${it.fullName}."
                    )
                },
                onFailure = { err ->
                    AuthFormFeedback(
                        isLoading = false,
                        errorMessage = err.message ?: "Pendaftaran gagal."
                    )
                }
            )
        }
    }

    fun loginLocal(username: String, password: String) {
        viewModelScope.launch {
            _authFeedback.value = AuthFormFeedback(isLoading = true)
            val result = repository.loginLocalAccount(username, password)
            _authFeedback.value = result.fold(
                onSuccess = {
                    AuthFormFeedback(
                        isLoading = false,
                        successMessage = "Berhasil masuk sebagai ${it.fullName}."
                    )
                },
                onFailure = { err ->
                    AuthFormFeedback(
                        isLoading = false,
                        errorMessage = err.message ?: "Login gagal."
                    )
                }
            )
        }
    }

    fun resetLocalPassword(
        username: String,
        fullName: String,
        newPassword: String,
        confirmPassword: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _authFeedback.value = AuthFormFeedback(isLoading = true)
            val result = repository.resetLocalPassword(username, fullName, newPassword, confirmPassword)
            if (result.isSuccess) {
                _authFeedback.value = AuthFormFeedback(
                    isLoading = false,
                    successMessage = "Password berhasil diperbarui. Silakan masuk dengan password baru."
                )
                onSuccess()
            } else {
                _authFeedback.value = AuthFormFeedback(
                    isLoading = false,
                    errorMessage = result.exceptionOrNull()?.message ?: "Gagal memperbarui password."
                )
            }
        }
    }

    fun onGoogleFirebaseSignedIn() {
        viewModelScope.launch {
            _authFeedback.value = AuthFormFeedback(isLoading = true)
            val result = repository.completeGoogleSignIn()
            _authFeedback.value = result.fold(
                onSuccess = {
                    AuthFormFeedback(
                        isLoading = false,
                        successMessage = "Berhasil masuk dengan Google."
                    )
                },
                onFailure = { err ->
                    AuthFormFeedback(
                        isLoading = false,
                        errorMessage = err.message ?: "Gagal menyinkronkan profil Google."
                    )
                }
            )
        }
    }

    fun setAuthError(message: String) {
        _authFeedback.value = AuthFormFeedback(isLoading = false, errorMessage = message)
    }

    fun signOut(credentialManager: CredentialManager) {
        viewModelScope.launch {
            _authFeedback.value = AuthFormFeedback()
            repository.signOut(credentialManager)
        }
    }
}
