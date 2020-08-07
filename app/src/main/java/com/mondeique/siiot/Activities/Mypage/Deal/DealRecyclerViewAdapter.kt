package com.mondeique.siiot.Activities.Mypage.Deal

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
import com.mondeique.siiot.data.domain.DealItemClass
import kotlinx.android.synthetic.main.layout_recyclerview_deal_item.view.*

class DealRecyclerViewAdapter(itemList : ArrayList<DealItemClass>) : RecyclerView.Adapter<DealRecyclerViewAdapter.BaseDealItemViewHolder>(){
    val mData = itemList

    var density = 0F

    class BaseDealItemViewHolder(view : View, puchasedClickEvent : PurchasedClickEvent) : RecyclerView.ViewHolder(view){
        val itemImage = view.dealItemImg as ImageView
        val status = view.dealItemStatus as TextView
        val createdAt = view.dealItemCreatedAt as TextView
        val itemName = view.dealItemName as TextView
        val itemPrice = view.dealItemPrice as TextView
        val itemOtherPartyName = view.dealItemOtherPartyName as TextView
        val itemCompleteImg = view.imageView20 as ImageView
        val itemCompleteView = view.dealItemCompleteTextView as ConstraintLayout
        val itemCompleteText = view.dealItemCompleteText as TextView
        private val box = view.dealItem as ConstraintLayout
        init {
            box.setOnClickListener {
                puchasedClickEvent.puchasedClickEvent(adapterPosition)
            }
        }
    }
    interface PurchasedClickEvent{
        fun puchasedClickEvent(position : Int)
    }
    var mPurchasedClickEvent : PurchasedClickEvent? = null
    fun setPurchasedClickEvent(mListener : PurchasedClickEvent){
        mPurchasedClickEvent = mListener
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseDealItemViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.layout_recyclerview_deal_item, parent, false)
        density = parent.resources.displayMetrics.density
        return BaseDealItemViewHolder(
            view,
            mPurchasedClickEvent!!
        )
    }

    override fun getItemCount(): Int {
        return mData.size
    }

    override fun onBindViewHolder(holder: BaseDealItemViewHolder, position: Int) {
        val tempData = mData[position]
        Glide.with(holder.itemName)
            .load(tempData.thumbnailImageUrl)
            .transform(RoundedCorners((5*density).toInt()))
            .into(holder.itemImage)
        holder.createdAt.text = tempData.createdAt
        holder.itemName.text = tempData.name
        holder.itemOtherPartyName.text =tempData.otherPartyNickname
        holder.itemPrice.text = SiiotUtils.changePriceFormat(tempData.price)
        when(tempData.status){
            "승인 대기중" -> {
                holder.status.text = "승인 대기중"
            }
            "배송 준비중" -> {
                holder.status.text = "배송 대기중"
            }
            "배송 중" -> {
                holder.status.text = "배송중"
            }
            "거래 완료" -> {
                holder.status.apply {
                    text = "거래 완료"
                    setBackgroundResource(R.drawable.gray200_roundcorner_stroke)
                    setTextColor(resources.getColor(R.color.gray200))
                }
                holder.itemCompleteView.visibility = View.VISIBLE
            }
            "거래 취소" -> {
                holder.status.apply {
                    text = "거래 취소"
                    setBackgroundResource(R.drawable.gray200_roundcorner_stroke)
                    setTextColor(resources.getColor(R.color.gray200))
                }
                holder.itemCompleteImg.setImageResource(R.drawable.ic_refused)
                holder.itemCompleteText.text = "거래 취소"
                holder.itemCompleteView.visibility = View.VISIBLE
            }
            "판매자 거절" -> {
                holder.status.apply {
                    text = "판매자 거절"
                    setBackgroundResource(R.drawable.gray200_roundcorner_stroke)
                    setTextColor(resources.getColor(R.color.gray200))
                }
                holder.itemCompleteImg.setImageResource(R.drawable.ic_refused)
                holder.itemCompleteText.text = "판매자 거절"
                holder.itemCompleteView.visibility = View.VISIBLE
            }
        }
    }
}