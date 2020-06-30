package com.example.siiot_android.Util

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.siiot_android.R
import com.example.siiot_android.data.domain.BankClass
import kotlinx.android.synthetic.main.layout_custom_list_item.view.*

class ListBottomSheetRecyclerView(itemList : ArrayList<BankClass>) : RecyclerView.Adapter<ListBottomSheetRecyclerView.ListBottomViewHolder>(){
    var itemList = itemList
    interface OnBankClick{
        fun  onBankClick(position: Int)
    }
    var mOnBankClick : OnBankClick? = null
    fun setOnBankClick(listener : OnBankClick){
        mOnBankClick = listener
    }

    class ListBottomViewHolder(view : View, mOnBankClick: OnBankClick) : RecyclerView.ViewHolder(view){
        var bank = view.customListTextView as TextView
        init {
            bank.setOnClickListener {
                mOnBankClick.onBankClick(adapterPosition)
            }
        }
    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ListBottomViewHolder {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.layout_custom_list_item, parent, false)

        return ListBottomViewHolder(v, mOnBankClick!!)
    }

    override fun getItemCount(): Int {
        return itemList.size
    }

    override fun onBindViewHolder(holder: ListBottomViewHolder, position: Int) {
        val tempItem = itemList[position]
        holder.bank.text = tempItem.bankName
    }
}