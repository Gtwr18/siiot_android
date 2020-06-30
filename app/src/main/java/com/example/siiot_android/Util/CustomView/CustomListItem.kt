package com.example.siiot_android.Util.CustomView

import android.content.Context
import android.content.res.TypedArray
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.FrameLayout
import android.widget.TextView
import com.example.siiot_android.R

class CustomListItem : FrameLayout {
    lateinit var listText : TextView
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
        val layoutInflateService = Context.LAYOUT_INFLATER_SERVICE
        val layoutInflater = context.getSystemService(layoutInflateService) as LayoutInflater
        val view = layoutInflater.inflate(R.layout.layout_custom_picker_btn, this, false)
        addView(view)

        listText = view.findViewById(R.id.customListTextView)
    }

    // 만들어 놓은 attrs을 참조합니다.
    private fun getAttrs(attrs: AttributeSet?, defStyleAttr: Int) {
        val typedArray = context.obtainStyledAttributes(attrs, R.styleable.CustomListItem, defStyleAttr, 0)
        setTypeArray(typedArray)
    }

    private fun setTypeArray(typedArray: TypedArray) {

        val text = typedArray.getString(R.styleable.CustomListItem_listItemText)

        listText.text = text
    }
}