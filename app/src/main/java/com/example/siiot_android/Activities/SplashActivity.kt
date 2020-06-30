package com.example.siiot_android.Activities

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.siiot_android.Activities.SignInAndUp.EntryPointActivity
import com.example.siiot_android.MainActivity
import com.example.siiot_android.R
import com.example.siiot_android.Util.SiiotUtils
import com.example.siiot_android.Util.Token
import com.example.siiot_android.data.domain.CheckInfoClass
import com.example.siiot_android.data.network.HttpCore
import retrofit2.Call
import retrofit2.Response

class SplashActivity : AppCompatActivity() {
    private val EXIST = 200
    private val NO_USER = 401


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        Token.retrieveInfo(this)

        if(Token.token == null){
            SiiotUtils.openActivity(this, EntryPointActivity::class.java) {
                putBoolean("valid", false)
            }
        }else{
            HttpCore.service.checkUserInfo(Token.token!!).enqueue(object : retrofit2.Callback<CheckInfoClass>{
                override fun onFailure(call: Call<CheckInfoClass>, t: Throwable) {
                    t.printStackTrace()
                }

                override fun onResponse(call: Call<CheckInfoClass>, response: Response<CheckInfoClass>) {
                    if(response.code() == EXIST){
                        Token.sellerRegistered = response.body()!!.sellerRegistered
                        SiiotUtils.openActivity(this@SplashActivity, MainActivity::class.java)
                    }else if(response.code() == NO_USER){
                        SiiotUtils.openActivity(this@SplashActivity, EntryPointActivity::class.java) {
                            putBoolean("valid", true)
                        }
                    }else{
                        SiiotUtils.openActivity(this@SplashActivity, EntryPointActivity::class.java) {
                            putBoolean("valid", true)
                        }
                    }
                }
            })
        }
    }
}
