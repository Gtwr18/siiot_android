package com.mondeique.siiot.Activities.CommonPage

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.KeyEvent
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.google.gson.JsonObject
import com.mondeique.siiot.Activities.Chat.ChatRoomActivity
import com.mondeique.siiot.R
import com.mondeique.siiot.Util.SiiotUtils
import com.mondeique.siiot.Util.Token
import com.mondeique.siiot.data.ForEren.Chatcore
import com.mondeique.siiot.data.domain.ChatRoomId
import com.mondeique.siiot.data.domain.ProductClass
import com.mondeique.siiot.data.network.HttpCore
import kotlinx.android.synthetic.main.activity_detail.*
import kotlinx.android.synthetic.main.layout_detail_middle.*
import kotlinx.android.synthetic.main.layout_top_tab_detail.*
import kotlinx.android.synthetic.main.layout_top_tab_detail.view.*
import retrofit2.Call
import retrofit2.Response

class DetailActivity : AppCompatActivity() {
    val NO_ID = -100
    var isChanged = false
    private val UNOPENED = 1
    private val TEST = 2
    private val ONCETWICE = 3
    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if(event?.action == KeyEvent.ACTION_DOWN){
            when(keyCode){
                KeyEvent.KEYCODE_BACK->{
                    if(isChanged == true){
                        val resultIntent = Intent()
                        resultIntent.putExtra("isChanged",isChanged)
                        setResult(Activity.RESULT_OK,resultIntent)
                    }
                    finish()
                    SiiotUtils.goBackWithAnim(this@DetailActivity)
                }
            }
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onBackPressed() {
        if(isChanged){
            val resultIntent = Intent()
            resultIntent.putExtra("isChanged",isChanged)
            setResult(Activity.RESULT_OK,resultIntent)
        }
        finish()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)
        val id = intent.getIntExtra("id", NO_ID)
        detailTop.topTab.apply {
            setNavigationIcon(R.drawable.ic_back)
            setNavigationOnClickListener {
                val resultIntent = Intent()
                resultIntent.putExtra("isChanged", isChanged)
                setResult(Activity.RESULT_OK, resultIntent)
                finish()
                SiiotUtils.goBackWithAnim(this@DetailActivity)
            }
        }
        if(id != NO_ID){
            HttpCore.service.getProductDetail(Token.token, id).enqueue(object : retrofit2.Callback<ProductClass>{
                override fun onFailure(call: Call<ProductClass>, t: Throwable) {
                    t.printStackTrace()
                }

                override fun onResponse(
                    call: Call<ProductClass>,
                    response: Response<ProductClass>
                ) {
                    if(response.code() == 404) {
                        SiiotUtils.makeToast(this@DetailActivity, "삭제된 상품입니다!")
                        SiiotUtils.onBackPressed(this@DetailActivity)
                    }else if(response.isSuccessful){
                        val data = response.body()!!
                        if(data.isLiked){
                            detailHeartBtn.setImageResource(R.drawable.ic_heart_on)
                        }

                        Glide.with(this@DetailActivity)
                            .load(data.thumbnailImageUrl)
                            .centerCrop()
                            .into(detailThumbnailImg)
                        data.discountRate?.let{
                            detailDicountRate.text = it.toInt().toString() + "%"
                            detailDicountRate.visibility = View.VISIBLE
                        }
                        if(!data.isReceipt && !data.freeDelivery){
                            detailMarkBox.visibility = View.GONE
                        }else{
                            if(data.isReceipt){
                                detailReceipt.visibility = View.VISIBLE
                            }
                            if(data.freeDelivery){
                                detailFreeDeliveryMark.visibility = View.VISIBLE
                            }
                        }
                        detailProductName.text = data.name
                        detailProductPrice.text = SiiotUtils.changePriceFormat(data.price)
                        data.listPrice?.let {
                            detailListPrice.text = SiiotUtils.changePriceFormat(it)
                        }
                        detailCategorySmall.text = data.secondCategory.name
                        detailAge.text = data.age
                        detailViewCounts.text = data.views.toString()
                        detailHeartCounts.text = data.heartCount.toString()
                        if(data.description == ""){
                            detailDescriptionBox.visibility = View.GONE
                        }else{
                            detailDescription.text = data.description
                        }
                        if(data.images.size != 0){
                            data.images.let {
                                for(i in 0 until it.size){
                                    val newImg = ImageView(this@DetailActivity)
                                    newImg.apply {
                                        LinearLayout.LayoutParams(
                                            LinearLayout.LayoutParams.MATCH_PARENT,
                                            LinearLayout.LayoutParams.WRAP_CONTENT
                                        ).let {
                                            layoutParams = it
                                        }
                                    }
                                    Glide.with(this@DetailActivity)
                                        .load(it[i].image)
                                        .into(newImg)
                                    detailImageBox.addView(newImg)
                                }
                            }
                        }
                        if(data.crawlImages.size != 0){
                            data.crawlImages.let {
                                for(i in 0 until it.size){
                                    val newImg = ImageView(this@DetailActivity)
                                    newImg.apply {
                                        LinearLayout.LayoutParams(
                                            LinearLayout.LayoutParams.MATCH_PARENT,
                                            LinearLayout.LayoutParams.WRAP_CONTENT
                                        ).let {
                                            layoutParams = it
                                        }
                                    }
                                    Glide.with(this@DetailActivity)
                                        .load(it[i].image)
                                        .into(newImg)
                                    detailImageBox.addView(newImg)
                                }
                            }
                        }

                        if(data.shoppingMall.id == 1){
                            detailMallImage.visibility = View.GONE
                            detailMallName.visibility = View.GONE
                        }else{
                            Glide.with(this@DetailActivity)
                                .load(data.shoppingMall.mallImg)
                                .into(detailMallImage)
                            detailMallName.text = data.shoppingMall.name
                        }
                        detailProductLinkBtn.setOnClickListener {
                            var sendingData = JsonObject()
                            sendingData.addProperty("product_url", data.productUrl)
                            HttpCore.service.checkUrlValid(sendingData).enqueue(object : retrofit2.Callback<Unit>{
                                override fun onFailure(call: Call<Unit>, t: Throwable) {
                                    t.printStackTrace()
                                }

                                override fun onResponse(
                                    call: Call<Unit>,
                                    response: Response<Unit>
                                ) {
                                    if(response.isSuccessful){
                                        if(response.code() == 200){
                                            SiiotUtils.openActivity(this@DetailActivity, WebViewActivity :: class.java){
                                                putString("pageurl", data.productUrl)
                                            }
                                        }else{
                                            SiiotUtils.makeToast(this@DetailActivity, "현재는 없는 상품인가봐요 ㅠ")
                                        }
                                    }
                                }
                            })
                        }

                        detailSellerImg.setOnClickListener {
                            SiiotUtils.openActivity(this@DetailActivity, StoreActivity::class.java){
                                putInt("id", data.seller.id)
                            }
                        }

                        detailSellerName.setOnClickListener {
                            SiiotUtils.openActivity(this@DetailActivity, StoreActivity::class.java){
                                putInt("id", data.seller.id)
                            }
                        }

                        detailCategory.text = data.firstCategory.name + ">" + data.secondCategory.name
                        val color = ColorDrawable(Color.parseColor(data.color.colorCode))
                        detailColorImage.setImageDrawable(color)

                        detailColorText.text = data.color.color
                        detailSize.text = data.size.name

                        detailPurchasedTime.text = data.purchasedYear.toString() + "년 " + data.purchasedMonth.toString() + "월"

                        when(data.condition){
                            UNOPENED -> detailStatus.text = "미개봉 새상품"
                            TEST -> detailStatus.text = "시착 상품"
                            ONCETWICE -> detailStatus.text = "한두번 착용"
                            else -> detailStatus.text = "여러번 착용"
                        }

                        data.replies?.let {
                            detailQuestionBox.visibility = View.VISIBLE
                            detailQuestionMore.setOnClickListener{
                                SiiotUtils.openActivity(this@DetailActivity, DetailQnAActivity::class.java){
                                    putInt("id", data.id)
                                }
                            }
                            Glide.with(this@DetailActivity)
                                .load(data.replies.profileImg)
                                .into(detailQuestionImg)
                            detailQuestionName.text = data.replies.nickname
                            detailQuestionAge.text = data.replies.age
                            detailQuestionContent.text = data.replies.text

                            data.replies.answer?.let {
                                detailAnswerBox.visibility = View.VISIBLE
                                Glide.with(this@DetailActivity)
                                    .load(data.seller.profileImg)
                                    .into(detailAnswerImg)
                                detailAnswerAge.text = data.replies.answer.age
                                detailAnswerName.text = data.seller.name
                                detailAnswerContent.text = data.replies.answer.text
                            }
                        }
                        Glide.with(this@DetailActivity)
                            .load(data.seller.profileImg)
                            .into(detailSellerImg)
                        detailSellerName.text = data.seller.name
                        val starArray = arrayListOf<ImageView>(detailRankStar1,detailRankStar2,detailRankStar3,detailRankStar4,detailRankStar5)
                        setRating(data.seller.rating, starArray)

                        detailSellerScore.text = data.seller.rating.toString()

                        detailDeliveryCharge.text = SiiotUtils.changePriceFormat(data.deliveryPolicy.general)
                        detailDeliveryChargeMountain.text = SiiotUtils.changePriceFormat(data.deliveryPolicy.mountain)

                        detailHeartBtn.setOnClickListener {
                            if(Token.LoggedIn){
                                HttpCore.service.like(Token.token!!, id).enqueue(object : retrofit2.Callback<Unit>{
                                    override fun onFailure(call: Call<Unit>, t: Throwable) {
                                        t.printStackTrace()
                                    }
                                    override fun onResponse(
                                        call: Call<Unit>,
                                        response: Response<Unit>
                                    ) {
                                        if(response.code() == 206){
                                            data.isLiked = !data.isLiked
                                            isChanged = true
                                            if(data.isLiked){
                                                detailHeartBtn.setImageResource(R.drawable.ic_heart_on)
                                            }else{
                                                detailHeartBtn.setImageResource(R.drawable.ic_heart)
                                            }
                                        }
                                    }
                                })
                            }else{
                                SiiotUtils.youNeedToSign(this@DetailActivity)
                            }
                        }

                        detailSubmitBtn.setOnClickListener {
                            SiiotUtils.setSiiotActionWithString(this@DetailActivity, "clicked_purchase_btn", null)
                            if(Token.LoggedIn){
                                SiiotUtils.openActivity(this@DetailActivity, PaymentActivity::class.java){
                                    putInt("productId", data.id)
                                }
                            }else{
                                SiiotUtils.youNeedToSign(this@DetailActivity)
                            }
                        }
                        detailMsgBtn.setOnClickListener {
                            if(Token.LoggedIn){

                                val findChatRoomIdData = JsonObject()
                                findChatRoomIdData.apply {
                                    addProperty("seller_id", data.seller.id)
                                    addProperty("buyer_id", Token.id)
                                    addProperty("product_id", data.id)
                                }
                                Chatcore.service.findChatRoomId(Token.token!!, findChatRoomIdData).enqueue(object : retrofit2.Callback<ChatRoomId>{
                                    override fun onFailure(call: Call<ChatRoomId>, t: Throwable) {
                                        t.printStackTrace()
                                    }

                                    override fun onResponse(
                                        call: Call<ChatRoomId>,
                                        response: Response<ChatRoomId>
                                    ) {
                                        if(response.isSuccessful){
                                            SiiotUtils.openActivity(this@DetailActivity, ChatRoomActivity::class.java){
                                                putInt("chatRoomId", response.body()!!.chatRoomId)
                                                putString("otherPartyImg", data.seller.profileImg)
                                                putString("otherPartyName", data.seller.name)
                                            }
                                        }
                                    }
                                })
                            }else{
                                SiiotUtils.youNeedToSign(this@DetailActivity)
                            }
                        }
                        if(data.sold){
                            detailBottomOnSale.visibility = View.GONE
                            detailBottomSold.visibility = View.VISIBLE
                        }else{
                            detailBottomOnSale.visibility = View.VISIBLE
                            detailBottomSold.visibility = View.GONE
                        }
                    }
                }
            })
        }

    }
    fun setRating(reviewRate : Float, ratingStar : ArrayList<ImageView>){
        val ratingInt = reviewRate.toInt()
        for(i in 0 until ratingInt){
            ratingStar[i].setImageResource(R.drawable.ic_icon_star_on)
        }
    }
}
