package com.mondeique.siiot.Activities.Chat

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
import com.mondeique.siiot.Util.Token
import com.mondeique.siiot.data.domain.ChatRoomItem
import de.hdodenhof.circleimageview.CircleImageView
import kotlinx.android.synthetic.main.layout_recyclerview_item_chat_room.view.*

class ChatRoomRecyclerViewAdapter(itemList : ArrayList<ChatRoomItem>) : RecyclerView.Adapter<ChatRoomRecyclerViewAdapter.ChatRoomViewHolder>(){
    val mData = itemList
    var density = 0F
    interface ChatRoomItemClick{
        fun onChackRoomItemClick(position: Int)
    }
    var mChatRoomItemClick : ChatRoomItemClick? = null
    fun setChatRoomItemClick(listener : ChatRoomItemClick){
        mChatRoomItemClick = listener
    }

    class ChatRoomViewHolder(view : View, chatRoomItemClick : ChatRoomItemClick) : RecyclerView.ViewHolder(view) {
        val box = view.chatRoomBox as ConstraintLayout
        val thirdPartyImg = view.chatRoomThirdPartyImg as CircleImageView
        val itemImg = view.chatRoomItemImage as ImageView
        val itemName = view.chatRoomItemName as TextView
        val lastMsg = view.chatRoomLastMsg as TextView
        val thirdPartyName = view.chatRoomThirdPartyName as TextView
        val unreadCount = view.chatRoomUnreadCount as ConstraintLayout
        val unreadCountText = view.chatRoomUnreadCountText as TextView
        val roomDate = view.chatRoomDate as TextView
        init {
            box.setOnClickListener {
                chatRoomItemClick.onChackRoomItemClick(adapterPosition)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatRoomViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.layout_recyclerview_item_chat_room, parent, false)
        density = parent.context.resources.displayMetrics.density

        return ChatRoomViewHolder(view, mChatRoomItemClick!!)
    }

    override fun getItemCount(): Int {
        return mData.size
    }

    override fun onBindViewHolder(holder: ChatRoomViewHolder, position: Int) {
        val tempData = mData[position]
        if(Token.id == tempData.seller.id){
            Glide.with(holder.thirdPartyName)
                .load(tempData.buyer.profileImg)
                .into(holder.thirdPartyImg)
            holder.thirdPartyName.text = tempData.buyer.name
        }else{
            Glide.with(holder.thirdPartyName)
                .load(tempData.seller.profileImg)
                .into(holder.thirdPartyImg)
            holder.thirdPartyName.text = tempData.seller.name
        }

        Glide.with(holder.thirdPartyName)
            .load(tempData.product.imageUrl)
            .transform(RoundedCorners((density * 5).toInt()))
            .into(holder.itemImg)
        holder.itemName.text = tempData.product.name
        holder.roomDate.text = tempData.updatedAt

        if (tempData.unreadCount != 0){
            holder.unreadCount.visibility = View.VISIBLE
            holder.unreadCountText.text = tempData.unreadCount.toString()
        }else{
            holder.unreadCount.visibility = View.GONE
        }
        holder.lastMsg.text = tempData.lastMsg
    }
}