package id.ac.umpku.pakar.data.remote

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Penyimpanan refresh token terenkripsi Android Keystore (P1 Fase A3).
 *
 * Kunci AES-256-GCM dibuat dan tinggal di Keystore perangkat; yang
 * tertulis di SharedPreferences hanya IV + ciphertext. Token lama
 * versi teks biasa dibaca sekali lalu ditulis ulang terenkripsi dan
 * teks biasanya dihapus. Bila Keystore gagal, token tidak disimpan
 * sama sekali (pasien masuk lagi) daripada jatuh ke teks biasa.
 */
class SessionTokenStore(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences("pakar_session", Context.MODE_PRIVATE)

    fun save(refreshToken: String, email: String) {
        val encrypted = runCatching {
            encryptToken(keystoreKey(), refreshToken)
        }.getOrNull()
        prefs.edit().apply {
            remove(KEY_REFRESH_PLAIN)
            if (encrypted != null) {
                putString(KEY_REFRESH_ENCRYPTED, encrypted)
            } else {
                remove(KEY_REFRESH_ENCRYPTED)
            }
            putString(KEY_EMAIL, email)
        }.apply()
    }

    /** Token tersimpan; null bila belum ada atau tidak bisa dibuka. */
    fun load(): String? {
        prefs.getString(KEY_REFRESH_ENCRYPTED, null)?.let { stored ->
            val plain = runCatching {
                decryptToken(keystoreKey(), stored)
            }.getOrNull()
            if (plain != null) return plain
            // Ciphertext rusak/kunci berganti: buang, pasien masuk lagi.
            clear()
            return null
        }
        // Migrasi sekali dari penyimpanan lama teks biasa.
        val legacy = prefs.getString(KEY_REFRESH_PLAIN, null) ?: return null
        save(legacy, prefs.getString(KEY_EMAIL, "").orEmpty())
        return legacy
    }

    fun clear() {
        prefs.edit().clear().apply()
    }

    private fun keystoreKey(): SecretKey {
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (keyStore.getEntry(KEY_ALIAS, null) as? KeyStore.SecretKeyEntry)
            ?.let { return it.secretKey }
        val generator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore",
        )
        generator.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build(),
        )
        return generator.generateKey()
    }

    private companion object {
        const val KEY_ALIAS = "pakar_session_key"
        const val KEY_REFRESH_ENCRYPTED = "refresh_token_encrypted"
        const val KEY_REFRESH_PLAIN = "refresh_token"
        const val KEY_EMAIL = "email"
    }
}

/** Enkripsi AES-GCM; format simpan `v1:ivBase64:cipherBase64`. Murni. */
fun encryptToken(key: SecretKey, plain: String): String {
    val cipher = Cipher.getInstance("AES/GCM/NoPadding")
    cipher.init(Cipher.ENCRYPT_MODE, key)
    val iv = cipher.iv
    val encrypted = cipher.doFinal(plain.toByteArray(Charsets.UTF_8))
    return "v1:" +
        Base64.encodeToString(iv, Base64.NO_WRAP) + ":" +
        Base64.encodeToString(encrypted, Base64.NO_WRAP)
}

/** Buka hasil [encryptToken]; melempar bila format/tag tidak sah. Murni. */
fun decryptToken(key: SecretKey, stored: String): String {
    val parts = stored.split(":")
    require(parts.size == 3 && parts[0] == "v1") { "format token tidak dikenal" }
    val iv = Base64.decode(parts[1], Base64.NO_WRAP)
    val encrypted = Base64.decode(parts[2], Base64.NO_WRAP)
    val cipher = Cipher.getInstance("AES/GCM/NoPadding")
    cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, iv))
    return String(cipher.doFinal(encrypted), Charsets.UTF_8)
}
