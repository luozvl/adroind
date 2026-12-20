package vn.edu.vlsc.lab8a
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import vn.edu.vlsc.lab8a.R
import java.net.SocketTimeoutException
import java.net.UnknownHostException
class ChatViewModel(
    private val repository: GeminiRepository
) : ViewModel() {
    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    // Lưu resource id của chuỗi lỗi (null = không có lỗi)
    private val _errorMessage = MutableStateFlow<Int?>(null)
    val errorMessage: StateFlow<Int?> = _errorMessage.asStateFlow()
    fun sendMessage(input: String) {
        val prompt = input.trim()
        // Chặn gửi khi đang chờ AI, giúp giảm lỗi 429 do bấm liên tục
        if (prompt.isEmpty() || _isLoading.value) return
        _errorMessage.value = null
        _messages.value = _messages.value + ChatMessage(text = prompt, isUser = true)
        _isLoading.value = true
        viewModelScope.launch {
            val result = repository.ask(prompt)
            result
                .onSuccess { reply ->
                    _messages.value = _messages.value + ChatMessage(text = reply, isUser = false)
                }
                .onFailure { error ->
                    _errorMessage.value = mapErrorToResId(error)
                }
            _isLoading.value = false
        }
    }
    fun clearError() {
        _errorMessage.value = null
    }
    private fun mapErrorToResId(error: Throwable): Int {
        val message = error.message.orEmpty()
        return when {
            message.contains("429") -> R.string.error_quota
            error is UnknownHostException || error is SocketTimeoutException -> R.string.error_network
            else -> R.string.error_generic
        }
    }
}
class ChatViewModelFactory(
    private val repository: GeminiRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ChatViewModel::class.java)) {
            return ChatViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}