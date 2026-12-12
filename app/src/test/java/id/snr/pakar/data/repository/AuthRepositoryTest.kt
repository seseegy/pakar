package id.snr.pakar.data.repository

import id.snr.pakar.data.model.Peran
import id.snr.pakar.data.remote.AuthApi
import id.snr.pakar.data.remote.RestApi
import id.snr.pakar.data.remote.SupabaseConfig
import id.snr.pakar.data.remote.buatHttpClient
import id.snr.pakar.data.session.PenyimpananSesiMemori
import id.snr.pakar.data.session.Sesi
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.OutgoingContent
import io.ktor.http.headersOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

/** Uji AuthRepository tanpa server sungguhan: semua jawaban dari MockEngine. */
class AuthRepositoryTest {

    private val json = headersOf(HttpHeaders.ContentType, "application/json")
    private val permintaan = mutableListOf<Pair<String, String>>()

    private fun MockRequestHandleScope.jawab(status: HttpStatusCode, isi: String): HttpResponseData =
        respond(isi, status, json)

    private fun badan(r: HttpRequestData): String =
        (r.body as? OutgoingContent.ByteArrayContent)?.bytes()?.decodeToString().orEmpty()

    private fun repo(
        penyimpanan: PenyimpananSesiMemori = PenyimpananSesiMemori(),
        jam: Long = 1_800_000_000_000,
        handler: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData,
    ): AuthRepository {
        val engine = MockEngine { r ->
            permintaan += r.url.encodedPath + (if (r.url.encodedQuery.isNotEmpty()) "?" + r.url.encodedQuery else "") to badan(r)
            handler(r)
        }
        val http = buatHttpClient(SupabaseConfig("https://contoh.supabase.co", "kunci-anon"), engine)
        return AuthRepository(AuthApi(http), RestApi(http), penyimpanan, jamMillis = { jam })
    }

    private fun sesiJson(userId: String = "u1", nama: String? = "Siti", setuju: String? = "2027-01-15T08:00:00Z") = """
        {"access_token":"akses-1","refresh_token":"segar-1","expires_in":3600,"expires_at":1800003600,
         "user":{"id":"$userId","email":"siti@contoh.id","user_metadata":{${
        listOfNotNull(nama?.let { "\"full_name\":\"$it\"" }, setuju?.let { "\"consent_given_at\":\"$it\"" }).joinToString(",")
    }}}}
    """.trimIndent()

    private fun profilJson(role: String = "patient") =
        """[{"id":"u1","full_name":"Siti","role":"$role","onboarding_completed":false,"consent_given_at":"2027-01-15T08:00:00Z"}]"""

    @Test
    fun daftarMembuatProfilDenganWaktuPersetujuan() = runBlocking {
        val simpan = PenyimpananSesiMemori()
        val r = repo(simpan) { req ->
            when (req.url.encodedPath) {
                "/auth/v1/signup" -> jawab(HttpStatusCode.OK, sesiJson())
                "/rest/v1/profiles" -> jawab(HttpStatusCode.Created, profilJson())
                else -> error("tak terduga ${req.url}")
            }
        }
        val hasil = r.daftar("  Siti  ", "siti@contoh.id", "rahasia1")
        assertTrue(hasil.isSuccess)
        assertEquals(Peran.PASIEN, hasil.getOrThrow().peran)

        val (jalurDaftar, isiDaftar) = permintaan[0]
        assertEquals("/auth/v1/signup", jalurDaftar)
        assertTrue(isiDaftar.contains("\"full_name\":\"Siti\""))
        assertTrue(isiDaftar.contains("\"consent_given_at\":\"2027-01-15T08:00:00Z\""))

        val (_, isiProfil) = permintaan[1]
        assertTrue(isiProfil.contains("\"id\":\"u1\""))
        assertTrue(isiProfil.contains("\"consent_given_at\":\"2027-01-15T08:00:00Z\""))
        assertTrue("role tidak boleh dikirim", !isiProfil.contains("role"))

        val s = simpan.ambil()!!
        assertEquals("akses-1", s.accessToken)
        assertEquals(Peran.PASIEN, s.peran)
        assertEquals("Siti", s.fullName)
    }

