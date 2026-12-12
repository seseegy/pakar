package id.snr.pakar.data.repository

import id.snr.pakar.data.model.Peran
import id.snr.pakar.data.model.Profile
import id.snr.pakar.data.remote.ApiException
import id.snr.pakar.data.remote.AuthApi
import id.snr.pakar.data.remote.AuthSessionDto
import id.snr.pakar.data.remote.ProfileDto
import id.snr.pakar.data.remote.ProfileInsertDto
import id.snr.pakar.data.remote.RestApi
import id.snr.pakar.data.remote.SignUpMetadata
import id.snr.pakar.data.remote.SignUpRequest
import id.snr.pakar.data.session.PenyimpananSesi
import id.snr.pakar.data.session.Sesi
import id.snr.pakar.util.Formatters
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

/**
 * Akun PAKAR (plan.md 2.4 dan 3.3): daftar, masuk, keluar, lupa kata sandi, dan
 * pembuatan baris profil. Semua galat dikembalikan sebagai [GalatAkun] di dalam [Result].
 *
 * [jamMillis] dapat diganti di unit test.
 */
/** Hasil masuk Google: profil siap, atau akun baru yang masih perlu persetujuan data. */
sealed interface HasilGoogle {
    data class ProfilSiap(val profil: Profile) : HasilGoogle
    data class PerluPersetujuan(val nama: String?, val email: String?) : HasilGoogle
}

