package com.example.siiot_android.Util.CustomView

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.widget.TextView
import com.example.siiot_android.R

class MediumFontTextViewActionBlue : TextView{
    private var strokeWidth = 0.75f
    constructor(context: Context) : super(context) {
        init(context)
    }
    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs) {
        init(context)
//        getAttrs(attrs)
    }

    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(context, attrs, defStyleAttr) {
        init(context)
//        getAttrs(attrs, defStyleAttr)
    }

    private fun init(context: Context) {

    }

    override fun onDraw(canvas: Canvas?) {
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = strokeWidth
        setTextColor(resources.getColor(R.color.actionBlue))
        super.onDraw(canvas)
        paint.style = Paint.Style.FILL
        setTextColor(resources.getColor(R.color.actionBlue))
        super.onDraw(canvas)
    }
}