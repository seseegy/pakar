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

    /** Hasil masuk Google: profil lengkap, atau pasien baru yang wajib menyetujui dulu. */
    sealed interface HasilMasukGoogle {
        data class Lengkap(val profil: Profile) : HasilMasukGoogle
        data class PerluPersetujuan(val namaDariGoogle: String?) : HasilMasukGoogle
    }

    /**
     * Masuk dengan ID token Google (revisi R4). Profil yang sudah ada dipakai apa
     * adanya, jadi email yang sama dengan akun email+kata sandi tidak menjadi dua
     * pasien selama server menautkan identitasnya ke pengguna yang sama. Pasien
     * Google baru TIDAK dibuatkan profil sebelum menyetujui penggunaan data:
     * [sudahSetuju] hanya benar bila kotak persetujuan di layar Daftar sudah
     * dicentang; dari layar Masuk hasilnya [HasilMasukGoogle.PerluPersetujuan].
     * Peran admin tidak bisa didapat dari Login Google.
     */
    suspend fun masukGoogle(
        idToken: String,
        namaDariGoogle: String? = null,
        sudahSetuju: Boolean = false,
    ): Result<HasilMasukGoogle> = jalankan {
        val sesiAuth = try {
            authApi.masukGoogle(idToken)
        } catch (e: ApiException) {
            // Galat token Google bukan galat email/kata sandi; jangan diterjemahkan keliru.
            if (e.status in 400..499) {
                throw GalatAkun.Ditolak("Masuk dengan Google gagal. Coba lagi, atau masuk dengan email.")
            }
            throw e
        }
        val sesiBaru = sesiDari(sesiAuth)
        penyimpanan.simpan(sesiBaru)
        val ada = restApi.ambilProfil(sesiBaru.accessToken, sesiBaru.userId)
        if (ada != null) {
            if (Peran.dari(ada.role) == Peran.ADMIN) {
                penyimpanan.hapus()
                throw GalatAkun.Ditolak("Akun admin masuk dengan email dan kata sandi.")
            }
            return@jalankan HasilMasukGoogle.Lengkap(simpanProfil(sesiBaru, ada))
        }
        val nama = namaDariGoogle?.trim()?.takeIf { it.isNotEmpty() }
            ?: metadataTerakhir?.nama?.trim()?.takeIf { it.isNotEmpty() }
        if (!sudahSetuju) {
            // Nama Google disimpan di sesi agar layar persetujuan bisa mengisinya,
            // termasuk setelah aplikasi ditutup dan dibuka lagi (Splash).
            penyimpanan.simpan(sesiBaru.copy(fullName = nama, authProvider = "google"))
            return@jalankan HasilMasukGoogle.PerluPersetujuan(nama)
        }
        val profil = buatProfilGoogle(sesiBaru, nama ?: throw GalatAkun.ProfilTidakLengkap())
        HasilMasukGoogle.Lengkap(simpanProfil(sesiBaru, profil))
    }

    /**
     * Membuat profil pasien Google setelah persetujuan dicentang di layar
     * persetujuan (revisi R4). Idempoten: profil yang sudah ada dikembalikan.
     */
    suspend fun selesaikanPersetujuanGoogle(namaLengkap: String): Result<Profile> = jalankan {
        val nama = namaLengkap.trim()
        val s = penyimpanan.ambil() ?: throw GalatAkun.SesiBerakhir()
        val profil = denganToken { token ->
            val sesi = s.copy(accessToken = token)
            restApi.ambilProfil(token, s.userId) ?: buatProfilGoogle(sesi, nama)
        }
        if (Peran.dari(profil.role) == Peran.ADMIN) {
            penyimpanan.hapus()
            throw GalatAkun.Ditolak("Akun admin masuk dengan email dan kata sandi.")
        }
        simpanProfil(s, profil)
    }

    private suspend fun buatProfilGoogle(s: Sesi, nama: String): ProfileDto {
        val dto = ProfileInsertDto(
            id = s.userId,
            fullName = nama,
            consentGivenAt = Formatters.isoUtc(jamMillis()),
            authProvider = "google",
        )
        return runCatching { restApi.buatProfil(s.accessToken, dto) }.getOrElse { e ->
            if (e is ApiException && e.status == 409) {
                restApi.ambilProfil(s.accessToken, s.userId) ?: throw e
            } else {
                throw e
            }
        }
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
    }.onFailure { if (it is GalatAkun.SesiBerakhir || it is GalatAkun.ProfilTidakLengkap) penyimpanan.hapus() }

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
            baru.copy(fullName = lama.fullName, peran = lama.peran, onboardingCompleted = lama.onboardingCompleted, authProvider = lama.authProvider),
        )
        authApi.gantiKataSandi(baru.accessToken, kataSandiBaru)
    }

    /** Id pengguna yang sedang masuk, atau galat bila belum masuk. */
    internal suspend fun idPengguna(): String = penyimpanan.ambil()?.userId ?: throw GalatAkun.SesiBerakhir()

    /** Menjalankan [blok] dan membungkus galat menjadi [GalatAkun] (dipakai repository lain). */
    internal suspend fun <T> jalankanAman(blok: suspend () -> T): Result<T> = jalankan(blok)

    /**
     * Menyimpan kata sandi baru memakai token tautan pemulihan email (revisi R4),
     * lalu menghapus sesi lokal agar pengguna masuk ulang dengan kata sandi baru
     * dan sesi akun lain di HP yang sama tidak tertukar.
     */
    suspend fun simpanKataSandiBaru(accessToken: String, kataSandiBaru: String): Result<Unit> = jalankan {
        authApi.gantiKataSandi(accessToken, kataSandiBaru)
        penyimpanan.hapus()
    }

    /** Mengirim tautan pemulihan kata sandi ke email. */
    suspend fun pulihkanKataSandi(email: String): Result<Unit> = jalankan {
        authApi.pulihkan(email.trim())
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
            authProvider = terkini.authProvider,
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
        val meta = metadataTerakhir
        // Akun Google baru (atau sesi setelah aplikasi dibuka lagi) belum punya
        // persetujuan: arahkan ke layar persetujuan, sesi jangan dihapus.
        if (meta == null || meta.userId != s.userId || meta.waktuSetuju.isNullOrBlank()) {
            throw GalatAkun.PerluPersetujuan()
        }
        if (meta.nama.isNullOrBlank()) throw GalatAkun.ProfilTidakLengkap()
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
            nama = (meta?.get("full_name") as? JsonPrimitive)?.contentOrNull
                ?: (meta?.get("name") as? JsonPrimitive)?.contentOrNull,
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
            authProvider = dto.authProvider,
        )
        val terkini = penyimpanan.ambil() ?: s
        penyimpanan.simpan(
            terkini.copy(
                fullName = profil.fullName,
                peran = profil.peran,
                onboardingCompleted = profil.onboardingCompleted,
                authProvider = profil.authProvider,
            ),
        )
        return profil
    }

    private fun detikSekarang(): Long = jamMillis() / 1000

    private suspend fun <T> jalankan(blok: suspend () -> T): Result<T> {
        if (!terkonfigurasi) return Result.failure(GalatAkun.BelumDikonfigurasi())
        return try {
            Result.success(blok())
        } catch (e: Throwable) {
            Result.failure(GalatAkun.dari(e))
        }
    }
}
