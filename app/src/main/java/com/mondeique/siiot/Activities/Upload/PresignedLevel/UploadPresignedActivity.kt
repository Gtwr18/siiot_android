package com.mondeique.siiot.Activities.Upload.PresignedLevel

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.google.gson.JsonObject
import com.mondeique.siiot.Activities.Main.MainActivity
import com.mondeique.siiot.Activities.Upload.MainUploadLevel.UploadInfoActivity
import com.mondeique.siiot.R
import com.mondeique.siiot.Util.SiiotUtils
import com.mondeique.siiot.Util.Token
import com.mondeique.siiot.data.domain.tempUploadCompleted
import com.mondeique.siiot.data.network.HttpCore
import kotlinx.android.synthetic.main.activity_upload_presign.*
import retrofit2.Call
import retrofit2.Response
import java.net.SocketTimeoutException

class UploadPresignedActivity : AppCompatActivity(), UploadPresignedCondition.OnConditionSelected,
    UploadPresignedSelectMall.OnSelectMallBtnClick, UploadPresignedCheckLink.OnLinkValidEvent, UploadPresignedRegister.OnRegisteredSuccess, UploadPresignedCheckLink.ShowLoadingPage, UploadPresignedCheckLink.HideLoadingPage {
    var condition : Int? = null
    var mallId : Int? = null
    var receiptImgKey : String? = null
    var productId : Int? = null
    var receiptImgUrl : String? = null
    var thumbnailImg : String? = null
    var productName : String? = null
    var price : Int? = null

    var transaction = supportFragmentManager.beginTransaction()

    override fun onRegisteredSuccess() {
        SiiotUtils.setSiiotActionWithString(this@UploadPresignedActivity, "upload_5_seller_registered", null)
        SiiotUtils.openActivity(this@UploadPresignedActivity, UploadInfoActivity::class.java){
            putInt("productId", productId!!)
            putString("receiptImgUrl", receiptImgUrl)
            putString("thumbnailImg", thumbnailImg)
            putString("productName", productName)
            price?.let {
                putInt("price", it)
            }
        }
    }

    override fun hideLoadingPage() {
        checkLinkLoading.visibility = View.GONE
    }

    override fun showLoadingPage() {
        checkLinkLoading.visibility = View.VISIBLE
    }

    override fun onLinkValidEvent(url: String, btn : View) {

        SiiotUtils.setSiiotActionWithString(this, "upload_4_try_check_link", null)

        var data = JsonObject()
        data.apply {
            addProperty("condition", condition!!)
            addProperty("shopping_mall", mallId!!)
            addProperty("product_url", url)
            if(receiptImgKey != null){
                addProperty("receipt_image_key", receiptImgKey)
            }
        }
        HttpCore.service.presignProduct(Token.token!!, data).enqueue(object : retrofit2.Callback<tempUploadCompleted>{
            override fun onFailure(call: Call<tempUploadCompleted>, t: Throwable) {
                t.printStackTrace()
                if(t is SocketTimeoutException){
                    SiiotUtils.openActivity(this@UploadPresignedActivity, UploadInfoActivity::class.java){
                        putInt("productId", productId!!)
                        putString("receiptImgUrl", receiptImgUrl)
                        putString("thumbnailImg", thumbnailImg)
                        putString("productName", productName)
                        price?.let {
                            putInt("price", it)
                        }
                    }
                    SiiotUtils.setSiiotActionWithString(this@UploadPresignedActivity, "upload_4_check_link_failed", null)
//                    SiiotUtils.makeToast(this@UploadPresignedActivity, "데이터를 불러오지 못했어요! 다음에는 꼭 채워드릴게요")
                    (this@UploadPresignedActivity as UploadPresignedCheckLink.HideLoadingPage).hideLoadingPage()
                }
                btn.isClickable = true
            }

            override fun onResponse(
                call: Call<tempUploadCompleted>,
                response: Response<tempUploadCompleted>
            ) {
                if(response.isSuccessful){
                    SiiotUtils.setSiiotActionWithString(this@UploadPresignedActivity, "upload_4_check_link_success", null)
                    val data = response.body()!!
                    productId = data.id
                    receiptImgUrl = data.receiptImgUrl
                    thumbnailImg = data.crawlData.imageUrl
                    productName = data.crawlData.name
                    price = data.crawlData.price
                    if(Token.sellerRegistered){
                        SiiotUtils.openActivity(this@UploadPresignedActivity, UploadInfoActivity::class.java){
                            putInt("productId", productId!!)
                            putString("receiptImgUrl", receiptImgUrl)
                            putString("thumbnailImg", thumbnailImg)
                            putString("productName", productName)
                            price?.let {
                                putInt("price", it)
                            }
                        }
                    }else{
                        transaction = supportFragmentManager.beginTransaction()
                        transaction.setCustomAnimations(R.anim.rightin_activity, R.anim.leftout_activity)
                        transaction.replace(R.id.uploadPresignFrame, UploadPresignedRegister()).commit()
                    }
                }else{
                    SiiotUtils.backToActivity(this@UploadPresignedActivity, MainActivity::class.java)
                    SiiotUtils.makeToast(this@UploadPresignedActivity, "Bad request..")
                }
                (this@UploadPresignedActivity as UploadPresignedCheckLink.HideLoadingPage).hideLoadingPage()
                btn.isClickable = true
            }
        })

    }

    override fun onSelectMallBtnClick(mMallId: Int) {
        SiiotUtils.setSiiotActionWithString(this, "upload_3_mall_sellect", null)
        mallId = mMallId

    }

    override fun onConditionSelected(mCondition: Int) {
        condition = mCondition
        SiiotUtils.setSiiotActionWithString(this, "upload_2_condition_sellect", null)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_upload_presign)

        uploadPresignTopTab.tabCloseBtn.setOnClickListener {
            SiiotUtils.onBackPressed(this)
        }
        transaction.replace(R.id.uploadPresignFrame, UploadPresignedAlertFragment()).commit()
    }
}
