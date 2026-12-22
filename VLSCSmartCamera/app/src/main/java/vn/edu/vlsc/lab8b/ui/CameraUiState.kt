package vn.edu.vlsc.lab8b.ui
import android.graphics.Bitmap
import vn.edu.vlsc.lab8b.data.repository.ErrorType
sealed interface CameraUiState {
    data object Idle : CameraUiState
    data class Loading(val bitmap: Bitmap? = null) : CameraUiState
    data class Success(val bitmap: Bitmap, val responseText: String)
        : CameraUiState
    data class Error(
        val bitmap: Bitmap? = null,
        val type: ErrorType,
        val code: Int? = null,
        val detail: String? = null
    ) : CameraUiState
}