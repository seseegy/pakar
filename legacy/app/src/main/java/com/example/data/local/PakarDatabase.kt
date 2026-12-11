package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(
    tableName = "local_users",
    indices = [Index(value = ["usernameLower"], unique = true)]
)
data class LocalUserEntity(
    @PrimaryKey val userId: String,
    val fullName: String,
    val username: String,
    val usernameLower: String,
    val passwordHash: String,
    val passwordSalt: String,
    val authProvider: String,
    val onboardingCompleted: Boolean,
    val createdAtMillis: Long
)

@Entity(
    tableName = "learning_progress",
    primaryKeys = ["userId", "optionId"]
)
data class ProgressEntity(
    val userId: String,
    val moduleId: Int,
    val optionId: String,
    val completed: Boolean,
    val completedAtMillis: Long
)

@Entity(tableName = "quiz_attempts")
data class QuizAttemptEntity(
    @PrimaryKey val attemptId: String,
    val userId: String,
    val fullName: String,
    val username: String,
    val correctCount: Int,
    val wrongCount: Int,
    val scorePercent: Int,
    val category: String,
    val answersCsv: String,
    val completedAtMillis: Long
)

@Dao
interface PakarDao {
    @Query("SELECT * FROM local_users WHERE usernameLower = :usernameLower LIMIT 1")
    suspend fun findUserByUsername(usernameLower: String): LocalUserEntity?

    @Query("SELECT * FROM local_users WHERE userId = :userId LIMIT 1")
    suspend fun findUserById(userId: String): LocalUserEntity?

    @Query("SELECT * FROM local_users WHERE userId = :userId LIMIT 1")
    fun observeUserById(userId: String): Flow<LocalUserEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUser(user: LocalUserEntity)

    @Query("UPDATE local_users SET fullName = :fullName WHERE userId = :userId")
    suspend fun updateFullName(userId: String, fullName: String)

    @Query("UPDATE local_users SET passwordHash = :passwordHash, passwordSalt = :passwordSalt WHERE userId = :userId")
    suspend fun updatePassword(userId: String, passwordHash: String, passwordSalt: String)

    @Query("UPDATE local_users SET onboardingCompleted = :completed WHERE userId = :userId")
    suspend fun updateOnboardingCompleted(userId: String, completed: Boolean)

    @Query("SELECT * FROM learning_progress WHERE userId = :userId")
    fun observeProgress(userId: String): Flow<List<ProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(progress: ProgressEntity)

    @Query("SELECT * FROM quiz_attempts WHERE userId = :userId ORDER BY completedAtMillis DESC")
    fun observeQuizAttempts(userId: String): Flow<List<QuizAttemptEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizAttempt(attempt: QuizAttemptEntity)
}

@Database(
    entities = [LocalUserEntity::class, ProgressEntity::class, QuizAttemptEntity::class],
    version = 1,
    exportSchema = false
)
abstract class PakarDatabase : RoomDatabase() {
    abstract fun pakarDao(): PakarDao

    companion object {
        @Volatile
        private var INSTANCE: PakarDatabase? = null

        fun getInstance(context: Context): PakarDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PakarDatabase::class.java,
                    "pakar_education_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