    @Test
    fun masukDenganKataSandiSalahMemberiPesanJelas() = runBlocking {
        val r = repo { jawab(HttpStatusCode.BadRequest, """{"code":400,"error_code":"invalid_credentials","msg":"Invalid login credentials"}""") }
        val galat = r.masuk("siti@contoh.id", "salah").exceptionOrNull()
        assertTrue(galat is GalatAkun.Ditolak)
        assertEquals("Email atau kata sandi salah.", (galat as GalatAkun).pesan)
    }

    @Test
    fun emailSudahTerdaftar() = runBlocking {
        val r = repo { jawab(HttpStatusCode.UnprocessableEntity, """{"code":422,"error_code":"user_already_exists","msg":"User already registered"}""") }
        val galat = r.daftar("Siti", "siti@contoh.id", "rahasia1").exceptionOrNull() as GalatAkun
        assertEquals("Email ini sudah terdaftar. Silakan masuk.", galat.pesan)
    }

    @Test
    fun masukSebagaiAdminMembacaPeran() = runBlocking {
        val r = repo { req ->
            when (req.url.encodedPath) {
                "/auth/v1/token" -> jawab(HttpStatusCode.OK, sesiJson())
                else -> jawab(HttpStatusCode.OK, profilJson(role = "admin"))
            }
        }
        assertEquals(Peran.ADMIN, r.masuk("admin@contoh.id", "rahasia1").getOrThrow().peran)
        assertTrue(permintaan[0].first.endsWith("grant_type=password"))
    }

    @Test
    fun masukTanpaProfilMembuatnyaDariMetadataPendaftaran() = runBlocking {
        val r = repo { req ->
            when {
                req.url.encodedPath == "/auth/v1/token" -> jawab(HttpStatusCode.OK, sesiJson())
                req.method.value == "GET" -> jawab(HttpStatusCode.OK, "[]")
                else -> jawab(HttpStatusCode.Created, profilJson())
            }
        }
        assertTrue(r.masuk("siti@contoh.id", "rahasia1").isSuccess)
        assertTrue(permintaan.last().second.contains("\"consent_given_at\":\"2027-01-15T08:00:00Z\""))
    }

    @Test
    fun masukTanpaProfilDanTanpaPersetujuanDitolak() = runBlocking {
        val simpan = PenyimpananSesiMemori()
        val r = repo(simpan) { req ->
            when (req.url.encodedPath) {
                "/auth/v1/token" -> jawab(HttpStatusCode.OK, sesiJson(setuju = null))
                else -> jawab(HttpStatusCode.OK, "[]")
            }
        }
        assertTrue(r.masuk("siti@contoh.id", "rahasia1").exceptionOrNull() is GalatAkun.ProfilTidakLengkap)
    }

    @Test
    fun tanpaKoneksi() = runBlocking {
        val r = repo { throw IOException("tidak ada jaringan") }
        assertTrue(r.masuk("siti@contoh.id", "rahasia1").exceptionOrNull() is GalatAkun.TanpaKoneksi)
    }

    @Test
    fun tokenKedaluwarsaDisegarkanSebelumMemuatProfil() = runBlocking {
        val lama = Sesi("akses-lama", "segar-lama", expiresAt = 1_800_000_010, userId = "u1", email = null)
        val simpan = PenyimpananSesiMemori(lama)
        val r = repo(simpan) { req ->
            when (req.url.encodedPath) {
                "/auth/v1/token" -> jawab(HttpStatusCode.OK, sesiJson())
                else -> {
                    assertEquals("Bearer akses-1", req.headers[HttpHeaders.Authorization])
                    jawab(HttpStatusCode.OK, profilJson())
                }
            }
        }
        assertTrue(r.muatProfil().isSuccess)
        assertTrue(permintaan[0].first.endsWith("grant_type=refresh_token"))
        assertEquals("akses-1", simpan.ambil()!!.accessToken)
    }

    @Test
    fun refreshTokenDitolakMenghapusSesi() = runBlocking {
        val simpan = PenyimpananSesiMemori(Sesi("a", "r", expiresAt = 0, userId = "u1", email = null))
        val r = repo(simpan) { jawab(HttpStatusCode.BadRequest, """{"error_code":"refresh_token_not_found","msg":"Invalid Refresh Token"}""") }
        assertTrue(r.muatProfil().exceptionOrNull() is GalatAkun.SesiBerakhir)
        assertNull(simpan.ambil())
    }

