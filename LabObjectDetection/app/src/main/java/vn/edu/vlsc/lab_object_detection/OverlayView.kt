package vn.edu.vlsc.lab_object_detection

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import com.google.mlkit.vision.objects.DetectedObject

class OverlayView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private data class Box(
        val source: Rect,
        val label: String,
        val color: Int
    )

    private val boxes = ArrayList<Box>()
    private var imageWidth = 0
    private var imageHeight = 0
    private val mappedRect = RectF()

    private val boxPaint = Paint().apply {
        style = Paint.Style.STROKE
        strokeWidth = 6f
        isAntiAlias = true
    }

    private val labelBgPaint = Paint().apply {
        style = Paint.Style.FILL
        isAntiAlias = true
    }

    private val textPaint = Paint().apply {
        color = Color.WHITE
        textSize = 40f
        isAntiAlias = true
        isFakeBoldText = true
    }

    private val palette = intArrayOf(
        Color.parseColor("#FF6D00"),
        Color.parseColor("#00C853"),
        Color.parseColor("#2962FF"),
        Color.parseColor("#AA00FF"),
        Color.parseColor("#D50000")
    )

    fun update(objects: List<DetectedObject>, imageWidth: Int, imageHeight: Int) {
        val nextBoxes = ArrayList<Box>(objects.size)
        objects.forEachIndexed { index, obj ->
            val best = obj.labels.maxByOrNull { it.confidence }
            val name = best?.text ?: context.getString(R.string.label_unknown)
            val percent = best?.let { (it.confidence * 100f).toInt() } ?: 0
            val trackPrefix = obj.trackingId?.let {
                context.getString(R.string.label_tracking, it)
            } ?: ""
            val text = context.getString(R.string.label_format, trackPrefix, name, percent).trim()
            nextBoxes += Box(
                source = Rect(obj.boundingBox),
                label = text,
                color = palette[index % palette.size]
            )
        }

        val changed = this.imageWidth != imageWidth ||
                this.imageHeight != imageHeight ||
                this.boxes != nextBoxes

        if (changed) {
            this.imageWidth = imageWidth
            this.imageHeight = imageHeight
            boxes.clear()
            boxes.addAll(nextBoxes)
            invalidate()
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (imageWidth == 0 || imageHeight == 0 || boxes.isEmpty()) return

        val scale = maxOf(width / imageWidth.toFloat(), height / imageHeight.toFloat())
        val dx = (width - imageWidth * scale) / 2f
        val dy = (height - imageHeight * scale) / 2f

        for (box in boxes) {
            mappedRect.set(
                box.source.left * scale + dx,
                box.source.top * scale + dy,
                box.source.right * scale + dx,
                box.source.bottom * scale + dy
            )
            boxPaint.color = box.color
            canvas.drawRect(mappedRect, boxPaint)

            val textWidth = textPaint.measureText(box.label)
            val bgHeight = textPaint.textSize + 16f
            val bgTop = (mappedRect.top - bgHeight).coerceAtLeast(0f)

            labelBgPaint.color = box.color
            canvas.drawRect(
                mappedRect.left,
                bgTop,
                mappedRect.left + textWidth + 16f,
                bgTop + bgHeight,
                labelBgPaint
            )
            canvas.drawText(
                box.label,
                mappedRect.left + 8f,
                bgTop + textPaint.textSize,
                textPaint
            )
        }
    }
}