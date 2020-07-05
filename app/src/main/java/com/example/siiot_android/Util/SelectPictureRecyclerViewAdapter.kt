package com.example.siiot_android.Util

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.siiot_android.R
import kotlinx.android.synthetic.main.recyclerview_item_select_img.view.*

class SelectPictureRecyclerViewAdapter(itemList : ArrayList<String>, selectedList : ArrayList<String>) : RecyclerView.Adapter<SelectPictureRecyclerViewAdapter.SelectPictureViewHolder>(){
    var mData = itemList
    var parentWidth = 0
//    var onFocus = onFocus
    var mList = selectedList

    interface OnClickListener{
        fun onClickListener(v:View,pos:Int)
    }
    var mOnClickListener : OnClickListener? = null
    fun setOnClickListener(listener: OnClickListener){
        mOnClickListener = listener
    }
    class SelectPictureViewHolder(view : View, onClickListener: OnClickListener) : RecyclerView.ViewHolder(view){
        var img = view.selectImg as ImageView
        var mark = view.selectImgMark as ImageView
        var numText = view.selectImgNum as TextView
        init {
            img.setOnClickListener(object : View.OnClickListener{
                override fun onClick(v: View?) {
                    var pos = adapterPosition
                    onClickListener.onClickListener(v!!, pos)
                }
            })
        }
    }



    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SelectPictureRecyclerViewAdapter.SelectPictureViewHolder {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.recyclerview_item_select_img, parent,false)
        parentWidth = parent.width
        var layoutParams = v.layoutParams
        layoutParams.width = (parentWidth * 0.25).toInt()
        layoutParams.height = (parentWidth * 0.25).toInt()
        v.layoutParams = layoutParams
        return SelectPictureViewHolder(v, mOnClickListener!!)
    }

    override fun getItemCount(): Int {
        return mData.size
    }

    override fun onBindViewHolder(holder: SelectPictureViewHolder, position: Int) {
        Glide.with(holder.img)
            .load(mData[position])
            .centerCrop()
            .override((parentWidth * 0.25).toInt())
            .into(holder.img)
        if(mList.contains(mData[position])){
            holder.mark.setImageResource(R.drawable.ic_gallery_on)
            holder.numText.text = (mList.indexOf(mData[position]) + 1).toString()
        }else{
            holder.mark.setImageResource(R.drawable.ic_gallery_off)
            holder.numText.text = ""
        }
//        if(onFocus.contains(position)){
//            holder.img.alpha = 0.1F
//        }else{
//            holder.img.alpha = 1F
//        }
    }
}