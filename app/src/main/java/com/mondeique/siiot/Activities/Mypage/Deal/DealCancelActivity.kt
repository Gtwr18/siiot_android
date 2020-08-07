package com.mondeique.siiot.Activities.Mypage.Deal

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import androidx.appcompat.app.AppCompatActivity
import com.google.gson.JsonObject
import com.mondeique.siiot.R
import com.mondeique.siiot.Util.SiiotUtils
import com.mondeique.siiot.Util.Token
import com.mondeique.siiot.data.domain.CancelMsgClass
import com.mondeique.siiot.data.network.HttpCore
import kotlinx.android.synthetic.main.activity_deal_cancel.*
import retrofit2.Call
import retrofit2.Response

class DealCancelActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_deal_cancel)

        val tradeId = intent.getIntExtra("tradeId", -1)

        dealCancelSubmitBtn.setOnClickListener {
            val data = JsonObject()
            data.addProperty("reason", dealCancelText.text.toString())
            HttpCore.service.cancelDeal(Token.token!!, tradeId, data).enqueue(object : retrofit2.Callback<CancelMsgClass>{
                override fun onFailure(
                    call: Call<CancelMsgClass>,
                    t: Throwable
                ) {
                    t.printStackTrace()
                    SiiotUtils.makeToast(this@DealCancelActivity, "잠시 후 다시 시도해주세요")
                }

                override fun onResponse(
                    call: Call<CancelMsgClass>,
                    response: Response<CancelMsgClass>
                ) {
                    when(response.code()){
                        200 -> {
                            SiiotUtils.setResultTrue(this@DealCancelActivity)
                            SiiotUtils.makeToast(this@DealCancelActivity, "거래가 취소되었습니다")
                        }
                        403 -> {
                            SiiotUtils.makeToast(this@DealCancelActivity, response.body()!!.errorMsg)
                            SiiotUtils.onBackPressed(this@DealCancelActivity)
                        }
                        else -> {
                            SiiotUtils.makeToast(this@DealCancelActivity, "잠시후 다시 시도해주세요")
                            SiiotUtils.onBackPressed(this@DealCancelActivity)
                        }
                    }
                }
            })
        }
        dealCancelSubmitBtn.isClickable = false

        dealCancelText.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(text: Editable?) {
                if(text.toString().isEmpty()){
                    dealCancelSubmitBtn.apply {
                        setColorGray()
                        isClickable = false
                    }
                }else if(text.toString().length == 1){
                    dealCancelSubmitBtn.apply {
                        setColorActionBlue()
                        isClickable = true
                    }
                }
                dealCancelTextCount.setText("${text.toString().length}/200")
            }

            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
            }

            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
            }
        })
    }
}
