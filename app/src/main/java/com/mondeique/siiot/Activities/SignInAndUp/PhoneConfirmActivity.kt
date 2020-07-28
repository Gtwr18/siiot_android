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

class PhoneConfirmActivity : AppCompatActivity() {
    val SMS_SUCCESS = 200
    val FORM_ERROR = 400
    val BANNED = 401
    val ALREADY_EXIST = 409

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_phone_confirm)

        SiiotUtils.hideKeyboardOnClickOutside(phoneConfirmMiddle, this)
        phoneConfirmTopTab.tabCloseBtn.setOnClickListener {
            SiiotUtils.backToActivity(this, LoginActivity::class.java)
        }

        phoneConfirmTopTab.tabBackBtn.setOnClickListener {
            SiiotUtils.onBackPressed(this)
        }

        phoneConfirmPhone.let {
            it.setOnClickListener {
                phoneConfirmAlertBox.visibility = View.GONE
            }
            it.addTextChangedListener(object : TextWatcher{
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
            HttpCore.service.sendSMS(phone).enqueue(object : retrofit2.Callback<TempKeyClass>{
                override fun onFailure(call: Call<TempKeyClass>, t: Throwable) {
                    t.printStackTrace()
                    phoneConfirmGetMsg.isClickable = false
                }

                override fun onResponse(call: Call<TempKeyClass>, response: Response<TempKeyClass>) {
                    when(response.code()){
                        SMS_SUCCESS -> {
                            val tempKey = response.body()!!.tempKey
                            SiiotUtils.openActivity(this@PhoneConfirmActivity, SMSCertificationActivity::class.java){
                                putString("tempKey", tempKey)
                                putString("phone", phoneConfirmPhone.text.toString())
                            }
                        }
                        FORM_ERROR -> {
                            SiiotUtils.makeToast(this@PhoneConfirmActivity, "전화번호 형식이 올바르지 않습니다.")
                        }
                        BANNED -> {
                            SiiotUtils.makeToast(this@PhoneConfirmActivity, "가입이 금지된 전화번호 입니다.")
                        }
                        ALREADY_EXIST -> {
                            val imm = this@PhoneConfirmActivity.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                            imm.hideSoftInputFromWindow(phoneConfirmPhone.windowToken, 0)
                            phoneConfirmAlertBox.visibility = View.VISIBLE

                            phoneConfirmFindPW.setOnClickListener {
                                SiiotUtils.openActivity(this@PhoneConfirmActivity, FindPWActivity::class.java){
                                    putString("phone", phoneConfirmPhone.text.toString())
                                }
                            }
                        }
                        else -> {
                            SiiotUtils.makeToast(this@PhoneConfirmActivity, "잠시후 다시 시도해주세요.")
                        }
                    }
                    phoneConfirmGetMsg.isClickable = true
                }
            })
        }
    }
}
