package com.mondeique.siiot.Activities.Mypage

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.mondeique.siiot.R
import com.mondeique.siiot.data.domain.NoticeListClass
import kotlinx.android.synthetic.main.layout_recyclerview_item_notice_list.view.*

class NoticeRecyclerViewAdapter(itemList : ArrayList<NoticeListClass>) : RecyclerView.Adapter<NoticeRecyclerViewAdapter.NoticeListViewHolder>(){
    val mData = itemList

    interface OnNoticeItemClick{
        fun onNoticeItemClick(position: Int)
    }
    var mOnNoticeItemClick : OnNoticeItemClick? = null
    fun setOnNoticeItemClick(listener : OnNoticeItemClick){
        mOnNoticeItemClick = listener
    }

    class NoticeListViewHolder(view:View, mListener : OnNoticeItemClick) : RecyclerView.ViewHolder(view){
        val box = view.noticeListItemBox as LinearLayout
        val itemName = view.noticeListItemName as TextView
        val itemDate = view.noticeListItemDate as TextView
        init {
            box.setOnClickListener{
                mListener.onNoticeItemClick(adapterPosition)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoticeListViewHolder {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.layout_recyclerview_item_notice_list, parent, false)
        return NoticeListViewHolder(v, mOnNoticeItemClick!!)
    }

    override fun getItemCount(): Int {
        return mData.size
    }

    override fun onBindViewHolder(holder: NoticeListViewHolder, position: Int) {
        val tempData = mData[position]
        holder.itemName.text = tempData.title
        holder.itemDate.text = tempData.uploadedAt
    }
}