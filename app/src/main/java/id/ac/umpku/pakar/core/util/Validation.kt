package id.ac.umpku.pakar.core.util

/** Validasi formulir auth. Murni, tanpa Android, supaya mudah diuji unit. */
object Validation {
    private val emailPattern = Regex(
        "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$",
    )

    fun nameError(name: String): String? {
        val trimmed = name.trim()
        return when {
            trimmed.isEmpty() -> "Nama lengkap wajib diisi."
            trimmed.length < 3 -> "Nama lengkap minimal 3 huruf."
            trimmed.length > 100 -> "Nama lengkap maksimal 100 huruf."
            else -> null
        }
    }

    fun emailError(email: String): String? {
        val trimmed = email.trim()
        return when {
            trimmed.isEmpty() -> "Email wajib diisi."
            !emailPattern.matches(trimmed) -> "Format email belum benar."
            else -> null
        }
    }

    fun passwordError(password: String): String? = when {
        password.isEmpty() -> "Password wajib diisi."
        password.length < 8 -> "Password minimal 8 karakter."
        else -> null
    }

    fun confirmPasswordError(password: String, confirm: String): String? = when {
        confirm.isEmpty() -> "Ulangi password untuk konfirmasi."
        confirm != password -> "Konfirmasi password tidak sama."
        else -> null
    }

    /** Skor kekuatan password 0..4 untuk indikator sederhana di layar daftar. */
    fun passwordStrength(password: String): Int {
        if (password.isEmpty()) return 0
        var score = 0
        if (password.length >= 8) score++
        if (password.length >= 12) score++
        if (password.any { it.isLowerCase() } && password.any { it.isUpperCase() }) score++
        if (password.any { it.isDigit() }) score++
        if (password.any { !it.isLetterOrDigit() }) score++
        return score.coerceAtMost(4)
    }

    fun passwordStrengthLabel(score: Int): String = when (score) {
        0, 1 -> "Lemah"
        2 -> "Cukup"
        3 -> "Kuat"
        else -> "Sangat kuat"
    }
}
