package com.example.data.remote

import android.content.Context
import com.example.R
import com.example.data.content.PakarContent
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class FirestoreSyncRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Pengguna harus masuk dengan Google terlebih dahulu.")
    }

    fun observeUserProfile(userId: String): Flow<FirestoreUserProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "UID pengguna tidak sesuai." }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            FirestoreUserProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else null
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureGoogleUserProfile(
        defaultFullName: String,
        defaultUsername: String
    ): Result<FirestoreUserProfile> {
        var docPath = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val existing = docRef.get().await()
            if (existing.exists()) {
                val parsed = existing.toObject(
                    FirestoreUserProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
                if (parsed != null) {
                    return Result.success(parsed)
                }
            }
            val safeName = defaultFullName.trim().take(80).ifBlank { "Pengguna PAKAR" }
            val safeUsername = sanitizeUsername(defaultUsername, uid)
            val payload = mapOf(
                "userId" to uid,
                "fullName" to safeName,
                "username" to safeUsername,
                "authProvider" to "GOOGLE",
                "onboardingCompleted" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            val created = docRef.get().await().toObject(
                FirestoreUserProfile::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            ) ?: FirestoreUserProfile(
                id = uid,
                userId = uid,
                fullName = safeName,
                username = safeUsername,
                authProvider = "GOOGLE",
                onboardingCompleted = false
            )
            Result.success(created)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateUserProfile(
        fullName: String,
        username: String,
        onboardingCompleted: Boolean
    ): Result<Unit> {
        var docPath = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val safeName = fullName.trim().take(80)
            require(safeName.isNotEmpty()) { "Nama lengkap wajib diisi." }
            val safeUsername = username.trim()
            require(safeUsername.length in 3..30 && safeUsername.matches(Regex("^[a-zA-Z0-9_.]+$"))) {
                "Username minimal 3 karakter dan hanya boleh huruf, angka, titik, atau garis bawah."
            }
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "fullName" to safeName,
                    "username" to safeUsername,
                    "onboardingCompleted" to onboardingCompleted,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    fun observeProgress(userId: String): Flow<List<FirestoreLearningProgress>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "UID pengguna tidak sesuai." }
        val path = "users/$uid/learning_progress"
        emitAll(
            db.collection("users").document(uid).collection("learning_progress")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FirestoreLearningProgress::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun markOptionCompleted(moduleId: Int, optionId: String): Result<Unit> {
        var docPath = "users/unauthenticated/learning_progress/$optionId"
        return try {
            val uid = requireUserId()
            require(moduleId in 1..4) { "Modul tidak valid." }
            require(optionId.length in 3..32) { "ID pilihan tidak valid." }
            val docRef = db.collection("users").document(uid)
                .collection("learning_progress").document(optionId)
            docPath = docRef.path
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "completed" to true,
                        "completedAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "moduleId" to moduleId.toLong(),
                        "optionId" to optionId,
                        "completed" to true,
                        "completedAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    fun observeQuizAttempts(userId: String): Flow<List<FirestoreQuizAttempt>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "UID pengguna tidak sesuai." }
        val path = "users/$uid/quiz_attempts"
        emitAll(
            db.collection("users").document(uid).collection("quiz_attempts")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FirestoreQuizAttempt::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.completedAtMillis }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveQuizAttempt(
        fullName: String,
        username: String,
        answers: List<Boolean>,
        completedAtMillis: Long
    ): Result<String> {
        val attemptId = "quiz_${completedAtMillis}_${UUID.randomUUID().toString().take(8)}"
        var docPath = "users/unauthenticated/quiz_attempts/$attemptId"
        return try {
            val uid = requireUserId()
            require(answers.size == PakarContent.quizQuestions.size) { "Seluruh 14 soal harus dijawab." }
            val correctCount = PakarContent.quizQuestions.indices.count { idx ->
                answers[idx] == PakarContent.quizQuestions[idx].correctAnswer
            }
            val wrongCount = 14 - correctCount
            val scorePercent = kotlin.math.round((correctCount * 100.0) / 14.0).toInt().coerceIn(0, 100)
            val category = PakarContent.scoreCategory(scorePercent)
            val answersBinary = answers.map { if (it) 1L else 0L }
            val safeName = fullName.trim().take(80).ifBlank { "Pengguna PAKAR" }
            val safeUsername = username.trim().take(30).ifBlank { "pengguna_pakar" }

            val docRef = db.collection("users").document(uid)
                .collection("quiz_attempts").document(attemptId)
            docPath = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "fullName" to safeName,
                    "username" to safeUsername,
                    "correctCount" to correctCount.toLong(),
                    "wrongCount" to wrongCount.toLong(),
                    "scorePercent" to scorePercent.toLong(),
                    "category" to category,
                    "answers" to answersBinary,
                    "completedAtMillis" to completedAtMillis,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(attemptId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    private fun sanitizeUsername(raw: String, uid: String): String {
        val cleaned = raw.lowercase()
            .replace(Regex("[^a-z0-9_.]"), "_")
            .trim('_')
            .take(22)
        val suffix = uid.take(4).lowercase().replace(Regex("[^a-z0-9]"), "0")
        val combined = if (cleaned.length >= 3) cleaned else "pakar_$suffix"
        return combined.take(30)
    }
}
