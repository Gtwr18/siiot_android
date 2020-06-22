package com.example.siiot_android.Util.CustomView

import android.content.Context
import android.content.res.TypedArray
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.appcompat.widget.Toolbar
import com.example.siiot_android.R
import kotlinx.android.synthetic.main.layout_top_tab_back.view.*

class CustomTopTabBoth : RelativeLayout{
    lateinit var tab : Toolbar
    lateinit var tabText : TextView
    lateinit var tabBackBtn : ImageView
    lateinit var tabCloseBtn : ImageView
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
        val view = layoutInflater.inflate(R.layout.layout_top_tab_both, this, false)
        addView(view)

        tab = view.findViewById(R.id.topTab)
        tabText = view.findViewById(R.id.topTabText)
        tabBackBtn = view.findViewById(R.id.backBtn)
        tabCloseBtn = view.findViewById(R.id.closeBtn)
    }

    // 만들어 놓은 attrs을 참조합니다.
    private fun getAttrs(attrs: AttributeSet?) {
        val typedArray = context.obtainStyledAttributes(attrs, R.styleable.CustomTopTabBoth)
        setTypeArray(typedArray)
    }

    // 만들어 놓은 attrs을 참조합니다.
    private fun getAttrs(attrs: AttributeSet?, defStyleAttr: Int) {
        val typedArray = context.obtainStyledAttributes(attrs, R.styleable.CustomTopTabBoth, defStyleAttr, 0)
        setTypeArray(typedArray)
    }

    private fun setTypeArray(typedArray: TypedArray) {

        val text = typedArray.getString(R.styleable.CustomTopTabBoth_BothTabText)


        topTabText.text = text
        //onBackPressed
        typedArray.recycle()
    }
}