package com.example.data.repository

import android.content.Context
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import com.example.data.content.PakarContent
import com.example.data.local.LocalUserEntity
import com.example.data.local.PakarDao
import com.example.data.local.PakarDatabase
import com.example.data.local.PasswordHasher
import com.example.data.local.ProgressEntity
import com.example.data.local.QuizAttemptEntity
import com.example.data.local.SessionPreferences
import com.example.data.local.StoredSession
import com.example.data.remote.FirestoreSyncRepository
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.UUID

enum class AuthProvider {
    LOCAL,
    GOOGLE
}

data class UserProfile(
    val userId: String,
    val fullName: String,
    val username: String,
    val authProvider: AuthProvider
)

data class ActiveSessionState(
    val user: UserProfile?,
    val guidePendingForSession: Boolean
)

data class OptionProgress(
    val optionId: String,
    val moduleId: Int,
    val completed: Boolean,
    val completedAtMillis: Long
)

data class QuizAttemptRecord(
    val attemptId: String,
    val userId: String,
    val fullName: String,
    val username: String,
    val correctCount: Int,
    val wrongCount: Int,
    val scorePercent: Int,
    val category: String,
    val answers: List<Boolean>,
    val completedAtMillis: Long
)

class PakarRepository(
    private val dao: PakarDao,
    private val sessionPreferences: SessionPreferences,
    firestoreSyncProvider: () -> FirestoreSyncRepository
) {
    private val firestoreSync: FirestoreSyncRepository by lazy(firestoreSyncProvider)

    constructor(context: Context) : this(
        dao = PakarDatabase.getInstance(context).pakarDao(),
        sessionPreferences = SessionPreferences(context.applicationContext),
        firestoreSyncProvider = { FirestoreSyncRepository(context.applicationContext) }
    )

    @OptIn(ExperimentalCoroutinesApi::class)
    val activeSessionFlow: Flow<ActiveSessionState> = sessionPreferences.sessionFlow
        .flatMapLatest { stored: StoredSession ->
            val userId = stored.userId
            if (userId.isNullOrBlank()) {
                flowOf(ActiveSessionState(user = null, guidePendingForSession = false))
            } else if (stored.authProvider == AuthProvider.GOOGLE.name) {
                val firebaseUser = Firebase.auth.currentUser
                if (firebaseUser == null || firebaseUser.uid != userId) {
                    flowOf(ActiveSessionState(user = null, guidePendingForSession = false))
                } else {
                    firestoreSync.observeUserProfile(userId)
                        .map { remote ->
                            if (remote == null) {
                                ActiveSessionState(
                                    user = UserProfile(
                                        userId = userId,
                                        fullName = firebaseUser.displayName ?: "Pengguna PAKAR",
                                        username = firebaseUser.email?.substringBefore("@") ?: "pengguna",
                                        authProvider = AuthProvider.GOOGLE
                                    ),
                                    guidePendingForSession = stored.guidePendingForSession
                                )
                            } else {
                                ActiveSessionState(
                                    user = UserProfile(
                                        userId = remote.userId.ifBlank { userId },
                                        fullName = remote.fullName,
                                        username = remote.username,
                                        authProvider = AuthProvider.GOOGLE
                                    ),
                                    guidePendingForSession = stored.guidePendingForSession
                                )
                            }
                        }
                }
            } else {
                dao.observeUserById(userId).map { local ->
                    if (local == null) {
                        ActiveSessionState(user = null, guidePendingForSession = false)
                    } else {
                        ActiveSessionState(
                            user = UserProfile(
                                userId = local.userId,
                                fullName = local.fullName,
                                username = local.username,
                                authProvider = AuthProvider.LOCAL
                            ),
                            guidePendingForSession = stored.guidePendingForSession
                        )
                    }
                }
            }
        }

    fun observeProgress(user: UserProfile): Flow<Map<String, OptionProgress>> {
        return if (user.authProvider == AuthProvider.GOOGLE) {
            firestoreSync.observeProgress(user.userId).map { list ->
                list.associate { item ->
                    val millis = item.completedAt?.toDate()?.time ?: System.currentTimeMillis()
                    item.optionId to OptionProgress(
                        optionId = item.optionId,
                        moduleId = item.moduleId.toInt(),
                        completed = item.completed,
                        completedAtMillis = millis
                    )
                }
            }
        } else {
            dao.observeProgress(user.userId).map { list ->
                list.associate { item ->
                    item.optionId to OptionProgress(
                        optionId = item.optionId,
                        moduleId = item.moduleId,
                        completed = item.completed,
                        completedAtMillis = item.completedAtMillis
                    )
                }
            }
        }
    }

    fun observeQuizAttempts(user: UserProfile): Flow<List<QuizAttemptRecord>> {
        return if (user.authProvider == AuthProvider.GOOGLE) {
            firestoreSync.observeQuizAttempts(user.userId).map { list ->
                list.map { item ->
                    QuizAttemptRecord(
                        attemptId = item.id,
                        userId = item.userId,
                        fullName = item.fullName,
                        username = item.username,
                        correctCount = item.correctCount.toInt(),
                        wrongCount = item.wrongCount.toInt(),
                        scorePercent = item.scorePercent.toInt(),
                        category = item.category,
                        answers = item.answers.map { it == 1L },
                        completedAtMillis = item.completedAtMillis
                    )
                }
            }
        } else {
            dao.observeQuizAttempts(user.userId).map { list ->
                list.map { item ->
                    QuizAttemptRecord(
                        attemptId = item.attemptId,
                        userId = item.userId,
                        fullName = item.fullName,
                        username = item.username,
                        correctCount = item.correctCount,
                        wrongCount = item.wrongCount,
                        scorePercent = item.scorePercent,
                        category = item.category,
                        answers = item.answersCsv.split(",").map { it == "1" },
                        completedAtMillis = item.completedAtMillis
                    )
                }
            }
        }
    }

    suspend fun registerLocalAccount(
        fullName: String,
        username: String,
        password: String,
        confirmPassword: String
    ): Result<UserProfile> {
        return try {
            val cleanName = fullName.trim()
            val cleanUsername = username.trim()
            if (cleanName.isEmpty()) {
                return Result.failure(IllegalArgumentException("Nama lengkap wajib diisi."))
            }
            if (cleanName.length > 80) {
                return Result.failure(IllegalArgumentException("Nama lengkap maksimal 80 karakter."))
            }
            if (cleanUsername.length < 3 || cleanUsername.length > 30 ||
                !cleanUsername.matches(Regex("^[a-zA-Z0-9_.]+$"))
            ) {
                return Result.failure(
                    IllegalArgumentException("Username 3–30 karakter dan hanya huruf, angka, titik, atau garis bawah.")
                )
            }
            if (password.length < 8) {
                return Result.failure(IllegalArgumentException("Password minimal 8 karakter."))
            }
            if (password != confirmPassword) {
                return Result.failure(IllegalArgumentException("Konfirmasi password tidak cocok."))
            }
            val existing = dao.findUserByUsername(cleanUsername.lowercase())
            if (existing != null) {
                return Result.failure(IllegalArgumentException("Username sudah digunakan. Silakan pilih username lain."))
            }

            val hashed = PasswordHasher.hashPassword(password.toCharArray())
            val userId = "local_${UUID.randomUUID()}"
            val entity = LocalUserEntity(
                userId = userId,
                fullName = cleanName,
                username = cleanUsername,
                usernameLower = cleanUsername.lowercase(),
                passwordHash = hashed.hashBase64,
                passwordSalt = hashed.saltBase64,
                authProvider = AuthProvider.LOCAL.name,
                onboardingCompleted = false,
                createdAtMillis = System.currentTimeMillis()
            )
            dao.upsertUser(entity)
            sessionPreferences.setActiveSession(
                userId = userId,
                authProvider = AuthProvider.LOCAL.name,
                guidePending = true
            )
            Result.success(
                UserProfile(
                    userId = userId,
                    fullName = cleanName,
                    username = cleanUsername,
                    authProvider = AuthProvider.LOCAL
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun loginLocalAccount(username: String, password: String): Result<UserProfile> {
        return try {
            val cleanUsername = username.trim()
            if (cleanUsername.isEmpty()) {
                return Result.failure(IllegalArgumentException("Username wajib diisi."))
            }
            if (password.length < 8) {
                return Result.failure(IllegalArgumentException("Password minimal 8 karakter."))
            }
            val user = dao.findUserByUsername(cleanUsername.lowercase())
                ?: return Result.failure(IllegalArgumentException("Username tidak ditemukan."))

            val isValid = PasswordHasher.verifyPassword(
                password = password.toCharArray(),
                expectedHashBase64 = user.passwordHash,
                saltBase64 = user.passwordSalt
            )
            if (!isValid) {
                return Result.failure(IllegalArgumentException("Password salah. Silakan coba lagi."))
            }

            sessionPreferences.setActiveSession(
                userId = user.userId,
                authProvider = AuthProvider.LOCAL.name,
                guidePending = true
            )
            Result.success(
                UserProfile(
                    userId = user.userId,
                    fullName = user.fullName,
                    username = user.username,
                    authProvider = AuthProvider.LOCAL
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun resetLocalPassword(
        username: String,
        fullName: String,
        newPassword: String,
        confirmPassword: String
    ): Result<Unit> {
        return try {
            val cleanUsername = username.trim()
            val cleanName = fullName.trim()
            if (cleanUsername.isEmpty() || cleanName.isEmpty()) {
                return Result.failure(IllegalArgumentException("Username dan nama lengkap wajib diisi."))
            }
            if (newPassword.length < 8) {
                return Result.failure(IllegalArgumentException("Password baru minimal 8 karakter."))
            }
            if (newPassword != confirmPassword) {
                return Result.failure(IllegalArgumentException("Konfirmasi password tidak cocok."))
            }
            val user = dao.findUserByUsername(cleanUsername.lowercase())
                ?: return Result.failure(IllegalArgumentException("Akun dengan username tersebut tidak ditemukan."))
            if (!user.fullName.equals(cleanName, ignoreCase = true)) {
                return Result.failure(IllegalArgumentException("Nama lengkap tidak sesuai dengan data akun."))
            }
            val hashed = PasswordHasher.hashPassword(newPassword.toCharArray())
            dao.updatePassword(user.userId, hashed.hashBase64, hashed.saltBase64)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun completeGoogleSignIn(): Result<UserProfile> {
        return try {
            val firebaseUser = Firebase.auth.currentUser
                ?: return Result.failure(IllegalStateException("Autentikasi Google tidak aktif."))
            val defaultName = firebaseUser.displayName?.takeIf { it.isNotBlank() } ?: "Pengguna PAKAR"
            val defaultUsername = firebaseUser.email?.substringBefore("@") ?: "pengguna"
            val profileResult = firestoreSync.ensureGoogleUserProfile(defaultName, defaultUsername)
            if (profileResult.isFailure) {
                return Result.failure(profileResult.exceptionOrNull() ?: Exception("Gagal memuat profil Google."))
            }
            val remote = profileResult.getOrThrow()
            sessionPreferences.setActiveSession(
                userId = firebaseUser.uid,
                authProvider = AuthProvider.GOOGLE.name,
                guidePending = true
            )
            Result.success(
                UserProfile(
                    userId = firebaseUser.uid,
                    fullName = remote.fullName,
                    username = remote.username,
                    authProvider = AuthProvider.GOOGLE
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun completeGuide(user: UserProfile): Result<Unit> {
        return try {
            sessionPreferences.markGuideCompleted()
            if (user.authProvider == AuthProvider.GOOGLE) {
                firestoreSync.updateUserProfile(
                    fullName = user.fullName,
                    username = user.username,
                    onboardingCompleted = true
                )
            } else {
                dao.updateOnboardingCompleted(user.userId, true)
                Result.success(Unit)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateProfileName(user: UserProfile, newFullName: String): Result<Unit> {
        val cleanName = newFullName.trim()
        if (cleanName.isEmpty()) {
            return Result.failure(IllegalArgumentException("Nama lengkap tidak boleh kosong."))
        }
        if (cleanName.length > 80) {
            return Result.failure(IllegalArgumentException("Nama lengkap maksimal 80 karakter."))
        }
        return if (user.authProvider == AuthProvider.GOOGLE) {
            firestoreSync.updateUserProfile(
                fullName = cleanName,
                username = user.username,
                onboardingCompleted = true
            )
        } else {
            dao.updateFullName(user.userId, cleanName)
            Result.success(Unit)
        }
    }

    suspend fun markOptionRead(user: UserProfile, moduleId: Int, optionId: String): Result<Unit> {
        return if (user.authProvider == AuthProvider.GOOGLE) {
            firestoreSync.markOptionCompleted(moduleId, optionId)
        } else {
            dao.upsertProgress(
                ProgressEntity(
                    userId = user.userId,
                    moduleId = moduleId,
                    optionId = optionId,
                    completed = true,
                    completedAtMillis = System.currentTimeMillis()
                )
            )
            Result.success(Unit)
        }
    }

    suspend fun submitQuiz(user: UserProfile, answers: List<Boolean>): Result<QuizAttemptRecord> {
        if (answers.size != PakarContent.quizQuestions.size) {
            return Result.failure(IllegalArgumentException("Seluruh 14 soal wajib dijawab."))
        }
        val now = System.currentTimeMillis()
        val correctCount = PakarContent.quizQuestions.indices.count { idx ->
            answers[idx] == PakarContent.quizQuestions[idx].correctAnswer
        }
        val wrongCount = 14 - correctCount
        val scorePercent = kotlin.math.round((correctCount * 100.0) / 14.0).toInt().coerceIn(0, 100)
        val category = PakarContent.scoreCategory(scorePercent)

        return if (user.authProvider == AuthProvider.GOOGLE) {
            val res = firestoreSync.saveQuizAttempt(
                fullName = user.fullName,
                username = user.username,
                answers = answers,
                completedAtMillis = now
            )
            res.map { attemptId ->
                QuizAttemptRecord(
                    attemptId = attemptId,
                    userId = user.userId,
                    fullName = user.fullName,
                    username = user.username,
                    correctCount = correctCount,
                    wrongCount = wrongCount,
                    scorePercent = scorePercent,
                    category = category,
                    answers = answers,
                    completedAtMillis = now
                )
            }
        } else {
            val attemptId = "quiz_${now}_${UUID.randomUUID().toString().take(8)}"
            val entity = QuizAttemptEntity(
                attemptId = attemptId,
                userId = user.userId,
                fullName = user.fullName,
                username = user.username,
                correctCount = correctCount,
                wrongCount = wrongCount,
                scorePercent = scorePercent,
                category = category,
                answersCsv = answers.joinToString(",") { if (it) "1" else "0" },
                completedAtMillis = now
            )
            dao.insertQuizAttempt(entity)
            Result.success(
                QuizAttemptRecord(
                    attemptId = attemptId,
                    userId = user.userId,
                    fullName = user.fullName,
                    username = user.username,
                    correctCount = correctCount,
                    wrongCount = wrongCount,
                    scorePercent = scorePercent,
                    category = category,
                    answers = answers,
                    completedAtMillis = now
                )
            )
        }
    }

    suspend fun signOut(credentialManager: CredentialManager) {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (_: Exception) {
            }
            try {
                Firebase.auth.signOut()
            } catch (_: Exception) {
            }
            sessionPreferences.clearSession()
        }
    }
}
