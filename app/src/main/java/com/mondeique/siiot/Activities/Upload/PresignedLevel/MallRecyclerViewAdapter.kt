package com.mondeique.siiot.Activities.Upload.PresignedLevel

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.mondeique.siiot.R
import com.mondeique.siiot.data.domain.ShoppingMallItem
import de.hdodenhof.circleimageview.CircleImageView
import kotlinx.android.synthetic.main.layout_recyclerview_mall_list.view.*

class MallRecyclerViewAdapter(itemList : ArrayList<ShoppingMallItem>) : RecyclerView.Adapter<MallRecyclerViewAdapter.MallRecyclerViewHolder>(){
    val itemList = itemList
    var mOnMallClick : OnMallClick? = null

    interface OnMallClick{
        fun onMallClick(position : Int, view : View)
    }
    fun setOnMallClick(mListener : OnMallClick){
        mOnMallClick = mListener
    }

    inner class MallRecyclerViewHolder(view: View, mListener: OnMallClick) : RecyclerView.ViewHolder(view){
        val shopImg = view.mallImage as CircleImageView
        val shopName = view.mallName as TextView
        val checkBtn = view.mallCheckIcon as ImageView
        init {
            view.setOnClickListener {
                var position = adapterPosition
                mListener.onMallClick(position, view)
//                this@MallRecyclerViewAdapter.notifyDataSetChanged()
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MallRecyclerViewHolder {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.layout_recyclerview_mall_list, parent, false)
        return MallRecyclerViewHolder(v,mOnMallClick!!)
    }

    override fun getItemCount(): Int {
        return itemList.size
    }

    override fun onBindViewHolder(holder: MallRecyclerViewHolder, position: Int) {
        val tempItem = itemList[position]
        Glide.with(holder.shopName)
            .load(tempItem.mallImg)
            .into(holder.shopImg)
        holder.shopName.text = tempItem.name
        if(!tempItem.isSelected){
            holder.checkBtn.setImageResource(R.drawable.ic_check_off)
        }else{
            holder.checkBtn.setImageResource(R.drawable.ic_check_on)
        }
    }
}