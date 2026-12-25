package vn.edu.vlsc.lab9

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow

class OcrViewModel : ViewModel() {

    companion object {
        private const val TAG = "OcrViewModel"
        const val STABLE_FRAMES_REQUIRED = 3
    }

    private val repository = OcrRepository()

    private val _recognizedText = MutableStateFlow("")
    val recognizedText: StateFlow<String> = _recognizedText.asStateFlow()

    private val _isPaused = MutableStateFlow(false)
    val isPaused: StateFlow<Boolean> = _isPaused.asStateFlow()

    private val _errorEvents = MutableSharedFlow<Int>(extraBufferCapacity = 1)
    val errorEvents: SharedFlow<Int> = _errorEvents.asSharedFlow()

    private var candidateText: String? = null
    private var candidateStreak = 0

    fun createAnalyzer(): OcrAnalyzer = OcrAnalyzer(
        repository = repository,
        shouldProcess = { !_isPaused.value },
        onText = ::onTextRecognized,
        onError = ::onRecognitionError
    )

    fun scanBitmap(bitmap: Bitmap, rotationDegrees: Int = 0) {
        val image = InputImage.fromBitmap(bitmap, rotationDegrees)
        repository.process(image)
            .addOnSuccessListener { visionText ->
                _recognizedText.value = visionText.text
            }
            .addOnFailureListener { error ->
                onRecognitionError(error)
            }
    }

    fun togglePause() {
        val nowPaused = !_isPaused.value
        _isPaused.value = nowPaused
        if (!nowPaused) {
            resetCandidate()
        }
    }

    private fun onTextRecognized(text: String) {
        if (_isPaused.value) return
        if (text == candidateText) {
            if (candidateStreak < STABLE_FRAMES_REQUIRED) candidateStreak++
        } else {
            candidateText = text
            candidateStreak = 1
        }
        if (candidateStreak >= STABLE_FRAMES_REQUIRED && text != _recognizedText.value) {
            _recognizedText.value = text
        }
    }

    private fun resetCandidate() {
        candidateText = null
        candidateStreak = 0
    }

    private fun onRecognitionError(error: Exception) {
        Log.e(TAG, "ML Kit nhận diện thất bại", error)
        _errorEvents.tryEmit(R.string.error_ocr)
    }

    override fun onCleared() {
        repository.close()
        super.onCleared()
    }
}