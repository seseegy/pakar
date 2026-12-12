package id.ac.umpku.pakar.data.remote

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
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

/** Enkripsi AES-GCM; format simpan `v1:ivHex:cipherHex`. Murni JVM
 *  (tanpa android.util.Base64) supaya teruji unit tanpa Robolectric. */
fun encryptToken(key: SecretKey, plain: String): String {
    val cipher = Cipher.getInstance("AES/GCM/NoPadding")
    cipher.init(Cipher.ENCRYPT_MODE, key)
    val iv = cipher.iv
    val encrypted = cipher.doFinal(plain.toByteArray(Charsets.UTF_8))
    return "v1:" + iv.toHex() + ":" + encrypted.toHex()
}

/** Buka hasil [encryptToken]; melempar bila format/tag tidak sah. Murni. */
fun decryptToken(key: SecretKey, stored: String): String {
    val parts = stored.split(":")
    require(parts.size == 3 && parts[0] == "v1") { "format token tidak dikenal" }
    val iv = parts[1].fromHex()
    val encrypted = parts[2].fromHex()
    val cipher = Cipher.getInstance("AES/GCM/NoPadding")
    cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, iv))
    return String(cipher.doFinal(encrypted), Charsets.UTF_8)
}

private fun ByteArray.toHex(): String =
    joinToString("") { "%02x".format(it) }

private fun String.fromHex(): ByteArray {
    require(length % 2 == 0) { "hex tidak genap" }
    return ByteArray(length / 2) { i ->
        substring(i * 2, i * 2 + 2).toInt(16).toByte()
    }
}
