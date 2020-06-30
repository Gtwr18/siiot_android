package com.example.siiot_android.Util

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.RecyclerView
import com.example.siiot_android.data.domain.ColorClass
import de.hdodenhof.circleimageview.CircleImageView
import kotlinx.android.synthetic.main.layout_recyclerview_color.view.*



class ColorBottomSheetRecyclerView(itemList : ArrayList<ColorClass>) : RecyclerView.Adapter<ColorBottomSheetRecyclerView.ColorBottomViewHolder>(){
    var itemList = itemList
    interface OnColorClick{
        fun  onCategorykClick(position: Int)
    }
    var mOnColorClick : OnColorClick? = null
    fun setOnColorClick(listener : OnColorClick){
        mOnColorClick = listener
    }

    class ColorBottomViewHolder(view : View, mOnColorClick: OnColorClick) : RecyclerView.ViewHolder(view){
        var name = view.colorItemName as TextView
        var img = view.colorItemImg as CircleImageView
        var item = view.colorItem as ConstraintLayout
        init {
            item.setOnClickListener {
                mOnColorClick.onCategorykClick(adapterPosition)
            }
        }
    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ColorBottomViewHolder {
        val v = LayoutInflater.from(parent.context).inflate(com.example.siiot_android.R.layout.layout_recyclerview_color, parent, false)

        return ColorBottomViewHolder(v, mOnColorClick!!)
    }

    override fun getItemCount(): Int {
        return itemList.size
    }

    override fun onBindViewHolder(holder: ColorBottomViewHolder, position: Int) {
        val tempItem = itemList[position]
        holder.name.text = tempItem.color
        val color = ColorDrawable(Color.parseColor(tempItem.colorCode))
        holder.img.setImageDrawable(color)
    }
}