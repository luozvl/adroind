package vn.edu.vlsc.lab9
import com.google.android.gms.tasks.Task
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.Text
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.TextRecognizer
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
/**
 * B c TextRecognizer c a ML Kit. ọ ủ
 * Mô hình bundled n m trong APK, ch y hoàn toàn offline. ằ ạ
 * Đ ph c t p: process() là O(1) v phía app; ph n suy lu n do ML Kit th c hi n. ộ ứ ạ ề ầ ậ ự ệ
 * Chi phí RAM: m t instance TextRecognizer gi mô hình trong b nh khi đang ho t đ ng. ộ ữ ộ ớ ạ ộ
 */
class OcrRepository {
    private val recognizer: TextRecognizer =
        TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    fun process(image: InputImage): Task<Text> = recognizer.process(image)
    fun close() {
        recognizer.close()
    }
}