package com.mondeique.siiot.Activities.Main

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.mondeique.siiot.R
import com.mondeique.siiot.Util.SiiotUtils
import com.mondeique.siiot.data.domain.MainProductClass
import kotlinx.android.synthetic.main.layout_recyclerview_product.view.*

class MainRecyclerViewAdapter (itemList : ArrayList<MainProductClass>) : RecyclerView.Adapter<MainRecyclerViewAdapter.MainRecyclerViewHolder>(){
    var mData = itemList
    var parentWidth = 0
    var density = 0F
    interface OnMainItemClick{
        fun onMainItemClick(pos : Int)
    }
    var mOnMainItemClick : OnMainItemClick? = null
    fun setOnMainItemClick(listener : OnMainItemClick){
        mOnMainItemClick = listener
    }
    class MainRecyclerViewHolder(view: View, mListener: OnMainItemClick) : RecyclerView.ViewHolder(view){
        val itemBox = view.productItemBox as ConstraintLayout
        val img = view.productItemImage as ImageView
        val name = view.productItemName as TextView
        val price = view.productItemPrice as TextView
        val soldBackground = view.soldBackground as View
        val soldText = view.soldText as TextView
        val isReceipt = view.productIsReceipt as TextView

        init {
            itemBox.setOnClickListener {
                mListener.onMainItemClick(adapterPosition)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MainRecyclerViewHolder {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.layout_recyclerview_product, parent, false)
        var layoutParameter = v.layoutParams
        layoutParameter.width = (parent.width * 0.433).toInt()
        v.requestLayout()
        parentWidth = parent.width
        density = parent.resources.displayMetrics.density
        return MainRecyclerViewHolder(v, mOnMainItemClick!!)
    }

    override fun getItemCount(): Int {
        return mData.size
    }

    override fun onBindViewHolder(holder: MainRecyclerViewHolder, position: Int) {
        var tempData = mData[position]
        if(tempData.hasReceipt){
            holder.isReceipt.visibility = View.VISIBLE
        }else{
            holder.isReceipt.visibility = View.GONE
        }
        if (tempData.sold){
            holder.soldBackground.visibility = View.VISIBLE
            holder.soldText.visibility = View.VISIBLE
        }else{
            holder.soldBackground.visibility = View.GONE
            holder.soldText.visibility = View.GONE
        }
        var layoutP = holder.img.layoutParams as ConstraintLayout.LayoutParams
        layoutP.width = (parentWidth * 0.433).toInt()
        layoutP.height = layoutP.width
        holder.img.requestLayout()
        var roundcorner = RoundedCorners((5 * density).toInt())
        Glide.with(holder.itemBox)
            .load(tempData.thumbnailImageUrl)
            .override(layoutP.width, layoutP.height)
            .transforms(CenterCrop(), roundcorner)
            .into(holder.img)
        holder.name.text = tempData.name
        holder.price.text = SiiotUtils.changePriceFormat(tempData.price)
    }

    override fun getItemViewType(position: Int): Int {
        return super.getItemViewType(position)
    }
}