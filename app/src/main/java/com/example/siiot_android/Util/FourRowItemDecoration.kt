package com.example.siiot_android.Util

import android.graphics.Rect
import androidx.recyclerview.widget.RecyclerView

class FourRowRecyclerViewItemDecoration(density: Float) : RecyclerView.ItemDecoration(){
    val density = density
    override fun getItemOffsets(outRect: Rect, itemPosition: Int, parent: RecyclerView) {
        when (itemPosition%4) {
            0 -> {
                outRect.left = 0
                outRect.right = (0.5 * density).toInt()
                outRect.bottom = (1 * density).toInt()
            }
            1 -> {
                outRect.left = (0.5 * density).toInt()
                outRect.right = (0.5 * density).toInt()
                outRect.bottom = (1 * density).toInt()
            }
            2 -> {
                outRect.left = (0.5 * density).toInt()
                outRect.right = (0.5 * density).toInt()
                outRect.bottom = (1 * density).toInt()
            }
            4->{
                outRect.left = (0.5 * density).toInt()
                outRect.right = 0
                outRect.bottom = (1 * density).toInt()
            }
        }
//        if((itemPosition/2) == 0){
//            outRect.top = (0 * density).toInt()
//        }
    }
}