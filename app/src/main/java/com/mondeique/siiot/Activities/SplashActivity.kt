package com.mondeique.siiot.Activities

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.mondeique.siiot.Activities.Main.MainActivity
import com.mondeique.siiot.Activities.SignInAndUp.EntryPointActivity
import com.mondeique.siiot.R
import com.mondeique.siiot.Util.SiiotUtils
import com.mondeique.siiot.Util.Token
import com.mondeique.siiot.data.domain.CheckInfoClass
import com.mondeique.siiot.data.network.HttpCore
import retrofit2.Call
import retrofit2.Response

class SplashActivity : AppCompatActivity() {
    private val EXIST = 200
    private val NO_USER = 401


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        Token.retrieveInfo(this)

        SiiotUtils.setSiiotActionWithString(this, "get_in", null)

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
                        Token.LoggedIn = true
                        Token.id = response.body()!!.id
                        SiiotUtils.openActivity(this@SplashActivity, MainActivity::class.java)
                    }else if(response.code() == NO_USER){
                        SiiotUtils.openActivity(this@SplashActivity, EntryPointActivity::class.java)
                    }else{
                        SiiotUtils.openActivity(this@SplashActivity, EntryPointActivity::class.java)
                    }
                }
            })
        }
    }
}
