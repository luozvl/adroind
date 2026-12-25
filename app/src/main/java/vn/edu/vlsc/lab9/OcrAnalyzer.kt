package vn.edu.vlsc.lab9
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.common.InputImage
/**
 * Chuy n ImageProxy -> InputImage -> TextRecognizer. ể
 *
 * Invariant: imageProxy.close() ph i đ c g i đúng m t l n cho m i khung hình, ả ượ ọ ộ ầ ỗ
 * k c khi b qua khung, khi thành công và khi th t b i. ể ả ỏ ấ ạ
 *
 * Chi phí m i khung (YUV_420_888, 1920x1080): ỗ
 * - B nh khung: 1920 * 1080 * 1.5 = 3 110 400 byte (~2.97 MiB). ộ ớ
 * - Th i gian: O(W * H) cho chuy n đ i đ nh d ng, do ML Kit th c hi n. ờ ề ỗ ị ạ ự ệ
 * - Analyzer không sao chép khung. InputImage.fromMediaImage ch b c tham chi u. ỉ ọ ế
 *
 * Analyzer không gi tham chi u Activity, ch gi lambda tr v ViewModel. ữ ề ỉ ữ ả ề
 */
@androidx.annotation.OptIn(ExperimentalGetImage::class)
class OcrAnalyzer(
    private val repository: OcrRepository,
    private val shouldProcess: () -> Boolean,
    private val onText: (String) -> Unit,
    private val onError: (Exception) -> Unit
) : ImageAnalysis.Analyzer {
    override fun analyze(imageProxy: ImageProxy) {
        // T m d ng: b khung ngay đ ti t ki m CPU và pin. ạ ừ ỏ ề ề ệ
        if (!shouldProcess()) {
            imageProxy.close()
            return
        }
        val mediaImage = imageProxy.image
        if (mediaImage == null) {
            imageProxy.close()
            return
        }
        val inputImage = InputImage.fromMediaImage(
            mediaImage,
            imageProxy.imageInfo.rotationDegrees
        )
        repository.process(inputImage)
            .addOnSuccessListener { visionText -> onText(visionText.text) }
            .addOnFailureListener { error -> onError(error) }
            .addOnCompleteListener { imageProxy.close() }
    }
}
