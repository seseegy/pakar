package id.ac.umpku.pakar

import id.ac.umpku.pakar.core.util.Validation
import id.ac.umpku.pakar.data.remote.AppConfig
import id.ac.umpku.pakar.data.remote.AuthDeepLink
import id.ac.umpku.pakar.data.remote.needsAppUpdate
import id.ac.umpku.pakar.data.remote.friendlyAuthError
import id.ac.umpku.pakar.data.remote.decryptToken
import id.ac.umpku.pakar.data.remote.encryptToken
import id.ac.umpku.pakar.data.remote.parseAuthDeepLink
import id.ac.umpku.pakar.data.remote.parseProfile
import id.ac.umpku.pakar.data.remote.parseSession
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthTest {
    @Test
    fun validation() {
        assertNull(Validation.nameError("Siti Aminah"))
        assertNotNull(Validation.nameError("  "))
        assertNotNull(Validation.nameError("Ab"))
        assertNull(Validation.emailError("pasien@example.com"))
        assertNotNull(Validation.emailError("pasien@"))
        assertNotNull(Validation.emailError(""))
        assertNull(Validation.passwordError("rahasia123"))
        assertNotNull(Validation.passwordError("pendek"))
        assertNull(Validation.confirmPasswordError("rahasia123", "rahasia123"))
        assertNotNull(Validation.confirmPasswordError("rahasia123", "beda12345"))
    }

    @Test
    fun passwordStrength() {
        assertEquals(0, Validation.passwordStrength(""))
        assertTrue(Validation.passwordStrength("abcdefgh") >= 1)
        assertEquals(4, Validation.passwordStrength("Abcdefgh1234!"))
    }

    @Test
    fun friendlyErrorsDoNotLeakServerText() {
        assertTrue(friendlyAuthError("invalid_credentials", 400).contains("salah"))
        assertTrue(friendlyAuthError("email_not_confirmed", 400).contains("verifikasi"))
        assertTrue(friendlyAuthError("user_already_exists", 422).contains("terdaftar"))
        assertTrue(friendlyAuthError(null, 500).contains("Server"))
        assertTrue(friendlyAuthError("kode_asing", 400).isNotEmpty())
    }

    @Test
    fun parseSessionAndProfile() {
        val session = parseSession(
            JSONObject(
                """{"access_token":"a","refresh_token":"r","user":{"id":"u1","email":"p@e.com"}}""",
            ),
        )
        assertNotNull(session)
        assertEquals("u1", session!!.userId)
        assertNull(parseSession(JSONObject("""{"user":{"id":"u1"}}""")))

        val profile = parseProfile(
            JSONObject(
                """{"id":"u1","full_name":"Siti","role":"patient",""" +
                    """"onboarding_completed":false,"consent_at":"2026-12-12T00:00:00Z"}""",
            ),
        )
        assertEquals("Siti", profile.fullName)
        assertEquals(false, profile.onboardingCompleted)
        assertNotNull(profile.consentAt)
    }

    @Test
    fun parseAuthDeepLinks() {
        val recovery = parseAuthDeepLink(
            "pakar://reset-password#access_token=tok123&refresh_token=r" +
                "&expires_in=3600&type=recovery",
        )
        assertEquals(AuthDeepLink.Recovery("tok123"), recovery)
        assertEquals(
            AuthDeepLink.EmailConfirmed,
            parseAuthDeepLink(
                "pakar://auth-callback#access_token=t&type=signup",
            ),
        )
        assertEquals(
            AuthDeepLink.Invalid,
            parseAuthDeepLink(
                "pakar://reset-password#error=access_denied" +
                    "&error_code=otp_expired",
            ),
        )
        assertEquals(
            AuthDeepLink.Invalid,
            parseAuthDeepLink("pakar://reset-password#type=recovery"),
        )
        assertEquals(
            AuthDeepLink.Invalid,
            parseAuthDeepLink("pakar://reset-password"),
        )
    }

    @Test
    fun tokenEncryptionRoundTrip() {
        val key = javax.crypto.KeyGenerator.getInstance("AES")
            .apply { init(256) }.generateKey()
        val stored = encryptToken(key, "refresh-token-rahasia")
        assertTrue(stored.startsWith("v1:"))
        assertTrue(!stored.contains("refresh-token-rahasia"))
        assertEquals("refresh-token-rahasia", decryptToken(key, stored))
        // IV acak: enkripsi yang sama tidak menghasilkan teks yang sama.
        assertTrue(stored != encryptToken(key, "refresh-token-rahasia"))
        // Ciphertext diubah harus ditolak tag GCM.
        val tampered = stored.dropLast(2) +
            if (stored.endsWith("AA")) "BB" else "AA"
        assertTrue(runCatching { decryptToken(key, tampered) }.isFailure)
    }

    @Test
    fun appUpdateCheck() {
        assertTrue(!needsAppUpdate(1, null))
        assertTrue(!needsAppUpdate(1, AppConfig(1, "1.0.0", null)))
        assertTrue(needsAppUpdate(1, AppConfig(2, "1.1.0", null)))
        assertTrue(!needsAppUpdate(3, AppConfig(2, "1.1.0", null)))
    }
}
