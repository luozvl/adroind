package vn.edu.vlsc.lab8b.ui

import android.graphics.Bitmap
import android.util.Log
import androidx.camera.core.ImageProxy
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import vn.edu.vlsc.lab8b.BuildConfig
import vn.edu.vlsc.lab8b.data.repository.ErrorType
import vn.edu.vlsc.lab8b.data.repository.GeminiRepository
import vn.edu.vlsc.lab8b.data.repository.GeminiResult
import vn.edu.vlsc.lab8b.util.ImageUtils

class CameraViewModel(
    private val repository: GeminiRepository = GeminiRepository()
) : ViewModel() {

    private val defaultModel = BuildConfig.GEMINI_MODEL.ifBlank {
        "gemini-3.5-flash-lite"
    }

    private val _uiState = MutableStateFlow<CameraUiState>(CameraUiState.Idle)
    val uiState: StateFlow<CameraUiState> = _uiState.asStateFlow()

    private val _availableModels = MutableStateFlow(listOf(defaultModel))
    val availableModels: StateFlow<List<String>> = _availableModels.asStateFlow()

    private val _selectedModel = MutableStateFlow(defaultModel)
    val selectedModel: StateFlow<String> = _selectedModel.asStateFlow()

    private val _isLoadingModels = MutableStateFlow(false)
    val isLoadingModels: StateFlow<Boolean> = _isLoadingModels.asStateFlow()

    init {
        loadAvailableModels()
    }

    fun loadAvailableModels() {
        viewModelScope.launch {
            _isLoadingModels.value = true
            try {
                val result = repository.fetchAvailableModels()
                result.onSuccess { models ->
                    if (models.isNotEmpty()) {
                        _availableModels.value = models
                        if (_selectedModel.value !in models) {
                            _selectedModel.value = models.first()
                        }
                    }
                }.onFailure { error ->
                    Log.w(TAG, "Could not fetch Gemini models: ${error.localizedMessage}")
                }
            } finally {
                _isLoadingModels.value = false
            }
        }
    }

    fun selectModel(model: String) {
        if (model.isNotBlank()) {
            _selectedModel.value = model
        }
    }

    fun analyzeCapturedImage(
        imageProxy: ImageProxy,
        prompt: String,
        systemInstruction: String
    ) {
        val modelToUse = _selectedModel.value
        viewModelScope.launch {
            var encodedBitmap: Bitmap? = null
            try {
                _uiState.value = CameraUiState.Loading()
                val encoded = ImageUtils.processImageProxy(imageProxy)
                encodedBitmap = encoded.bitmap
                _uiState.value = CameraUiState.Loading(bitmap = encodedBitmap)

                when (val result = repository.analyzeImage(
                    encoded.base64,
                    prompt,
                    systemInstruction,
                    modelToUse
                )) {
                    is GeminiResult.Success -> {
                        _uiState.value = CameraUiState.Success(
                            bitmap = encodedBitmap,
                            responseText = result.text
                        )
                    }
                    is GeminiResult.Error -> {
                        _uiState.value = CameraUiState.Error(
                            bitmap = encodedBitmap,
                            type = result.type,
                            code = result.code,
                            detail = result.detail
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = CameraUiState.Error(
                    bitmap = encodedBitmap,
                    type = ErrorType.UNKNOWN,
                    detail = e.localizedMessage
                )
            } finally {
                imageProxy.close()
            }
        }
    }

    companion object {
        private const val TAG = "CameraViewModel"
    }
}