package vn.edu.vlsc.lab8a
import android.graphics.Color
import android.view.Gravity
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.color.MaterialColors
import vn.edu.vlsc.lab8a.R
import vn.edu.vlsc.lab8a.databinding.ItemChatMessageBinding
class ChatAdapter : androidx.recyclerview.widget.ListAdapter<ChatMessage, ChatAdapter.ChatViewHolder>(DIFF_CALLBACK) {
    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<ChatMessage>() {
            override fun areItemsTheSame(oldItem: ChatMessage, newItem: ChatMessage): Boolean =
                oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: ChatMessage, newItem: ChatMessage): Boolean =
                oldItem == newItem
        }
    }
    class ChatViewHolder(
        private val binding: ItemChatMessageBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(message: ChatMessage) {
            val context = binding.root.context
            binding.tvSender.setText(
                if (message.isUser) R.string.label_user else R.string.label_ai
            )
            binding.tvMessage.text = message.text
            // Căn trái cho AI, căn phải cho người dùng
            val params = binding.cardMessage.layoutParams as FrameLayout.LayoutParams
            params.gravity = if (message.isUser) Gravity.END else Gravity.START
            binding.cardMessage.layoutParams = params
            // Màu nền khác nhau để phân biệt rõ hai bên
            val colorAttr = if (message.isUser) {
                com.google.android.material.R.attr.colorPrimaryContainer
            } else {
                com.google.android.material.R.attr.colorSurfaceVariant
            }
            binding.cardMessage.setCardBackgroundColor(
                MaterialColors.getColor(context, colorAttr, Color.LTGRAY)
            )
        }
    }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatViewHolder {
        val binding = ItemChatMessageBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ChatViewHolder(binding)
    }
    override fun onBindViewHolder(holder: ChatViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
}