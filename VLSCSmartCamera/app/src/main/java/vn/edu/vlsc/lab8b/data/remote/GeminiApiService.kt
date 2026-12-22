package vn.edu.vlsc.lab8b.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import vn.edu.vlsc.lab8b.data.model.GeminiModelsResponse
import vn.edu.vlsc.lab8b.data.model.GeminiRequest
import vn.edu.vlsc.lab8b.data.model.GeminiResponse

interface GeminiApiService {
    @GET("v1beta/models")
    suspend fun listModels(
        @Header("x-goog-api-key") apiKey: String,
        @Query("pageSize") pageSize: Int = 100
    ): GeminiModelsResponse

    @POST("v1beta/models/{model}:generateContent")
    suspend fun generateContent(
        @Path("model") model: String,
        @Header("x-goog-api-key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}