package com.mondeique.siiot.Activities.Mypage.Deal

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import androidx.appcompat.app.AppCompatActivity
import com.google.gson.JsonObject
import com.mondeique.siiot.R
import com.mondeique.siiot.Util.SiiotUtils
import com.mondeique.siiot.Util.Token
import com.mondeique.siiot.data.network.HttpCore
import kotlinx.android.synthetic.main.activity_deal_reject.*
import retrofit2.Call
import retrofit2.Response

class DealRejectActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_deal_reject)

        val tradeId = intent.getIntExtra("tradeId", -1)

        dealRejectSubmitBtn.setOnClickListener {
            val data = JsonObject()
            data.addProperty("reason", dealRejectText.text.toString())
            HttpCore.service.rejectDeal(Token.token!!, tradeId, data).enqueue(object : retrofit2.Callback<Unit>{
                override fun onFailure(
                    call: Call<Unit>,
                    t: Throwable
                ) {
                    t.printStackTrace()
                    SiiotUtils.makeToast(this@DealRejectActivity, "잠시 후 다시 시도해주세요")
                }

                override fun onResponse(
                    call: Call<Unit>,
                    response: Response<Unit>
                ) {
                    when(response.code()){
                        200 -> {
                            SiiotUtils.setResultTrue(this@DealRejectActivity)
                            SiiotUtils.makeToast(this@DealRejectActivity, "판매가 거절되었습니다")
                        }
                        403 -> {
                            SiiotUtils.makeToast(this@DealRejectActivity, "잘못된 요청입니다")
                            SiiotUtils.onBackPressed(this@DealRejectActivity)
                        }
                        else -> {
                            SiiotUtils.makeToast(this@DealRejectActivity, "잠시 후 다시 시도해주세요")
                            SiiotUtils.onBackPressed(this@DealRejectActivity)
                        }
                    }
                }
            })
        }
        dealRejectSubmitBtn.isClickable = false

        dealRejectText.addTextChangedListener(object : TextWatcher{
            override fun afterTextChanged(text: Editable?) {
                if(text.toString().isEmpty()){
                   dealRejectSubmitBtn.apply {
                       setColorGray()
                       isClickable = false
                   }
                }else if(text.toString().length == 1){
                    dealRejectSubmitBtn.apply {
                        setColorActionBlue()
                        isClickable = true
                    }
                }
                dealRejectTextCount.setText("${text.toString().length}/200")
            }

            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
            }

            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
            }
        })
    }
}
