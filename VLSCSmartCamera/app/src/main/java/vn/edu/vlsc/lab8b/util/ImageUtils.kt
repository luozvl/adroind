package vn.edu.vlsc.lab8b.util

import android.graphics.Bitmap
import android.graphics.Matrix
import android.util.Base64
import androidx.camera.core.ImageProxy
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import kotlin.math.max

object ImageUtils {
    private const val MAX_DIMENSION = 1024
    private const val JPEG_QUALITY = 85

    data class EncodedImage(
        val bitmap: Bitmap,
        val base64: String
    )

    suspend fun processImageProxy(imageProxy: ImageProxy):
            EncodedImage = withContext(Dispatchers.IO) {
        val rawBitmap = imageProxy.toBitmap()
        val rotatedBitmap = rotateBitmapIfNeeded(rawBitmap,
            imageProxy.imageInfo.rotationDegrees)
        val scaledBitmap = scaleBitmap(rotatedBitmap, MAX_DIMENSION)

        val outputStream = ByteArrayOutputStream()
        scaledBitmap.compress(Bitmap.CompressFormat.JPEG,
            JPEG_QUALITY, outputStream)
        val jpegBytes = outputStream.toByteArray()
        val base64 = Base64.encodeToString(jpegBytes,
            Base64.NO_WRAP)

        EncodedImage(bitmap = scaledBitmap, base64 = base64)
    }

    private fun rotateBitmapIfNeeded(bitmap: Bitmap,
                                     rotationDegrees: Int): Bitmap {
        if (rotationDegrees == 0) return bitmap
        val matrix = Matrix().apply {
            postRotate(rotationDegrees.toFloat()) }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width,
            bitmap.height, matrix, true) }
    private fun scaleBitmap(bitmap: Bitmap, maxDimension: Int):
            Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        val maxSide = max(width, height)
        if (maxSide <= maxDimension) return bitmap
        val scale = maxDimension.toFloat() / maxSide.toFloat()
        val newWidth = (width * scale).toInt().coerceAtLeast(1)
        val newHeight = (height * scale).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, newWidth,
            newHeight, true)
    }
}