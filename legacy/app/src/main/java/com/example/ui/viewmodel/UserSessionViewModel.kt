package com.example.ui.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.content.PakarContent
import com.example.data.repository.OptionProgress
import com.example.data.repository.PakarRepository
import com.example.data.repository.QuizAttemptRecord
import com.example.data.repository.UserProfile
import com.example.util.GeneratedPdfResult
import com.example.util.PdfQuizExporter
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

sealed interface DataUiState<out T> {
    data object Loading : DataUiState<Nothing>
    data class Success<T>(val data: T) : DataUiState<T>
    data class Error(val message: String) : DataUiState<Nothing>
}

data class QuizSessionState(
    val currentQuestionIndex: Int = 0,
    val selectedAnswers: Map<Int, Boolean> = emptyMap(),
    val isSubmitting: Boolean = false,
    val activeResult: QuizAttemptRecord? = null
)

data class PdfUiState(
    val isGenerating: Boolean = false,
    val generatedPdf: GeneratedPdfResult? = null,
    val errorMessage: String? = null
)

class UserSessionViewModel(
    private val repository: PakarRepository,
    val user: UserProfile
) : ViewModel() {

    val progressState: StateFlow<DataUiState<Map<String, OptionProgress>>> =
        repository.observeProgress(user)
            .map<Map<String, OptionProgress>, DataUiState<Map<String, OptionProgress>>> {
                DataUiState.Success(it)
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing learning progress", rootError)
                emit(DataUiState.Error(rootError.message ?: "Gagal memuat progres belajar."))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = DataUiState.Loading
            )

    val quizAttemptsState: StateFlow<DataUiState<List<QuizAttemptRecord>>> =
        repository.observeQuizAttempts(user)
            .map<List<QuizAttemptRecord>, DataUiState<List<QuizAttemptRecord>>> {
                DataUiState.Success(it)
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing quiz attempts", rootError)
                emit(DataUiState.Error(rootError.message ?: "Gagal memuat riwayat kuis."))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = DataUiState.Loading
            )

    private val _quizState = MutableStateFlow(QuizSessionState())
    val quizState: StateFlow<QuizSessionState> = _quizState.asStateFlow()

    private val _pdfState = MutableStateFlow(PdfUiState())
    val pdfState: StateFlow<PdfUiState> = _pdfState.asStateFlow()

    private val _moduleCompletedDialogTitle = MutableStateFlow<String?>(null)
    val moduleCompletedDialogTitle: StateFlow<String?> = _moduleCompletedDialogTitle.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    fun clearToastMessage() {
        _toastMessage.value = null
    }

    fun dismissModuleCompletedDialog() {
        _moduleCompletedDialogTitle.value = null
    }

    fun clearPdfState() {
        _pdfState.value = PdfUiState()
    }

    fun completeGuide(onDone: () -> Unit = {}) {
        viewModelScope.launch {
            val res = repository.completeGuide(user)
            if (res.isFailure) {
                _toastMessage.value = res.exceptionOrNull()?.message ?: "Gagal menyimpan status panduan."
            }
            onDone()
        }
    }

    fun markOptionReadAndAdvance(
        moduleId: Int,
        optionId: String,
        onAdvanceToNextOption: (String?) -> Unit
    ) {
        viewModelScope.launch {
            val currentMap = (progressState.value as? DataUiState.Success)?.data ?: emptyMap()
            val module = PakarContent.modules.firstOrNull { it.id == moduleId }
            val result = repository.markOptionRead(user, moduleId, optionId)
            if (result.isFailure) {
                _toastMessage.value = result.exceptionOrNull()?.message ?: "Gagal menyimpan progres baca."
                return@launch
            }

            if (module != null) {
                val updatedCompletedIds = currentMap.filterValues { it.completed }.keys + optionId
                val allModuleCompleted = module.options.all { it.id in updatedCompletedIds }
                val currentIdx = module.options.indexOfFirst { it.id == optionId }
                val nextOption = if (currentIdx >= 0 && currentIdx + 1 < module.options.size) {
                    module.options[currentIdx + 1].id
                } else {
                    module.options.firstOrNull { it.id !in updatedCompletedIds }?.id
                }

                if (allModuleCompleted) {
                    _moduleCompletedDialogTitle.value = module.title
                    onAdvanceToNextOption(null)
                } else {
                    onAdvanceToNextOption(nextOption)
                }
            } else {
                onAdvanceToNextOption(null)
            }
        }
    }

    fun updateFullName(newName: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val res = repository.updateProfileName(user, newName)
            if (res.isSuccess) {
                _toastMessage.value = "Nama lengkap berhasil diperbarui."
                onSuccess()
            } else {
                _toastMessage.value = res.exceptionOrNull()?.message ?: "Gagal memperbarui nama."
            }
        }
    }

    fun selectQuizAnswer(questionNumber: Int, answer: Boolean) {
        val current = _quizState.value
        _quizState.value = current.copy(
            selectedAnswers = current.selectedAnswers + (questionNumber to answer)
        )
    }

    fun goToQuizQuestion(index: Int) {
        val clamped = index.coerceIn(0, PakarContent.quizQuestions.lastIndex)
        _quizState.value = _quizState.value.copy(currentQuestionIndex = clamped)
    }

    fun startFreshQuiz() {
        _quizState.value = QuizSessionState()
    }

    fun viewAttemptResult(attempt: QuizAttemptRecord) {
        _quizState.value = _quizState.value.copy(activeResult = attempt)
    }

    fun submitQuiz(onResultReady: (QuizAttemptRecord) -> Unit) {
        val current = _quizState.value
        if (current.selectedAnswers.size < PakarContent.quizQuestions.size) {
            _toastMessage.value = "Silakan jawab semua 14 pernyataan sebelum menyelesaikan kuis."
            return
        }
        viewModelScope.launch {
            _quizState.value = current.copy(isSubmitting = true)
            val orderedAnswers = PakarContent.quizQuestions.map { q ->
                current.selectedAnswers[q.number] ?: false
            }
            val result = repository.submitQuiz(user, orderedAnswers)
            if (result.isSuccess) {
                val attempt = result.getOrThrow()
                _quizState.value = QuizSessionState(
                    currentQuestionIndex = 0,
                    selectedAnswers = emptyMap(),
                    isSubmitting = false,
                    activeResult = attempt
                )
                onResultReady(attempt)
            } else {
                _quizState.value = current.copy(isSubmitting = false)
                _toastMessage.value = result.exceptionOrNull()?.message ?: "Gagal menyimpan hasil kuis."
            }
        }
    }

    fun exportPdf(context: Context, attempt: QuizAttemptRecord) {
        viewModelScope.launch {
            _pdfState.value = PdfUiState(isGenerating = true)
            val result = PdfQuizExporter.exportQuizPdf(context, attempt)
            _pdfState.value = result.fold(
                onSuccess = { generated ->
                    PdfUiState(isGenerating = false, generatedPdf = generated)
                },
                onFailure = { err ->
                    PdfUiState(
                        isGenerating = false,
                        errorMessage = err.message ?: "Gagal membuat file PDF."
                    )
                }
            )
        }
    }

    private companion object {
        const val TAG = "UserSessionVM"
    }
}
