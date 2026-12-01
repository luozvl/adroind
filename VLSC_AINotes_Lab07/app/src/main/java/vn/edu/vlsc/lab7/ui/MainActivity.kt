package vn.edu.vlsc.lab7.ui
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import vn.edu.vlsc.lab7.databinding.ActivityMainBinding
import vn.edu.vlsc.lab7.viewmodel.NoteViewModel
class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val viewModel: NoteViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.btnSave.setOnClickListener {
            val title = binding.edtTitle.text.toString()
            val content = binding.edtContent.text.toString()
            if (title.isNotBlank() && content.isNotBlank()) {
                viewModel.addNote(title, content)
                binding.edtTitle.text?.clear()
                binding.edtContent.text?.clear()
            }
        }
        // Lắng nghe dữ liệu realtime từ Room DB qua StateFlow
        lifecycleScope.launch {
            viewModel.notesFlow.collect { notes ->
                // Cập nhật RecyclerView Adapter ở đây
                // adapter.submitList(notes)
                binding.tvStatus.text = "Tổng số Note: ${ notes.size }"
            }
        }
    }
}