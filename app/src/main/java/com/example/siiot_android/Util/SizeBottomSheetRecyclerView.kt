package com.example.siiot_android.Util

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.siiot_android.R
import com.example.siiot_android.data.domain.SizeClass
import kotlinx.android.synthetic.main.layout_custom_list_item.view.*

class SizeBottomSheetRecyclerView(itemList : ArrayList<SizeClass>) : RecyclerView.Adapter<SizeBottomSheetRecyclerView.SizeBottomViewHolder>(){
    var itemList = itemList
    interface OnSizeClick{
        fun  onSizekClick(position: Int)
    }
    var mOnSizeClick : OnSizeClick? = null
    fun setOnSizeClick(listener : OnSizeClick){
        mOnSizeClick = listener
    }

    class SizeBottomViewHolder(view : View, mOnsizeClick: OnSizeClick) : RecyclerView.ViewHolder(view){
        var size = view.customListTextView as TextView
        init {
            size.setOnClickListener {
                mOnsizeClick.onSizekClick(adapterPosition)
            }
        }
    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SizeBottomViewHolder {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.layout_custom_list_item, parent, false)

        return SizeBottomViewHolder(v, mOnSizeClick!!)
    }

    override fun getItemCount(): Int {
        return itemList.size
    }

    override fun onBindViewHolder(holder: SizeBottomViewHolder, position: Int) {
        val tempItem = itemList[position]
        holder.size.text = tempItem.name
    }
}