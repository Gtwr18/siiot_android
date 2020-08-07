package com.mondeique.siiot.Activities.CommonPage

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.mondeique.siiot.R
import com.mondeique.siiot.Util.SiiotUtils
import com.mondeique.siiot.data.domain.StoreItemClass
import kotlinx.android.synthetic.main.layout_recyclerview_store_item.view.*

class StoreRecyclerViewAdapter(itemList : ArrayList<StoreItemClass>) : RecyclerView.Adapter<StoreRecyclerViewAdapter.StoreViewHolder>(){
    val mData = itemList
    var density = 0F

    interface OnStoreItemClick{
        fun onStoreItemClick(position: Int)
    }
    var mOnStoreItemClick : OnStoreItemClick? = null
    fun setOnStoreItemClick(mListener : OnStoreItemClick){
        mOnStoreItemClick = mListener
    }

    class StoreViewHolder(view : View, OnStoreItemClick : OnStoreItemClick) : RecyclerView.ViewHolder(view){
        val img = view.storeItemImg as ImageView
        val box = view.storeItemBox as ConstraintLayout
        val itemName = view.storeItemName as TextView
        val date = view.storeItemDate as TextView
        val viewCounts = view.storeItemViewCounts as TextView
        val price = view.storeItemPrice as TextView
        val heartCounts = view.storeItemHeartCounts as TextView
        val soldText =view.storeItemSoldTextView as ConstraintLayout
        init {
            box.setOnClickListener {
                OnStoreItemClick.onStoreItemClick(adapterPosition)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StoreViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.layout_recyclerview_store_item, parent, false)
        density = parent.resources.displayMetrics.density

        return StoreViewHolder(view, mOnStoreItemClick!!)
    }

    override fun getItemCount(): Int {
        return mData.size
    }

    override fun onBindViewHolder(holder: StoreViewHolder, position: Int) {
        val tempData = mData[position]
        holder.date.text = tempData.uploadedAt
        holder.itemName.text = tempData.name
        holder.price.text = SiiotUtils.changePriceFormat(tempData.price.toString().toInt())
        holder.heartCounts.text = tempData.heartCount.toString()
        holder.viewCounts.text = tempData.viewCount.toString()
        Glide.with(holder.itemName)
            .load(tempData.thumbnailImageUrl)
            .transform(RoundedCorners((5*density).toInt()))
            .into(holder.img)
        if(tempData.isSold){
            holder.soldText.visibility = View.VISIBLE
        }
    }
}