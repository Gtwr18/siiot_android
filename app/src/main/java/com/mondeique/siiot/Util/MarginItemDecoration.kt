package com.mondeique.siiot.Util

import android.graphics.Rect
import android.view.View
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MarginItemDecoration(density : Float) : RecyclerView.ItemDecoration(){
    var density = density

    override fun getItemOffsets(outRect: Rect, view: View, parent: RecyclerView, state: RecyclerView.State) {
        var position = parent.getChildAdapterPosition(view)
        var spanIndex = (view.layoutParams as GridLayoutManager.LayoutParams).spanIndex
        if(spanIndex == 0){
            outRect.left = (16 * density).toInt()
            outRect.right = (8 * density).toInt()
        }else{
            outRect.left = (8 * density).toInt()
            outRect.right = (16 * density).toInt()
        }
    }
}
class DealItemItemDecoration(density : Float) : RecyclerView.ItemDecoration(){
    var density = density

    override fun getItemOffsets(outRect: Rect, view: View, parent: RecyclerView, state: RecyclerView.State) {
        var position = parent.getChildAdapterPosition(view)
        if(position == 0){
            outRect.top = (2 * density).toInt()
        }
    }
}

class FavoriteMarginItemDecoration(density : Float) : RecyclerView.ItemDecoration(){
    var density = density

    override fun getItemOffsets(outRect: Rect, view: View, parent: RecyclerView, state: RecyclerView.State) {
        var position = parent.getChildAdapterPosition(view)
        var spanIndex = (view.layoutParams as GridLayoutManager.LayoutParams).spanIndex
        if(spanIndex == 0){
            outRect.left = (16 * density).toInt()
            outRect.right = (8 * density).toInt()
        }else{
            outRect.left = (8 * density).toInt()
            outRect.right = (16 * density).toInt()
        }
        if(position < 2){
            outRect.top = (16 * density).toInt()
        }
    }
}