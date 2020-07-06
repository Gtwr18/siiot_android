package com.example.siiot_android.Activities.CommonPage

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.siiot_android.R
import com.example.siiot_android.Util.SiiotUtils
import com.example.siiot_android.Util.Token
import com.example.siiot_android.data.domain.ProductClass
import com.example.siiot_android.data.network.HttpCore
import com.google.gson.JsonObject
import kotlinx.android.synthetic.main.activity_detail.*
import kotlinx.android.synthetic.main.layout_detail_middle.*
import kotlinx.android.synthetic.main.layout_top_tab_detail.*
import retrofit2.Call
import retrofit2.Response

class DetailActivity : AppCompatActivity() {
    val NO_ID = -100

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)
        val id = intent.getIntExtra("id", NO_ID)
        if(id != NO_ID){
            HttpCore.service.getProductDetail(id).enqueue(object : retrofit2.Callback<ProductClass>{
                override fun onFailure(call: Call<ProductClass>, t: Throwable) {
                    t.printStackTrace()
                }

                override fun onResponse(
                    call: Call<ProductClass>,
                    response: Response<ProductClass>
                ) {
                    if(response.isSuccessful){
                        val data = response.body()!!

                        if(data.isLiked){
                            detailHeartBtn.setImageResource(R.drawable.ic_heart_on)
                        }
                        Glide.with(this@DetailActivity)
                            .load(data.thumbnailImageUrl)
                            .centerCrop()
                            .into(detailThumbnailImg)
                        detailDicountRate.text = data.discountRate.toString() + "%"
                        if(data.isReceipt){
                            detailReceipt.visibility = View.VISIBLE
                        }
                        if(data.freeDelivery){
                            detailFreeDeliveryMark.visibility = View.VISIBLE
                        }
                        detailProductName.text = data.name
                        detailProductPrice.text = SiiotUtils.changePriceFormat(data.price)
                        data.listPrice?.let {
                            detailListPrice.text = SiiotUtils.changePriceFormat(it)
                        }
                        detailCategorySmall.text = data.category
                        detailAge.text = data.age
                        detailViewCounts.text = data.views.toString()

                        if(data.description == ""){
                            detailDescriptionBox.visibility = View.GONE
                        }else{
                            detailDescription.text = data.description
                        }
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
                                    .load(it[i])
                                    .into(newImg)
                                detailImageBox.addView(newImg)
                            }
                        }
                        Glide.with(this@DetailActivity)
                            .load(data.shoppingMall.mallImg)
                            .into(detailMallImage)
                        detailMallName.text = data.shoppingMall.name
                        detailProductLinkBtn.setOnClickListener {
                            var sendingData = JsonObject()
                            sendingData.addProperty("product_url", data.shoppingMall.domain)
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
                                                putString("url", data.shoppingMall.domain)
                                            }
                                        }else{
                                            SiiotUtils.makeToast(this@DetailActivity, "현재는 없는 상품인가봐요 ㅠ")
                                        }
                                    }
                                }
                            })
                        }
                        detailCategory.text =data.category
                        val color = ColorDrawable(Color.parseColor(data.color.colorCode))
                        detailColorImage.setImageDrawable(color)

                        detailColorText.text = data.color.color
                        detailSize.text = data.size

                        detailPurchasedTime.text = data.purchasedTime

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
                            if(Token.LoggedIn){
                                SiiotUtils.openActivity(this@DetailActivity, PurchaseActivity::class.java){
                                    putInt("productId", data.id)
                                }
                            }else{
                                SiiotUtils.youNeedToSign(this@DetailActivity)
                            }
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
