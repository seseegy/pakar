package id.snr.pakar.ui.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import id.snr.pakar.R

/** Google Sign-In native memakai Credential Manager (butuh Play Services di HP). */
object GoogleAuthHelper {

    class Dibatalkan : Exception("Masuk dengan Google dibatalkan.")

    suspend fun idToken(activity: Activity): Result<String> = runCatching {
        val clientId = activity.getString(R.string.google_web_client_id)
        val opsi = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
        val permintaan = GetCredentialRequest.Builder()
            .addCredentialOption(opsi)
            .build()
        val kredensial = CredentialManager.create(activity)
            .getCredential(activity, permintaan)
            .credential
        if (kredensial is CustomCredential && kredensial.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
            GoogleIdTokenCredential.createFrom(kredensial.data).idToken
        } else {
            error("Tipe kredensial Google tidak dikenali.")
        }
    }.recoverCatching { e ->
        if (e is GetCredentialCancellationException) throw Dibatalkan()
        if (e is NoCredentialException) {
            throw Exception("Tidak ada akun Google yang bisa dipakai di perangkat ini.")
        }
        throw e
    }
}

/** Mencari Activity dari Context Compose (yang biasanya dibungkus ContextWrapper). */
fun Context.cariActivity(): Activity? {
    var c: Context = this
    while (c is ContextWrapper) {
        if (c is Activity) return c
        c = c.baseContext
    }
    return null
}