    @Test
    fun keluarSelaluMenghapusSesiMeskiTanpaKoneksi() = runBlocking {
        val simpan = PenyimpananSesiMemori(Sesi("a", "r", expiresAt = 0, userId = "u1", email = null))
        val r = repo(simpan) { throw IOException("tidak ada jaringan") }
        r.keluar()
        assertNull(simpan.ambil())
    }


    // ---- Google dan pemulihan kata sandi ----------------------------------------------

    @Test
    fun masukGoogleTanpaProfilMemintaPersetujuan() = runBlocking {
        val simpan = PenyimpananSesiMemori()
        val r = repo(simpan) { req ->
            when (req.url.encodedPath) {
                "/auth/v1/token" -> jawab(HttpStatusCode.OK, sesiJson(nama = "Siti Google"))
                "/rest/v1/rpc/email_sudah_dipakai" -> jawab(HttpStatusCode.OK, "false")
                else -> jawab(HttpStatusCode.OK, "[]")
            }
        }
        val hasil = r.masukGoogle("token-google").getOrThrow()
        assertTrue(hasil is HasilGoogle.PerluPersetujuan)
        assertEquals("Siti Google", (hasil as HasilGoogle.PerluPersetujuan).nama)
        assertEquals("akses-1", simpan.ambil()!!.accessToken)
        val (jalur, isi) = permintaan.first()
        assertTrue(jalur.endsWith("grant_type=id_token"))
        assertTrue(isi.contains("\"id_token\":\"token-google\""))
        assertTrue(isi.contains("\"provider\":\"google\""))
    }


    @Test
    fun masukGoogleDenganEmailYangSudahDipakaiDitolak() = runBlocking {
        val simpan = PenyimpananSesiMemori()
        val r = repo(simpan) { req ->
            when (req.url.encodedPath) {
                "/auth/v1/token" -> jawab(HttpStatusCode.OK, sesiJson())
                "/rest/v1/rpc/email_sudah_dipakai" -> jawab(HttpStatusCode.OK, "true")
                "/auth/v1/logout" -> jawab(HttpStatusCode.OK, "")
                else -> jawab(HttpStatusCode.OK, "[]")
            }
        }
        val galat = r.masukGoogle("token-google").exceptionOrNull() as GalatAkun.Ditolak
        assertEquals("Email ini sudah terdaftar. Masuk dengan email dan kata sandi.", galat.pesan)
        assertNull(simpan.ambil())
    }

    @Test
    fun lengkapiProfilGoogleMencatatPersetujuan() = runBlocking {
        val simpan = PenyimpananSesiMemori(
            Sesi("akses-0", "segar-0", 1_800_003_600, "u1", "siti@contoh.id", fullName = "Siti Google"),
        )
        val r = repo(simpan) { jawab(HttpStatusCode.Created, profilJson()) }
        val profil = r.lengkapiProfilGoogle("  Siti Google  ").getOrThrow()
        assertEquals("Siti", profil.fullName)
        val (_, isi) = permintaan.single()
        assertTrue(isi.contains("\"full_name\":\"Siti Google\""))
        assertTrue(isi.contains("\"consent_given_at\":\"2027-01-15T08:00:00Z\""))
        assertEquals("Siti", simpan.ambil()!!.fullName)
    }

    @Test
    fun pulihkanMengirimRedirectDeepLink() = runBlocking {
        val r = repo { jawab(HttpStatusCode.OK, "") }
        assertTrue(r.pulihkanKataSandi("siti@contoh.id").isSuccess)
        val (jalur, isi) = permintaan.single()
        assertEquals("/auth/v1/recover", jalur)
        assertTrue(isi.contains("\"redirect_to\":\"pakar://auth-callback\""))
    }

    @Test
    fun resetKataSandiDariTautanMemakaiTokenItu() = runBlocking {
        val r = repo { jawab(HttpStatusCode.OK, """{"id":"u1"}""") }
        assertTrue(r.resetKataSandi("akses-dari-email", "baru456").isSuccess)
        val (jalur, isi) = permintaan.single()
        assertEquals("/auth/v1/user", jalur)
        assertTrue(isi.contains("\"password\":\"baru456\""))
    }

    @Test
    fun belumDikonfigurasi() = runBlocking {
        val http = buatHttpClient(SupabaseConfig("", ""), MockEngine { error("tidak boleh dipanggil") })
        val r = AuthRepository(AuthApi(http), RestApi(http), PenyimpananSesiMemori(), terkonfigurasi = false)
        assertTrue(r.masuk("a@b.id", "rahasia1").exceptionOrNull() is GalatAkun.BelumDikonfigurasi)
    }