class AuthRepository(
    private val authApi: AuthApi,
    private val restApi: RestApi,
    private val penyimpanan: PenyimpananSesi,
    private val terkonfigurasi: Boolean = true,
    private val jamMillis: () -> Long = System::currentTimeMillis,
) {
    private val kunciSegar = Mutex()

    val sesi: Flow<Sesi?> = penyimpanan.sesi

    /**
     * Mendaftar akun pasien, lalu membuat baris profil dengan waktu persetujuan
     * (consent_given_at). Pendaftaran hanya dipanggil setelah kotak persetujuan dicentang.
     */
    suspend fun daftar(namaLengkap: String, email: String, kataSandi: String): Result<Profile> = jalankan {
        val nama = namaLengkap.trim()
        val surel = email.trim()
        val waktuSetuju = Formatters.isoUtc(jamMillis())
        val hasil = authApi.daftar(
            SignUpRequest(surel, kataSandi, SignUpMetadata(fullName = nama, consentGivenAt = waktuSetuju)),
        )
        // Konfirmasi email dimatikan di project, jadi /signup langsung memberi sesi.
        // Bila suatu saat dinyalakan, coba masuk; server akan menolak dengan pesan yang jelas.
        val sesiAuth = if (hasil.accessToken != null) hasil else authApi.masuk(surel, kataSandi)
        val sesiBaru = sesiDari(sesiAuth)
        penyimpanan.simpan(sesiBaru)

        val profil = runCatching {
            restApi.buatProfil(sesiBaru.accessToken, ProfileInsertDto(sesiBaru.userId, nama, waktuSetuju))
        }.getOrElse { e ->
            // 409: baris sudah ada (misalnya pendaftaran sebelumnya terputus setelah langkah ini).
            if (e is ApiException && e.status == 409) {
                restApi.ambilProfil(sesiBaru.accessToken, sesiBaru.userId) ?: throw e
            } else {
                throw e
            }
        }
        simpanProfil(sesiBaru, profil)
    }

    /** Masuk dengan email dan kata sandi, lalu membaca profil dan peran. */
    suspend fun masuk(email: String, kataSandi: String): Result<Profile> = jalankan {
        val sesiBaru = sesiDari(authApi.masuk(email.trim(), kataSandi))
        penyimpanan.simpan(sesiBaru)
        val profil = ambilAtauLengkapiProfil(sesiBaru)
        simpanProfil(sesiBaru, profil)
    }

    /**
     * Memuat profil untuk sesi yang tersimpan (dipakai Splash). Token disegarkan bila perlu.
     * Bila sesi tidak berlaku lagi, sesi dihapus dan hasilnya [GalatAkun.SesiBerakhir].
     */
    suspend fun muatProfil(): Result<Profile> = jalankan {
        val profil = denganToken { token ->
            val s = penyimpanan.ambil() ?: throw GalatAkun.SesiBerakhir()
            ambilAtauLengkapiProfil(s.copy(accessToken = token))
        }
        val s = penyimpanan.ambil() ?: throw GalatAkun.SesiBerakhir()
        simpanProfil(s, profil)
    }.onFailure { if (it is GalatAkun.SesiBerakhir) penyimpanan.hapus() }

    /**
     * Masuk dengan ID token Google. Bila akun belum punya baris profil, sesi tetap disimpan
     * dan hasilnya [HasilGoogle.PerluPersetujuan]; layar persetujuan yang akan membuat profil.
     */
    suspend fun masukGoogle(idToken: String): Result<HasilGoogle> = jalankan {
        val sesiBaru = sesiDari(authApi.masukGoogle(idToken))
        penyimpanan.simpan(sesiBaru)
        // Cegah dua akun/pasien dengan email yang sama. Supabase biasanya menggabungkan
        // otomatis; kalau tidak, jangan buat profil baru untuk akun Google tersebut.
        val email = sesiBaru.email
        if (email != null && restApi.emailSudahDipakai(sesiBaru.accessToken, email)) {
            runCatching { authApi.keluar(sesiBaru.accessToken) }
            penyimpanan.hapus()
            throw GalatAkun.Ditolak("Email ini sudah terdaftar. Masuk dengan email dan kata sandi.")
        }
        val profil = restApi.ambilProfil(sesiBaru.accessToken, sesiBaru.userId)
        if (profil == null) {
            val meta = metadataTerakhir
            // Simpan nama Google di sesi agar layar persetujuan tetap terisi bila
            // aplikasi ditutup sistem sebelum profil dibuat.
            if (!meta?.nama.isNullOrBlank()) {
                penyimpanan.simpan(sesiBaru.copy(fullName = meta?.nama))
            }
            HasilGoogle.PerluPersetujuan(nama = meta?.nama, email = sesiBaru.email)
        } else {
            HasilGoogle.ProfilSiap(simpanProfil(sesiBaru, profil))
        }
    }

    /**
     * Melengkapi profil akun Google setelah pasien menyetujui penggunaan data. Waktu
     * persetujuan dicatat di consent_given_at; panduan tetap diminta sekali setelahnya.
     */
    suspend fun lengkapiProfilGoogle(namaLengkap: String): Result<Profile> = jalankan {
        val nama = namaLengkap.trim()
        val s = penyimpanan.ambil() ?: throw GalatAkun.SesiBerakhir()
        val waktuSetuju = Formatters.isoUtc(jamMillis())
        val profil = runCatching {
            restApi.buatProfil(s.accessToken, ProfileInsertDto(s.userId, nama, waktuSetuju))
        }.getOrElse { e ->
            if (e is ApiException && e.status == 409) {
                restApi.ambilProfil(s.accessToken, s.userId) ?: throw e
            } else {
                throw e
            }
        }
        simpanProfil(s, profil)
    }

    /** Menandai panduan sudah dilihat agar tidak tampil lagi (profiles.onboarding_completed). */
    suspend fun selesaikanPanduan(): Result<Unit> = jalankan {
        denganToken { token ->
            val s = penyimpanan.ambil() ?: throw GalatAkun.SesiBerakhir()
            restApi.tandaiPanduanSelesai(token, s.userId)
        }
        penyimpanan.ambil()?.let { penyimpanan.simpan(it.copy(onboardingCompleted = true)) }
    }

    /**
     * Mengubah nama lengkap sendiri (profiles.full_name). Nama di sesi ikut diperbarui
     * sehingga Beranda, Profil, dan PDF langsung memakai nama baru.
     */
    suspend fun ubahNama(namaBaru: String): Result<String> = jalankan {
        val nama = namaBaru.trim()
        val dto = denganToken { token ->
            val s = penyimpanan.ambil() ?: throw GalatAkun.SesiBerakhir()
            restApi.ubahNama(token, s.userId, nama)
        } ?: throw GalatAkun.Server() // Tidak ada baris yang berubah: profil tidak ditemukan.
        penyimpanan.ambil()?.let { penyimpanan.simpan(it.copy(fullName = dto.fullName)) }
        dto.fullName
    }

    /**
     * Mengganti kata sandi. Kata sandi saat ini diperiksa dulu dengan masuk ulang, agar
     * orang lain yang memegang HP yang sudah masuk tidak bisa menggantinya. Sesi baru dari
     * pemeriksaan itu disimpan, lalu kata sandi baru dikirim ke PUT /auth/v1/user.
     */
    suspend fun gantiKataSandi(kataSandiLama: String, kataSandiBaru: String): Result<Unit> = jalankan {
        val lama = penyimpanan.ambil() ?: throw GalatAkun.SesiBerakhir()
        val email = lama.email ?: throw GalatAkun.SesiBerakhir()
        val baru = try {
            sesiDari(authApi.masuk(email, kataSandiLama))
        } catch (e: ApiException) {
            if (e.kode == "invalid_credentials" || e.kode == "invalid_grant") {
                throw GalatAkun.Ditolak("Kata sandi saat ini salah.")
            }
            throw e
        }
        if (baru.userId != lama.userId) throw GalatAkun.SesiBerakhir()
        penyimpanan.simpan(
            baru.copy(fullName = lama.fullName, peran = lama.peran, onboardingCompleted = lama.onboardingCompleted),
        )
        authApi.gantiKataSandi(baru.accessToken, kataSandiBaru)
    }

    /** Id pengguna yang sedang masuk, atau galat bila belum masuk. */
    internal suspend fun idPengguna(): String = penyimpanan.ambil()?.userId ?: throw GalatAkun.SesiBerakhir()

    /** Menjalankan [blok] dan membungkus galat menjadi [GalatAkun] (dipakai repository lain). */
    internal suspend fun <T> jalankanAman(blok: suspend () -> T): Result<T> = jalankan(blok)

    /** Mengirim tautan pemulihan kata sandi ke email; tautan kembali ke aplikasi lewat deep link. */
    suspend fun pulihkanKataSandi(email: String): Result<Unit> = jalankan {
        authApi.pulihkan(email.trim(), REDIRECT_PEMULIHAN)
    }

    /** Mengganti kata sandi dari tautan pemulihan (tanpa sesi tersimpan). */
    suspend fun resetKataSandi(accessToken: String, kataSandiBaru: String): Result<Unit> = jalankan {
        authApi.gantiKataSandiDenganToken(accessToken, kataSandiBaru)
    }

    /**
     * Keluar: mengakhiri sesi di server bila bisa, lalu selalu menghapus sesi di HP.
     * Data penelitian di server tidak terhapus.
     */
    suspend fun keluar() {
        val s = penyimpanan.ambil()
        if (s != null && terkonfigurasi) runCatching { authApi.keluar(s.accessToken) }
        penyimpanan.hapus()
    }

    /**
     * Menjalankan [blok] dengan access token yang berlaku. Token disegarkan bila akan
     * kedaluwarsa dalam 60 detik, atau sekali bila server menjawab 401.
     */
    suspend fun <T> denganToken(blok: suspend (String) -> T): T {
        var s = penyimpanan.ambil() ?: throw GalatAkun.SesiBerakhir()
        if (s.expiresAt - detikSekarang() < 60) s = segarkan(s)
        return try {
            blok(s.accessToken)
        } catch (e: ApiException) {
            if (e.status != 401) throw e
            blok(segarkan(s).accessToken)
        }
    }

    // ------------------------------------------------------------------

    private suspend fun segarkan(lama: Sesi): Sesi = kunciSegar.withLock {
        // Mungkin sudah disegarkan oleh pemanggil lain saat menunggu kunci.
        val terkini = penyimpanan.ambil() ?: throw GalatAkun.SesiBerakhir()
        if (terkini.accessToken != lama.accessToken) return terkini
        val baru = try {
            sesiDari(authApi.segarkan(terkini.refreshToken))
        } catch (e: ApiException) {
            if (e.status in 400..499) throw GalatAkun.SesiBerakhir() else throw e
        }
        val gabung = baru.copy(
            fullName = terkini.fullName,
            peran = terkini.peran,
            onboardingCompleted = terkini.onboardingCompleted,
        )
        penyimpanan.simpan(gabung)
        gabung
    }

    /**
     * Membaca profil. Bila belum ada (misalnya aplikasi tertutup tepat setelah /signup),
     * profil dibuat dari user_metadata yang dikirim saat daftar, termasuk waktu persetujuan.
     */
    private suspend fun ambilAtauLengkapiProfil(s: Sesi): ProfileDto {
        restApi.ambilProfil(s.accessToken, s.userId)?.let { return it }
        val meta = metadataTerakhir ?: throw GalatAkun.ProfilTidakLengkap()
        if (meta.userId != s.userId || meta.nama.isNullOrBlank() || meta.waktuSetuju.isNullOrBlank()) {
            throw GalatAkun.ProfilTidakLengkap()
        }
        return restApi.buatProfil(s.accessToken, ProfileInsertDto(s.userId, meta.nama, meta.waktuSetuju))
    }

    private data class Metadata(val userId: String, val nama: String?, val waktuSetuju: String?)

    /** user_metadata dari jawaban auth terakhir; tidak disimpan ke disk. */
    private var metadataTerakhir: Metadata? = null

    private fun sesiDari(dto: AuthSessionDto): Sesi {
        val access = dto.accessToken ?: throw GalatAkun.Server()
        val refresh = dto.refreshToken ?: throw GalatAkun.Server()
        val user = dto.user ?: throw GalatAkun.Server()
        val meta = user.userMetadata
        metadataTerakhir = Metadata(
            userId = user.id,
            nama = (meta?.get("full_name") as? JsonPrimitive)?.contentOrNull,
            waktuSetuju = (meta?.get("consent_given_at") as? JsonPrimitive)?.contentOrNull,
        )
        val kedaluwarsa = dto.expiresAt ?: (detikSekarang() + (dto.expiresIn ?: 3600L))
        return Sesi(
            accessToken = access,
            refreshToken = refresh,
            expiresAt = kedaluwarsa,
            userId = user.id,
            email = user.email,
        )
    }

    private suspend fun simpanProfil(s: Sesi, dto: ProfileDto): Profile {
        val profil = Profile(
            id = dto.id,
            fullName = dto.fullName,
            peran = Peran.dari(dto.role),
            onboardingCompleted = dto.onboardingCompleted,
            consentGivenAt = dto.consentGivenAt,
        )
        val terkini = penyimpanan.ambil() ?: s
        penyimpanan.simpan(
            terkini.copy(
                fullName = profil.fullName,
                peran = profil.peran,
                onboardingCompleted = profil.onboardingCompleted,
            ),
        )
        return profil
    }

    private fun detikSekarang(): Long = jamMillis() / 1000

    companion object {
        /** Harus sama dengan site_url/redirect yang diizinkan di Supabase Auth. */
        const val REDIRECT_PEMULIHAN = "pakar://auth-callback"
    }

    private suspend fun <T> jalankan(blok: suspend () -> T): Result<T> {
        if (!terkonfigurasi) return Result.failure(GalatAkun.BelumDikonfigurasi())
        return try {
            Result.success(blok())
        } catch (e: Throwable) {
            Result.failure(GalatAkun.dari(e))
        }
    }
}
