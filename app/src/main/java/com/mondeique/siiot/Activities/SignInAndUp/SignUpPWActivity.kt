package com.mondeique.siiot.Activities.SignInAndUp

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import androidx.appcompat.app.AppCompatActivity
import com.mondeique.siiot.R
import com.mondeique.siiot.Util.SiiotUtils
import com.mondeique.siiot.Util.Token
import com.mondeique.siiot.data.domain.TokenClass
import com.mondeique.siiot.data.network.HttpCore
import com.google.gson.JsonObject
import kotlinx.android.synthetic.main.activity_sign_up_pw.*
import retrofit2.Call
import retrofit2.Response

class SignUpPWActivity : AppCompatActivity() {
    private var showPW = false
    private var isPWOk = false
    private val SUCCESS = 201
    private val UNAUTHORIZED = 401
    private val BAD_REQUEST = 400

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sign_up_pw)

        val phone = intent.getStringExtra("phone")
        val tempKey = intent.getStringExtra("tempKey")

        SiiotUtils.hideKeyboardOnClickOutside(signUpPWBox, this)
        signUpPWTopTab.tabCloseBtn.setOnClickListener {
            SiiotUtils.backToActivity(this, LoginActivity::class.java)
        }

        //show and hide password
        signUpPWEye.setOnClickListener {
            if(!showPW){
                showPW = !showPW
                signUpPWEye.setImageResource(R.drawable.ic_eye_on)
                signUpPW.transformationMethod = HideReturnsTransformationMethod.getInstance()
            }else{
                showPW = !showPW
                signUpPWEye.setImageResource(R.drawable.ic_eye_off)
                signUpPW.transformationMethod = PasswordTransformationMethod.getInstance()
            }
        }

        signUpPW.let{
            it.addTextChangedListener(object : TextWatcher {
                override fun afterTextChanged(p0: Editable?) {
                    if(it.text.length >= 8){
                        isPWOk = true
                        signUpPWSubmitBtn.setColorActionBlue()
                        signUpPWSubmitBtn.isClickable = true
                    }else{
                        isPWOk = false
                        signUpPWSubmitBtn.setColorGray()
                        signUpPWSubmitBtn.isClickable = false
                    }
                }

                override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
                }

                override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
                }
            })
        }

        signUpPWSubmitBtn.setOnClickListener {
            if(isPWOk){
                var data = JsonObject()
                data.addProperty("phone", phone!!)
                data.addProperty("temp_key", tempKey!!)
                data.addProperty("password", signUpPW.text.toString())
                HttpCore.service.signUp(data).enqueue(object : retrofit2.Callback<TokenClass>{
                    override fun onFailure(call: Call<TokenClass>, t: Throwable) {
                        t.printStackTrace()
                    }

                    override fun onResponse(
                        call: Call<TokenClass>,
                        response: Response<TokenClass>
                    ) {
                        when(response.code()){
                            SUCCESS -> {
                                Token.setSiiotToken(this@SignUpPWActivity, response.body()!!.token, response.body()!!.sellerRegistered, response.body()!!.id)
                                SiiotUtils.openActivity(this@SignUpPWActivity, SetNickNameActivity::class.java){
                                    putString("nickname", response.body()!!.nickname)
                                    putBoolean("onEdit", false)
                                }
                            }
                            BAD_REQUEST -> {
                                SiiotUtils.backToActivity(this@SignUpPWActivity, PhoneConfirmActivity::class.java)
                                SiiotUtils.makeToast(this@SignUpPWActivity, "처음부터 다시 시도해주세요 ㅠㅜ")
                            }
                            UNAUTHORIZED -> {
                                SiiotUtils.backToActivity(this@SignUpPWActivity, PhoneConfirmActivity::class.java)
                                SiiotUtils.makeToast(this@SignUpPWActivity, "처음부터 다시 시도해주세요 ㅠㅜ")
                            }
                            else -> {
                                SiiotUtils.backToActivity(this@SignUpPWActivity, PhoneConfirmActivity::class.java)
                                SiiotUtils.makeToast(this@SignUpPWActivity, "처음부터 다시 시도해주세요 ㅠㅜ")
                            }
                        }
                    }
                })
            }
        }
    }
}
