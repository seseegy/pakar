package com.example.data.remote

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class FirestoreUserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val username: String = "",
    val authProvider: String = "GOOGLE",
    val onboardingCompleted: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreLearningProgress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val moduleId: Long = 1L,
    val optionId: String = "",
    val completed: Boolean = false,
    @ServerTimestamp val completedAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreQuizAttempt(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val username: String = "",
    val correctCount: Long = 0L,
    val wrongCount: Long = 0L,
    val scorePercent: Long = 0L,
    val category: String = "Kurang",
    val answers: List<Long> = emptyList(),
    val completedAtMillis: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)
