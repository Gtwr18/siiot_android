package com.example.siiot_android.Activities.Favorite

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
import com.example.siiot_android.R
import com.example.siiot_android.Util.SiiotUtils
import com.example.siiot_android.data.domain.MainProductClass
import kotlinx.android.synthetic.main.layout_recyclerview_product_edit.view.*

class FavoriteEditRecyclerViewAdapter(itemList : ArrayList<MainProductClass>) : RecyclerView.Adapter<FavoriteEditRecyclerViewAdapter.FavoriteEditRecyclerViewHolder>(){
    var mData = itemList
    var parentWidth = 0
    var density = 0F

    var mOnEditClickListener : OnEditClickListener? = null
    interface OnEditClickListener{
        fun onEditClickListener(position : Int)
    }
    fun setOnEditClickListener(listener : OnEditClickListener){
        mOnEditClickListener = listener
    }

    class FavoriteEditRecyclerViewHolder(view : View, listener : OnEditClickListener) : RecyclerView.ViewHolder(view){
        val itemBox = view.editProductItemBox as ConstraintLayout
        val image = view.editProductItemImage as ImageView
        val editName = view.editProductItemName as TextView
        val price = view.editProductItemPrice as TextView
        val receipt = view.editProductIsReceipt as TextView
        val soldBackground = view.editSoldBackground as View
        val soldTextView = view.editSoldText as TextView
        val checkBox = view.editProductCheckBox as ImageView
        init {
            itemBox.setOnClickListener {
                listener.onEditClickListener(adapterPosition)
            }
        }
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): FavoriteEditRecyclerViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.layout_recyclerview_product_edit, parent, false)
        var layoutParameter = view.layoutParams
        layoutParameter.width = (parent.width * 0.433).toInt()
        view.requestLayout()
        parentWidth = parent.width
        density = parent.resources.displayMetrics.density

        return FavoriteEditRecyclerViewHolder(view, mOnEditClickListener!!)
    }

    override fun getItemCount(): Int {
        return mData.size
    }

    override fun onBindViewHolder(holder: FavoriteEditRecyclerViewHolder, position: Int) {
        var tempData = mData[position]

        if(tempData.hasReceipt){
            holder.receipt.visibility = View.VISIBLE
        }
        if (tempData.sold){
            holder.soldBackground.visibility = View.VISIBLE
            holder.soldTextView.visibility = View.VISIBLE
        }
        var layoutP = holder.image.layoutParams as ConstraintLayout.LayoutParams
        layoutP.width = (parentWidth * 0.433).toInt()
        layoutP.height = layoutP.width
        holder.image.requestLayout()
        var roundcorner = RoundedCorners((5 * density).toInt())
        Glide.with(holder.itemBox)
            .load(tempData.thumbnailImageUrl)
            .override(layoutP.width, layoutP.height)
            .transforms(CenterCrop(), roundcorner)
            .into(holder.image)
        holder.editName.text = tempData.name
        holder.price.text = SiiotUtils.changePriceFormat(tempData.price)
        if(tempData.onEdit){
            holder.checkBox.setImageResource(R.drawable.ic_edit_check_on)
            if(!tempData.sold){
                holder.soldBackground.visibility = View.VISIBLE
            }
        }else{
            holder.checkBox.setImageResource(R.drawable.ic_check_off)
            if(!tempData.sold){
                holder.soldBackground.visibility = View.GONE
            }
        }

    }
}