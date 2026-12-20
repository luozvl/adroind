package vn.edu.vlsc.lab8a
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import vn.edu.vlsc.lab8a.databinding.ActivityMainBinding
class MainActivity : androidx.appcompat.app.AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var chatAdapter: ChatAdapter
    private val viewModel: ChatViewModel by viewModels {
        ChatViewModelFactory(GeminiRepository())
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        // Tránh nội dung bị che bởi thanh trạng thái, thanh điều hướng và bàn phím
        ViewCompat.setOnApplyWindowInsetsListener(binding.mainRoot) { view, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
            )
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
        setupRecyclerView()
        setupListeners()
        observeViewModel()
    }
    private fun setupRecyclerView() {
        chatAdapter = ChatAdapter()
        binding.recyclerChat.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = chatAdapter
        }
    }
    private fun setupListeners() {
        binding.btnSend.setOnClickListener {
            val text = binding.inputPrompt.text?.toString().orEmpty()
            if (text.isNotBlank()) {
                viewModel.sendMessage(text)
                binding.inputPrompt.setText("")
            }
        }
    }
    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.messages.collect { messages ->
                        chatAdapter.submitList(messages) {
                            // Tự động cuộn xuống tin nhắn mới nhất
                            if (messages.isNotEmpty()) {
                                binding.recyclerChat.smoothScrollToPosition(messages.lastIndex)
                            }
                        }
                    }
                }
                launch {
                    viewModel.isLoading.collect { loading ->
                        binding.progressLoading.isVisible = loading
                        binding.btnSend.isEnabled = !loading
                    }
                }
                launch {
                    viewModel.errorMessage.collect { resId ->
                        if (resId != null) {
                            Snackbar.make(binding.root, getString(resId), Snackbar.LENGTH_LONG).show()
                            viewModel.clearError()
                        }
                    }
                }
            }
        }
    }
}