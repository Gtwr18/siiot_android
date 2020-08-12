package com.mondeique.siiot.Activities.Chat

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.mondeique.siiot.R
import de.hdodenhof.circleimageview.CircleImageView
import kotlinx.android.synthetic.main.layout_recyclerview_item_msg_mine.view.messageDate
import kotlinx.android.synthetic.main.layout_recyclerview_item_msg_mine.view.messageText
import kotlinx.android.synthetic.main.layout_recyclerview_item_msg_others.view.*
import java.text.SimpleDateFormat
import java.util.*

class MessageRecyclerViewAdapter (itemList : ArrayList<Any>) : RecyclerView.Adapter<MessageRecyclerViewAdapter.MessageBaseViewHolder>(){
    val mData = itemList
    val MINE = 0
    val OTHERS = 1
    val DATE = 2

    abstract class MessageBaseViewHolder(view : View) : RecyclerView.ViewHolder(view){

    }

    class MessageMineViewHolder(view : View) : MessageBaseViewHolder(view){
        val mText = view.messageText as TextView
        val mDate = view.messageDate as TextView
    }

    class MessageOthersViewHolder(view : View) : MessageBaseViewHolder(view){
        val mText = view.messageText as TextView
        val mDate = view.messageDate as TextView
        val mName = view.messageName as TextView
        val mImg = view.messageImg as CircleImageView
    }

    class MessageDateViewHolder(view : View) : MessageBaseViewHolder(view){
        val mDate = view.messageDate as TextView
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MessageBaseViewHolder {
        when(viewType){
            MINE -> {
                val view = LayoutInflater.from(parent.context).inflate(R.layout.layout_recyclerview_item_msg_mine, parent, false)

                return MessageMineViewHolder(view)
            }
            OTHERS -> {
                val view = LayoutInflater.from(parent.context).inflate(R.layout.layout_recyclerview_item_msg_others, parent, false)

                return MessageOthersViewHolder(view)
            }
            else -> {
                val view = LayoutInflater.from(parent.context).inflate(R.layout.layout_recyclerview_item_msg_date_line, parent, false)

                return MessageDateViewHolder(view)
            }
        }
    }

    override fun getItemCount(): Int {
        return mData.size
    }
    @SuppressLint("SimpleDateFormat")
    val format = SimpleDateFormat("yyyy-MM-dd HH:mm:ss")

    private fun parseDate(dateString : String) : Date?{
        return format.parse(dateString)
    }

    private fun getMinutes(date : Date) : String{
        val cal = Calendar.getInstance()
        cal.time = date
        val str = cal.get(Calendar.MINUTE).toString()
        return str
    }
    private fun getHours(date : Date) : String{
        val cal = Calendar.getInstance()
        cal.time = date
        val str = cal.get(Calendar.HOUR_OF_DAY).toString()
        return str
    }

    override fun onBindViewHolder(holder: MessageBaseViewHolder, position: Int) {
        when(holder){
            is MessageMineViewHolder -> {
                val tempData = mData[position] as MessageMineClass
                holder.mText.text = tempData.mText
                val parseDateString = parseDate(tempData.mTime)
                holder.mDate.text = "${getHours(parseDateString!!)}:${getMinutes(parseDateString!!)}"
                if(position != 0){
                    if(mData[position - 1] is MessageMineClass){
                        if((parseDate(tempData.mTime)!!.minutes - parseDate((mData[position -1] as MessageMineClass).mTime)!!.minutes) != 0){
                            holder.mDate.visibility = View.VISIBLE
                        }else{
                            holder.mDate.visibility = View.GONE
                        }
                    }else{
                        holder.mDate.visibility = View.VISIBLE
                    }
                }else{
                    holder.mDate.visibility = View.VISIBLE
                }
            }
            is MessageOthersViewHolder -> {
                val tempData = mData[position] as MessageOthersClass
                holder.mText.text = tempData.mText
                val parseDateString = parseDate(tempData.mTime)
                holder.mDate.text = "${getHours(parseDateString!!)}:${getMinutes(parseDateString!!)}"
                if(position + 1 < mData.size){
                    if(mData[position + 1] is MessageDateClass){
                        if(mData[position + 2] is MessageOthersClass){
                            holder.mImg.visibility = View.GONE
                            holder.mName.visibility = View.GONE
                        }else{
                            Glide.with(holder.mName)
                                .load(tempData.mSellerProfileImg)
                                .into(holder.mImg)
                            holder.mName.text = tempData.mName
                            holder.mImg.visibility = View.VISIBLE
                            holder.mName.visibility = View.VISIBLE
                        }
                    }else{
                        if(mData[position + 1] is MessageOthersClass){
                            holder.mImg.visibility = View.GONE
                            holder.mName.visibility = View.GONE
                        }else{
                            Glide.with(holder.mName)
                                .load(tempData.mSellerProfileImg)
                                .into(holder.mImg)
                            holder.mName.text = tempData.mName
                            holder.mImg.visibility = View.VISIBLE
                            holder.mName.visibility = View.VISIBLE
                        }
                    }
                }else{
                    Glide.with(holder.mName)
                        .load(tempData.mSellerProfileImg)
                        .into(holder.mImg)
                    holder.mName.text = tempData.mName
                    holder.mImg.visibility = View.VISIBLE
                    holder.mName.visibility = View.VISIBLE
                }

                if(position != 0){
                    if(mData[position - 1] is MessageOthersClass){
                        if((parseDate(tempData.mTime)!!.minutes - parseDate((mData[position -1] as MessageOthersClass).mTime)!!.minutes) != 0){
                            holder.mDate.visibility = View.VISIBLE
                        }else{
                            holder.mDate.visibility = View.GONE
                        }
                    }else{
                        holder.mDate.visibility = View.VISIBLE
                    }
                }else{
                    holder.mDate.visibility = View.VISIBLE
                }
            }
            else -> {
                val tempData = mData[position] as MessageDateClass
                val baseViewHolder = holder as MessageDateViewHolder
                baseViewHolder.mDate.text = tempData.mDate
            }
        }
    }

    override fun getItemViewType(position: Int): Int {
        return when(mData[position]){
            is MessageMineClass -> {
                MINE
            }
            is MessageOthersClass -> {
                OTHERS
            }
            else -> {
                DATE
            }
        }
    }
}
class MessageMineClass(text : String, type : Int, imageUrl : String? = null, time : String){
    val mText = text
    val mType = type
    val mImageUrl = imageUrl
    val mTime = time
}

class MessageOthersClass(text : String, type : Int, imageUrl : String? = null, time : String, name : String, sellerProfileImg : String){
    val mText = text
    val mType = type
    val mImageUrl = imageUrl
    val mTime = time
    val mName = name
    val mSellerProfileImg = sellerProfileImg
}

class MessageDateClass(date : String){
    val mDate = date
}