package vn.edu.vlsc.lab8b.data.repository

import android.util.Log
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import vn.edu.vlsc.lab8b.BuildConfig
import vn.edu.vlsc.lab8b.data.model.Content
import vn.edu.vlsc.lab8b.data.model.GeminiRequest
import vn.edu.vlsc.lab8b.data.model.InlineData
import vn.edu.vlsc.lab8b.data.model.Part
import vn.edu.vlsc.lab8b.data.remote.GeminiApiService
import vn.edu.vlsc.lab8b.data.remote.RetrofitClient
import java.io.IOException

sealed class GeminiResult {
    data class Success(val text: String) : GeminiResult()
    data class Error(
        val type: ErrorType,
        val code: Int? = null,
        val detail: String? = null
    ) : GeminiResult()
}

enum class ErrorType {
    MISSING_KEY,
    EMPTY_RESPONSE,
    NETWORK,
    HTTP,
    UNKNOWN
}

class GeminiRepository(
    private val apiService: GeminiApiService = RetrofitClient.geminiApiService
) {
    suspend fun fetchAvailableModels(): Result<List<String>> {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isBlank()) {
            return Result.failure(IllegalStateException("Missing GEMINI_API_KEY"))
        }
        return try {
            val response = apiService.listModels(apiKey = apiKey, pageSize = 100)
            val rawModels = response.models.orEmpty()
            val models = rawModels
                .filter { info ->
                    info.supportedGenerationMethods?.contains("generateContent") == true
                }
                .mapNotNull { info ->
                    info.name?.removePrefix("models/")?.trim()
                }
                .filter { modelName ->
                    val lower = modelName.lowercase()
                    lower.startsWith("gemini-") &&
                            EXCLUDED_KEYWORDS.none { it in lower }
                }
                .distinct()
                .sortedWith(
                    compareByDescending<String> { extractVersionScore(it) }
                        .thenByDescending { it.contains("flash", ignoreCase = true) }
                        .thenBy {
                            it.contains("preview", ignoreCase = true) ||
                                    it.contains("exp", ignoreCase = true)
                        }
                        .thenBy { it }
                )
            Log.d(
                "GeminiRepository",
                "Fetched ${rawModels.size} raw models, ${models.size} compatible: $models"
            )
            Result.success(models)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w("GeminiRepository", "listModels failed: ${e.localizedMessage}")
            Result.failure(e)
        }
    }

    suspend fun analyzeImage(
        base64Jpeg: String,
        prompt: String,
        systemInstruction: String,
        model: String = BuildConfig.GEMINI_MODEL
    ): GeminiResult {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isBlank()) {
            return GeminiResult.Error(ErrorType.MISSING_KEY)
        }
        val targetModel = model.ifBlank { BuildConfig.GEMINI_MODEL }
        val request = GeminiRequest(
            systemInstruction = Content(parts = listOf(Part(text = systemInstruction))),
            contents = listOf(
                Content(
                    parts = listOf(
                        Part(text = prompt),
                        Part(
                            inlineData = InlineData(
                                mimeType = "image/jpeg",
                                data = base64Jpeg
                            )
                        )
                    )
                )
            )
        )
        return try {
            val response = apiService.generateContent(
                model = targetModel,
                apiKey = apiKey,
                request = request
            )
            val text = response.candidates
                ?.firstOrNull()
                ?.content
                ?.parts
                ?.firstOrNull { !it.text.isNullOrBlank() }
                ?.text
                ?.trim()
            if (text.isNullOrBlank()) {
                GeminiResult.Error(ErrorType.EMPTY_RESPONSE)
            } else {
                GeminiResult.Success(text)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: HttpException) {
            GeminiResult.Error(ErrorType.HTTP, code = e.code(), detail = e.message())
        } catch (e: IOException) {
            GeminiResult.Error(ErrorType.NETWORK, detail = e.localizedMessage)
        } catch (e: Exception) {
            GeminiResult.Error(ErrorType.UNKNOWN, detail = e.localizedMessage)
        }
    }

    private fun extractVersionScore(modelName: String): Double {
        val match = VERSION_REGEX.find(modelName) ?: return 0.0
        val major = match.groupValues[1].toDoubleOrNull() ?: 0.0
        val minor = match.groupValues.getOrNull(2)?.toDoubleOrNull() ?: 0.0
        return major + minor / 10.0
    }

    companion object {
        private val VERSION_REGEX = Regex("""gemini-(\d+)(?:\.(\d+))?""")
        private val EXCLUDED_KEYWORDS = listOf(
            "embedding",
            "imagen",
            "veo",
            "tts",
            "aqa",
            "audio",
            "robotics",
            "computer-use"
        )
    }
}