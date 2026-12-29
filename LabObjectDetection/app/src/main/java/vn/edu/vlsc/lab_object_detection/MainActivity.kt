package vn.edu.vlsc.lab_object_detection

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.mlkit.vision.objects.DetectedObject
import vn.edu.vlsc.lab_object_detection.databinding.ActivityMainBinding
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var cameraProvider: ProcessCameraProvider? = null
    private var isBinding = false

    private val analysisExecutor: ExecutorService = Executors.newSingleThreadExecutor()

    private val objectAnalyzer = ObjectAnalyzer { objects, imageWidth, imageHeight ->
        renderDetections(objects, imageWidth, imageHeight)
    }

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startCamera()
        } else {
            showStatus(R.string.status_permission_denied)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        binding.previewView.scaleType = PreviewView.ScaleType.FILL_CENTER

        val granted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED

        if (granted) {
            startCamera()
        } else {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    private fun startCamera() {
        val future = ProcessCameraProvider.getInstance(this)
        future.addListener({
            try {
                cameraProvider = future.get()
                bindUseCases()
            } catch (e: Exception) {
                Log.e(TAG, "Không lấy được ProcessCameraProvider", e)
                showStatus(R.string.status_camera_error)
            }
        }, ContextCompat.getMainExecutor(this))
    }

    private fun bindUseCases() {
        val provider = cameraProvider ?: return
        if (isBinding) return
        isBinding = true

        val preview = Preview.Builder().build().also {
            it.surfaceProvider = binding.previewView.surfaceProvider
        }

        val analysis = ImageAnalysis.Builder()
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .build()
            .also { it.setAnalyzer(analysisExecutor, objectAnalyzer) }

        try {
            provider.unbindAll()
            provider.bindToLifecycle(
                this,
                CameraSelector.DEFAULT_BACK_CAMERA,
                preview,
                analysis
            )
        } catch (e: IllegalArgumentException) {
            Log.e(TAG, "Thiết bị không có camera sau", e)
            showStatus(R.string.status_camera_error)
        } finally {
            isBinding = false
        }
    }

    private fun renderDetections(
        objects: List<DetectedObject>,
        imageWidth: Int,
        imageHeight: Int
    ) {
        binding.overlayView.update(objects, imageWidth, imageHeight)
        if (objects.isEmpty()) {
            showStatus(R.string.status_no_objects)
        } else {
            binding.tvStatus.text = getString(R.string.status_detected_count, objects.size)
        }
    }

    private fun showStatus(resId: Int) {
        binding.tvStatus.setText(resId)
    }

    override fun onDestroy() {
        cameraProvider?.unbindAll()
        objectAnalyzer.close()
        analysisExecutor.shutdown()
        super.onDestroy()
    }

    companion object {
        private const val TAG = "MainActivity"
    }
}