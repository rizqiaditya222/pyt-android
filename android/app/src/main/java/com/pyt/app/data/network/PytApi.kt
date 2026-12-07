package com.pyt.app.data.network

import com.pyt.app.data.network.dto.HasilMakanDto
import com.pyt.app.data.network.dto.MakanApelDto
import com.pyt.app.data.network.dto.HasilDiterimaDto
import com.pyt.app.data.network.dto.HasilSesiDto
import com.pyt.app.data.network.dto.KirimReviewDto
import com.pyt.app.data.network.dto.LogDiterimaDto
import com.pyt.app.data.network.dto.KirimTantanganDto
import com.pyt.app.data.network.dto.FotoProfilDto
import com.pyt.app.data.network.dto.HasilPetiDto
import com.pyt.app.data.network.dto.TutorialDilihatDto
import com.pyt.app.data.network.dto.TutorialDto
import com.pyt.app.data.network.dto.PeringkatDto
import com.pyt.app.data.network.dto.ReviewDto
import com.pyt.app.data.network.dto.TantanganDto
import com.pyt.app.data.network.dto.MasukDto
import com.pyt.app.data.network.dto.MasukEmailDto
import com.pyt.app.data.network.dto.AturUlangSandiDto
import com.pyt.app.data.network.dto.DaftarDto
import com.pyt.app.data.network.dto.LupaSandiDto
import com.pyt.app.data.network.dto.MasukGoogleDto
import com.pyt.app.data.network.dto.TargetDto
import com.pyt.app.data.network.dto.TokenDto
import com.pyt.app.data.network.dto.TokenRefreshDto
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/** Endpoint docs/06. Token akses dipasang [AuthInterceptor], diperbarui [TokenAuthenticator]. */
interface PytApi {
    @POST("auth/masuk")
    suspend fun masuk(@Body body: MasukEmailDto): MasukDto

    @POST("auth/daftar")
    suspend fun daftar(@Body body: DaftarDto): MasukDto

    /** Selalu 202 bila diterima, terdaftar atau tidak (server tidak membocorkan email). */
    @POST("auth/lupa-sandi")
    suspend fun lupaSandi(@Body body: LupaSandiDto): Response<Unit>

    @POST("auth/atur-ulang-sandi")
    suspend fun aturUlangSandi(@Body body: AturUlangSandiDto): MasukDto

    @POST("auth/google")
    suspend fun masukGoogle(@Body body: MasukGoogleDto): MasukDto

    @POST("auth/keluar")
    suspend fun keluar(@Body body: TokenRefreshDto): Response<Unit>

    /** Mentah, agar bisa disimpan apa adanya di cache Room. */
    @GET("peta")
    suspend fun peta(): ResponseBody

    @GET("level/{id}")
    suspend fun level(@Path("id") id: String): ResponseBody

    /** 304 bila [versi] (ETag) masih sama. */
    @GET("level/{id}/jejak")
    suspend fun jejak(@Path("id") id: String, @Header("If-None-Match") versi: String?): Response<ResponseBody>

    /** [body] = isi antrean apa adanya, agar `idKlien` tidak berubah saat dikirim ulang. */
    @POST("level/{id}/hasil")
    suspend fun kirimHasil(@Path("id") levelId: String, @Body body: RequestBody): HasilDiterimaDto

    /** Mentah, agar bisa disimpan apa adanya di cache Room (M11). */
    @GET("profil")
    suspend fun profil(): ResponseBody

    @GET("lencana")
    suspend fun lencana(): ResponseBody

    @POST("profil/makan")
    suspend fun beriMakan(@Body body: MakanApelDto): HasilMakanDto

    @POST("profil/peti")
    suspend fun bukaPeti(): HasilPetiDto

    @PUT("profil/target")
    suspend fun aturTarget(@Body body: TargetDto): TargetDto

    @PUT("profil/foto")
    suspend fun aturFoto(@Body body: FotoProfilDto): FotoProfilDto

    @PUT("profil/tutorial")
    suspend fun tandaiTutorial(@Body body: TutorialDto): TutorialDilihatDto

    @GET("review")
    suspend fun review(@Query("bab") bab: Int?, @Query("konsep") konsep: String?): ReviewDto

    @POST("review/hasil")
    suspend fun kirimReview(@Body body: KirimReviewDto): HasilSesiDto

    @GET("tantangan")
    suspend fun tantangan(): TantanganDto

    @POST("tantangan/hasil")
    suspend fun kirimTantangan(@Body body: KirimTantanganDto): HasilSesiDto

    @GET("peringkat")
    suspend fun peringkat(): PeringkatDto

    /** Log aktivitas (maks. 100 kejadian). [body] = `{"kejadian":[...]}` apa adanya, agar `idKlien` tetap saat dikirim ulang. */
    @POST("log")
    suspend fun kirimLog(@Body body: RequestBody): LogDiterimaDto
}

/** Dipakai [TokenAuthenticator] secara sinkron, lewat klien tanpa authenticator. */
interface RefreshApi {
    @POST("auth/refresh")
    fun refresh(@Body body: TokenRefreshDto): Call<TokenDto>
}

/** Jalur yang tidak memakai token akses. */
internal val JALUR_TANPA_TOKEN = setOf(
    "/auth/masuk", "/auth/daftar", "/auth/lupa-sandi", "/auth/atur-ulang-sandi", "/auth/google", "/auth/refresh",
)
