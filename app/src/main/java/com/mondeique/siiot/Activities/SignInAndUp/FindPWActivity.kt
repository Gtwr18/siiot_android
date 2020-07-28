package com.mondeique.siiot.Activities.SignInAndUp

import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.inputmethod.InputMethodManager
import androidx.appcompat.app.AppCompatActivity
import com.google.gson.JsonObject
import com.mondeique.siiot.R
import com.mondeique.siiot.Util.SiiotUtils
import com.mondeique.siiot.data.domain.TempKeyClass
import com.mondeique.siiot.data.network.HttpCore
import kotlinx.android.synthetic.main.activity_phone_confirm.*
import retrofit2.Call
import retrofit2.Response

class FindPWActivity : AppCompatActivity() {
    private val SMS_SUCCESS = 200
    private val NO_USER = 204
    private val FORM_ERROR = 400
    private val BANNED = 401

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_phone_confirm)

        phoneConfirmTopTab.tabBackBtn.setOnClickListener {
            SiiotUtils.onBackPressed(this)
        }
        phoneConfirmTopTab.tabCloseBtn.setOnClickListener {
            SiiotUtils.onBackPressed(this)
        }

        SiiotUtils.hideKeyboardOnClickOutside(phoneConfirmMiddle, this)
        phoneConfirmTopTab.tabCloseBtn.setOnClickListener {
            SiiotUtils.backToActivity(this, LoginActivity::class.java)
        }

        phoneConfirmTopTab.tabBackBtn.setOnClickListener {
            SiiotUtils.onBackPressed(this)
        }

        intent.getStringExtra("phone")?.let {
            phoneConfirmPhone.setText(it)
            phoneConfirmGetMsg.setColorActionBlue()
            phoneConfirmGetMsg.isClickable = true
        }

        phoneConfirmPhone.let {
            it.setOnClickListener {
                findPWAlert.visibility = View.GONE
            }
            it.addTextChangedListener(object : TextWatcher {
                override fun afterTextChanged(p0: Editable?) {
                    if(it.text.length >= 11){
                        phoneConfirmGetMsg.setColorActionBlue()
                        phoneConfirmGetMsg.isClickable = true
                    }else{
                        phoneConfirmGetMsg.setColorGray()
                        phoneConfirmGetMsg.isClickable = false
                    }
                }

                override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
                }

                override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
                }
            })
        }

        phoneConfirmGetMsg.setOnClickListener {
            phoneConfirmGetMsg.isClickable = false
            var phone = JsonObject()
            phone.addProperty("phone", phoneConfirmPhone.text.toString())
            HttpCore.service.resetPWsendSMS(phone).enqueue(object : retrofit2.Callback<TempKeyClass>{
                override fun onFailure(call: Call<TempKeyClass>, t: Throwable) {
                    t.printStackTrace()
                }

                override fun onResponse(call: Call<TempKeyClass>, response: Response<TempKeyClass>) {
                    when(response.code()){
                        SMS_SUCCESS -> {
                            val tempKey = response.body()!!.tempKey
                            SiiotUtils.openActivity(this@FindPWActivity, FindPWCertificationActivity::class.java){
                                putString("tempKey", tempKey)
                                putString("phone", phoneConfirmPhone.text.toString())
                            }
                        }
                        FORM_ERROR -> {
                            SiiotUtils.makeToast(this@FindPWActivity, "전화번호 형식이 올바르지 않습니다.")
                        }
                        BANNED -> {
                            SiiotUtils.makeToast(this@FindPWActivity, "가입이 금지된 전화번호 입니다.")
                        }
                        NO_USER -> {
                            val imm = this@FindPWActivity.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                            imm.hideSoftInputFromWindow(phoneConfirmPhone.windowToken, 0)
                            findPWAlert.visibility = View.VISIBLE
                        }
                        else -> {
                            SiiotUtils.makeToast(this@FindPWActivity, "잠시후 다시 시도해주세요.")
                        }
                    }
                    phoneConfirmGetMsg.isClickable = true
                }
            })
        }

    }
}
