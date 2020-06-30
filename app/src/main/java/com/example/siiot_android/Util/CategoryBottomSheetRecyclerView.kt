package com.example.siiot_android.Util

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.siiot_android.R
import com.example.siiot_android.data.domain.CategoryClass
import kotlinx.android.synthetic.main.layout_custom_list_item.view.*

class CategoryBottomSheetRecyclerView(itemList : ArrayList<CategoryClass>) : RecyclerView.Adapter<CategoryBottomSheetRecyclerView.CategoryBottomViewHolder>(){
    var itemList = itemList
    interface OnCategoryClick{
        fun  onCategorykClick(position: Int)
    }
    var mOnBankClick : OnCategoryClick? = null
    fun setOnCategoryClick(listener : OnCategoryClick){
        mOnBankClick = listener
    }

    class CategoryBottomViewHolder(view : View, mOnBankClick: OnCategoryClick) : RecyclerView.ViewHolder(view){
        var category = view.customListTextView as TextView
        init {
            category.setOnClickListener {
                mOnBankClick.onCategorykClick(adapterPosition)
            }
        }
    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoryBottomViewHolder {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.layout_custom_list_item, parent, false)

        return CategoryBottomViewHolder(v, mOnBankClick!!)
    }

    override fun getItemCount(): Int {
        return itemList.size
    }

    override fun onBindViewHolder(holder: CategoryBottomViewHolder, position: Int) {
        val tempItem = itemList[position]
        holder.category.text = tempItem.name
    }
}