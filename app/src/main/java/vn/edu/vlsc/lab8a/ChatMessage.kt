package vn.edu.vlsc.lab8a
data class ChatMessage(
    val id: Long = System.nanoTime(),
    val text: String,
    val isUser: Boolean
)