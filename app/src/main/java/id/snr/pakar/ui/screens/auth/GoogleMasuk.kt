package id.snr.pakar.ui.screens.auth

import android.content.Context
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import id.snr.pakar.BuildConfig
import id.snr.pakar.ui.components.tekanPegas
import id.snr.pakar.ui.theme.AbuHangat
import id.snr.pakar.ui.theme.CokelatTua
import id.snr.pakar.ui.theme.PAKARDimens
import id.snr.pakar.ui.theme.PAKARShape
import id.snr.pakar.ui.theme.Putih

/** Hasil memilih akun Google di HP (revisi R4). */
sealed interface HasilPilihGoogle {
    data class Berhasil(val idToken: String, val nama: String?) : HasilPilihGoogle

    /** Pengguna menutup pilihan akun; bukan galat, tidak ditampilkan. */
    data object Dibatalkan : HasilPilihGoogle
    data class Gagal(val pesan: String) : HasilPilihGoogle
}

/**
 * Membuka pilihan akun Google lewat Credential Manager dan mengambil ID token.
 * ID token ditukar ke Supabase oleh AuthRepository; token tidak disimpan di HP.
 * Web Client ID dibaca dari konfigurasi build, tidak ditulis di repo.
 */
suspend fun pilihAkunGoogle(context: Context): HasilPilihGoogle {
    val webClientId = BuildConfig.GOOGLE_WEB_CLIENT_ID
    if (webClientId.isBlank()) {
        return HasilPilihGoogle.Gagal(
            "Masuk dengan Google belum dikonfigurasi di aplikasi ini. Masuk dengan email, ya.",
        )
    }
    val pilihan = GetSignInWithGoogleOption.Builder(webClientId).build()
    val permintaan = GetCredentialRequest.Builder().addCredentialOption(pilihan).build()
    return try {
        val hasil = CredentialManager.create(context).getCredential(context, permintaan)
        val kredensial = hasil.credential
        if (kredensial is CustomCredential &&
            kredensial.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            val google = GoogleIdTokenCredential.createFrom(kredensial.data)
            HasilPilihGoogle.Berhasil(google.idToken, google.displayName)
        } else {
            HasilPilihGoogle.Gagal("Akun Google tidak terbaca. Coba lagi, atau masuk dengan email.")
        }
    } catch (e: GetCredentialCancellationException) {
        HasilPilihGoogle.Dibatalkan
    } catch (e: NoCredentialException) {
        HasilPilihGoogle.Gagal(
            "Tidak ada akun Google di HP ini. Tambahkan akun Google di Pengaturan, atau masuk dengan email.",
        )
    } catch (e: GetCredentialException) {
        HasilPilihGoogle.Gagal("Masuk dengan Google gagal. Coba lagi, atau masuk dengan email.")
    }
}

/** Tombol putih "Masuk/Daftar dengan Google" dengan logo G empat warna. */
@Composable
fun TombolGoogle(
    teks: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    memuat: Boolean = false,
) {
    val interaksi = remember { MutableInteractionSource() }
    val aktif = enabled && !memuat
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = PAKARDimens.TinggiTombol)
            .tekanPegas(interaksi)
            .clip(PAKARShape.Tombol)
            .background(if (enabled) Putih else Putih.copy(alpha = 0.55f))
            .border(1.dp, AbuHangat.copy(alpha = 0.45f), PAKARShape.Tombol)
            .clickable(
                interactionSource = interaksi,
                indication = ripple(color = AbuHangat),
                enabled = aktif,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 24.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (memuat) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                color = CokelatTua,
                strokeWidth = 2.5.dp,
            )
        } else {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LogoGoogle(Modifier.size(22.dp))
                Text(
                    text = teks,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (enabled) CokelatTua else AbuHangat,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

/** Huruf G empat warna Google, digambar sebagai busur dan palang. */
@Composable
private fun LogoGoogle(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val tebal = size.minDimension * 0.24f
        val kotak = Size(size.width - tebal, size.height - tebal)
        val kiriAtas = Offset(tebal / 2, tebal / 2)
        fun busur(warna: Color, mulai: Float, sapu: Float) = drawArc(
            color = warna,
            startAngle = mulai,
            sweepAngle = sapu,
            useCenter = false,
            topLeft = kiriAtas,
            size = kotak,
            style = Stroke(width = tebal, cap = StrokeCap.Butt),
        )
        busur(Color(0xFFEA4335), 180f, 95f) // merah, atas
        busur(Color(0xFFFBBC05), 95f, 85f) // kuning, kiri bawah
        busur(Color(0xFF34A853), 20f, 75f) // hijau, bawah
        busur(Color(0xFF4285F4), -45f, 65f) // biru, kanan atas
        // Palang biru ke tengah.
        drawLine(
            color = Color(0xFF4285F4),
            start = Offset(size.width * 0.52f, size.height * 0.52f),
            end = Offset(size.width - tebal / 2, size.height * 0.52f),
            strokeWidth = tebal,
        )
    }
}
