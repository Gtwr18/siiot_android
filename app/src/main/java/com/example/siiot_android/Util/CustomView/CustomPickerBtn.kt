package com.example.siiot_android.Util.CustomView

import android.content.Context
import android.content.res.TypedArray
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.ImageView
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import com.example.siiot_android.R

class CustomPickerBtn : ConstraintLayout {
    lateinit var pickerBox : ConstraintLayout
    lateinit var pickerText : TextView
    lateinit var pickerArrow : ImageView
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
        val view = layoutInflater.inflate(R.layout.layout_custom_picker_btn, this, false)
        addView(view)

        pickerBox = view.findViewById(R.id.pickerBtn)
        pickerText = view.findViewById(R.id.pickerText)
        pickerArrow = view.findViewById(R.id.pickerArrow)
    }

    // 만들어 놓은 attrs을 참조합니다.
    private fun getAttrs(attrs: AttributeSet?) {
        val typedArray = context.obtainStyledAttributes(attrs, R.styleable.CustomPickerBtn)
        setTypeArray(typedArray)
    }

    // 만들어 놓은 attrs을 참조합니다.
    private fun getAttrs(attrs: AttributeSet?, defStyleAttr: Int) {
        val typedArray = context.obtainStyledAttributes(attrs, R.styleable.CustomPickerBtn, defStyleAttr, 0)
        setTypeArray(typedArray)
    }

    private fun setTypeArray(typedArray: TypedArray) {

        val background = typedArray.getResourceId(R.styleable.CustomPickerBtn_pickerBg, R.drawable.gray200_roundcorner_stroke)
        val text = typedArray.getString(R.styleable.CustomPickerBtn_pickerText)

        val textColor = typedArray.getResourceId(R.styleable.CustomPickerBtn_pickerTextColor, R.color.gray300)


        pickerText.text = text
        pickerText.setTextColor(resources.getColor(textColor))
        pickerBox.setBackgroundResource(background)
        typedArray.recycle()

    }
    fun changeText(text : String){
        pickerText.text = text
    }
    fun setColorActionBlue(){
        pickerBox.setBackgroundResource(R.drawable.actionblue_roundcorner_5_stroke)
        pickerText.setTextColor(resources.getColor(R.color.gray700))
        pickerArrow.setImageResource(R.drawable.ic_icon_arrow_actionblue)
    }
    fun setColorGray(){
        pickerBox.setBackgroundResource(R.drawable.actionblue_roundcorner_5_stroke)
        pickerText.setTextColor(resources.getColor(R.color.gray300))
        pickerArrow.setImageResource(R.drawable.ic_icon_arrow)
    }
}