package com.example.siiot_android.Activities.SignInAndUp

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.example.siiot_android.Activities.Main.MainActivity
import com.example.siiot_android.R
import com.example.siiot_android.Util.SiiotUtils
import com.example.siiot_android.Util.Token
import com.example.siiot_android.data.domain.TokenClass
import com.example.siiot_android.data.network.HttpCore
import com.google.gson.JsonObject
import kotlinx.android.synthetic.main.activity_login.*
import retrofit2.Call
import retrofit2.Response

class LoginActivity : AppCompatActivity() {

    var showPW = false
    var isPhoneOk = false
    var isPWOk = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        SiiotUtils.hideKeyboardOnClickOutside(loginMiddle, this)

        loginTopTab.tabBackBtn.setOnClickListener {
            SiiotUtils.onBackPressed(this)
        }

        //show and hide password
        loginEye.setOnClickListener {
            if(!showPW){
                showPW = !showPW
                loginEye.setImageResource(R.drawable.ic_eye_on)
                loginPW.transformationMethod = HideReturnsTransformationMethod.getInstance()
            }else{
                showPW = !showPW
                loginEye.setImageResource(R.drawable.ic_eye_off)
                loginPW.transformationMethod = PasswordTransformationMethod.getInstance()
            }
        }
        loginPhone.let{
            it.addTextChangedListener(object : TextWatcher{
                override fun afterTextChanged(p0: Editable?) {
                    loginAlert.visibility = View.GONE
                    if(it.text.length >= 11){
                        isPhoneOk = true
                        if(isPhoneOk && isPWOk){
                            loginBtn.setColorActionBlue()
                            loginBtn.isClickable = true
                        }
                    }else{
                        isPhoneOk = false
                        if(isPhoneOk && isPWOk){
                            loginBtn.setColorWhite()
                            loginBtn.isClickable = false
                        }
                    }
                }

                override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
                }

                override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
                }
            })
        }
        loginPW.let{
            it.addTextChangedListener(object : TextWatcher{
                override fun afterTextChanged(p0: Editable?) {
                    if(it.text.length >= 8){
                        isPWOk = true
                        if(isPhoneOk && isPWOk){
                            loginBtn.setColorActionBlue()
                            loginBtn.isClickable = true
                        }
                    }else{
                        isPWOk = false
                        if(isPhoneOk && isPWOk){
                            loginBtn.setColorWhite()
                            loginBtn.isClickable = false
                        }
                    }
                }

                override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
                }

                override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
                }
            })
        }
        loginBtn.setOnClickListener{
            if (it.isClickable){
                var idpw = JsonObject()
                idpw.apply {
                    addProperty("phone", loginPhone.text.toString())
                    addProperty("password", loginPW.text.toString())
                }
                HttpCore.service.login(idpw).enqueue(object : retrofit2.Callback<TokenClass>{
                    override fun onFailure(call: Call<TokenClass>, t: Throwable) {
                        t.printStackTrace()
                    }

                    override fun onResponse(
                        call: Call<TokenClass>,
                        response: Response<TokenClass>
                    ) {
                        if (response.isSuccessful){
                            Token.setSiiotToken(this@LoginActivity, response.body()!!.token, response.body()!!.sellerRegistered, response.body()!!.id)
                            SiiotUtils.openActivity(this@LoginActivity, MainActivity::class.java)
                        }else{
                            loginAlert.visibility = View.VISIBLE
                        }
                    }
                })
            }
        }

        loginFindPW.setOnClickListener {
            SiiotUtils.openActivity(this@LoginActivity, FindPWActivity::class.java)
        }
        loginSignUp.setOnClickListener {
            SiiotUtils.openActivity(this@LoginActivity, PhoneConfirmActivity::class.java)
        }
    }
}
