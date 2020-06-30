package com.example.siiot_android.Util.CustomView

import android.content.Context
import android.content.res.TypedArray
import android.graphics.Color
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import com.example.siiot_android.R

class CustomBottomBtn : ConstraintLayout{
    lateinit var CustomTextView : TextView
    constructor(context: Context) : super(context) {
        init(context)
    }

    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs) {
        init(context)
        getAttrs(attrs)
    }

    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(context, attrs, defStyleAttr) {
        init(context)
        getAttrs(attrs, defStyleAttr)
    }

    private fun init(context: Context) {
        val layoutInflateService = Context.LAYOUT_INFLATER_SERVICE
        val layoutInflater = context.getSystemService(layoutInflateService) as LayoutInflater
        val view = layoutInflater.inflate(R.layout.round_button_layout, this, false)
        addView(view)

        CustomTextView = view.findViewById(R.id.baseButton)
    }

    // 만들어 놓은 attrs을 참조합니다.
    private fun getAttrs(attrs: AttributeSet?) {
        val typedArray = context.obtainStyledAttributes(attrs, R.styleable.CustomBottomBtn)
        setTypeArray(typedArray)
    }

    // 만들어 놓은 attrs을 참조합니다.
    private fun getAttrs(attrs: AttributeSet?, defStyleAttr: Int) {
        val typedArray = context.obtainStyledAttributes(attrs, R.styleable.CustomBottomBtn, defStyleAttr, 0)
        setTypeArray(typedArray)
    }

    private fun setTypeArray(typedArray: TypedArray) {

        val background = typedArray.getResourceId(R.styleable.CustomBottomBtn_bg, R.drawable.gray800_roundcorner_background)
        val text = typedArray.getString(R.styleable.CustomBottomBtn_text)

        val textColor = typedArray.getResourceId(R.styleable.CustomBottomBtn_textColor, R.color.white)


        CustomTextView.text = text
        CustomTextView.setTextColor(resources.getColor(textColor))
        CustomTextView.setBackgroundResource(background)
        typedArray.recycle()

    }
    fun changeText(text : String){
        CustomTextView.text = text
    }
    fun setColorActionBlue(){
        CustomTextView.setBackgroundResource(R.drawable.actionblue_roundcorner_5_background)
        CustomTextView.setTextColor(Color.WHITE)
    }
    fun setColorWhite(){
        CustomTextView.setBackgroundResource(R.drawable.actionblue_roundcorner_5_stroke)
        CustomTextView.setTextColor(resources.getColor(R.color.actionBlue))
    }
    fun setColorGray(){
        CustomTextView.setBackgroundResource(R.drawable.gray200_roundcorner_background)
        CustomTextView.setTextColor(resources.getColor(R.color.white))
    }
}