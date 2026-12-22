package vn.edu.vlsc.lab7

import android.Manifest
import android.content.ContentValues
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import vn.edu.vlsc.lab7.databinding.ActivityMainBinding
import java.io.File
import java.io.FileOutputStream

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    private var imageCapture: ImageCapture? = null
    private var cameraSelector: CameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

    private val requestPermissionsLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
            val cameraGranted = permissions[Manifest.permission.CAMERA] == true || hasCameraPermission()
            if (cameraGranted) {
                startCamera()
            } else {
                Toast.makeText(this, R.string.msg_permission_denied, Toast.LENGTH_LONG).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnSwitchCamera.text = "Camera: Sau (Bấm để đổi)"
        binding.btnCapture.setOnClickListener { capturePhoto() }
        binding.btnSwitchCamera.setOnClickListener { switchCamera() }

        checkAndRequestPermissions()
    }

    private fun getRequiredPermissions(): Array<String> {
        val permissions = mutableListOf(Manifest.permission.CAMERA)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions.add(Manifest.permission.READ_MEDIA_IMAGES)
        } else {
            permissions.add(Manifest.permission.READ_EXTERNAL_STORAGE)
            if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P) {
                permissions.add(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            }
        }
        return permissions.toTypedArray()
    }

    private fun hasCameraPermission(): Boolean =
        ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED

    private fun checkAndRequestPermissions() {
        val missingPermissions = getRequiredPermissions().filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }
        if (missingPermissions.isEmpty()) {
            startCamera()
        } else {
            requestPermissionsLauncher.launch(missingPermissions.toTypedArray())
        }
    }

    private fun startCamera() {
        val providerFuture = ProcessCameraProvider.getInstance(this)
        providerFuture.addListener({
            val cameraProvider = providerFuture.get()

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
                    cameraSelector,
                    preview,
                    imageCapture
                )
            } catch (e: Exception) {
                Log.e(TAG, "bindToLifecycle that bai", e)
                Toast.makeText(
                    this,
                    getString(R.string.msg_camera_start_failed, e.message ?: ""),
                    Toast.LENGTH_LONG
                ).show()
            }
        }, ContextCompat.getMainExecutor(this))
    }

    private fun switchCamera() {
        val previousSelector = cameraSelector
        cameraSelector =
            if (cameraSelector == CameraSelector.DEFAULT_BACK_CAMERA) {
                CameraSelector.DEFAULT_FRONT_CAMERA
            } else {
                CameraSelector.DEFAULT_BACK_CAMERA
            }

        if (!hasCameraPermission()) {
            checkAndRequestPermissions()
            return
        }

        val providerFuture = ProcessCameraProvider.getInstance(this)
        providerFuture.addListener({
            val cameraProvider = providerFuture.get()
            if (!cameraProvider.hasCamera(cameraSelector)) {
                cameraSelector = previousSelector
                Toast.makeText(this, R.string.msg_switch_failed, Toast.LENGTH_SHORT).show()
            } else {
                binding.btnSwitchCamera.text =
                    if (cameraSelector == CameraSelector.DEFAULT_BACK_CAMERA) {
                        "Camera: Sau (Bấm để đổi)"
                    } else {
                        "Camera: Trước (Bấm để đổi)"
                    }
                startCamera()
            }
        }, ContextCompat.getMainExecutor(this))
    }

    private fun capturePhoto() {
        val capture = imageCapture
        if (capture == null) {
            Toast.makeText(this, R.string.msg_camera_not_ready, Toast.LENGTH_SHORT).show()
            return
        }

        var isHandled = false
        val fallbackHandler = android.os.Handler(android.os.Looper.getMainLooper())
        val fallbackRunnable = Runnable {
            if (!isHandled) {
                isHandled = true
                binding.previewView.bitmap?.let { savePhotoToInternalAndGallery(it) }
            }
        }
        // Nếu camera sau trên máy ảo treo quá 1.2 giây, tự động lấy khung hình đang hiển thị
        fallbackHandler.postDelayed(fallbackRunnable, 1200)

        capture.takePicture(
            ContextCompat.getMainExecutor(this),
            object : ImageCapture.OnImageCapturedCallback() {

                override fun onCaptureSuccess(image: ImageProxy) {
                    try {
                        if (isHandled) return
                        isHandled = true
                        fallbackHandler.removeCallbacks(fallbackRunnable)

                        val bitmap = imageProxyToBitmap(image)
                            ?: binding.previewView.bitmap
                        if (bitmap != null) {
                            savePhotoToInternalAndGallery(bitmap)
                        }
                    } finally {
                        image.close()
                    }
                }

                override fun onError(exception: ImageCaptureException) {
                    if (isHandled) return
                    isHandled = true
                    fallbackHandler.removeCallbacks(fallbackRunnable)

                    binding.previewView.bitmap?.let { savePhotoToInternalAndGallery(it) }
                }
            }
        )
    }

    private fun savePhotoToInternalAndGallery(bitmap: Bitmap) {
        val fileName = "IMG_${System.currentTimeMillis()}.jpg"

        // 1. Lưu vào bộ nhớ trong riêng của app (/data/data/vn.edu.vlsc.lab7/files)
        val internalFile = File(filesDir, fileName)
        FileOutputStream(internalFile).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 95, out)
        }

        // 2. Lưu vào MediaStore (Pictures/VLSC_Lab7) để hiển thị trong app Images / Photos
        val contentValues = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
            put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(
                    MediaStore.Images.Media.RELATIVE_PATH,
                    "${Environment.DIRECTORY_PICTURES}/VLSC_Lab7"
                )
            }
        }

        val uri = contentResolver.insert(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            contentValues
        )
        uri?.let {
            contentResolver.openOutputStream(it)?.use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 95, out)
            }
        }

        // 3. Hiển thị lên Thumbnail và thông báo
        binding.imgThumbnail.setImageBitmap(bitmap)
        Toast.makeText(
            this,
            "Đã lưu: $fileName (Pictures/VLSC_Lab7 & filesDir)",
            Toast.LENGTH_LONG
        ).show()
    }

    private fun imageProxyToBitmap(image: ImageProxy): Bitmap? {
        val buffer = image.planes[0].buffer
        val bytes = ByteArray(buffer.remaining())
        buffer.get(bytes)

        val options = BitmapFactory.Options().apply { inSampleSize = 2 }
        val original = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
            ?: return null

        val rotation = image.imageInfo.rotationDegrees
        if (rotation == 0) return original

        val matrix = Matrix().apply { postRotate(rotation.toFloat()) }
        return Bitmap.createBitmap(
            original, 0, 0, original.width, original.height, matrix, true
        )
    }

    companion object {
        private const val TAG = "Lab7CameraX"
    }
}