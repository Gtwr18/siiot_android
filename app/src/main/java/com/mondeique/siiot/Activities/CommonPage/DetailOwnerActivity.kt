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
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.gson.JsonObject
import com.mondeique.siiot.Activities.Upload.MainUploadLevel.UploadInfoActivity
import com.mondeique.siiot.R
import com.mondeique.siiot.Util.SiiotUtils
import com.mondeique.siiot.Util.Token
import com.mondeique.siiot.data.domain.ProductClass
import com.mondeique.siiot.data.network.HttpCore
import kotlinx.android.synthetic.main.activity_detail_owner.*
import kotlinx.android.synthetic.main.layout_detail_middle.*
import kotlinx.android.synthetic.main.layout_top_tab_detail.*
import retrofit2.Call
import retrofit2.Response

class DetailOwnerActivity : AppCompatActivity() {
    val NO_ID = -100
    private val UNOPENED = 1
    private val TEST = 2
    private val ONCETWICE = 3
    var isChanged = false


    override fun onBackPressed() {
        if(isChanged){
            val intent = Intent()
            intent.putExtra("isChanged", isChanged)
            setResult(Activity.RESULT_OK, intent)
        }
        finish()
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if(event?.action == KeyEvent.ACTION_DOWN){
            when(keyCode){
                KeyEvent.KEYCODE_BACK->{
                    if(isChanged){
                        val intent = Intent()
                        intent.putExtra("isChanged", isChanged)
                        setResult(Activity.RESULT_OK, intent)
                    }
                    finish()
                    return true
                }
            }
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail_owner)

        val id = intent.getIntExtra("id", NO_ID)
        detailOwnerTopTab.apply {
            setNavigationIcon(R.drawable.ic_back)
            setNavigationOnClickListener {
                SiiotUtils.onBackPressed(this@DetailOwnerActivity)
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
                    if(response.code() == 404){
                        SiiotUtils.makeToast(this@DetailOwnerActivity, "삭제된 상품입니다!")
                        SiiotUtils.onBackPressed(this@DetailOwnerActivity)
                    }else if(response.code() == 500){
                        SiiotUtils.makeToast(this@DetailOwnerActivity, "조회가 불가능한 상품입니다!")
                        SiiotUtils.onBackPressed(this@DetailOwnerActivity)
                    }else if(response.isSuccessful){
                        val data = response.body()!!
                        if(data.isLiked){
                            detailHeartBtn.setImageResource(R.drawable.ic_heart_on)
                        }

                        Glide.with(this@DetailOwnerActivity)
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
                                    val newImg = ImageView(this@DetailOwnerActivity)
                                    newImg.apply {
                                        LinearLayout.LayoutParams(
                                            LinearLayout.LayoutParams.MATCH_PARENT,
                                            LinearLayout.LayoutParams.WRAP_CONTENT
                                        ).let {
                                            layoutParams = it
                                        }
                                    }
                                    Glide.with(this@DetailOwnerActivity)
                                        .load(it[i].image)
                                        .into(newImg)
                                    detailImageBox.addView(newImg)
                                }
                            }
                        }

                        if(data.crawlImages.size != 0){
                            data.crawlImages.let {
                                for(i in 0 until it.size){
                                    val newImg = ImageView(this@DetailOwnerActivity)
                                    newImg.apply {
                                        LinearLayout.LayoutParams(
                                            LinearLayout.LayoutParams.MATCH_PARENT,
                                            LinearLayout.LayoutParams.WRAP_CONTENT
                                        ).let {
                                            layoutParams = it
                                        }
                                    }
                                    Glide.with(this@DetailOwnerActivity)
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
                            Glide.with(this@DetailOwnerActivity)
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
                                            SiiotUtils.openActivity(this@DetailOwnerActivity, WebViewActivity :: class.java){
                                                putString("pageurl", data.productUrl)
                                            }
                                        }else{
                                            SiiotUtils.makeToast(this@DetailOwnerActivity, "현재는 없는 상품인가봐요 ㅠ")
                                        }
                                    }
                                }
                            })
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
                                SiiotUtils.openActivity(this@DetailOwnerActivity, DetailQnAActivity::class.java){
                                    putInt("id", data.id)
                                }
                            }
                            Glide.with(this@DetailOwnerActivity)
                                .load(data.replies.profileImg)
                                .into(detailQuestionImg)
                            detailQuestionName.text = data.replies.nickname
                            detailQuestionAge.text = data.replies.age
                            detailQuestionContent.text = data.replies.text

                            data.replies.answer?.let {
                                detailAnswerBox.visibility = View.VISIBLE
                                Glide.with(this@DetailOwnerActivity)
                                    .load(data.seller.profileImg)
                                    .into(detailAnswerImg)
                                detailAnswerAge.text = data.replies.answer.age
                                detailAnswerName.text = data.seller.name
                                detailAnswerContent.text = data.replies.answer.text
                            }
                        }
                        Glide.with(this@DetailOwnerActivity)
                            .load(data.seller.profileImg)
                            .into(detailSellerImg)
                        detailSellerName.text = data.seller.name
                        val starArray = arrayListOf<ImageView>(detailRankStar1,detailRankStar2,detailRankStar3,detailRankStar4,detailRankStar5)
                        setRating(data.seller.rating, starArray)

                        detailSellerImg.setOnClickListener {
                            SiiotUtils.openActivity(this@DetailOwnerActivity, StoreActivity::class.java){
                                putInt("id", data.seller.id)
                            }
                        }

                        detailSellerName.setOnClickListener {
                            SiiotUtils.openActivity(this@DetailOwnerActivity, StoreActivity::class.java){
                                putInt("id", data.seller.id)
                            }
                        }

                        detailSellerScore.text = data.seller.rating.toString()

                        detailDeliveryCharge.text = SiiotUtils.changePriceFormat(data.deliveryPolicy.general)
                        detailDeliveryChargeMountain.text = SiiotUtils.changePriceFormat(data.deliveryPolicy.mountain)

                        detailOwnerSubmitBtn.setOnClickListener {
                            it.isClickable = false
                            var imageList = arrayListOf<String>()
                            for(j in 0 until data.images.size){
                                imageList.add(data.images[j].image)
                            }
                            isChanged = true
                            SiiotUtils.openActivity(this@DetailOwnerActivity, UploadInfoActivity::class.java){
                                putInt("productId", data.id)
                                putString("thumbnailImg", data.thumbnailImageUrl)
                                putString("productName", data.name)
                                data.listPrice?.let {
                                    putInt("price", it)
                                }
                                putBoolean("edit", true)
                                putInt("productPrice", data.price)
                                putString("productName", data.name)
                                putString("productSecondCategory", data.secondCategory.name)//
                                putInt("productCategoryId",data.secondCategory.id)
                                putString("productColor", data.color.color)
                                putInt("productColorId", data.color.id)
                                putString("productSize", data.size.name)
                                putInt("productSizeId", data.size.id)
                                putString("year", data.purchasedYear.toString())
                                putString("month", data.purchasedMonth.toString())
                                putString("content", data.description)
                                putBoolean("chargeAdded", data.freeDelivery)
                                putSerializable("imageList", imageList)
                            }
                        }

                        detailOwnerSubmitBtn.let {
                            if(data.sold){
                                it.setColorGray()
                                it.changeText("판매완료")
                                it.isClickable = false
                            }else{
                                it.setColorActionBlue()
                                it.changeText("상품 상태 수정하기")
                                it.isClickable = true
                            }
                        }
                        detailOwnerTopTab.inflateMenu(R.menu.detail_owner_menu)
                        if(data.sold){
                            detailOwnerTopTab.menu.findItem(R.id.sold).title = "판매중으로 바꾸기"
                        }else{
                            detailOwnerTopTab.menu.findItem(R.id.sold).title = "판매완료로 바꾸기"
                        }
                        detailOwnerTopTab.setOnMenuItemClickListener { item ->
                            when(item.itemId){
                                R.id.edit ->{
                                    var imageList = arrayListOf<String>()
                                    for(j in 0 until data.images.size){
                                        imageList.add(data.images[j].image)
                                    }
                                    isChanged = true
                                    SiiotUtils.openActivity(this@DetailOwnerActivity, UploadInfoActivity::class.java){
                                        putInt("productId", data.id)
                                        putString("thumbnailImg", data.thumbnailImageUrl)
                                        putString("productName", data.name)
                                        data.listPrice?.let {
                                            putInt("price", it)
                                        }
                                        putBoolean("edit", true)
                                        putInt("productPrice", data.price)
                                        putString("productName", data.name)
                                        putString("productSecondCategory", data.secondCategory.name)//
                                        putInt("productCategoryId",data.secondCategory.id)
                                        putString("productColor", data.color.color)
                                        putInt("productColorId", data.color.id)
                                        putString("productSize", data.size.name)
                                        putInt("productSizeId", data.size.id)
                                        putString("year", data.purchasedYear.toString())
                                        putString("month", data.purchasedMonth.toString())
                                        putString("content", data.description)
                                        putBoolean("chargeAdded", data.freeDelivery)
                                        putSerializable("imageList", imageList)
                                    }
                                    return@setOnMenuItemClickListener  false
                                }
                                R.id.sold -> {
                                    val fakeBody = JsonObject()
                                    fakeBody.addProperty("body", "body")
                                    HttpCore.service.changeStateToSold(Token.token!!, id, fakeBody).enqueue(object : retrofit2.Callback<Unit>{
                                        override fun onFailure(call: Call<Unit>, t: Throwable) {
                                            t.printStackTrace()
                                        }

                                        override fun onResponse(
                                            call: Call<Unit>,
                                            response: Response<Unit>
                                        ) {
                                            if(response.isSuccessful){
                                                isChanged = true
                                                if(data.sold){
                                                    SiiotUtils.makeToast(this@DetailOwnerActivity, "상품 판매상태가 정상적으로 변경되었습니다.")
                                                    detailOwnerSubmitBtn.apply {
                                                        isClickable = true
                                                        setColorActionBlue()
                                                        changeText("상품 상태 수정하기")
                                                        item.title = "판매완료로 바꾸기"
                                                    }
                                                }else {
                                                    SiiotUtils.makeToast(this@DetailOwnerActivity, "상품 판매상태가 정상적으로 변경되었습니다.")
                                                    detailOwnerSubmitBtn.apply {
                                                        isClickable = false
                                                        setColorGray()
                                                        changeText("판매 완료")
                                                        item.title = "판매중으로 바꾸기"
                                                    }
                                                }
                                                data.sold = !data.sold
                                            }else{
                                                SiiotUtils.makeToast(this@DetailOwnerActivity, "상품 판매상태를 수정할 수 없습니다.")
                                            }
                                        }
                                    })
                                    return@setOnMenuItemClickListener false
                                }
                                R.id.delete -> {
                                    val dialog = BottomSheetDialog(this@DetailOwnerActivity)
                                    val view = layoutInflater.inflate(R.layout.layout_bottomsheet_favorite, null)
                                    view.findViewById<TextView>(R.id.bottomsheetTitle).text = "정말로 삭제하시겠어요?"
                                    view.findViewById<TextView>(R.id.bottomsheetContent).text = "한번 삭제하신 상품은 되돌릴 수 없어요ㅠ"
                                    view.findViewById<TextView>(R.id.bottomsheetCancle).setOnClickListener {
                                        dialog.dismiss()
                                    }
                                    view.findViewById<TextView>(R.id.bottomsheetAdmit).setOnClickListener {
                                        HttpCore.service.deleteProduct(Token.token!!, id).enqueue(object : retrofit2.Callback<Unit>{
                                            override fun onFailure(call: Call<Unit>, t: Throwable) {
                                                t.printStackTrace()
                                            }

                                            override fun onResponse(
                                                call: Call<Unit>,
                                                response: Response<Unit>
                                            ) {
                                                if(response.isSuccessful){
                                                    isChanged = true
                                                    SiiotUtils.makeToast(this@DetailOwnerActivity, "성공적으로 삭제되었어요!")
                                                    SiiotUtils.setResultTrue(this@DetailOwnerActivity)
                                                }
                                            }
                                        })
                                    }
                                    dialog.setContentView(view)
                                    dialog.show()


                                    return@setOnMenuItemClickListener false
                                }
                                else -> {
                                    return@setOnMenuItemClickListener false
                                }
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