    // ---- Ubah nama dan ganti kata sandi -------------------------------------------------

    private fun sesiMasuk() = PenyimpananSesiMemori(
        Sesi("akses-0", "segar-0", 1_800_003_600, "u1", "siti@contoh.id", fullName = "Siti", peran = Peran.PASIEN, onboardingCompleted = true),
    )

    @Test
    fun ubahNamaMengirimNamaRapiDanMemperbaruiSesi() = runBlocking {
        val simpan = sesiMasuk()
        val r = repo(simpan) { req ->
            assertEquals("PATCH", req.method.value)
            jawab(HttpStatusCode.OK, """[{"id":"u1","full_name":"Siti Aminah","role":"patient","onboarding_completed":true}]""")
        }
        assertEquals("Siti Aminah", r.ubahNama("  Siti Aminah ").getOrThrow())
        val (jalur, isi) = permintaan.single()
        assertTrue(jalur.startsWith("/rest/v1/profiles?id=eq.u1"))
        assertEquals("""{"full_name":"Siti Aminah"}""", isi)
        assertEquals("Siti Aminah", simpan.ambil()!!.fullName)
    }

    @Test
    fun ubahNamaTanpaBarisBerubahDianggapGagal() = runBlocking {
        val simpan = sesiMasuk()
        val r = repo(simpan) { jawab(HttpStatusCode.OK, "[]") }
        assertTrue(r.ubahNama("Siti Aminah").exceptionOrNull() is GalatAkun.Server)
        assertEquals("Siti", simpan.ambil()!!.fullName)
    }

    @Test
    fun gantiKataSandiMemeriksaSandiLamaLaluMengirimSandiBaru() = runBlocking {
        val simpan = sesiMasuk()
        val r = repo(simpan) { req ->
            when (req.url.encodedPath) {
                "/auth/v1/token" -> jawab(HttpStatusCode.OK, sesiJson())
                "/auth/v1/user" -> jawab(HttpStatusCode.OK, """{"id":"u1","email":"siti@contoh.id"}""")
                else -> error("tak terduga ${req.url}")
            }
        }
        assertTrue(r.gantiKataSandi("lama123", "baru456").isSuccess)

        val (jalurMasuk, isiMasuk) = permintaan[0]
        assertTrue(jalurMasuk.endsWith("grant_type=password"))
        assertTrue(isiMasuk.contains("\"email\":\"siti@contoh.id\""))
        assertTrue(isiMasuk.contains("\"password\":\"lama123\""))
        assertEquals("/auth/v1/user" to """{"password":"baru456"}""", permintaan[1])

        // Sesi baru dari pemeriksaan dipakai, data profil di sesi tetap.
        val s = simpan.ambil()!!
        assertEquals("akses-1", s.accessToken)
        assertEquals("Siti", s.fullName)
        assertEquals(Peran.PASIEN, s.peran)
        assertTrue(s.onboardingCompleted)
    }

    @Test
    fun gantiKataSandiDenganSandiLamaSalahTidakMengirimSandiBaru() = runBlocking {
        val simpan = sesiMasuk()
        val r = repo(simpan) { jawab(HttpStatusCode.BadRequest, """{"code":400,"error_code":"invalid_credentials","msg":"Invalid login credentials"}""") }
        val galat = r.gantiKataSandi("salah", "baru456").exceptionOrNull() as GalatAkun
        assertEquals("Kata sandi saat ini salah.", galat.pesan)
        assertEquals(1, permintaan.size)
        assertEquals("akses-0", simpan.ambil()!!.accessToken)
    }

    @Test
    fun gantiKataSandiSamaDitolakServerDenganPesanJelas() = runBlocking {
        val r = repo(sesiMasuk()) { req ->
            when (req.url.encodedPath) {
                "/auth/v1/token" -> jawab(HttpStatusCode.OK, sesiJson())
                else -> jawab(HttpStatusCode.UnprocessableEntity, """{"code":422,"error_code":"same_password","msg":"New password should be different from the old password."}""")
            }
        }
        val galat = r.gantiKataSandi("lama123", "lama123").exceptionOrNull() as GalatAkun
        assertEquals("Kata sandi baru harus berbeda dari kata sandi saat ini.", galat.pesan)
    }
}
