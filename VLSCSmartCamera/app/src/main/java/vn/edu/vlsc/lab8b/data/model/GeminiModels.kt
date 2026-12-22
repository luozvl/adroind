package vn.edu.vlsc.lab8b.data.model

import com.google.gson.annotations.SerializedName

data class GeminiRequest(
    @SerializedName("system_instruction")
    val systemInstruction: Content? = null,
    val contents: List<Content>
)

data class Content(
    val parts: List<Part>
)

data class Part(
    val text: String? = null,
    @SerializedName("inline_data")
    val inlineData: InlineData? = null
)

data class InlineData(
    @SerializedName("mime_type")
    val mimeType: String,
    val data: String
)
data class GeminiResponse(
    val candidates: List<Candidate>? = null
)
data class Candidate(
    val content: Content? = null
)
data class GeminiModelsResponse(
    val models: List<GeminiModelInfo>? = null
)
data class GeminiModelInfo(
    val name: String? = null,
    val displayName: String? = null,
    val supportedGenerationMethods: List<String>? = null
)