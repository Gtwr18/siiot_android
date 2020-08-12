package com.mondeique.siiot.Activities.CommonPage

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.view.WindowManager
import android.widget.EditText
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.mondeique.siiot.Activities.Mypage.Deal.Purchased.PurchasedPageActivity
import com.mondeique.siiot.R
import com.mondeique.siiot.Util.SiiotUtils
import com.mondeique.siiot.Util.Token
import com.mondeique.siiot.data.domain.BootPayFormRootObject
import com.mondeique.siiot.data.domain.PayFormRootObject
import com.mondeique.siiot.data.network.HttpCore
import kotlinx.android.synthetic.main.activity_payment.*
import kotlinx.android.synthetic.main.layout_payment_middle.*
import kr.co.bootpay.Bootpay
import kr.co.bootpay.BootpayAnalytics
import kr.co.bootpay.enums.UX
import kr.co.bootpay.model.BootUser
import kr.co.bootpay.model.Item
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Response

class PaymentActivity : AppCompatActivity() {
    var nameOK = false
    var phoneOK = false
    var addressOK = false
    var addressDetailOK = false
    var checkOK1 = true
    var checkOK2 = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_payment)

        val productId = intent.getIntExtra("productId", -1)
        val data = JsonObject()
        data.addProperty("product_id", productId)
        SiiotUtils.hideKeyboardOnClickOutside(paymentLinearLayout, this)

        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN)

        HttpCore.service.getPayForm(Token.token!!, data).enqueue(object : retrofit2.Callback<PayFormRootObject>{
            override fun onFailure(call: Call<PayFormRootObject>, t: Throwable) {
                t.printStackTrace()
            }

            override fun onResponse(
                call: Call<PayFormRootObject>,
                response: Response<PayFormRootObject>
            ) {
                if(response.isSuccessful){
                    val tempData = response.body()!!
                    paymentProduct.setOnClickListener {
                        if(paymentProductBox.visibility == View.VISIBLE){
                            paymentProductBox.visibility = View.GONE
                        }else{
                            paymentProductBox.visibility = View.VISIBLE
                        }
                    }
                    Glide.with(this@PaymentActivity)
                        .load(tempData.product.product.thumbnail.thumbnail)
                        .transform(RoundedCorners((resources.displayMetrics.density * 5).toInt()))
                        .into(paymentItemImg)
                    paymentItemOtherPartyName.text = tempData.seller.name
                    paymentItemName.text = tempData.product.product.name
                    paymentItemPrice.text = SiiotUtils.changePriceFormat(tempData.product.product.price)

                    paymentUserInfo.setOnClickListener {
                        if(paymentUserInfoBox.visibility == View.VISIBLE){
                            paymentUserInfoBox.visibility = View.GONE
                        }else{
                            paymentUserInfoBox.visibility = View.VISIBLE
                        }
                    }
                    paymentUserInfoName.text = tempData.userInfo.nickname
                    paymentUserInfoPhone.text = tempData.userInfo.phone

                    paymentReciverName.let {
                        it.addTextChangedListener(PaymentTextWatcher(it))
                        tempData.address.name?.let {text ->
                            it.setText(text)
                            nameOK = true
                        }
                    }

                    paymentReciverPhone.let {
                        it.addTextChangedListener(PaymentTextWatcher(it))
                        tempData.address.phone?.let {text ->
                            it.setText(text)
                            nameOK = true
                        }
                    }

                    tempData.address.address?.let {
                        paymentAddressText.text = it
                        addressOK = true
                    }
                    tempData.address.zipNo?.let{
                        paymentAddressNum.text = it
                    }

                    paymentAddressDetail.let {
                        it.addTextChangedListener(PaymentTextWatcher(it))
                        tempData.address.addressDetail?.let {text ->
                            it.setText(text)
                            nameOK = true
                        }
                    }

                    paymentProductPrice.text = SiiotUtils.changePriceFormat(tempData.payInfo.totalProductPrice)
                    paymentDeliveryPrice.text = SiiotUtils.changePriceFormat(tempData.payInfo.deliveryCharge)
                    paymentTotalPrice.text = SiiotUtils.changePriceFormat(tempData.payInfo.totalPrice)

                    paymentAgreed1Check.setOnClickListener {
                        if(checkOK1){
                            checkOK1 = false
                            (it as ImageView).setImageResource(R.drawable.ic_box_off)
                        }else{
                            checkOK1 = true
                            (it as ImageView).setImageResource(R.drawable.ic_box_on)
                        }
                    }
                    paymentAgreed2Check.setOnClickListener {
                        if(checkOK2){
                            checkOK2 = false
                            it.setBackgroundResource(R.drawable.ic_box_off)
                        }else{
                            checkOK2 = true
                            it.setBackgroundResource(R.drawable.ic_box_on)
                        }
                    }

                    paymentFindAddressBtn.setOnClickListener {
                        SiiotUtils.openActivityForResult(this@PaymentActivity, WaybillActivity::class.java, 2020)
                    }

                    paymentAgree1Text.setOnClickListener {
//////////////////////////////////////////////
                    }
                    paymentAgree2Text.setOnClickListener {
///////////////////////////////////////////////
                    }

                    paymentBottomBtn.apply {
                        changeText("${SiiotUtils.changePriceFormat(tempData.payInfo.totalPrice)} 결제하기")
                        setOnClickListener {
                            if(okToSend()){
                                var submitData = JsonObject()
                                var tradeIdList = JsonArray()
                                tradeIdList.add(tempData.product.tradeId)
                                var addressObject = JsonObject()
                                addressObject.apply {
                                    addProperty("name", paymentReciverName.text.toString())
                                    addProperty("phone", paymentReciverPhone.text.toString())
                                    addProperty("zipNo", paymentAddressNum.text.toString())
                                    addProperty("Addr", paymentAddressText.text.toString())
                                    addProperty("detailAddr", paymentAddressDetail.text.toString())
                                }
                                submitData.apply {
                                    add("trade", tradeIdList)
                                    addProperty("price", tempData.payInfo.totalPrice)
                                    add("address", addressObject)
                                    addProperty("application_id", 2)
                                }
                                HttpCore.service.startPayment(Token.token!!, submitData).enqueue(object : retrofit2.Callback<BootPayFormRootObject>{
                                    override fun onFailure(
                                        call: Call<BootPayFormRootObject>,
                                        t: Throwable
                                    ) {
                                        t.printStackTrace()
                                    }

                                    override fun onResponse(
                                        call: Call<BootPayFormRootObject>,
                                        response: Response<BootPayFormRootObject>
                                    ) {
                                        if(response.isSuccessful){
                                            val bootPayData = response.body()!!
                                            val bootUser = BootUser()
                                            bootUser.apply {
                                                setUsername(bootPayData.result.userInfo.username)
                                                setEmail(bootPayData.result.userInfo.email)
                                                setPhone(bootPayData.result.userInfo.phone)
                                                setArea(bootPayData.result.userInfo.addr)
                                            }
                                            val itemArray = arrayListOf<Item>()
                                            for( i in 0 until bootPayData.result.items.size){
                                                val temp = bootPayData.result.items[i]
                                                itemArray.add(Item(temp.itemName,temp.qty,temp.unique,temp.price.toDouble(),"","",""))
                                            }
                                            BootpayAnalytics.init(this@PaymentActivity, bootPayData.result.applicationId)
                                            Bootpay.init(this@PaymentActivity)
                                                .setApplicationId(bootPayData.result.applicationId)
                                                .setPG(bootPayData.result.pg)
                                                .setContext(this@PaymentActivity)
                                                .setBootUser(bootUser)
                                                .setUX(UX.PG_DIALOG)
                                                .setName(bootPayData.result.name)
                                                .setOrderId(bootPayData.result.orderId.toString())
                                                .setPrice(bootPayData.result.price)
                                                .addItems(itemArray)
                                                .onConfirm {
                                                    val obj = JsonObject()
                                                    obj.addProperty("order_id", bootPayData.result.orderId)
                                                    val json = JSONObject(it)
                                                    obj.addProperty("receipt_id", json.getString("receipt_id"))
                                                    HttpCore.service.confirmPayment(Token.token!!, obj).enqueue(object : retrofit2.Callback<Unit>{
                                                        override fun onFailure(call: Call<Unit>, t: Throwable) {
                                                            Bootpay.removePaymentWindow()
                                                        }
                                                        override fun onResponse(call: Call<Unit>, response: Response<Unit>) {
                                                            if(response.isSuccessful){
                                                                Bootpay.confirm(it)
                                                            }else if( response.code() == 406){
                                                                Bootpay.removePaymentWindow()
                                                            }
                                                        }
                                                    })
                                                }
                                                .onDone {
                                                    val obj = JsonObject()
                                                    obj.addProperty("order_id", bootPayData.result.orderId)
                                                    val json = JSONObject(it)
                                                    obj.addProperty("receipt_id", json.getString("receipt_id"))
                                                    HttpCore.service.donePayment(Token.token!!, obj).enqueue(object : retrofit2.Callback<Unit>{
                                                        override fun onFailure(call: Call<Unit>, t: Throwable) {
                                                            Log.d("pay","bad")
                                                            SiiotUtils.makeToast(this@PaymentActivity, "결제에 실패하였습니다. 다시 시도하여주세요")
                                                        }
                                                        override fun onResponse(call: Call<Unit>, response: Response<Unit>) {
                                                            SiiotUtils.openActivity(this@PaymentActivity, PurchasedPageActivity::class.java)
                                                        }
                                                    })
                                                }
                                                .onReady {
                                                }
                                                .onError {
                                                }
                                                .onCancel {
                                                }
                                                .onClose {
                                                }.request()
                                        }else{

                                        }
                                    }
                                })
                            }
                        }
                    }
                }
            }
        })


    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if(requestCode == 2020 && resultCode == Activity.RESULT_OK){
            data!!.getStringExtra("address")?.let {
                paymentAddressText.text = it
                addressOK = true
            }
            data.getStringExtra("zipNo")?.let {
                paymentAddressNum.text = it
                addressOK = true
            }
        }
    }

    fun okToSend() : Boolean{
        return nameOK && phoneOK && addressOK && addressDetailOK && checkOK1 && checkOK2
    }

    inner class PaymentTextWatcher(view : EditText): TextWatcher {
        override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
        }

        override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
        }

        val v = view
        override fun afterTextChanged(p0: Editable?) {
            if (v.text.toString() == "") {
                v.setBackgroundResource(R.drawable.gray200_roundcorner_stroke)
                when (v.id) {
                    R.id.paymentReciverName -> nameOK = false
                    R.id.paymentReciverPhone -> phoneOK = false
                    R.id.paymentAddressDetail -> addressDetailOK = false
                }
            } else {
                v.setBackgroundResource(R.drawable.actionblue_roundcorner_5_stroke)
                when (v.id) {
                    R.id.paymentReciverName -> nameOK = true
                    R.id.paymentReciverPhone -> phoneOK = true
                    R.id.paymentAddressDetail -> addressDetailOK = true
                }
            }
        }
    }
}
