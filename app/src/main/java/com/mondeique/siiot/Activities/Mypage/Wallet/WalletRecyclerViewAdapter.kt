package com.mondeique.siiot.Activities.Mypage.Wallet

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.mondeique.siiot.R
import com.mondeique.siiot.Util.SiiotUtils
import com.mondeique.siiot.data.domain.WalletItemClass
import kotlinx.android.synthetic.main.layout_recyclerview_item_wallet.view.*

class WalletRecyclerViewAdapter(itemList : ArrayList<WalletItemClass>) : RecyclerView.Adapter<WalletRecyclerViewAdapter.WalletViewHolder>(){
    val mData = itemList
    var density = 0F
//    interface OnWalletItemClick{
//        fun onWalletItemClick(position: Int)
//    }
//    var mOnWalletItemClickListener : OnWalletItemClick? = null
//    fun setOnWalletItemClickListener(listener : OnWalletItemClick){
//        mOnWalletItemClickListener = listener
//    }



    class WalletViewHolder(view : View) : RecyclerView.ViewHolder(view){
        val itemImage = view.walletItemImg as ImageView
        val itemName = view.walletItemName as TextView
        val itemPrice = view.walletItemPrice as TextView
        val dateAndStatus = view.walletItemDateAndStatus as TextView
        val buyerName = view.walletItemBuyer as TextView
//        init {
//            itemImage.setOnClickListener {
//                mListener.onWalletItemClick(adapterPosition)
//            }
//        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WalletViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.layout_recyclerview_item_wallet, parent, false)
        density = parent.context.resources.displayMetrics.density
        return WalletViewHolder(view)
    }

    override fun getItemCount(): Int {
        return mData.size
    }

    override fun onBindViewHolder(holder: WalletViewHolder, position: Int) {
        val tempData = mData[position]
        Glide.with(holder.buyerName)
            .load(tempData.thumbnailImageUrl)
            .transform(RoundedCorners((density * 5).toInt()))
            .into(holder.itemImage)
        holder.buyerName.text = tempData.buyerNickname
        holder.itemName.text = tempData.name
        holder.itemPrice.text = SiiotUtils.changePriceFormat(tempData.amount)
        if(tempData.settledDate == null){
            holder.dateAndStatus.text = "정산예정일 ${tempData.scheduledDate} | 정산 대기중"
        }else{
            holder.dateAndStatus.text = "정산일 ${tempData.settledDate} | 정산 완료"
        }
    }
}