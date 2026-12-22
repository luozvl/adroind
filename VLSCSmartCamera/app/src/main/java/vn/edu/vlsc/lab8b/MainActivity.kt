package vn.edu.vlsc.lab8b

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ArrayAdapter
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.launch
import vn.edu.vlsc.lab8b.data.repository.ErrorType
import vn.edu.vlsc.lab8b.databinding.ActivityMainBinding
import vn.edu.vlsc.lab8b.ui.CameraUiState
import vn.edu.vlsc.lab8b.ui.CameraViewModel

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: CameraViewModel by viewModels()
    private var imageCapture: ImageCapture? = null
    private lateinit var modelAdapter: ArrayAdapter<String>
    private val modelList = mutableListOf<String>()

    private val requestPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { isGranted ->
            if (isGranted) {
                startCamera()
            } else {
                binding.tvResult.text = getString(R.string.err_permission)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )
            insets
        }

        setupModelDropdown()

        if (hasCameraPermission()) {
            startCamera()
        } else {
            requestPermissionLauncher.launch(Manifest.permission.CAMERA)
        }

        binding.btnCapture.setOnClickListener {
            captureAndAnalyze()
        }

        observeUiState()
    }

    private fun setupModelDropdown() {
        modelAdapter = object : ArrayAdapter<String>(
            this,
            android.R.layout.simple_dropdown_item_1line,
            modelList
        ) {
            private val noFilter = object : android.widget.Filter() {
                override fun performFiltering(constraint: CharSequence?): FilterResults {
                    return FilterResults().apply {
                        values = modelList.toList()
                        count = modelList.size
                    }
                }

                override fun publishResults(
                    constraint: CharSequence?,
                    results: FilterResults?
                ) {
                    notifyDataSetChanged()
                }
            }

            override fun getFilter(): android.widget.Filter = noFilter
        }

        binding.actvModel.setAdapter(modelAdapter)
        binding.actvModel.setOnClickListener {
            binding.actvModel.showDropDown()
        }
        binding.actvModel.setOnItemClickListener { parent, _, position, _ ->
            val selected = parent.getItemAtPosition(position) as? String
                ?: return@setOnItemClickListener
            viewModel.selectModel(selected)
        }
    }

    private fun hasCameraPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)
        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()
            val preview = Preview.Builder().build().also {
                it.surfaceProvider = binding.previewView.surfaceProvider
            }
            imageCapture = ImageCapture.Builder()
                .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                .build()
            try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    this,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    imageCapture
                )
            } catch (e: Exception) {
                Log.e(TAG, "Camera binding failed", e)
            }
        }, ContextCompat.getMainExecutor(this))
    }

    private fun captureAndAnalyze() {
        val capture = imageCapture ?: return
        val rawPrompt = binding.etPrompt.text?.toString()?.trim().orEmpty()
        val prompt = rawPrompt.ifBlank { getString(R.string.default_prompt) }
        val systemInstruction = getString(R.string.system_instruction)

        capture.takePicture(
            ContextCompat.getMainExecutor(this),
            object : ImageCapture.OnImageCapturedCallback() {
                override fun onCaptureSuccess(image: ImageProxy) {
                    viewModel.analyzeCapturedImage(image, prompt, systemInstruction)
                }

                override fun onError(exception: ImageCaptureException) {
                    Log.e(TAG, "Photo capture failed: ${exception.message}", exception)
                    binding.tvResult.text = getString(
                        R.string.err_format,
                        exception.localizedMessage ?: exception.message.orEmpty()
                    )
                }
            }
        )
    }

    private fun observeUiState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.availableModels.collect { models ->
                        modelAdapter.clear()
                        modelAdapter.addAll(models)
                        modelAdapter.notifyDataSetChanged()
                    }
                }
                launch {
                    viewModel.selectedModel.collect { model ->
                        if (binding.actvModel.text?.toString() != model) {
                            binding.actvModel.setText(model, false)
                        }
                    }
                }
                launch {
                    viewModel.isLoadingModels.collect { isLoading ->
                        binding.tilModel.hint = getString(
                            if (isLoading) {
                                R.string.hint_model_loading
                            } else {
                                R.string.hint_model
                            }
                        )
                        updateModelDropdownEnabled()
                    }
                }
                launch {
                    viewModel.uiState.collect { state ->
                        when (state) {
                            is CameraUiState.Idle -> {
                                binding.progressBar.visibility = View.GONE
                                binding.btnCapture.isEnabled = true
                                binding.tvResult.text = getString(R.string.status_idle)
                            }
                            is CameraUiState.Loading -> {
                                state.bitmap?.let {
                                    binding.ivCaptured.setImageBitmap(it)
                                }
                                binding.progressBar.visibility = View.VISIBLE
                                binding.btnCapture.isEnabled = false
                                binding.tvResult.text = getString(R.string.status_loading)
                            }
                            is CameraUiState.Success -> {
                                binding.ivCaptured.setImageBitmap(state.bitmap)
                                binding.progressBar.visibility = View.GONE
                                binding.btnCapture.isEnabled = true
                                binding.tvResult.text = state.responseText
                            }
                            is CameraUiState.Error -> {
                                state.bitmap?.let {
                                    binding.ivCaptured.setImageBitmap(it)
                                }
                                binding.progressBar.visibility = View.GONE
                                binding.btnCapture.isEnabled = true
                                binding.tvResult.text = formatErrorMessage(state)
                            }
                        }
                        updateModelDropdownEnabled()
                    }
                }
            }
        }
    }

    private fun updateModelDropdownEnabled() {
        val isAnalyzing = viewModel.uiState.value is CameraUiState.Loading
        val isLoadingModels = viewModel.isLoadingModels.value
        binding.tilModel.isEnabled = !isAnalyzing && !isLoadingModels
    }

    private fun formatErrorMessage(state: CameraUiState.Error): String {
        return when (state.type) {
            ErrorType.MISSING_KEY -> getString(R.string.err_missing_key)
            ErrorType.EMPTY_RESPONSE -> getString(R.string.err_empty_response)
            ErrorType.NETWORK -> getString(R.string.err_network)
            ErrorType.HTTP -> getString(R.string.err_http, state.code ?: 0)
            ErrorType.UNKNOWN -> getString(R.string.err_format, state.detail ?: "")
        }
    }

    companion object {
        private const val TAG = "MainActivity"
    }
}