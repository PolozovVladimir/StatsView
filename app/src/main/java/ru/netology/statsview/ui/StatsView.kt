package ru.netology.statsview.ui

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import androidx.core.content.withStyledAttributes
import ru.netology.statsview.R
import ru.netology.statsview.utils.AndroidUtils
import kotlin.math.*
import kotlin.random.Random

class StatsView @JvmOverloads constructor(
    context: Context,
    attributeSet: AttributeSet? = null,
    defStyleAttr: Int = 0,
    defStyleRes: Int = 0,
) : View(
    context,
    attributeSet,
    defStyleAttr,
    defStyleRes,
) {
    private var textSize = AndroidUtils.dp(context, 20).toFloat()
    private var lineWidth = AndroidUtils.dp(context, 5)
    private var colors = emptyList<Int>()

    init {
        context.withStyledAttributes(attributeSet, R.styleable.StatsView) {
            textSize = getDimension(R.styleable.StatsView_textSize, textSize)
            lineWidth = getDimension(R.styleable.StatsView_lineWidth, lineWidth.toFloat()).toInt()
            colors = listOf(
                getColor(R.styleable.StatsView_color1, generateRandomColor()),
                getColor(R.styleable.StatsView_color2, generateRandomColor()),
                getColor(R.styleable.StatsView_color3, generateRandomColor()),
                getColor(R.styleable.StatsView_color4, generateRandomColor()),
            )
        }
    }

    var data: List<Float> = emptyList()
        set(value) {
            field = value
            invalidate()
        }

    var progress: Float = 0f
        set(value) {
            field = value
            invalidate()
        }

    var rotationAngle: Float = 0f
        set(value) {
            field = value
            invalidate()
        }

    private var radius = 0F
    private var center = PointF()
    private var oval = RectF()

    private val segmentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        strokeWidth = lineWidth.toFloat()
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.BUTT
    }

    private val capPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = this@StatsView.textSize
        style = Paint.Style.FILL
        textAlign = Paint.Align.CENTER
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        radius = min(w, h) / 2F - lineWidth
        center = PointF(w / 2F, h / 2F)
        oval = RectF(
            center.x - radius,
            center.y - radius,
            center.x + radius,
            center.y + radius,
        )
    }

    override fun onDraw(canvas: Canvas) {
        if (data.isEmpty()) {
            return
        }

        val total = data.sum()
        val fontMetrics = textPaint.fontMetrics
        val verticalOffset = (fontMetrics.ascent + fontMetrics.descent) / 2

        if (total == 0f) {
            canvas.drawText(
                "0%",
                center.x,
                center.y - verticalOffset,
                textPaint
            )
            return
        }

        canvas.drawText(
            "%.2f%%".format(100f),
            center.x,
            center.y - verticalOffset,
            textPaint,
        )

        val proportions = data.map { it / total }
        var startAngle = -90F
        var totalDrawnAngle = 0f
        val totalAngle = 360f

        canvas.save()
        canvas.rotate(rotationAngle, center.x, center.y)

        if (proportions.size == 1 && proportions[0] == 1f) {
            segmentPaint.strokeCap = Paint.Cap.ROUND
            segmentPaint.color = colors.first()
            canvas.drawArc(oval, startAngle, totalAngle * progress, false, segmentPaint)
        } else {
            for (i in proportions.indices) {
                val proportion = proportions[i]
                val color = colors.getOrElse(i) { generateRandomColor() }
                segmentPaint.color = color
                capPaint.color = color

                val angle = if (i == proportions.lastIndex) {
                    totalAngle - totalDrawnAngle
                } else {
                    proportion * totalAngle
                }

                val currentAngle = angle * progress

                canvas.drawArc(oval, startAngle, currentAngle, false, segmentPaint)

                val startRadians = Math.toRadians(startAngle.toDouble())
                val startX = center.x + radius * cos(startRadians).toFloat()
                val startY = center.y + radius * sin(startRadians).toFloat()
                canvas.drawCircle(startX, startY, lineWidth / 2f, capPaint)

                if (currentAngle > 0) {
                    val endAngle = startAngle + currentAngle
                    val endRadians = Math.toRadians(endAngle.toDouble())
                    val endX = center.x + radius * cos(endRadians).toFloat()
                    val endY = center.y + radius * sin(endRadians).toFloat()
                    canvas.drawCircle(endX, endY, lineWidth / 2f, capPaint)
                }

                startAngle += angle
                totalDrawnAngle += angle
            }
        }

        canvas.restore()
    }

    private fun generateRandomColor() = Random.nextInt(0xFF000000.toInt(), 0xFFFFFFFF.toInt())
}