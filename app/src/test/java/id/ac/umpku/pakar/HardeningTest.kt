package id.ac.umpku.pakar

import id.ac.umpku.pakar.data.content.PakarContent
import id.ac.umpku.pakar.data.remote.AuthException
import id.ac.umpku.pakar.data.remote.friendlyAuthError
import id.ac.umpku.pakar.data.remote.parseProgress
import id.ac.umpku.pakar.data.remote.parseQuizAttempts
import id.ac.umpku.pakar.feature.progress.moduleCompletedAt
import id.ac.umpku.pakar.feature.progress.percentOf
import org.json.JSONArray
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Fase 8: sesi kedaluwarsa, data kosong, pesan error bersih. */
class HardeningTest {
    @Test
    fun sessionExpiredClassification() {
        // Token akses kedaluwarsa dari PostgREST / Auth: boleh refresh+ulang.
        assertTrue(AuthException("x", "PGRST303", httpStatus = 401).isSessionExpired)
        assertTrue(AuthException("x", httpStatus = 401).isSessionExpired)
        assertTrue(
            AuthException("x", "refresh_token_not_found", httpStatus = 400)
                .isSessionExpired,
        )
        // 403 adalah penolakan akses (RLS), bukan sesi kedaluwarsa.
        assertFalse(AuthException("x", httpStatus = 403).isSessionExpired)
        // Jaringan putus tidak boleh dianggap sesi hangus.
        assertFalse(AuthException("x", isNetwork = true).isSessionExpired)
        // Password salah bukan sesi kedaluwarsa.
        assertFalse(
            AuthException("x", "invalid_credentials", httpStatus = 400)
                .isSessionExpired,
        )
    }

    @Test
    fun friendlyErrorsNeverLeakCodes() {
        for ((code, status) in listOf(
            "PGRST303" to 401, "42501" to 403, "23505" to 409,
            "kode_asing_xyz" to 400, null to 503,
        )) {
            val message = friendlyAuthError(code, status)
            assertTrue(message.isNotBlank())
            if (code != null) assertFalse(message.contains(code))
        }
        assertTrue(friendlyAuthError(null, 401).contains("Sesi"))
        assertTrue(friendlyAuthError(null, 403).contains("akses"))
    }

    @Test
    fun emptyDataIsHonestZero() {
        assertEquals(0, percentOf(0, 0))
        assertEquals(0, percentOf(0, PakarContent.totalSections))
        assertEquals(100, percentOf(PakarContent.totalSections, PakarContent.totalSections))
        assertTrue(parseProgress(JSONArray("[]")).isEmpty())
        assertTrue(parseQuizAttempts(JSONArray("[]")).isEmpty())
        // Modul tanpa progress sama sekali belum punya waktu selesai.
        assertNull(moduleCompletedAt(PakarContent.modules.first(), emptyList()))
    }
}
