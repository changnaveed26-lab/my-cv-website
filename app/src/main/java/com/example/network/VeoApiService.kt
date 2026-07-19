package com.example.network

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.*
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class VeoConfig(
    @Json(name = "numberOfVideos") val numberOfVideos: Int = 1,
    @Json(name = "resolution") val resolution: String = "1080p",
    @Json(name = "aspectRatio") val aspectRatio: String // "16:9" or "9:16"
)

@JsonClass(generateAdapter = true)
data class InlineData(
    @Json(name = "mimeType") val mimeType: String,
    @Json(name = "data") val data: String // Base64 string
)

@JsonClass(generateAdapter = true)
data class ImageObject(
    @Json(name = "inlineData") val inlineData: InlineData
)

@JsonClass(generateAdapter = true)
data class InputImageConfig(
    @Json(name = "image") val image: ImageObject
)

@JsonClass(generateAdapter = true)
data class GenerateVideosRequest(
    @Json(name = "prompt") val prompt: String,
    @Json(name = "config") val config: VeoConfig,
    @Json(name = "inputImage") val inputImage: InputImageConfig? = null
)

interface VeoApiService {
    @POST("v1beta/models/veo-3.1-fast-generate-preview:generateVideos")
    suspend fun generateVideos(
        @Query("key") apiKey: String,
        @Body request: GenerateVideosRequest
    ): Map<String, Any>

    @GET
    suspend fun getOperation(
        @Url url: String,
        @Query("key") apiKey: String
    ): Map<String, Any>
}

object RetrofitClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.HEADERS
        })
        .build()

    val service: VeoApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
            .create(VeoApiService::class.java)
    }
}
