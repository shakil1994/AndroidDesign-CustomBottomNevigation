package com.blackbirds.nidocr.Helper

import android.content.Context
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.view.View
import com.blackbirds.nidocr.R

class DashedLineView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {

        color = android.graphics.Color.WHITE

        style = Paint.Style.STROKE

        strokeWidth = 2f

        pathEffect = DashPathEffect(
            floatArrayOf(
                8f,
                6f
            ),
            0f
        )
    }

    private val path = Path()

    private var orientation = 0

    init {

        val typedArray = context.obtainStyledAttributes(
            attrs,
            R.styleable.DashedLineView
        )

        orientation = typedArray.getInt(
            R.styleable.DashedLineView_orientation,
            0
        )

        typedArray.recycle()
    }

    override fun onDraw(canvas: Canvas) {

        super.onDraw(canvas)

        path.reset()

        if (orientation == 1) {

            val x = width / 2f

            path.moveTo(x, 0f)

            path.lineTo(
                x,
                height.toFloat()
            )

        } else {

            val y = height / 2f

            path.moveTo(0f, y)

            path.lineTo(
                width.toFloat(),
                y
            )
        }

        canvas.drawPath(
            path,
            paint
        )
    }
}